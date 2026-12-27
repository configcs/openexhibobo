package net.minecraft.client.gui.inventory;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class GuiContainerCreative extends InventoryEffectRenderer {
   public static final ResourceLocation creativeInventoryTabs = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
   public static InventoryBasic rb = new InventoryBasic("tmp", true, 45);
   public static int selectedTabIndex;
   public float currentScroll;
   public boolean isScrolling;
   public boolean wasClicking;
   public GuiTextField searchField;
   public List rt;
   public Slot r1;
   public boolean r2;
   public CreativeCrafting rp;

   public GuiContainerCreative(EntityPlayer var1) {
      super(new GuiContainerCreative$ContainerCreative(var1));
      var1.openContainer = this.inventorySlots;
      this.allowUserInput = true;
      this.ySize = 136;
      this.xSize = 195;
   }

   public void updateScreen() {
      if (!this.mc.playerController.isCreativeMode()) {
         this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
      }

      this.updateActivePotionEffects();
   }

   public void handleMouseClick(Slot var1, int var2, int var3, int var4) {
      this.r2 = true;
      boolean var6 = var4 == 1;
      var4 = var2 == -999 && var4 == 0 ? 4 : var4;
      if (var1 == null && selectedTabIndex != CreativeTabs.tabInventory.getTabIndex() && var4 != 5) {
         InventoryPlayer var16 = this.mc.thePlayer.inventory;
         if (var16.getItemStack() != null) {
            if (var3 == 0) {
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(var16.getItemStack(), true);
               this.mc.playerController.sendPacketDropItem(var16.getItemStack());
               var16.setItemStack((ItemStack)null);
            }

            if (var3 == 1) {
               ItemStack var18 = var16.getItemStack().splitStack(1);
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(var18, true);
               this.mc.playerController.sendPacketDropItem(var18);
               if (var16.getItemStack().stackSize == 0) {
                  var16.setItemStack((ItemStack)null);
               }
            }
         }
      } else if (var1 == this.r1 && var6) {
         for(int var15 = 0; var15 < this.mc.thePlayer.inventoryContainer.getInventory().size(); ++var15) {
            this.mc.playerController.sendSlotPacket((ItemStack)null, var15);
         }
      } else if (selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()) {
         if (var1 == this.r1) {
            this.mc.thePlayer.inventory.setItemStack((ItemStack)null);
         } else if (var4 == 4 && var1 != null && var1.getHasStack()) {
            ItemStack var7 = var1.decrStackSize(var3 == 0 ? 1 : var1.getStack().getMaxStackSize());
            this.mc.thePlayer.dropPlayerItemWithRandomChoice(var7, true);
            this.mc.playerController.sendPacketDropItem(var7);
         } else if (var4 == 4 && this.mc.thePlayer.inventory.getItemStack() != null) {
            this.mc.thePlayer.dropPlayerItemWithRandomChoice(this.mc.thePlayer.inventory.getItemStack(), true);
            this.mc.playerController.sendPacketDropItem(this.mc.thePlayer.inventory.getItemStack());
            this.mc.thePlayer.inventory.setItemStack((ItemStack)null);
         } else {
            this.mc.thePlayer.inventoryContainer.slotClick(var1 == null ? var2 : ((GuiContainerCreative$CreativeSlot)var1).slot.slotNumber, var3, var4, this.mc.thePlayer);
            this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
         }
      } else if (var4 != 5 && var1.inventory == rb) {
         InventoryPlayer var14 = this.mc.thePlayer.inventory;
         ItemStack var8 = var14.getItemStack();
         ItemStack var9 = var1.getStack();
         if (var4 == 2) {
            if (var9 != null && var3 >= 0 && var3 < 9) {
               ItemStack var20 = var9.copy();
               var20.stackSize = var20.getMaxStackSize();
               this.mc.thePlayer.inventory.setInventorySlotContents(var3, var20);
               this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
            }

            return;
         }

         if (var4 == 3) {
            if (var14.getItemStack() == null && var1.getHasStack()) {
               ItemStack var19 = var1.getStack().copy();
               var19.stackSize = var19.getMaxStackSize();
               var14.setItemStack(var19);
            }

            return;
         }

         if (var4 == 4) {
            if (var9 != null) {
               ItemStack var10 = var9.copy();
               var10.stackSize = var3 == 0 ? 1 : var10.getMaxStackSize();
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(var10, true);
               this.mc.playerController.sendPacketDropItem(var10);
            }

            return;
         }

         if (var8 != null && var9 != null && var8.isItemEqual(var9)) {
            if (var3 == 0) {
               if (var6) {
                  var8.stackSize = var8.getMaxStackSize();
               } else if (var8.stackSize < var8.getMaxStackSize()) {
                  ++var8.stackSize;
               }
            } else if (var8.stackSize <= 1) {
               var14.setItemStack((ItemStack)null);
            } else {
               --var8.stackSize;
            }
         } else if (var9 != null && var8 == null) {
            var14.setItemStack(ItemStack.copyItemStack(var9));
            var8 = var14.getItemStack();
            if (var6) {
               var8.stackSize = var8.getMaxStackSize();
            }
         } else {
            var14.setItemStack((ItemStack)null);
         }
      } else {
         this.inventorySlots.slotClick(var1 == null ? var2 : var1.slotNumber, var3, var4, this.mc.thePlayer);
         if (Container.getDragEvent(var3) == 2) {
            for(int var12 = 0; var12 < 9; ++var12) {
               this.mc.playerController.sendSlotPacket(this.inventorySlots.getSlot(45 + var12).getStack(), 36 + var12);
            }
         } else if (var1 != null) {
            ItemStack var13 = this.inventorySlots.getSlot(var1.slotNumber).getStack();
            this.mc.playerController.sendSlotPacket(var13, var1.slotNumber - this.inventorySlots.inventorySlots.size() + 9 + 36);
         }
      }

   }

   public void updateActivePotionEffects() {
      int var1 = this.guiLeft;
      super.updateActivePotionEffects();
      if (this.searchField != null && this.guiLeft != var1) {
         this.searchField.xPosition = this.guiLeft + 82;
      }

   }

   public void initGui() {
      if (this.mc.playerController.isCreativeMode()) {
         super.initGui();
         this.buttonList.clear();
         Keyboard.enableRepeatEvents(true);
         this.searchField = new GuiTextField(0, this.fontRendererObj, this.guiLeft + 82, this.guiTop + 6, 89, this.fontRendererObj.FONT_HEIGHT);
         this.searchField.setMaxStringLength(15);
         this.searchField.setEnableBackgroundDrawing(false);
         this.searchField.t(false);
         this.searchField.d(16777215);
         int var2 = selectedTabIndex;
         selectedTabIndex = -1;
         this.setCurrentCreativeTab(CreativeTabs.creativeTabArray[var2]);
         this.rp = new CreativeCrafting(this.mc);
         this.mc.thePlayer.inventoryContainer.onCraftGuiOpened(this.rp);
      } else {
         this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
      }

   }

   public void onGuiClosed() {
      super.onGuiClosed();
      if (this.mc.thePlayer != null && this.mc.thePlayer.inventory != null) {
         this.mc.thePlayer.inventoryContainer.removeCraftingFromCrafters(this.rp);
      }

      Keyboard.enableRepeatEvents(false);
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (selectedTabIndex != CreativeTabs.tabAllSearch.getTabIndex()) {
         if (GameSettings.isKeyDown(this.mc.gameSettings.keyBindChat)) {
            this.setCurrentCreativeTab(CreativeTabs.tabAllSearch);
         } else {
            super.keyTyped(var1, var2);
         }
      } else {
         if (this.r2) {
            this.r2 = false;
            this.searchField.setText("");
         }

         if (!this.checkHotbarKeys(var2)) {
            if (this.searchField.textboxKeyTyped(var1, var2)) {
               this.updateCreativeSearch();
            } else {
               super.keyTyped(var1, var2);
            }
         }
      }

   }

   public void updateCreativeSearch() {
      GuiContainerCreative$ContainerCreative var2 = (GuiContainerCreative$ContainerCreative)this.inventorySlots;
      var2.itemList.clear();

      for(Item var4 : client.util.DecompilerRuntime.<Item>asIterable(Item.itemRegistry)) {
         if (var4 != null && var4.getCreativeTab() != null) {
            var4.getSubItems(var4, (CreativeTabs)null, var2.itemList);
         }
      }

      for(Enchantment var6 : Enchantment.enchantmentsBookList) {
         if (var6 != null && var6.type != null) {
            Items.enchanted_book.getAll(var6, var2.itemList);
         }
      }

      Iterator var10 = var2.itemList.iterator();
      String var12 = this.searchField.getText().toLowerCase();

      while(var10.hasNext()) {
         ItemStack var13 = (ItemStack)var10.next();
         boolean var14 = false;

         for(String var8 : client.util.DecompilerRuntime.<String>asIterable(var13.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips))) {
            if (EnumChatFormatting.getTextWithoutFormattingCodes(var8).toLowerCase().contains(var12)) {
               var14 = true;
               break;
            }
         }

         if (!var14) {
            var10.remove();
         }
      }

      this.currentScroll = 0.0F;
      var2.scrollTo(0.0F);
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      CreativeTabs var3 = CreativeTabs.creativeTabArray[selectedTabIndex];
      if (var3.G()) {
         GlStateManager.disableBlend();
         this.fontRendererObj.drawStringWithShadow(I18n.format(var3.getTranslatedTabLabel(), new Object[0]), 8.0F, 6.0F, 4210752);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      if (var3 == 0) {
         int var5 = var1 - this.guiLeft;
         int var6 = var2 - this.guiTop;

         for(CreativeTabs var10 : CreativeTabs.creativeTabArray) {
            if (this.i(var10, var5, var6)) {
               return;
            }
         }
      }

      super.mouseClicked(var1, var2, var3);
   }

   public void mouseReleased(int var1, int var2, int var3) {
      if (var3 == 0) {
         int var5 = var1 - this.guiLeft;
         int var6 = var2 - this.guiTop;

         for(CreativeTabs var10 : CreativeTabs.creativeTabArray) {
            if (this.i(var10, var5, var6)) {
               this.setCurrentCreativeTab(var10);
               return;
            }
         }
      }

      super.mouseReleased(var1, var2, var3);
   }

   public boolean needsScrollBars() {
      return selectedTabIndex != CreativeTabs.tabInventory.getTabIndex() && CreativeTabs.creativeTabArray[selectedTabIndex].Y() && ((GuiContainerCreative$ContainerCreative)this.inventorySlots).H();
   }

   public void setCurrentCreativeTab(CreativeTabs var1) {
      int var3 = selectedTabIndex;
      selectedTabIndex = var1.getTabIndex();
      GuiContainerCreative$ContainerCreative var4 = (GuiContainerCreative$ContainerCreative)this.inventorySlots;
      this.dragSplittingSlots.clear();
      var4.itemList.clear();
      var1.displayAllReleventItems(var4.itemList);
      if (var1 == CreativeTabs.tabInventory) {
         Container var5 = this.mc.thePlayer.inventoryContainer;
         if (this.rt == null) {
            this.rt = var4.inventorySlots;
         }

         var4.inventorySlots = Lists.newArrayList();

         for(int var6 = 0; var6 < var5.inventorySlots.size(); ++var6) {
            GuiContainerCreative$CreativeSlot var7 = new GuiContainerCreative$CreativeSlot(this, (Slot)var5.inventorySlots.get(var6), var6);
            var4.inventorySlots.add(var7);
            if (var6 >= 5 && var6 < 9) {
               int var11 = var6 - 5;
               int var12 = var11 / 2;
               int var13 = var11 % 2;
               var7.xDisplayPosition = 9 + var12 * 54;
               var7.yDisplayPosition = 6 + var13 * 27;
            } else if (var6 >= 0 && var6 < 5) {
               var7.yDisplayPosition = -2000;
               var7.xDisplayPosition = -2000;
            } else if (var6 < var5.inventorySlots.size()) {
               int var8 = var6 - 9;
               int var9 = var8 % 9;
               int var10 = var8 / 9;
               var7.xDisplayPosition = 9 + var9 * 18;
               if (var6 >= 36) {
                  var7.yDisplayPosition = 112;
               } else {
                  var7.yDisplayPosition = 54 + var10 * 18;
               }
            }
         }

         this.r1 = new Slot(rb, 0, 173, 112);
         var4.inventorySlots.add(this.r1);
      } else if (var3 == CreativeTabs.tabInventory.getTabIndex()) {
         var4.inventorySlots = this.rt;
         this.rt = null;
      }

      if (this.searchField != null) {
         if (var1 == CreativeTabs.tabAllSearch) {
            this.searchField.t(true);
            this.searchField.setCanLoseFocus(false);
            this.searchField.setFocused(true);
            this.searchField.setText("");
            this.updateCreativeSearch();
         } else {
            this.searchField.t(false);
            this.searchField.setCanLoseFocus(true);
            this.searchField.setFocused(false);
         }
      }

      this.currentScroll = 0.0F;
      var4.scrollTo(0.0F);
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0 && this.needsScrollBars()) {
         int var2 = ((GuiContainerCreative$ContainerCreative)this.inventorySlots).itemList.size() / 9 - 5;
         if (var1 > 0) {
            var1 = 1;
         }

         if (var1 < 0) {
            var1 = -1;
         }

         this.currentScroll = (float)((double)this.currentScroll - (double)var1 / (double)var2);
         this.currentScroll = MathHelper.clamp_float(this.currentScroll, 0.0F, 1.0F);
         ((GuiContainerCreative$ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      boolean var5 = Mouse.isButtonDown(0);
      int var6 = this.guiLeft;
      int var7 = this.guiTop;
      int var8 = var6 + 175;
      int var9 = var7 + 18;
      int var10 = var8 + 14;
      int var11 = var9 + 112;
      if (!this.wasClicking && var5 && var1 >= var8 && var2 >= var9 && var1 < var10 && var2 < var11) {
         this.isScrolling = this.needsScrollBars();
      }

      if (!var5) {
         this.isScrolling = false;
      }

      this.wasClicking = var5;
      if (this.isScrolling) {
         this.currentScroll = ((float)(var2 - var9) - 7.5F) / ((float)(var11 - var9) - 15.0F);
         this.currentScroll = MathHelper.clamp_float(this.currentScroll, 0.0F, 1.0F);
         ((GuiContainerCreative$ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
      }

      super.drawScreen(var1, var2, var3);

      for(CreativeTabs var15 : CreativeTabs.creativeTabArray) {
         if (this.renderCreativeInventoryHoveringText(var15, var1, var2)) {
            break;
         }
      }

      if (this.r1 != null && selectedTabIndex == CreativeTabs.tabInventory.getTabIndex() && this.isPointInRegion(this.r1.xDisplayPosition, this.r1.yDisplayPosition, 16, 16, var1, var2)) {
         this.drawCreativeTabHoveringText(I18n.format("inventory.binSlot", new Object[0]), var1, var2);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableLighting();
   }

   public void renderToolTip(ItemStack var1, int var2, int var3) {
      if (selectedTabIndex == CreativeTabs.tabAllSearch.getTabIndex()) {
         List var5 = var1.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);
         CreativeTabs var6 = var1.getItem().getCreativeTab();
         if (var6 == null && var1.getItem() == Items.enchanted_book) {
            Map var7 = EnchantmentHelper.getEnchantments(var1);
            if (var7.size() == 1) {
               Enchantment var8 = Enchantment.getEnchantmentById((Integer)var7.keySet().iterator().next());

               for(CreativeTabs var12 : CreativeTabs.creativeTabArray) {
                  if (var12.hasRelevantEnchantmentType(var8.type)) {
                     var6 = var12;
                     break;
                  }
               }
            }
         }

         if (var6 != null) {
            String var10002 = String.valueOf(EnumChatFormatting.BOLD);
            var5.add(1, var10002 + String.valueOf(EnumChatFormatting.BLUE) + I18n.format(var6.getTranslatedTabLabel(), new Object[0]));
         }

         for(int var13 = 0; var13 < var5.size(); ++var13) {
            if (var13 == 0) {
               String var14 = String.valueOf(var1.getRarity().rarityColor);
               var5.set(var13, var14 + (String)var5.get(var13));
            } else {
               String var15 = String.valueOf(EnumChatFormatting.GRAY);
               var5.set(var13, var15 + (String)var5.get(var13));
            }
         }

         this.drawHoveringText(var5, var2, var3);
      } else {
         super.renderToolTip(var1, var2, var3);
      }

   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.enableGUIStandardItemLighting();
      CreativeTabs var5 = CreativeTabs.creativeTabArray[selectedTabIndex];

      for(CreativeTabs var9 : CreativeTabs.creativeTabArray) {
         this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
         if (var9.getTabIndex() != selectedTabIndex) {
            this.Z(var9);
         }
      }

      this.mc.getTextureManager().bindTexture(new ResourceLocation("textures/gui/container/creative_inventory/tab_" + var5.getBackgroundImageName()));
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.searchField.drawTextBox();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      int var10 = this.guiLeft + 175;
      int var11 = this.guiTop + 18;
      int var12 = var11 + 112;
      this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
      if (var5.Y()) {
         this.drawTexturedModalRect(var10, var11 + (int)((float)(var12 - var11 - 17) * this.currentScroll), 232 + (this.needsScrollBars() ? 0 : 12), 0, 12, 15);
      }

      this.Z(var5);
      if (var5 == CreativeTabs.tabInventory) {
         GuiInventory.drawEntityOnScreen(this.guiLeft + 43, this.guiTop + 45, 20, (float)(this.guiLeft + 43 - var2), (float)(this.guiTop + 45 - 30 - var3), this.mc.thePlayer);
      }

   }

   public boolean i(CreativeTabs var1, int var2, int var3) {
      int var5 = var1.getTabColumn();
      int var6 = 28 * var5;
      int var7 = 0;
      if (var5 == 5) {
         var6 = this.xSize - 28 + 2;
      } else if (var5 > 0) {
         var6 += var5;
      }

      if (var1.B()) {
         var7 -= 32;
      } else {
         var7 += this.ySize;
      }

      return var2 >= var6 && var2 <= var6 + 28 && var3 >= var7 && var3 <= var7 + 32;
   }

   public boolean renderCreativeInventoryHoveringText(CreativeTabs var1, int var2, int var3) {
      int var5 = var1.getTabColumn();
      int var6 = 28 * var5;
      int var7 = 0;
      if (var5 == 5) {
         var6 = this.xSize - 28 + 2;
      } else if (var5 > 0) {
         var6 += var5;
      }

      if (var1.B()) {
         var7 -= 32;
      } else {
         var7 += this.ySize;
      }

      if (this.isPointInRegion(var6 + 3, var7 + 3, 23, 27, var2, var3)) {
         this.drawCreativeTabHoveringText(I18n.format(var1.getTranslatedTabLabel(), new Object[0]), var2, var3);
         return true;
      } else {
         return false;
      }
   }

   public void Z(CreativeTabs var1) {
      boolean var3 = var1.getTabIndex() == selectedTabIndex;
      boolean var4 = var1.B();
      int var5 = var1.getTabColumn();
      int var6 = var5 * 28;
      int var7 = 0;
      int var8 = this.guiLeft + 28 * var5;
      int var9 = this.guiTop;
      byte var10 = 32;
      if (var3) {
         var7 += 32;
      }

      if (var5 == 5) {
         var8 = this.guiLeft + this.xSize - 28;
      } else if (var5 > 0) {
         var8 += var5;
      }

      if (var4) {
         var9 -= 28;
      } else {
         var7 += 64;
         var9 += this.ySize - 4;
      }

      GlStateManager.disableLighting();
      this.drawTexturedModalRect(var8, var9, var6, var7, 28, var10);
      this.zLevel = 100.0F;
      this.itemRender.zLevel = 100.0F;
      var8 += 6;
      var9 = var9 + 8 + (var4 ? 1 : -1);
      GlStateManager.enableLighting();
      GlStateManager.enableRescaleNormal();
      ItemStack var11 = var1.getIconItemStack();
      this.itemRender.renderItemAndEffectIntoGUI(var11, var8, var9);
      this.itemRender.renderItemOverlays(this.fontRendererObj, var11, var8, var9);
      GlStateManager.disableLighting();
      this.itemRender.zLevel = 0.0F;
      this.zLevel = 0.0F;
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatFileWriter()));
      }

      if (var1.id == 1) {
         this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatFileWriter()));
      }

   }

   public int getSelectedTabIndex() {
      return selectedTabIndex;
   }

   static {
      selectedTabIndex = CreativeTabs.tabBlock.getTabIndex();
   }
}
