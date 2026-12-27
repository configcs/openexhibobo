package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import java.nio.ByteBuffer;
import java.util.Properties;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TextureAnimation {
   public String sourceTexture = null;
   public String targetTexture = null;
   ResourceLocation resource = null;
   public int glTextureId = -1;
   public int targetX = 0;
   public int targetY = 0;
   public int frameWidth = 0;
   public int frameHeight = 0;
   public TextureAnimationFrame[] textureAnimationFrameArray = null;
   public int activeFrame = 0;
   public boolean interpolate = false;
   public int interpolationStep = 0;
   public ByteBuffer byteBuffer = null;
   byte[] byteValArray = null;
   public ByteBuffer byteBuffer_2 = null;
   public boolean active = true;
   public boolean hasTexture = true;

   public TextureAnimation(String var1, byte[] var2, String var3, ResourceLocation var4, int var5, int var6, int var7, int var8, Properties var9) {
      this.sourceTexture = var1;
      this.targetTexture = var3;
      this.resource = var4;
      this.targetX = var5;
      this.targetY = var6;
      this.frameWidth = var7;
      this.frameHeight = var8;
      int var11 = var7 * var8 * 4;
      if (var2.length % var11 != 0) {
         int var23 = var2.length;
         Config.warn("Invalid animated texture length: " + var23 + ", frameWidth: " + var7 + ", frameHeight: " + var8);
      }

      this.byteValArray = var2;
      int var12 = var2.length / var11;
      if (var9.get("tile.0") != null) {
         int var13 = 0;
         if (var9.get("tile." + var13) != null) {
            var12 = var13 + 1;
            ++var13;
         }
      }

      String var25 = (String)var9.get("duration");
      int var14 = Math.max(Config.parseInt(var25, 1), 1);
      this.textureAnimationFrameArray = new TextureAnimationFrame[var12];
      int var15 = 0;
      if (var15 < this.textureAnimationFrameArray.length) {
         String var16 = (String)var9.get("tile." + var15);
         int var17 = Config.parseInt(var16, var15);
         String var18 = (String)var9.get("duration." + var15);
         int var19 = Math.max(Config.parseInt(var18, var14), 1);
         TextureAnimationFrame var20 = new TextureAnimationFrame(var17, var19);
         this.textureAnimationFrameArray[var15] = var20;
         ++var15;
      }

      this.interpolate = Config.parseBoolean(var9.getProperty("interpolate"), false);
      this.interpolationStep = Config.parseInt(var9.getProperty("skip"), 0);
      if (this.interpolate) {
         this.byteBuffer = GLAllocation.createDirectByteBuffer(var11);
      }

   }

   public boolean updateFrame() {
      TextureAnimationFrame var1 = this.getTextureAnimationFrame();
      if (var1 == null) {
         return false;
      } else {
         ++var1.ticks;
         if (var1.ticks < var1.duration) {
            return this.interpolate;
         } else {
            var1.ticks = 0;
            ++this.activeFrame;
            if (this.activeFrame >= this.textureAnimationFrameArray.length) {
               this.activeFrame = 0;
            }

            return true;
         }
      }
   }

   public TextureAnimationFrame getTextureAnimationFrame() {
      return this.computeTextureAnimationFrame(this.activeFrame);
   }

   public TextureAnimationFrame computeTextureAnimationFrame(int var1) {
      if (this.textureAnimationFrameArray.length <= 0) {
         return null;
      } else {
         if (var1 < 0 || var1 >= this.textureAnimationFrameArray.length) {
            var1 = 0;
         }

         TextureAnimationFrame var2 = this.textureAnimationFrameArray[var1];
         return var2;
      }
   }

   public int getFrameCount() {
      return this.textureAnimationFrameArray.length;
   }

   public void updateAnimation() {
      if (this.hasTexture) {
         if (this.glTextureId < 0) {
            ITextureObject var2 = CustomTextureManager.getITextureObjectForResourceLocation(this.resource);
            if (var2 == null) {
               this.hasTexture = false;
               return;
            }

            this.glTextureId = var2.getGlTextureId();
         }

         if (this.byteBuffer_2 == null) {
            this.byteBuffer_2 = GLAllocation.createDirectByteBuffer(this.byteValArray.length);
            this.byteBuffer_2.put(this.byteValArray);
            this.byteBuffer_2.flip();
            this.byteValArray = null;
         }

         this.active = !RenderBitsets.isEnabled() || RenderBitsets.matches_2(this.glTextureId);
         if (this.updateFrame() && this.active) {
            int var8 = this.frameWidth * this.frameHeight * 4;
            TextureAnimationFrame var3 = this.getTextureAnimationFrame();
            if (var3 != null) {
               int var4 = var8 * var3.index;
               if (var4 + var8 <= this.byteBuffer_2.limit()) {
                  if (this.interpolate && var3.ticks > 0) {
                     if (this.interpolationStep > 1 && var3.ticks % this.interpolationStep != 0) {
                        return;
                     }

                     TextureAnimationFrame var5 = this.computeTextureAnimationFrame(this.activeFrame + 1);
                     double var6 = (double)var3.ticks / (double)var3.duration;
                     this.renderInterpolatedFrame(var3, var5, var6);
                  }

                  this.byteBuffer_2.position(var4);
                  GlStateManager.bindTexture(this.glTextureId);
                  GL11.glTexSubImage2D(3553, 0, this.targetX, this.targetY, this.frameWidth, this.frameHeight, 6408, 5121, this.byteBuffer_2);
               }
            }
         }
      }

   }

   public void renderInterpolatedFrame(TextureAnimationFrame var1, TextureAnimationFrame var2, double var3) {
      int var6 = this.frameWidth * this.frameHeight * 4;
      int var7 = var6 * var1.index;
      if (var7 + var6 <= this.byteBuffer_2.limit()) {
         int var8 = var6 * var2.index;
         if (var8 + var6 <= this.byteBuffer_2.limit()) {
            this.byteBuffer.clear();
            int var9 = 0;
            if (var9 < var6) {
               int var10 = this.byteBuffer_2.get(var7 + var9) & 255;
               int var11 = this.byteBuffer_2.get(var8 + var9) & 255;
               int var12 = this.lerpComponent(var10, var11, var3);
               byte var13 = (byte)var12;
               this.byteBuffer.put(var13);
               ++var9;
            }

            this.byteBuffer.flip();
            GlStateManager.bindTexture(this.glTextureId);
            GL11.glTexSubImage2D(3553, 0, this.targetX, this.targetY, this.frameWidth, this.frameHeight, 6408, 5121, this.byteBuffer);
         }
      }

   }

   public int lerpComponent(int var1, int var2, double var3) {
      return (int)((double)var1 * ((double)1.0F - var3) + (double)var2 * var3);
   }

   public String getText() {
      return this.sourceTexture;
   }

   public String getText_2() {
      return this.targetTexture;
   }

   public ResourceLocation getResource() {
      return this.resource;
   }

   public boolean isActive() {
      return this.active;
   }
}
