package com.vibe.abilitycraft;

import com.mojang.logging.LogUtils;
import com.vibe.abilitycraft.ability.AbilityNpc;
import com.vibe.abilitycraft.ability.AbilityProjectile;
import com.vibe.abilitycraft.ability.EffectBlockEntity;
import com.vibe.abilitycraft.ability.ZoneEffectEntity;
import com.vibe.abilitycraft.command.AbilityCommand;
import com.vibe.abilitycraft.event.ProgressEvents;
import com.vibe.abilitycraft.network.ModNetwork;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(AbilityCraft.MOD_ID)
public class AbilityCraft {

    public static final String MOD_ID = "abilitycraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<EntityType<AbilityProjectile>> ABILITY_PROJECTILE =
            ENTITY_TYPES.register("ability_projectile", () -> EntityType.Builder
                    .<AbilityProjectile>of(AbilityProjectile::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .build("ability_projectile"));

    public static final RegistryObject<EntityType<EffectBlockEntity>> EFFECT_BLOCK =
            ENTITY_TYPES.register("effect_block", () -> EntityType.Builder
                    .<EffectBlockEntity>of(EffectBlockEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(10)
                    .updateInterval(4)
                    .build("effect_block"));

    public static final RegistryObject<EntityType<AbilityNpc>> ABILITY_NPC =
            ENTITY_TYPES.register("ability_npc", () -> EntityType.Builder
                    .<AbilityNpc>of(AbilityNpc::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("ability_npc"));

    public static final RegistryObject<EntityType<ZoneEffectEntity>> ZONE_EFFECT =
            ENTITY_TYPES.register("zone_effect", () -> EntityType.Builder
                    .<ZoneEffectEntity>of(ZoneEffectEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(4)
                    .build("zone_effect"));

    public AbilityCraft() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITY_TYPES.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::onEntityAttributes);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        event.enqueueWork(() -> net.minecraft.world.entity.SpawnPlacements.register(
                ABILITY_NPC.get(),
                net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.vibe.abilitycraft.ability.AbilityNpc::checkAbilityNpcSpawnRules));
    }

    private void onEntityAttributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(ABILITY_NPC.get(), AbilityNpc.createAttributes().build());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        AbilityCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        ProgressEvents.onLogin(event);
    }
}
