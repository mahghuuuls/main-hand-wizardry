package com.mahghuuuls.mainhandwizardry.mixin;

import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.SpellModifiers;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Defense-in-depth casting gate on {@link ItemWand#canCast}.
 * Avoids injecting extra RETURN opcodes into ItemWand.onItemRightClick to stay compatible with mods
 * that assert exact return counts on onItemRightClick.
 */
@Mixin(value = ItemWand.class, remap = false)
public abstract class ItemWandMixin {

    @Inject(
            method = "canCast(Lnet/minecraft/item/ItemStack;Lelectroblob/wizardry/spell/Spell;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;ILelectroblob/wizardry/util/SpellModifiers;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void mainHandWizardry$blockOffhandCanCast(
            ItemStack stack,
            Spell spell,
            EntityPlayer caster,
            EnumHand hand,
            int castingTick,
            SpellModifiers modifiers,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!WandHandPolicy.isAllowedCastingHand(hand)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
