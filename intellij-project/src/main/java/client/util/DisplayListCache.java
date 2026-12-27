package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class DisplayListCache {
   public final Minecraft mc;
   public boolean hasDisplayList = false;
   public boolean fancy = false;
   int cloudTickCounter;
   public Vec3 vec3;
   float partialTicks;
   public boolean lastFancy = false;
   public int lastCloudTickCounter = 0;
   public Vec3 vec3_2 = new Vec3((double)-1.0F, (double)-1.0F, (double)-1.0F);
   public double lastEntityX = (double)0.0F;
   public double lastEntityY = (double)0.0F;
   public double lastEntityZ = (double)0.0F;
   public int displayList = -1;

   public DisplayListCache(Minecraft var1) {
      this.mc = var1;
      this.displayList = GLAllocation.generateDisplayLists(1);
   }

   public void setState(boolean var1, int var2, float var3, Vec3 var4) {
      this.fancy = var1;
      this.cloudTickCounter = var2;
      this.partialTicks = var3;
      this.vec3 = var4;
   }

   public boolean needsRebuild() {
      if (!this.hasDisplayList) {
         return true;
      } else if (this.fancy != this.lastFancy) {
         return true;
      } else if (this.cloudTickCounter >= this.lastCloudTickCounter + 20) {
         return true;
      } else if (Math.abs(this.vec3.xCoord - this.vec3_2.xCoord) > 0.003) {
         return true;
      } else if (Math.abs(this.vec3.yCoord - this.vec3_2.yCoord) > 0.003) {
         return true;
      } else if (Math.abs(this.vec3.zCoord - this.vec3_2.zCoord) > 0.003) {
         return true;
      } else {
         Entity var1 = this.mc.getRenderViewEntity();
         boolean var2 = this.lastEntityY + (double)var1.getEyeHeight() < (double)128.0F + (double)(this.mc.gameSettings.d5 * 128.0F);
         boolean var3 = var1.prevPosY + (double)var1.getEyeHeight() < (double)128.0F + (double)(this.mc.gameSettings.d5 * 128.0F);
         return var3 != var2;
      }
   }

   public void beginCompile() {
      GL11.glNewList(this.displayList, 4864);
   }

   public void endCompile() {
      GL11.glEndList();
      this.lastFancy = this.fancy;
      this.lastCloudTickCounter = this.cloudTickCounter;
      this.vec3_2 = this.vec3;
      this.lastEntityX = this.mc.getRenderViewEntity().prevPosX;
      this.lastEntityY = this.mc.getRenderViewEntity().prevPosY;
      this.lastEntityZ = this.mc.getRenderViewEntity().prevPosZ;
      this.hasDisplayList = true;
      GlStateManager.resetColor();
   }

   public void draw() {
      Entity var2 = this.mc.getRenderViewEntity();
      double var3 = var2.prevPosX + (var2.posX - var2.prevPosX) * (double)this.partialTicks;
      double var5 = var2.prevPosY + (var2.posY - var2.prevPosY) * (double)this.partialTicks;
      double var7 = var2.prevPosZ + (var2.posZ - var2.prevPosZ) * (double)this.partialTicks;
      double var9 = (double)((float)(this.cloudTickCounter - this.lastCloudTickCounter) + this.partialTicks);
      float var11 = (float)(var3 - this.lastEntityX + var9 * 0.03);
      float var12 = (float)(var5 - this.lastEntityY);
      float var13 = (float)(var7 - this.lastEntityZ);
      GlStateManager.pushMatrix();
      if (this.fancy) {
         GlStateManager.translate(-var11 / 12.0F, -var12, -var13 / 12.0F);
      }

      GlStateManager.translate(-var11, -var12, -var13);
      GlStateManager.callList(this.displayList);
      GlStateManager.popMatrix();
      GlStateManager.resetColor();
   }

   public void invalidate() {
      this.hasDisplayList = false;
   }
}
