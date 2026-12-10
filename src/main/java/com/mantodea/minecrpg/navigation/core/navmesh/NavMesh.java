package com.mantodea.minecrpg.navigation.core.navmesh;

import com.mantodea.minecrpg.navigation.core.detail.DetailMesh;
import com.mantodea.minecrpg.navigation.core.polymesh.PolyMesh;

public final class NavMesh {
    private final PolyMesh polyMesh;

    private final DetailMesh detailMesh;

    NavMesh(PolyMesh polyMesh, DetailMesh detailMesh) {
        if (polyMesh == null || detailMesh == null)
            throw new IllegalArgumentException("PolyMesh and DetailMesh must be non-null");

        if (polyMesh.getPolygonCount() != detailMesh.getMeshCount())
            throw new IllegalArgumentException("Polygon count does not match detail mesh count");

        this.polyMesh = polyMesh;
        this.detailMesh = detailMesh;
    }

    public PolyMesh getPolyMesh() {
        return polyMesh;
    }

    public DetailMesh getDetailMesh() {
        return detailMesh;
    }

    public int getPolygonCount() {
        return polyMesh.getPolygonCount();
    }
}
