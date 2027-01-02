package com.insanity.entity;

import com.insanity.Insanity;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Insanity.MOD_ID);
    public static final RegistryObject<Item> FEILD_JOURNAL = ITEMS.register("field_journal", () -> new FieldJournalItem(new Item.Properties().stacksTo(1)));
}
