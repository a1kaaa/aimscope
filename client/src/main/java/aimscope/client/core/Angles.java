package aimscope.client.core;

public final class Angles {

    private Angles() {} // pas d'instance
    public static Vec3 directionFromAngles(double yawDeg, double pitchDeg) {
        double yaw = Math.toRadians(yawDeg);
        double pitch = Math.toRadians(pitchDeg);

        return new Vec3(-Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), -Math.cos(yaw) * Math.cos(pitch));
    }

    public static double angularDistance(Vec3 u, Vec3 v) {
        double cos = Math.max(-1.0, Math.min(1.0, u.dot(v)));
        return Math.toDegrees(Math.acos(cos));
    }

    public static double angularSize(double radius, double distance) {
        return Math.toDegrees(2 * Math.atan(radius / distance));
    }

    public static double radiusForAngularSize(double sizeDeg, double distance) {
        return distance * Math.tan(Math.toRadians(sizeDeg) / 2);
    }

    public static Vec3 directionAt(Vec3 forward, double dDeg, double thetaDeg) {
        double d = Math.toRadians(dDeg);
        double theta = Math.toRadians(thetaDeg);

        Vec3 right = new Vec3(-forward.z(), 0, forward.x()).normalized();
        Vec3 up = right.cross(forward);
        Vec3 side = right.times(Math.cos(theta)).plus(up.times(Math.sin(theta)));

        return forward.times(Math.cos(d)).plus(side.times(Math.sin(d)));
    }

    public static double verticalFov(double horizontalDeg, double aspect) {
        double halfWidth = Math.tan(Math.toRadians(horizontalDeg) / 2);
        return Math.toDegrees(2 * Math.atan(halfWidth / aspect));
    }
}