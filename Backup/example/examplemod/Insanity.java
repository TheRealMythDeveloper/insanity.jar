package com.insanity;

import com.insanity.entity.ModEntities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Insanity.MOD_ID)

public class Insanity {
    public static final String MOD_ID = "insanity";
    public Insanity() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.register(modEventBus); 
    }
}
 