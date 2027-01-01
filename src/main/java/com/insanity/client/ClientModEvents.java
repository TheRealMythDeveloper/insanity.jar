package com.insanity.client;



import com.insanity.Insanity;
import com.insanity.entity.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Insanity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)

public class ClientModEvents {
@SubscribeEvent 
public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)    {
    event.registerEntityRenderer(ModEntities.CAN_YOU_SEE_ME.get(), CanYouSeeMeRenderer::new);
}
}
 