package exhibition.module.impl.hud;

import client.event.EntityRenderEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.gui.click.ClickGuiSettings;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.AimAssist;
import client.module.combat.KillAura;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.Render2DUtil;
import client.util.RenderUtil;
import client.util.RenderUtils;
import client.util.Setting;
import client.util.SmoothTransition;
import client.util.SmoothValue;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.render.ESP2D;
import exhibition.util.HypixelUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class TargetHUD extends Module {
   public boolean previewActive = false;
   public boolean dragging;
   public double dragMouseStartX;
   public double dragMouseStartY;
   public double dragWidgetStartX;
   public double dragWidgetStartY;
   public SmoothValue smoothValue = new SmoothValue((double)0.0F, (double)0.0F);
   double lastBarWidth = (double)0.0F;
   double lagBarWidth = (double)0.0F;
   public final SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public float fluxBarWidth = 0.0F;
   public float remixBarWidth = 0.0F;
   public EntityLivingBase entityLivingBase = null;
   public ModeSetting modeSetting = new ModeSetting("Style", "Exhibition", new String[]{"Exhibition", "Exhi Old", "Flux", "Flux Old", "Novoline", "Astolfo Old", "Remix"});
   public final Setting animations = new Setting("ANIMATIONS", true, "Fade the TargetHUD in and out smoothly.");

   public TargetHUD(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("MODE", new Setting("MODE", this.modeSetting, "Choose the style of TargetHUD to render."));
      this.registerSettings(new Setting[]{this.animations});
   }

   public EntityLivingBase getEntityLivingBase() {
      KillAura var1 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
      if (var1.isEnabled() && KillAura.getEntityLivingBase_2() != null) {
         return KillAura.getEntityLivingBase_2();
      } else {
         Module var2 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
         if (var2 != null && var2.isEnabled() && Aimbot.entityPlayer != null) {
            return Aimbot.entityPlayer;
         } else {
            AimAssist var3 = (AimAssist)((AimAssist)Client.getModuleManager().getObjectForClass(AimAssist.class)).getModule();
            if (var3 != null && var3.isEnabled() && var3.getEntity() != null && var3.canAim()) {
               return (EntityLivingBase)var3.getEntity();
            } else {
               return mc.currentScreen instanceof GuiChat ? mc.thePlayer : null;
            }
         }
      }
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class, EntityRenderEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof EntityRenderEvent && this.previewActive) {
         var1.setCancelled(true);
      }

      if (var1 instanceof RenderGuiEvent) {
         TTFFontRenderer var3 = Client.tTFFontRendererArray[2];
         RenderGuiEvent var4 = (RenderGuiEvent)var1;
         ScaledResolution var5 = var4.getScaledResolution();
         EntityLivingBase var6 = this.getEntityLivingBase();
         Setting var7 = ClickGuiSettings.thudwidth;
         Setting var8 = ClickGuiSettings.thudheight;
         boolean var9 = this.dragging && (Keyboard.isKeyDown(1) || mc.currentScreen == null);
         if (var9) {
            this.dragging = false;
            var7.setValue(this.dragWidgetStartX / (double)var5.getScaledWidth());
            var8.setValue(this.dragWidgetStartY / (double)var5.getScaledHeight());
         }

         boolean var10 = (Boolean)this.animations.getValue();
         if (var6 != null) {
            this.entityLivingBase = var6;
            if (var10) {
               this.smoothTransition.update(255.0F, 30);
            } else {
               this.smoothTransition.setAmount(255.0F);
            }
         } else if (var10) {
            this.smoothTransition.update(0.0F, 30);
         } else {
            this.smoothTransition.setAmount(0.0F);
         }

         if (this.smoothTransition.getNormalizedValue() <= 0.0F) {
            this.smoothValue.setVal((double)0.0F);
            this.smoothValue.setVal_2((double)0.0F);
            this.fluxBarWidth = 0.0F;
            this.remixBarWidth = 0.0F;
            this.entityLivingBase = null;
            return;
         }

         if (this.entityLivingBase == null) {
            return;
         }

         var6 = this.entityLivingBase;
         float var11 = this.smoothTransition.getNormalizedValue();
         double var12 = (double)var5.getScaledWidth() * ((Number)var7.getValue()).doubleValue();
         double var14 = (double)var5.getScaledHeight() * ((Number)var8.getValue()).doubleValue();
         if (!Mouse.isButtonDown(0)) {
            this.dragging = false;
         }

         int var16 = var5.getScaledWidth();
         int var17 = var5.getScaledHeight();
         int var18 = Mouse.getX() * var16 / mc.displayWidth;
         int var19 = var17 - Mouse.getY() * var17 / mc.displayHeight - 1;
         double var20 = (double)(40 + mc.fontRendererObj.getStringWidthCached(var6.getName()));
         double var22 = Math.max(var20, (double)120.0F);
         boolean var24 = mc.currentScreen instanceof GuiChat && (double)var18 >= var12 && (double)var18 <= var12 + var22 && (double)var19 >= var14 - (double)3.0F && (double)var19 <= var14 + (double)43.0F;
         double var25 = (double)var5.getScaleFactor() / Math.pow((double)var5.getScaleFactor(), (double)2.0F);
         if (var24 && !this.dragging && Mouse.isButtonDown(0)) {
            this.dragging = true;
            this.dragWidgetStartX = var12;
            this.dragWidgetStartY = var14;
            int var27 = Mouse.getX();
            int var28 = mc.displayHeight - Mouse.getY();
            this.dragMouseStartX = (double)var27 * var25;
            this.dragMouseStartY = (double)var28 * var25;
         }

         if (this.dragging) {
            int var74 = Mouse.getX();
            int var81 = mc.displayHeight - Mouse.getY();
            double var29 = (double)var74 * var25 - this.dragMouseStartX;
            double var31 = (double)var81 * var25 - this.dragMouseStartY;
            var7.setValue((this.dragWidgetStartX + var29) / (double)var5.getScaledWidth());
            var8.setValue((this.dragWidgetStartY + var31) / (double)var5.getScaledHeight());
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Remix")) {
            if (!(var6 instanceof EntityPlayer)) {
               return;
            }

            EntityPlayer var80 = (EntityPlayer)var6;
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var12, (float)var14, 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            RenderUtil.drawRectImmediate((double)2.0F, (double)-6.0F, (double)156.0F, (double)47.0F, applyAlpha(ColorUtil.toArgb(25, 25, 25), var11));
            RenderUtil.drawRectImmediate((double)4.0F, (double)-4.0F, (double)154.0F, (double)45.0F, applyAlpha(ColorUtil.toArgb(45, 45, 45), var11));
            mc.fontRendererObj.drawStringWithShadow(var80.getName(), (double)46.0F, (double)0.3F, applyAlpha(-1, var11));
            float var85 = Float.isNaN(var80.getHealth()) ? 20.0F : var80.getHealth();
            float var93 = !Float.isNaN(var80.getMaxHealth()) && !(var80.getMaxHealth() <= 0.0F) ? var80.getMaxHealth() : 20.0F;
            var85 = MathHelper.clamp_float(var85, 0.0F, var93);
            float var96 = MathHelper.clamp_float(var85 / var93, 0.0F, 1.0F);
            float[] var103 = new float[]{0.0F, 0.5F, 1.0F};
            Color[] var109 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
            Color var114 = ESP2D.computeColor(var103, var109, var96).brighter();
            int[] var119 = new int[]{45, 67, 89, 111};

            for(int var145 : var119) {
               RenderUtil.drawRectImmediate((double)var145, (double)11.0F, (double)(var145 + 20), (double)31.0F, applyAlpha(ColorUtil.toArgb(25, 25, 25), var11));
               RenderUtil.drawRectImmediate((double)(var145 + 1), (double)12.0F, (double)(var145 + 19), (double)30.0F, applyAlpha(ColorUtil.toArgb(95, 95, 95), var11));
            }

            NetworkPlayerInfo var125 = mc.getNetHandler().getPlayerInfo(var80.getUniqueID());
            String var189 = String.valueOf(var125 == null ? "0" : var125.N());
            String var132 = var189 + "ms";
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.6, 0.6, 0.6);
            mc.fontRendererObj.drawStringWithShadow(var132, (double)((154.0F - (float)mc.fontRendererObj.getStringWidthCached(var132) * 0.6F) / 0.6F), (double)0.5F, applyAlpha(Color.WHITE.getRGB(), var11));
            GlStateManager.popMatrix();
            float var138 = 6.5F;
            float var146 = 151.0F;
            float var151 = 37.3F;
            float var157 = 43.0F;
            float var162 = var146 - var138;
            float var166 = var162 * var96;
            RenderUtil.drawRectImmediate((double)var138, (double)var151, (double)var146, (double)var157, applyAlpha(ColorUtil.toArgb(60, 0, 0, 200), var11));
            if (this.remixBarWidth <= 0.0F) {
               this.remixBarWidth = var166;
            }

            if (var6.hurtTime <= 6) {
               this.remixBarWidth += (var166 - this.remixBarWidth) * 0.08F;
            }

            this.remixBarWidth = MathHelper.clamp_float(this.remixBarWidth, 0.0F, var162);
            if (this.remixBarWidth > var166) {
               RenderUtil.drawRectImmediate((double)var138, (double)var151, (double)(var138 + this.remixBarWidth), (double)var157, applyAlpha(var114.darker().getRGB(), var11));
            }

            if (var166 > 0.0F) {
               RenderUtil.drawRectImmediate((double)var138, (double)var151, (double)(var138 + var166), (double)var157, applyAlpha(var114.getRGB(), var11));
            }

            float var168 = MathHelper.clamp_float((float)var80.getTotalArmorValue() / 20.0F, 0.0F, 1.0F);
            float var170 = 45.5F;
            float var45 = 150.5F;
            float var171 = 32.3F;
            float var47 = 35.0F;
            RenderUtil.drawRectImmediate((double)var170, (double)var171, (double)var45, (double)var47, applyAlpha(ColorUtil.toArgb(0, 0, 100, 180), var11));
            if (var168 > 0.0F) {
               RenderUtil.drawRectImmediate((double)var170, (double)var171, (double)(var170 + (var45 - var170) * var168), (double)var47, applyAlpha(ColorUtil.toArgb(0, 45, 255, 255), var11));
            }

            RenderUtil.drawRectImmediate((double)6.0F, (double)-2.0F, (double)43.0F, (double)35.0F, applyAlpha(ColorUtil.toArgb(205, 205, 205, 255), var11));
            if (var6 instanceof AbstractClientPlayer) {
               GlStateManager.color(1.0F, 1.0F, 1.0F, var11);
               this.renderPlayerFace(var6, 7.0F, -1.0F, 35, 35, true);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, var11);
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GL11.glPushMatrix();
            GlStateManager.scale(1.1, 1.1, 1.1);
            this.renderHelmet(var80, 42, 11);
            this.renderChestplate(var80, 62, 11);
            this.renderLeggings(var80, 82, 11);
            this.renderBoots(var80, 102, 11);
            GL11.glPopMatrix();
            GlStateManager.disableAlpha();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            return;
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Exhibition")) {
            double var87 = (double)40.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(var12, var14, (double)0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            RenderUtil.drawBorderedRect((double)-2.5F, (double)-2.5F, var22 + (double)2.5F, var87 + (double)2.5F, (double)0.5F, applyAlpha(ColorUtil.grayscale(60), var11), applyAlpha(ColorUtil.grayscale(10), var11));
            RenderUtil.drawBorderedRect((double)-1.5F, (double)-1.5F, var22 + (double)1.5F, var87 + (double)1.5F, (double)1.5F, applyAlpha(ColorUtil.grayscale(60), var11), applyAlpha(ColorUtil.grayscale(40), var11));
            RenderUtil.drawBorderedRect((double)0.0F, (double)0.0F, var22, var87, (double)0.5F, applyAlpha(ColorUtil.grayscale(22), var11), applyAlpha(ColorUtil.grayscale(60), var11));
            RenderUtil.drawBorderedRect((double)2.0F, (double)2.0F, (double)38.0F, (double)38.0F, (double)0.5F, applyAlpha(ColorUtil.grayscale(0, 0), var11), applyAlpha(ColorUtil.grayscale(10), var11));
            RenderUtil.drawBorderedRect((double)2.5F, (double)2.5F, (double)37.5F, (double)37.5F, (double)0.5F, applyAlpha(ColorUtil.grayscale(17), var11), applyAlpha(ColorUtil.grayscale(48), var11));
            GlStateManager.pushMatrix();
            ScaledResolution var97 = var4.getScaledResolution();
            int var32 = var97.getScaleFactor();
            GL11.glScissor((int)((var12 + (double)3.0F) * (double)var32), (int)(((double)var97.getScaledHeight() - (var14 + (double)37.0F)) * (double)var32), 34 * var32, 34 * var32);
            GL11.glEnable(3089);
            this.previewActive = true;
            this.processEntityLivingBase(var6);
            this.previewActive = false;
            GL11.glDisable(3089);
            GlStateManager.popMatrix();
            GlStateManager.translate(2.0F, 0.0F, 0.0F);
            Client.tTFFontRendererArray[1].drawStringWithShadow(var6.getName(), (double)37.0F, (double)3.0F, applyAlpha(-1, var11));
            float var37 = var6.getHealth();
            float[] var38 = new float[]{0.0F, 0.5F, 1.0F};
            Color[] var39 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
            float var40 = var6.getAbsorptionAmount();
            float var41 = var37 / (var6.getMaxHealth() + var40);
            float var42 = var37 / var6.getMaxHealth();
            Color var43 = var37 >= 0.0F ? ESP2D.computeColor(var38, var39, var42).brighter() : Color.RED;
            double var44 = (double)Math.min(mc.fontRendererObj.getStringWidthCached(var6.getName()), 60);
            var44 = MathUtil.roundToMultiple(var44, (double)10.0F);
            if (var44 < (double)60.0F) {
               var44 = (double)60.0F;
            }

            double var46 = var44 * (double)var41;
            RenderUtil.drawBorderedRect((double)37.0F, (double)12.0F, (double)39.0F + var44, (double)16.0F, (double)0.5F, applyAlpha(ColorUtil.grayscale(0, 0), var11), applyAlpha(ColorUtil.grayscale(0), var11));
            RenderUtil.drawRectImmediate((double)38.0F + var46 + (double)0.5F, (double)12.5F, (double)38.0F + var44 + (double)0.5F, (double)15.5F, applyAlpha(ColorUtil.withAlpha(var43.getRGB(), 35), var11));
            RenderUtil.drawRectImmediate((double)37.5F, (double)12.5F, (double)38.0F + var46 + (double)0.5F, (double)15.5F, applyAlpha(var43.getRGB(), var11));
            if (var40 > 0.0F) {
               double var48 = var44 * (double)(var40 / (var6.getMaxHealth() + var40));
               RenderUtil.drawRectImmediate((double)38.0F + var46 + (double)0.5F, (double)12.5F, (double)38.0F + var46 + (double)0.5F + var48, (double)15.5F, applyAlpha(-2130728448, var11));
            }

            for(int var172 = 1; var172 < 10; ++var172) {
               double var49 = var44 / (double)10.0F * (double)var172;
               RenderUtil.drawRectImmediate((double)38.0F + var49, (double)12.0F, (double)38.0F + var49 + (double)0.5F, (double)16.0F, applyAlpha(ColorUtil.grayscale(0), var11));
            }

            String var173 = "HP: " + (int)var37 + " | Dist: " + (int)mc.thePlayer.getDistanceToEntity(var6);
            var3.drawStringWithShadow(var173, (double)37.0F, (double)18.0F, applyAlpha(-1, var11));
            if (var6 instanceof EntityPlayer) {
               EntityPlayer var174 = (EntityPlayer)var6;
               GL11.glPushMatrix();
               ArrayList var50 = new ArrayList();
               int var51 = 20;

               for(int var52 = 3; var52 >= 0; --var52) {
                  ItemStack var53 = var174.inventory.armorInventory[var52];
                  if (var53 != null) {
                     var50.add(var53);
                  }
               }

               byte var175 = 23;
               if (var174.getCurrentEquippedItem() != null) {
                  var50.add(var174.getCurrentEquippedItem());
               }

               RenderHelper.enableGUIStandardItemLighting();

               for(ItemStack var54 : client.util.DecompilerRuntime.<ItemStack>asIterable(var50)) {
                  if (mc.theWorld != null) {
                     var51 += 16;
                  }

                  GlStateManager.pushMatrix();
                  GlStateManager.disableAlpha();
                  GlStateManager.clear(256);
                  mc.getRenderItem().zLevel = -150.0F;
                  mc.getRenderItem().renderItemAndEffectIntoGUI(var54, var51, var175);
                  mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var54, var51, var175);
                  mc.getRenderItem().zLevel = 0.0F;
                  int var55 = var175;
                  if (var54.getItem() instanceof ItemSword) {
                     int var56 = EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var54);
                     int var57 = EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var54);
                     int var58 = EnchantmentHelper.getEnchantmentLevel(Enchantment.H.effectId, var54);
                     int var59 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var54);
                     if (var56 > 0) {
                        ArmorStatus.renderEnchantmentText("S" + ArmorStatus.getEnchantmentColor(var56) + var56, var51, var175);
                        var55 = (int)((float)var175 + 4.5F);
                     }

                     if (var57 > 0) {
                        ArmorStatus.renderEnchantmentText("F" + ArmorStatus.getEnchantmentColor(var57) + var57, var51, var55);
                        var55 = (int)((float)var55 + 4.5F);
                     }

                     if (var58 > 0) {
                        ArmorStatus.renderEnchantmentText("K" + ArmorStatus.getEnchantmentColor(var58) + var58, var51, var55);
                        var55 = (int)((float)var55 + 4.5F);
                     }

                     if (var59 > 0) {
                        ArmorStatus.renderEnchantmentText("U" + ArmorStatus.getEnchantmentColor(var59) + var59, var51, var55);
                     }
                  } else if (var54.getItem() instanceof ItemArmor) {
                     int var177 = EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var54);
                     int var180 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var54);
                     int var183 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var54);
                     if (var177 > 0) {
                        ArmorStatus.renderEnchantmentText("P" + ArmorStatus.getEnchantmentColor(var177) + var177, var51, var175);
                        var55 = (int)((float)var175 + 4.5F);
                     }

                     if (var180 > 0) {
                        ArmorStatus.renderEnchantmentText("T" + ArmorStatus.getEnchantmentColor(var180) + var180, var51, var55);
                        var55 = (int)((float)var55 + 4.5F);
                     }

                     if (var183 > 0) {
                        ArmorStatus.renderEnchantmentText("U" + ArmorStatus.getEnchantmentColor(var183) + var183, var51, var55);
                     }
                  } else if (var54.getItem() instanceof ItemBow) {
                     int var178 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var54);
                     int var181 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var54);
                     int var184 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var54);
                     if (var178 > 0) {
                        String var70 = ArmorStatus.getEnchantmentColor(var178);
                        ArmorStatus.renderEnchantmentText("Pow" + var70 + var178, var51, var175);
                        var55 = (int)((float)var175 + 4.5F);
                     }

                     if (var181 > 0) {
                        String var72 = ArmorStatus.getEnchantmentColor(var181);
                        ArmorStatus.renderEnchantmentText("Pun" + var72 + var181, var51, var55);
                        var55 = (int)((float)var55 + 4.5F);
                     }

                     if (var184 > 0) {
                        ArmorStatus.renderEnchantmentText("F" + ArmorStatus.getEnchantmentColor(var184) + var184, var51, var55);
                     }
                  } else if (var54.getRarity() == EnumRarity.EPIC) {
                     ArmorStatus.renderEnchantmentText("§e§lGod", var51, var175);
                  }

                  boolean var179 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT");
                  if (var179 && HypixelUtil.isItemStack(var54)) {
                     List var182 = HypixelUtil.getListForItemStack(var54);
                     ArrayList var185 = new ArrayList();
                     int var186 = 0;

                     for(String var61 : client.util.DecompilerRuntime.<String>asIterable(var182)) {
                        boolean var62 = var61.contains("Mind Assault") || var61.contains("Retro") || var61.contains("Stun") || var61.contains("Funky") || var61.contains("Protection III") || var61.contains("Wrath I") || var61.contains("Duelist I") || var61.contains("Bruiser") || var61.contains("David") || var61.contains("Somber") || var61.contains("Billionaire I") || var61.contains("Hemorrhage") || var61.contains("Mirror") || var61.contains("Evil Within") || var61.contains("Venom") || var61.contains("Gamble") || var61.contains("Crush") || var61.contains("Solitude") || var61.contains("Peroxide") || var61.contains("Diamond Allergy") || var61.contains("Hunt the Hunter") || var61.contains("Regularity");
                        int var63 = 1;
                        if (var61.length() > 1) {
                           StringBuilder var64 = new StringBuilder();

                           for(String var68 : StringUtils.j(var61).replace("§f§7§9", "").replace("“", "").replace("”", "").replace("\"", "").replace("(", "").split(" ")) {
                              if (!var68.contains("RARE") && !var68.isEmpty()) {
                                 if (!var68.startsWith("II")) {
                                    var64.append(var68.charAt(0));
                                 } else {
                                    var63 += var68.equals("II") ? 1 : 2;
                                 }
                              }
                           }

                           if (!var64.toString().isEmpty()) {
                              var185.add((var62 ? "§c§l" : "§e§l") + String.valueOf(var64) + ArmorStatus.getEnchantmentColor(var63) + "§l" + var63);
                           }
                        }
                     }

                     var185.sort(Comparator.comparingInt(String::length));

                     for(String var188 : client.util.DecompilerRuntime.<String>asIterable(var185)) {
                        GlStateManager.pushMatrix();
                        GlStateManager.disableDepth();
                        Client.tTFFontRenderer_9.drawStringWithOutline(var188, (double)var51, (double)(var55 + var186), -1, ColorUtil.grayscale(0, 255));
                        GlStateManager.enableDepth();
                        GlStateManager.popMatrix();
                        var186 += 5;
                     }
                  }

                  GlStateManager.disableBlend();
                  GlStateManager.disableLighting();
                  GlStateManager.enableAlpha();
                  GlStateManager.popMatrix();
               }

               RenderHelper.disableStandardItemLighting();
               GL11.glPopMatrix();
            }

            GlStateManager.popMatrix();
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Flux")) {
            String var75 = "";
            String var82 = var6.getName();
            double var10000 = (double)Math.round(var6.getHealth() * 10.0F) / (double)10.0F;
            String var88 = var10000 + " hp";
            float var30 = Math.max(75.0F, Client.customFontRenderer_8.getStringWidth(var75 + var82) + 30.0F);
            float var98 = 28.0F + var30;
            float var104 = 28.0F;
            boolean var33 = Float.isNaN(var6.getHealth());
            float var34 = var33 ? 20.0F : var6.getHealth();
            float var35 = var33 ? 20.0F : var6.getMaxHealth();
            float var36 = MathHelper.clamp_float(var34 / var35, 0.0F, 1.0F);
            GL11.glPushMatrix();
            GlStateManager.translate((float)var12, (float)var14, 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            Render2DUtil.drawRoundedRect(0.0F, 0.0F, var98, var104, 2.0F, RenderUtil.applyAlpha(-16777216, 0.6F * var11), 1.0F, RenderUtil.applyAlpha(-16777216, 0.5F * var11));
            Client.customFontRenderer_9.drawString(var75 + var82, 30.0F, 3.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            Client.customFontRenderer_4.drawString(var88, var98 - Client.customFontRenderer_4.getStringWidth(var88) - 4.0F, 4.0F, applyAlpha(-3355444, var11));
            int var133 = (int)(var36 * 120.0F);
            Color var139 = Color.getHSBColor((float)var133 / 360.0F, 0.7F, 1.0F);
            float var147 = 37.0F;
            float var152 = var98 - 4.0F;
            float var158 = var152 - var147;
            float var163 = var147 + var158 * var36;
            RenderUtils.drawRect(var147, 14.5F, var152, 17.5F, RenderUtil.applyAlpha(Color.BLACK.getRGB(), 0.35F * var11));
            if (this.fluxBarWidth <= 0.0F) {
               this.fluxBarWidth = var163;
            }

            if (var6.hurtTime <= 6) {
               this.fluxBarWidth += (var163 - this.fluxBarWidth) * 0.1F;
            }

            RenderUtils.drawRect(var147, 14.5F, this.fluxBarWidth, 17.5F, applyAlpha(var139.darker().getRGB(), var11));
            RenderUtils.drawRect(var147, 14.5F, var163, 17.5F, applyAlpha(var139.getRGB(), var11));
            Client.customFontRenderer_7.drawString("s", 30.0F, 13.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            Client.customFontRenderer_7.drawString("r", 30.0F, 20.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            float var167 = var147 + var158 * ((float)var6.getTotalArmorValue() / 20.0F);
            RenderUtils.drawRect(var147, 21.5F, var152, 24.5F, RenderUtil.applyAlpha(Color.BLACK.getRGB(), 0.35F * var11));
            RenderUtils.drawRect(var147, 21.5F, var167, 24.5F, applyAlpha(-12417291, var11));
            GlStateManager.resetColor();
            this.renderPlayerFace(var6, 2.0F, 1.95F, 24, 24, true);
            GL11.glPopMatrix();
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Flux Old")) {
            String var76 = var6.getName();
            String var83 = "Health: " + (double)Math.round(var6.getHealth() * 10.0F) / (double)10.0F;
            float var89 = Client.customFontRenderer_8.getStringWidth(var76) + 4.0F;
            float var94 = Client.customFontRenderer_6.getStringWidth(var83) + 4.0F;
            float var99 = Math.max(var89, var94);
            float var105 = 26.0F + var99;
            float var110 = 40.0F;
            GL11.glPushMatrix();
            GlStateManager.translate((float)var12, (float)var14, 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            Render2DUtil.drawRoundedRect(0.0F, 0.0F, var105, var110, 2.0F, RenderUtils.applyAlpha(-14539477, 0.85F * var11), 1.0F, RenderUtils.applyAlpha(ColorUtil.getIntForColor(Color.BLACK), 0.0F));
            Client.customFontRenderer_8.drawString(var76, 26.0F, 2.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            Client.customFontRenderer_6.drawString(var83, 26.0F, 14.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            float var115 = var6.getHealth();
            float var120 = var6.getMaxHealth();
            float var126 = MathUtil.clamp(var115 / var120, 0.0F, 1.0F);
            float var134 = (16.5F + var99 - 2.0F) / 100.0F * var126 * 100.0F;
            if (this.smoothValue.getPrimaryValue() <= 0.0F) {
               this.smoothValue.setVal((double)var134);
            }

            if (this.smoothValue.getPrimaryValue() > 25.5F + var99 - 2.0F) {
               this.smoothValue.setVal((double)var134);
            }

            if (var6.hurtTime <= 6) {
               this.smoothValue.transitionTo((double)var134, (double)var134, 0.1F);
            }

            RenderUtils.drawRect(10.0F, 27.5F, 25.5F + var99 - 2.0F, 29.5F, RenderUtils.applyAlpha(ColorUtil.getIntForColor(Color.BLACK), 0.35F * var11));
            if (var134 > 0.0F) {
               float var140 = Math.max(10.0F + this.smoothValue.getPrimaryValue() - 1.0F, 10.0F);
               float var148 = Math.max(10.0F + var134 - 1.0F, 10.0F);
               RenderUtils.drawRect(10.0F, 27.5F, var140, 29.5F, RenderUtils.applyAlpha(applyAlpha(-84409, var11), 0.95F));
               RenderUtils.drawRect(10.0F, 27.5F, var148, 29.5F, RenderUtils.applyAlpha(applyAlpha(-16723585, var11), 0.95F));
            }

            Client.customFontRenderer_7.drawString("s", 2.5F, 26.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            Client.customFontRenderer_7.drawString("r", 2.5F, 33.0F, applyAlpha(ColorUtil.getIntForColor(Color.WHITE), var11));
            float var141 = Math.max(10.0F + (16.5F + var99 - 2.0F) / 100.0F * (float)(var6.getTotalArmorValue() * 5) - 1.0F, 10.0F);
            RenderUtils.drawRect(10.0F, 34.5F, 25.5F + var99 - 2.0F, 36.5F, RenderUtils.applyAlpha(ColorUtil.getIntForColor(Color.BLACK), 0.35F * var11));
            RenderUtils.drawRect(10.0F, 34.5F, var141, 36.5F, applyAlpha(-12417291, var11));
            GlStateManager.resetColor();
            this.renderPlayerFace(var6, 2.0F, 2.0F, 22, 22, true);
            GL11.glPopMatrix();
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Novoline")) {
            Minecraft var77 = Minecraft.getMinecraft();
            boolean var84 = Float.isNaN(var6.getHealth());
            float var90 = var84 ? 20.0F : var6.getHealth();
            float var95 = var84 ? 20.0F : var6.getMaxHealth();
            FontRenderer var100 = var77.fontRendererObj;
            FontRenderer var106 = var77.fontRendererObj;
            float var111 = (float)(35 + var100.getStringWidthCached(var6.getName()) + 40);
            if (var90 > var95) {
               var90 *= var95 / var90;
            }

            float var116 = 100.0F / var95;
            float var121 = var90 * var116;
            float var127 = (var111 - 50.0F) / 100.0F;
            if ((double)var121 < this.lastBarWidth) {
               this.lagBarWidth = this.lastBarWidth - (double)var121;
            }

            this.lastBarWidth = (double)var121;
            if (this.lagBarWidth > (double)0.0F) {
               this.lagBarWidth += ((double)0.0F - this.lagBarWidth) * (double)0.05F;
            }

            this.lagBarWidth = MathHelper.clampDouble(this.lagBarWidth, (double)0.0F, (double)(100.0F - var121));
            GL11.glPushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            RenderUtils.drawBorderedRect(var12, var14 - (double)1.5F, var12 + (double)var111 - (double)6.0F, var14 + (double)37.5F, 1.0F, applyAlpha((new Color(0, 0, 0, 50)).getRGB(), var11), applyAlpha((new Color(29, 29, 29, 130)).getRGB(), var11));
            Gui.H((float)((int)(var12 + (double)1.0F)), (float)((int)var14), (float)((int)(var12 + (double)var111 - (double)7.0F)), (float)((int)(var14 + (double)36.0F)), applyAlpha((new Color(40, 40, 40, 130)).getRGB(), var11));
            ColorRGBA var135 = ColorPalette.colorRGBA_7;
            Gui.H((float)((int)(var12 + (double)40.0F)), (float)((int)(var14 + (double)16.5F)), (float)((int)(var12 + (double)40.0F + (double)(100.0F * var127))), (float)((int)(var14 + 27.3)), applyAlpha((new Color(0, 0, 0, 50)).getRGB(), var11));
            Gui.H((float)((int)(var12 + (double)40.0F)), (float)((int)(var14 + (double)16.5F)), (float)((int)(var12 + (double)40.0F + (double)(var121 * var127))), (float)((int)(var14 + 27.3)), applyAlpha(var135.toArgb(), var11));
            if (this.lagBarWidth > (double)0.0F) {
               Gui.H((float)((int)(var12 + (double)40.0F + (double)(var121 * var127))), (float)((int)(var14 + (double)16.5F)), (float)((int)(var12 + (double)40.0F + (double)(var121 * var127) + this.lagBarWidth * (double)var127)), (float)((int)(var14 + 27.3)), applyAlpha((new Color(var135.toArgb())).darker().getRGB(), var11));
            }

            Object[] var10001 = new Object[]{var121};
            String var142 = String.format("%.1f", var10001) + "%";
            var106.drawStringWithShadow(var142, var12 + (double)40.0F + (double)(50.0F * var127) - (double)var106.getStringWidthCached(var142) / (double)2.0F, var14 + (double)18.0F, applyAlpha(-1, var11));
            var106.drawStringWithShadow(var6.getName(), var12 + (double)40.0F, var14 + (double)4.0F, applyAlpha(-1, var11));
            if (var6 instanceof AbstractClientPlayer) {
               GL11.glPushMatrix();
               GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
               var77.getTextureManager().bindTexture(((AbstractClientPlayer)var6).getLocationSkin());
               boolean var149 = true;
               boolean var153 = true;
               GL11.glScaled(4.4, 4.4, 4.4);
               Gui.O((float)((var12 + (double)1.5F) / 4.4), (float)((var14 + 0.2) / 4.4), 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
               GL11.glPopMatrix();
               GlStateManager.bindTexture(0);
            }

            GlStateManager.resetColor();
            GL11.glPopMatrix();
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Exhi Old")) {
            double var78 = (double)125.0F;
            double var91 = (double)36.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(var12, var14, (double)0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, var78, var91, applyAlpha(ColorUtil.grayscale(0, 150), var11));
            mc.fontRendererObj.drawStringWithShadow(var6.getName(), (double)38.0F, (double)2.0F, applyAlpha(-1, var11));
            float var101 = var6.getHealth();
            float[] var107 = new float[]{0.0F, 0.5F, 1.0F};
            Color[] var112 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
            float var117 = var101 / var6.getMaxHealth();
            Color var122 = var101 >= 0.0F ? ESP2D.computeColor(var107, var112, var117).brighter() : Color.RED;
            double var128 = (double)mc.fontRendererObj.getStringWidthCached(var6.getName());
            var128 = MathUtil.roundToMultiple(var128, (double)10.0F);
            if (var128 < (double)50.0F) {
               var128 = (double)50.0F;
            }

            double var143 = var128 * (double)var117;
            RenderUtil.drawRectImmediate((double)37.5F, (double)11.5F, (double)38.0F + var143 + (double)0.5F, (double)14.5F, applyAlpha(var122.getRGB(), var11));
            RenderUtil.drawBorderedRect((double)37.0F, (double)11.0F, (double)39.0F + var128, (double)15.0F, (double)0.5F, applyAlpha(ColorUtil.grayscale(0, 0), var11), applyAlpha(ColorUtil.grayscale(0), var11));

            for(int var154 = 1; var154 < 10; ++var154) {
               double var159 = var128 / (double)10.0F * (double)var154;
               RenderUtil.drawRectImmediate((double)38.0F + var159, (double)11.0F, (double)38.0F + var159 + (double)0.5F, (double)15.0F, applyAlpha(ColorUtil.grayscale(0), var11));
            }

            GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
            String var155 = "HP: " + (int)var101 + " | Dist: " + (int)mc.thePlayer.getDistanceToEntity(var6);
            String var160 = String.format("G: %s CV: %s", var6.onGround, var6.isCollidedVertically);
            String var164 = String.format("TOG: %s HURT: %s TE: %s", var6 instanceof EntityPlayer ? ((EntityPlayer)var6).ticksOnGround : 0, var6.hurtTime, var6.ticksExisted);
            mc.fontRendererObj.drawStringWithShadow(var155, (double)76.0F, (double)35.0F, applyAlpha(-1, var11));
            mc.fontRendererObj.drawStringWithShadow(var160, (double)76.0F, (double)47.0F, applyAlpha(-1, var11));
            mc.fontRendererObj.drawStringWithShadow(var164, (double)76.0F, (double)59.0F, applyAlpha(-1, var11));
            GlStateManager.scale(2.0F, 2.0F, 2.0F);
            RendererLivingEntity.Q = true;
            this.renderEntityModel(18, 33, 16, -50.0F, 17.0F, var6);
            RendererLivingEntity.Q = false;
            GlStateManager.popMatrix();
         }

         if (this.modeSetting.getText_2().equalsIgnoreCase("Astolfo Old")) {
            double var79 = (double)164.0F;
            double var92 = (double)60.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(var12, var14, (double)0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11);
            RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, var79, var92, applyAlpha(ColorUtil.grayscale(0, 160), var11));
            GlStateManager.color(1.0F, 1.0F, 1.0F, var11);
            float var102 = 1.2F;
            GlStateManager.scale(var102, var102, 1.0F);
            mc.fontRendererObj.drawStringWithShadow(var6.getName(), (double)(31.5F / var102), (double)(6.0F / var102), applyAlpha(-1, var11));
            GlStateManager.scale(1.0F / var102, 1.0F / var102, 1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, var11);
            float var108 = var6.getHealth();
            float[] var113 = new float[]{0.0F, 0.5F, 1.0F};
            Color[] var118 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
            float var123 = var108 / var6.getMaxHealth();
            Color var130 = var108 >= 0.0F ? ESP2D.computeColor(var113, var118, var123).brighter() : Color.RED;
            float var136 = var6.getMaxHealth();
            float var144 = MathHelper.clamp_float(var108 / var136, 0.0F, 1.0F);
            float var150 = 125.0F;
            float var156 = var150 * var144;
            RenderUtil.drawRectImmediate((double)30.5F, (double)19.5F, (double)32.5F + (double)var156, (double)32.5F, applyAlpha(var130.getRGB(), var11));
            GlStateManager.color(1.0F, 1.0F, 1.0F, var11);
            float var161 = 1.3F;
            String var165 = "" + (int)var108;
            GlStateManager.scale(var161, var161, 1.0F);
            mc.fontRendererObj.drawStringWithShadow(var165, (double)(88.0F / var161), (double)(20.0F / var161), applyAlpha(var130.getRGB(), var11));
            GlStateManager.scale(1.0F / var161, 1.0F / var161, 1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, var11);
            this.previewActive = true;
            this.renderEntityModel(18, 56, 28, -50.0F, 17.0F, var6);
            this.previewActive = false;
            GlStateManager.popMatrix();
         }
      }

   }

   public void renderHelmet(EntityPlayer var1, int var2, int var3) {
      ItemStack var4 = var1.getCurrentArmor(3);
      if (var4 != null) {
         GL11.glPushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         GlStateManager.pushMatrix();
         GlStateManager.disableAlpha();
         GlStateManager.clear(256);
         GlStateManager.enableBlend();
         mc.getRenderItem().renderItemIntoGUI(var4, var2, var3);
         mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var4, var2, var3);
         GlStateManager.disableBlend();
         GlStateManager.disableDepth();
         GlStateManager.disableLighting();
         GlStateManager.enableDepth();
         GlStateManager.enableAlpha();
         GlStateManager.popMatrix();
         GL11.glPopMatrix();
      }
   }

   public void renderChestplate(EntityPlayer var1, int var2, int var3) {
      ItemStack var4 = var1.getCurrentArmor(2);
      if (var4 != null) {
         GL11.glPushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         GlStateManager.pushMatrix();
         GlStateManager.disableAlpha();
         GlStateManager.clear(256);
         GlStateManager.enableBlend();
         mc.getRenderItem().renderItemIntoGUI(var4, var2, var3);
         mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var4, var2, var3);
         GlStateManager.disableBlend();
         GlStateManager.disableDepth();
         GlStateManager.disableLighting();
         GlStateManager.enableDepth();
         GlStateManager.enableAlpha();
         GlStateManager.popMatrix();
         GL11.glPopMatrix();
      }
   }

   public void renderLeggings(EntityPlayer var1, int var2, int var3) {
      ItemStack var4 = var1.getCurrentArmor(1);
      if (var4 != null) {
         GL11.glPushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         GlStateManager.pushMatrix();
         GlStateManager.disableAlpha();
         GlStateManager.clear(256);
         GlStateManager.enableBlend();
         mc.getRenderItem().renderItemIntoGUI(var4, var2, var3);
         mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var4, var2, var3);
         GlStateManager.disableBlend();
         GlStateManager.disableDepth();
         GlStateManager.disableLighting();
         GlStateManager.enableDepth();
         GlStateManager.enableAlpha();
         GlStateManager.popMatrix();
         GL11.glPopMatrix();
      }
   }

   public void renderBoots(EntityPlayer var1, int var2, int var3) {
      ItemStack var4 = var1.getCurrentArmor(0);
      if (var4 != null) {
         GL11.glPushMatrix();
         RenderHelper.enableGUIStandardItemLighting();
         GlStateManager.pushMatrix();
         GlStateManager.disableAlpha();
         GlStateManager.clear(256);
         GlStateManager.enableBlend();
         mc.getRenderItem().renderItemIntoGUI(var4, var2, var3);
         mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var4, var2, var3);
         GlStateManager.disableBlend();
         GlStateManager.disableDepth();
         GlStateManager.disableLighting();
         GlStateManager.enableDepth();
         GlStateManager.enableAlpha();
         GlStateManager.popMatrix();
         GL11.glPopMatrix();
      }
   }

   public static int applyAlpha(int var0, float var1) {
      int var2 = Math.round((float)(var0 >> 24 & 255) * var1);
      return var0 & 16777215 | var2 << 24;
   }

   public void drawRoundedRect(double var1, double var3, double var5, double var7, double var9, int var11, int var12) {
      this.drawRect(var1 + var9, var3 + var9, var5 - var9, var7 - var9, var11);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawRect(var1 + var9, var3, var5 - var9, var3 + var9, var12);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawRect(var1, var3, var1 + var9, var7, var12);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawRect(var5 - var9, var3, var5, var7, var12);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawRect(var1 + var9, var7 - var9, var5 - var9, var7, var12);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void drawRect(double var1, double var3, double var5, double var7, int var9) {
      if (var1 < var5) {
         double var10 = var1;
         var1 = var5;
         var5 = var10;
      }

      if (var3 < var7) {
         double var17 = var3;
         var3 = var7;
         var7 = var17;
      }

      float var12 = (float)(var9 >> 24 & 255) / 255.0F;
      float var13 = (float)(var9 >> 16 & 255) / 255.0F;
      float var14 = (float)(var9 >> 8 & 255) / 255.0F;
      float var15 = (float)(var9 & 255) / 255.0F;
      WorldRenderer var16 = Tessellator.getInstance().getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var13, var14, var15, var12);
      var16.begin(7, DefaultVertexFormats.POSITION);
      var16.pos(var1, var7, (double)0.0F).w();
      var16.pos(var5, var7, (double)0.0F).w();
      var16.pos(var5, var3, (double)0.0F).w();
      var16.pos(var1, var3, (double)0.0F).w();
      Tessellator.getInstance().draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void drawTexturedQuad(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
      float var12 = 1.0F / var9;
      float var13 = 1.0F / var10;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Tessellator var14 = Tessellator.getInstance();
      WorldRenderer var15 = var14.getWorldRenderer();
      var15.begin(7, DefaultVertexFormats.POSITION_TEX);
      var15.pos((double)var1, (double)(var2 + var8), (double)0.0F).tex((double)(var3 * var12), (double)((var4 + var6) * var13)).w();
      var15.pos((double)(var1 + var7), (double)(var2 + var8), (double)0.0F).tex((double)((var3 + var5) * var12), (double)((var4 + var6) * var13)).w();
      var15.pos((double)(var1 + var7), (double)var2, (double)0.0F).tex((double)((var3 + var5) * var12), (double)(var4 * var13)).w();
      var15.pos((double)var1, (double)var2, (double)0.0F).tex((double)(var3 * var12), (double)(var4 * var13)).w();
      var14.draw();
   }

   public void processEntityLivingBase(EntityLivingBase var1) {
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate(20.0F, 36.0F, 50.0F);
      float var2 = Math.max(var1.height, var1.width);
      float var3 = Math.max(var2 / 1.8F, 1.0F);
      GlStateManager.scale(-16.0F / var3, 16.0F / var3, 16.0F / var3);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-((float)Math.atan(0.425)) * 20.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager var4 = Minecraft.getMinecraft().getRenderManager();
      var4.setPlayerViewY(180.0F);
      var4.z(false);
      var4.renderEntityWithPosYaw(var1, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, 1.0F);
      var4.z(true);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   public void renderEntityModel(int var1, int var2, int var3, float var4, float var5, EntityLivingBase var6) {
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var1, (float)var2, 50.0F);
      GlStateManager.scale((float)(-var3), (float)var3, (float)var3);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-((float)Math.atan((double)(var5 / 40.0F))) * 20.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager var7 = Minecraft.getMinecraft().getRenderManager();
      var7.setPlayerViewY(180.0F);
      var7.z(false);
      var7.renderEntityWithPosYaw(var6, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, 1.0F);
      var7.z(true);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   public void renderPlayerFace(EntityLivingBase var1, float var2, float var3, int var4, int var5, boolean var6) {
      if (var1 instanceof EntityPlayer) {
         GlStateManager.resetColor();

         for(NetworkPlayerInfo var9 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(GuiPlayerTabOverlay.C.sortedCopy(mc.getNetHandler().getPlayerInfoMap()))) {
            if (mc.theWorld.getPlayerEntityByUUID(var9.getGameProfile().getId()) == var1) {
               mc.getTextureManager().bindTexture(var9.getLocationSkin());
               this.drawTexturedQuad(var2, var3, 8.0F, 8.0F, 8.0F, 8.0F, (float)var4, (float)var5, 64.0F, 64.0F);
               if (var6 && ((EntityPlayer)var1).isWearing(EnumPlayerModelParts.HAT)) {
                  this.drawTexturedQuad(var2, var3, 40.0F, 8.0F, 8.0F, 8.0F, (float)var4, (float)var5, 64.0F, 64.0F);
               }

               GlStateManager.bindTexture(0);
               break;
            }
         }

      }
   }
}
