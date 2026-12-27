package net.minecraft.network.play.server;

public enum S45PacketTitle$Type {
   TITLE,
   SUBTITLE,
   TIMES,
   CLEAR,
   RESET;

   public static final S45PacketTitle$Type[] $VALUES = d();

   public static S45PacketTitle$Type byName(String var0) {
      S45PacketTitle$Type[] var2 = values();
      int var3 = var2.length;
      int var4 = 0;
      if (var4 < var3) {
         S45PacketTitle$Type var5 = var2[var4];
         if (var5.name().equalsIgnoreCase(var0)) {
            return var5;
         }

         var4++;
      }

      return TITLE;
   }

   public static String[] getNames() {
      String[] var1 = new String[values().length];
      int var2 = 0;
      S45PacketTitle$Type[] var3 = values();
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         S45PacketTitle$Type var6 = var3[var5];
         var1[var2++] = var6.name().toLowerCase();
         var5++;
      }

      return var1;
   }

   public static S45PacketTitle$Type[] d() {
      return new S45PacketTitle$Type[]{TITLE, SUBTITLE, TIMES, CLEAR, RESET};
   }
}
