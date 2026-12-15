package com.vibe.abilitycraft;

import com.vibe.abilitycraft.ability.Fundamental;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlayerProgress {

    private static final String KEY = "AbilityCraft";
    private static final String KEY_POINTS = "Points";
    private static final String KEY_UNLOCKED = "Unlocked";
    private static final String KEY_ABILITIES = "Abilities";
    private static final String KEY_EQUIPPED = "Equipped";
    private static final String KEY_COOLDOWNS = "Cooldowns";

    private int points;
    private final List<String> unlocked = new ArrayList<>();
    private final List<String> abilities = new ArrayList<>();
    private String equipped = "";
    private final Map<String, Long> cooldowns = new LinkedHashMap<>();

    public int getPoints() {
        return points;
    }

    public void setPoints(int value) {
        points = Math.max(0, value);
    }

    public void addPoints(int amount) {
        setPoints(points + amount);
    }

    public List<String> getUnlocked() {
        return unlocked;
    }

    public boolean isUnlocked(Fundamental fundamental) {
        return unlocked.contains(fundamental.id());
    }

    public boolean unlock(Fundamental fundamental) {
        if (isUnlocked(fundamental)) {
            return false;
        }
        unlocked.add(fundamental.id());
        return true;
    }

    public List<String> getAbilities() {
        return abilities;
    }

    public void addAbility(String comboId) {
        if (!abilities.contains(comboId)) {
            abilities.add(comboId);
        }
    }

    public String getEquipped() {
        return equipped;
    }

    public void setEquipped(String comboId) {
        equipped = comboId;
    }

    public void putCooldown(String comboId, long expireGameTime) {
        cooldowns.put(comboId, expireGameTime);
    }

    public long getCooldownEnd(String comboId) {
        return cooldowns.getOrDefault(comboId, 0L);
    }

    public void save(Player player) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag tag = new CompoundTag();
        tag.putInt(KEY_POINTS, points);
        ListTag unlockedTag = new ListTag();
        unlocked.forEach(id -> unlockedTag.add(StringTag.valueOf(id)));
        tag.put(KEY_UNLOCKED, unlockedTag);
        ListTag abilitiesTag = new ListTag();
        abilities.forEach(id -> abilitiesTag.add(StringTag.valueOf(id)));
        tag.put(KEY_ABILITIES, abilitiesTag);
        tag.putString(KEY_EQUIPPED, equipped);
        CompoundTag cooldownTag = new CompoundTag();
        cooldowns.forEach((id, time) -> cooldownTag.putLong(id, time));
        tag.put(KEY_COOLDOWNS, cooldownTag);
        persisted.put(KEY, tag);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    public static PlayerProgress load(Player player) {
        PlayerProgress progress = new PlayerProgress();
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag tag = persisted.getCompound(KEY);
        progress.points = tag.getInt(KEY_POINTS);
        ListTag unlockedTag = tag.getList(KEY_UNLOCKED, Tag.TAG_STRING);
        for (int i = 0; i < unlockedTag.size(); i++) {
            progress.unlocked.add(unlockedTag.getString(i));
        }
        ListTag abilitiesTag = tag.getList(KEY_ABILITIES, Tag.TAG_STRING);
        for (int i = 0; i < abilitiesTag.size(); i++) {
            progress.abilities.add(abilitiesTag.getString(i));
        }
        progress.equipped = tag.getString(KEY_EQUIPPED);
        CompoundTag cooldownTag = tag.getCompound(KEY_COOLDOWNS);
        for (String id : cooldownTag.getAllKeys()) {
            progress.cooldowns.put(id, cooldownTag.getLong(id));
        }
        return progress;
    }
}
