package net.minecraft.entity.ai;

public class EntityAITasks$EntityAITaskEntry {
   public EntityAIBase action;
   public int priority;

   public EntityAITasks$EntityAITaskEntry(final EntityAITasks var1, int var2, EntityAIBase var3) {
      this.priority = var2;
      this.action = var3;
   }
}
