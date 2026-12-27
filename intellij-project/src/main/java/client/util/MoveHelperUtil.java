package client.util;

import client.event.MovementInputEvent;
import client.minecraft.MinecraftHolder;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;

public class MoveHelperUtil implements MinecraftHolder {
   public static void processEntityPlayer(EntityPlayer var0) {
      if (Math.abs(var0.motionX) < 0.005) {
         var0.motionX = (double)0.0F;
      }

      if (Math.abs(var0.motionY) < 0.005) {
         var0.motionY = (double)0.0F;
      }

      if (Math.abs(var0.motionZ) < 0.005) {
         var0.motionZ = (double)0.0F;
      }

      var0.moveStrafing *= 0.98F;
      var0.moveForward *= 0.98F;
      isEntityPlayer(var0, var0.posX - (double)var0.width * 0.35, var0.getEntityBoundingBox().minY + (double)0.5F, var0.posZ + (double)var0.width * 0.35);
      isEntityPlayer(var0, var0.posX - (double)var0.width * 0.35, var0.getEntityBoundingBox().minY + (double)0.5F, var0.posZ - (double)var0.width * 0.35);
      isEntityPlayer(var0, var0.posX + (double)var0.width * 0.35, var0.getEntityBoundingBox().minY + (double)0.5F, var0.posZ - (double)var0.width * 0.35);
      isEntityPlayer(var0, var0.posX + (double)var0.width * 0.35, var0.getEntityBoundingBox().minY + (double)0.5F, var0.posZ + (double)var0.width * 0.35);
      updatePlayerMovement(var0, var0.moveStrafing, var0.moveForward);
   }

   public static float getMoveSpeed() {
      float var0 = mc.thePlayer.worldObj.getBlockState(new BlockPos(net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.posX), net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().minY) - 1, net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.posZ))).getBlock().slipperiness * 0.91F;
      return mc.thePlayer.getAIMoveSpeed() * (0.16277136F / (var0 * var0 * var0));
   }

   public static double[] getValArray() {
      float var0 = (float)getStrafeKey() * 0.98F;
      float var1 = (float)getForwardKey() * 0.98F;
      float var2 = var0 * var0 + var1 * var1;
      if (var2 >= 1.0E-4F) {
         var2 = net.minecraft.util.MathHelper.sqrt_float(var2);
         if (var2 < 1.0F) {
            var2 = 1.0F;
         }

         var2 = getMoveSpeed() / var2;
         float var3 = net.minecraft.util.MathHelper.sin(mc.thePlayer.rotationYaw * (float)Math.PI / 180.0F);
         float var4 = net.minecraft.util.MathHelper.cos(mc.thePlayer.rotationYaw * (float)Math.PI / 180.0F);
         var0 *= var2;
         var1 *= var2;
         return new double[]{(double)(var0 * var4 - var1 * var3), (double)(var1 * var4 + var0 * var3)};
      } else {
         return new double[]{(double)0.0F, (double)0.0F};
      }
   }

   public static void setMotion(double var0) {
      setMotion(var0, (float)getDirectionRadians(mc.thePlayer.rotationYaw, (double)getForwardKey(), (double)getStrafeKey()));
   }

   public static void setMotion(double var0, float var2) {
      mc.thePlayer.motionX = -Math.sin(Math.toRadians((double)var2)) * var0;
      mc.thePlayer.motionZ = Math.cos(Math.toRadians((double)var2)) * var0;
   }

   public static boolean hasMovementInput() {
      if (KeyboardUtil.matches(mc.gameSettings.keyBindForward.getKeyCode()) != KeyboardUtil.matches(mc.gameSettings.keyBindBack.getKeyCode())) {
         return true;
      } else {
         return KeyboardUtil.matches(mc.gameSettings.keyBindLeft.getKeyCode()) != KeyboardUtil.matches(mc.gameSettings.keyBindRight.getKeyCode());
      }
   }

   public static double getForwardInput() {
      if (mc.gameSettings.keyBindForward.isKeyDown() != mc.gameSettings.keyBindBack.isKeyDown()) {
         return mc.gameSettings.keyBindForward.isKeyDown() ? (double)1.0F : (double)-1.0F;
      } else {
         return (double)0.0F;
      }
   }

   public static double getStrafeInput() {
      if (mc.gameSettings.keyBindLeft.isKeyDown() != mc.gameSettings.keyBindRight.isKeyDown()) {
         if (mc.gameSettings.keyBindLeft.isKeyDown()) {
            return (double)1.0F;
         }

         if (mc.gameSettings.keyBindRight.isKeyDown()) {
            return (double)-1.0F;
         }
      }

      return (double)0.0F;
   }

   public static void updatePlayerMovement(EntityPlayer var0, float var1, float var2) {
      if (var0.isInWater() && !var0.capabilities.isFlying) {
         double var11 = var0.posY;
         float var12 = 0.8F;
         float var13 = 0.02F;
         float var14 = (float)EnchantmentHelper.C(var0);
         if (var14 > 3.0F) {
            var14 = 3.0F;
         }

         if (!var0.onGround) {
            var14 *= 0.5F;
         }

         if (var14 > 0.0F) {
            var12 += (0.54600006F - var12) * var14 / 3.0F;
            var13 += (var0.getAIMoveSpeed() * 1.0F - var13) * var14 / 3.0F;
         }

         var0.moveFlying(var1, var2, var13);
         var0.moveEntity(var0.motionX, var0.motionY, var0.motionZ);
         var0.motionX *= (double)var12;
         var0.motionY *= (double)0.8F;
         var0.motionZ *= (double)var12;
         var0.motionY -= 0.02;
         if (var0.isCollidedHorizontally && var0.isOffsetPositionInLiquid(var0.motionX, var0.motionY + (double)0.6F - var0.posY + var11, var0.motionZ)) {
            var0.motionY = (double)0.3F;
         }
      } else if (var0.isInLava() && !var0.capabilities.isFlying) {
         double var10 = var0.posY;
         var0.moveFlying(var1, var2, 0.02F);
         var0.moveEntity(var0.motionX, var0.motionY, var0.motionZ);
         var0.motionX *= (double)0.5F;
         var0.motionY *= (double)0.5F;
         var0.motionZ *= (double)0.5F;
         var0.motionY -= 0.02;
         if (var0.isCollidedHorizontally && var0.isOffsetPositionInLiquid(var0.motionX, var0.motionY + (double)0.6F - var0.posY + var10, var0.motionZ)) {
            var0.motionY = (double)0.3F;
         }
      } else {
         float var4 = 0.91F;
         if (var0.onGround) {
            var4 = mc.thePlayer.worldObj.getBlockState(new BlockPos(net.minecraft.util.MathHelper.floorDouble(var0.posX), net.minecraft.util.MathHelper.floorDouble(var0.getEntityBoundingBox().minY) - 1, net.minecraft.util.MathHelper.floorDouble(var0.posZ))).getBlock().slipperiness * 0.91F;
         }

         float var5 = 0.16277136F / (var4 * var4 * var4);
         float var6;
         if (var0.onGround) {
            var6 = mc.thePlayer.getAIMoveSpeed() * var5;
         } else {
            var6 = mc.thePlayer.jumpMovementFactor;
         }

         var0.moveFlying(var1, var2, var6);
         var4 = 0.91F;
         if (var0.onGround) {
            var4 = mc.thePlayer.worldObj.getBlockState(new BlockPos(net.minecraft.util.MathHelper.floorDouble(var0.posX), net.minecraft.util.MathHelper.floorDouble(var0.getEntityBoundingBox().minY) - 1, net.minecraft.util.MathHelper.floorDouble(var0.posZ))).getBlock().slipperiness * 0.91F;
         }

         if (var0.isOnLadder()) {
            float var7 = 0.15F;
            var0.motionX = net.minecraft.util.MathHelper.clampDouble(var0.motionX, (double)(-var7), (double)var7);
            var0.motionZ = net.minecraft.util.MathHelper.clampDouble(var0.motionZ, (double)(-var7), (double)var7);
            var0.fallDistance = 0.0F;
            if (var0.motionY < -0.15) {
               var0.motionY = -0.15;
            }

            boolean var8 = var0.isSneaking();
            if (var8 && var0.motionY < (double)0.0F) {
               var0.motionY = (double)0.0F;
            }
         }

         var0.moveEntity(var0.motionX, var0.motionY, var0.motionZ);
         if (var0.isCollidedHorizontally && var0.isOnLadder()) {
            var0.motionY = 0.2;
         }

         if (mc.thePlayer.worldObj.isRemote && (!mc.thePlayer.worldObj.isBlockLoaded(new BlockPos((int)var0.posX, 0, (int)var0.posZ)) || !mc.thePlayer.worldObj.getChunkFromBlockCoords(new BlockPos((int)var0.posX, 0, (int)var0.posZ)).isLoaded())) {
            if (var0.posY > (double)0.0F) {
               var0.motionY = -0.1;
            } else {
               var0.motionY = (double)0.0F;
            }
         } else {
            var0.motionY -= 0.08;
         }

         var0.motionY *= (double)0.98F;
         var0.motionX *= (double)var4;
         var0.motionZ *= (double)var4;
      }

   }

   public static boolean isEntityPlayer(EntityPlayer var0, double var1, double var3, double var5) {
      if (var0.noClip) {
         return false;
      } else {
         BlockPos var7 = new BlockPos(var1, var3, var5);
         double var8 = var1 - (double)var7.getX();
         double var10 = var5 - (double)var7.getZ();
         if (!isBlockPos(var7)) {
            byte var12 = -1;
            double var13 = (double)9999.0F;
            if (isBlockPos(var7.west()) && var8 < var13) {
               var13 = var8;
               var12 = 0;
            }

            if (isBlockPos(var7.east()) && (double)1.0F - var8 < var13) {
               var13 = (double)1.0F - var8;
               var12 = 1;
            }

            if (isBlockPos(var7.north()) && var10 < var13) {
               var13 = var10;
               var12 = 4;
            }

            if (isBlockPos(var7.south()) && (double)1.0F - var10 < var13) {
               var13 = (double)1.0F - var10;
               var12 = 5;
            }

            float var15 = 0.1F;
            if (var12 == 0) {
               var0.motionX = (double)(-var15);
            }

            if (var12 == 1) {
               var0.motionX = (double)var15;
            }

            if (var12 == 4) {
               var0.motionZ = (double)(-var15);
            }

            if (var12 == 5) {
               var0.motionZ = (double)var15;
            }
         }

         return false;
      }
   }

   public static boolean isBlockPos(BlockPos var0) {
      return !mc.thePlayer.worldObj.getBlockState(var0).getBlock().isNormalCube() && !mc.thePlayer.worldObj.getBlockState(var0.up()).getBlock().isNormalCube();
   }

   public static double getHorizontalSpeed() {
      return hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ);
   }

   public static double hypot(double var0, double var2) {
      return Math.hypot(var0, var2);
   }

   public static double getDirectionRadians(float var0, double var1, double var3) {
      if (var1 < (double)0.0F) {
         var0 += 180.0F;
      }

      float var6 = 1.0F;
      if (var1 < (double)0.0F) {
         var6 = -0.5F;
      }

      if (var1 > (double)0.0F) {
         var6 = 0.5F;
      }

      if (var3 > (double)0.0F) {
         var0 -= 90.0F * var6;
      }

      if (var3 < (double)0.0F) {
         var0 += 90.0F * var6;
      }

      return Math.toRadians((double)var0);
   }

   public static double getStrafeYawRadians() {
      return getDirectionRadians(mc.thePlayer.rotationYaw, (double)getStrafeKey(), (double)getStrafeKey());
   }

   public static double getMovementYaw() {
      float var1 = mc.thePlayer.rotationYaw;
      if ((float)getForwardKey() < 0.0F) {
         var1 += 180.0F;
      }

      float var2 = 1.0F;
      if ((float)getForwardKey() < 0.0F) {
         var2 = -0.5F;
      } else if ((float)getForwardKey() > 0.0F) {
         var2 = 0.5F;
      }

      if ((float)getStrafeKey() > 0.0F) {
         var1 -= 90.0F * var2;
      }

      if ((float)getStrafeKey() < 0.0F) {
         var1 += 90.0F * var2;
      }

      return (double)var1;
   }

   public static void snapMovementInput(MovementInputEvent var0, float var1) {
      float var3 = var0.getAmount();
      float var4 = var0.getAmount_2();
      double var5 = net.minecraft.util.MathHelper.wrapAngleTo180_double(Math.toDegrees(getDirectionRadians(mc.thePlayer.rotationYaw, (double)var3, (double)var4)));
      if (var3 != 0.0F || var4 != 0.0F) {
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = Float.MAX_VALUE;
         float var10 = -1.0F;
         if (var10 <= 1.0F) {
            float var11 = -1.0F;
            if (var11 <= 1.0F) {
               if (var11 != 0.0F || var10 != 0.0F) {
                  double var12 = net.minecraft.util.MathHelper.wrapAngleTo180_double(Math.toDegrees(getDirectionRadians(var1, (double)var10, (double)var11)));
                  double var14 = Math.abs(var5 - var12);
                  if (var14 < (double)var9) {
                     var9 = (float)var14;
                     var7 = var10;
                     var8 = var11;
                  }
               }

               ++var11;
            }

            ++var10;
         }

         var0.setAmount(var7);
         var0.setAmount_2(var8);
      }
   }

   public static int getForwardKey() {
      int var0 = 0;
      if (mc.gameSettings.keyBindForward.isKeyDown()) {
         ++var0;
      }

      if (mc.gameSettings.keyBindBack.isKeyDown()) {
         --var0;
      }

      return var0;
   }

   public static int getStrafeKey() {
      int var0 = 0;
      if (mc.gameSettings.keyBindLeft.isKeyDown()) {
         ++var0;
      }

      if (mc.gameSettings.keyBindRight.isKeyDown()) {
         --var0;
      }

      return var0;
   }
}
