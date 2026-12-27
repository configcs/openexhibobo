import exhibition.util.security.AuthLogger;
public class TestUnNew {
    public static void main(String[] args) throws Exception {
        AuthLogger.debugAuth("AUTH DEBUG SHOULD BE SILENT");
        AuthLogger.errorAuth("AUTH ERROR SHOULD BE SILENT");
        System.out.println("logger no-op ok");
    }
}
