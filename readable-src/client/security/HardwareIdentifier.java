package client.security;

public interface HardwareIdentifier {
   String UNKNOWN = "unknown";

   default String normalizeIdentifier(String var1) {
      return var1.equals(UNKNOWN) ? "" : var1.trim();
   }
}
