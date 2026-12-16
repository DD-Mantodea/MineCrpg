package com.mantodea.xteamy.ruleset;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;

@Mod("xteamy_ruleset")
public final class XTeamYRuleset {
    public static final String MODID = "xteamy_ruleset";

    public XTeamYRuleset() {
        LogUtils.getLogger().info("XTeamY ruleset addon loaded");
    }
}
