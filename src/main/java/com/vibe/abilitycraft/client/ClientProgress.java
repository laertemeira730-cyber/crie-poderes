package com.vibe.abilitycraft.client;

import java.util.ArrayList;
import java.util.List;

public final class ClientProgress {

    private static int points;
    private static final List<String> UNLOCKED = new ArrayList<>();
    private static final List<String> ABILITIES = new ArrayList<>();
    private static String equipped = "";
    private static long cooldownRemaining;

    private ClientProgress() {
    }

    public static void update(com.vibe.abilitycraft.network.SyncProgressS2CPacket packet) {
        points = packet.points();
        UNLOCKED.clear();
        if (!packet.unlocked().isEmpty()) {
            UNLOCKED.addAll(List.of(packet.unlocked().split(",")));
        }
        ABILITIES.clear();
        if (!packet.abilities().isEmpty()) {
            ABILITIES.addAll(List.of(packet.abilities().split(",")));
        }
        equipped = packet.equipped();
        cooldownRemaining = packet.cooldownEnd();
    }

    public static int getPoints() {
        return points;
    }

    public static List<String> getUnlocked() {
        return UNLOCKED;
    }

    public static List<String> getAbilities() {
        return ABILITIES;
    }

    public static String getEquipped() {
        return equipped;
    }

    public static long getCooldownRemaining() {
        return cooldownRemaining;
    }

    public static void tickCooldown() {
        if (cooldownRemaining > 0) {
            cooldownRemaining--;
        }
    }
}
