package net.minecraft.world;

import net.minecraft.world.border.WorldBorder;

public class WorldProviderHell$1 extends WorldBorder {
   WorldProviderHell$1(WorldProviderHell var1) {
   }

   public double getCenterX() {
      return super.getCenterX() / (double)8.0F;
   }

   public double getCenterZ() {
      return super.getCenterZ() / (double)8.0F;
   }
}
