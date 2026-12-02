package com.gulagcraft.client.gui;

import com.gulagcraft.item.ModItems;
import com.gulagcraft.network.BuyItemPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class CampShopScreen extends Screen {
	public record Offer(ItemStack stack, int price, String label) {}

	public static final Offer[] OFFERS = {
			new Offer(new ItemStack(ModItems.BALANDA), 1, "Баланда (1 тр.)"),
			new Offer(new ItemStack(ModItems.CHIFIR), 2, "Чифир (2 тр.)"),
			new Offer(new ItemStack(ModItems.BELOMOR_PACK), 2, "Беломорканал (2 тр.)"),
			new Offer(new ItemStack(ModItems.CANNED_SPRATS), 3, "Шпроты (3 тр.)"),
			new Offer(new ItemStack(ModItems.SOVIET_ICE_CREAM), 3, "Мороженое (3 тр.)"),
			new Offer(new ItemStack(ModItems.DOCTOR_SAUSAGE), 4, "Докт. колбаса (4 тр.)"),
			new Offer(new ItemStack(ModItems.GULAG_PICKAXE), 4, "Кайло 200% (4 тр.)"),
			new Offer(new ItemStack(ModItems.USHANKA_HAT), 5, "Шапка-ушанка (5 тр.)"),
			new Offer(new ItemStack(ModItems.PRISON_ROBE), 7, "Телогрейка (7 тр.)"),
			new Offer(new ItemStack(ModItems.RED_STAR_MEDAL), 12, "Орден (12 тр.)")
	};

	private int laborDays;

	public CampShopScreen(int laborDays) {
		super(Text.literal("Лавка Завхоза"));
		this.laborDays = laborDays;
	}

	public void updateBalance(int newBalance) {
		this.laborDays = newBalance;
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int top = this.height / 2 - 80;
		for (int i = 0; i < OFFERS.length; i++) {
			final int idx = i;
			int col = i % 2;
			int row = i / 2;
			int bx = cx - 155 + col * 160;
			int by = top + 24 + row * 28;
			this.addDrawableChild(ButtonWidget.builder(Text.literal(OFFERS[i].label()), btn -> {
				ClientPlayNetworking.send(new BuyItemPayload(idx));
			}).dimensions(bx + 20, by, 130, 20).build());
		}

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), btn -> this.close())
				.dimensions(cx - 45, top + 170, 90, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int cx = this.width / 2;
		int top = this.height / 2 - 80;

		context.fill(cx - 170, top - 10, cx + 170, top + 198, 0xEE181A20);
		context.drawBorder(cx - 170, top - 10, 340, 208, 0xFFD4A020);
		context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§6§lЛАВКА ЗАВХОЗА  |  §eВаши трудодни: §a" + this.laborDays), cx, top + 4, 0xFFFFFF);

		for (int i = 0; i < OFFERS.length; i++) {
			int col = i % 2;
			int row = i / 2;
			int ix = cx - 155 + col * 160;
			int iy = top + 26 + row * 28;
			context.drawItem(OFFERS[i].stack(), ix, iy);
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
