package net.minecraft.client.audio;

public enum ISound$AttenuationType {
   NONE(0),
   LINEAR(2);

   public final int type;
   public static final ISound$AttenuationType[] $VALUES = l();

   ISound$AttenuationType(int arg2) {
      this.type = arg2;
   }

   public int getTypeInt() {
      return this.type;
   }

   public static ISound$AttenuationType[] l() {
      return new ISound$AttenuationType[]{NONE, LINEAR};
   }
}
