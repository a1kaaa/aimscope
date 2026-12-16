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
}