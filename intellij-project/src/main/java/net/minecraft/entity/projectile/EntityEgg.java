package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityEgg extends EntityThrowable {
   public EntityEgg(World var1) {
      super(var1);
   }

   public EntityEgg(World var1, EntityLivingBase var2) {
      super(var1, var2);
   }

   public EntityEgg(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6);
   }

   public void onImpact(MovingObjectPosition var1) {
      if (var1.entityHit != null) {
         var1.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
      }

      if (!this.worldObj.isRemote && this.rand.nextInt(8) == 0) {
         byte var3 = 1;
         if (this.rand.nextInt(32) == 0) {
            var3 = 4;
         }

         int var4 = 0;
         if (var4 < var3) {
            EntityChicken var5 = new EntityChicken(this.worldObj);
            var5.setGrowingAge(-24000);
            var5.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
            this.worldObj.spawnEntityInWorld(var5);
            ++var4;
         }
      }

      double var6 = 0.08;
      int var8 = 0;
      if (var8 < 8) {
         this.worldObj.spawnParticle(EnumParticleTypes.ITEM_CRACK, this.posX, this.posY, this.posZ, ((double)this.rand.nextFloat() - (double)0.5F) * 0.08, ((double)this.rand.nextFloat() - (double)0.5F) * 0.08, ((double)this.rand.nextFloat() - (double)0.5F) * 0.08, new int[]{Item.getIdFromItem(Items.egg)});
         ++var8;
      }

      if (!this.worldObj.isRemote) {
         this.setDead();
      }

   }
}
