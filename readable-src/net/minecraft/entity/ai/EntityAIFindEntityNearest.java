package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAIFindEntityNearest extends EntityAIBase {
   public static final Logger LOGGER = LogManager.getLogger();
   public EntityLiving mob;
   public final Predicate i;
   public final EntityAINearestAttackableTarget$Sorter l;
   public EntityLivingBase target;
   public Class Q;
   public static final String a = "Use NearestAttackableTargetGoal.class for PathfinerMob mobs!";

   public EntityAIFindEntityNearest(EntityLiving var1, Class var2) {
      this.mob = var1;
      this.Q = var2;
      if (var1 instanceof EntityCreature) {
         LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
      }

      this.i = new EntityAIFindEntityNearest$1(this);
      this.l = new EntityAINearestAttackableTarget$Sorter(var1);
   }

   public boolean shouldExecute() {
      double var1 = this.getFollowRange();
      List var3 = this.mob.worldObj.getEntitiesWithinAABB(this.Q, this.mob.getEntityBoundingBox().p(var1, (double)4.0F, var1), this.i);
      Collections.sort(var3, this.l);
      if (var3.isEmpty()) {
         return false;
      } else {
         this.target = (EntityLivingBase)var3.get(0);
         return true;
      }
   }

   public boolean continueExecuting() {
      EntityLivingBase var1 = this.mob.getAttackTarget();
      if (var1 == null) {
         return false;
      } else if (!var1.isEntityAlive()) {
         return false;
      } else {
         double var2 = this.getFollowRange();
         return this.mob.getDistanceSqToEntity(var1) > var2 * var2 ? false : !(var1 instanceof EntityPlayerMP) || !((EntityPlayerMP)var1).theItemInWorldManager.isCreative();
      }
   }

   public void startExecuting() {
      this.mob.setAttackTarget(this.target);
      super.startExecuting();
   }

   public void resetTask() {
      this.mob.setAttackTarget((EntityLivingBase)null);
      super.startExecuting();
   }

   public double getFollowRange() {
      IAttributeInstance var1 = this.mob.getEntityAttribute(SharedMonsterAttributes.followRange);
      return var1 == null ? (double)16.0F : var1.getAttributeValue();
   }
}
