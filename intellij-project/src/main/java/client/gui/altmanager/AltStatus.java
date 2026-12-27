package client.gui.altmanager;

public enum AltStatus {
   Working("§aWorking"),
   TempBan("§6Temp Banned"),
   Banned("§cBanned"),
   Unchecked("§eUnchecked"),
   NotWorking("§4Not Working");

   public final String displayName;
   public static final AltStatus[] altStatusArray = getAltStatusArray();

   AltStatus(String arg2) {
      this.displayName = arg2;
   }

   public String getText() {
      return this.displayName;
   }

   public static AltStatus[] getAltStatusArray() {
      return new AltStatus[]{Working, TempBan, Banned, Unchecked, NotWorking};
   }
}
