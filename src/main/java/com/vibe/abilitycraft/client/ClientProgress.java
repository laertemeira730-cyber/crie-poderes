package com.vibe.abilitycraft.client;

import java.util.ArrayList;
import java.util.List;

public final class ClientProgress {

    public static final int SLOTS = 3;

    private static final List<String> UNLOCKED = new ArrayList<>();
    private static final List<String> ABILITIES = new ArrayList<>();
    private static final String[] EQUIPPED = new String[SLOTS];
    private static final long[] COOLDOWN_REMAINING = new long[SLOTS];

    private ClientProgress() {
    }

    public static void update(com.vibe.abilitycraft.network.SyncProgressS2CPacket packet) {
        UNLOCKED.clear();
        if (!packet.unlocked().isEmpty()) {
            UNLOCKED.addAll(List.of(packet.unlocked().split(",")));
        }
        ABILITIES.clear();
        if (!packet.abilities().isEmpty()) {
            ABILITIES.addAll(List.of(packet.abilities().split(",")));
        }
        EQUIPPED[0] = packet.equipped0();
        EQUIPPED[1] = packet.equipped1();
        EQUIPPED[2] = packet.equipped2();
        COOLDOWN_REMAINING[0] = packet.cooldown0();
        COOLDOWN_REMAINING[1] = packet.cooldown1();
        COOLDOWN_REMAINING[2] = packet.cooldown2();
    }

    public static List<String> getUnlocked() {
        return UNLOCKED;
    }

    public static List<String> getAbilities() {
        return ABILITIES;
    }

    public static String getEquippedSlot(int slot) {
        return EQUIPPED[slot];
    }

    public static long getCooldownRemaining(int slot) {
        return COOLDOWN_REMAINING[slot];
    }

    public static void tickCooldowns() {
        for (int i = 0; i < SLOTS; i++) {
            if (COOLDOWN_REMAINING[i] > 0) {
                COOLDOWN_REMAINING[i]--;
            }
        }
    }
}
