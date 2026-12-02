package com.gulagcraft.client.gui;

import com.gulagcraft.GulagCraftMod;
import com.gulagcraft.network.ShtefanovQuestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public class ShtefanovDialogScreen extends Screen {
	private static final Identifier PORTRAIT = Identifier.of(GulagCraftMod.MOD_ID, "textures/entity/shtefanov_portrait.png");
	private int questStage;
	private String currentSpeech;

	public ShtefanovDialogScreen(int questStage) {
		super(Text.literal("Александр Штефанов"));
		this.questStage = questStage;
		this.currentSpeech = getGreetingForStage(questStage);
	}

	private static String getGreetingForStage(int stage) {
		return switch (stage) {
			case 0 -> "Тише, надзиратели не должны слышать. Я собираю архив местной пропаганды. Принеси мне 3 Листовки с неба — заплачу трудоднями и дам Радиоточку!";
			case 1 -> "Отлично! Теперь нужно прикинуться ударниками труда, чтобы Надзиратели не подозревали нас. Добывай 12 кусков Угля в забое и принеси мне!";
			case 2 -> "Мы близко к срыву покровов. Чтобы договориться с охраной на воротах, принеси 1 пачку «Беломорканала» и 1 бутылку «Столичной».";
			case 3 -> "Финальный шаг! Для побега за периметр достань 1 «Путёвку в Воркуту» и 4 Железных слитка — перекусим колючку и обретём свободу!";
			default -> "Ты прошёл все задания и знаешь правду о лагере. Береги себя в этой снежной степи, товарищ!";
		};
	}

	public void updateQuestResult(int newStage, String message) {
		this.questStage = newStage;
		this.currentSpeech = message;
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int cy = this.height / 2;

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Какие правдивые новости?"), btn -> {
			String[] news = {
					"По документам в лагере царит полный порядок, но на деле крыша в бараке течёт, а рельсы укладывают в никуда.",
					"Если смотреть прямо на солнце или луну — товарищ Сталин лично проверяет вашу благонадёжность.",
					"За периметром постоянно проезжают танки и летают бомбардировщики — там на трассе жизнь кипит вовсю."
			};
			this.currentSpeech = news[(int) (System.currentTimeMillis() % news.length)];
		}).dimensions(cx - 150, cy + 16, 145, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Как тут выжить?"), btn -> {
			this.currentSpeech = "В утреннюю (07:00-12:00) и вечернюю (14:00-19:00) смену копай уголь или клади рельсы — иначе Надзиратели отдубасят. На заработанные Трудодни покупай еду у Завхоза. Ночью спи в бараке!";
		}).dimensions(cx + 5, cy + 16, 145, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("§eСдать / Проверить задание"), btn -> {
			ClientPlayNetworking.send(new ShtefanovQuestPayload(1));
		}).dimensions(cx - 150, cy + 42, 195, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Уйти"), btn -> this.close())
				.dimensions(cx + 55, cy + 42, 95, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int cx = this.width / 2;
		int cy = this.height / 2;

		context.fill(cx - 165, cy - 88, cx + 165, cy + 74, 0xEE181B22);
		context.drawBorder(cx - 165, cy - 88, 330, 162, 0xFF5599DD);

		// Настоящее фото Александра Штефанова
		context.drawTexture(PORTRAIT, cx - 154, cy - 76, 0, 0, 64, 64, 64, 64);
		context.drawBorder(cx - 154, cy - 76, 64, 64, 0xFFFFFFFF);

		context.drawText(this.textRenderer, Text.literal("§b§lАлександр Штефанов  §7(Этап " + Math.min(questStage + 1, 4) + "/4)"), cx - 80, cy - 76, 0xFFFFFF, false);

		List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(this.currentSpeech), 232);
		int y = cy - 60;
		for (OrderedText line : lines) {
			context.drawText(this.textRenderer, line, cx - 80, y, 0xE0E0E0, false);
			y += 10;
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
