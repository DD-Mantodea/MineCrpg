package com.mantodea.minecrpg.navigation.graph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class NavGraph {
    private static final ArrayList<Integer> EMPTY = new ArrayList<>();

    private final ArrayList<NavPortal> portals;

    private final HashMap<PatchRef, ArrayList<Integer>> portalsByPatch = new HashMap<>();

    private final HashMap<Integer, Integer> voxelYBySurface;

    private final HashMap<Integer, ArrayList<Integer>> crossSurfacePortalsBySurface = new HashMap<>();

    private final HashMap<Integer, HashSet<PatchRef>> patchesBySurface = new HashMap<>();

    NavGraph(ArrayList<NavPortal> portals, HashMap<Integer, Integer> voxelYBySurface) {
        this.portals = new ArrayList<>(portals);

        this.voxelYBySurface = new HashMap<>(voxelYBySurface);

        for (var portal : portals) {
            portalsByPatch.computeIfAbsent(portal.from(), k -> new ArrayList<>()).add(portal.id());

            portalsByPatch.computeIfAbsent(portal.to(), k -> new ArrayList<>()).add(portal.id());

            patchesBySurface.computeIfAbsent(portal.from().surfaceId(), k -> new HashSet<>()).add(portal.from());

            patchesBySurface.computeIfAbsent(portal.to().surfaceId(), k -> new HashSet<>()).add(portal.to());

            if (portal.from().surfaceId() != portal.to().surfaceId()) {
                crossSurfacePortalsBySurface.computeIfAbsent(portal.from().surfaceId(), k -> new ArrayList<>()).add(portal.id());

                crossSurfacePortalsBySurface.computeIfAbsent(portal.to().surfaceId(), k -> new ArrayList<>()).add(portal.id());
            }
        }
    }

    public NavPortal getPortal(int id) {
        return portals.get(id);
    }

    public int getPortalCount() {
        return portals.size();
    }

    public ArrayList<NavPortal> getPortals() {
        return new ArrayList<>(portals);
    }

    public NavGraph withPortals(ArrayList<NavPortal> extra) {
        var all = new ArrayList<>(portals);

        all.addAll(extra);

        return new NavGraph(all, voxelYBySurface);
    }

    public List<Integer> crossSurfacePortals(int surfaceId) {
        var ids = crossSurfacePortalsBySurface.get(surfaceId);

        return ids == null ? List.of() : ids;
    }

    public Set<PatchRef> patchesInSurfaces(Collection<Integer> surfaceIds) {
        var result = new HashSet<PatchRef>();

        for (var surfaceId : surfaceIds) {
            var patches = patchesBySurface.get(surfaceId);

            if (patches != null)
                result.addAll(patches);
        }

        return result;
    }

    public int getVoxelY(PatchRef patch) {
        var voxelY = voxelYBySurface.get(patch.surfaceId());

        if (voxelY == null)
            throw new IllegalArgumentException("Unknown surface " + patch.surfaceId());

        return voxelY;
    }

    public ArrayList<Integer> getPortalIds(PatchRef patch) {
        var ids = portalsByPatch.get(patch);

        return ids == null ? new ArrayList<>() : new ArrayList<>(ids);
    }

    ArrayList<Integer> portalIdsOf(PatchRef patch) {
        var ids = portalsByPatch.get(patch);

        return ids == null ? EMPTY : ids;
    }
}
