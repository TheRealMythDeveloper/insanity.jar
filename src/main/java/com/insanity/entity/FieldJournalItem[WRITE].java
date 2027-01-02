
package com.insanity.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.level.Level;
import org.antlr.v4.parse.ANTLRParser.labeledAlt_return;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;

public class FieldJournalItem extends WrittenBookItem { 
    public FieldJournalItem(Properties properties) {
        super(properties);
    }
    @Override
    public InteractionResultHolder<ItemStack> use (Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand); 
        if (!level.isClientSide()){player.openItemGui(stack, hand);

        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    } 
    public static void setPages(ItemStack stack) {
        ListTag pages = new ListTag();
        pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("First page?"))));
        CompoundTag tag = stack.getOrCreateTag();
        tag.put("pages",pages);
        tag.putString("title", "Field Notes");
        tag.putString("author", "the one before");
    }
}  

// how many times have i spelled feild wrong.
//I spelled it wrong right there are you kidding me
 