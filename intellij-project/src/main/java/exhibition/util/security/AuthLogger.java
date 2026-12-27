package exhibition.util.security;

public final class AuthLogger {
   public static final boolean debugEnabled = Boolean.getBoolean("exhibition.debug");

   public AuthLogger() {
   }

   public static boolean isDebugEnabled() {
      return debugEnabled;
   }

   public static void debugAuth(String var0) {
   }

   public static void errorAuth(String var0) {
   }

   public static void debugIrc(String var0) {
   }

   public static void errorIrc(String var0) {
   }
}
