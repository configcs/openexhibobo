package net.minecraft.client.audio;

public enum SoundList$SoundEntry$Type {
   FILE("file"),
   SOUND_EVENT("event");

   public final String Z;
   public static final SoundList$SoundEntry$Type[] $VALUES = y();

   SoundList$SoundEntry$Type(String arg2) {
      this.Z = arg2;
   }

   public static SoundList$SoundEntry$Type getType(String var0) {
      for (SoundList$SoundEntry$Type var5 : values()) {
         if (var5.Z.equals(var0)) {
            return var5;
         }
      }

      return null;
   }

   public static SoundList$SoundEntry$Type[] y() {
      return new SoundList$SoundEntry$Type[]{FILE, SOUND_EVENT};
   }
}
