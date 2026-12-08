package com.mahghuuuls.mainhandwizardry;

import com.mahghuuuls.mainhandwizardry.event.WandInteractionHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = Tags.MOD_ID,
        name = Tags.MOD_NAME,
        version = Tags.VERSION,
        acceptableRemoteVersions = "*",
        dependencies = "required-after:ebwizardry@[4.3.19,);required-after:mixinbooter@[11.18,)"
)
public final class MainHandWizardryMod {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_ID);

    @Mod.EventHandler
    public void onPreInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new WandInteractionHandler());
        LOGGER.debug("{} {} initialized", Tags.MOD_NAME, Tags.VERSION);
    }
}
