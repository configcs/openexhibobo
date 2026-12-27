package client.event;

import net.minecraft.entity.Entity;

public class EntityRenderEvent extends Event {
   public Entity entity;
   public double x;
   public double y;
   public double z;

   public void fire(Entity var1, double var2, double var4, double var6) {
      this.entity = var1;
      this.x = var2;
      this.y = var4;
      this.z = var6;
      super.fire();
   }

   public Entity getEntity() {
      return this.entity;
   }

   public double getVal() {
      return this.x;
   }

   public double getVal_2() {
      return this.y;
   }

   public double getVal_3() {
      return this.z;
   }
}
