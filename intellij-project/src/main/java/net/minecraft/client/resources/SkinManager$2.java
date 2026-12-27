package net.minecraft.client.resources;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import java.awt.image.BufferedImage;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.util.ResourceLocation;

public class SkinManager$2 implements IImageBuffer {
   final IImageBuffer f;
   final SkinManager$SkinAvailableCallback I;
   final MinecraftProfileTexture.Type s;
   final ResourceLocation V;
   final MinecraftProfileTexture Q;

   SkinManager$2(SkinManager var1, IImageBuffer var2, SkinManager$SkinAvailableCallback var3, MinecraftProfileTexture.Type var4, ResourceLocation var5, MinecraftProfileTexture var6) {
      this.f = var2;
      this.I = var3;
      this.s = var4;
      this.V = var5;
      this.Q = var6;
   }

   public BufferedImage parseUserSkin(BufferedImage var1) {
      if (this.f != null) {
         var1 = this.f.parseUserSkin(var1);
      }

      return var1;
   }

   public void skinAvailable() {
      if (this.f != null) {
         this.f.skinAvailable();
      }

      if (this.I != null) {
         this.I.skinAvailable(this.s, this.V, this.Q);
      }

   }
}
