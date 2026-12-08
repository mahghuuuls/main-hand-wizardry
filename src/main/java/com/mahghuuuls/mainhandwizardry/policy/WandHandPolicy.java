package com.mahghuuuls.mainhandwizardry.policy;

import electroblob.wizardry.item.ItemWand;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;

/**
 * Authoritative policy for main-hand-only Electroblob's Wizardry wand enforcement.
 * Scoped strictly to {@link ItemWand} subclasses so non-wand spellcasting items remain unaffected.
 */
public final class WandHandPolicy {

    private WandHandPolicy() {
    }

    public static boolean isEligibleWand(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && isEligibleWand(stack.getItem());
    }

    public static boolean isEligibleWand(@Nullable Item item) {
        return item instanceof ItemWand;
    }

    public static boolean isAllowedCastingHand(@Nullable EnumHand hand) {
        return hand == EnumHand.MAIN_HAND;
    }

    public static boolean shouldBlockOffhandWandUse(@Nullable EnumHand hand, @Nullable ItemStack stack) {
        return hand == EnumHand.OFF_HAND && isEligibleWand(stack);
    }

    public static ItemStack maskOffhandWand(@Nullable ItemStack offhandStack) {
        if (offhandStack == null || offhandStack.isEmpty() || isEligibleWand(offhandStack)) {
            return ItemStack.EMPTY;
        }
        return offhandStack;
    }

    public static boolean shouldInterruptActiveCast(
            @Nullable EnumHand activeHand,
            @Nullable ItemStack activeStack,
            @Nullable ItemStack currentMainHandStack,
            boolean checkStackIdentity
    ) {
        if (!isEligibleWand(activeStack)) {
            return false;
        }
        if (!isAllowedCastingHand(activeHand)) {
            return true;
        }
        if (!isEligibleWand(currentMainHandStack)) {
            return true;
        }
        if (checkStackIdentity) {
            return activeStack != currentMainHandStack;
        }
        // Wand mana is stored in item damage, so client-side comparison must ignore durability
        // to avoid false interruptions when server mana-sync packets replace the stack instance.
        return !ItemStack.areItemsEqualIgnoreDurability(activeStack, currentMainHandStack);
    }
}
