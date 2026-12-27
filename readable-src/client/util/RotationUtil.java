package client.util;

import client.minecraft.MinecraftHolder;
import exhibition.Client;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;

public class RotationUtil {
   public static float[] getAmountArrayForEntityLivingBase(EntityLivingBase var0) {
      double var1 = var0.posX;
      double var3 = var0.posZ;
      double var5 = var0.posY + (double)(var0.getEyeHeight() / 2.0F);
      return computeAmountArray_2(var1, var3, var5);
   }

   public static void setRotation(float var0, float var1) {
      Client.silentRotationHandler.setRotation(new float[]{var0, var1});
   }

   public static void setRotation(float[] var0) {
      Client.silentRotationHandler.setRotation(var0);
   }

   public static float[] getAmountArray() {
      return Client.silentRotationHandler.amountArray;
   }

   public static boolean isSilentRotationActive() {
      return Client.silentRotationHandler.ticksRemaining != 0;
   }

   public static float[] getAmountArrayForBlockPos(BlockPos var0) {
      double var1 = (double)var0.getX();
      double var3 = (double)var0.getZ();
      double var5 = (double)var0.getY();
      return computeAmountArray_2(var1, var3, var5);
   }

   public static MovingObjectPosition computeMovingObjectPosition(double var0, float var2, float var3) {
      Vec3 var4 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var5 = computeVec3(var2, var3);
      Vec3 var6 = var4.addVector(var5.xCoord * var0, var5.yCoord * var0, var5.zCoord * var0);
      MovingObjectPosition var7 = MinecraftHolder.mc.theWorld.rayTraceBlocks(var4, var6, false, false, false);
      return var7 != null && var7.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK ? var7 : null;
   }

   public static Vec3 computeVec3(float var0, float var1) {
      float var2 = net.minecraft.util.MathHelper.cos(-var0 * ((float)Math.PI / 180F) - (float)Math.PI);
      float var3 = net.minecraft.util.MathHelper.sin(-var0 * ((float)Math.PI / 180F) - (float)Math.PI);
      float var4 = -net.minecraft.util.MathHelper.cos(-var1 * ((float)Math.PI / 180F));
      float var5 = net.minecraft.util.MathHelper.sin(-var1 * ((float)Math.PI / 180F));
      return new Vec3((double)(var3 * var4), (double)var5, (double)(var2 * var4));
   }

   public static boolean matches(float var0, BlockPos var1) {
      return matches(var0, (double)var1.getX(), (double)var1.getZ());
   }

   public static boolean matches(float var0, Entity var1) {
      return matches(var0, var1.posX, var1.posZ);
   }

   public static boolean matches(float var0, double var1, double var3) {
      return isEntity(MinecraftHolder.mc.thePlayer, var0, var1, var3);
   }

   public static boolean isEntity(Entity var0, float var1, double var2, double var4) {
      var1 = (float)((double)var1 * (double)0.5F);
      double var6 = net.minecraft.util.MathHelper.wrapAngleTo180_double((double)((var0.rotationYaw - getYawTo(var2, var4)) % 360.0F));
      if (var6 > (double)0.0F) {
         if (var6 < (double)var1) {
            return true;
         }
      } else if (var6 > (double)(-var1)) {
         return true;
      }

      return false;
   }

   public static float getYawTo(double var0, double var2) {
      return (float)(Math.atan2(var0 - MinecraftHolder.mc.thePlayer.posX, var2 - MinecraftHolder.mc.thePlayer.posZ) * (double)57.29578F * (double)-1.0F);
   }

   public static boolean isBlockPos(BlockPos var0, double var1) {
      float[] var3 = getAmountArrayForBlockPos(var0);
      Vec3 var4 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
      float var5 = -var3[0] * ((float)Math.PI / 180F);
      float var6 = -var3[1] * ((float)Math.PI / 180F);
      float var7 = net.minecraft.util.MathHelper.cos(var5 - (float)Math.PI);
      float var8 = net.minecraft.util.MathHelper.sin(var5 - (float)Math.PI);
      float var9 = -net.minecraft.util.MathHelper.cos(var6);
      Vec3 var10 = new Vec3((double)(var8 * var9), (double)net.minecraft.util.MathHelper.sin(var6), (double)(var7 * var9));
      Block var11 = MinecraftHolder.mc.theWorld.getBlockState(var0).getBlock();
      IBlockState var12 = MinecraftHolder.mc.theWorld.getBlockState(var0);
      if (var11 != null && var12 != null) {
         AxisAlignedBB var13 = var11.getCollisionBoundingBox(MinecraftHolder.mc.theWorld, var0, var12);
         if (var13 != null) {
            Vec3 var14 = var4.addVector(var10.xCoord * var1, var10.yCoord * var1, var10.zCoord * var1);
            MovingObjectPosition var15 = var13.calculateIntercept(var4, var14);
            if (var15 != null) {
               return true;
            }
         }
      }

      return false;
   }

   public static float wrapRelativeTo(float var0, float var1) {
      float var3;
      for(var3 = var1 - var0; var3 <= -180.0F; var3 += 360.0F) {
      }

      while(var3 > 180.0F) {
         var3 -= 360.0F;
      }

      return var0 + var3;
   }

   public static float[] computeAmountArray(double var0, double var2, double var4) {
      return computeAmountArray_2(var0, var4, var2);
   }

   public static float[] getAmountArrayForVec3(Vec3 var0) {
      Vec3 var1 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
      double var2 = var0.xCoord - var1.xCoord;
      double var4 = var0.yCoord - var1.yCoord;
      double var6 = var0.zCoord - var1.zCoord;
      double var8 = (double)net.minecraft.util.MathHelper.sqrt_double(var2 * var2 + var6 * var6);
      float var10 = (float)(Math.atan2(var6, var2) * (double)180.0F / Math.PI) - 90.0F;
      float var11 = (float)(-(Math.atan2(var4, var8) * (double)180.0F / Math.PI));
      return new float[]{var10, net.minecraft.util.MathHelper.clamp_float(var11, -90.0F, 90.0F)};
   }

   public static float alignToReference(float var0, float var1) {
      return var1 + net.minecraft.util.MathHelper.wrapAngleTo180_float(var0 - var1);
   }

   public static float[] computeAmountArray(double var0, double var2, double var4, float var6, float var7) {
      return computeAmountArray(var0, var2, var4, var6, var7, 180.0F, 0.0F);
   }

   public static float[] getAmountArrayForList(List var0) {
      double var2 = (double)0.0F;
      double var4 = (double)0.0F;
      double var6 = (double)0.0F;
      Iterator var8 = var0.iterator();
      if (var8.hasNext()) {
         Entity var9 = (Entity)var8.next();
         var2 += var9.posX;
         var4 += var9.boundingBox.maxY - (double)2.0F;
         var6 += var9.posZ;
      }

      var2 /= (double)var0.size();
      var4 /= (double)var0.size();
      var6 /= (double)var0.size();
      return new float[]{computeAmountArray_2(var2, var6, var4)[0], computeAmountArray_2(var2, var6, var4)[1]};
   }

   public static float getFloatForEntity(Entity var0) {
      Vec3 var1 = Minecraft.getMinecraft().thePlayer.getPositionEyes(1.0F);
      float var2 = var0.getCollisionBorderSize();
      AxisAlignedBB var3 = var0.getEntityBoundingBox().p((double)var2, (double)var2, (double)var2);
      if (var3.g(var1)) {
         return 0.0F;
      } else {
         double var4 = var0.posX - var1.xCoord;
         double var6 = var0.posZ - var1.zCoord;
         return Math.abs(net.minecraft.util.MathHelper.wrapAngleTo180_float((float)(Math.atan2(var6, var4) * (double)180.0F / Math.PI) - 90.0F - MinecraftHolder.mc.thePlayer.rotationYaw)) * 2.0F;
      }
   }

   public static float[] getAmountArrayForEntity(Entity var0) {
      double var1 = var0.posX - var0.lastTickPosX;
      double var3 = var0.posZ - var0.lastTickPosZ;
      double var5 = var0.posY - var0.lastTickPosY;
      double var7 = (double)Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var0);
      var7 -= var7 % 0.8;
      double var9 = var7 / 0.8 * var1 * 0.66;
      double var11 = var7 / 0.8 * var3 * 0.66;
      double var13 = var5;
      if (!var0.onGround && !var0.isCollidedVertically && var5 < (double)0.0F && var0.fallDistance > 1.0F) {
         var9 *= 0.15;
         var11 *= 0.15;
         var13 = var5 + (var5 * 0.98 - 0.08);
      }

      double var15 = var0.posX + var9 - Minecraft.getMinecraft().thePlayer.posX;
      double var17 = var0.posZ + var11 - Minecraft.getMinecraft().thePlayer.posZ;
      double var19 = var0.posY + (double)var0.getEyeHeight() + var13 - (Minecraft.getMinecraft().thePlayer.posY + (double)Minecraft.getMinecraft().thePlayer.getEyeHeight());
      float var21 = (float)Math.toDegrees(Math.atan2(var17, var15)) - 90.0F;
      float var22 = getProjectilePitch(var15, var17, var19, 2.93);
      return new float[]{var21, var22};
   }

   public static float[] computeAmountArray_2(double var0, double var2, double var4) {
      double var6 = var0 - Minecraft.getMinecraft().thePlayer.posX;
      double var8 = var2 - Minecraft.getMinecraft().thePlayer.posZ;
      double var10 = var4 - Minecraft.getMinecraft().thePlayer.posY - 1.2;
      double var12 = (double)net.minecraft.util.MathHelper.sqrt_double(var6 * var6 + var8 * var8);
      float var14 = (float)(Math.atan2(var8, var6) * (double)180.0F / Math.PI) - 90.0F;
      float var15 = (float)(-(Math.atan2(var10, var12) * (double)180.0F / Math.PI));
      return new float[]{var14, var15};
   }

   public static float getProjectilePitch(double var0, double var2, double var4, double var6) {
      double var8 = (double)0.05F;
      double var14 = Math.sqrt(var0 * var0 + var2 * var2);
      double var18 = (double)2.0F * var4 * var6 * var6;
      double var20 = var8 * var14 * var14;
      double var22 = Math.sqrt(var6 * var6 * var6 * var6 - var8 * (var20 + var18));
      double var24 = var6 * var6 + var22;
      double var26 = var6 * var6 - var22;
      double var28 = Math.atan2(var24, var8 * var14);
      double var30 = Math.atan2(var26, var8 * var14);
      return (float)(-Math.toDegrees(Math.min(var28, var30)));
   }

   public static float solveProjectilePitch(float var0, float var1, float var2, float var3) {
      float var4 = var2 * var2 * var2 * var2 - var3 * (var3 * var0 * var0 + 2.0F * var1 * var2 * var2);
      return (float)Math.toDegrees(Math.atan(((double)(var2 * var2) - Math.sqrt((double)var4)) / (double)(var3 * var0)));
   }

   public static float getYawDeltaTo(double var0, double var2) {
      return getYawDeltaTo(var0, var2, Minecraft.getMinecraft().thePlayer.rotationYaw);
   }

   public static float getYawDeltaTo(double var0, double var2, float var4) {
      double var6 = var0 - Minecraft.getMinecraft().thePlayer.posX;
      double var8 = var2 - Minecraft.getMinecraft().thePlayer.posZ;
      double var10;
      if (var8 < (double)0.0F && var6 < (double)0.0F) {
         var10 = (double)90.0F + Math.toDegrees(Math.atan(var8 / var6));
      } else if (var8 < (double)0.0F && var6 > (double)0.0F) {
         var10 = (double)-90.0F + Math.toDegrees(Math.atan(var8 / var6));
      } else {
         var10 = Math.toDegrees(-Math.atan(var6 / var8));
      }

      return net.minecraft.util.MathHelper.wrapAngleTo180_float(-(var4 - (float)var10));
   }

   public static float getPitchDeltaTo(Entity var0, double var1) {
      double var3 = var0.posX - Minecraft.getMinecraft().thePlayer.posX;
      double var5 = var0.posY + (double)var0.getEyeHeight() - (Minecraft.getMinecraft().thePlayer.posY + (double)Minecraft.getMinecraft().thePlayer.getEyeHeight());
      double var7 = var0.posZ - Minecraft.getMinecraft().thePlayer.posZ;
      double var9 = Math.hypot(var3, var7);
      float var11 = (float)(-(Math.atan2(var5, var9) * (double)180.0F / Math.PI));
      return -net.minecraft.util.MathHelper.wrapAngleTo180_float(Minecraft.getMinecraft().thePlayer.rotationPitch - var11);
   }

   public static float getAdjustedPitchDeltaTo(Entity var0, double var1) {
      double var3 = var0.posX - Minecraft.getMinecraft().thePlayer.posX;
      double var5 = var0.posZ - Minecraft.getMinecraft().thePlayer.posZ;
      double var7 = var1 - 2.2 + (double)var0.getEyeHeight() - Minecraft.getMinecraft().thePlayer.posY;
      double var9 = (double)net.minecraft.util.MathHelper.sqrt_double(var3 * var3 + var5 * var5);
      double var11 = -Math.toDegrees(Math.atan(var7 / var9));
      return -net.minecraft.util.MathHelper.wrapAngleTo180_float(Minecraft.getMinecraft().thePlayer.rotationPitch - (float)var11) - 2.5F;
   }

   public static float getAngleDifference(float var0, float var1) {
      float var2 = Math.abs(var0 - var1) % 360.0F;
      if (var2 > 180.0F) {
         var2 = 360.0F - var2;
      }

      return var2;
   }

   public static MovingObjectPosition computeMovingObjectPosition(float var0, float var1, double var2, float var4) {
      Vec3 var5 = MinecraftHolder.mc.thePlayer.getPositionEyes(var4);
      Vec3 var6 = MinecraftHolder.mc.thePlayer.getVectorForRotation(var1, var0);
      Vec3 var7 = var5.addVector(var6.xCoord * var2, var6.yCoord * var2, var6.zCoord * var2);
      return MinecraftHolder.mc.theWorld.rayTraceBlocks(var5, var7);
   }

   public static MovingObjectPosition getMovingObjectPositionForEntity(Entity var0) {
      Vec3 var1 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
      float var2 = var0.getCollisionBorderSize();
      Vec3 var3 = computeVec3(var1, var0.getEntityBoundingBox().p((double)var2, (double)var2, (double)var2));
      return MinecraftHolder.mc.theWorld.rayTraceBlocks(var1, var3);
   }

   public static Vec3 computeVec3(Entity var0, double var1) {
      if (var0 != null && MinecraftHolder.mc.thePlayer != null && MinecraftHolder.mc.theWorld != null) {
         float var3 = var0.getCollisionBorderSize();
         AxisAlignedBB var4 = var0.getEntityBoundingBox().p((double)var3, (double)var3, (double)var3);
         return computeVec3(var4, var1);
      } else {
         return null;
      }
   }

   public static Vec3 computeVec3(AxisAlignedBB var0, double var1) {
      if (var0 != null && MinecraftHolder.mc.thePlayer != null && MinecraftHolder.mc.theWorld != null) {
         Vec3 var4 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
         Vec3 var5 = null;
         double var6 = Double.MAX_VALUE;
         boolean var8 = true;
         int var9 = 0;
         if (var9 < 5) {
            double var10 = var0.minX + (var0.maxX - var0.minX) * ((double)var9 / (double)4.0F);
            int var12 = 0;
            if (var12 < 5) {
               double var13 = var0.minY + (var0.maxY - var0.minY) * ((double)var12 / (double)4.0F);
               int var15 = 0;
               if (var15 < 5) {
                  double var16 = var0.minZ + (var0.maxZ - var0.minZ) * ((double)var15 / (double)4.0F);
                  Vec3 var18 = new Vec3(var10, var13, var16);
                  double var19 = var4.b(var18);
                  if (var1 > (double)0.0F && var19 > var1 * var1) {
                  }

                  MovingObjectPosition var21 = MinecraftHolder.mc.theWorld.rayTraceBlocks(var4, var18, false, true, false);
                  if (var21 == null && var19 < var6) {
                     var5 = var18;
                  }

                  ++var15;
               }

               ++var12;
            }

            ++var9;
         }

         return var5;
      } else {
         return null;
      }
   }

   public static MovingObjectPosition computeMovingObjectPosition(AxisAlignedBB var0, float var1, float var2, double var3) {
      Vec3 var5 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var6 = MinecraftHolder.mc.thePlayer.getVectorForRotation(var2, var1);
      Vec3 var7 = var5.addVector(var6.xCoord * var3, var6.yCoord * var3, var6.zCoord * var3);
      return var0.calculateIntercept(var5, var7);
   }

   public static Vec3 computeVec3(Vec3 var0, AxisAlignedBB var1) {
      double[] var3 = new double[]{var0.xCoord, var0.yCoord, var0.zCoord};
      double[] var4 = new double[]{var1.minX, var1.minY, var1.minZ};
      double[] var5 = new double[]{var1.maxX, var1.maxY, var1.maxZ};

      for(int var6 = 0; var6 < 3; ++var6) {
         if (var3[var6] > var5[var6]) {
            var3[var6] = var5[var6];
         } else if (var3[var6] < var4[var6]) {
            var3[var6] = var4[var6];
         }
      }

      return new Vec3(var3[0], var3[1], var3[2]);
   }

   public static double getDistanceToBox(AxisAlignedBB var0, Vec3 var1) {
      if (var0.g(var1)) {
         return (double)0.0F;
      } else {
         Vec3 var2 = computeVec3(var1, var0);
         double var3 = var2.xCoord - var1.xCoord;
         double var5 = var2.yCoord - var1.yCoord;
         double var7 = var2.zCoord - var1.zCoord;
         return Math.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
      }
   }

   public static double getDistanceToEntityBox(Entity var0, Vec3 var1) {
      float var2 = var0.getCollisionBorderSize();
      return getDistanceToBox(var0.getEntityBoundingBox().p((double)var2, (double)var2, (double)var2), var1);
   }

   public static double getDoubleForAxisAlignedBB(AxisAlignedBB var0) {
      return getDistanceToBox(var0, MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F));
   }

   public static double getDoubleForEntity(Entity var0) {
      float var1 = var0.getCollisionBorderSize();
      AxisAlignedBB var2 = var0.getEntityBoundingBox().p((double)var1, (double)var1, (double)var1);
      return getDoubleForAxisAlignedBB(var2);
   }

   public static float clampAngle(float var0, float var1) {
      var1 = Math.max(0.0F, Math.min(180.0F, var1));
      if (var0 > var1) {
         var0 = var1;
      }

      if (var0 < -var1) {
         var0 = -var1;
      }

      return var0;
   }

   public static float applyAimNoise(float var0, float var1) {
      return var0 * (0.5F + 0.5F * (1.0F - Math.max(0.0F, Math.min(1.0F, var1 + RandomUtil.randomFloat(-0.1F, 0.1F)))));
   }

   public static float quantizeToMouseStep(float var0) {
      return (float)((double)var0 - (double)var0 % (double)0.0096F);
   }

   public static double getMouseSensitivityFactor() {
      float var0 = (float)((double)MinecraftHolder.mc.gameSettings.mouseSensitivity * ((double)1.0F + Math.random() / (double)1.0E7F) * (double)0.6F + (double)0.2F);
      return (double)(var0 * var0 * var0 * 1.2F);
   }

   public static float[] computeAmountArray(float[] var0, float[] var1) {
      double var2 = getMouseSensitivityFactor();
      float var4 = var0[0] - var1[0];
      float var5 = var0[1] - var1[1];
      float var6 = var1[0] + (float)((double)Math.round((double)var4 / var2) * var2);
      float var7 = var1[1] + (float)((double)Math.round((double)var5 / var2) * var2);
      return new float[]{var6, net.minecraft.util.MathHelper.clamp_float(var7, -90.0F, 90.0F)};
   }

   public static float[] computeAmountArray(double var0, double var2, double var4, float var6, float var7, float var8, float var9) {
      double var10 = Math.sqrt(var0 * var0 + var4 * var4);
      float var12 = net.minecraft.util.MathHelper.wrapAngleTo180_float((float)(Math.atan2(var4, var0) * (double)180.0F / Math.PI) - 90.0F - var6);
      float var13 = net.minecraft.util.MathHelper.wrapAngleTo180_float((float)(-Math.atan2(var2, var10) * (double)180.0F / Math.PI) - var7);
      var12 = Math.abs(var12) <= 1.0F ? 0.0F : applyAimNoise(clampAngle(var12, var8), var9);
      var13 = Math.abs(var13) <= 1.0F ? 0.0F : applyAimNoise(clampAngle(var13, var8), var9);
      return new float[]{quantizeToMouseStep(var6 + var12), quantizeToMouseStep(var7 + var13)};
   }

   public static float[] computeAmountArray(AxisAlignedBB var0, float var1, float var2, float var3, float var4) {
      Vec3 var6 = MinecraftHolder.mc.thePlayer.getPositionEyes(1.0F);
      double var7 = (var0.minX + var0.maxX) / (double)2.0F;
      double var9 = (var0.minZ + var0.maxZ) / (double)2.0F;
      double var11 = var0.maxY - var0.minY;
      double[] var13 = new double[]{0.1, 0.2, 0.3, 0.4, (double)0.5F, 0.6, 0.7, 0.8, 0.9};
      Vec3 var14 = null;
      double var15 = Double.MAX_VALUE;
      int var18 = var13.length;
      int var19 = 0;
      if (var19 < var18) {
         double var20 = var13[var19];
         double var22 = var0.minY + var20 * var11;
         Vec3 var24 = new Vec3(var7, var22, var9);
         if (MinecraftHolder.mc.theWorld.rayTraceBlocks(var6, var24) == null) {
            double var25 = var7 - var6.xCoord;
            double var27 = var22 - var6.yCoord;
            double var29 = var9 - var6.zCoord;
            double var31 = var25 * var25 + var27 * var27 + var29 * var29;
            if (var31 < var15) {
               var14 = var24;
            }
         }

         ++var19;
      }

      if (var14 != null) {
         double var33 = var14.xCoord - var6.xCoord;
         double var36 = var14.yCoord - var6.yCoord;
         double var37 = var14.zCoord - var6.zCoord;
         return computeAmountArray(var33, var36, var37, var1, var2, var3, var4);
      } else {
         double var17 = var0.minY + 0.05 * var11;
         double var35 = var0.minY + (double)0.75F * var11;
         double var21 = var7 - var6.xCoord;
         double var23 = var6.yCoord >= var35 ? var35 - var6.yCoord : (var6.yCoord <= var17 ? var17 - var6.yCoord : (double)0.0F);
         double var38 = var9 - var6.zCoord;
         return computeAmountArray(var21, var23, var38, var1, var2, var3, var4);
      }
   }

   public static float clampPitch(float var0) {
      return net.minecraft.util.MathHelper.clamp_float(var0, -90.0F, 90.0F);
   }

   public static float[] computeAmountArray(float var0, float var1, float var2, float var3) {
      float var4 = var0 - var2;
      float var5 = Math.abs(var4);
      float var6 = var1 - var3;
      float var7 = MinecraftHolder.mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
      double var8 = (double)(var7 * var7 * var7) * 1.2;
      float var10 = (float)((double)Math.round((double)var4 / var8) * var8);
      float var11 = (float)((double)Math.round((double)var6 / var8) * var8);
      var0 = var2 + var10;
      var1 = var3 + var11;
      return new float[]{var0, clampPitch(var1)};
   }

   public static float approachAngle(float var0, float var1, float var2) {
      float var3 = net.minecraft.util.MathHelper.wrapAngleTo180_float(var1 - var0);
      if (var3 > var2) {
         var3 = var2;
      }

      if (var3 < -var2) {
         var3 = -var2;
      }

      return var0 + var3;
   }

   public static float alignYawToSilent(float var0, boolean var1) {
      if (var1) {
         return var0;
      } else {
         int var3 = (int)Math.floor((double)(Client.silentRotationHandler.amountArray[0] / 360.0F));
         float var4 = var0 + (float)(360 * var3);
         if (var4 < Client.silentRotationHandler.amountArray[0] - 180.0F) {
            var4 += 360.0F;
         }

         if (var4 > Client.silentRotationHandler.amountArray[0] + 180.0F) {
            var4 -= 360.0F;
         }

         float var5 = var4 - Client.silentRotationHandler.amountArray[0];
         return Client.silentRotationHandler.amountArray[0] + var5;
      }
   }

   public static float alignYawToSilent(float var0) {
      return alignYawToSilent(var0, false);
   }

   public static float[] computeAmountArray_2(float[] var0, float[] var1) {
      float var2 = (float)((double)MinecraftHolder.mc.gameSettings.mouseSensitivity * ((double)1.0F + Math.random() / (double)100000.0F) * (double)0.6F + (double)0.2F);
      double var3 = (double)(var2 * var2 * var2 * 8.0F) * 0.15;
      float var5 = var0[0] + (float)((double)Math.round((double)(var1[0] - var0[0]) / var3) * var3);
      float var6 = var0[1] + (float)((double)Math.round((double)(var1[1] - var0[1]) / var3) * var3);
      return new float[]{var5, var6};
   }
}
