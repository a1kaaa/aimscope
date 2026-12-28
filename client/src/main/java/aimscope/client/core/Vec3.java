package aimscope.client.core;

public record Vec3(double x, double y, double z) {

    // Produit scalaire
    public double dot(Vec3 other) {
        return x * other.x() + y * other.y() + z * other.z();
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public Vec3 normalized() {
        double l =  length();
        return new Vec3(x / l, y / l, z / l);
    }

    public Vec3 plus(Vec3 other) {
        return new Vec3(x + other.x(), y + other.y(), z + other.z());
    }

    public Vec3 times(double k) {
        return new Vec3(x * k, y * k, z * k);
    }

    public Vec3 cross(Vec3 other) {
        return new Vec3(y * other.z() - z * other.y(), z * other.x() - x * other.z(), x * other.y() - y * other.x());
    }
}
