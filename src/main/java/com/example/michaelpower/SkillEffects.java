package com.example.michaelpower;

import java.util.List;

import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** All server-side logic and particle art for the Sword of Michael skills. */
public final class SkillEffects {
    private SkillEffects() {}

    public static final String AEGIS_TAG = "michael_power_aegis_until";

    static final ParticleOptions GOLD = new DustColorTransitionOptions(
            new Vector3f(1.0F, 0.80F, 0.20F), new Vector3f(1.0F, 1.0F, 0.85F), 1.3F);
    static final ParticleOptions WHITE = new DustParticleOptions(new Vector3f(1.0F, 1.0F, 1.0F), 1.1F);
    static final ParticleOptions EMBER = new DustColorTransitionOptions(
            new Vector3f(1.0F, 0.45F, 0.05F), new Vector3f(1.0F, 0.90F, 0.30F), 1.4F);

    public static void cast(Skill skill, ServerPlayer p, ServerLevel l) {
        switch (skill) {
            case HOLY_SMITE -> holySmite(p, l);
            case CELESTIAL_DASH -> celestialDash(p, l);
            case FLAME_NOVA -> flameNova(p, l);
            case AEGIS_OF_HEAVEN -> aegis(p, l);
            case PILLAR_OF_LIGHT -> pillarOfLight(p, l);
        }
    }

    // ------------------------------------------------------------------ helpers

    private static List<LivingEntity> enemiesAround(ServerLevel l, ServerPlayer p, Vec3 c, double r) {
        return l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, r * 2, r * 2, r * 2),
                e -> e != p && e.isAlive() && e instanceof Enemy && e.distanceToSqr(c) <= r * r);
    }

    /** Ring whose particles fly outwards, so it looks like an expanding shockwave. */
    private static void expandingRing(ServerLevel l, ParticleOptions type, Vec3 c, int points, double speed, double yOff) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            l.sendParticles(type, c.x, c.y + yOff, c.z, 0, Math.cos(a), 0.0, Math.sin(a), speed);
        }
    }

    /** Static ring of dust (marks an area). */
    private static void dustCircle(ServerLevel l, ParticleOptions type, Vec3 c, double radius, int points, double yOff) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            l.sendParticles(type, c.x + Math.cos(a) * radius, c.y + yOff, c.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    /** A pair of glowing angel wings behind the player. */
    static void wings(ServerLevel l, ServerPlayer p, int steps, boolean feathers) {
        Vec3 f = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z);
        if (f.lengthSqr() < 1.0E-4) f = new Vec3(0, 0, 1);
        f = f.normalize();
        Vec3 right = new Vec3(-f.z, 0, f.x);
        Vec3 origin = p.position().add(0, 1.25, 0).subtract(f.scale(0.3));
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k <= steps; k++) {
                double t = (double) k / steps;
                double lateral = 0.25 + t * 1.7;
                double height = Math.sin(t * Math.PI * 0.85) * 0.95 + 0.1;
                double back = t * 0.5;
                Vec3 pt = origin.add(right.scale(side * lateral)).add(0, height, 0).subtract(f.scale(back));
                l.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 0, 0, 0, 0, 0);
                if (feathers && k % 2 == 0) {
                    for (int j = 1; j <= 3; j++) {
                        Vec3 q = pt.add(right.scale(side * j * 0.06)).add(0, -j * 0.26, 0);
                        l.sendParticles(WHITE, q.x, q.y, q.z, 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    /** Golden halo floating above the head. */
    static void halo(ServerLevel l, ServerPlayer p) {
        double base = p.tickCount * 0.12;
        for (int i = 0; i < 4; i++) {
            double a = base + i * (Math.PI / 2);
            l.sendParticles(GOLD, p.getX() + Math.cos(a) * 0.45, p.getY() + p.getBbHeight() + 0.3,
                    p.getZ() + Math.sin(a) * 0.45, 1, 0, 0, 0, 0);
        }
    }

    /** Sphere shell used by the Aegis. */
    static void shell(ServerLevel l, ServerPlayer p, int points, double radius, double rot) {
        double golden = Math.PI * (3 - Math.sqrt(5));
        for (int i = 0; i < points; i++) {
            double y = 1 - 2 * (i + 0.5) / points;
            double r = Math.sqrt(1 - y * y);
            double phi = i * golden + rot;
            l.sendParticles(GOLD, p.getX() + Math.cos(phi) * r * radius, p.getY() + 1.0 + y * radius,
                    p.getZ() + Math.sin(phi) * r * radius, 1, 0, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ skills

    /** 1. Holy Smite: lightning on every hostile mob nearby. */
    private static void holySmite(ServerPlayer p, ServerLevel l) {
        Vec3 pos = p.position();
        for (LivingEntity t : enemiesAround(l, p, pos, 14.0)) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(l);
            if (bolt != null) {
                bolt.moveTo(t.position());
                bolt.setVisualOnly(true);
                l.addFreshEntity(bolt);
            }
            for (int i = 0; i < 8; i++) {
                l.sendParticles(ParticleTypes.END_ROD, t.getX(), t.getY() + i * 0.5, t.getZ(), 2, 0.2, 0, 0.2, 0.02);
            }
            t.setSecondsOnFire(15);
            t.invulnerableTime = 0;
            t.hurt(p.damageSources().indirectMagic(p, p), 30.0F);
        }
        expandingRing(l, ParticleTypes.FLAME, pos, 72, 0.35, 0.2);
        expandingRing(l, ParticleTypes.END_ROD, pos, 48, 0.25, 1.0);
        for (int i = 0; i < 60; i++) {
            double a = i * 0.45;
            l.sendParticles(GOLD, p.getX() + Math.cos(a) * 1.3, p.getY() + i * 0.05,
                    p.getZ() + Math.sin(a) * 1.3, 1, 0, 0, 0, 0);
        }
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
        l.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    /** 2. Celestial Dash: wings burst and a fast charge forward that hits enemies on the way. */
    private static void celestialDash(ServerPlayer p, ServerLevel l) {
        Vec3 look = p.getLookAngle();
        Vec3 start = p.position().add(0, p.getBbHeight() / 2, 0);
        Vec3 end = start.add(look.scale(9));
        AABB path = new AABB(start, end).inflate(1.5);
        List<LivingEntity> hit = l.getEntitiesOfClass(LivingEntity.class, path,
                e -> e != p && e.isAlive() && e instanceof Enemy);
        for (LivingEntity e : hit) {
            e.invulnerableTime = 0;
            e.hurt(p.damageSources().indirectMagic(p, p), 14.0F);
            e.setSecondsOnFire(5);
            e.knockback(1.2, -look.x, -look.z);
        }
        wings(l, p, 14, true);
        for (double d = 0; d <= 9; d += 0.4) {
            Vec3 c = start.add(look.scale(d));
            l.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 2, 0.15, 0.15, 0.15, 0.01);
            l.sendParticles(GOLD, c.x, c.y, c.z, 2, 0.2, 0.2, 0.2, 0);
            l.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 1, 0.1, 0.1, 0.1, 0.01);
        }
        p.setDeltaMovement(look.scale(2.4));
        p.hurtMarked = true;
        p.fallDistance = 0;
        l.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.0F, 1.4F);
        l.playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    /** 3. Flame Nova: huge expanding fire shockwave, knocks everything back. */
    private static void flameNova(ServerPlayer p, ServerLevel l) {
        Vec3 pos = p.position();
        double radius = 9.0;
        for (LivingEntity e : enemiesAround(l, p, pos, radius)) {
            e.invulnerableTime = 0;
            e.hurt(p.damageSources().indirectMagic(p, p), 20.0F);
            e.setSecondsOnFire(10);
            e.knockback(1.5, p.getX() - e.getX(), p.getZ() - e.getZ());
        }
        l.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.0, pos.z, 1, 0, 0, 0, 0);
        expandingRing(l, ParticleTypes.FLAME, pos, 120, 0.45, 0.3);
        expandingRing(l, ParticleTypes.SOUL_FIRE_FLAME, pos, 90, 0.3, 0.5);
        expandingRing(l, ParticleTypes.END_ROD, pos, 60, 0.6, 1.0);
        dustCircle(l, EMBER, pos, radius, 72, 0.2);
        for (int i = 0; i < 40; i++) {
            double a = i * 0.5;
            double h = i * 0.08;
            l.sendParticles(EMBER, p.getX() + Math.cos(a) * 1.5, p.getY() + h, p.getZ() + Math.sin(a) * 1.5, 1, 0, 0, 0, 0);
            l.sendParticles(ParticleTypes.FLAME, p.getX() + Math.cos(a + Math.PI) * 1.5, p.getY() + h,
                    p.getZ() + Math.sin(a + Math.PI) * 1.5, 0, 0, 0.2, 0, 0.1);
        }
        l.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2F, 0.7F);
        l.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6F, 1.3F);
    }

    /** 4. Aegis of Heaven: golden barrier, absorption and healing for you and nearby players. */
    private static void aegis(ServerPlayer p, ServerLevel l) {
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 2));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        for (Player o : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(10), o -> o != p && o.isAlive())) {
            o.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 1));
            o.heal(6.0F);
        }
        p.getPersistentData().putLong(AEGIS_TAG, l.getGameTime() + 300);
        shell(l, p, 90, 1.7, 0);
        expandingRing(l, ParticleTypes.END_ROD, p.position(), 40, 0.2, 1.0);
        for (int i = 0; i < 20; i++) {
            l.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + i * 0.15, p.getZ(), 0, 0, 0.3, 0, 0.1);
        }
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.2F, 1.2F);
        l.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.5F, 1.5F);
    }

    /** 5. Pillar of Light: a column of holy light where you are looking. */
    private static void pillarOfLight(ServerPlayer p, ServerLevel l) {
        HitResult hit = p.pick(32.0, 1.0F, false);
        Vec3 c = hit.getLocation();
        for (LivingEntity e : enemiesAround(l, p, c, 5.5)) {
            e.invulnerableTime = 0;
            e.hurt(p.damageSources().indirectMagic(p, p), 28.0F);
            e.setSecondsOnFire(6);
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.8, 0));
            e.hurtMarked = true;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(l);
        if (bolt != null) {
            bolt.moveTo(c);
            bolt.setVisualOnly(true);
            l.addFreshEntity(bolt);
        }
        for (double y = 0; y <= 30; y += 0.6) {
            l.sendParticles(ParticleTypes.END_ROD, c.x, c.y + y, c.z, 2, 0.25, 0, 0.25, 0.01);
            l.sendParticles(GOLD, c.x, c.y + y, c.z, 3, 0.6, 0, 0.6, 0);
            double a = y * 1.2;
            l.sendParticles(WHITE, c.x + Math.cos(a) * 1.6, c.y + y, c.z + Math.sin(a) * 1.6, 1, 0, 0, 0, 0);
            l.sendParticles(WHITE, c.x + Math.cos(a + Math.PI) * 1.6, c.y + y, c.z + Math.sin(a + Math.PI) * 1.6, 1, 0, 0, 0, 0);
        }
        l.sendParticles(ParticleTypes.FLASH, c.x, c.y + 1, c.z, 1, 0, 0, 0, 0);
        expandingRing(l, ParticleTypes.END_ROD, c, 72, 0.5, 0.2);
        expandingRing(l, ParticleTypes.FLAME, c, 48, 0.3, 0.2);
        dustCircle(l, GOLD, c, 5.5, 60, 0.15);
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 0.8F);
        l.playSound(null, net.minecraft.core.BlockPos.containing(c), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.2F);
    }
}
