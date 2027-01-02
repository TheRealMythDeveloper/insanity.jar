package com.insanity.client;

import com.insanity.Insanity;
import com.insanity.entity.CanYouSeeMe;
import com.insanity.entity.ModEntities;
import com.insanity.entity.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;  
import net.minecraftforge.client.event.EntityRenderersEvent; 
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent; 
import net.minecraftforge.eventbus.api.SubscribeEvent; 
import net.minecraftforge.fml.common.Mod; 




@Mod.EventBusSubscriber(modid = Insanity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
 
 
public class ClientModEvents {
   
        
@SubscribeEvent 
public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)    {
    event.registerEntityRenderer(ModEntities.CAN_YOU_SEE_ME.get(), CanYouSeeMeRenderer::new);
}

} 
   