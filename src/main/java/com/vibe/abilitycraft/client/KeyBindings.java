package com.vibe.abilitycraft.client;

import com.vibe.abilitycraft.AbilityCraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {

    public static final KeyMapping OPEN_CRAFT_SCREEN = new KeyMapping(
            "key.abilitycraft.open_craft", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.abilitycraft");
    public static final KeyMapping USE_ABILITY = new KeyMapping(
            "key.abilitycraft.use_ability", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.abilitycraft");

    private KeyBindings() {
    }
}
