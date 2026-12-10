package com.mantodea.minecrpg.navigation.core.navmesh;

import com.mantodea.minecrpg.navigation.core.detail.DetailMesh;
import com.mantodea.minecrpg.navigation.core.polymesh.PolyMesh;

public final class NavMeshBuilder {
    private NavMeshBuilder() {}

    public static NavMesh build(PolyMesh polyMesh, DetailMesh detailMesh) {
        if (polyMesh == null || detailMesh == null)
            throw new IllegalArgumentException("PolyMesh and DetailMesh must be non-null");

        if (polyMesh.getPolygonCount() != detailMesh.getMeshCount())
            throw new IllegalArgumentException("Polygon count does not match detail mesh count");

        for (var i = 0; i < detailMesh.getMeshCount(); ++i) {
            var polygon = polyMesh.getPolygon(i);

            var vertexBase = detailMesh.getMeshVertexBase(i);
        
            var vertexCount = detailMesh.getMeshVertexCount(i);

            var triangleBase = detailMesh.getMeshTriangleBase(i);

            var triangleCount = detailMesh.getMeshTriangleCount(i);

            if (vertexBase < 0 || vertexCount < polygon.getVertexCount() || vertexBase > detailMesh.getVertexCount() - vertexCount)
                throw new IllegalArgumentException("Invalid detail mesh vertex range: " + i);

            if (triangleBase < 0 || triangleCount < 0 || triangleBase > detailMesh.getTriangleCount() - triangleCount)
                throw new IllegalArgumentException("Invalid detail mesh triangle range: " + i);

            for (var j = 0; j < triangleCount; ++j) {
                var triangleIndex = triangleBase + j;

                var a = detailMesh.getTriangleVertexA(triangleIndex);
                var b = detailMesh.getTriangleVertexB(triangleIndex);
                var c = detailMesh.getTriangleVertexC(triangleIndex);

                if (a < 0 || a >= vertexCount || b < 0 || b >= vertexCount || c < 0 || c >= vertexCount)
                    throw new IllegalArgumentException("Detail mesh triangle references an invalid local vertex: " + triangleIndex);
            }
        }
        
        return new NavMesh(polyMesh, detailMesh);
    }
}
