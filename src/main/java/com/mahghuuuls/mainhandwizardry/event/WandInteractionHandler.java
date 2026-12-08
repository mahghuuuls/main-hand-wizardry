package com.mahghuuuls.mainhandwizardry.event;

import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Enforces silent offhand wand cast blocking and immediate interruption of active wand casts
 * whenever the casting wand leaves the player's main hand.
 */
public final class WandInteractionHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (WandHandPolicy.shouldBlockOffhandWandUse(event.getHand(), event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(EnumActionResult.PASS);
        }
    }

    @SubscribeEvent
    public void onLivingUseItemTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if (interruptIfInvalidActiveCast(player, event.getItem())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        EntityPlayer player = event.player;
        if (player == null || !player.isHandActive()) {
            return;
        }
        interruptIfInvalidActiveCast(player, player.getActiveItemStack());
    }

    private static boolean interruptIfInvalidActiveCast(EntityPlayer player, ItemStack activeStack) {
        if (player == null || player.world == null) {
            return false;
        }
        // On the logical server, ItemStack reference identity is authoritative and catches identical-wand swaps.
        // On the client, server-to-client mana sync packets can replace stack instances during valid casts.
        boolean checkStackIdentity = !player.world.isRemote;
        if (WandHandPolicy.shouldInterruptActiveCast(
                player.getActiveHand(),
                activeStack,
                player.getHeldItemMainhand(),
                checkStackIdentity
        )) {
            player.stopActiveHand();
            return true;
        }
        return false;
    }
}
