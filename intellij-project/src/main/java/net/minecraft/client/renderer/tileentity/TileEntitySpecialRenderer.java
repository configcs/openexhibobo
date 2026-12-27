package net.minecraft.client.renderer.tileentity;

import client.minecraft.ModelTextureBinding;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public abstract class TileEntitySpecialRenderer implements ModelTextureBinding {
   public static final ResourceLocation[] DESTROY_STAGES = new ResourceLocation[]{new ResourceLocation("textures/blocks/destroy_stage_0.png"), new ResourceLocation("textures/blocks/destroy_stage_1.png"), new ResourceLocation("textures/blocks/destroy_stage_2.png"), new ResourceLocation("textures/blocks/destroy_stage_3.png"), new ResourceLocation("textures/blocks/destroy_stage_4.png"), new ResourceLocation("textures/blocks/destroy_stage_5.png"), new ResourceLocation("textures/blocks/destroy_stage_6.png"), new ResourceLocation("textures/blocks/destroy_stage_7.png"), new ResourceLocation("textures/blocks/destroy_stage_8.png"), new ResourceLocation("textures/blocks/destroy_stage_9.png")};
   public TileEntityRendererDispatcher rendererDispatcher;
   public Class y = null;
   public ResourceLocation O = null;

   public abstract void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9);

   public void bindTexture(ResourceLocation var1) {
      TextureManager var2 = this.rendererDispatcher.renderEngine;
      if (var2 != null) {
         var2.bindTexture(var1);
      }

   }

   public World getWorld() {
      return this.rendererDispatcher.worldObj;
   }

   public void setRendererDispatcher(TileEntityRendererDispatcher var1) {
      this.rendererDispatcher = var1;
   }

   public FontRenderer getFontRenderer() {
      return this.rendererDispatcher.getFontRenderer();
   }

   public boolean forceTileEntityRender() {
      return false;
   }

   public void renderTileEntityFast(TileEntity var1, double var2, double var4, double var6, float var8, int var9, WorldRenderer var10) {
   }

   public Class getEntityClass() {
      return this.y;
   }

   public void setEntityClass(Class var1) {
      this.y = var1;
   }

   public ResourceLocation getTextureLocation() {
      return this.O;
   }

   public void setTextureLocation(ResourceLocation var1) {
      this.O = var1;
   }
}
