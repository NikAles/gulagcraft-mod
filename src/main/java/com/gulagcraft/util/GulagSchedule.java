package com.gulagcraft.util;

public class GulagSchedule {
	public enum Phase {
		MORNING("§e🌅 ПОДЪЁМ И ПЕРЕКЛИЧКА", false, false),
		MORNING_WORK("§c⛏ УТРЕННЯЯ РАБОТА (Уголь / Рельсы / Фонари)", true, false),
		LUNCH("§a🍲 ОБЕД (Кухня / Магазин)", false, false),
		EVENING_WORK("§c🛤 ВЕЧЕРНЯЯ РАБОТА (Уголь / Рельсы / Фонари)", true, false),
		DINNER("§a🥣 УЖИН (Припасы и паёк)", false, false),
		SMOKE_BREAK("§7🚬 ПЕРЕКУР (Двор / Диалоги)", false, false),
		SLEEP("§9🌙 ОТБОЙ (Всем спать в барак!)", false, true);

		public final String title;
		public final boolean workShift;
		public final boolean sleepTime;

		Phase(String title, boolean workShift, boolean sleepTime) {
			this.title = title;
			this.workShift = workShift;
			this.sleepTime = sleepTime;
		}
	}

	public static Phase getPhase(long timeOfDay) {
		long t = Math.floorMod(timeOfDay, 24000L);
		if (t >= 23000 || t < 1000) return Phase.MORNING;
		if (t < 6500) return Phase.MORNING_WORK;
		if (t < 8000) return Phase.LUNCH;
		if (t < 13000) return Phase.EVENING_WORK;
		if (t < 14500) return Phase.DINNER;
		if (t < 16500) return Phase.SMOKE_BREAK;
		return Phase.SLEEP;
	}

	public static String formatClock(long timeOfDay) {
		long t = Math.floorMod(timeOfDay + 6000L, 24000L);
		int hours = (int) (t / 1000L);
		int minutes = (int) ((t % 1000L) * 60L / 1000L);
		return String.format("%02d:%02d", hours, minutes);
	}
}
