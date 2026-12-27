package client.minecraft;

import client.util.TextureUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

public class CustomTexture implements TextureUnit {
   public int textureUnit = -1;
   public final ResourceLocation resource;
   public int textureType = 0;
   public ITextureObject iTextureObject;
   public static final int TYPE_DEFAULT = 0;
   public static final int TYPE_NORMAL = 1;
   public static final int TYPE_SPECULAR = 2;

   public CustomTexture(int var1, ResourceLocation var2, int var3) {
      this.textureUnit = var1;
      this.resource = var2;
      this.textureType = var3;
   }

   public ITextureObject getITextureObject() {
      if (this.iTextureObject == null) {
         TextureManager var1 = Minecraft.getMinecraft().getTextureManager();
         this.iTextureObject = var1.getTexture(this.resource);
         if (this.iTextureObject == null) {
            this.iTextureObject = new SimpleTexture(this.resource);
            var1.loadTexture(this.resource, this.iTextureObject);
            this.iTextureObject = var1.getTexture(this.resource);
         }
      }

      return this.iTextureObject;
   }

   public int getTextureId() {
      ITextureObject var1 = this.getITextureObject();
      if (this.textureType != 0 && var1 instanceof AbstractTexture var2) {
         MultiTexID var3 = var2.r;
         if (var3 != null) {
            if (this.textureType == 1) {
               return var3.normalTexture;
            }

            if (this.textureType == 2) {
               return var3.specularTexture;
            }
         }
      }

      return var1.getGlTextureId();
   }

   public int getTextureUnit() {
      return this.textureUnit;
   }

   public void deleteTexture() {
   }

   public int getTextureTarget() {
      return 3553;
   }

   public String toString() {
      int var10000 = this.textureUnit;
      String var10001 = String.valueOf(this.resource);
      String var1 = String.valueOf(this.iTextureObject != null ? this.iTextureObject.getGlTextureId() : "");
      String var2 = var10001;
      int var3 = var10000;
      return "textureUnit: " + var3 + ", location: " + var2 + ", glTextureId: " + var1;
   }
}
