package de.pvpassist.meteor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/** Der Mace-Einschlag: Axt (falls er blockt) + Density-Mace, beides im selben Tick. */
public final class MaceHit {
	private MaceHit() {
	}

	public static void combo(LocalPlayer p, LivingEntity target) {
		Minecraft mc = Minecraft.getInstance();
		SwordSwap.bypass = true;
		try {
			if (target.isBlocking()) {
				int a = Inv.obtain(Kit::axe);
				if (a >= 0) {
					Inv.select(a);
					mc.gameMode.attack(p, target);
					p.swing(InteractionHand.MAIN_HAND);
				}
			}
			int m = Inv.obtain(Kit::densityMace);
			if (m < 0) m = Inv.obtain(Kit::mace);
			if (m >= 0) {
				Inv.select(m);
				mc.gameMode.attack(p, target);
				p.swing(InteractionHand.MAIN_HAND);
			}
		} finally {
			SwordSwap.bypass = false;
		}
	}
}
