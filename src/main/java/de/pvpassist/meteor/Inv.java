package de.pvpassist.meteor;

import de.pvpassist.meteor.mixin.GameModeAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

/**
 * Inventar-Helfer. Index 0-8 = Hotbar, 9-35 = Inventar.
 * Alle Klicks laufen ueber das normale Spieler-Inventar, genau wie bei einem echten Klick.
 */
public final class Inv {
	public static final int OFFHAND_BUTTON = 40;
	/** Zuletzt von der Mod gewaehlter Platz (um zu erkennen, ob du selbst gewechselt hast). */
	public static int lastSelected = -1;

	private Inv() {
	}

	private static LocalPlayer p() {
		return Minecraft.getInstance().player;
	}

	public static int selected() {
		return p().getInventory().getSelectedSlot();
	}

	public static ItemStack get(int index) {
		return p().getInventory().getItem(index);
	}

	public static int findHotbar(Predicate<ItemStack> test) {
		int sel = selected();
		if (test.test(get(sel))) return sel;
		for (int i = 0; i < 9; i++) if (test.test(get(i))) return i;
		return -1;
	}

	/** Sucht erst in der Hotbar, dann im Inventar. */
	public static int find(Predicate<ItemStack> test) {
		int hb = findHotbar(test);
		if (hb >= 0) return hb;
		for (int i = 9; i < 36; i++) if (test.test(get(i))) return i;
		return -1;
	}

	public static boolean has(Predicate<ItemStack> test) {
		return find(test) >= 0 || test.test(p().getOffhandItem());
	}

	public static int count(Predicate<ItemStack> test) {
		int c = 0;
		for (int i = 0; i < 36; i++) {
			ItemStack s = get(i);
			if (test.test(s)) c += s.getCount();
		}
		if (test.test(p().getOffhandItem())) c += p().getOffhandItem().getCount();
		return c;
	}

	/** Inventar-Klicks nur, wenn kein anderes Fenster (Kiste usw.) offen ist und nichts am Mauszeiger haengt. */
	public static boolean canClick() {
		LocalPlayer p = p();
		Minecraft mc = Minecraft.getInstance();
		if (p.containerMenu != p.inventoryMenu) return false;
		if (!p.containerMenu.getCarried().isEmpty()) return false;
		return mc.gui.screen() == null || mc.gui.screen() instanceof InventoryScreen;
	}

	/** Slot-ID im Spieler-Inventar-Menue fuer einen Inventar-Index. */
	public static int slotId(int index) {
		return index < 9 ? 36 + index : index;
	}

	public static void click(int slotId, int button, ContainerInput type) {
		Minecraft mc = Minecraft.getInstance();
		mc.gameMode.handleContainerInput(p().inventoryMenu.containerId, slotId, button, type, p());
	}

	/** Tauscht Inventar-Index mit einem Hotbar-Platz (wie Taste 1-9 im Inventar). */
	public static void swapToHotbar(int index, int hotbar) {
		click(slotId(index), hotbar, ContainerInput.SWAP);
	}

	/** Legt ein Item in die Nebenhand (wie Taste F im Inventar). */
	public static void swapToOffhand(int index) {
		click(slotId(index), OFFHAND_BUTTON, ContainerInput.SWAP);
	}

	/**
	 * Liefert einen Hotbar-Platz mit dem gesuchten Item. Liegt es nur im Inventar,
	 * wird es in einen freien (oder den unwichtigsten) Hotbar-Platz getauscht.
	 * -1 wenn nicht vorhanden.
	 */
	public static int obtain(Predicate<ItemStack> test) {
		int hb = findHotbar(test);
		if (hb >= 0) return hb;
		int inv = -1;
		for (int i = 9; i < 36; i++) {
			if (test.test(get(i))) {
				inv = i;
				break;
			}
		}
		if (inv < 0 || !canClick()) return -1;
		int target = freeHotbarSlot();
		if (target < 0) return -1;
		swapToHotbar(inv, target);
		return target;
	}

	/** Leerer Hotbar-Platz, sonst der mit dem unwichtigsten Item (nie der gerade gehaltene). */
	public static int freeHotbarSlot() {
		int sel = selected();
		int best = -1, bestVal = Integer.MAX_VALUE;
		for (int i = 0; i < 9; i++) {
			if (i == sel) continue;
			int v = Kit.keepValue(get(i));
			if (v < bestVal) {
				bestVal = v;
				best = i;
			}
		}
		return best;
	}

	public static int emptyHotbarSlot(int except) {
		for (int i = 0; i < 9; i++) if (i != except && get(i).isEmpty()) return i;
		return -1;
	}

	/** Hotbar-Platz waehlen und sofort an den Server melden. */
	public static void select(int slot) {
		if (slot < 0 || slot > 8) return;
		p().getInventory().setSelectedSlot(slot);
		lastSelected = slot;
		((GameModeAccessor) Minecraft.getInstance().gameMode).pvpassistm$sync();
	}
}
