package de.pvpassist.meteor;

import de.pvpassist.meteor.modules.PaModule;

import java.util.EnumMap;

/**
 * Meteor-Version: Jede Funktion ist ein eigenes Modul.
 * Eine Funktion ist an, wenn ihr Modul in Meteor aktiv ist.
 */
public final class Features {
	public enum F {
		SWORD_SWAP("sword-swap", "Beim Schlag kurz auf Axt / Breach-Mace / Density-Mace wechseln, danach zurueck aufs Schwert."),
		LUNGE_SWAP("lunge-swap", "Nach dem ersten Speer-Stoss: jeder Linksklick loest einen weiteren Stoss aus."),
		AUTO_TOTEM("totem-assist", "Legt mit kurzer, menschlicher Verzoegerung ein Totem in die leere Nebenhand."),
		SMART_GAPPLE("smart-gapple", "Goldapfel im Notfall und im Kampf, normales Essen wenn nichts los ist."),
		EXTINGUISH("self-extinguish", "Setzt Wasser unter dich, wenn du brennst, und nimmt es wieder auf."),
		COBWEB("web-assist", "Spinnennetz, wenn der Gegner flieht, isst oder du dich zurueckziehst."),
		TARGET_HUD("target-hud", "Name, Leben und Ruestung des Gegners neben dem Fadenkreuz."),
		HOTBAR_FILL("hotbar-fill", "Holt Kampf-Items aus dem Inventar in freie Hotbar-Plaetze."),
		ELYTRA_MACE("elytra-mace", "Startet beim Einschalten: hochfliegen, Sturzflug, Mace-Treffer. Schaltet sich danach selbst aus."),
		TNT_CART("tnt-cart", "Startet beim Einschalten: Bogen, Schiene und TNT-Lore im selben Tick. Schaltet sich danach selbst aus."),
		SKY_MACE("sky-mace", "Startet beim Einschalten: Perle + Wind Charge, dann Mace von oben. Schaltet sich danach selbst aus.");

		public final String name;
		public final String info;

		F(String name, String info) {
			this.name = name;
			this.info = info;
		}
	}

	private static final EnumMap<F, PaModule> MODULES = new EnumMap<>(F.class);

	private Features() {
	}

	public static void register(PaModule m) {
		MODULES.put(m.feature, m);
	}

	public static boolean on(F f) {
		PaModule m = MODULES.get(f);
		return m != null && m.isActive();
	}

	public static PaModule module(F f) {
		return MODULES.get(f);
	}
}
