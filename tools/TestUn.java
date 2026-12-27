public class TestUn {
    public static void main(String[] args) throws Exception {
        Class<?> c = Class.forName("Un");
        Object[] o = new Object[0];
        c.getMethod("E", String.class).invoke(null, "E-TEST");
        c.getMethod("A", String.class).invoke(null, "A-TEST");
        c.getMethod("F", String.class).invoke(null, "F-TEST");
        c.getMethod("e", String.class).invoke(null, "e-TEST");
        System.out.println("CALLED_ALL_LOG_METHODS");
    }
}