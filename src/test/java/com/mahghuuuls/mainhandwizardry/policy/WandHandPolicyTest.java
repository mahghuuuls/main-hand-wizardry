package com.mahghuuuls.mainhandwizardry.policy;

import electroblob.wizardry.constants.Element;
import electroblob.wizardry.constants.Tier;
import electroblob.wizardry.item.ItemWand;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WandHandPolicyTest {

    private static ItemWand testWandItem;
    private static ItemWand otherWandItem;
    private static Item nonWandItem;

    @BeforeAll
    static void initMinecraftItems() {
        Bootstrap.register();
        testWandItem = new ItemWand(Tier.NOVICE, Element.MAGIC);
        otherWandItem = new ItemWand(Tier.APPRENTICE, Element.FIRE);
        nonWandItem = new Item();
    }

    @Test
    void onlyMainHandIsAllowedForCasting() {
        assertTrue(WandHandPolicy.isAllowedCastingHand(EnumHand.MAIN_HAND));
        assertFalse(WandHandPolicy.isAllowedCastingHand(EnumHand.OFF_HAND));
        assertFalse(WandHandPolicy.isAllowedCastingHand(null));
    }

    @Test
    void eligibleWandDistinguishesItemWandFromNonWandNullAndEmpty() {
        ItemStack wandStack = new ItemStack(testWandItem, 1, 0);
        ItemStack nonWandStack = new ItemStack(nonWandItem, 1, 0);

        assertFalse(wandStack.isEmpty());
        assertFalse(nonWandStack.isEmpty());

        assertTrue(WandHandPolicy.isEligibleWand(testWandItem));
        assertTrue(WandHandPolicy.isEligibleWand(wandStack));

        assertFalse(WandHandPolicy.isEligibleWand(nonWandItem));
        assertFalse(WandHandPolicy.isEligibleWand(nonWandStack));
        assertFalse(WandHandPolicy.isEligibleWand((Item) null));
        assertFalse(WandHandPolicy.isEligibleWand((ItemStack) null));
        assertFalse(WandHandPolicy.isEligibleWand(ItemStack.EMPTY));
    }

    @Test
    void offhandWandUseIsBlockedWhileMainHandAndNonWandAreAllowed() {
        ItemStack wandStack = new ItemStack(testWandItem, 1, 0);
        ItemStack nonWandStack = new ItemStack(nonWandItem, 1, 0);

        assertTrue(WandHandPolicy.shouldBlockOffhandWandUse(EnumHand.OFF_HAND, wandStack));
        assertFalse(WandHandPolicy.shouldBlockOffhandWandUse(EnumHand.MAIN_HAND, wandStack));
        assertFalse(WandHandPolicy.shouldBlockOffhandWandUse(EnumHand.OFF_HAND, nonWandStack));
        assertFalse(WandHandPolicy.shouldBlockOffhandWandUse(EnumHand.OFF_HAND, ItemStack.EMPTY));
        assertFalse(WandHandPolicy.shouldBlockOffhandWandUse(EnumHand.OFF_HAND, null));
        assertFalse(WandHandPolicy.shouldBlockOffhandWandUse(null, wandStack));
    }

    @Test
    void maskOffhandWandMasksOnlyEligibleWands() {
        ItemStack wandStack = new ItemStack(testWandItem, 1, 0);
        ItemStack nonWandStack = new ItemStack(nonWandItem, 1, 0);

        assertSame(ItemStack.EMPTY, WandHandPolicy.maskOffhandWand(wandStack));
        assertSame(ItemStack.EMPTY, WandHandPolicy.maskOffhandWand(ItemStack.EMPTY));
        assertSame(ItemStack.EMPTY, WandHandPolicy.maskOffhandWand(null));
        assertSame(nonWandStack, WandHandPolicy.maskOffhandWand(nonWandStack));
    }

    @Test
    void activeCastInterruptionHandlesServerIdentitySwapsAndClientManaSync() {
        ItemStack wandA = new ItemStack(testWandItem, 1, 10);
        ItemStack wandAWithSpentMana = new ItemStack(testWandItem, 1, 25);
        ItemStack wandB = new ItemStack(testWandItem, 1, 10);
        ItemStack differentWand = new ItemStack(otherWandItem, 1, 0);
        ItemStack nonWand = new ItemStack(nonWandItem, 1, 0);

        // Non-wand active uses are never interrupted.
        assertFalse(WandHandPolicy.shouldInterruptActiveCast(EnumHand.OFF_HAND, nonWand, ItemStack.EMPTY, true));
        assertFalse(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, ItemStack.EMPTY, ItemStack.EMPTY, true));
        assertFalse(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, null, ItemStack.EMPTY, true));

        // Offhand active wand cast is always interrupted on both server and client.
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.OFF_HAND, wandA, wandA, true));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.OFF_HAND, wandA, wandA, false));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(null, wandA, wandA, true));

        // Server identity check: same instance continues, identical swapped instance interrupts.
        assertFalse(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, wandA, true));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, wandB, true));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, nonWand, true));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, ItemStack.EMPTY, true));

        // Client check: ignores mana/durability changes on synced copy of the same wand, interrupts item change.
        assertFalse(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, wandAWithSpentMana, false));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, differentWand, false));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, nonWand, false));
        assertTrue(WandHandPolicy.shouldInterruptActiveCast(EnumHand.MAIN_HAND, wandA, ItemStack.EMPTY, false));
    }
}
