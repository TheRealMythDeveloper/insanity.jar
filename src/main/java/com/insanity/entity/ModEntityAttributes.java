
package com.insanity.entity;

import com.insanity.Insanity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
 @Mod.EventBusSubscriber(
        modid = Insanity.MOD_ID,
        bus= Mod.EventBusSubscriber.Bus.MOD
    )
public class ModEntityAttributes {
   
    public class ModEntityAttributes {
        @SubscribeEvent 
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.CAN_YOU_SEE_ME.get(), CanYouSeeMe.createAttributes().build());
        }
    }
}
