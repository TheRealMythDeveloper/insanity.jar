package com.insanity.entity;
import java.rmi.registry.Registry;

import com.insanity.Insanity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Insanity.MOD_ID);
    public static final  RegistryObject<EntityType<CanYouSeeMe>> CAN_YOU_SEE_ME = ENTITY_TYPES.register("can_you_see_me", () -> EntityType.Builder.of(CanYouSeeMe::new, MobCategory.MONSTER).sized(0.6F, 1.95f).clientTrackingRance(8).updateInterval(3).build("insanity:can_you_see_me"));
    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
