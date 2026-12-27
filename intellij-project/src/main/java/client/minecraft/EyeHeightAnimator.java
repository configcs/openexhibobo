package client.minecraft;

import net.minecraft.client.entity.EntityPlayerSP;

public final class EyeHeightAnimator {
   public static final float DEFAULT_EYE_HEIGHT = 1.62F;
   public static final float SNEAKING_EYE_HEIGHT = 1.54F;
   public static float currentEyeHeight = 1.62F;
   public static float previousEyeHeight = 1.62F;

   public EyeHeightAnimator() {
   }

   public static void updateEyeHeight(boolean var0) {
      previousEyeHeight = currentEyeHeight;
      if (!var0) {
         currentEyeHeight = 1.62F;
      } else {
         EntityPlayerSP var2 = MinecraftHolder.mc.thePlayer;
         if (var2 == null) {
            currentEyeHeight = 1.62F;
         } else {
            if (var2.isSneaking()) {
               currentEyeHeight = 1.54F;
            }

            if (currentEyeHeight < 1.62F) {
               float var3 = 1.62F - currentEyeHeight;
               var3 *= 0.4F;
               currentEyeHeight = 1.62F - var3;
            }

            currentEyeHeight = 1.62F;
         }
      }
   }

   public static float getInterpolatedEyeHeight(float var0) {
      return previousEyeHeight + (currentEyeHeight - previousEyeHeight) * var0;
   }

   public static void reset() {
      currentEyeHeight = 1.62F;
      previousEyeHeight = 1.62F;
   }
}
