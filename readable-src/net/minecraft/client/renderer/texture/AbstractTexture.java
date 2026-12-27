package net.minecraft.client.renderer.texture;

import client.minecraft.MultiTexID;
import client.minecraft.TextureUtils;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public abstract class AbstractTexture implements ITextureObject {
   public int glTextureId = -1;
   public boolean blur;
   public boolean mipmap;
   public boolean blurLast;
   public boolean mipmapLast;
   public MultiTexID r;

   public void setBlurMipmapDirect(boolean var1, boolean var2) {
      this.blur = var1;
      this.mipmap = var2;
      int var4 = -1;
      short var5 = -1;
      if (var1) {
         var4 = var2 ? 9987 : 9729;
         var5 = 9729;
      } else {
         var4 = var2 ? 9986 : 9728;
         var5 = 9728;
      }

      GlStateManager.bindTexture(this.getGlTextureId());
      GL11.glTexParameteri(3553, 10241, var4);
      GL11.glTexParameteri(3553, 10240, var5);
   }

   public void setBlurMipmap(boolean var1, boolean var2) {
      this.blurLast = this.blur;
      this.mipmapLast = this.mipmap;
      this.setBlurMipmapDirect(var1, var2);
   }

   public void restoreLastBlurMipmap() {
      this.setBlurMipmapDirect(this.blurLast, this.mipmapLast);
   }

   public int getGlTextureId() {
      if (this.glTextureId == -1) {
         this.glTextureId = TextureUtil.glGenTextures();
      }

      return this.glTextureId;
   }

   public void deleteGlTexture() {
      TextureUtils.deleteMultiTex(this, this.glTextureId);
      if (this.glTextureId != -1) {
         TextureUtil.deleteTexture(this.glTextureId);
         this.glTextureId = -1;
      }

   }

   public MultiTexID getMultiTexID() {
      return TextureUtils.getMultiTexIDForAbstractTexture(this);
   }
}
