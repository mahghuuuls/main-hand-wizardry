package com.mahghuuuls.mainhandwizardry.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import electroblob.wizardry.packet.PacketSpellQuickAccess;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Prevents server-side quick-access spell selection packets from falling back to an offhand wand
 * while leaving non-wand spellcasting items unaffected.
 */
@Mixin(value = PacketSpellQuickAccess.class, remap = false)
public abstract class PacketSpellQuickAccessMixin {

    @WrapOperation(
            method = "lambda$onMessage$0(Lnet/minecraft/entity/player/EntityPlayerMP;Lelectroblob/wizardry/packet/PacketSpellQuickAccess$Message;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayerMP;getHeldItemOffhand()Lnet/minecraft/item/ItemStack;",
                    ordinal = 0,
                    remap = true
            )
    )
    private static ItemStack mainHandWizardry$maskOffhandWandQuickAccess(
            EntityPlayerMP player,
            Operation<ItemStack> original
    ) {
        return WandHandPolicy.maskOffhandWand(original.call(player));
    }
}
