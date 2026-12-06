package com.mantodea.minecrpg.client;

import com.mantodea.minecrpg.MineCrpg;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = MineCrpg.MODID, dist = Dist.CLIENT)
public final class MineCrpgClient {
    private static ClientRuntime runtime;

    public MineCrpgClient(ModContainer container) {
        runtime = new ClientRuntime();
    }
    
    public static ClientRuntime getRuntime() {
        if (runtime == null)
            throw new IllegalStateException("Client runtime has not been initialized");

        return runtime;
    }
}
