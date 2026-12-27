package net.minecraft.client.gui.inventory;

import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiBeacon extends GuiContainer {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation beaconGuiTextures = new ResourceLocation("textures/gui/container/beacon.png");
   public IInventory tileBeacon;
   public GuiBeacon$ConfirmButton beaconConfirmButton;
   public boolean buttonsNotDrawn;

   public GuiBeacon(InventoryPlayer var1, IInventory var2) {
      super(new ContainerBeacon(var1, var2));
      this.tileBeacon = var2;
      this.xSize = 230;
      this.ySize = 219;
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.beaconConfirmButton = new GuiBeacon$ConfirmButton(this, -1, this.guiLeft + 164, this.guiTop + 107));
      this.buttonList.add(new GuiBeacon$CancelButton(this, -2, this.guiLeft + 190, this.guiTop + 107));
      this.buttonsNotDrawn = true;
      this.beaconConfirmButton.enabled = false;
   }

   public void updateScreen() {
      super.updateScreen();
      int var2 = this.tileBeacon.getField(0);
      int var3 = this.tileBeacon.getField(1);
      int var4 = this.tileBeacon.getField(2);
      if (this.buttonsNotDrawn && var2 >= 0) {
         this.buttonsNotDrawn = false;

         for(int var5 = 0; var5 <= 2; ++var5) {
            int var6 = TileEntityBeacon.effectsList[var5].length;
            int var7 = var6 * 22 + (var6 - 1) * 2;

            for(int var8 = 0; var8 < var6; ++var8) {
               int var9 = TileEntityBeacon.effectsList[var5][var8].id;
               GuiBeacon$PowerButton var10 = new GuiBeacon$PowerButton(this, var5 << 8 | var9, this.guiLeft + 76 + var8 * 24 - var7 / 2, this.guiTop + 22 + var5 * 25, var9, var5);
               this.buttonList.add(var10);
               if (var5 >= var2) {
                  var10.enabled = false;
               } else if (var9 == var3) {
                  var10.E(true);
               }
            }
         }

         byte var11 = 3;
         int var12 = TileEntityBeacon.effectsList[var11].length + 1;
         int var13 = var12 * 22 + (var12 - 1) * 2;

         for(int var14 = 0; var14 < var12 - 1; ++var14) {
            int var16 = TileEntityBeacon.effectsList[var11][var14].id;
            GuiBeacon$PowerButton var17 = new GuiBeacon$PowerButton(this, var11 << 8 | var16, this.guiLeft + 167 + var14 * 24 - var13 / 2, this.guiTop + 47, var16, var11);
            this.buttonList.add(var17);
            if (var11 >= var2) {
               var17.enabled = false;
            } else if (var16 == var4) {
               var17.E(true);
            }
         }

         if (var3 > 0) {
            GuiBeacon$PowerButton var15 = new GuiBeacon$PowerButton(this, var11 << 8 | var3, this.guiLeft + 167 + (var12 - 1) * 24 - var13 / 2, this.guiTop + 47, var3, var11);
            this.buttonList.add(var15);
            if (var11 >= var2) {
               var15.enabled = false;
            } else if (var3 == var4) {
               var15.E(true);
            }
         }
      }

      this.beaconConfirmButton.enabled = this.tileBeacon.getStackInSlot(0) != null && var3 > 0;
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == -2) {
         this.mc.displayGuiScreen((GuiScreen)null);
      } else if (var1.id == -1) {
         String var3 = "MC|Beacon";
         PacketBuffer var4 = new PacketBuffer(Unpooled.buffer());
         var4.writeInt(this.tileBeacon.getField(1));
         var4.writeInt(this.tileBeacon.getField(2));
         this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload(var3, var4));
         this.mc.displayGuiScreen((GuiScreen)null);
      } else if (var1 instanceof GuiBeacon$PowerButton) {
         if (((GuiBeacon$PowerButton)var1).S()) {
            return;
         }

         int var6 = var1.id;
         int var7 = var6 & 255;
         int var5 = var6 >> 8;
         if (var5 < 3) {
            this.tileBeacon.setField(1, var7);
         } else {
            this.tileBeacon.setField(2, var7);
         }

         this.buttonList.clear();
         this.initGui();
         this.updateScreen();
      }

   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      RenderHelper.disableStandardItemLighting();
      this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.primary", new Object[0]), 62, 10, 14737632);
      this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.secondary", new Object[0]), 169, 10, 14737632);

      for(GuiButton var5 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
         if (var5.isMouseOver()) {
            var5.drawButtonForegroundLayer(var1 - this.guiLeft, var2 - this.guiTop);
            break;
         }
      }

      RenderHelper.enableGUIStandardItemLighting();
   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(beaconGuiTextures);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var4, var5, 0, 0, this.xSize, this.ySize);
      this.itemRender.zLevel = 100.0F;
      this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.emerald), var4 + 42, var5 + 109);
      this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.diamond), var4 + 42 + 22, var5 + 109);
      this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.gold_ingot), var4 + 42 + 44, var5 + 109);
      this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.iron_ingot), var4 + 42 + 66, var5 + 109);
      this.itemRender.zLevel = 0.0F;
   }

   static void V(GuiBeacon var0, String var1, int var2, int var3) {
      var0.drawCreativeTabHoveringText(var1, var2, var3);
   }

   static void P(GuiBeacon var0, String var1, int var2, int var3) {
      var0.drawCreativeTabHoveringText(var1, var2, var3);
   }

   static void q(GuiBeacon var0, String var1, int var2, int var3) {
      var0.drawCreativeTabHoveringText(var1, var2, var3);
   }
}
