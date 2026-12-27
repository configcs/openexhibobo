package client.event;

import net.minecraft.entity.EntityLivingBase;

public class RenderEntityEvent extends Event {
   public EntityLivingBase entityLivingBase;
   public boolean preRender;
   public float limbSwing;
   public float limbSwingAmount;
   public float ageInTicks;
   public float netHeadYaw;
   public float headPitch;
   public float renderYawOffset;
   public float scale;

   public void dispatch(EntityLivingBase var1, boolean var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      this.entityLivingBase = var1;
      this.preRender = var2;
      this.limbSwing = var3;
      this.limbSwingAmount = var4;
      this.ageInTicks = var5;
      this.netHeadYaw = var6;
      this.headPitch = var7;
      this.renderYawOffset = var8;
      this.scale = var9;
      super.fire();
   }

   public void dispatch(EntityLivingBase var1, boolean var2) {
      this.entityLivingBase = var1;
      this.preRender = var2;
      super.fire();
   }

   public EntityLivingBase getEntityLivingBase() {
      return this.entityLivingBase;
   }

   public boolean isPreRender() {
      return this.preRender;
   }

   public boolean isPostRender() {
      return !this.preRender;
   }

   public float getAmount() {
      return this.limbSwing;
   }

   public void setAmount(float var1) {
      this.limbSwing = var1;
   }

   public float getAmount_2() {
      return this.limbSwingAmount;
   }

   public void setAmount_2(float var1) {
      this.limbSwingAmount = var1;
   }

   public float getAmount_3() {
      return this.ageInTicks;
   }

   public void setAmount_3(float var1) {
      this.ageInTicks = var1;
   }

   public float getAmount_4() {
      return this.netHeadYaw;
   }

   public void setAmount_4(float var1) {
      this.netHeadYaw = var1;
   }

   public float getAmount_5() {
      return this.headPitch;
   }

   public void setAmount_5(float var1) {
      this.headPitch = var1;
   }

   public float getAmount_7() {
      return this.scale;
   }

   public void setAmount_7(float var1) {
      this.scale = var1;
   }

   public float getAmount_6() {
      return this.renderYawOffset;
   }

   public void setAmount_6(float var1) {
      this.renderYawOffset = var1;
   }
}
