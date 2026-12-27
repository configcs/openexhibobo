package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerDispenser;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;

public class GuiDispenser extends GuiContainer {
   public static final ResourceLocation dispenserGuiTextures;
   public final InventoryPlayer playerInventory;
   public IInventory dispenserInventory;

   public GuiDispenser(InventoryPlayer var1, IInventory var2) {
      super(new ContainerDispenser(var1, var2));
      this.playerInventory = var1;
      this.dispenserInventory = var2;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      String var3 = this.dispenserInventory.getDisplayName().getUnformattedText();
      this.fontRendererObj.drawStringWithShadow(var3, (float)(this.xSize / 2 - this.fontRendererObj.getStringWidthCached(var3) / 2), 6.0F, 4210752);
      this.fontRendererObj.drawStringWithShadow(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, (float)(this.ySize - 96 + 2), 4210752);
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(dispenserGuiTextures);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var4, var5, 0, 0, this.xSize, this.ySize);
   }

   static {
      String var8 = "textures/gui/container/dispenser.png";
      dispenserGuiTextures = new ResourceLocation(var8);
   }
}
