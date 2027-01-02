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
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import javax.print.attribute.standard.ColorSupported;


@Mod.EventBusSubscriber(modid = Insanity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
 

public class ClientModEvents {
    private static final Map<UUID, CorruptedLoopSound> ACTIVE_SOUNDS = new HashMap<>();
    static {
        MinecraftForge.EVENT_BUS.register(ClientModEvents.class);
    }

@SubscribeEvent 
public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)    {
    event.registerEntityRenderer(ModEntities.CAN_YOU_SEE_ME.get(), CanYouSeeMeRenderer::new);
}
@SubscribeEvent
public static void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.END) return;
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null) {
        stopAllSounds(minecraft);
        return;
    }
    for (Entity entity : minecraft.level.entitiesForRendering()) {
        if(entity instanceof CanYouSeeMe creature && creature.isActivated()) {
            UUID id = creature.getUUID();
            if (!ACTIVE_SOUNDS.containsKey(id)) {
                CorruptedLoopSound sound = new CorruptedLoopSound(ModSounds.CORRUPTED_AUDIO.get(), creature);
                ACTIVE_SOUNDS.put(id,sound);
                minecraft.getSoundManager().play(sound);
            }
        }
    }
    Iterator<Map.Entry<UUID, CorruptedLoopSound>> iterator = ACTIVE_SOUNDS.entrySet().iterator();
    while (iterator.hasNext()) {
        CorruptedLoopSound sound = iterator.next().getValue();
        if (!sound.isCreatureActive()) {
            minecraft.getSoundManager().stop(sound);
            iterator.remove();
        }
    }
}
private static void stopAllSounds(Minecraft minecraft) {
    for (CorruptedLoopSound sound : ACTIVE_SOUNDS.values()) {
        minecraft.getSoundManager().stop(sound);
    }
    ACTIVE_SOUNDS.clear();
}


private static class CorruptedLoopSound extends AbstractTickableSoundInstance // listen I have no clue why its called this. I only know its what works ok..
{
    private final CanYouSeeMe creature;
    public CorruptedLoopSound(SoundEvent sound, CanYouSeeMe creature) { 

        super(sound, SoundSource.HOSTILE, RandomSource.create()); 
        this.creature = creature;
        this.looping = true;
        this.delay = 0;  
        this.volume = 1.3f;
        this.pitch = 1.0f; 
    }
    @Override 
    public void tick() {
        if (!isCreatureActive()) {
            return;
        }
        this.x = creature.getX();
        this.y = creature.getY();
        this.z = creature.getZ();

    }
    public boolean isCreatureActive() {
        return !creature.isRemoved()&& creature.isActivated() && creature.level() == Minecraft.getInstance().level;
    }
}
} 
   