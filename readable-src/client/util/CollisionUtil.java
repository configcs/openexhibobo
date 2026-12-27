package client.util;

import net.minecraft.util.Vec3;

public class CollisionUtil {
   public static final double DEFAULT_EXPANSION = 2.6;

   public static double calculateDistance(Vec3 var0, double var1, Vec3 var3, double var4, double var6, double var8, double var10, double var12, double var14) {
      return calculateDistance(var0.k(), var0.u() + var1, var0.j(), var3.k(), var3.u(), var3.j(), var4, var6, var8, var10, var12, var14);
   }

   public static double calculateDistance(double var0, double var2, double var4, double var6, double var8, double var10, double var12, double var14, double var16, double var18, double var20, double var22) {
      double var25 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
      if (var25 == (double)0.0F) {
         var25 = (double)1.0F;
      }

      double var27 = var12 - var0;
      double var29 = var14 - var2;
      double var31 = var16 - var4;
      double var33 = Math.sqrt(var27 * var27 + var29 * var29 + var31 * var31);
      double var35 = var33 * var6 / var25;
      double var37 = var33 * var8 / var25;
      double var39 = var33 * var10 / var25;
      double var41 = (double)0.0F;
      var41 += Math.max(Math.abs(var27 - var35) - (var18 / (double)2.0F + var22), (double)0.0F);
      var41 += Math.max(Math.abs(var31 - var39) - (var18 / (double)2.0F + var22), (double)0.0F);
      var41 += Math.max(Math.abs(var29 - var37) - (var20 / (double)2.0F + var22), (double)0.0F);
      if (var41 > (double)1.0F) {
         var41 = Math.sqrt(var41);
      }

      return var41;
   }
}
