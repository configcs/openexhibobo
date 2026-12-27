package net.minecraft.entity.passive;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

public class EntitySquid$AIMoveRandom extends EntityAIBase {
   public EntitySquid squid;

   public EntitySquid$AIMoveRandom(EntitySquid var1) {
      this.squid = var1;
   }

   public boolean shouldExecute() {
      return true;
   }

   public void updateTask() {
      int var2 = this.squid.W();
      if (var2 > 100) {
         this.squid.D(0.0F, 0.0F, 0.0F);
      } else if (this.squid.getRNG().nextInt(50) == 0 || !EntitySquid.access$000(this.squid) || !this.squid.WAlt()) {
         float var3 = this.squid.getRNG().nextFloat() * (float)Math.PI * 2.0F;
         float var4 = MathHelper.cos(var3) * 0.2F;
         float var5 = -0.1F + this.squid.getRNG().nextFloat() * 0.2F;
         float var6 = MathHelper.sin(var3) * 0.2F;
         this.squid.D(var4, var5, var6);
      }

   }
}
