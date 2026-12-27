package net.minecraft.entity.monster;

import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class EntityGhast$GhastMoveHelper extends EntityMoveHelper {
   public EntityGhast parentEntity;
   public int courseChangeCooldown;

   public EntityGhast$GhastMoveHelper(EntityGhast var1) {
      super(var1);
      this.parentEntity = var1;
   }

   public void onUpdateMoveHelper() {
      if (this.update) {
         double var2 = this.posX - this.parentEntity.posX;
         double var4 = this.posY - this.parentEntity.posY;
         double var6 = this.posZ - this.parentEntity.posZ;
         double var8 = var2 * var2 + var4 * var4 + var6 * var6;
         if (this.courseChangeCooldown-- <= 0) {
            this.courseChangeCooldown += this.parentEntity.getRNG().nextInt(5) + 2;
            var8 = (double)MathHelper.sqrt_double(var8);
            if (this.isNotColliding(this.posX, this.posY, this.posZ, var8)) {
               EntityGhast var10000 = this.parentEntity;
               var10000.motionX += var2 / var8 * 0.1;
               var10000 = this.parentEntity;
               var10000.motionY += var4 / var8 * 0.1;
               var10000 = this.parentEntity;
               var10000.motionZ += var6 / var8 * 0.1;
            } else {
               this.update = false;
            }
         }
      }

   }

   public boolean isNotColliding(double var1, double var3, double var5, double var7) {
      double var10 = (var1 - this.parentEntity.posX) / var7;
      double var12 = (var3 - this.parentEntity.posY) / var7;
      double var14 = (var5 - this.parentEntity.posZ) / var7;
      AxisAlignedBB var16 = this.parentEntity.getEntityBoundingBox();

      for(int var17 = 1; (double)var17 < var7; ++var17) {
         var16 = var16.offset(var10, var12, var14);
         if (!this.parentEntity.worldObj.getCollidingBoundingBoxes(this.parentEntity, var16).isEmpty()) {
            return false;
         }
      }

      return true;
   }
}
