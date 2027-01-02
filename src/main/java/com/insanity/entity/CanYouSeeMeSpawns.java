package com.insanity.entity;

import com.insanity.Insanity;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Insanity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CanYouSeeMeSpawns {
    @SubscribeEvent 
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.CAN_YOU_SEE_ME.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (entityType, level, spawnType, pos, random) -> CanYouSeeMe.checkSpawnRules(entityType, level, spawnType, pos, random), SpawnPlacementRegisterEvent.Operation.OR);
    }
}
