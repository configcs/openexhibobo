package client.event;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;

public class Render3DEvent extends Event {
   public boolean offsetApplied;
   public float partialTicks;
   public int renderOffsetX;
   public int renderOffsetY;
   public int renderOffsetZ;
   public int initialOffsetX;
   public int initialOffsetY;
   public int initialOffsetZ;

   public void dispatch(float var1, int var2, int var3, int var4) {
      this.partialTicks = var1;
      this.renderOffsetX = var2;
      this.renderOffsetY = var3;
      this.renderOffsetZ = var4;
      this.initialOffsetX = var2;
      this.initialOffsetY = var3;
      this.initialOffsetZ = var4;
      super.fire();
   }

   public boolean isOffsetApplied() {
      return this.offsetApplied;
   }

   public void applyOffset(int var1) {
      double var3 = RenderManager.P;
      double var5 = RenderManager.g;
      double var7 = RenderManager.m;
      if (var1 < 0) {
         GlStateManager.translate(-var3, -var5, -var7);
         this.renderOffsetX = (int)((double)this.renderOffsetX - var3);
         this.renderOffsetY = (int)((double)this.renderOffsetY - var5);
         this.renderOffsetZ = (int)((double)this.renderOffsetZ - var7);
         this.offsetApplied = true;
      } else if (var1 > 0) {
         GlStateManager.translate(var3, var5, var7);
         this.renderOffsetX = (int)((double)this.renderOffsetX + var3);
         this.renderOffsetY = (int)((double)this.renderOffsetY + var5);
         this.renderOffsetZ = (int)((double)this.renderOffsetZ + var7);
         this.offsetApplied = true;
      }

   }

   public void resetOffsets() {
      this.renderOffsetX = this.initialOffsetX;
      this.renderOffsetY = this.initialOffsetY;
      this.renderOffsetZ = this.initialOffsetZ;
      this.offsetApplied = false;
   }

   public int getRenderOffsetX() {
      return this.renderOffsetX;
   }

   public void setRenderOffsetX(int var1) {
      this.renderOffsetX = var1;
   }

   public int getRenderOffsetY() {
      return this.renderOffsetY;
   }

   public void setRenderOffsetY(int var1) {
      this.renderOffsetY = var1;
   }

   public int getRenderOffsetZ() {
      return this.renderOffsetZ;
   }

   public void setRenderOffsetZ(int var1) {
      this.renderOffsetZ = var1;
   }
}
