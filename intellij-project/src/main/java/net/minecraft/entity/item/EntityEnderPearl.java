package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityEnderPearl extends EntityThrowable {
   public EntityLivingBase m1;
   public static final String cb = "doMobSpawning";

   public EntityEnderPearl(World var1) {
      super(var1);
   }

   public EntityEnderPearl(World var1, EntityLivingBase var2) {
      super(var1, var2);
      this.m1 = var2;
   }

   public EntityEnderPearl(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6);
   }

   public void onImpact(MovingObjectPosition var1) {
      EntityLivingBase var3 = this.getThrower();
      if (var1.entityHit != null) {
         if (var1.entityHit == this.m1) {
            return;
         }

         var1.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, var3), 0.0F);
      }

      int var4 = 0;
      if (var4 < 32) {
         this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, this.posX, this.posY + this.rand.nextDouble() * (double)2.0F, this.posZ, this.rand.nextGaussian(), (double)0.0F, this.rand.nextGaussian(), new int[0]);
         ++var4;
      }

      if (!this.worldObj.isRemote) {
         if (var3 instanceof EntityPlayerMP) {
            EntityPlayerMP var7 = (EntityPlayerMP)var3;
            if (var7.playerNetServerHandler.getNetworkManager().isChannelOpen() && var7.worldObj == this.worldObj && !var7.isPlayerSleeping()) {
               if (this.rand.nextFloat() < 0.05F && this.worldObj.getGameRules().getBoolean("doMobSpawning")) {
                  EntityEndermite var5 = new EntityEndermite(this.worldObj);
                  var5.setSpawnedByPlayer(true);
                  var5.setLocationAndAngles(var3.posX, var3.posY, var3.posZ, var3.rotationYaw, var3.rotationPitch);
                  this.worldObj.spawnEntityInWorld(var5);
               }

               if (var3.isRiding()) {
                  var3.mountEntity((Entity)null);
               }

               var3.setPositionAndUpdate(this.posX, this.posY, this.posZ);
               var3.fallDistance = 0.0F;
               var3.attackEntityFrom(DamageSource.fall, 5.0F);
            }
         } else if (var3 != null) {
            var3.setPositionAndUpdate(this.posX, this.posY, this.posZ);
            var3.fallDistance = 0.0F;
         }

         this.setDead();
      }

   }

   public void onUpdate() {
      EntityLivingBase var2 = this.getThrower();
      if (var2 != null && var2 instanceof EntityPlayer && !var2.isEntityAlive()) {
         this.setDead();
      } else {
         super.onUpdate();
      }

   }
}
