package net.minecraft.command;

public enum CommandResultStats$Type {
   SUCCESS_COUNT(0, "SuccessCount"),
   AFFECTED_BLOCKS(1, "AffectedBlocks"),
   AFFECTED_ENTITIES(2, "AffectedEntities"),
   AFFECTED_ITEMS(3, "AffectedItems"),
   QUERY_RESULT(4, "QueryResult");

   final int typeID;
   final String typeName;
   public static final CommandResultStats$Type[] $VALUES = V();

   CommandResultStats$Type(int arg2, String arg3) {
      this.typeID = arg2;
      this.typeName = arg3;
   }

   public int getTypeID() {
      return this.typeID;
   }

   public String getTypeName() {
      return this.typeName;
   }

   public static String[] getTypeNames() {
      String[] var1 = new String[values().length];
      int var2 = 0;
      CommandResultStats$Type[] var3 = values();
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         CommandResultStats$Type var6 = var3[var5];
         var1[var2++] = var6.getTypeName();
         var5++;
      }

      return var1;
   }

   public static CommandResultStats$Type getTypeByName(String var0) {
      CommandResultStats$Type[] var2 = values();
      int var3 = var2.length;
      int var4 = 0;
      if (var4 < var3) {
         CommandResultStats$Type var5 = var2[var4];
         if (var5.getTypeName().equals(var0)) {
            return var5;
         }

         var4++;
      }

      return null;
   }

   public static CommandResultStats$Type[] V() {
      return new CommandResultStats$Type[]{SUCCESS_COUNT, AFFECTED_BLOCKS, AFFECTED_ENTITIES, AFFECTED_ITEMS, QUERY_RESULT};
   }
}
