public class TestAuth {
    public static void main(String[] args) throws Exception {
        Class<?> oc = Class.forName("o");
        Object inst = oc.getDeclaredConstructor().newInstance();
        Object gd = oc.getMethod("S", String.class, String.class).invoke(inst, "testuser", "testpass");
        Class<?> gdc = gd.getClass();
        System.out.println("GD class=" + gdc.getName());
        System.out.println("X=" + gdc.getField("X").getBoolean(gd));
        System.out.println("j=" + gdc.getField("j").getInt(gd));
        System.out.println("n=" + gdc.getField("n").getBoolean(gd));
        System.out.println("K()=" + gdc.getMethod("K").invoke(gd));
    }
}