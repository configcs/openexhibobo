package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnchantmentNameParts;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import org.lwjgl.util.glu.Project;

public class GuiEnchantment extends GuiContainer {
   public static final ResourceLocation ENCHANTMENT_TABLE_GUI_TEXTURE = new ResourceLocation("textures/gui/container/enchanting_table.png");
   public static final ResourceLocation ENCHANTMENT_TABLE_BOOK_TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");
   public static final ModelBook MODEL_BOOK = new ModelBook();
   public final InventoryPlayer playerInventory;
   public Random random = new Random();
   public ContainerEnchantment container;
   public int P0;
   public float P1;
   public float P4;
   public float Ps;
   public float y;
   public float P8;
   public float Pz;
   ItemStack PH;
   public final IWorldNameable PG;

   public GuiEnchantment(InventoryPlayer var1, World var2, IWorldNameable var3) {
      super(new ContainerEnchantment(var1, var2));
      this.playerInventory = var1;
      this.container = (ContainerEnchantment)this.inventorySlots;
      this.PG = var3;
   }

   public void drawGuiContainerForegroundLayer(int var1, int var2) {
      this.fontRendererObj.drawStringWithShadow(this.PG.getDisplayName().getUnformattedText(), 12.0F, 5.0F, 4210752);
      this.fontRendererObj.drawStringWithShadow(this.playerInventory.getDisplayName().getUnformattedText(), 8.0F, (float)(this.ySize - 96 + 2), 4210752);
   }

   public void updateScreen() {
      super.updateScreen();
      this.r();
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      int var5 = (this.width - this.xSize) / 2;
      int var6 = (this.height - this.ySize) / 2;

      for(int var7 = 0; var7 < 3; ++var7) {
         int var8 = var1 - (var5 + 60);
         int var9 = var2 - (var6 + 14 + 19 * var7);
         if (var8 >= 0 && var9 >= 0 && var8 < 108 && var9 < 19 && this.container.enchantItem(this.mc.thePlayer, var7)) {
            this.mc.playerController.sendEnchantPacket(this.container.windowId, var7);
         }
      }

   }

   public void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_GUI_TEXTURE);
      int var5 = (this.width - this.xSize) / 2;
      int var6 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(var5, var6, 0, 0, this.xSize, this.ySize);
      GlStateManager.pushMatrix();
      GlStateManager.matrixMode(5889);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      ScaledResolution var7 = new ScaledResolution(this.mc);
      GlStateManager.viewport((var7.getScaledWidth() - 320) / 2 * var7.getScaleFactor(), (var7.getScaledHeight() - 240) / 2 * var7.getScaleFactor(), 320 * var7.getScaleFactor(), 240 * var7.getScaleFactor());
      GlStateManager.translate(-0.34F, 0.23F, 0.0F);
      Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
      float var8 = 1.0F;
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.translate(0.0F, 3.3F, -16.0F);
      GlStateManager.scale(var8, var8, var8);
      float var9 = 5.0F;
      GlStateManager.scale(var9, var9, var9);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_BOOK_TEXTURE);
      GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
      float var10 = this.Pz + (this.P8 - this.Pz) * var1;
      GlStateManager.translate((1.0F - var10) * 0.2F, (1.0F - var10) * 0.1F, (1.0F - var10) * 0.25F);
      GlStateManager.rotate(-(1.0F - var10) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
      float var11 = this.P4 + (this.P1 - this.P4) * var1 + 0.25F;
      float var12 = this.P4 + (this.P1 - this.P4) * var1 + 0.75F;
      var11 = (var11 - (float)MathHelper.truncateDoubleToInt((double)var11)) * 1.6F - 0.3F;
      var12 = (var12 - (float)MathHelper.truncateDoubleToInt((double)var12)) * 1.6F - 0.3F;
      if (var11 < 0.0F) {
         var11 = 0.0F;
      }

      if (var12 < 0.0F) {
         var12 = 0.0F;
      }

      if (var11 > 1.0F) {
         var11 = 1.0F;
      }

      if (var12 > 1.0F) {
         var12 = 1.0F;
      }

      GlStateManager.enableRescaleNormal();
      MODEL_BOOK.render((Entity)null, 0.0F, var11, var12, var10, 0.0F, 0.0625F);
      GlStateManager.disableRescaleNormal();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.matrixMode(5889);
      GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      GlStateManager.popMatrix();
      GlStateManager.matrixMode(5888);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      EnchantmentNameParts.getInstance().reseedRandomGenerator((long)this.container.xpSeed);
      int var13 = this.container.getLapisAmount();

      for(int var14 = 0; var14 < 3; ++var14) {
         int var15 = var5 + 60;
         int var16 = var15 + 20;
         byte var17 = 86;
         String var18 = EnchantmentNameParts.getInstance().generateNewRandomName();
         this.zLevel = 0.0F;
         this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_GUI_TEXTURE);
         int var19 = this.container.enchantLevels[var14];
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (var19 == 0) {
            this.drawTexturedModalRect(var15, var6 + 14 + 19 * var14, 0, 185, 108, 19);
         } else {
            String var20 = "" + var19;
            FontRenderer var21 = this.mc.standardGalacticFontRenderer;
            int var22 = 6839882;
            if ((var13 < var14 + 1 || this.mc.thePlayer.experienceLevel < var19) && !this.mc.thePlayer.capabilities.isCreativeMode) {
               this.drawTexturedModalRect(var15, var6 + 14 + 19 * var14, 0, 185, 108, 19);
               this.drawTexturedModalRect(var15 + 1, var6 + 15 + 19 * var14, 16 * var14, 239, 16, 16);
               var21.drawSplitString(var18, var16, var6 + 16 + 19 * var14, var17, (var22 & 16711422) >> 1);
               var22 = 4226832;
            } else {
               int var23 = var2 - (var5 + 60);
               int var24 = var3 - (var6 + 14 + 19 * var14);
               if (var23 >= 0 && var24 >= 0 && var23 < 108 && var24 < 19) {
                  this.drawTexturedModalRect(var15, var6 + 14 + 19 * var14, 0, 204, 108, 19);
                  var22 = 16777088;
               } else {
                  this.drawTexturedModalRect(var15, var6 + 14 + 19 * var14, 0, 166, 108, 19);
               }

               this.drawTexturedModalRect(var15 + 1, var6 + 15 + 19 * var14, 16 * var14, 223, 16, 16);
               var21.drawSplitString(var18, var16, var6 + 16 + 19 * var14, var17, var22);
               var22 = 8453920;
            }

            var21 = this.mc.fontRendererObj;
            var21.drawStringWithShadow(var20, (double)((float)(var16 + 86 - var21.getStringWidthCached(var20))), (double)((float)(var6 + 16 + 19 * var14 + 7)), var22);
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      boolean var5 = this.mc.thePlayer.capabilities.isCreativeMode;
      int var6 = this.container.getLapisAmount();

      for(int var7 = 0; var7 < 3; ++var7) {
         int var8 = this.container.enchantLevels[var7];
         int var9 = this.container.enchantmentIds[var7];
         int var10 = var7 + 1;
         if (this.isPointInRegion(60, 14 + 19 * var7, 108, 17, var1, var2) && var8 > 0 && var9 >= 0) {
            ArrayList var11 = Lists.newArrayList();
            if (var9 >= 0 && Enchantment.getEnchantmentById(var9 & 255) != null) {
               String var12 = Enchantment.getEnchantmentById(var9 & 255).getTranslatedName((var9 & '\uff00') >> 8);
               String var10001 = EnumChatFormatting.WHITE.toString();
               var11.add(var10001 + EnumChatFormatting.ITALIC.toString() + I18n.format("container.enchant.clue", new Object[]{var12}));
            }

            if (!var5) {
               if (var9 >= 0) {
                  var11.add("");
               }

               if (this.mc.thePlayer.experienceLevel < var8) {
                  String var16 = EnumChatFormatting.RED.toString();
                  var11.add(var16 + "Level Requirement: " + this.container.enchantLevels[var7]);
               } else {
                  String var13 = "";
                  if (var10 == 1) {
                     var13 = I18n.format("container.enchant.lapis.one", new Object[0]);
                  } else {
                     var13 = I18n.format("container.enchant.lapis.many", new Object[]{var10});
                  }

                  if (var6 >= var10) {
                     String var17 = EnumChatFormatting.GRAY.toString();
                     var11.add(var17 + var13);
                  } else {
                     String var18 = EnumChatFormatting.RED.toString();
                     var11.add(var18 + var13);
                  }

                  if (var10 == 1) {
                     var13 = I18n.format("container.enchant.level.one", new Object[0]);
                  } else {
                     var13 = I18n.format("container.enchant.level.many", new Object[]{var10});
                  }

                  String var19 = EnumChatFormatting.GRAY.toString();
                  var11.add(var19 + var13);
               }
            }

            this.drawHoveringText(var11, var1, var2);
            break;
         }
      }

   }

   public void r() {
      ItemStack var2 = this.inventorySlots.getSlot(0).getStack();
      if (!ItemStack.areItemStacksEqual(var2, this.PH)) {
         this.PH = var2;

         do {
            this.Ps += (float)(this.random.nextInt(4) - this.random.nextInt(4));
         } while(!(this.P1 > this.Ps + 1.0F) && !(this.P1 < this.Ps - 1.0F));
      }

      ++this.P0;
      this.P4 = this.P1;
      this.Pz = this.P8;
      boolean var3 = false;

      for(int var4 = 0; var4 < 3; ++var4) {
         if (this.container.enchantLevels[var4] != 0) {
            var3 = true;
         }
      }

      if (var3) {
         this.P8 += 0.2F;
      } else {
         this.P8 -= 0.2F;
      }

      this.P8 = MathHelper.clamp_float(this.P8, 0.0F, 1.0F);
      float var6 = (this.Ps - this.P1) * 0.4F;
      float var5 = 0.2F;
      var6 = MathHelper.clamp_float(var6, -var5, var5);
      this.y += (var6 - this.y) * 0.9F;
      this.P1 += this.y;
   }
}
