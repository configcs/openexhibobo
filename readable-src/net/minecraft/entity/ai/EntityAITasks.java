package net.minecraft.entity.ai;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAITasks {
   public static final Logger logger = LogManager.getLogger();
   public List taskEntries = Lists.newArrayList();
   public List executingTaskEntries = Lists.newArrayList();
   public final Profiler theProfiler;
   public int tickCount;
   public int tickRate;
   public static final long b = -5896098333348331517L;

   public EntityAITasks(Profiler var1) {
      this.tickRate = (int)b;
      this.theProfiler = var1;
   }

   public void addTask(int var1, EntityAIBase var2) {
      this.taskEntries.add(new EntityAITasks$EntityAITaskEntry(this, var1, var2));
   }

   public void removeTask(EntityAIBase var1) {
      Iterator var3 = this.taskEntries.iterator();

      while(var3.hasNext()) {
         EntityAITasks$EntityAITaskEntry var4 = (EntityAITasks$EntityAITaskEntry)var3.next();
         EntityAIBase var5 = var4.action;
         if (var5 == var1) {
            if (this.executingTaskEntries.contains(var4)) {
               var5.resetTask();
               this.executingTaskEntries.remove(var4);
            }

            var3.remove();
         }
      }

   }

   public void onUpdateTasks() {
      this.theProfiler.startSection("goalSetup");
      if (this.tickCount++ % this.tickRate == 0) {
         for(EntityAITasks$EntityAITaskEntry var3 : client.util.DecompilerRuntime.<EntityAITasks$EntityAITaskEntry>asIterable(this.taskEntries)) {
            boolean var4 = this.executingTaskEntries.contains(var3);
            if (var4) {
               if (this.canUse(var3) && this.canContinue(var3)) {
                  continue;
               }

               var3.action.resetTask();
               this.executingTaskEntries.remove(var3);
            }

            if (this.canUse(var3) && var3.action.shouldExecute()) {
               var3.action.startExecuting();
               this.executingTaskEntries.add(var3);
            }
         }
      } else {
         Iterator var5 = this.executingTaskEntries.iterator();

         while(var5.hasNext()) {
            EntityAITasks$EntityAITaskEntry var7 = (EntityAITasks$EntityAITaskEntry)var5.next();
            if (!this.canContinue(var7)) {
               var7.action.resetTask();
               var5.remove();
            }
         }
      }

      this.theProfiler.endSection();
      this.theProfiler.startSection("goalTick");

      for(EntityAITasks$EntityAITaskEntry var8 : client.util.DecompilerRuntime.<EntityAITasks$EntityAITaskEntry>asIterable(this.executingTaskEntries)) {
         var8.action.updateTask();
      }

      this.theProfiler.endSection();
   }

   public boolean canContinue(EntityAITasks$EntityAITaskEntry var1) {
      boolean var2 = var1.action.continueExecuting();
      return var2;
   }

   public boolean canUse(EntityAITasks$EntityAITaskEntry var1) {
      for(EntityAITasks$EntityAITaskEntry var4 : client.util.DecompilerRuntime.<EntityAITasks$EntityAITaskEntry>asIterable(this.taskEntries)) {
         if (var4 != var1) {
            if (var1.priority >= var4.priority) {
               if (!this.areTasksCompatible(var1, var4) && this.executingTaskEntries.contains(var4)) {
                  return false;
               }
            } else if (!var4.action.isInterruptible() && this.executingTaskEntries.contains(var4)) {
               return false;
            }
         }
      }

      return true;
   }

   public boolean areTasksCompatible(EntityAITasks$EntityAITaskEntry var1, EntityAITasks$EntityAITaskEntry var2) {
      return (var1.action.getMutexBits() & var2.action.getMutexBits()) == 0;
   }
}
