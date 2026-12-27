package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGhast$AIFireballAttack extends EntityAIBase {
   public EntityGhast parentEntity;
   public int attackTimer;
   public static final long a = 5936865295338569688L;

   public EntityGhast$AIFireballAttack(EntityGhast var1) {
      this.parentEntity = var1;
   }

   public boolean shouldExecute() {
      return this.parentEntity.getAttackTarget() != null;
   }

   public void startExecuting() {
      this.attackTimer = 0;
   }

   public void resetTask() {
      this.parentEntity.setAttacking(false);
   }

   public void updateTask() {
      EntityLivingBase var2 = this.parentEntity.getAttackTarget();
      double var3 = (double)64.0F;
      if (var2.getDistanceSqToEntity(this.parentEntity) < var3 * var3 && this.parentEntity.canEntityBeSeen(var2)) {
         World var5 = this.parentEntity.worldObj;
         ++this.attackTimer;
         if (this.attackTimer == 10) {
            var5.playAuxSFXAtEntity((EntityPlayer)null, 1007, new BlockPos(this.parentEntity), 0);
         }

         if (this.attackTimer == 20) {
            double var6 = (double)4.0F;
            Vec3 var8 = this.parentEntity.getLook(1.0F);
            double var9 = var2.posX - (this.parentEntity.posX + var8.xCoord * var6);
            double var11 = var2.getEntityBoundingBox().minY + (double)(var2.height / 2.0F) - ((double)0.5F + this.parentEntity.posY + (double)(this.parentEntity.height / 2.0F));
            double var13 = var2.posZ - (this.parentEntity.posZ + var8.zCoord * var6);
            var5.playAuxSFXAtEntity((EntityPlayer)null, 1008, new BlockPos(this.parentEntity), 0);
            EntityLargeFireball var15 = new EntityLargeFireball(var5, this.parentEntity, var9, var11, var13);
            var15.explosionPower = this.parentEntity.getFireballStrength();
            var15.posX = this.parentEntity.posX + var8.xCoord * var6;
            var15.posY = this.parentEntity.posY + (double)(this.parentEntity.height / 2.0F) + (double)0.5F;
            var15.posZ = this.parentEntity.posZ + var8.zCoord * var6;
            var5.spawnEntityInWorld(var15);
            this.attackTimer = (int)a;
         }
      } else if (this.attackTimer > 0) {
         --this.attackTimer;
      }

      this.parentEntity.setAttacking(this.attackTimer > 10);
   }
}
