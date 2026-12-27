package net.minecraft.client.renderer.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class TextureClock extends TextureAtlasSprite {
   public double currentAngle;
   public double angleDelta;

   public TextureClock(String var1) {
      super(var1);
   }

   public void updateAnimation() {
      boolean var1 = TextureManager.y();
      if (!this.framesTextureData.isEmpty()) {
         Minecraft var2 = Minecraft.getMinecraft();
         double var3 = (double)0.0F;
         if (var2.theWorld != null && var2.thePlayer != null) {
            var3 = (double)var2.theWorld.getCelestialAngle(1.0F);
            if (!var2.theWorld.provider.a()) {
               var3 = Math.random();
            }
         }

         double var5 = var3 - this.currentAngle;

         while(var5 < (double)-0.5F) {
            ++var5;
            if (!var1) {
               break;
            }
         }

         while(var5 >= (double)0.5F) {
            --var5;
            if (!var1) {
               break;
            }
         }

         var5 = MathHelper.clampDouble(var5, (double)-1.0F, (double)1.0F);
         this.angleDelta += var5 * 0.1;
         this.angleDelta *= 0.8;
         this.currentAngle += this.angleDelta;
         int var7 = (int)((this.currentAngle + (double)1.0F) * (double)this.framesTextureData.size()) % this.framesTextureData.size();

         while(var7 < 0) {
            var7 = (var7 + this.framesTextureData.size()) % this.framesTextureData.size();
            if (!var1) {
               break;
            }
         }

         if (var7 != this.frameCounter) {
            this.frameCounter = var7;
            TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false);
         }
      }

   }
}
