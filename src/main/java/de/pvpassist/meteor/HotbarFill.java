package de.pvpassist.meteor;

import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

/**
 * Holt die wichtigen Kampf-Items aus dem Inventar in freie Hotbar-Plaetze.
 * Ein Item pro halbe Sekunde, und nur in LEERE Plaetze - deine Bloecke bleiben, wo sie sind.
 * (Wird ein Item gebraucht und die Hotbar ist voll, tauscht die jeweilige Funktion es kurz selbst rein.)
 */
public final class HotbarFill {
	private static final List<Predicate<ItemStack>> NEEDED = List.of(
		Kit::axe,
		Kit::breachMace,
		Kit::densityMace,
		Kit::lungeSpear,
		Kit::gapple,
		Kit::waterBucket,
		Kit::cobweb
	);
	private static int timer = 0;

	private HotbarFill() {
	}

	public static void tick() {
		if (++timer < 10) return;
		timer = 0;
		if (PvpAssist.busy() || Lunge.active() || !Inv.canClick()) return;

		int sel = Inv.selected();
		for (Predicate<ItemStack> need : NEEDED) {
			if (Inv.findHotbar(need) >= 0) continue;
			int inv = -1;
			for (int i = 9; i < 36; i++) {
				if (need.test(Inv.get(i))) {
					inv = i;
					break;
				}
			}
			if (inv < 0) continue;
			int empty = Inv.emptyHotbarSlot(sel);
			if (empty < 0) return; // Hotbar voll
			Inv.swapToHotbar(inv, empty);
			return; // eins pro Durchgang
		}
	}
}
