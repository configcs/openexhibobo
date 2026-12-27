package client.module;

public class LegacyCategory {
   public static LegacyCategory legacyCategory = new LegacyCategory("Combat");
   public static LegacyCategory legacyCategory_2 = new LegacyCategory("Player");
   public static LegacyCategory legacyCategory_3 = new LegacyCategory("Movement");
   public static LegacyCategory legacyCategory_4 = new LegacyCategory("Visuals");
   public static LegacyCategory legacyCategory_5 = new LegacyCategory("Other");
   public static LegacyCategory legacyCategory_6 = new LegacyCategory("Minigames / Fun");
   String name;

   public LegacyCategory(String var1) {
      this.name = var1;
   }

   public String getText() {
      return this.name;
   }

   public static LegacyCategory[] getLegacyCategoryArray() {
      return new LegacyCategory[]{legacyCategory, legacyCategory_2, legacyCategory_3, legacyCategory_4, legacyCategory_5, legacyCategory_6};
   }
}
