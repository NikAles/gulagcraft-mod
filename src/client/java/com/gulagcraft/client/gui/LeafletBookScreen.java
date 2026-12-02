package com.gulagcraft.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public class LeafletBookScreen extends Screen {
	private static final Identifier BOOK_TEXTURE = Identifier.ofVanilla("textures/gui/book.png");
	private final int index;
	private final String bodyText;

	public LeafletBookScreen(int index, String bodyText) {
		super(Text.literal("Агитационная листовка"));
		this.index = index;
		this.bodyText = bodyText;
	}

	@Override
	protected void init() {
		int x = (this.width - 192) / 2;
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> this.close())
				.dimensions(x + 36, 196, 120, 20)
				.build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int x = (this.width - 192) / 2;
		int y = 2;

		context.drawTexture(BOOK_TEXTURE, x, y, 0, 0, 192, 192);

		String header = "§4§lАГИТЛИСТОК №" + (this.index + 1);
		context.drawText(this.textRenderer, Text.literal(header), x + 36, y + 20, 0x800000, false);

		List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(this.bodyText), 114);
		int lineY = y + 38;
		for (OrderedText line : lines) {
			context.drawText(this.textRenderer, line, x + 36, lineY, 0x1A1A1A, false);
			lineY += 10;
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
