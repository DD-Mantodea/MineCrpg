package com.mantodea.minecrpg;

import org.slf4j.Logger;

import com.mantodea.minecrpg.engine.combat.CombatCommands;
import com.mantodea.minecrpg.engine.character.CharacterCommands;
import com.mantodea.minecrpg.engine.character.CharacterNetwork;
import com.mantodea.minecrpg.engine.character.CharacterSync;
import com.mantodea.minecrpg.engine.combat.CombatHudNetwork;
import com.mantodea.minecrpg.engine.combat.CombatHudSync;
import com.mantodea.minecrpg.engine.npc.NpcEntities;
import com.mantodea.minecrpg.engine.time.WorldTimeControl;
import com.mantodea.minecrpg.interaction.BlockInteractions;
import com.mantodea.minecrpg.inventory.ManagedInventoryNetwork;
import com.mantodea.minecrpg.rules.dice.DiceExpressionRegistry;
import com.mantodea.minecrpg.specialpath.SpecialPathBlocks;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

@Mod(MineCrpg.MODID)
public class MineCrpg {
    public static final String MODID = "minecrpg";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MineCrpg(IEventBus modEventBus, ModContainer modContainer) {
        BlockInteractions.register(modEventBus);

        SpecialPathBlocks.register(modEventBus);

        DiceExpressionRegistry.register(modEventBus);

        NpcEntities.register(modEventBus);

        modEventBus.addListener(CombatHudNetwork::register);

        modEventBus.addListener(CharacterNetwork::register);

        modEventBus.addListener(ManagedInventoryNetwork::register);

        NeoForge.EVENT_BUS.addListener(CombatCommands::register);

        NeoForge.EVENT_BUS.addListener(CharacterCommands::register);

        NeoForge.EVENT_BUS.addListener(CharacterSync::onPlayerLoggedIn);

        NeoForge.EVENT_BUS.addListener(WorldTimeControl::onServerTick);

        NeoForge.EVENT_BUS.addListener(CombatHudSync::onServerTick);
    }
}
