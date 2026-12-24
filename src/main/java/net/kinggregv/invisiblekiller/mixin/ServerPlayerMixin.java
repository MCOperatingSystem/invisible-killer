package net.kinggregv.invisiblekiller.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.kinggregv.invisiblekiller.InvisibleKiller;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
	/**
	 * The death goes on as if the show_death_messages game rule (the first one die() looks up) were
	 * off: nobody gets a message, and the death screen says "You died!" with nothing under it.
	 */
	@ModifyExpressionValue(method = "die", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
	private Object invisiblekiller$noMessage(Object showDeathMessages, @Local(argsOnly = true) DamageSource source) {
		ServerPlayer self = (ServerPlayer) (Object) this;
		LivingEntity killer = InvisibleKiller.of(self, source);
		if (killer == null) return showDeathMessages;
		// only in the server's console and log
		InvisibleKiller.LOG.info("{} was killed by {}, who was invisible", self.getGameProfile().name(), killer.getName().getString());
		return Boolean.FALSE;
	}
}
