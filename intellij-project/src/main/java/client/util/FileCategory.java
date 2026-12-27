package client.util;

public enum FileCategory {
   ModuleJars("Plugins"),
   Configs("Configs"),
   Other("Other");

   public final String displayName;

   FileCategory(String arg2) {
      this.displayName = arg2;
   }

   public String getText() {
      return this.displayName;
   }
}
