package net.minecraft.entity.ai;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityAIMate extends EntityAIBase {
   public EntityAnimal theAnimal;
   World theWorld;
   public EntityAnimal targetMate;
   int spawnBabyDelay;
   double moveSpeed;
   public static final String a = "doMobLoot";

   public EntityAIMate(EntityAnimal var1, double var2) {
      this.theAnimal = var1;
      this.theWorld = var1.worldObj;
      this.moveSpeed = var2;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (!this.theAnimal.isInLove()) {
         return false;
      } else {
         this.targetMate = this.getNearbyMate();
         return this.targetMate != null;
      }
   }

   public boolean continueExecuting() {
      return this.targetMate.isEntityAlive() && this.targetMate.isInLove() && this.spawnBabyDelay < 60;
   }

   public void resetTask() {
      this.targetMate = null;
      this.spawnBabyDelay = 0;
   }

   public void updateTask() {
      this.theAnimal.getLookHelper().setLookPositionWithEntity(this.targetMate, 10.0F, (float)this.theAnimal.getVerticalFaceSpeed());
      this.theAnimal.getNavigator().tryMoveToEntityLiving(this.targetMate, this.moveSpeed);
      ++this.spawnBabyDelay;
      if (this.spawnBabyDelay >= 60 && this.theAnimal.getDistanceSqToEntity(this.targetMate) < (double)9.0F) {
         this.spawnBaby();
      }

   }

   public EntityAnimal getNearbyMate() {
      float var2 = 8.0F;
      List var3 = this.theWorld.getEntitiesWithinAABB(this.theAnimal.getClass(), this.theAnimal.getEntityBoundingBox().p((double)var2, (double)var2, (double)var2));
      double var4 = Double.MAX_VALUE;
      EntityAnimal var6 = null;

      for(EntityAnimal var8 : client.util.DecompilerRuntime.<EntityAnimal>asIterable(var3)) {
         if (this.theAnimal.canMateWith(var8) && this.theAnimal.getDistanceSqToEntity(var8) < var4) {
            var6 = var8;
            var4 = this.theAnimal.getDistanceSqToEntity(var8);
         }
      }

      return var6;
   }

   public void spawnBaby() {
      EntityAgeable var2 = this.theAnimal.createChild(this.targetMate);
      if (var2 != null) {
         EntityPlayer var3 = this.theAnimal.getPlayerInLove();
         if (var3 == null && this.targetMate.getPlayerInLove() != null) {
            var3 = this.targetMate.getPlayerInLove();
         }

         if (var3 != null) {
            var3.triggerAchievement(StatList.animalsBredStat);
            if (this.theAnimal instanceof EntityCow) {
               var3.triggerAchievement(AchievementList.breedCow);
            }
         }

         this.theAnimal.setGrowingAge(6000);
         this.targetMate.setGrowingAge(6000);
         this.theAnimal.resetInLove();
         this.targetMate.resetInLove();
         var2.setGrowingAge(-24000);
         var2.setLocationAndAngles(this.theAnimal.posX, this.theAnimal.posY, this.theAnimal.posZ, 0.0F, 0.0F);
         this.theWorld.spawnEntityInWorld(var2);
         Random var4 = this.theAnimal.getRNG();

         for(int var5 = 0; var5 < 7; ++var5) {
            double var6 = var4.nextGaussian() * 0.02;
            double var8 = var4.nextGaussian() * 0.02;
            double var10 = var4.nextGaussian() * 0.02;
            double var12 = var4.nextDouble() * (double)this.theAnimal.width * (double)2.0F - (double)this.theAnimal.width;
            double var14 = (double)0.5F + var4.nextDouble() * (double)this.theAnimal.height;
            double var16 = var4.nextDouble() * (double)this.theAnimal.width * (double)2.0F - (double)this.theAnimal.width;
            this.theWorld.spawnParticle(EnumParticleTypes.HEART, this.theAnimal.posX + var12, this.theAnimal.posY + var14, this.theAnimal.posZ + var16, var6, var8, var10, new int[0]);
         }

         if (this.theWorld.getGameRules().getBoolean("doMobLoot")) {
            this.theWorld.spawnEntityInWorld(new EntityXPOrb(this.theWorld, this.theAnimal.posX, this.theAnimal.posY, this.theAnimal.posZ, var4.nextInt(7) + 1));
         }
      }

   }
}
