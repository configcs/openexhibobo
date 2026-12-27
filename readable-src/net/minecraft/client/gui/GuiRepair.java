package net.minecraft.client.gui;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

public class GuiRepair extends GuiContainer implements ICrafting {
   public static final ResourceLocation anvilResource = new ResourceLocation("textures/gui/container/anvil.png");
   public ContainerRepair anvil;
   public GuiTextField nameField;
   public InventoryPlayer playerInventory;

   public GuiRepair(InventoryPlayer var1, World var2) {
      super(new ContainerRepair(var1, var2, Minecraft.getMinecraft().thePlayer));
      this.playerInventory = var1;
      this.anvil = (ContainerRepair)this.inventorySlots;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      int var1 = (this.width - this.xSize) / 2;
      int var2 = (this.height - this.ySize) / 2;
      this.nameField = new GuiTextField(0, this.fontRendererObj, var1 + 62, var2 + 24, 103, 12);
      this.nameField.d(-1);
      this.nameField.G(-1);
      this.nameField.setEnableBackgroundDrawing(false);
      this.nameField.setMaxStringLength(30);
      this.inventorySlots.removeCraftingFromCrafters(this);
      this.inventorySlots.onCraftGuiOpened(this);
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
      this.inventorySlots.removeCraftingFromCrafters(this);
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      GlStateManager.disableLighting();
      GlStateManager.disableBlend();
      this.fontRendererObj.drawStringWithShadow(I18n.format("container.repair", new Object[0]), 60.0F, 6.0F, 4210752);
      if (this.anvil.maximumCost > 0) {
         int var4 = 8453920;
         boolean var5 = true;
         String var6 = I18n.format("container.repair.cost", new Object[]{this.anvil.maximumCost});
         if (this.anvil.maximumCost >= 40 && !this.mc.thePlayer.capabilities.isCreativeMode) {
            var6 = I18n.format("container.repair.expensive", new Object[0]);
            var4 = 16736352;
         } else if (!this.anvil.getSlot(2).getHasStack()) {
            var5 = false;
         } else if (!this.anvil.getSlot(2).canTakeStack(this.playerInventory.player)) {
            var4 = 16736352;
         }

         if (var5) {
            int var7 = -16777216 | (var4 & 16579836) >> 2 | var4 & -16777216;
            int var8 = this.xSize - 8 - this.fontRendererObj.getStringWidthCached(var6);
            byte var9 = 67;
            if (this.fontRendererObj.getUnicodeFlag()) {
               H((float)(var8 - 3), (float)(var9 - 2), (float)(this.xSize - 7), (float)(var9 + 10), -16777216);
               H((float)(var8 - 2), (float)(var9 - 1), (float)(this.xSize - 8), (float)(var9 + 9), -12895429);
            } else {
               this.fontRendererObj.drawStringWithShadow(var6, (float)var8, (float)(var9 + 1), var7);
               this.fontRendererObj.drawStringWithShadow(var6, (float)(var8 + 1), (float)var9, var7);
               this.fontRendererObj.drawStringWithShadow(var6, (float)(var8 + 1), (float)(var9 + 1), var7);
            }

            this.fontRendererObj.drawStringWithShadow(var6, (float)var8, (float)var9, var4);
         }
      }

      GlStateManager.enableLighting();
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (this.nameField.textboxKeyTyped(var1, var2)) {
         this.renameItem();
      } else {
         super.keyTyped(var1, var2);
      }

   }

   public void renameItem() {
      String var1 = this.nameField.getText();
      Slot var2 = this.anvil.getSlot(0);
      if (var2 != null && var2.getHasStack() && !var2.getStack().hasDisplayName() && var1.equals(var2.getStack().getDisplayName())) {
         var1 = "";
      }

      this.anvil.updateItemName(var1);
      this.mc.thePlayer.sendQueue.addToSendQueue(new C17PacketCustomPayload("MC|ItemName", (new PacketBuffer(Unpooled.buffer())).writeString(var1)));
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      this.nameField.mouseClicked(var1, var2, var3);
   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      GlStateManager.disableLighting();
      GlStateManager.disableBlend();
      this.nameField.drawTextBox();
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(anvilResource);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var4, var5, 0, 0, this.xSize, this.ySize);
      this.drawTexturedModalRect(var4 + 59, var5 + 20, 0, this.ySize + (this.anvil.getSlot(0).getHasStack() ? 0 : 16), 110, 16);
      if ((this.anvil.getSlot(0).getHasStack() || this.anvil.getSlot(1).getHasStack()) && !this.anvil.getSlot(2).getHasStack()) {
         this.drawTexturedModalRect(var4 + 99, var5 + 45, this.xSize, 0, 28, 21);
      }

   }

   public void updateCraftingInventory(Container var1, List var2) {
      this.sendSlotContents(var1, 0, var1.getSlot(0).getStack());
   }

   public void sendSlotContents(Container var1, int var2, ItemStack var3) {
      if (var2 == 0) {
         this.nameField.setText(var3 == null ? "" : var3.getDisplayName());
         this.nameField.setEnabled(var3 != null);
         if (var3 != null) {
            this.renameItem();
         }
      }

   }

   public void sendProgressBarUpdate(Container var1, int var2, int var3) {
   }

   public void sendAllWindowProperties(Container var1, IInventory var2) {
   }
}
