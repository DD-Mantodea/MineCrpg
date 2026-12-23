package com.mantodea.minecrpg.engine.action.area;

import net.minecraft.world.phys.Vec3;

public interface ActionArea {
    boolean contains(AreaContext context, Vec3 point);

    enum AreaOrigin {
        SELF,
        PRIMARY_TARGET,
        AIM_POINT
    }

    record AreaContext(
        Vec3 actorPosition,
        Vec3 primaryTargetPosition,
        Vec3 aimPoint,
        double actionRange
    ) {
        public AreaContext {
            if (actorPosition == null || primaryTargetPosition == null || aimPoint == null)
                throw new IllegalArgumentException("area context positions are required");

            if (!Double.isFinite(actionRange) || actionRange < 0.0)
                throw new IllegalArgumentException("action range must be non-negative");
        }

        public Vec3 origin(AreaOrigin origin) {
            return switch (origin) {
                case SELF -> actorPosition;
                case PRIMARY_TARGET -> primaryTargetPosition;
                case AIM_POINT -> aimPoint;
            };
        }
    }

    record BoxArea(AreaOrigin origin, Vec3 halfExtents) implements ActionArea {
        public BoxArea {
            if (origin == null || halfExtents == null)
                throw new IllegalArgumentException("box origin and half extents are required");

            if (halfExtents.x < 0.0 || halfExtents.y < 0.0 || halfExtents.z < 0.0)
                throw new IllegalArgumentException("box half extents cannot be negative");
        }

        @Override
        public boolean contains(AreaContext context, Vec3 point) {
            var center = context.origin(origin);
            var offset = point.subtract(center);

            return Math.abs(offset.x) <= halfExtents.x
                && Math.abs(offset.y) <= halfExtents.y
                && Math.abs(offset.z) <= halfExtents.z;
        }
    }

    record ConeArea(AreaOrigin origin, double length, double angleDegrees) implements ActionArea {
        public ConeArea {
            if (origin == null)
                throw new IllegalArgumentException("area origin is required");

            if (!Double.isFinite(length) || length <= 0.0)
                throw new IllegalArgumentException("cone length must be positive");

            if (!Double.isFinite(angleDegrees) || angleDegrees <= 0.0 || angleDegrees >= 180.0)
                throw new IllegalArgumentException("cone angle must be between 0 and 180 degrees");
        }

        @Override
        public boolean contains(AreaContext context, Vec3 point) {
            var center = context.origin(origin);
            var direction = context.aimPoint().subtract(center);

            if (direction.lengthSqr() <= 1.0E-9)
                return false;

            var offset = point.subtract(center);
            var distance = offset.length();

            if (distance <= 1.0E-9 || distance > length)
                return false;

            direction = direction.normalize();
            var halfAngle = Math.toRadians(angleDegrees * 0.5);

            return offset.normalize().dot(direction) >= Math.cos(halfAngle);
        }
    }

    record LineArea(AreaOrigin origin, double length, double width) implements ActionArea {
        public LineArea {
            if (origin == null)
                throw new IllegalArgumentException("area origin is required");

            if (!Double.isFinite(length) || length <= 0.0)
                throw new IllegalArgumentException("line length must be positive");

            if (!Double.isFinite(width) || width <= 0.0)
                throw new IllegalArgumentException("line width must be positive");
        }

        @Override
        public boolean contains(AreaContext context, Vec3 point) {
            var center = context.origin(origin);
            var direction = context.aimPoint().subtract(center);

            if (direction.lengthSqr() <= 1.0E-9)
                return false;

            direction = direction.normalize();
            var offset = point.subtract(center);
            var projection = offset.dot(direction);

            if (projection < 0.0 || projection > length)
                return false;

            var perpendicular = offset.subtract(direction.scale(projection));
            return perpendicular.length() <= width * 0.5;
        }
    }

    record SphereArea(AreaOrigin origin, double radius) implements ActionArea {
        public SphereArea {
            if (origin == null)
                throw new IllegalArgumentException("area origin is required");

            if (!Double.isFinite(radius) || radius <= 0.0)
                throw new IllegalArgumentException("sphere radius must be positive");
        }

        @Override
        public boolean contains(AreaContext context, Vec3 point) {
            return point.distanceToSqr(context.origin(origin)) <= radius * radius;
        }
    }
}
