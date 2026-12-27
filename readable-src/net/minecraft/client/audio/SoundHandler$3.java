package net.minecraft.client.audio;

// $VF: synthetic class
public class SoundHandler$3 {
   static final int[] q = new int[SoundList$SoundEntry$Type.values().length];

   static {
      try {
         q[SoundList$SoundEntry$Type.FILE.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         q[SoundList$SoundEntry$Type.SOUND_EVENT.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }
   }
}
