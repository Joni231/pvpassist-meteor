package de.pvpassist.meteor.mixin;

import de.pvpassist.meteor.SwordSwap;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class GameModeMixin {
	/** Kurz vor dem Treffer: auf Axt / Breach-Mace / Density-Mace wechseln. */
	@Inject(method = "attack", at = @At("HEAD"))
	private void pvpassistm$beforeAttack(Player player, Entity target, CallbackInfo ci) {
		SwordSwap.beforeAttack(target);
	}

	/** Direkt danach, im selben Tick: zurueck aufs Schwert. */
	@Inject(method = "attack", at = @At("RETURN"))
	private void pvpassistm$afterAttack(Player player, Entity target, CallbackInfo ci) {
		SwordSwap.afterAttack();
	}
}
