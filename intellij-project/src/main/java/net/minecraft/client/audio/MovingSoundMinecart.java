package net.minecraft.client.audio;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class MovingSoundMinecart extends MovingSound {
   public final EntityMinecart minecart;
   public float distance = 0.0F;
   public static final String b = "minecraft:minecart.base";

   public MovingSoundMinecart(EntityMinecart var1) {
      super(new ResourceLocation("minecraft:minecart.base"));
      this.minecart = var1;
      this.repeat = true;
      this.repeatDelay = 0;
   }

   public void update() {
      if (this.minecart.isDead) {
         this.donePlaying = true;
      } else {
         this.G = (float)this.minecart.posX;
         this.a = (float)this.minecart.posY;
         this.s = (float)this.minecart.posZ;
         float var2 = MathHelper.sqrt_double(this.minecart.motionX * this.minecart.motionX + this.minecart.motionZ * this.minecart.motionZ);
         if ((double)var2 >= 0.01) {
            this.distance = MathHelper.clamp_float(this.distance + 0.0025F, 0.0F, 1.0F);
            this.W = 0.0F + MathHelper.clamp_float(var2, 0.0F, 0.5F) * 0.7F;
         } else {
            this.distance = 0.0F;
            this.W = 0.0F;
         }
      }

   }
}
