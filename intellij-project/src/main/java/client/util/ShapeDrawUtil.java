package client.util;

import client.minecraft.GlState;

public class ShapeDrawUtil extends GlState {
   public static void drawShape(double var0, double var2, double var4, double var6, double var8, double var10, double var12, int var14, int var15, float var16) {
   }

   public static void drawShape(double var0, double var2, double var4, double var6, double var8, double var10, double var12, int var14) {
      drawShape(var0, var2, var4, var6, var8, var10, var12, var14, 9, 0.0F);
   }

   public static void drawShape(double var0, double var2, double var4, double var6, int var8) {
      drawShape(var0, var2, var4, var6, (double)0.0F, (double)360.0F, (double)0.0F, var8, 9, 0.0F);
   }

   public static void drawArcShape(double var0, double var2, double var4, double var6, double var8, double var10, int var12) {
      drawShape(var0 - var4, var2 - var4, var0 + var4, var2 + var4, var6, var8, var10, var12, 9, 0.0F);
   }

   public static void drawCircle(double var0, double var2, double var4, int var6) {
      drawShape(var0 - var4, var2 - var4, var0 + var4, var2 + var4, (double)0.0F, (double)360.0F, (double)0.0F, var6, 9, 0.0F);
   }

   public static void drawShapeOutline(double var0, double var2, double var4, double var6, double var8, double var10, double var12, int var14, float var15, boolean var16) {
      drawShape(var0, var2, var4, var6, var8, var10, var12, var14, var16 ? 2 : 3, var15);
   }

   public static void drawArcOutline(double var0, double var2, double var4, double var6, double var8, double var10, int var12, float var13, boolean var14) {
      drawShape(var0 - var4, var2 - var4, var0 + var4, var2 + var4, var6, var8, var10, var12, var14 ? 2 : 3, var13);
   }

   public static void drawShapeOutline(double var0, double var2, double var4, double var6, int var8, float var9) {
      drawShape(var0, var2, var4, var6, (double)0.0F, (double)360.0F, (double)0.0F, var8, 2, var9);
   }

   public static void drawArcOutline(double var0, double var2, double var4, int var6, float var7) {
      drawShape(var0 - var4, var2 - var4, var0 + var4, var2 + var4, (double)0.0F, (double)360.0F, (double)0.0F, var6, 2, var7);
   }
}
