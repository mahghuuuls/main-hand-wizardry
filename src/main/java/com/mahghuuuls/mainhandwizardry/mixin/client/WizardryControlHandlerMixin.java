package com.mahghuuuls.mainhandwizardry.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import electroblob.wizardry.client.WizardryControlHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Prevents client-side spell cycling keys and shift-scroll from falling back to an offhand wand,
 * avoiding switch sounds, animations, packets, and mouse-wheel cancellation.
 */
@Mixin(value = WizardryControlHandler.class, remap = false)
public abstract class WizardryControlHandlerMixin {

    @WrapOperation(
            method = "getWandInUse(Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;getHeldItemOffhand()Lnet/minecraft/item/ItemStack;",
                    ordinal = 0,
                    remap = true
            )
    )
    private static ItemStack mainHandWizardry$maskOffhandWandControls(
            EntityPlayer player,
            Operation<ItemStack> original
    ) {
        return WandHandPolicy.maskOffhandWand(original.call(player));
    }
}
