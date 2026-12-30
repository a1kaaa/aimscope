package aimscope.client.core;

// Les performances, recalculées toutes les secondes
public final class FrameStats {
    private int frames;
    private double total; // en secondes
    private double worst; // l'image la plus longue

    // Le résultat de la dernière seconde complète
    private double fps;
    private double worstMs;

    public void frame(double dt) {
        frames++;
        total += dt;
        worst = Math.max(worst, dt);

        if (total >= 1) {
            fps = frames / total;
            worstMs = worst * 1000;
            frames = 0;
            total = 0;
            worst = 0;
        }
    }

    public double fps() {
        return fps;
    }

    public double worstMs() {
        return worstMs;
    }
}