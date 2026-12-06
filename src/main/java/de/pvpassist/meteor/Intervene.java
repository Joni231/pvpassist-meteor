package de.pvpassist.meteor;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Erkennt, ob du waehrend eines Ablaufs (Elytra-Mace, TNT-Cart) selbst eingreifst:
 * Maus bewegt, W/A/S/D, Springen, Schleichen, Linksklick neu gedrueckt oder Hotbar-Slot gewechselt.
 * Tasten, die du beim Start schon gehalten hast (z. B. W beim Rennen), zaehlen erst,
 * wenn du sie loslaesst und neu drueckst.
 */
public final class Intervene {
	private static KeyMapping[] keys = new KeyMapping[0];
	private static boolean[] held = new boolean[0];

	private Intervene() {
	}

	public static void begin() {
		var o = Minecraft.getInstance().options;
		keys = new KeyMapping[]{o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keyShift, o.keyAttack};
		held = new boolean[keys.length];
		for (int i = 0; i < keys.length; i++) held[i] = keys[i].isDown();
		Rot.userMoved = false;
		Inv.lastSelected = Inv.selected();
	}

	/** null = alles ruhig, sonst ein kurzer Grund. 'ignoreForward' = W wird gerade von der Mod gedrueckt. */
	public static String check(boolean ignoreForward) {
		var o = Minecraft.getInstance().options;
		for (int i = 0; i < keys.length; i++) {
			if (ignoreForward && keys[i] == o.keyUp) continue;
			boolean down = keys[i].isDown();
			if (down && !held[i]) return "Taste";
			if (!down) held[i] = false;
		}
		if (Rot.userMoved) return "Maus";
		if (Inv.selected() != Inv.lastSelected) return "Hotbar";
		return null;
	}
}
