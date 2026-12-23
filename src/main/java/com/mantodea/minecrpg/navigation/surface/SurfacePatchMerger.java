package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRect;

public final class SurfacePatchMerger {
    private SurfacePatchMerger() {}

    public static HashMap<Integer, ArrayList<SurfacePatch>> merge(HashMap<Integer, ArrayList<SurfacePatch>> patchesByY) {
        var result = new HashMap<Integer, ArrayList<SurfacePatch>>();

        for (var entry : patchesByY.entrySet()) {
            var patches = new ArrayList<>(entry.getValue());

            while (true) {
                var prevSize = patches.size();

                patches = mergeAlongX(patches);

                patches = mergeAlongZ(patches);

                if (patches.size() == prevSize)
                    break;
            }

            result.put(entry.getKey(), patches);
        }

        return result;
    }

    private static ArrayList<SurfacePatch> mergeAlongX(ArrayList<SurfacePatch> patches) {
        patches.sort(
            Comparator.comparingInt((SurfacePatch p) -> p.bounds().minZ())
                .thenComparingInt(p -> p.bounds().maxZ())
                .thenComparingInt(p -> p.bounds().minX())
        );

        var result = new ArrayList<SurfacePatch>();

        for (var i = 0; i < patches.size();) {
            var current = patches.get(i).bounds();

            var next = i + 1;

            while (next < patches.size()) {
                var candidate = patches.get(next).bounds();

                if (current.minZ() != candidate.minZ() || current.maxZ() != candidate.maxZ() || current.maxX() != candidate.minX())
                    break;

                current = new VoxelRect(current.minX(), current.minZ(), candidate.maxX(), current.maxZ());

                next++;
            }

            result.add(new SurfacePatch(current));
            
            i = next;
        }

        return result;
    }

    private static ArrayList<SurfacePatch> mergeAlongZ(ArrayList<SurfacePatch> patches) {
        patches.sort(
            Comparator.comparingInt((SurfacePatch p) -> p.bounds().minX())
                .thenComparingInt(p -> p.bounds().maxX())
                .thenComparingInt(p -> p.bounds().minZ())
        );

        var result = new ArrayList<SurfacePatch>();

        for (var i = 0; i < patches.size();) {
            var current = patches.get(i).bounds();

            var next = i + 1;

            while (next < patches.size()) {
                var candidate = patches.get(next).bounds();

                if (current.minX() != candidate.minX() || current.maxX() != candidate.maxX() || current.maxZ() != candidate.minZ())
                    break;

                current = new VoxelRect(current.minX(), current.minZ(), current.maxX(), candidate.maxZ());

                next++;
            }

            result.add(new SurfacePatch(current));
            
            i = next;
        }

        return result;
    }
}

