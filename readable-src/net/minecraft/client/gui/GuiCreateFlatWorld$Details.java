package net.minecraft.client.gui;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.FlatLayerInfo;

public class GuiCreateFlatWorld$Details extends GuiSlot {
   public int W;
   final GuiCreateFlatWorld i;

   public GuiCreateFlatWorld$Details(final GuiCreateFlatWorld var1) {
      super(var1.mc, var1.width, var1.height, 43, var1.height - 60, 24);
      this.i = var1;
      this.W = -1;
   }

   public void r(int var1, int var2, ItemStack var3) {
      this.e(var1 + 1, var2 + 1);
      GlStateManager.enableRescaleNormal();
      if (var3 != null && var3.getItem() != null) {
         RenderHelper.enableGUIStandardItemLighting();
         this.i.itemRender.renderItemIntoGUI(var3, var1 + 2, var2 + 2);
         RenderHelper.disableStandardItemLighting();
      }

      GlStateManager.disableRescaleNormal();
   }

   public void e(int var1, int var2) {
      this.E(var1, var2, 0, 0);
   }

   public void E(int var1, int var2, int var3, int var4) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(Gui.A);
      float var5 = 0.0078125F;
      float var6 = 0.0078125F;
      boolean var7 = true;
      boolean var8 = true;
      Tessellator var9 = Tessellator.getInstance();
      WorldRenderer var10 = var9.getWorldRenderer();
      var10.begin(7, DefaultVertexFormats.POSITION_TEX);
      var10.pos((double)(var1 + 0), (double)(var2 + 18), (double)this.i.zLevel).tex((double)((float)(var3 + 0) * 0.0078125F), (double)((float)(var4 + 18) * 0.0078125F)).w();
      var10.pos((double)(var1 + 18), (double)(var2 + 18), (double)this.i.zLevel).tex((double)((float)(var3 + 18) * 0.0078125F), (double)((float)(var4 + 18) * 0.0078125F)).w();
      var10.pos((double)(var1 + 18), (double)(var2 + 0), (double)this.i.zLevel).tex((double)((float)(var3 + 18) * 0.0078125F), (double)((float)(var4 + 0) * 0.0078125F)).w();
      var10.pos((double)(var1 + 0), (double)(var2 + 0), (double)this.i.zLevel).tex((double)((float)(var3 + 0) * 0.0078125F), (double)((float)(var4 + 0) * 0.0078125F)).w();
      var9.draw();
   }

   public int getSize() {
      return this.i.theFlatGeneratorInfo.getFlatLayers().size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      this.W = var1;
      this.i.h();
   }

   public boolean isSelected(int var1) {
      return var1 == this.W;
   }

   public void drawBackground() {
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      FlatLayerInfo var8 = (FlatLayerInfo)this.i.theFlatGeneratorInfo.getFlatLayers().get(this.i.theFlatGeneratorInfo.getFlatLayers().size() - var1 - 1);
      IBlockState var9 = var8.getLayerMaterial();
      Block var10 = var9.getBlock();
      Item var11 = Item.getItemFromBlock(var10);
      ItemStack var12 = var10 != Blocks.air && var11 != null ? new ItemStack(var11, 1, var10.getMetaFromState(var9)) : null;
      String var13 = var12 == null ? "Air" : var11.getItemStackDisplayName(var12);
      if (var11 == null) {
         if (var10 != Blocks.water && var10 != Blocks.flowing_water) {
            if (var10 == Blocks.lava || var10 == Blocks.flowing_lava) {
               var11 = Items.lava_bucket;
            }
         } else {
            var11 = Items.water_bucket;
         }

         if (var11 != null) {
            var12 = new ItemStack(var11, 1, var10.getMetaFromState(var9));
            var13 = var10.getLocalizedName();
         }
      }

      this.r(var2, var3, var12);
      this.i.fontRendererObj.drawStringWithShadow(var13, (float)(var2 + 18 + 5), (float)(var3 + 3), 16777215);
      String var14;
      if (var1 == 0) {
         var14 = I18n.format("createWorld.customize.flat.layer.top", new Object[]{var8.getLayerCount()});
      } else if (var1 == this.i.theFlatGeneratorInfo.getFlatLayers().size() - 1) {
         var14 = I18n.format("createWorld.customize.flat.layer.bottom", new Object[]{var8.getLayerCount()});
      } else {
         var14 = I18n.format("createWorld.customize.flat.layer", new Object[]{var8.getLayerCount()});
      }

      this.i.fontRendererObj.drawStringWithShadow(var14, (float)(var2 + 2 + 213 - this.i.fontRendererObj.getStringWidthCached(var14)), (float)(var3 + 3), 16777215);
   }

   public int getScrollBarX() {
      return this.width - 70;
   }
}
