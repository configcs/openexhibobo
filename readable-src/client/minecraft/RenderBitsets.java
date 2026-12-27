package client.minecraft;

import java.util.BitSet;
import net.minecraft.src.Config;

public class RenderBitsets {
   public static boolean enabled;
   public static final BitSet bitSet = new BitSet();
   public static final BitSet bitSet_2 = new BitSet();

   public static boolean isEnabled() {
      return enabled && !Shaders.isShadowPass;
   }

   public static void updateEnabled() {
      enabled = Config.getGameSettings().smartAnimations;
   }

   public static void markSpriteUsed(int var0) {
      if (var0 >= 0) {
         bitSet.set(var0);
      }

   }

   public static void processBitSet(BitSet var0) {
      if (var0 != null) {
         bitSet.or(var0);
      }

   }

   public static boolean matches(int var0) {
      return var0 >= 0 && bitSet.get(var0);
   }

   public static void clearUsedSprites() {
      bitSet.clear();
   }

   public static void markTextureBound(int var0) {
      if (var0 >= 0) {
         bitSet_2.set(var0);
      }

   }

   public static boolean matches_2(int var0) {
      return var0 >= 0 && bitSet_2.get(var0);
   }

   public static void clearBoundTextures() {
      bitSet_2.clear();
   }
}
