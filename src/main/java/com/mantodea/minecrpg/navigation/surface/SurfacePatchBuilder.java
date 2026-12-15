package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.HashMap;

import com.mantodea.minecrpg.navigation.geometry.NavigationVoxel;
import com.mantodea.minecrpg.navigation.geometry.VoxelRect;
import com.mantodea.minecrpg.navigation.geometry.VoxelRectExtractor;

import net.minecraft.world.phys.AABB;

public class SurfacePatchBuilder {
    private final int blockX;

    private final int blockZ;
    
    private final HashMap<Integer, boolean[][]> topFaces = new HashMap<>();

    private final HashMap<Integer, boolean[][]> bottomFaces = new HashMap<>();

    public SurfacePatchBuilder(int blockX, int blockZ) {
        this.blockX = blockX;
        this.blockZ = blockZ;
    }

    public HashMap<Integer, ArrayList<SurfacePatch>> buildPatches() {
        var result = new HashMap<Integer, ArrayList<SurfacePatch>>();

        var worldOriginX = Math.multiplyExact(blockX, NavigationVoxel.SIZE);

        var worldOriginZ = Math.multiplyExact(blockZ, NavigationVoxel.SIZE);

        for (var entry : topFaces.entrySet()) {
            var voxelY = entry.getKey();

            var top = entry.getValue();

            var bottom = bottomFaces.get(voxelY);

            var visible = new boolean[NavigationVoxel.SIZE][NavigationVoxel.SIZE];

            for (var x = 0; x < NavigationVoxel.SIZE; x++)
                for (var z = 0; z < NavigationVoxel.SIZE; z++)
                    visible[x][z] = top[x][z] && (bottom == null || !bottom[x][z]);

            var rects = VoxelRectExtractor.extract(visible);

            if (rects.isEmpty())
                continue;

            var patches = new ArrayList<SurfacePatch>(rects.size());

            for (var rect : rects) 
                patches.add(new SurfacePatch(VoxelRect.fromWorldPos(worldOriginX, worldOriginZ, rect)));
        
            result.put(voxelY, patches);
        }

        return result;
    }

    public void addAABB(AABB aabb, int blockY) {
        var minX = NavigationVoxel.toVoxel(aabb.minX);

        var minY = NavigationVoxel.toVoxel(aabb.minY + blockY);

        var minZ = NavigationVoxel.toVoxel(aabb.minZ);

        var maxX = NavigationVoxel.toVoxel(aabb.maxX);

        var maxY = NavigationVoxel.toVoxel(aabb.maxY + blockY);

        var maxZ = NavigationVoxel.toVoxel(aabb.maxZ);
        
        validate(minX, minY, minZ, maxX, maxY, maxZ);

        addFace(topFaces, maxY, minX, maxX, minZ, maxZ);

        addFace(bottomFaces, minY, minX, maxX, minZ, maxZ);
    }

    private void validate(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        if (minX < 0 || minZ < 0 || maxX > NavigationVoxel.SIZE || maxZ > NavigationVoxel.SIZE || minX >= maxX || minY >= maxY || minZ >= maxZ)
            throw new IllegalArgumentException("Invalid AABB");
    }

    private void addFace(HashMap<Integer, boolean[][]> facesByY, int voxelY, int minX, int maxX, int minZ, int maxZ) {
        var faces = facesByY.computeIfAbsent(voxelY, ignored -> new boolean[NavigationVoxel.SIZE][NavigationVoxel.SIZE]);

        for (var x = minX; x < maxX; x++)
            for (var z = minZ; z < maxZ; z++)
                faces[x][z] = true;
    }
}
