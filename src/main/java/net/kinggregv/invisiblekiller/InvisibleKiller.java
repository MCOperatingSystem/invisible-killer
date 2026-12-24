package net.kinggregv.invisiblekiller;

import net.fabricmc.api.ModInitializer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A player killed by something with the Invisibility effect dies without a death message. */
public final class InvisibleKiller implements ModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("Invisible Killer");

	@Override
	public void onInitialize() {
	}

	/** Who has the Invisibility effect and gets the credit for this death, or null if nobody does. */
	public static LivingEntity of(ServerPlayer victim, DamageSource source) {
		// whoever did the damage: the attacker, or who shot the arrow, lit the TNT...
		Entity killer = source.getEntity();
		// fell, burned or drowned while fighting someone: that's who the message would name
		if (killer == null || killer == victim) killer = victim.getKillCredit();
		return killer != victim && killer instanceof LivingEntity living && living.hasEffect(MobEffects.INVISIBILITY) ? living : null;
	}
}
