package client.minecraft;

import client.util.TextureUnit;
import net.minecraft.client.renderer.texture.ITextureObject;

public class TextureBinding implements TextureUnit {
   public int textureUnit = -1;
   public String path = null;
   public ITextureObject iTextureObject = null;

   public TextureBinding(int var1, String var2, ITextureObject var3) {
      this.textureUnit = var1;
      this.path = var2;
      this.iTextureObject = var3;
   }

   public int getTextureUnit() {
      return this.textureUnit;
   }

   public String getText() {
      return this.path;
   }

   public ITextureObject getITextureObject() {
      return this.iTextureObject;
   }

   public int getTextureId() {
      return this.iTextureObject.getGlTextureId();
   }

   public void deleteTexture() {
      net.minecraft.client.renderer.texture.TextureUtil.deleteTexture(this.iTextureObject.getGlTextureId());
   }

   public int getTextureTarget() {
      return 3553;
   }

   public String toString() {
      int var10000 = this.textureUnit;
      String var10001 = this.path;
      int var1 = this.getTextureId();
      String var2 = var10001;
      int var3 = var10000;
      return "textureUnit: " + var3 + ", path: " + var2 + ", glTextureId: " + var1;
   }
}
