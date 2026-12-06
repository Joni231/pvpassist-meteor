package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Auto-Totem mit leichter, menschlicher Verzoegerung (2-4 Ticks = 100-200 ms).
 * Fuellt nur nach, wenn die Nebenhand leer ist - etwas anderes, das du bewusst
 * in die Nebenhand gelegt hast, wird nicht angeruehrt.
 */
public final class AutoTotem {
	private static int delay = -1;

	private AutoTotem() {
	}

	public static void tick() {
		LocalPlayer p = Minecraft.getInstance().player;
		if (!p.getOffhandItem().isEmpty()) {
			delay = -1;
			return;
		}
		int slot = Inv.find(Kit::totem);
		if (slot < 0) return;
		if (delay < 0) delay = 2 + ThreadLocalRandom.current().nextInt(3);
		if (--delay > 0) return;
		if (!Inv.canClick()) return;
		Inv.swapToOffhand(slot);
		delay = -1;
	}
}
