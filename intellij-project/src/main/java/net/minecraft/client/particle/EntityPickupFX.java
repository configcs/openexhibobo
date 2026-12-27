package net.minecraft.client.particle;

import client.minecraft.ShaderProgram;
import client.minecraft.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.src.Config;
import net.minecraft.world.World;

public class EntityPickupFX extends EntityFX {
   public Entity Yj;
   public Entity YN;
   public int age;
   public int maxAge;
   public float Y1;
   public RenderManager Yk = Minecraft.getMinecraft().getRenderManager();

   public EntityPickupFX(World var1, Entity var2, Entity var3, float var4) {
      super(var1, var2.posX, var2.posY, var2.posZ, var2.motionX, var2.motionY, var2.motionZ);
      this.Yj = var2;
      this.YN = var3;
      this.maxAge = 3;
      this.Y1 = var4;
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      ShaderProgram var9 = null;
      if (Config.isShaders()) {
         var9 = Shaders.shaderProgram_32;
         Shaders.processEntity_3(this.Yj);
      }

      float var10 = ((float)this.age + var3) / (float)this.maxAge;
      var10 *= var10;
      double var11 = this.Yj.posX;
      double var13 = this.Yj.posY;
      double var15 = this.Yj.posZ;
      double var17 = this.YN.lastTickPosX + (this.YN.posX - this.YN.lastTickPosX) * (double)var3;
      double var19 = this.YN.lastTickPosY + (this.YN.posY - this.YN.lastTickPosY) * (double)var3 + (double)this.Y1;
      double var21 = this.YN.lastTickPosZ + (this.YN.posZ - this.YN.lastTickPosZ) * (double)var3;
      double var23 = var11 + (var17 - var11) * (double)var10;
      double var25 = var13 + (var19 - var13) * (double)var10;
      double var27 = var15 + (var21 - var15) * (double)var10;
      int var29 = this.getBrightnessForRender(var3);
      int var30 = var29 % 65536;
      int var31 = var29 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var30 / 1.0F, (float)var31 / 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      var23 -= interpPosX;
      var25 -= interpPosY;
      var27 -= interpPosZ;
      this.Yk.renderEntityWithPosYaw(this.Yj, (double)((float)var23), (double)((float)var25), (double)((float)var27), this.Yj.rotationYaw, var3);
      if (Config.isShaders()) {
         Shaders.processEntity_4((Entity)null);
         Shaders.processShaderProgram_2(var9);
      }

   }

   public void onUpdate() {
      ++this.age;
      if (this.age == this.maxAge) {
         this.setDead();
      }

   }

   public int getFXLayer() {
      return 3;
   }
}
