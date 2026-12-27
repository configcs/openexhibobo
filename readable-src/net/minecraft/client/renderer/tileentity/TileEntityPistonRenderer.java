package net.minecraft.client.renderer.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockPistonExtension$EnumPistonType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class TileEntityPistonRenderer extends TileEntitySpecialRenderer {
   public final BlockRendererDispatcher blockRenderer = Minecraft.getMinecraft().getBlockRendererDispatcher();

   public void renderTileEntityAt(TileEntityPiston var1, double var2, double var4, double var6, float var8, int var9) {
      BlockPos var11 = var1.getPos();
      IBlockState var12 = var1.getPistonState();
      Block var13 = var12.getBlock();
      if (var13.getMaterial() != Material.air && var1.getProgress(var8) < 1.0F) {
         Tessellator var14 = Tessellator.getInstance();
         WorldRenderer var15 = var14.getWorldRenderer();
         this.bindTexture(TextureMap.locationBlocksTexture);
         RenderHelper.disableStandardItemLighting();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.enableBlend();
         GlStateManager.disableCull();
         if (Minecraft.a()) {
            GlStateManager.shadeModel(7425);
         } else {
            GlStateManager.shadeModel(7424);
         }

         var15.begin(7, DefaultVertexFormats.BLOCK);
         var15.setTranslation((double)((float)var2 - (float)var11.getX() + var1.i(var8)), (double)((float)var4 - (float)var11.getY() + var1.K(var8)), (double)((float)var6 - (float)var11.getZ() + var1.r(var8)));
         World var16 = this.getWorld();
         if (var13 == Blocks.piston_head && var1.getProgress(var8) < 0.5F) {
            var12 = var12.withProperty(BlockPistonExtension.SHORT, true);
            this.blockRenderer.getBlockModelRenderer().renderModel(var16, this.blockRenderer.getModelFromBlockState(var12, var16, var11), var12, var11, var15, true);
         } else if (var1.N() && !var1.isExtending()) {
            BlockPistonExtension$EnumPistonType var17 = var13 == Blocks.sticky_piston ? BlockPistonExtension$EnumPistonType.STICKY : BlockPistonExtension$EnumPistonType.DEFAULT;
            IBlockState var18 = Blocks.piston_head.getDefaultState().withProperty(BlockPistonExtension.TYPE, var17).withProperty(BlockPistonExtension.FACING, (EnumFacing)var12.getValue(BlockPistonBase.FACING));
            var18 = var18.withProperty(BlockPistonExtension.SHORT, var1.getProgress(var8) >= 0.5F);
            this.blockRenderer.getBlockModelRenderer().renderModel(var16, this.blockRenderer.getModelFromBlockState(var18, var16, var11), var18, var11, var15, true);
            var15.setTranslation((double)((float)var2 - (float)var11.getX()), (double)((float)var4 - (float)var11.getY()), (double)((float)var6 - (float)var11.getZ()));
            var12.withProperty(BlockPistonBase.EXTENDED, true);
            this.blockRenderer.getBlockModelRenderer().renderModel(var16, this.blockRenderer.getModelFromBlockState(var12, var16, var11), var12, var11, var15, true);
         } else {
            this.blockRenderer.getBlockModelRenderer().renderModel(var16, this.blockRenderer.getModelFromBlockState(var12, var16, var11), var12, var11, var15, false);
         }

         var15.setTranslation((double)0.0F, (double)0.0F, (double)0.0F);
         var14.draw();
         RenderHelper.enableStandardItemLighting();
      }

   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityPiston)var1, var2, var4, var6, var8, var9);
   }
}
