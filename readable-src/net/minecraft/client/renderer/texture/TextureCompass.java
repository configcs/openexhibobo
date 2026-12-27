package net.minecraft.client.renderer.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TextureCompass extends TextureAtlasSprite {
   public double currentAngle;
   public double angleDelta;
   public static String locationSprite;

   public TextureCompass(String var1) {
      super(var1);
      locationSprite = var1;
   }

   public void updateAnimation() {
      Minecraft var2 = Minecraft.getMinecraft();
      if (var2.theWorld != null && var2.thePlayer != null) {
         this.updateCompass(var2.theWorld, var2.thePlayer.posX, var2.thePlayer.posZ, (double)var2.thePlayer.rotationYaw, false, false);
      } else {
         this.updateCompass((World)null, (double)0.0F, (double)0.0F, (double)0.0F, true, false);
      }

   }

   public void updateCompass(World var1, double var2, double var4, double var6, boolean var8, boolean var9) {
      boolean var10 = TextureManager.y();
      if (!this.framesTextureData.isEmpty()) {
         double var11 = (double)0.0F;
         if (var1 != null && !var8) {
            BlockPos var13 = var1.getSpawnPoint();
            double var14 = (double)var13.getX() - var2;
            double var16 = (double)var13.getZ() - var4;
            var6 %= (double)360.0F;
            var11 = -((var6 - (double)90.0F) * Math.PI / (double)180.0F - Math.atan2(var16, var14));
            if (!var1.provider.a()) {
               var11 = Math.random() * Math.PI * (double)2.0F;
            }
         }

         label56: {
            if (var9) {
               this.currentAngle = var11;
               if (var10) {
                  break label56;
               }
            }

            double var19 = var11 - this.currentAngle;

            while(var19 < -Math.PI) {
               var19 += (Math.PI * 2D);
               if (!var10) {
                  break;
               }
            }

            while(var19 >= Math.PI) {
               var19 -= (Math.PI * 2D);
               if (!var10) {
                  break;
               }
            }

            var19 = MathHelper.clampDouble(var19, (double)-1.0F, (double)1.0F);
            this.angleDelta += var19 * 0.1;
            this.angleDelta *= 0.8;
            this.currentAngle += this.angleDelta;
         }

         int var21 = (int)((this.currentAngle / (Math.PI * 2D) + (double)1.0F) * (double)this.framesTextureData.size()) % this.framesTextureData.size();

         while(var21 < 0) {
            var21 = (var21 + this.framesTextureData.size()) % this.framesTextureData.size();
            if (!var10) {
               break;
            }
         }

         if (var21 != this.frameCounter) {
            this.frameCounter = var21;
            TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false);
         }
      }

   }
}
