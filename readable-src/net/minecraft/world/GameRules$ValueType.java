package net.minecraft.world;

public enum GameRules$ValueType {
   ANY_VALUE,
   BOOLEAN_VALUE,
   NUMERICAL_VALUE;

   public static final GameRules$ValueType[] $VALUES = l();

   public static GameRules$ValueType[] l() {
      return new GameRules$ValueType[]{ANY_VALUE, BOOLEAN_VALUE, NUMERICAL_VALUE};
   }
}
