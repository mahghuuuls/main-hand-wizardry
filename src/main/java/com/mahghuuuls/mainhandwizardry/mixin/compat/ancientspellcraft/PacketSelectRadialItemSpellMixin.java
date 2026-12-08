package com.mahghuuuls.mainhandwizardry.mixin.compat.ancientspellcraft;

import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import electroblob.wizardry.item.ISpellCastingItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional server-side guard for Ancient Spellcraft's radial spell-selection packet so an offhand
 * wand cannot be selected via packet spoofing or mid-swap clicks, while non-wand casting items
 * remain unaffected. Degrades gracefully on untested future Ancient Spellcraft builds.
 */
@Pseudo
@Mixin(targets = "com.windanesz.ancientspellcraft.packet.PacketSelectRadialItemSpell", remap = false)
public abstract class PacketSelectRadialItemSpellMixin {

    @Inject(
            method = "lambda$onMessage$0",
            at = @At("HEAD"),
            cancellable = true,
            expect = 1,
            require = 0
    )
    private static void mainHandWizardry$blockOffhandWandRadialSelection(
            EntityPlayerMP player,
            @Coerce Object message,
            CallbackInfo ci
    ) {
        if (player == null) {
            return;
        }
        ItemStack mainHand = player.getHeldItemMainhand();
        if (mainHand != null && !mainHand.isEmpty() && mainHand.getItem() instanceof ISpellCastingItem) {
            return;
        }
        if (WandHandPolicy.isEligibleWand(player.getHeldItemOffhand())) {
            ci.cancel();
        }
    }
}
