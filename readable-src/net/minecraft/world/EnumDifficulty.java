package net.minecraft.world;

public enum EnumDifficulty {
   PEACEFUL(0, "options.difficulty.peaceful"),
   EASY(1, "options.difficulty.easy"),
   NORMAL(2, "options.difficulty.normal"),
   HARD(3, "options.difficulty.hard");

   public static final EnumDifficulty[] difficultyEnums = new EnumDifficulty[values().length];
   public final int difficultyId;
   public final String difficultyResourceKey;

   EnumDifficulty(int arg2, String arg3) {
      this.difficultyId = arg2;
      this.difficultyResourceKey = arg3;
   }

   public int getDifficultyId() {
      return this.difficultyId;
   }

   public static EnumDifficulty getDifficultyEnum(int var0) {
      return difficultyEnums[var0 % difficultyEnums.length];
   }

   public String getDifficultyResourceKey() {
      return this.difficultyResourceKey;
   }

   static {
      for (EnumDifficulty var9 : values()) {
         difficultyEnums[var9.difficultyId] = var9;
      }
   }
}
