package com.mahghuuuls.mainhandwizardry;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;
import zone.rong.mixinbooter.MixinLoader;

@MixinLoader
public final class MainHandWizardryLateMixinLoader implements ILateMixinLoader {

    public static final String CORE_MIXIN_CONFIG = "mixins.mainhandwizardry.json";
    public static final String ANCIENT_SPELLCRAFT_MIXIN_CONFIG = "mixins.mainhandwizardry.ancientspellcraft.json";
    private static final String ANCIENT_SPELLCRAFT_PACKET_RESOURCE =
            "com/windanesz/ancientspellcraft/packet/PacketSelectRadialItemSpell.class";

    private static final List<String> CONFIGS = Collections.unmodifiableList(Arrays.asList(
            CORE_MIXIN_CONFIG,
            ANCIENT_SPELLCRAFT_MIXIN_CONFIG
    ));

    @Override
    public List<String> getMixinConfigs() {
        return CONFIGS;
    }

    @Override
    public boolean shouldMixinConfigQueue(String mixinConfig) {
        if (ANCIENT_SPELLCRAFT_MIXIN_CONFIG.equals(mixinConfig)) {
            if (!Loader.isModLoaded("ancientspellcraft")) {
                return false;
            }
            ClassLoader classLoader = MainHandWizardryLateMixinLoader.class.getClassLoader();
            if (classLoader != null && classLoader.getResource(ANCIENT_SPELLCRAFT_PACKET_RESOURCE) == null) {
                MainHandWizardryMod.LOGGER.warn(
                        "Ancient Spellcraft is loaded but {} was not found; skipping optional radial-packet guard.",
                        ANCIENT_SPELLCRAFT_PACKET_RESOURCE
                );
                return false;
            }
            return true;
        }
        return true;
    }
}
