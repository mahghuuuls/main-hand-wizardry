package com.mahghuuuls.mainhandwizardry;

import java.util.Collections;
import java.util.List;
import zone.rong.mixinbooter.ILateMixinLoader;
import zone.rong.mixinbooter.MixinLoader;

@MixinLoader
public final class MainHandWizardryLateMixinLoader implements ILateMixinLoader {

    public static final String CORE_MIXIN_CONFIG = "mixins.mainhandwizardry.json";

    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList(CORE_MIXIN_CONFIG);
    }
}
