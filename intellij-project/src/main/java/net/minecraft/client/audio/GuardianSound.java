package net.minecraft.client.audio;

import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.ResourceLocation;

public class GuardianSound extends MovingSound {
   public final EntityGuardian guardian;
   public static final String b = "minecraft:mob.guardian.attack";

   public GuardianSound(EntityGuardian var1) {
      super(new ResourceLocation("minecraft:mob.guardian.attack"));
      this.guardian = var1;
      this.attenuationType = ISound$AttenuationType.NONE;
      this.repeat = true;
      this.repeatDelay = 0;
   }

   public void update() {
      if (!this.guardian.isDead && this.guardian.hasTargetedEntity()) {
         this.G = (float)this.guardian.posX;
         this.a = (float)this.guardian.posY;
         this.s = (float)this.guardian.posZ;
         float var2 = this.guardian.I(0.0F);
         this.W = 0.0F + 1.0F * var2 * var2;
         this.o = 0.7F + 0.5F * var2;
      } else {
         this.donePlaying = true;
      }

   }
}
