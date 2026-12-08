package com.mahghuuuls.mainhandwizardry.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import electroblob.wizardry.packet.PacketControlInput;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Prevents server-side next/previous spell packets from falling back to an offhand wand
 * while leaving non-wand spellcasting items unaffected.
 */
@Mixin(value = PacketControlInput.class, remap = false)
public abstract class PacketControlInputMixin {

    @WrapOperation(
            method = "lambda$onMessage$2(Lnet/minecraft/entity/player/EntityPlayerMP;Lelectroblob/wizardry/packet/PacketControlInput$Message;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayerMP;getHeldItemOffhand()Lnet/minecraft/item/ItemStack;",
                    ordinal = 0,
                    remap = true
            )
    )
    private static ItemStack mainHandWizardry$maskOffhandWandControlInput(
            EntityPlayerMP player,
            Operation<ItemStack> original
    ) {
        return WandHandPolicy.maskOffhandWand(original.call(player));
    }
}
