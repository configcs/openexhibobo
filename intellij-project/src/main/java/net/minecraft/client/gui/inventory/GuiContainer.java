package net.minecraft.client.gui.inventory;

import client.management.NotificationType;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.HypixelUtil;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public abstract class GuiContainer extends GuiScreen {
   public static final ResourceLocation inventoryBackground = new ResourceLocation("textures/gui/container/inventory.png");
   public int xSize = 176;
   public int ySize = 166;
   public Container inventorySlots;
   public int guiLeft;
   public int guiTop;
   public Slot theSlot;
   public Slot clickedSlot;
   public boolean isRightMouseClick;
   public ItemStack draggedStack;
   public int touchUpX;
   public int touchUpY;
   public Slot returningStackDestSlot;
   public long returningStackTime;
   public ItemStack returningStack;
   public Slot currentDragTargetSlot;
   public long dragItemDropDelay;
   public final Set dragSplittingSlots = Sets.newHashSet();
   public boolean dragSplitting;
   public int dragSplittingLimit;
   public int dragSplittingButton;
   public boolean ignoreMouseUp;
   public int dragSplittingRemnant;
   public long lastClickTime;
   public Slot lastClickSlot;
   public int lastClickButton;
   public boolean doubleClick;
   public ItemStack shiftClickedSlot;

   public GuiContainer(Container var1) {
      this.inventorySlots = var1;
      this.ignoreMouseUp = true;
   }

   public void initGui() {
      super.initGui();
      this.mc.thePlayer.openContainer = this.inventorySlots;
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      int var5 = this.guiLeft;
      int var6 = this.guiTop;
      this.drawGuiContainerBackgroundLayer(var3, var1, var2);
      GlStateManager.disableRescaleNormal();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.disableDepth();
      super.drawScreen(var1, var2, var3);
      RenderHelper.enableGUIStandardItemLighting();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var5, (float)var6, 0.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableRescaleNormal();
      this.theSlot = null;
      short var7 = 240;
      short var8 = 240;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var7 / 1.0F, (float)var8 / 1.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

      for(int var9 = 0; var9 < this.inventorySlots.inventorySlots.size(); ++var9) {
         Slot var10 = (Slot)this.inventorySlots.inventorySlots.get(var9);
         this.drawSlot(var10);
         if (this.isMouseOverSlot(var10, var1, var2) && var10.canBeHovered()) {
            this.theSlot = var10;
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            int var11 = var10.xDisplayPosition;
            int var12 = var10.yDisplayPosition;
            GlStateManager.colorMask(true, true, true, false);
            this.drawGradientRect(var11, var12, var11 + 16, var12 + 16, -2130706433, -2130706433);
            GlStateManager.colorMask(true, true, true, true);
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
         }
      }

      RenderHelper.disableStandardItemLighting();
      this.drawGuiContainerForegroundLayer(var1, var2);
      RenderHelper.enableGUIStandardItemLighting();
      InventoryPlayer var16 = this.mc.thePlayer.inventory;
      ItemStack var17 = this.draggedStack == null ? var16.getItemStack() : this.draggedStack;
      if (var17 != null) {
         byte var18 = 8;
         int var21 = this.draggedStack == null ? 8 : 16;
         String var13 = null;
         if (this.draggedStack != null && this.isRightMouseClick) {
            var17 = var17.copy();
            var17.stackSize = MathHelper.ceilFloat((float)var17.stackSize / 2.0F);
         } else if (this.dragSplitting && this.dragSplittingSlots.size() > 1) {
            var17 = var17.copy();
            var17.stackSize = this.dragSplittingRemnant;
            if (var17.stackSize == 0) {
               var13 = String.valueOf(EnumChatFormatting.YELLOW) + "0";
            }
         }

         this.drawItemStack(var17, var1 - var5 - var18, var2 - var6 - var21, var13);
      }

      if (this.returningStack != null) {
         float var19 = (float)(Minecraft.getSystemTime() - this.returningStackTime) / 100.0F;
         if (var19 >= 1.0F) {
            var19 = 1.0F;
            this.returningStack = null;
         }

         int var22 = this.returningStackDestSlot.xDisplayPosition - this.touchUpX;
         int var23 = this.returningStackDestSlot.yDisplayPosition - this.touchUpY;
         int var14 = this.touchUpX + (int)((float)var22 * var19);
         int var15 = this.touchUpY + (int)((float)var23 * var19);
         this.drawItemStack(this.returningStack, var14, var15, (String)null);
      }

      GlStateManager.popMatrix();
      if (var16.getItemStack() == null && this.theSlot != null && this.theSlot.getHasStack()) {
         ItemStack var20 = this.theSlot.getStack();
         this.renderToolTip(var20, var1, var2);
      }

      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
   }

   public void drawItemStack(ItemStack var1, int var2, int var3, String var4) {
      GlStateManager.translate(0.0F, 0.0F, 32.0F);
      this.zLevel = 200.0F;
      this.itemRender.zLevel = 200.0F;
      this.itemRender.renderItemAndEffectIntoGUI(var1, var2, var3);
      this.itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, var1, var2, var3 - (this.draggedStack == null ? 0 : 8), var4);
      this.zLevel = 0.0F;
      this.itemRender.zLevel = 0.0F;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
   }

   public abstract void drawGuiContainerBackgroundLayer(float var1, int var2, int var3);

   public void drawSlot(Slot var1) {
      int var3 = var1.xDisplayPosition;
      int var4 = var1.yDisplayPosition;
      ItemStack var5 = var1.getStack();
      boolean var6 = false;
      boolean var7 = var1 == this.clickedSlot && this.draggedStack != null && !this.isRightMouseClick;
      ItemStack var8 = this.mc.thePlayer.inventory.getItemStack();
      String var9 = null;
      if (var1 == this.clickedSlot && this.draggedStack != null && this.isRightMouseClick && var5 != null) {
         var5 = var5.copy();
         var5.stackSize /= 2;
      } else if (this.dragSplitting && this.dragSplittingSlots.contains(var1) && var8 != null) {
         if (this.dragSplittingSlots.size() == 1) {
            return;
         }

         if (Container.canAddItemToSlot(var1, var8, true) && this.inventorySlots.canDragIntoSlot(var1)) {
            var5 = var8.copy();
            var6 = true;
            Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, var5, var1.getStack() == null ? 0 : var1.getStack().stackSize);
            if (var5.stackSize > var5.getMaxStackSize()) {
               String var10000 = String.valueOf(EnumChatFormatting.YELLOW);
               var9 = var10000 + var5.getMaxStackSize();
               var5.stackSize = var5.getMaxStackSize();
            }

            if (var5.stackSize > var1.getItemStackLimit(var5)) {
               String var12 = String.valueOf(EnumChatFormatting.YELLOW);
               var9 = var12 + var1.getItemStackLimit(var5);
               var5.stackSize = var1.getItemStackLimit(var5);
            }
         } else {
            this.dragSplittingSlots.remove(var1);
            this.updateDragSplitting();
         }
      }

      this.zLevel = 100.0F;
      this.itemRender.zLevel = 100.0F;
      if (var5 == null) {
         String var10 = var1.getSlotTexture();
         if (var10 != null) {
            TextureAtlasSprite var11 = this.mc.getTextureMapBlocks().getAtlasSprite(var10);
            GlStateManager.disableLighting();
            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.drawTexturedModalRect(var3, var4, var11, 16, 16);
            GlStateManager.enableLighting();
            var7 = true;
         }
      }

      if (!var7) {
         if (var6) {
            H((float)var3, (float)var4, (float)(var3 + 16), (float)(var4 + 16), -2130706433);
         }

         GlStateManager.enableDepth();
         this.itemRender.renderItemAndEffectIntoGUI(var5, var3, var4);
         this.itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, var5, var3, var4, var9);
      }

      this.itemRender.zLevel = 0.0F;
      this.zLevel = 0.0F;
   }

   public void updateDragSplitting() {
      ItemStack var2 = this.mc.thePlayer.inventory.getItemStack();
      if (var2 != null && this.dragSplitting) {
         this.dragSplittingRemnant = var2.stackSize;

         for(Slot var4 : client.util.DecompilerRuntime.<Slot>asIterable(this.dragSplittingSlots)) {
            ItemStack var5 = var2.copy();
            int var6 = var4.getStack() == null ? 0 : var4.getStack().stackSize;
            Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, var5, var6);
            if (var5.stackSize > var5.getMaxStackSize()) {
               var5.stackSize = var5.getMaxStackSize();
            }

            if (var5.stackSize > var4.getItemStackLimit(var5)) {
               var5.stackSize = var4.getItemStackLimit(var5);
            }

            this.dragSplittingRemnant -= var5.stackSize - var6;
         }
      }

   }

   public Slot getSlotAtPosition(int var1, int var2) {
      for(int var4 = 0; var4 < this.inventorySlots.inventorySlots.size(); ++var4) {
         Slot var5 = (Slot)this.inventorySlots.inventorySlots.get(var4);
         if (this.isMouseOverSlot(var5, var1, var2)) {
            return var5;
         }
      }

      return null;
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      boolean var5 = var3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100;
      Slot var6 = this.getSlotAtPosition(var1, var2);
      long var7 = Minecraft.getSystemTime();
      this.doubleClick = this.lastClickSlot == var6 && var7 - this.lastClickTime < 250L && this.lastClickButton == var3;
      this.ignoreMouseUp = false;
      if (var3 == 0 || var3 == 1 || var5) {
         int var9 = this.guiLeft;
         int var10 = this.guiTop;
         boolean var11 = var1 < var9 || var2 < var10 || var1 >= var9 + this.xSize || var2 >= var10 + this.ySize;
         int var12 = -1;
         if (var6 != null) {
            var12 = var6.slotNumber;
         }

         if (var11) {
            var12 = -999;
         }

         if (this.mc.gameSettings.touchscreen && var11 && this.mc.thePlayer.inventory.getItemStack() == null) {
            this.mc.displayGuiScreen((GuiScreen)null);
            return;
         }

         if (var12 != -1) {
            if (this.mc.gameSettings.touchscreen) {
               if (var6 != null && var6.getHasStack()) {
                  this.clickedSlot = var6;
                  this.draggedStack = null;
                  this.isRightMouseClick = var3 == 1;
               } else {
                  this.clickedSlot = null;
               }
            } else if (!this.dragSplitting) {
               if (this.mc.thePlayer.inventory.getItemStack() == null) {
                  if (var3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                     this.handleMouseClick(var6, var12, var3, 3);
                  } else {
                     boolean var13 = var12 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
                     byte var14 = 0;
                     if (var13) {
                        this.shiftClickedSlot = var6 != null && var6.getHasStack() ? var6.getStack() : null;
                        var14 = 1;
                     } else if (var12 == -999) {
                        var14 = 4;
                     }

                     if (isCtrlKeyDown() && HypixelUtil.isScoreboardTitleContaining("PIT") && var6 != null && var6.getHasStack()) {
                        ItemStack var15 = var6.getStack();
                        if (var15.hasTagCompound() && var15.getTagCompound().hasKey("ExtraAttributes", 10)) {
                           NBTTagCompound var16 = var15.getTagCompound().getCompoundTag("ExtraAttributes");
                           if (var16.hasKey("Nonce", 3)) {
                              GuiScreen.setClipboardString(String.valueOf(var16.getLong("Nonce")));
                              NotificationManager.getInstance().postNotification("Nonce Copied", "Copied item Nonce to Clipboard!", 2500L, NotificationType.notificationType_4);
                           }
                        }

                        if (var15.getMetadata() == 3) {
                           GameProfile var18 = null;
                           if (var15.hasTagCompound()) {
                              NBTTagCompound var17 = var15.getTagCompound();
                              if (var17.hasKey("SkullOwner", 10)) {
                                 var18 = NBTUtil.readGameProfileFromNBT(var17.getCompoundTag("SkullOwner"));
                              } else if (var17.hasKey("SkullOwner", 8) && var17.getString("SkullOwner").length() > 0) {
                                 var18 = new GameProfile((UUID)null, var17.getString("SkullOwner"));
                              }
                           }

                           if (var18 != null && var18.getId() != null) {
                              GuiScreen.setClipboardString(String.valueOf(var18.getId()));
                           }
                        }
                     }

                     this.handleMouseClick(var6, var12, var3, var14);
                  }

                  this.ignoreMouseUp = true;
               } else {
                  this.dragSplitting = true;
                  this.dragSplittingButton = var3;
                  this.dragSplittingSlots.clear();
                  if (var3 == 0) {
                     this.dragSplittingLimit = 0;
                  } else if (var3 == 1) {
                     this.dragSplittingLimit = 1;
                  } else if (var3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                     this.dragSplittingLimit = 2;
                  }
               }
            }
         }
      }

      this.lastClickSlot = var6;
      this.lastClickTime = var7;
      this.lastClickButton = var3;
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      Slot var7 = this.getSlotAtPosition(var1, var2);
      ItemStack var8 = this.mc.thePlayer.inventory.getItemStack();
      if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
         if (var3 == 0 || var3 == 1) {
            if (this.draggedStack == null) {
               if (var7 != this.clickedSlot && this.clickedSlot.getStack() != null) {
                  this.draggedStack = this.clickedSlot.getStack().copy();
               }
            } else if (this.draggedStack.stackSize > 1 && var7 != null && Container.canAddItemToSlot(var7, this.draggedStack, false)) {
               long var9 = Minecraft.getSystemTime();
               if (this.currentDragTargetSlot == var7) {
                  if (var9 - this.dragItemDropDelay > 500L) {
                     this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
                     this.handleMouseClick(var7, var7.slotNumber, 1, 0);
                     this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
                     this.dragItemDropDelay = var9 + 750L;
                     --this.draggedStack.stackSize;
                  }
               } else {
                  this.currentDragTargetSlot = var7;
                  this.dragItemDropDelay = var9;
               }
            }
         }
      } else if (this.dragSplitting && var7 != null && var8 != null && var8.stackSize > this.dragSplittingSlots.size() && Container.canAddItemToSlot(var7, var8, true) && var7.isItemValid(var8) && this.inventorySlots.canDragIntoSlot(var7)) {
         this.dragSplittingSlots.add(var7);
         this.updateDragSplitting();
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      Slot var5 = this.getSlotAtPosition(var1, var2);
      int var6 = this.guiLeft;
      int var7 = this.guiTop;
      boolean var8 = var1 < var6 || var2 < var7 || var1 >= var6 + this.xSize || var2 >= var7 + this.ySize;
      int var9 = -1;
      if (var5 != null) {
         var9 = var5.slotNumber;
      }

      if (var8) {
         var9 = -999;
      }

      if (this.doubleClick && var5 != null && var3 == 0 && this.inventorySlots.canMergeSlot((ItemStack)null, var5)) {
         if (isShiftKeyDown()) {
            if (var5 != null && var5.inventory != null && this.shiftClickedSlot != null) {
               for(Slot var15 : client.util.DecompilerRuntime.<Slot>asIterable(this.inventorySlots.inventorySlots)) {
                  if (var15 != null && var15.canTakeStack(this.mc.thePlayer) && var15.getHasStack() && var15.inventory == var5.inventory && Container.canAddItemToSlot(var15, this.shiftClickedSlot, true)) {
                     this.handleMouseClick(var15, var15.slotNumber, var3, 1);
                  }
               }
            }
         } else {
            this.handleMouseClick(var5, var9, var3, 6);
         }

         this.doubleClick = false;
         this.lastClickTime = 0L;
      } else {
         if (this.dragSplitting && this.dragSplittingButton != var3) {
            this.dragSplitting = false;
            this.dragSplittingSlots.clear();
            this.ignoreMouseUp = true;
            return;
         }

         if (this.ignoreMouseUp) {
            this.ignoreMouseUp = false;
            return;
         }

         if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
            if (var3 == 0 || var3 == 1) {
               if (this.draggedStack == null && var5 != this.clickedSlot) {
                  this.draggedStack = this.clickedSlot.getStack();
               }

               boolean var13 = Container.canAddItemToSlot(var5, this.draggedStack, false);
               if (var9 != -1 && this.draggedStack != null && var13) {
                  this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, var3, 0);
                  this.handleMouseClick(var5, var9, 0, 0);
                  if (this.mc.thePlayer.inventory.getItemStack() != null) {
                     this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, var3, 0);
                     this.touchUpX = var1 - var6;
                     this.touchUpY = var2 - var7;
                     this.returningStackDestSlot = this.clickedSlot;
                     this.returningStack = this.draggedStack;
                     this.returningStackTime = Minecraft.getSystemTime();
                  } else {
                     this.returningStack = null;
                  }
               } else if (this.draggedStack != null) {
                  this.touchUpX = var1 - var6;
                  this.touchUpY = var2 - var7;
                  this.returningStackDestSlot = this.clickedSlot;
                  this.returningStack = this.draggedStack;
                  this.returningStackTime = Minecraft.getSystemTime();
               }

               this.draggedStack = null;
               this.clickedSlot = null;
            }
         } else if (this.dragSplitting && !this.dragSplittingSlots.isEmpty()) {
            this.handleMouseClick((Slot)null, -999, Container.h(0, this.dragSplittingLimit), 5);

            for(Slot var11 : client.util.DecompilerRuntime.<Slot>asIterable(this.dragSplittingSlots)) {
               this.handleMouseClick(var11, var11.slotNumber, Container.h(1, this.dragSplittingLimit), 5);
            }

            this.handleMouseClick((Slot)null, -999, Container.h(2, this.dragSplittingLimit), 5);
         } else if (this.mc.thePlayer.inventory.getItemStack() != null) {
            if (var3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
               this.handleMouseClick(var5, var9, var3, 3);
            } else {
               boolean var10 = var9 != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
               if (var10) {
                  this.shiftClickedSlot = var5 != null && var5.getHasStack() ? var5.getStack() : null;
               }

               this.handleMouseClick(var5, var9, var3, var10 ? 1 : 0);
            }
         }
      }

      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         this.lastClickTime = 0L;
      }

      this.dragSplitting = false;
   }

   public boolean isMouseOverSlot(Slot var1, int var2, int var3) {
      return this.isPointInRegion(var1.xDisplayPosition, var1.yDisplayPosition, 16, 16, var2, var3);
   }

   public boolean isPointInRegion(int var1, int var2, int var3, int var4, int var5, int var6) {
      int var7 = this.guiLeft;
      int var8 = this.guiTop;
      var5 -= var7;
      var6 -= var8;
      return var5 >= var1 - 1 && var5 < var1 + var3 + 1 && var6 >= var2 - 1 && var6 < var2 + var4 + 1;
   }

   public void handleMouseClick(Slot var1, int var2, int var3, int var4) {
      if (var1 != null) {
         var2 = var1.slotNumber;
      }

      this.mc.playerController.windowClick(this.inventorySlots.windowId, var2, var3, var4, this.mc.thePlayer);
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == 1 || var2 == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }

      this.checkHotbarKeys(var2);
      if (this.theSlot != null && this.theSlot.getHasStack()) {
         if (var2 == this.mc.gameSettings.keyBindPickBlock.getKeyCode()) {
            this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, 0, 3);
         } else if (var2 == this.mc.gameSettings.keyBindDrop.getKeyCode()) {
            this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, isCtrlKeyDown() ? 1 : 0, 4);
         }
      }

   }

   public boolean checkHotbarKeys(int var1) {
      if (this.mc.thePlayer.inventory.getItemStack() == null && this.theSlot != null) {
         for(int var3 = 0; var3 < 9; ++var3) {
            if (var1 == this.mc.gameSettings.keyBindsHotbar[var3].getKeyCode()) {
               this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, var3, 2);
               return true;
            }
         }
      }

      return false;
   }

   public void onGuiClosed() {
      if (this.mc.thePlayer != null) {
         this.inventorySlots.onContainerClosed(this.mc.thePlayer);
      }

   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void updateScreen() {
      super.updateScreen();
      if (!this.mc.thePlayer.isEntityAlive() || this.mc.thePlayer.isDead) {
         this.mc.thePlayer.closeScreen();
      }

   }
}
