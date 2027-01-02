package com.insanity;
import com.insanity.entity.ModBlocks;
import com.insanity.entity.ModEntities;
import com.insanity.entity.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod; 
import com.insanity.entity.ModSounds;

@Mod(Insanity.MOD_ID)
public class Insanity { 
    public static final String MOD_ID = "insanity";
    public Insanity() {

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modEventBus); 
        ModSounds.SOUNDS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
    ModEntities.ENTITY_TYPES.register(modEventBus);
    } 
}  