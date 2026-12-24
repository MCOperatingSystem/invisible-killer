package net.kinggregv.invisiblekiller.mixin;

import net.kinggregv.invisiblekiller.InvisibleKiller;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Other mods that ask how the player died (a ban reason, a grave, a Discord bridge) only get "NAME died". */
@Mixin(CombatTracker.class)
abstract class CombatTrackerMixin {
	@Shadow
	@Final
	private List<CombatEntry> entries;
	@Shadow
	@Final
	private LivingEntity mob;

	@Inject(method = "getDeathMessage", at = @At("HEAD"), cancellable = true)
	private void invisiblekiller$justDied(CallbackInfoReturnable<Component> cir) {
		if (entries.isEmpty() || !(mob instanceof ServerPlayer player)) return;
		if (InvisibleKiller.of(player, entries.get(entries.size() - 1).source()) != null) {
			cir.setReturnValue(Component.translatable("death.attack.generic", player.getDisplayName()));
		}
	}
}
