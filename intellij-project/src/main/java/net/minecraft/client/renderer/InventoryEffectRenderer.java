package net.minecraft.client.renderer;

import java.util.Collection;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public abstract class InventoryEffectRenderer extends GuiContainer {
   public boolean hasActivePotionEffects;

   public InventoryEffectRenderer(Container var1) {
      super(var1);
   }

   public void initGui() {
      super.initGui();
      this.updateActivePotionEffects();
   }

   public void updateActivePotionEffects() {
      if (!this.mc.thePlayer.getActivePotionEffects().isEmpty()) {
         this.guiLeft = 160 + (this.width - this.xSize - 200) / 2;
         this.hasActivePotionEffects = true;
      } else {
         this.guiLeft = (this.width - this.xSize) / 2;
         this.hasActivePotionEffects = false;
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      if (this.hasActivePotionEffects) {
         this.drawActivePotionEffects();
      }

   }

   public void drawActivePotionEffects() {
      int var2 = this.guiLeft - 124;
      int var3 = this.guiTop;
      boolean var4 = true;
      Collection var5 = this.mc.thePlayer.getActivePotionEffects();
      if (!var5.isEmpty()) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableLighting();
         int var6 = 33;
         if (var5.size() > 5) {
            var6 = 132 / (var5.size() - 1);
         }

         for(PotionEffect var8 : client.util.DecompilerRuntime.<PotionEffect>asIterable(this.mc.thePlayer.getActivePotionEffects())) {
            Potion var9 = Potion.potionTypes[var8.getPotionID()];
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(inventoryBackground);
            this.drawTexturedModalRect(var2, var3, 0, 166, 140, 32);
            if (var9.hasStatusIcon()) {
               int var10 = var9.getStatusIconIndex();
               this.drawTexturedModalRect(var2 + 6, var3 + 7, 0 + var10 % 8 * 18, 198 + var10 / 8 * 18, 18, 18);
            }

            String var12 = I18n.format(var9.getName(), new Object[0]);
            if (var8.getAmplifier() == 1) {
               var12 = var12 + " " + I18n.format("enchantment.level.2", new Object[0]);
            } else if (var8.getAmplifier() == 2) {
               var12 = var12 + " " + I18n.format("enchantment.level.3", new Object[0]);
            } else if (var8.getAmplifier() == 3) {
               var12 = var12 + " " + I18n.format("enchantment.level.4", new Object[0]);
            }

            this.fontRendererObj.drawStringWithShadow(var12, (double)((float)(var2 + 10 + 18)), (double)((float)(var3 + 6)), 16777215);
            String var11 = Potion.getDurationString(var8);
            this.fontRendererObj.drawStringWithShadow(var11, (double)((float)(var2 + 10 + 18)), (double)((float)(var3 + 6 + 10)), 8355711);
            var3 += var6;
         }
      }

   }
}
