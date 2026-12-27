package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render2DLastEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.MathUtil;
import exhibition.gui.screen.GuiView;
import exhibition.module.impl.render.ESP2D;
import java.awt.Color;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class HealthDisplay extends Module {
   public HealthDisplay(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {Render2DLastEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof Render2DLastEvent) {
            int var3 = !(mc.currentScreen instanceof GuiInventory) && !(mc.currentScreen instanceof GuiView) ? (mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer ? 100 : 0) : 75;
            Render2DLastEvent var4 = (Render2DLastEvent)var1;
            boolean var5 = GL11.glIsEnabled(2896);
            if (var5) {
               GL11.glDisable(2896);
            }

            ScaledResolution var6 = var4.getScaledResolution();
            int var7 = var6.getScaledWidth() / 2;
            int var8 = var6.getScaledHeight() / 2 + var3;
            String var10000 = String.valueOf(MathUtil.round((double)(mc.thePlayer.getHealth() / 2.0F), 1)).replace(".0", "");
            String var9 = var10000 + "§c❤";
            if (mc.thePlayer.getAbsorptionAmount() > 0.0F) {
               var9 = var9 + " §e" + String.valueOf(MathUtil.round((double)(mc.thePlayer.getAbsorptionAmount() / 2.0F), 1)).replace(".0", "") + "§6❤";
            }

            int var10 = mc.fontRendererObj.getStringWidthCached(var9);
            float var11 = mc.thePlayer.getHealth();
            Color var12 = Color.RED;
            if (var11 > 0.0F) {
               try {
                  float[] var13 = new float[]{0.0F, 0.5F, 1.0F};
                  Color[] var14 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
                  float var15 = Math.min(Math.max(var11 / mc.thePlayer.getMaxHealth(), 0.0F), 1.0F);
                  var12 = ESP2D.computeColor(var13, var14, var15).brighter();
               } catch (Exception var32) {
               }
            }

            mc.fontRendererObj.drawStringWithShadow(var9, (double)(-var10) / (double)2.0F + (double)var7, (double)(var8 + 25), var12.getRGB());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getTextureManager().bindTexture(GuiIngame.icons);
            int var33 = mc.ingameGUI.lastPlayerHealth;
            int var34 = MathHelper.ceilFloat(mc.thePlayer.getHealth());
            IAttributeInstance var35 = mc.thePlayer.getEntityAttribute(SharedMonsterAttributes.maxHealth);
            int var16 = var7 - 40;
            int var17 = var8 + 15;
            float var18 = (float)var35.getAttributeValue();
            float var19 = 0.0F;
            int var20 = MathHelper.ceilFloat((var18 + var19) / 2.0F / 10.0F);
            int var21 = Math.max(10 - (var20 - 2), 3);
            float var22 = var19;
            int var23 = -1;
            if (mc.thePlayer.isPotionActive(Potion.regeneration)) {
               var23 = mc.ingameGUI.updateCounter % MathHelper.ceilFloat(var18 + 5.0F);
            }

            for(int var24 = MathHelper.ceilFloat((var18 + var19) / 2.0F) - 1; var24 >= 0; --var24) {
               int var25 = 16;
               if (mc.thePlayer.isPotionActive(Potion.poison)) {
                  var25 += 36;
               } else if (mc.thePlayer.isPotionActive(Potion.wither)) {
                  var25 += 72;
               }

               byte var26 = 0;
               boolean var27 = mc.ingameGUI.healthUpdateCounter > (long)mc.ingameGUI.updateCounter && (mc.ingameGUI.healthUpdateCounter - (long)mc.ingameGUI.updateCounter) / 3L % 2L == 1L;
               if (var27) {
                  var26 = 1;
               }

               int var28 = MathHelper.ceilFloat((float)(var24 + 1) / 10.0F) - 1;
               int var29 = var16 + var24 % 10 * 8;
               int var30 = var17 - var28 * var21;
               if (var24 == var23) {
                  var30 -= 2;
               }

               byte var31 = 0;
               if (mc.thePlayer.worldObj.getWorldInfo().isHardcoreModeEnabled()) {
                  var31 = 5;
               }

               mc.ingameGUI.drawTexturedModalRect(var29, var30, 16 + var26 * 9, 9 * var31, 9, 9);
               if (var27) {
                  if (var24 * 2 + 1 < var33) {
                     mc.ingameGUI.drawTexturedModalRect(var29, var30, var25 + 54, 9 * var31, 9, 9);
                  }

                  if (var24 * 2 + 1 == var33) {
                     mc.ingameGUI.drawTexturedModalRect(var29, var30, var25 + 63, 9 * var31, 9, 9);
                  }
               }

               if (var22 <= 0.0F) {
                  if (var24 * 2 + 1 < var34) {
                     mc.ingameGUI.drawTexturedModalRect(var29, var30, var25 + 36, 9 * var31, 9, 9);
                  }

                  if (var24 * 2 + 1 == var34) {
                     mc.ingameGUI.drawTexturedModalRect(var29, var30, var25 + 45, 9 * var31, 9, 9);
                  }
               } else {
                  if (var22 == var19 && var19 % 2.0F == 1.0F) {
                     mc.ingameGUI.drawTexturedModalRect(var29, var30, var25 + 153, 9 * var31, 9, 9);
                  } else {
                     mc.ingameGUI.drawTexturedModalRect(var29, var30, var25 + 144, 9 * var31, 9, 9);
                  }

                  var22 -= 2.0F;
               }
            }

            if (var5) {
               GL11.glEnable(2896);
            }
         }

      }
   }
}
