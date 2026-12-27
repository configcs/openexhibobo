package client.minecraft;

import client.module.player.ViaVersionFix;
import client.util.MathUtil;
import client.util.PlayerUtil;
import client.util.ProtocolVersionUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.AxisAlignedBB;

public class PlayerEyeHeightHelper implements MinecraftHolder {
   public static float eyeHeight;
   public static float prevEyeHeight;
   public static boolean isInitialized = false;
   public static boolean isSneakKeyForced = false;
   public static long lastUpdateTime = System.nanoTime();

   public static void applyWaterSneakGravity() {
      EntityPlayerSP var10000 = mc.thePlayer;
      var10000.motionY -= (double)0.04F;
   }

   public static boolean isFlying() {
      return mc.thePlayer == null ? false : mc.thePlayer.capabilities.isFlying;
   }

   public static boolean shouldPushOutOfBlocks() {
      return !mc.isSingleplayer() && ProtocolVersionUtil.isAtLeast1_13() && mc.thePlayer.isSneaking();
   }

   public static void updateEyeHeight() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         long var0 = System.nanoTime();
         float var2 = (float)(var0 - lastUpdateTime) / 1.0E9F;
         lastUpdateTime = var0;
         var2 = Math.min(var2, 0.05F);
         float var3 = 1.62F;
         if (!isInitialized) {
            eyeHeight = var3;
            prevEyeHeight = eyeHeight;
            isInitialized = true;
         } else {
            float var4 = !PlayerUtil.isSwimming() && !PlayerUtil.isSprintingInWater() ? (ProtocolVersionUtil.isAtMost1_8() ? 1.54F : (ProtocolVersionUtil.isAtMost1_13_2() ? 1.54F : 1.27F)) : 0.45F;
            float var5 = PlayerUtil.isSwimming() ? 0.06F : (ProtocolVersionUtil.isAtMost1_8() ? 0.154F : (ProtocolVersionUtil.isAtMost1_13_2() ? 0.154F : 0.127F));
            prevEyeHeight = eyeHeight;
            Float var6 = !PlayerUtil.isSwimming() && !PlayerUtil.isSprintingInWater() && !ViaVersionFix.isCrouching() && !mc.thePlayer.isSneaking() ? (eyeHeight < var3 ? var3 : null) : var4;
            if (var6 != null) {
               eyeHeight = MathUtil.lerp(eyeHeight, var6, 100.0F * var5 * var2);
            }

         }
      }
   }

   public static void updatePlayerHeight() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         boolean var1 = ViaVersionFix.isCrouching() || mc.thePlayer.isSneaking();
         float var2 = !PlayerUtil.isSwimming() && !PlayerUtil.isSprintingInWater() ? (var1 && ProtocolVersionUtil.isAtMost1_8() ? 1.8F : (var1 && ProtocolVersionUtil.isAtMost1_13_2() ? 1.65F : (mc.thePlayer.isSneaking() ? 1.5F : 1.8F))) : 0.6F;
         double var3 = (double)mc.thePlayer.width / (double)2.0F;
         AxisAlignedBB var5 = mc.thePlayer.getEntityBoundingBox();
         AxisAlignedBB var6 = new AxisAlignedBB(mc.thePlayer.posX - var3, var5.minY, mc.thePlayer.posZ - var3, mc.thePlayer.posX + var3, var5.minY + (double)mc.thePlayer.height, mc.thePlayer.posZ + var3);
         AxisAlignedBB var7 = new AxisAlignedBB(var5.minX, var5.minY + 0.9, var5.minZ, var5.minX + 0.6, var5.minY + 1.8, var5.minZ + 0.6);
         mc.thePlayer.setEntityBoundingBox(var6);
         mc.thePlayer.height = var2;
         if (ProtocolVersionUtil.isAtLeast1_9() && ViaVersionFix.isCrouching() && mc.thePlayer.onGround && !mc.theWorld.getCollisionBoxes(var7).isEmpty() && !PlayerUtil.isSwimming()) {
            mc.gameSettings.keyBindSneak.O(true);
            isSneakKeyForced = true;
         }

         if (mc.theWorld.getCollisionBoxes(var7).isEmpty() && isSneakKeyForced) {
            if (!ViaVersionFix.isCrouching() && !GameSettings.isKeyDown(mc.gameSettings.keyBindSneak)) {
               mc.gameSettings.keyBindSneak.O(false);
            }

            isSneakKeyForced = false;
         }

      }
   }
}
