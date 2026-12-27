package aimscope.client.core;

// Cible sphere kovaaks ahah !! Joueur toujours à l'origine (0, 0, 0)
public record Target(Vec3 center, double radius) {

    // Taille apparente W, en degrés
    public double angularSize() {
        return Angles.angularSize(radius, center.length());
    }

    // Touché si l'écart entre la visée et le centre est plus petit que la moitié de la taille apparente
    public boolean isHit(Vec3 aim) {
        return Angles.angularDistance(aim, center.normalized()) <= angularSize() / 2;
    }
}