package net.minecraft.block;

public class Block$SoundType {
   public final String soundName;
   public final float P;
   public final float u;

   public Block$SoundType(String var1, float var2, float var3) {
      this.soundName = var1;
      this.P = var2;
      this.u = var3;
   }

   public float v() {
      return this.P;
   }

   public float M() {
      return this.u;
   }

   public String getBreakSound() {
      return "dig." + this.soundName;
   }

   public String getStepSound() {
      return "step." + this.soundName;
   }

   public String getPlaceSound() {
      return this.getBreakSound();
   }
}
