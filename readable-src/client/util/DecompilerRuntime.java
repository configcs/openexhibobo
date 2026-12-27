package client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Helper inserted by the decompilation cleanup pass to make raw/array loops compile. */
public final class DecompilerRuntime {
    private DecompilerRuntime() {}

    private static List<Boolean> list(boolean[] a) { List<Boolean> l = new ArrayList<>(a.length); for (boolean v : a) l.add(v); return l; }
    private static List<Byte> list(byte[] a) { List<Byte> l = new ArrayList<>(a.length); for (byte v : a) l.add(v); return l; }
    private static List<Character> list(char[] a) { List<Character> l = new ArrayList<>(a.length); for (char v : a) l.add(v); return l; }
    private static List<Short> list(short[] a) { List<Short> l = new ArrayList<>(a.length); for (short v : a) l.add(v); return l; }
    private static List<Integer> list(int[] a) { List<Integer> l = new ArrayList<>(a.length); for (int v : a) l.add(v); return l; }
    private static List<Long> list(long[] a) { List<Long> l = new ArrayList<>(a.length); for (long v : a) l.add(v); return l; }
    private static List<Float> list(float[] a) { List<Float> l = new ArrayList<>(a.length); for (float v : a) l.add(v); return l; }
    private static List<Double> list(double[] a) { List<Double> l = new ArrayList<>(a.length); for (double v : a) l.add(v); return l; }

    public static Iterable<Boolean> asIterable(boolean[] a) { return list(a); }
    public static Iterable<Byte> asIterable(byte[] a) { return list(a); }
    public static Iterable<Character> asIterable(char[] a) { return list(a); }
    public static Iterable<Short> asIterable(short[] a) { return list(a); }
    public static Iterable<Integer> asIterable(int[] a) { return list(a); }
    public static Iterable<Long> asIterable(long[] a) { return list(a); }
    public static Iterable<Float> asIterable(float[] a) { return list(a); }
    public static Iterable<Double> asIterable(double[] a) { return list(a); }

    @SuppressWarnings("unchecked")
    public static <T> Iterable<T> asIterable(Object o) {
        if (o instanceof Iterable) return (Iterable<T>) o;
        if (o instanceof Object[]) return (Iterable<T>) Arrays.asList((Object[]) o);
        if (o == null) return Collections.emptyList();
        if (o.getClass().isArray()) {
            int n = Array.getLength(o);
            List<T> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add((T) Array.get(o, i));
            return l;
        }
        return Collections.singletonList((T) o);
    }

    public static RuntimeException sneakyThrow(Throwable t) {
        DecompilerRuntime.<RuntimeException>throwUnchecked(t);
        return new RuntimeException(t);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void throwUnchecked(Throwable t) throws T {
        throw (T) t;
    }
}
