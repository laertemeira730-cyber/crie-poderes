package com.vibe.abilitycraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {

    public static final KeyMapping OPEN_CRAFT_SCREEN = new KeyMapping(
            "key.abilitycraft.open_craft", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.abilitycraft");
    public static final KeyMapping USE_ABILITY_1 = new KeyMapping(
            "key.abilitycraft.use_ability1", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_1, "key.categories.abilitycraft");
    public static final KeyMapping USE_ABILITY_2 = new KeyMapping(
            "key.abilitycraft.use_ability2", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_2, "key.categories.abilitycraft");
    public static final KeyMapping USE_ABILITY_3 = new KeyMapping(
            "key.abilitycraft.use_ability3", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_3, "key.categories.abilitycraft");

    private KeyBindings() {
    }
}
