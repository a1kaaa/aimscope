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
}
