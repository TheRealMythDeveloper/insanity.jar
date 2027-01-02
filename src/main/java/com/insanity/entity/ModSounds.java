
package com.insanity.entity;

import org.antlr.v4.parse.ANTLRParser.finallyClause_return;

import com.insanity.Insanity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Insanity.MOD_ID);
    public static final RegistryObject<SoundEvent> CORRUPTED_AUDIO = SOUNDS.register("corrupted_audio", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Insanity.MOD_ID,"corrupted_audio")));
}    