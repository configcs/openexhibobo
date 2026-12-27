package net.minecraft.client.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityOtherPlayerMP extends AbstractClientPlayer {
   public boolean isItemInUse;
   public int otherPlayerMPPosRotationIncrements;
   public double mm;
   public double mL;
   public double mc;
   public double mI;
   public double mO;

   public EntityOtherPlayerMP(World var1, GameProfile var2) {
      super(var1, var2);
      this.stepHeight = 0.0F;
      this.noClip = true;
      this.renderOffsetY = 0.25F;
      this.renderDistanceWeight = (double)10.0F;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      return true;
   }

   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      this.mm = var1;
      this.mL = var3;
      this.mc = var5;
      this.mI = (double)var7;
      this.mO = (double)var8;
      this.otherPlayerMPPosRotationIncrements = var9;
   }

   public void onUpdate() {
      this.renderOffsetY = 0.0F;
      super.onUpdate();
      this.q9 = this.limbSwingAmount;
      double var2 = this.posX - this.prevPosX;
      double var4 = this.posZ - this.prevPosZ;
      float var6 = MathHelper.sqrt_double(var2 * var2 + var4 * var4) * 4.0F;
      if (var6 > 1.0F) {
         var6 = 1.0F;
      }

      this.limbSwingAmount += (var6 - this.limbSwingAmount) * 0.4F;
      this.limbSwing += this.limbSwingAmount;
      if (!this.isItemInUse && this.isEating() && this.inventory.mainInventory[this.inventory.currentItem] != null) {
         ItemStack var7 = this.inventory.mainInventory[this.inventory.currentItem];
         this.setItemInUse(this.inventory.mainInventory[this.inventory.currentItem], var7.getItem().getMaxItemUseDuration(var7));
         this.isItemInUse = true;
      } else if (this.isItemInUse && !this.isEating()) {
         this.clearItemInUse();
         this.isItemInUse = false;
      }

   }

   public void onLivingUpdate() {
      if (this.otherPlayerMPPosRotationIncrements > 0) {
         double var2 = this.posX + (this.mm - this.posX) / (double)this.otherPlayerMPPosRotationIncrements;
         double var4 = this.posY + (this.mL - this.posY) / (double)this.otherPlayerMPPosRotationIncrements;
         double var6 = this.posZ + (this.mc - this.posZ) / (double)this.otherPlayerMPPosRotationIncrements;

         double var8;
         for(var8 = this.mI - (double)this.rotationYaw; var8 < (double)-180.0F; var8 += (double)360.0F) {
         }

         while(var8 >= (double)180.0F) {
            var8 -= (double)360.0F;
         }

         this.rotationYaw = (float)((double)this.rotationYaw + var8 / (double)this.otherPlayerMPPosRotationIncrements);
         this.rotationPitch = (float)((double)this.rotationPitch + (this.mO - (double)this.rotationPitch) / (double)this.otherPlayerMPPosRotationIncrements);
         --this.otherPlayerMPPosRotationIncrements;
         this.setPosition(var2, var4, var6);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      }

      this.prevCameraYaw = this.cameraYaw;
      this.updateArmSwingProgress();
      float var10 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      float var3 = (float)Math.atan(-this.motionY * (double)0.2F) * 15.0F;
      if (var10 > 0.1F) {
         var10 = 0.1F;
      }

      if (!this.onGround || this.getHealth() <= 0.0F) {
         var10 = 0.0F;
      }

      if (this.onGround || this.getHealth() <= 0.0F) {
         var3 = 0.0F;
      }

      this.cameraYaw += (var10 - this.cameraYaw) * 0.4F;
      this.qk += (var3 - this.qk) * 0.8F;
   }

   public void setCurrentItemOrArmor(int var1, ItemStack var2) {
      if (var1 == 0) {
         this.inventory.mainInventory[this.inventory.currentItem] = var2;
      } else {
         this.inventory.armorInventory[var1 - 1] = var2;
      }

   }

   public void addChatMessage(IChatComponent var1) {
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var1);
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return false;
   }

   public BlockPos getPosition() {
      return new BlockPos(this.posX + (double)0.5F, this.posY + (double)0.5F, this.posZ + (double)0.5F);
   }
}
