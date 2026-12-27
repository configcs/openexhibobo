package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;

public class GuiBrewingStand extends GuiContainer {
   public static final ResourceLocation brewingStandGuiTextures;
   public final InventoryPlayer playerInventory;
   public IInventory tileBrewingStand;

   public GuiBrewingStand(InventoryPlayer var1, IInventory var2) {
      super(new ContainerBrewingStand(var1, var2));
      this.playerInventory = var1;
      this.tileBrewingStand = var2;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      String var3 = this.tileBrewingStand.getDisplayName().getUnformattedText();
      this.fontRendererObj.drawStringWithShadow(var3, (float)(this.xSize / 2 - this.fontRendererObj.getStringWidthCached(var3) / 2), 6.0F, 4210752);
      this.fontRendererObj.drawStringWithShadow(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, (float)(this.ySize - 96 + 2), 4210752);
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(brewingStandGuiTextures);
      int var5 = (this.width - this.xSize) / 2;
      int var6 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var5, var6, 0, 0, this.xSize, this.ySize);
      int var7 = this.tileBrewingStand.getField(0);
      if (var7 > 0) {
         int var8 = (int)(28.0F * (1.0F - (float)var7 / 400.0F));
         if (var8 > 0) {
            this.drawTexturedModalRect(var5 + 97, var6 + 16, 176, 0, 9, var8);
         }

         int var9 = var7 / 2 % 7;
         switch (var9) {
            case 0 -> var8 = 29;
            case 1 -> var8 = 24;
            case 2 -> var8 = 20;
            case 3 -> var8 = 16;
            case 4 -> var8 = 11;
            case 5 -> var8 = 6;
            case 6 -> var8 = 0;
         }

         if (var8 > 0) {
            this.drawTexturedModalRect(var5 + 65, var6 + 14 + 29 - var8, 185, 29 - var8, 12, var8);
         }
      }

   }

   static {
      String var8 = "textures/gui/container/brewing_stand.png";
      brewingStandGuiTextures = new ResourceLocation(var8);
   }
}
