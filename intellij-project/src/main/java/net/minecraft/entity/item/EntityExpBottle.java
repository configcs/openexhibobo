package net.minecraft.entity.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityExpBottle extends EntityThrowable {
   public EntityExpBottle(World var1) {
      super(var1);
   }

   public EntityExpBottle(World var1, EntityLivingBase var2) {
      super(var1, var2);
   }

   public EntityExpBottle(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6);
   }

   public float getGravityVelocity() {
      return 0.07F;
   }

   public float getVelocity() {
      return 0.7F;
   }

   public float getInaccuracy() {
      return -20.0F;
   }

   public void onImpact(MovingObjectPosition var1) {
      if (!this.worldObj.isRemote) {
         this.worldObj.playAuxSFX(2002, new BlockPos(this), 0);
         int var3 = 3 + this.worldObj.rand.nextInt(5) + this.worldObj.rand.nextInt(5);

         while(var3 > 0) {
            int var4 = EntityXPOrb.getXPSplit(var3);
            var3 -= var4;
            this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var4));
         }

         this.setDead();
      }

   }
}
