package client.minecraft;

import client.util.TextureUnit;
import java.nio.ByteBuffer;
import java.util.Objects;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class NoiseTexture implements TextureUnit {
   public int textureId = GL11.glGenTextures();
   public final int textureUnit;
   public static final long DEFAULT_TEXTURE_UNIT = 7741102909458219023L;

   public NoiseTexture(int var1, int var2) {
      this.textureUnit = (int)DEFAULT_TEXTURE_UNIT;
      byte[] var3 = this.computeByteValArray(var1, var2);
      ByteBuffer var4 = BufferUtils.createByteBuffer(var3.length);
      var4.put(var3);
      var4.flip();
      GlStateManager.bindTexture(this.textureId);
      GL11.glTexImage2D(3553, 0, 6407, var1, var2, 0, 6407, 5121, var4);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10241, 9729);
      GlStateManager.bindTexture(0);
   }

   public int getTextureId() {
      return this.textureId;
   }

   public void deleteTexture() {
      GlStateManager.deleteTexture(this.textureId);
      this.textureId = 0;
   }

   public int xorshift32(int var1) {
      var1 ^= var1 << 13;
      var1 ^= var1 >> 17;
      var1 ^= var1 << 5;
      return var1;
   }

   public byte computeByte(int var1, int var2, int var3) {
      int var4 = (this.xorshift32(var1) + this.xorshift32(var2 * 19)) * this.xorshift32(var3 * 23) - var3;
      return (byte)(this.xorshift32(var4) % 128);
   }

   public byte[] computeByteValArray(int var1, int var2) {
      byte[] var4 = new byte[var1 * var2 * 3];
      int var5 = 0;

      for(int var6 = 0; var6 < var2; ++var6) {
         for(int var7 = 0; var7 < var1; ++var7) {
            for(int var8 = 1; var8 < 4; ++var8) {
               var4[var5++] = this.computeByte(var7, var6, var8);
            }
         }
      }

      return var4;
   }

   public int getTextureId2() {
      return this.textureId;
   }

   public int getTextureUnit() {
      Objects.requireNonNull(this);
      return 15;
   }

   public int getTextureTarget() {
      return 3553;
   }
}
