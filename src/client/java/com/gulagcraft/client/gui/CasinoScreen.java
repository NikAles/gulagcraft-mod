package com.gulagcraft.client.gui;

import com.gulagcraft.item.ModItems;
import com.gulagcraft.network.SpinCasinoPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class CasinoScreen extends Screen {
	private static final ItemStack[] SYMBOLS = {
			new ItemStack(ModItems.RED_STAR_MEDAL),   // 0 - Звезда
			new ItemStack(Items.DIAMOND),             // 1 - Алмаз
			new ItemStack(ModItems.GULAG_PICKAXE),    // 2 - Кайло
			new ItemStack(ModItems.SOVIET_ICE_CREAM), // 3 - Мороженое
			new ItemStack(ModItems.VODKA_BOTTLE),     // 4 - Водка
			new ItemStack(Items.SKELETON_SKULL)       // 5 - Череп / Шлепок
	};

	private final BlockPos casinoPos;
	private ButtonWidget spinButton;
	private int[] targetSlots = {0, 2, 5};
	private int[] displaySlots = {0, 2, 5};
	private int spinTimer = 0;
	private boolean hasResult = false;
	private boolean won = false;
	private String resultMessage = "Нажмите «КРУТИТЬ», чтобы испытать удачу!";

	public CasinoScreen(BlockPos pos) {
		super(Text.literal("Казино «Три Топора»"));
		this.casinoPos = pos;
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int cy = this.height / 2;
		this.spinButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("§6§lКРУТИТЬ БАРАБАН!"), btn -> {
			if (this.spinTimer <= 0) {
				this.spinTimer = 36;
				this.hasResult = false;
				this.resultMessage = "§eБарабаны крутятся...";
				btn.active = false;
				ClientPlayNetworking.send(new SpinCasinoPayload(this.casinoPos));
			}
		}).dimensions(cx - 75, cy + 28, 150, 22).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Выйти"), btn -> this.close())
				.dimensions(cx - 45, cy + 56, 90, 18).build());
	}

	public void applyServerResult(int s1, int s2, int s3, boolean won, String msg) {
		this.targetSlots[0] = Math.floorMod(s1, SYMBOLS.length);
		this.targetSlots[1] = Math.floorMod(s2, SYMBOLS.length);
		this.targetSlots[2] = Math.floorMod(s3, SYMBOLS.length);
		this.won = won;
		this.resultMessage = msg;
		this.hasResult = true;
	}

	@Override
	public void tick() {
		if (this.spinTimer > 0) {
			this.spinTimer--;
			if (this.spinTimer % 3 == 0 && this.client != null && this.client.player != null) {
				this.client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.3f);
			}
			// Постепенная остановка барабанов
			if (this.spinTimer > 22) {
				this.displaySlots[0] = (this.displaySlots[0] + 1) % SYMBOLS.length;
			} else {
				this.displaySlots[0] = this.targetSlots[0];
			}
			if (this.spinTimer > 12) {
				this.displaySlots[1] = (this.displaySlots[1] + 2) % SYMBOLS.length;
			} else {
				this.displaySlots[1] = this.targetSlots[1];
			}
			if (this.spinTimer > 0) {
				this.displaySlots[2] = (this.displaySlots[2] + 3) % SYMBOLS.length;
			} else {
				this.displaySlots[2] = this.targetSlots[2];
				if (this.spinButton != null) this.spinButton.active = true;
			}
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int cx = this.width / 2;
		int cy = this.height / 2;

		// Корпус игрового автомата
		context.fill(cx - 120, cy - 82, cx + 120, cy + 84, 0xEE221216);
		context.drawBorder(cx - 120, cy - 82, 240, 166, 0xFFD4A020);
		context.fill(cx - 114, cy - 76, cx + 114, cy - 56, 0xFF9E1818);
		context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§e§l★ КАЗИНО «ТРИ ТОПОРА» ★"), cx, cy - 70, 0xFFFFFF);

		// 3 окна барабанов
		for (int i = 0; i < 3; i++) {
			int bx = cx - 64 + i * 48;
			int by = cy - 42;
			int border = (this.spinTimer == 0 && this.hasResult) ? (this.won ? 0xFF44FF44 : 0xFFFF3333) : 0xFFAAAAAA;
			context.fill(bx, by, bx + 32, by + 32, 0xFF141418);
			context.drawBorder(bx, by, 32, 32, border);
			context.drawItem(SYMBOLS[this.displaySlots[i]], bx + 8, by + 8);
		}

		// Сообщение результата
		String shown = (this.spinTimer > 0) ? "§eКрутим рулетку..." : this.resultMessage;
		context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(shown), cx, cy + 4, 0xFFFFFF);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
