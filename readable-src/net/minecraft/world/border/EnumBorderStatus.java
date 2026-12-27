package net.minecraft.world.border;

public enum EnumBorderStatus {
   GROWING((int)200058700478611328L),
   SHRINKING((int)-3390267812726493136L),
   STATIONARY((int)6476141921602412799L);

   public final int id;

   EnumBorderStatus(int arg2) {
      this.id = arg2;
   }

   public int getID() {
      return this.id;
   }
}
