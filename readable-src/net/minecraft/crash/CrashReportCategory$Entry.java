package net.minecraft.crash;

public class CrashReportCategory$Entry {
   public final String Q;
   public final String value;

   public CrashReportCategory$Entry(String var1, Object var2) {
      this.Q = var1;
      if (var2 == null) {
         this.value = "~~NULL~~";
      } else if (var2 instanceof Throwable) {
         Throwable var4 = (Throwable)var2;
         this.value = "~~ERROR~~ " + var4.getClass().getSimpleName() + ": " + var4.getMessage();
      } else {
         this.value = var2.toString();
      }

   }

   public String i() {
      return this.Q;
   }

   public String getValue() {
      return this.value;
   }
}
