package com.mantodea.minecrpg.client.ui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;






public final class HudLayerRegistry {
    private record Entry(ResourceLocation id, LayeredDraw.Layer layer, int order, long sequence) {}

    private static final Map<ResourceLocation, Entry> ENTRIES = new LinkedHashMap<>();

    private static long nextSequence;

    private static List<LayeredDraw.Layer> sortedLayers;

    private HudLayerRegistry() {}

    public static synchronized void register(
        ResourceLocation id,
        LayeredDraw.Layer layer,
        HudLayerOrder order
    ) {
        if (id == null || layer == null || order == null)
            throw new IllegalArgumentException("HUD layer id, layer and order are required");

        if (ENTRIES.containsKey(id))
            throw new IllegalArgumentException("duplicate HUD layer: " + id);

        ENTRIES.put(id, new Entry(id, layer, order.rank(), nextSequence++));
        sortedLayers = null;
    }

    public static synchronized List<LayeredDraw.Layer> layers() {
        if (sortedLayers == null) {
            var entries = new ArrayList<>(ENTRIES.values());
            entries.sort(
                Comparator.comparingInt(Entry::order)
                    .thenComparingLong(Entry::sequence)
            );
            sortedLayers = entries.stream().map(Entry::layer).toList();
        }

        return sortedLayers;
    }

    public static synchronized List<HudInputTarget> inputTargets() {
        var layers = layers();
        var targets = new ArrayList<HudInputTarget>();

        for (var index = layers.size() - 1; index >= 0; index--) {
            if (layers.get(index) instanceof HudInputTarget target)
                targets.add(target);
        }

        return targets;
    }
}
