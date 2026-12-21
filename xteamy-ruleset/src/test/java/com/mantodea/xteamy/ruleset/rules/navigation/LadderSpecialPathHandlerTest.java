package com.mantodea.xteamy.ruleset.rules.navigation;

import com.mantodea.minecrpg.specialpath.SpecialPathBlock;
import com.mantodea.minecrpg.specialpath.SpecialPathBuildContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

import net.minecraft.core.BlockPos;

class LadderSpecialPathHandlerTest {
    @Test
    void buildsConnectorBetweenLowerAndUpperLanding() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 4, 1, 4);

        for (var x = 0; x <= 4; x++)
            for (var z = 0; z <= 4; z++)
                builder.addBlock(x, -1, z, new ArrayList<>(java.util.List.of(new VoxelBox(
                    x * 16, -16, z * 16,
                    x * 16 + 16, 0, z * 16 + 16
                ))));

        builder.addBlock(3, 0, 2, new ArrayList<>(java.util.List.of(new VoxelBox(48, 0, 32, 64, 16, 48))));

        var blocks = new ArrayList<SpecialPathBlock>();

        blocks.add(new SpecialPathBlock(new BlockPos(2, 0, 2), null));

        var profile = new AgentProfile(0.3, 1.8, 1.0, 0.0, 1.0, 4.317, false, false, true);

        var handler = new LadderSpecialPathHandler();

        var objects = handler.buildObjects(new SpecialPathBuildContext(builder.build(), profile), blocks);

        assertEquals(1, objects.size());

        var connectors = objects.get(0).connectors(profile);

        assertEquals(1, connectors.size());

        assertEquals(0, connectors.get(0).entry().y());

        assertEquals(16, connectors.get(0).exit().y());
    }
}
