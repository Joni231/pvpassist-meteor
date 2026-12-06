package de.pvpassist.meteor;

import de.pvpassist.meteor.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Lunge-Swap (immer an).
 *
 * Ein Speer-Stoss klappt nur bei voller Angriffsleiste, und wie schnell die Leiste
 * voll ist, haengt am Item in der Hand. Darum:
 *  1. Du stoesst normal mit dem Lunge-Speer zu.
 *  2. Danach legt die Mod einen leeren/leichten Platz in die Hand ("Traeger", laedt in 5 Ticks).
 *  3. Jeder weitere Linksklick: im selben Tick Speer waehlen -> Stoss -> zurueck zum Traeger.
 * Sobald du selbst einen anderen Hotbar-Platz waehlst (oder 3 s nichts machst), endet der Modus.
 */
public final class Lunge {
	private static boolean active = false;
	private static int carrier = -1;
	private static int spearSlot = -1;
	private static int idle = 0;
	private static boolean pendingCarrier = false;
	private static int restoreSlot = -1;

	private Lunge() {
	}

	public static boolean active() {
		return active;
	}

	public static void reset() {
		active = false;
		pendingCarrier = false;
		restoreSlot = -1;
		carrier = -1;
	}

	/** Vor einem Linksklick. true = Klick verwerfen (Leiste noch nicht voll). */
	public static boolean beforeClick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		pendingCarrier = false;
		restoreSlot = -1;
		if (p == null || !PvpAssist.enabled || PvpAssist.busy() || !Features.on(Features.F.LUNGE_SWAP)) return false;

		int sel = Inv.selected();
		ItemStack held = p.getMainHandItem();

		if (Kit.lungeSpear(held)) {
			// Erster Stoss ganz normal, danach auf den Traeger wechseln
			spearSlot = sel;
			pendingCarrier = true;
			return false;
		}

		if (active && sel == carrier) {
			int s = (spearSlot >= 0 && Kit.lungeSpear(Inv.get(spearSlot))) ? spearSlot : Inv.findHotbar(Kit::lungeSpear);
			if (s < 0) {
				reset();
				return false;
			}
			if (p.getAttackStrengthScale(0f) < 1f) return true; // Stoss wuerde nicht zaehlen -> Klick sparen
			spearSlot = s;
			restoreSlot = sel;
			Inv.select(s);
			((MinecraftAccessor) mc).pvpassistm$setMissTime(0);
		}
		return false;
	}

	/** Direkt nach dem Linksklick, noch im selben Tick. */
	public static void afterClick() {
		if (restoreSlot >= 0) {
			Inv.select(restoreSlot);
			restoreSlot = -1;
			idle = 0;
			return;
		}
		if (pendingCarrier) {
			pendingCarrier = false;
			int c = carrierSlot();
			if (c >= 0) {
				carrier = c;
				active = true;
				idle = 0;
				Inv.select(c);
			}
		}
	}

	public static void tick() {
		if (!active) return;
		if (Inv.selected() != carrier) {
			reset(); // du hast selbst gewechselt
			return;
		}
		if (++idle > 60) {
			// 3 s kein Stoss: Speer wieder in die Hand
			int s = (spearSlot >= 0 && Kit.lungeSpear(Inv.get(spearSlot))) ? spearSlot : Inv.findHotbar(Kit::lungeSpear);
			reset();
			if (s >= 0) Inv.select(s);
		}
	}

	/** Leerer Platz (5 Ticks), sonst ein Platz ohne Waffe/Werkzeug - die laden gleich schnell. */
	private static int carrierSlot() {
		int sel = Inv.selected();
		int empty = Inv.emptyHotbarSlot(sel);
		if (empty >= 0) return empty;
		int best = -1, bestVal = Integer.MAX_VALUE;
		for (int i = 0; i < 9; i++) {
			if (i == sel) continue;
			ItemStack s = Inv.get(i);
			if (Kit.weaponLike(s)) continue;
			int v = Kit.keepValue(s);
			if (v < bestVal) {
				bestVal = v;
				best = i;
			}
		}
		return best;
	}
}
