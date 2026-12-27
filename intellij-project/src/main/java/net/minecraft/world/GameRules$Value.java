package net.minecraft.world;

public class GameRules$Value {
   public String valueString;
   public boolean valueBoolean;
   public int valueInteger;
   public double valueDouble;
   public final GameRules$ValueType type;

   public GameRules$Value(String var1, GameRules$ValueType var2) {
      this.type = var2;
      this.setValue(var1);
   }

   public void setValue(String var1) {
      this.valueString = var1;
      if (var1 != null) {
         if (var1.equals("false")) {
            this.valueBoolean = false;
            return;
         }

         if (var1.equals("true")) {
            this.valueBoolean = true;
            return;
         }
      }

      this.valueBoolean = Boolean.parseBoolean(var1);
      this.valueInteger = this.valueBoolean ? 1 : 0;

      try {
         this.valueInteger = Integer.parseInt(var1);
      } catch (NumberFormatException var4) {
      }

      try {
         this.valueDouble = Double.parseDouble(var1);
      } catch (NumberFormatException var3) {
      }

   }

   public String getString() {
      return this.valueString;
   }

   public boolean getBoolean() {
      return this.valueBoolean;
   }

   public int getInt() {
      return this.valueInteger;
   }

   public GameRules$ValueType getType() {
      return this.type;
   }
}
