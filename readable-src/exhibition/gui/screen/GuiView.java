package exhibition.gui.screen;

import client.management.NotificationType;
import client.util.ColorUtil;
import client.util.RenderUtil;
import com.google.common.collect.Sets;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.hud.ArmorStatus;
import exhibition.util.HypixelUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.input.Mouse;

public class GuiView extends GuiScreen {
   public static final ResourceLocation resource = new ResourceLocation("textures/gui/container/inventory.png");
   public int xSize = 176;
   public int ySize = 166;
   public Container container;
   public EntityPlayer entityPlayer;
   public int guiLeft;
   public int guiTop;
   public Slot slot;
   public Slot slot_2;
   public boolean nonceCopied;
   public ItemStack itemStack;
   public int touchUpX;
   public int touchUpY;
   public Slot slot_3;
   public long returningStackTime;
   public ItemStack itemStack_2;
   public final Set dragSplittingSlots = Sets.newHashSet();
   public boolean dragSplitting;
   public int dragSplittingLimit;
   public int dragSplittingRemnant;
   public static final long NOTIFICATION_DURATION_MS = 2500L;

   public GuiView(EntityPlayer var1) {
      this.entityPlayer = var1;
      this.container = var1.inventoryContainer;
   }

   public void initGui() {
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      this.mc.mouseHelper.ungrabMouseCursor();
   }

   public void drawScreen(int var1, int var2, float var3) {
      if (!this.mc.theWorld.getLoadedEntityList().contains(this.entityPlayer)) {
         this.mc.displayGuiScreen((GuiScreen)null);
      } else {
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
         this.slot = null;
         short var7 = 240;
         short var8 = 240;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var7 / 1.0F, (float)var8 / 1.0F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         int var9 = 0;
         if (var9 < this.container.inventorySlots.size()) {
            Slot var10 = (Slot)this.container.inventorySlots.get(var9);
            this.processSlot(var10);
            if (this.isSlot(var10, var1, var2) && var10.canBeHovered()) {
               this.slot = var10;
               GlStateManager.disableLighting();
               GlStateManager.disableDepth();
               int var11 = var10.xDisplayPosition;
               int var12 = var10.yDisplayPosition;
               GlStateManager.colorMask(true, true, true, false);
               RenderUtil.drawBorderedRect((double)var11, (double)var12, (double)(var11 + 16), (double)(var12 + 16), (double)0.5F, ColorUtil.grayscale(0, 0), -2130706433);
               GlStateManager.colorMask(true, true, true, true);
               GlStateManager.enableLighting();
               GlStateManager.enableDepth();
            }

            ++var9;
         }

         RenderHelper.disableStandardItemLighting();
         this.drawGuiContainerForegroundLayer(var1, var2);
         RenderHelper.enableGUIStandardItemLighting();
         InventoryPlayer var17 = this.mc.thePlayer.inventory;
         ItemStack var18 = this.itemStack == null ? var17.getItemStack() : this.itemStack;
         if (var18 != null) {
            byte var19 = 8;
            int var22 = this.itemStack == null ? 8 : 16;
            String var13 = null;
            if (this.itemStack != null) {
            }

            if (this.dragSplitting && this.dragSplittingSlots.size() > 1) {
               var18 = var18.copy();
               var18.stackSize = this.dragSplittingRemnant;
               if (var18.stackSize == 0) {
                  var13 = String.valueOf(EnumChatFormatting.YELLOW) + "0";
               }
            }

            this.drawItemStack(var18, var1 - var5 - var19, var2 - var6 - var22, var13);
         }

         if (this.itemStack_2 != null) {
            float var20 = (float)(Minecraft.getSystemTime() - this.returningStackTime) / 100.0F;
            if (var20 >= 1.0F) {
               var20 = 1.0F;
               this.itemStack_2 = null;
            }

            int var23 = this.slot_3.xDisplayPosition - this.touchUpX;
            int var25 = this.slot_3.yDisplayPosition - this.touchUpY;
            int var14 = this.touchUpX + (int)((float)var23 * var20);
            int var15 = this.touchUpY + (int)((float)var25 * var20);
            this.drawItemStack(this.itemStack_2, var14, var15, (String)null);
         }

         GlStateManager.popMatrix();
         if (var17.getItemStack() == null && this.slot != null && this.slot.getHasStack()) {
            ItemStack var21 = this.slot.getStack();
            this.renderToolTip(var21, var1, var2);
            if (Mouse.getEventButtonState() && Mouse.getEventButton() == 0) {
               if (!this.nonceCopied && var21.hasTagCompound() && var21.getTagCompound().hasKey("ExtraAttributes", 10)) {
                  NBTTagCompound var24 = var21.getTagCompound().getCompoundTag("ExtraAttributes");
                  if (var24.hasKey("Nonce", 3)) {
                     GuiScreen.setClipboardString(String.valueOf(var24.getLong("Nonce")));
                     NotificationManager.getInstance().postNotification("Nonce Copied", "Copied item Nonce to Clipboard!", NOTIFICATION_DURATION_MS, NotificationType.notificationType_4);
                  }
               }

               this.nonceCopied = true;
            }

            this.nonceCopied = false;
         }

         GlStateManager.enableLighting();
         GlStateManager.enableDepth();
         RenderHelper.enableStandardItemLighting();
      }
   }

   public void drawItemStack(ItemStack var1, int var2, int var3, String var4) {
      GlStateManager.translate(0.0F, 0.0F, 32.0F);
      this.zLevel = 200.0F;
      this.itemRender.zLevel = 200.0F;
      this.itemRender.renderItemAndEffectIntoGUI(var1, var2, var3);
      this.itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, var1, var2, var3 - (this.itemStack == null ? 0 : 8), var4);
      this.zLevel = 0.0F;
      this.itemRender.zLevel = 0.0F;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(resource);
      int var4 = this.guiLeft + 51;
      int var5 = this.guiTop + 75;
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      float var6 = 30.0F;
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var4, (float)var5, 50.0F);
      GlStateManager.scale(-var6, var6, var6);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager var7 = Minecraft.getMinecraft().getRenderManager();
      var7.setPlayerViewY(180.0F);
      var7.z(false);
      var7.renderEntityWithPosYaw(this.entityPlayer, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, 1.0F);
      var7.z(true);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      this.mc.fontRendererObj.drawStringWithShadow("§c" + this.entityPlayer.getName() + "§7's Inventory", (double)(this.guiLeft + 5), (double)(this.guiTop - 10), -1);
   }

   public void processSlot(Slot var1) {
      int var3 = var1.xDisplayPosition;
      int var4 = var1.yDisplayPosition;
      ItemStack var5 = var1.getStack();
      boolean var6 = false;
      boolean var7 = var1 == this.slot_2 && this.itemStack != null;
      ItemStack var8 = this.mc.thePlayer.inventory.getItemStack();
      String var9 = null;
      if (var1 == this.slot_2 && this.itemStack != null) {
      }

      if (this.dragSplitting && this.dragSplittingSlots.contains(var1) && var8 != null) {
         if (this.dragSplittingSlots.size() == 1) {
            return;
         }

         if (Container.canAddItemToSlot(var1, var8, true) && this.container.canDragIntoSlot(var1)) {
            var5 = var8.copy();
            var6 = true;
            Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, var5, var1.getStack() == null ? 0 : var1.getStack().stackSize);
            if (var5.stackSize > var5.getMaxStackSize()) {
               String var10000 = String.valueOf(EnumChatFormatting.YELLOW);
               var9 = var10000 + var5.getMaxStackSize();
               var5.stackSize = var5.getMaxStackSize();
            }

            if (var5.stackSize > var1.getItemStackLimit(var5)) {
               String var29 = String.valueOf(EnumChatFormatting.YELLOW);
               var9 = var29 + var1.getItemStackLimit(var5);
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
         boolean var23 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT");
         if (var23 && HypixelUtil.isItemStack(var5)) {
            List var24 = HypixelUtil.getListForItemStack(var5);
            ArrayList var12 = new ArrayList();
            int var13 = 1;
            Iterator var14 = var24.iterator();
            if (var14.hasNext()) {
               String var15 = (String)var14.next();
               boolean var16 = var15.contains("Mind Assault") || var15.contains("Retro") || var15.contains("Stun") || var15.contains("Funky") || var15.contains("Protection III") || var15.contains("Wrath I") || var15.contains("Duelist I") || var15.contains("Bruiser") || var15.contains("David") || var15.contains("Somber") || var15.contains("Billionaire I") || var15.contains("Hemorrhage") || var15.contains("Mirror") || var15.contains("Evil Within") || var15.contains("Venom") || var15.contains("Gamble") || var15.contains("Crush") || var15.contains("Solitude") || var15.contains("Peroxide") || var15.contains("Diamond Allergy") || var15.contains("Hunt the Hunter") || var15.contains("Regularity");
               int var17 = 1;
               if (var15.length() > 1) {
                  StringBuilder var18 = new StringBuilder();
                  String[] var19 = StringUtils.j(var15).replace("§f§7§9", "").replace("“", "").replace("”", "").replace("\"", "").replace("(", "").split(" ");
                  int var20 = var19.length;
                  int var21 = 0;
                  if (var21 < var20) {
                     String var22 = var19[var21];
                     if (!var22.contains("RARE")) {
                        if (var22.length() < 1) {
                        }

                        if (!var22.startsWith("II")) {
                           var18.append(var22.charAt(0));
                        }

                        var17 += var22.equals("II") ? 1 : 2;
                     }

                     ++var21;
                  }

                  if (!var18.toString().equals("")) {
                     var12.add((var16 ? "§c§l" : "§e§l") + String.valueOf(var18) + ArmorStatus.getEnchantmentColor(var17) + "§l" + var17);
                  }
               }
            }

            var12.sort(Comparator.comparingInt(String::length));
            var14 = var12.iterator();
            if (var14.hasNext()) {
               String var27 = (String)var14.next();
               GlStateManager.pushMatrix();
               GlStateManager.disableDepth();
               Client.tTFFontRenderer_9.drawStringWithOutline(var27, (double)var3, (double)(var4 + var13), -1, ColorUtil.grayscale(0, 255));
               GlStateManager.enableDepth();
               GlStateManager.popMatrix();
               var13 += 5;
            }
         }
      }

      this.itemRender.zLevel = 0.0F;
      this.zLevel = 0.0F;
   }

   public void updateDragSplitting() {
      ItemStack var2 = this.mc.thePlayer.inventory.getItemStack();
      if (var2 != null && this.dragSplitting) {
         this.dragSplittingRemnant = var2.stackSize;
         Iterator var3 = this.dragSplittingSlots.iterator();
         if (var3.hasNext()) {
            Slot var4 = (Slot)var3.next();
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

   public boolean isSlot(Slot var1, int var2, int var3) {
      return this.matches(var1.xDisplayPosition, var1.yDisplayPosition, 16, 16, var2, var3);
   }

   public boolean matches(int var1, int var2, int var3, int var4, int var5, int var6) {
      int var7 = this.guiLeft;
      int var8 = this.guiTop;
      var5 -= var7;
      var6 -= var8;
      return var5 >= var1 - 1 && var5 < var1 + var3 + 1 && var6 >= var2 - 1 && var6 < var2 + var4 + 1;
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == 1 || var2 == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.displayGuiScreen((GuiScreen)null);
      }

   }

   public void onGuiClosed() {
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
