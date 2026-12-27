package client.minecraft;

import client.misc.GlInternalFormat;
import client.misc.GlPixelType;
import client.util.GlTextureTarget;
import client.util.TextureFormat;
import client.util.TextureUnit;
import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RawTexture implements TextureUnit {
   public final GlTextureTarget glTextureTarget;
   public final int textureUnit;
   public int textureId;

   public RawTexture(
      GlTextureTarget var1,
      GlInternalFormat var2,
      int var3,
      int var4,
      int var5,
      TextureFormat var6,
      GlPixelType var7,
      ByteBuffer var8,
      int var9,
      boolean var10,
      boolean var11
   ) {
      this.glTextureTarget = var1;
      this.textureUnit = var9;
      this.textureId = GL11.glGenTextures();
      GL11.glBindTexture(this.getTextureTarget(), this.textureId);
      int var13 = var11 ? 33071 : 10497;
      int var14 = var10 ? 9729 : 9728;
      switch (TextureTypeSwitches.valueArray[var1.ordinal()]) {
         case 1:
            GL11.glTexImage1D(3552, 0, var2.getGlConstant(), var3, 0, var6.getGlFormat(), var7.getGlConstant(), var8);
            GL11.glTexParameteri(3552, 10242, var13);
            GL11.glTexParameteri(3552, 10240, var14);
            GL11.glTexParameteri(3552, 10241, var14);
            break;
         case 2:
            GL11.glTexImage2D(3553, 0, var2.getGlConstant(), var3, var4, 0, var6.getGlFormat(), var7.getGlConstant(), var8);
            GL11.glTexParameteri(3553, 10242, var13);
            GL11.glTexParameteri(3553, 10243, var13);
            GL11.glTexParameteri(3553, 10240, var14);
            GL11.glTexParameteri(3553, 10241, var14);
            break;
         case 3:
            GL12.glTexImage3D(32879, 0, var2.getGlConstant(), var3, var4, var5, 0, var6.getGlFormat(), var7.getGlConstant(), var8);
            GL11.glTexParameteri(32879, 10242, var13);
            GL11.glTexParameteri(32879, 10243, var13);
            GL11.glTexParameteri(32879, 32882, var13);
            GL11.glTexParameteri(32879, 10240, var14);
            GL11.glTexParameteri(32879, 10241, var14);
            break;
         case 4:
            GL11.glTexImage2D(34037, 0, var2.getGlConstant(), var3, var4, 0, var6.getGlFormat(), var7.getGlConstant(), var8);
            GL11.glTexParameteri(34037, 10242, var13);
            GL11.glTexParameteri(34037, 10243, var13);
            GL11.glTexParameteri(34037, 10240, var14);
            GL11.glTexParameteri(34037, 10241, var14);
      }

      GL11.glBindTexture(this.getTextureTarget(), 0);
   }

   @Override
   public int getTextureTarget() {
      return this.glTextureTarget.getGlTarget();
   }

   @Override
   public int getTextureId() {
      return this.textureId;
   }

   @Override
   public int getTextureUnit() {
      return this.textureUnit;
   }

   @Override
   public void deleteTexture() {
      if (this.textureId > 0) {
         GL11.glDeleteTextures(this.textureId);
         this.textureId = 0;
      }
   }
}
