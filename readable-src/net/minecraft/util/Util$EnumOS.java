package net.minecraft.util;

public enum Util$EnumOS {
   LINUX,
   SOLARIS,
   WINDOWS,
   OSX,
   UNKNOWN;

   public static final Util$EnumOS[] $VALUES = G();

   public static Util$EnumOS[] G() {
      return new Util$EnumOS[]{LINUX, SOLARIS, WINDOWS, OSX, UNKNOWN};
   }
}
