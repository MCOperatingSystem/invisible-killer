package net.kinggregv.invisiblekiller.smoketest;

import net.fabricmc.api.ModInitializer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Players die one by one: three to something visible, four to something invisible. */
public final class SmokeTest implements ModInitializer {
	private final TestKit t = new TestKit();
	private final Map<String, TestKit.Fake> players = new HashMap<>();

	@Override
	public void onInitialize() {
		t.step(20, s -> {
			int x = 0;
			for (String name : new String[]{"Watcher", "Ghost", "Plain", "V1", "V2", "V3", "V4", "V5", "V6", "V7"}) {
				players.put(name, t.join(name, x++ * 2, -50, 0));
			}
		});
		// new players can't be hurt for their first 3 seconds
		t.step(100, s -> {
			players.values().forEach(TestKit.Fake::seen);
			hide(player("Ghost"));

			hurt("V1", player("V1").damageSources().playerAttack(player("Ghost")), 1000);
			secret("V1", "a sword from an invisible player");

			hurt("V2", player("V2").damageSources().playerAttack(player("Plain")), 1000);
			shown("V2", "V2 was slain by Plain");

			Zombie zombie = new Zombie(s.overworld());
			hurt("V3", player("V3").damageSources().mobAttack(zombie), 1000);
			shown("V3", "V3 was slain by Zombie");
			hide(zombie);
			hurt("V4", player("V4").damageSources().mobAttack(zombie), 1000);
			secret("V4", "an invisible zombie");

			Arrow arrow = new Arrow(s.overworld(), player("Ghost"), new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
			hurt("V5", player("V5").damageSources().arrow(arrow, player("Ghost")), 1000);
			secret("V5", "an invisible player's arrow");

			hurt("V6", player("V6").damageSources().playerAttack(player("Ghost")), 1);
			hurt("V6", player("V6").damageSources().magic(), 1000);
			secret("V6", "magic while fighting an invisible player");

			hurt("V7", player("V7").damageSources().lava(), 1000);
			shown("V7", "V7 tried to swim in lava");
		});
		t.start();
	}

	private ServerPlayer player(String name) {
		return players.get(name).player;
	}

	private static void hide(LivingEntity who) {
		who.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1000));
	}

	private void hurt(String name, DamageSource source, float damage) {
		t.check(player(name).hurtServer(player(name).level(), source, damage), name + " wasn't hurt");
	}

	private void secret(String victim, String how) {
		t.check(!player(victim).isAlive(), victim + " should be dead");
		String watcher = players.get("Watcher").seen();
		// (the killer getting an advancement is shown too, but that isn't about this death)
		t.check(!watcher.contains(victim), how + ": Watcher saw " + watcher);
		String own = players.get(victim).seen();
		t.check(own.lines().filter(line -> !line.contains("advancement")).toList().equals(List.of("SCREEN:")), how + ": the victim saw " + own);
	}

	private void shown(String victim, String message) {
		t.sees(players.get("Watcher").seen(), message, "Watcher");
		t.sees(players.get(victim).seen(), "SCREEN:" + message, victim);
		players.values().forEach(TestKit.Fake::seen);
	}
}
