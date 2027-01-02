package aimscope.client.capture;

import java.nio.file.Path;

// D'où viennent les mouvements et les clics : aimcap.dll, ou GLFW si elle manque
public interface MouseSource extends AutoCloseable {
    int LEFT_DOWN = 0x0001; // appui sur le bouton gauche, même valeur que Windows

    int read(); // va chercher les nouveaux échantillons et renvoie leur nombre

    // L'échantillon i de la dernière lecture
    double time(int i); // en ms, sur la même horloge que now()

    int dx(int i);

    int dy(int i);

    boolean isShot(int i);

    double now(); // en ms

    long dropped(); // échantillons perdus

    String name();

    @Override
    void close();

    static MouseSource open(long window) {
        Path dll = Path.of(System.getProperty("aimscope.native.dir", "."), "aimcap.dll");
        try {
            return new NativeCapture(dll);
        } catch (RuntimeException e) {
            System.err.println("aimcap indisponible, la souris passe par GLFW : " + e.getMessage());
            return new GlfwCapture(window);
        }
    }
}
