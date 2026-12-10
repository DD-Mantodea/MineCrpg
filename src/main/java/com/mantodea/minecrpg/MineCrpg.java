package com.mantodea.minecrpg;

import org.slf4j.Logger;

import com.mantodea.minecrpg.navigation.core.heightfield.NavigationAreas;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(MineCrpg.MODID)
public class MineCrpg {
    public static final String MODID = "minecrpg";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MineCrpg(IEventBus modEventBus, ModContainer modContainer) {
        NavigationAreas.register(modEventBus);
    }
}
