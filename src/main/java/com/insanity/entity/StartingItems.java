
package com.insanity.entity;

import org.openjdk.nashorn.api.tree.InstanceOfTree;

import com.insanity.Insanity;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber(modid = Insanity.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class StartingItems {

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {return;
        }
        if (player.getPersistentData().getBoolean("got_field_journal")) {return;
        }

        ItemStack journal = new ItemStack(ModItems.FIELD_JOURNAL.get());

        FieldJournalItem.setPages(journal);
        if (!player.getInventory().add(journal)) {
            player.drop(journal, false);
        }
        player.getPersistentData().putBoolean("got_field_journal", true);
    }
}