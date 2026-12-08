package com.mahghuuuls.mainhandwizardry.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mahghuuuls.mainhandwizardry.policy.WandHandPolicy;
import electroblob.wizardry.client.gui.GuiSpellDisplay;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hides the Wizardry spell selection HUD for offhand wands while keeping main-hand wands,
 * non-wand spellcasting items, and unrelated HUD overlays intact.
 */
@Mixin(value = GuiSpellDisplay.class, remap = false)
public abstract class GuiSpellDisplayMixin {

    @WrapOperation(
            method = "draw(Lnet/minecraftforge/client/event/RenderGameOverlayEvent$Post;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;getHeldItemOffhand()Lnet/minecraft/item/ItemStack;",
                    ordinal = 0,
                    remap = true
            )
    )
    private static ItemStack mainHandWizardry$maskOffhandWandHud(
            EntityPlayer player,
            Operation<ItemStack> original
    ) {
        return WandHandPolicy.maskOffhandWand(original.call(player));
    }
}
