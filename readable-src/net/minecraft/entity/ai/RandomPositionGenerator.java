package net.minecraft.entity.ai;

import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class RandomPositionGenerator {
   public static Vec3 staticVector = new Vec3((double)0.0F, (double)0.0F, (double)0.0F);

   public static Vec3 findRandomTarget(EntityCreature var0, int var1, int var2) {
      return findRandomTargetBlock(var0, var1, var2, (Vec3)null);
   }

   public static Vec3 findRandomTargetBlockTowards(EntityCreature var0, int var1, int var2, Vec3 var3) {
      staticVector = var3.subtract(var0.posX, var0.posY, var0.posZ);
      return findRandomTargetBlock(var0, var1, var2, staticVector);
   }

   public static Vec3 R(EntityCreature var0, int var1, int var2, Vec3 var3) {
      staticVector = (new Vec3(var0.posX, var0.posY, var0.posZ)).subtract(var3);
      return findRandomTargetBlock(var0, var1, var2, staticVector);
   }

   public static Vec3 findRandomTargetBlock(EntityCreature var0, int var1, int var2, Vec3 var3) {
      Random var5 = var0.getRNG();
      boolean var6 = false;
      int var7 = 0;
      int var8 = 0;
      int var9 = 0;
      float var10 = -99999.0F;
      boolean var11;
      if (var0.hasHome()) {
         double var12 = var0.getHomePosition().X((double)MathHelper.floorDouble(var0.posX), (double)MathHelper.floorDouble(var0.posY), (double)MathHelper.floorDouble(var0.posZ)) + (double)4.0F;
         double var14 = (double)(var0.getMaximumHomeDistance() + (float)var1);
         var11 = var12 < var14 * var14;
      } else {
         var11 = false;
      }

      for(int var18 = 0; var18 < 10; ++var18) {
         int var13 = var5.nextInt(2 * var1 + 1) - var1;
         int var20 = var5.nextInt(2 * var2 + 1) - var2;
         int var15 = var5.nextInt(2 * var1 + 1) - var1;
         if (var3 == null || (double)var13 * var3.xCoord + (double)var15 * var3.zCoord >= (double)0.0F) {
            if (var0.hasHome() && var1 > 1) {
               BlockPos var16 = var0.getHomePosition();
               if (var0.posX > (double)var16.getX()) {
                  var13 -= var5.nextInt(var1 / 2);
               } else {
                  var13 += var5.nextInt(var1 / 2);
               }

               if (var0.posZ > (double)var16.getZ()) {
                  var15 -= var5.nextInt(var1 / 2);
               } else {
                  var15 += var5.nextInt(var1 / 2);
               }
            }

            var13 += MathHelper.floorDouble(var0.posX);
            var20 += MathHelper.floorDouble(var0.posY);
            var15 += MathHelper.floorDouble(var0.posZ);
            BlockPos var23 = new BlockPos(var13, var20, var15);
            if (!var11 || var0.isWithinHomeDistanceFromPosition(var23)) {
               float var17 = var0.getBlockPathWeight(var23);
               if (var17 > var10) {
                  var10 = var17;
                  var7 = var13;
                  var8 = var20;
                  var9 = var15;
                  var6 = true;
               }
            }
         }
      }

      if (var6) {
         return new Vec3((double)var7, (double)var8, (double)var9);
      } else {
         return null;
      }
   }
}
