package net.minecraft.client.gui.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;

public class GuiScreenHorseInventory extends GuiContainer {
   public static final ResourceLocation horseGuiTextures;
   public IInventory playerInventory;
   public IInventory horseInventory;
   public EntityHorse horseEntity;
   public float mousePosx;
   public float mousePosY;

   public GuiScreenHorseInventory(IInventory var1, IInventory var2, EntityHorse var3) {
      super(new ContainerHorseInventory(var1, var2, var3, Minecraft.getMinecraft().thePlayer));
      this.playerInventory = var1;
      this.horseInventory = var2;
      this.horseEntity = var3;
      this.allowUserInput = false;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      this.fontRendererObj.drawStringWithShadow(this.horseInventory.getDisplayName().getUnformattedText(), 8.0F, 6.0F, 4210752);
      this.fontRendererObj.drawStringWithShadow(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, (float)(this.ySize - 96 + 2), 4210752);
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(horseGuiTextures);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var4, var5, 0, 0, this.xSize, this.ySize);
      if (this.horseEntity.isChested()) {
         this.drawTexturedModalRect(var4 + 79, var5 + 17, 0, this.ySize, 90, 54);
      }

      if (this.horseEntity.canWearArmor()) {
         this.drawTexturedModalRect(var4 + 7, var5 + 35, 0, this.ySize + 54, 18, 18);
      }

      GuiInventory.drawEntityOnScreen(var4 + 51, var5 + 60, 17, (float)(var4 + 51) - this.mousePosx, (float)(var5 + 75 - 50) - this.mousePosY, this.horseEntity);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.mousePosx = (float)var1;
      this.mousePosY = (float)var2;
      super.drawScreen(var1, var2, var3);
   }

   static {
      String var8 = "textures/gui/container/horse.png";
      horseGuiTextures = new ResourceLocation(var8);
   }
}
