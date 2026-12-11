package de.pvpassist.meteor;

import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Gemeinsamer Kern fuer alle Module (Meteor-Version von PvP-Assist).
 * Ein- und Ausschalten passiert ueber die einzelnen Meteor-Module.
 */
public final class PvpAssist {
	/** In der Meteor-Version immer an - die Module sind die Schalter. */
	public static boolean enabled = true;

	public static final PvpAssist INSTANCE = new PvpAssist();

	/** Wer gerade Haende/Hotbar exklusiv benutzt (Elytra-Mace, TNT-Cart, Essen). null = niemand. */
	private static String busyOwner = null;

	private PvpAssist() {
	}

	@EventHandler
	private void onTick(TickEvent.Post event) {
		Updater.tick();
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.gameMode == null) {
			resetAll();
			return;
		}
		if (!mc.player.isAlive()) {
			if (busyOwner != null) resetAll();
			return;
		}

		// Reihenfolge = Prioritaet
		if (Features.on(Features.F.AUTO_TOTEM)) AutoTotem.tick();
		ElytraMace.tick();
		TntCart.tick();
		SkyMace.tick();
		if (Features.on(Features.F.SMART_GAPPLE)) SmartGapple.tick();
		// Laeuft auch fuer die Wasser-Landung beim Elytra-Mace; Selbst-Loeschen prueft den Schalter selbst
		Extinguish.tick();
		if (Features.on(Features.F.COBWEB)) WebAssist.tick();
		Lunge.tick();
		if (Features.on(Features.F.HOTBAR_FILL)) HotbarFill.tick();

		// Ablauf-Module schalten sich aus, sobald ihr Ablauf vorbei ist
		autoOff(Features.F.ELYTRA_MACE, ElytraMace.running());
		autoOff(Features.F.TNT_CART, TntCart.running());
		autoOff(Features.F.SKY_MACE, SkyMace.running());
	}

	@EventHandler
	private void onRender(Render2DEvent event) {
		Rot.frame();
		TargetHud.render(VMeteor.gfx(event));
	}

	private static void autoOff(Features.F f, boolean running) {
		var m = Features.module(f);
		if (m != null && m.isActive() && !running) m.toggle();
	}

	/** Ablauf-Modul wurde eingeschaltet. */
	public static void startAction(Features.F f) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		switch (f) {
			case ELYTRA_MACE -> {
				if (!ElytraMace.running()) ElytraMace.toggle();
			}
			case TNT_CART -> {
				if (!TntCart.running()) TntCart.toggle();
			}
			case SKY_MACE -> {
				if (!SkyMace.running()) SkyMace.toggle();
			}
			default -> {
			}
		}
	}

	/** Ein Modul wurde ausgeschaltet: laufende Ablaeufe davon sofort beenden. */
	public static void onFeatureChanged(Features.F f) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		switch (f) {
			case ELYTRA_MACE -> ElytraMace.stop(null);
			case TNT_CART -> TntCart.stop(null);
			case SKY_MACE -> SkyMace.stop(null);
			case SMART_GAPPLE -> SmartGapple.stop();
			case LUNGE_SWAP -> Lunge.reset();
			default -> {
			}
		}
	}

	private static void resetAll() {
		ElytraMace.stop(null);
		TntCart.stop(null);
		SkyMace.stop(null);
		SmartGapple.stop();
		Lunge.reset();
		Rot.clear();
		busyOwner = null;
	}

	// --- Sperre, damit sich zwei Ablaeufe nicht gegenseitig die Hotbar verstellen ---

	public static boolean busy() {
		return busyOwner != null;
	}

	public static boolean busyBy(String owner) {
		return owner.equals(busyOwner);
	}

	public static boolean claim(String owner) {
		if (busyOwner != null && !busyOwner.equals(owner)) return false;
		busyOwner = owner;
		return true;
	}

	public static void release(String owner) {
		if (owner.equals(busyOwner)) busyOwner = null;
	}

	public static void msg(String text) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) V.chat(Component.literal("§6[PvP-Assist] §f" + text));
	}
}
