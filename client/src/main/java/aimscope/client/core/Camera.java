package aimscope.client.core;

public class Camera {
    private static final double PITCH_LIMIT = 89.0;
    private double yaw;
    private double pitch;

    public void applyMouse(double dxCounts, double dyCounts, double degreesPerCount) {
        yaw = yaw - dxCounts * degreesPerCount;
        pitch = pitch - dyCounts * degreesPerCount;
        pitch = Math.clamp(pitch, -PITCH_LIMIT, PITCH_LIMIT);
    }

    public double getYaw() {
        return yaw;
    }

    public double getPitch() {
        return pitch;
    }

    public Vec3 direction() {
        return Angles.directionFromAngles(yaw, pitch);
    }
}
