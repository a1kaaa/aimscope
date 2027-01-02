package aimscope.client.capture;

import static java.lang.foreign.MemoryLayout.PathElement.groupElement;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.nio.file.Path;

// Appelle les fonctions C d'aimcap.dll
public final class NativeCapture implements MouseSource {
    private static final int CAPACITY = 4096;

    private static final StructLayout SAMPLE = MemoryLayout.structLayout(
            JAVA_LONG.withName("qpc"),
            JAVA_INT.withName("dx"),
            JAVA_INT.withName("dy"),
            JAVA_INT.withName("buttons"),
            JAVA_INT.withName("flags")
            );

    private static final VarHandle QPC = field("qpc");
    private static final VarHandle DX = field("dx");
    private static final VarHandle DY = field("dy");
    private static final VarHandle BUTTONS = field("buttons");

    private final MethodHandle stop;
    private final MethodHandle read;
    private final MethodHandle now;
    private final MethodHandle dropped;

    // Mémoire hors de Java, où le C écrit
    private final MemorySegment samples = Arena.global().allocate(SAMPLE, CAPACITY);
    private final double ticksPerMs;

    public NativeCapture(Path dll) {
        SymbolLookup library = SymbolLookup.libraryLookup(dll, Arena.global());
        MethodHandle start = function(library, "aimcap_start", FunctionDescriptor.of(JAVA_INT));
        stop = function(library, "aimcap_stop", FunctionDescriptor.ofVoid());
        read = function(library, "aimcap_read", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT));
        now = function(library, "aimcap_now", FunctionDescriptor.of(JAVA_LONG));
        dropped = function(library, "aimcap_dropped", FunctionDescriptor.of(JAVA_LONG));
        MethodHandle frequency = function(library, "aimcap_qpc_frequency", FunctionDescriptor.of(JAVA_LONG));

        ticksPerMs = callLong(frequency) / 1000.0;
        if (callInt(start) != 0) {
            throw new IllegalStateException("aimcap_start a échoué");
        }
    }

    private static VarHandle field(String name) {
        return SAMPLE.arrayElementVarHandle(groupElement(name));
    }

    // Transforme une fonction C en méthode appelable depuis Java
    private static MethodHandle function(SymbolLookup library, String name, FunctionDescriptor types) {
        return Linker.nativeLinker().downcallHandle(library.findOrThrow(name), types);
    }

    private static int callInt(MethodHandle function) {
        try {
            return (int) function.invokeExact();
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    private static long callLong(MethodHandle function) {
        try {
            return (long) function.invokeExact();
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public int read() {
        try {
            return (int) read.invokeExact(samples, CAPACITY);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public double time(int i) {
        return (long) QPC.get(samples, 0L, (long) i) / ticksPerMs;
    }

    @Override
    public int dx(int i) {
        return (int) DX.get(samples, 0L, (long) i);
    }

    @Override
    public int dy(int i) {
        return (int) DY.get(samples, 0L, (long) i);
    }

    @Override
    public boolean isShot(int i) {
        return ((int) BUTTONS.get(samples, 0L, (long) i) & LEFT_DOWN) != 0;
    }

    @Override
    public double now() {
        return callLong(now) / ticksPerMs;
    }

    @Override
    public long dropped() {
        return callLong(dropped);
    }

    @Override
    public String name() {
        return "aimcap";
    }

    @Override
    public void close() {
        try {
            stop.invokeExact();
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}