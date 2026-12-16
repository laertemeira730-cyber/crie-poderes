package com.vibe.abilitycraft.ability;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class AbilityFx {

    private AbilityFx() {
    }

    public static DustParticleOptions dust(AbilityDefinition ability, float scale) {
        return new DustParticleOptions(rgb(ability.color()), scale);
    }

    public static Vector3f rgb(int color) {
        return new Vector3f(
                ((color >> 16) & 0xFF) / 255F,
                ((color >> 8) & 0xFF) / 255F,
                (color & 0xFF) / 255F);
    }

    public static void ring(ServerLevel level, Vec3 center, double radius, DustParticleOptions dust) {
        int points = Math.max(16, (int) (radius * 12.0));
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0 * i / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(dust, x, center.y + 0.15, z, 1, 0.0, 0.02, 0.0, 0.0);
        }
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.15, center.z,
                3, radius * 0.5, 0.1, radius * 0.5, 0.02);
    }

    public static void column(ServerLevel level, Vec3 center, double radius,
                              DustParticleOptions dust, int count) {
        level.sendParticles(dust, center.x, center.y + 1.0, center.z,
                count, radius * 0.4, 1.2, radius * 0.4, 0.02);
    }

    public static void impactBurst(ServerLevel level, Vec3 center, AbilityDefinition ability) {
        DustParticleOptions dust = dust(ability, 1.2F);
        level.sendParticles(dust, center.x, center.y + 0.3, center.z,
                30, ability.radius() * 0.4, 0.4, ability.radius() * 0.4, 0.15);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.5, center.z,
                12, 0.4, 0.4, 0.4, 0.2);
    }

    public static void streak(ServerLevel level, Vec3 from, Vec3 to, DustParticleOptions dust) {
        int steps = Math.max(4, (int) (from.distanceTo(to) * 4.0));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 point = from.lerp(to, t);
            level.sendParticles(dust, point.x, point.y + 0.5, point.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
    }
}
