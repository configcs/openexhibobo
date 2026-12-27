package net.minecraft.util;

public enum EnumWorldBlockLayer {
   SOLID("Solid"),
   CUTOUT_MIPPED("Mipped Cutout"),
   CUTOUT("Cutout"),
   TRANSLUCENT("Translucent");

   public final String layerName;

   EnumWorldBlockLayer(String arg2) {
      this.layerName = arg2;
   }

   @Override
   public String toString() {
      return this.layerName;
   }
}
