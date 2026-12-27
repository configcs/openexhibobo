package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;

public class EntityAIHurtByTarget extends EntityAITarget {
   public boolean entityCallsForHelp;
   public int revengeTimerOld;
   public final Class[] targetClasses;

   public EntityAIHurtByTarget(EntityCreature var1, boolean var2, Class[] var3) {
      super(var1, false);
      this.entityCallsForHelp = var2;
      this.targetClasses = var3;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      int var1 = this.taskOwner.getRevengeTimer();
      return var1 != this.revengeTimerOld && this.isSuitableTarget(this.taskOwner.getAITarget(), false);
   }

   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.taskOwner.getAITarget());
      this.revengeTimerOld = this.taskOwner.getRevengeTimer();
      if (this.entityCallsForHelp) {
         double var2 = this.getTargetDistance();

         for(EntityCreature var5 : client.util.DecompilerRuntime.<EntityCreature>asIterable(this.taskOwner.worldObj.getEntitiesWithinAABB(this.taskOwner.getClass(), (new AxisAlignedBB(this.taskOwner.posX, this.taskOwner.posY, this.taskOwner.posZ, this.taskOwner.posX + (double)1.0F, this.taskOwner.posY + (double)1.0F, this.taskOwner.posZ + (double)1.0F)).p(var2, (double)10.0F, var2)))) {
            if (this.taskOwner != var5 && var5.getAttackTarget() == null && !var5.isOnSameTeam(this.taskOwner.getAITarget())) {
               boolean var6 = false;

               for(Class var10 : this.targetClasses) {
                  if (var5.getClass() == var10) {
                     var6 = true;
                     break;
                  }
               }

               if (!var6) {
                  this.setEntityAttackTarget(var5, this.taskOwner.getAITarget());
               }
            }
         }
      }

      super.startExecuting();
   }

   public void setEntityAttackTarget(EntityCreature var1, EntityLivingBase var2) {
      var1.setAttackTarget(var2);
   }
}
