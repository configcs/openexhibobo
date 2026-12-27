package client.management;

import client.gui.click.ClickGuiSettings;
import client.util.ChatUtil;
import client.util.MathUtil;
import client.util.PlayerSnapshot;
import client.util.PositionRotation;
import java.util.Iterator;
import java.util.LinkedList;
import net.minecraft.entity.Entity;

public class NcpCheckManager {
   public static NcpCheckManager INSTANCE;
   public LinkedList linkedList = new LinkedList();
   public double violationScore;
   public static long snapshotMaxAgeMs;

   public static float angleDifference(float var0, float var1) {
      if (var0 <= -360.0F) {
         var0 = -(-var0 % 360.0F);
      }

      if (var0 >= 360.0F) {
         var0 %= 360.0F;
      }

      if (var1 <= -360.0F) {
         var1 = -(-var1 % 360.0F);
      }

      if (var1 >= 360.0F) {
         var1 %= 360.0F;
      }

      float var3 = var1 - var0;
      if (var3 < -180.0F) {
         var3 += 360.0F;
      }

      if (var3 > 180.0F) {
         var3 -= 360.0F;
      }

      return var3;
   }

   public static double squaredDistance(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = Math.abs(var0 - var6);
      double var14 = Math.abs(var2 - var8);
      double var16 = Math.abs(var4 - var10);
      return var12 * var12 + var14 * var14 + var16 * var16;
   }

   public void reset() {
      this.linkedList.clear();
      this.violationScore = (double)0.0F;
   }

   public boolean isPositionRotation(PositionRotation var1, Entity var2) {
      LinkedList var4 = new LinkedList();
      Iterator var5 = this.linkedList.iterator();
      if (var5.hasNext()) {
         PlayerSnapshot var6 = (PlayerSnapshot)var5.next();
         var4.add(new PlayerSnapshot(var6));
      }

      long var36 = System.currentTimeMillis();
      Iterator var7 = this.linkedList.iterator();
      if (var7.hasNext()) {
         PlayerSnapshot var8 = (PlayerSnapshot)var7.next();
         if (var36 - var8.timestamp > snapshotMaxAgeMs) {
            var7.remove();
         }
      }

      PlayerSnapshot var37 = var4.isEmpty() ? null : (PlayerSnapshot)var4.getLast();
      if (var37 != null && var36 - var37.timestamp > snapshotMaxAgeMs) {
         var4.clear();
         var37 = null;
      }

      var4.add(new PlayerSnapshot(var1, var2.getUniqueID(), System.currentTimeMillis(), var37));
      double var9 = (double)0.0F;
      long var11 = 0L;
      float var13 = 0.0F;
      int var14 = 0;
      Iterator var15 = var4.iterator();
      if (var15.hasNext()) {
         PlayerSnapshot var16 = (PlayerSnapshot)var15.next();
         if (var36 - var16.timestamp > snapshotMaxAgeMs) {
            var15.remove();
         }

         var9 += var16.distanceDelta;
         double var17 = Math.abs(var16.yawDelta);
         var13 = (float)((double)var13 + var17);
         var11 += var16.elapsedTime;
         if (var16.uuidChanged && var17 > (double)30.0F) {
            ++var14;
         }
      }

      if (var4.size() < 2) {
         return false;
      } else {
         double var38 = (double)(var4.size() - 1);
         double var18 = var9 / var38;
         double var20 = (double)var11 / var38;
         double var22 = (double)var13 / var38;
         double var24 = (double)var14 / var38;
         double var26 = (double)0.0F;
         double var28 = (double)0.0F;
         double var30 = (double)0.0F;
         double var32 = (double)0.0F;
         double var34 = (double)0.0F;
         if (var18 >= (double)0.0F && var18 < 0.2) {
            var26 += (double)20.0F * (0.2 - var18) / 0.2;
         }

         if (var20 >= (double)0.0F && var20 < (double)150.0F) {
            var26 += (double)30.0F * ((double)150.0F - var20) / (double)150.0F;
         }

         if (var22 > (double)50.0F) {
            var26 += (double)30.0F * var22 / (double)180.0F;
         }

         if (var24 > (double)0.0F) {
            var26 += var34 = (double)20.0F * var24;
         }

         return var26 > (double)50.0F;
      }
   }

   public boolean isPositionRotation_2(PositionRotation var1, Entity var2) {
      boolean var4 = false;
      long var5 = System.currentTimeMillis();
      PlayerSnapshot var7 = this.linkedList.isEmpty() ? null : (PlayerSnapshot)this.linkedList.getLast();
      if (var7 != null && var5 - var7.timestamp > snapshotMaxAgeMs) {
         this.linkedList.clear();
         var7 = null;
      }

      this.linkedList.add(new PlayerSnapshot(var1, var2.getUniqueID(), System.currentTimeMillis(), var7));
      double var8 = (double)0.0F;
      long var10 = 0L;
      float var12 = 0.0F;
      int var13 = 0;
      Iterator var14 = this.linkedList.iterator();
      if (var14.hasNext()) {
         PlayerSnapshot var15 = (PlayerSnapshot)var14.next();
         if (var5 - var15.timestamp > snapshotMaxAgeMs) {
            var14.remove();
         }

         var8 += var15.distanceDelta;
         double var16 = Math.abs(var15.yawDelta);
         var12 = (float)((double)var12 + var16);
         var10 += var15.elapsedTime;
         if (var15.uuidChanged && var16 > (double)30.0F) {
            ++var13;
         }
      }

      if (this.linkedList.size() < 2) {
         return false;
      } else {
         double var47 = (double)(this.linkedList.size() - 1);
         double var17 = var8 / var47;
         double var19 = (double)var10 / var47;
         double var21 = (double)var12 / var47;
         double var23 = (double)var13 / var47;
         double var25 = (double)0.0F;
         double var27 = (double)0.0F;
         double var29 = (double)0.0F;
         double var31 = (double)0.0F;
         double var33 = (double)0.0F;
         if (var17 >= (double)0.0F && var17 < 0.2) {
            var25 += var27 = (double)20.0F * (0.2 - var17) / 0.2;
         }

         if (var19 >= (double)0.0F && var19 < (double)150.0F) {
            var25 += var29 = (double)30.0F * ((double)150.0F - var19) / (double)150.0F;
         }

         if (var21 > (double)50.0F) {
            var25 += var31 = (double)30.0F * var21 / (double)180.0F;
         }

         if (var23 > (double)0.0F) {
            var25 += var33 = (double)20.0F * var23;
         }

         if (var25 > (double)50.0F) {
            if ((Boolean)ClickGuiSettings.showFlags.getValue()) {
               double var10000 = MathUtil.round(this.violationScore, 1);
               double var10001 = MathUtil.round(var25, 1);
               double var10002 = MathUtil.round(var27, 1);
               double var10003 = MathUtil.round(var29, 1);
               double var10004 = MathUtil.round(var31, 1);
               double var35 = MathUtil.round(var33, 1);
               double var37 = var10004;
               double var39 = var10003;
               double var41 = var10002;
               double var43 = var10001;
               double var45 = var10000;
               ChatUtil.sendClientMessage("§4[§cExhi NCP§4] §ffight.angle vl: " + var45 + "(+" + var43 + ") §fm:§7" + var41 + "§8|§ft:§7" + var39 + "§8|§fy:§7" + var37 + "§8|§fs:§7" + var35);
            }

            this.violationScore += var25;
            var4 = this.violationScore > (double)100.0F;
         }

         this.violationScore *= 0.98;
         return var4;
      }
   }

   static {
      long var0 = 1000L;
      INSTANCE = new NcpCheckManager();
      snapshotMaxAgeMs = var0;
   }
}
