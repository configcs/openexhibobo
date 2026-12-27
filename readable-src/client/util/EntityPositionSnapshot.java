package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Timer;

public class EntityPositionSnapshot {
   public final Minecraft mc = Minecraft.getMinecraft();
   public Timer timer;
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;

   public EntityPositionSnapshot(Entity var1) {
      if (this.timer == null) {
         this.timer = this.mc.timer;
      }

      this.x = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * (double)this.timer.renderPartialTicks;
      this.y = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * (double)this.timer.renderPartialTicks;
      this.z = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * (double)this.timer.renderPartialTicks;
      this.setAmount(var1.rotationYaw);
      this.setAmount_2(var1.rotationPitch);
      if (var1 instanceof EntityPlayer var3 && Minecraft.getMinecraft().gameSettings.viewBobbing && var1 == Minecraft.getMinecraft().thePlayer) {
         this.setAmount(this.getAmount() + var3.prevCameraYaw + (var3.cameraYaw - var3.prevCameraYaw) * this.timer.renderPartialTicks);
         this.setAmount_2(this.getAmount_2() + var3.qz + (var3.qk - var3.qz) * this.timer.renderPartialTicks);
      }

      if (var1 instanceof EntityLivingBase var4) {
         this.setAmount(var4.rotationYawHead);
      }

   }

   public EntityPositionSnapshot(Entity var1, double var2, double var4, double var6, double var8, double var10) {
      this.x = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * (double)this.timer.renderPartialTicks;
      this.y = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * (double)this.timer.renderPartialTicks;
      this.z = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * (double)this.timer.renderPartialTicks;
      this.setAmount(var1.rotationYaw);
      this.setAmount_2(var1.rotationPitch);
      if (var1 instanceof EntityPlayer var12 && Minecraft.getMinecraft().gameSettings.viewBobbing && var1 == Minecraft.getMinecraft().thePlayer) {
         this.setAmount(this.getAmount() + var12.prevCameraYaw + (var12.cameraYaw - var12.prevCameraYaw) * this.timer.renderPartialTicks);
         this.setAmount_2(this.getAmount_2() + var12.qz + (var12.qk - var12.qz) * this.timer.renderPartialTicks);
      }

      this.x += var2;
      this.y += var4;
      this.z += var6;
      this.yaw += (float)var8;
      this.pitch += (float)var10;
   }

   public EntityPositionSnapshot(double var1, double var3, double var5, float var7, float var8) {
      this.setVal(var1);
      this.y = var3;
      this.z = var5;
      this.setAmount(var7);
      this.setAmount_2(var8);
   }

   public double getVal() {
      return this.x;
   }

   public void setVal(double var1) {
      this.x = var1;
   }

   public double getVal_2() {
      return this.y;
   }

   public void setVal_2(double var1) {
      this.y = var1;
   }

   public double getVal_3() {
      return this.z;
   }

   public void setVal_3(double var1) {
      this.z = var1;
   }

   public float getAmount() {
      return this.yaw;
   }

   public void setAmount(float var1) {
      this.yaw = var1;
   }

   public float getAmount_2() {
      return this.pitch;
   }

   public void setAmount_2(float var1) {
      this.pitch = var1;
   }

   public static float[] computeAmountArray(double var0, double var2, double var4, double var6, double var8, double var10) {
      float[] var13 = new float[2];
      double var14 = var6 - var0;
      double var16 = var10 - var4;
      double var18 = var8 - var2;
      double var20 = Math.sqrt(var16 * var16 + var14 * var14);
      double var22 = -Math.toDegrees(Math.atan(var18 / var20));
      var13[1] = (float)var22;
      double var24 = (double)0.0F;
      if (var16 >= (double)0.0F && var14 >= (double)0.0F) {
         var24 = Math.toDegrees(-Math.atan(var14 / var16));
      } else if (var16 >= (double)0.0F && var14 <= (double)0.0F) {
         var24 = Math.toDegrees(-Math.atan(var14 / var16));
      } else if (var16 <= (double)0.0F && var14 >= (double)0.0F) {
         var24 = (double)-90.0F + Math.toDegrees(Math.atan(var16 / var14));
      } else if (var16 <= (double)0.0F && var14 <= (double)0.0F) {
         var24 = (double)90.0F + Math.toDegrees(Math.atan(var16 / var14));
      }

      var13[0] = (float)var24;
      return var13;
   }
}
