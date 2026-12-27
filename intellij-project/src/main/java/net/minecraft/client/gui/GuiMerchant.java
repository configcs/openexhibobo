package net.minecraft.client.gui;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiMerchant extends GuiContainer {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation MERCHANT_GUI_TEXTURE = new ResourceLocation("textures/gui/container/villager.png");
   public IMerchant merchant;
   public GuiMerchant$MerchantButton nextButton;
   public GuiMerchant$MerchantButton previousButton;
   public int selectedMerchantRecipe;
   public IChatComponent chatComponent;

   public GuiMerchant(InventoryPlayer var1, IMerchant var2, World var3) {
      super(new ContainerMerchant(var1, var2, var3));
      this.merchant = var2;
      this.chatComponent = var2.getDisplayName();
   }

   public void initGui() {
      super.initGui();
      int var1 = (this.width - this.xSize) / 2;
      int var2 = (this.height - this.ySize) / 2;
      this.buttonList.add(this.nextButton = new GuiMerchant$MerchantButton(1, var1 + 120 + 27, var2 + 24 - 1, true));
      this.buttonList.add(this.previousButton = new GuiMerchant$MerchantButton(2, var1 + 36 - 19, var2 + 24 - 1, false));
      this.nextButton.enabled = false;
      this.previousButton.enabled = false;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      String var3 = this.chatComponent.getUnformattedText();
      this.fontRendererObj.drawStringWithShadow(var3, (float)(this.xSize / 2 - this.fontRendererObj.getStringWidthCached(var3) / 2), 6.0F, 4210752);
      this.fontRendererObj.drawStringWithShadow(I18n.format("container.inventory", new Object[0]), 8.0F, (float)(this.ySize - 96 + 2), 4210752);
   }

   public void updateScreen() {
      super.updateScreen();
      MerchantRecipeList var1 = this.merchant.getRecipes(this.mc.thePlayer);
      if (var1 != null) {
         this.nextButton.enabled = this.selectedMerchantRecipe < var1.size() - 1;
         this.previousButton.enabled = this.selectedMerchantRecipe > 0;
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      boolean var3 = false;
      if (var1 == this.nextButton) {
         ++this.selectedMerchantRecipe;
         MerchantRecipeList var4 = this.merchant.getRecipes(this.mc.thePlayer);
         if (var4 != null && this.selectedMerchantRecipe >= var4.size()) {
            this.selectedMerchantRecipe = var4.size() - 1;
         }

         var3 = true;
      } else if (var1 == this.previousButton) {
         --this.selectedMerchantRecipe;
         if (this.selectedMerchantRecipe < 0) {
            this.selectedMerchantRecipe = 0;
         }

         var3 = true;
      }

      if (var3) {
         ((ContainerMerchant)this.inventorySlots).setCurrentRecipeIndex(this.selectedMerchantRecipe);
         PacketBuffer var5 = new PacketBuffer(Unpooled.buffer());
         var5.writeInt(this.selectedMerchantRecipe);
         this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload("MC|TrSel", var5));
      }

   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var4, var5, 0, 0, this.xSize, this.ySize);
      MerchantRecipeList var6 = this.merchant.getRecipes(this.mc.thePlayer);
      if (var6 != null && !var6.isEmpty()) {
         int var7 = this.selectedMerchantRecipe;
         if (var7 < 0 || var7 >= var6.size()) {
            return;
         }

         MerchantRecipe var8 = (MerchantRecipe)var6.get(var7);
         if (var8.isRecipeDisabled()) {
            this.mc.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 21, 212, 0, 28, 21);
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 51, 212, 0, 28, 21);
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      MerchantRecipeList var5 = this.merchant.getRecipes(this.mc.thePlayer);
      if (var5 != null && !var5.isEmpty()) {
         int var6 = (this.width - this.xSize) / 2;
         int var7 = (this.height - this.ySize) / 2;
         int var8 = this.selectedMerchantRecipe;
         MerchantRecipe var9 = (MerchantRecipe)var5.get(var8);
         ItemStack var10 = var9.getItemToBuy();
         ItemStack var11 = var9.getSecondItemToBuy();
         ItemStack var12 = var9.getItemToSell();
         GlStateManager.pushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         GlStateManager.disableLighting();
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableColorMaterial();
         GlStateManager.enableLighting();
         this.itemRender.zLevel = 100.0F;
         this.itemRender.renderItemAndEffectIntoGUI(var10, var6 + 36, var7 + 24);
         this.itemRender.renderItemOverlays(this.fontRendererObj, var10, var6 + 36, var7 + 24);
         if (var11 != null) {
            this.itemRender.renderItemAndEffectIntoGUI(var11, var6 + 62, var7 + 24);
            this.itemRender.renderItemOverlays(this.fontRendererObj, var11, var6 + 62, var7 + 24);
         }

         this.itemRender.renderItemAndEffectIntoGUI(var12, var6 + 120, var7 + 24);
         this.itemRender.renderItemOverlays(this.fontRendererObj, var12, var6 + 120, var7 + 24);
         this.itemRender.zLevel = 0.0F;
         GlStateManager.disableLighting();
         if (this.isPointInRegion(36, 24, 16, 16, var1, var2) && var10 != null) {
            this.renderToolTip(var10, var1, var2);
         } else if (var11 != null && this.isPointInRegion(62, 24, 16, 16, var1, var2) && var11 != null) {
            this.renderToolTip(var11, var1, var2);
         } else if (var12 != null && this.isPointInRegion(120, 24, 16, 16, var1, var2) && var12 != null) {
            this.renderToolTip(var12, var1, var2);
         } else if (var9.isRecipeDisabled() && (this.isPointInRegion(83, 21, 28, 21, var1, var2) || this.isPointInRegion(83, 51, 28, 21, var1, var2))) {
            this.drawCreativeTabHoveringText(I18n.format("merchant.deprecated", new Object[0]), var1, var2);
         }

         GlStateManager.popMatrix();
         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
         RenderHelper.enableStandardItemLighting();
      }

   }

   public IMerchant getMerchant() {
      return this.merchant;
   }
}
