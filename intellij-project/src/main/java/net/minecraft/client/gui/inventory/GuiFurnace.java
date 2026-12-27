package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ResourceLocation;

public class GuiFurnace extends GuiContainer {
   public static final ResourceLocation furnaceGuiTextures;
   public final InventoryPlayer playerInventory;
   public IInventory tileFurnace;

   public GuiFurnace(InventoryPlayer var1, IInventory var2) {
      super(new ContainerFurnace(var1, var2));
      this.playerInventory = var1;
      this.tileFurnace = var2;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      String var3 = this.tileFurnace.getDisplayName().getUnformattedText();
      this.fontRendererObj.drawStringWithShadow(var3, (float)(this.xSize / 2 - this.fontRendererObj.getStringWidthCached(var3) / 2), 6.0F, 4210752);
      this.fontRendererObj.drawStringWithShadow(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, (float)(this.ySize - 96 + 2), 4210752);
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(furnaceGuiTextures);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var4, var5, 0, 0, this.xSize, this.ySize);
      if (TileEntityFurnace.isBurning(this.tileFurnace)) {
         int var6 = this.getBurnLeftScaled(13);
         this.drawTexturedModalRect(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
      }

      int var7 = this.i(24);
      this.drawTexturedModalRect(var4 + 79, var5 + 34, 176, 14, var7 + 1, 16);
   }

   public int i(int var1) {
      int var2 = this.tileFurnace.getField(2);
      int var3 = this.tileFurnace.getField(3);
      return var3 != 0 && var2 != 0 ? var2 * var1 / var3 : 0;
   }

   public int getBurnLeftScaled(int var1) {
      int var2 = this.tileFurnace.getField(1);
      if (var2 == 0) {
         var2 = 200;
      }

      return this.tileFurnace.getField(0) * var1 / var2;
   }

   static {
      String var8 = "textures/gui/container/furnace.png";
      furnaceGuiTextures = new ResourceLocation(var8);
   }
}
