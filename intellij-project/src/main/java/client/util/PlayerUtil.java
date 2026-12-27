package client.util;

import client.minecraft.MinecraftHolder;
import client.minecraft.ViaLoadingBase;
import client.module.player.ViaVersionFix;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import lombok.Generated;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public final class PlayerUtil implements MinecraftHolder {
   public static final String UTILITY_CLASS_ERROR = "This is a utility class and cannot be instantiated";

   public static boolean isSprintingInWater() {
      return isHeadInWater() && mc.thePlayer.isSprinting() && mc.thePlayer.isInWater() && isBoundingBoxInWater() && !isHeadBlocked();
   }

   public static boolean isSwimming() {
      return !mc.isSingleplayer() && ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_13) && (isSprintingInWater() || ViaVersionFix.hasLimitedClearance() && !mc.thePlayer.isInWater());
   }

   public static boolean matches(double var0, double var2, double var4) {
      if (mc.theWorld == null) {
         return false;
      } else {
         BlockPos var6 = new BlockPos(net.minecraft.util.MathHelper.floorDouble(var0), net.minecraft.util.MathHelper.floorDouble(var2), net.minecraft.util.MathHelper.floorDouble(var4));
         return mc.theWorld.getBlockState(var6).getBlock().getMaterial() == Material.water;
      }
   }

   public static boolean isBoundingBoxInWater() {
      if (mc.thePlayer == null) {
         return false;
      } else {
         AxisAlignedBB var0 = mc.thePlayer.getEntityBoundingBox();
         return isAxisAlignedBB(var0);
      }
   }

   public static boolean isHeadBlocked() {
      int var1 = (int)mc.thePlayer.posX;
      int var2 = (int)(mc.thePlayer.posY + (double)2.0F);
      int var3 = (int)mc.thePlayer.posZ;
      BlockPos var4 = new BlockPos(var1, var2, var3);
      return !mc.theWorld.isAirBlock(var4) && mc.theWorld.getBlockState(var4).getBlock().getMaterial() != Material.water && mc.theWorld.getBlockState(var4).getBlock().getMaterial() != Material.lava;
   }

   public static boolean isHeadInWater() {
      if (mc.thePlayer != null && mc.thePlayer.worldObj != null) {
         double var0 = (double)mc.thePlayer.getEyeHeight();
         double var2 = mc.thePlayer.posX;
         double var4 = mc.thePlayer.posY + var0;
         double var6 = mc.thePlayer.posZ;
         BlockPos var8 = new BlockPos(net.minecraft.util.MathHelper.floorDouble(var2), net.minecraft.util.MathHelper.floorDouble(var4), net.minecraft.util.MathHelper.floorDouble(var6));
         return mc.theWorld.getBlockState(var8).getBlock().getMaterial() == Material.water;
      } else {
         return false;
      }
   }

   public static boolean isAxisAlignedBB(AxisAlignedBB var0) {
      double[][] var2 = new double[][]{{var0.minX, var0.minY, var0.minZ}, {var0.minX, var0.minY, var0.maxZ}, {var0.minX, var0.maxY, var0.minZ}, {var0.minX, var0.maxY, var0.maxZ}, {var0.maxX, var0.minY, var0.minZ}, {var0.maxX, var0.minY, var0.maxZ}, {var0.maxX, var0.maxY, var0.minZ}, {var0.maxX, var0.maxY, var0.maxZ}};
      int var4 = var2.length;
      int var5 = 0;
      if (var5 < var4) {
         double[] var6 = var2[var5];
         if (!matches(var6[0], var6[1], var6[2])) {
            return false;
         }

         ++var5;
      }

      return true;
   }

   @Generated
   public PlayerUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
