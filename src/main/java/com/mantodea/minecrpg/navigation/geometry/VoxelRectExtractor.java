package com.mantodea.minecrpg.navigation.geometry;

import java.util.ArrayList;

public final class VoxelRectExtractor {
    private VoxelRectExtractor() {}

    public static ArrayList<VoxelRect> extract(boolean[][] faces) {
        var sizeX = faces.length;
        
        var sizeZ = sizeX == 0 ? 0 : faces[0].length;

        var remaining = new boolean[sizeX][sizeZ];

        for (var x = 0; x < sizeX; x++) {
            if (faces[x].length != sizeZ)
                throw new IllegalArgumentException("Face grid must be rectangular");

            System.arraycopy(faces[x], 0, remaining[x], 0, sizeZ);
        }
        
        var rects = new ArrayList<VoxelRect>();

        for (var x = 0; x < sizeX; x++) {
            for (var z = 0; z < sizeZ; z++) {
                if (!remaining[x][z])
                    continue;

                var maxZ = z + 1;

                while (maxZ < sizeZ && remaining[x][maxZ])
                    maxZ++;

                var maxX = x + 1;

                while (maxX < sizeX) {
                    var canExpand = true;

                    for (var curZ = z; curZ < maxZ; curZ++) {
                        if (!remaining[maxX][curZ]) {
                            canExpand = false;

                            break;
                        }
                    }

                    if (!canExpand)
                        break;

                    maxX++;
                }

                for (var curX = x; curX < maxX; curX++)
                    for (var curZ = z; curZ < maxZ; curZ++)
                        remaining[curX][curZ] = false;

                rects.add(new VoxelRect(x, z, maxX, maxZ));
            }
        }

        return rects;
    }
}
