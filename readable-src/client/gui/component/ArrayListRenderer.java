package client.gui.component;

import client.event.RenderGuiEvent;
import client.module.Module;
import client.module.hud.HudContext;
import client.util.ColorUtil;
import client.util.FontRenderCallback;
import client.util.Fonts;
import client.util.Setting;
import client.util.TTFFontRenderer;
import client.util.ThemeColors;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ArrayListRenderer implements HudElement {
   public final float defaultScale = 1.0F;
   public final int defaultAlpha;
   public final String styleName;
   public final String suffixMode;
   public final boolean outlineEnabled;
   public final boolean backgroundEnabled;
   public final boolean shadowEnabled;
   public final boolean splitEnabled;
   public final SimpleDateFormat simpleDateFormat;
   public static final Map moduleStates = new IdentityHashMap();
   public static final float REMOVE_THRESHOLD = -1.9F;
   public static final long ALPHA_CONSTANT = -4688782403672473500L;

   public ArrayListRenderer() {
      this.defaultAlpha = (int)ALPHA_CONSTANT;
      this.styleName = "Bar";
      this.suffixMode = "Simple";
      this.outlineEnabled = true;
      this.backgroundEnabled = true;
      this.shadowEnabled = false;
      this.splitEnabled = false;
      this.simpleDateFormat = new SimpleDateFormat("HH:mm");
   }

   public static TTFFontRenderer getTTFFontRendererForHudContext(HudContext var0) {
      return var0.fontRendererWrapper.minecraftFont ? Fonts.TAHOMA.computeTTFFontRenderer(10) : Fonts.INSTANCE.computeTTFFontRenderer(21);
   }

   public static TTFFontRenderer getTTFFontRendererForHudContext_2(HudContext var0) {
      return var0.fontRendererWrapper.minecraftFont ? Fonts.TAHOMA.computeTTFFontRenderer(10) : Fonts.INSTANCE.computeTTFFontRenderer(12);
   }

   public static TTFFontRenderer getTTFFontRenderer() {
      return Fonts.INSTANCE.computeTTFFontRenderer(20);
   }

   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      Minecraft var5 = var3.mc;
      if (var5.thePlayer != null) {
         GlStateManager.pushMatrix();
         GL11.glScaled((double)1.0F, (double)1.0F, (double)1.0F);
         String var6 = getStringForHUD(var1);
         TTFFontRenderer var7 = getTTFFontRendererForHudContext(var3);
         TTFFontRenderer var8 = getTTFFontRendererForHudContext_2(var3);
         TTFFontRenderer var9 = getTTFFontRenderer();
         List var10;
         if (var3.showArrayList && !var5.gameSettings.showDebugInfo) {
            var10 = this.collectModules(var1, var3, var7);
            this.updateModuleAnimations(var1, var3, var10, var7);
            this.drawModuleBars(var5, var3, var10, var7);
         } else {
            var10 = null;
         }

         this.renderArmorAndHeldItem(var5, var3);
         RenderBatch.processConsumer((java.lang.Object p0) -> this.lambda$render$0((client.module.hud.HudContext)null, (client.util.TTFFontRenderer)null, (net.minecraft.client.Minecraft)null, (client.util.TTFFontRenderer)null, (java.lang.String)null, (java.util.List)null, (client.util.TTFFontRenderer)null, ((client.util.FontRenderCallback) p0)));
         if (var10 != null) {
            this.purgeInactiveModules();
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.popMatrix();
      }
   }

   public static String getStringForHUD(HUD var0) {
      try {
         Setting var1 = var0.computeSetting("CLIENT-NAME");
         if (var1 == null) {
            return "Novoline";
         } else {
            Object var2 = var1.getValue();
            return var2 != null ? var2.toString() : "Novoline";
         }
      } catch (Exception var3) {
         return "Novoline";
      }
   }

   public float getFloatForMinecraft(Minecraft var1) {
      float var2 = 1.0F;
      switch (var1.gameSettings.guiScale) {
         case 0:
            return var2 / 2.0F;
         case 1:
            return var2 / 0.5F;
         case 2:
         default:
            return var2;
         case 3:
            return var2 / 1.5F;
      }
   }

   public int getThemeColor(HudContext var1, int var2, int var3, int var4) {
      float var5 = var1.colorOffset;
      if (var1.colorMode != null && var1.colorMode.equalsIgnoreCase("Rainbow")) {
         var5 = (var1.colorOffset + (float)var2 * 9.0F) % 256.0F;
      }

      int var6 = ThemeColors.getThemeColor(var1.colorMode, var5, var3, var1.colorSpeed, true, var2);
      return ColorUtil.withAlpha(var6, var4);
   }

   public int getIntForHudContext(HudContext var1) {
      return ThemeColors.getThemeColor(var1.colorMode, var1.colorOffset, 0, var1.colorSpeed, true, 0);
   }

   public String getModuleDisplayName(Module var1, HudContext var2) {
      String var4 = var1.getMain();
      if (var2.showSuffix && var1.getText() != null && !var1.getText().isEmpty()) {
         switch ("Simple".toLowerCase()) {
            case "dash":
               return var4 + "§7 - " + var1.getText();
            case "bracket":
               return var4 + "§7 [" + var1.getText() + "]";
            case "none":
               return var4;
            case "simple":
            default:
               return var4 + "§7 " + var1.getText();
         }
      } else {
         return var4;
      }
   }

   public boolean isHUD(HUD var1, Module var2) {
      if (!var2.isHidden() && !var1.isModule(var2)) {
         if (var2.isEnabled()) {
            return true;
         } else {
            float[] var3 = (float[])moduleStates.get(var2);
            return var3 != null && var3[0] > -1.9F;
         }
      } else {
         return false;
      }
   }

   public List collectModules(HUD var1, HudContext var2, TTFFontRenderer var3) {
      ArrayList var5 = new ArrayList();

      for(Module var9 : (Module[])Client.getModuleManager().getObjArray()) {
         if (this.isHUD(var1, var9)) {
            var5.add(var9);
         }
      }

      var5.sort(Comparator.comparingDouble((java.lang.Object p0) -> this.lambda$sortedModules$1((client.util.TTFFontRenderer)null, (client.module.hud.HudContext)null, ((client.module.Module) p0))));
      return var5;
   }

   public void updateModuleAnimations(HUD var1, HudContext var2, List var3, TTFFontRenderer var4) {
      Minecraft var6 = var2.mc;
      double var7 = MathHelper.clampDouble((double)Minecraft.getDebugFPS() / (double)30.0F, (double)1.0F, (double)9999.0F);
      float var9 = (float)(var4.getFontHeight() + 1);
      float var10 = (float)(-var4.getFontHeight()) + 1.0F;

      for(Module var12 : client.util.DecompilerRuntime.<Module>asIterable(var3)) {
         String var13 = this.getModuleDisplayName(var12, var2);
         float var14 = var4.getStringWidth(var13);
         float[] var15 = (float[])moduleStates.get(var12);
         if (var15 == null) {
            var15 = new float[]{0.0F, 0.0F};
            moduleStates.put(var12, var15);
            if (var12.isEnabled()) {
               var15[1] = var10;
            }
         } else if (var12.isEnabled() && var15[0] < 0.0F) {
            var15[0] = 0.0F;
         }

         if (var12.isEnabled()) {
            var15[0] = (float)((double)var15[0] + (double)(var14 - var15[0]) * (0.2 / var7));
         } else if (var15[0] > -5.0F) {
            var15[0] = (float)((double)var15[0] + (double)(-5.0F - var15[0]) * (0.2 / var7));
         }

         var15[0] = MathHelper.clamp_float(var15[0], -2.0F, var14);
         var15[1] = (float)((double)var15[1] + (double)(var10 - var15[1]) * (0.2 / var7));
         var10 += var9 + 1.0F;
      }

   }

   public void purgeInactiveModules() {
      Iterator var2 = moduleStates.entrySet().iterator();

      while(var2.hasNext()) {
         Map.Entry var3 = (Map.Entry)var2.next();
         Module var4 = (Module)var3.getKey();
         if (!var4.isEnabled() && ((float[])var3.getValue())[0] <= -1.9F) {
            var2.remove();
         }
      }

   }

   public void drawModuleBars(Minecraft var1, HudContext var2, List var3, TTFFontRenderer var4) {
      float var6 = (float)var2.scaledResolution.getScaledWidth() * this.getFloatForMinecraft(var1);
      int var7 = 0;
      float var8 = (float)(-var4.getFontHeight()) + 1.0F;

      for(Module var10 : client.util.DecompilerRuntime.<Module>asIterable(var3)) {
         float var11 = 9.0F + (moduleStates.containsKey(var10) ? ((float[])moduleStates.get(var10))[1] : var8);
         float var12 = moduleStates.containsKey(var10) ? ((float[])moduleStates.get(var10))[0] : 0.0F;
         int var13 = this.getThemeColor(var2, var7, (int)var11, 255);
         float var14 = (float)var4.getFontHeight();
         float var15 = "bar".equalsIgnoreCase("Bar") ? 2.5F : 1.5F;
         int var16 = var3.indexOf(var10);
         boolean var17 = var16 == 0;
         boolean var18 = var16 == var3.size() - 1;
         if ("Bar".equalsIgnoreCase("outline") || "Bar".equalsIgnoreCase("split")) {
            Gui.H(var6 - (var12 + 6.0F) - var15, var11 - (float)(var17 ? 2 : 0), var6 - (var12 + 5.0F) - var15, var11 + var14 + 2.0F, var13);
         }

         if ("Bar".equalsIgnoreCase("outline")) {
            if (var18) {
               Gui.k((double)(var6 - (var12 + 6.0F) - var15), (double)(var11 + var14) + (double)1.5F, (double)var6, (double)(var11 + var14) + (double)3.5F, var13);
            } else {
               Module var19 = (Module)var3.get(var16);
               Module var20 = (Module)var3.get(var16 + 1);
               String var21 = this.getModuleDisplayName(var19, var2);
               String var22 = this.getModuleDisplayName(var20, var2);
               float var23 = Math.abs(var4.getStringWidth(var21) - var4.getStringWidth(var22));
               Gui.H(var6 - (var12 + 5.0F) - var15, var11 + var14 + 1.0F, var6 - (var12 + 5.0F) - var15 + var23, var11 + var14 + 2.0F, var13);
            }
         }

         int var24 = !"Bar".equalsIgnoreCase("outline") && !"Bar".equalsIgnoreCase("split") ? 0 : 1;
         int var25 = (new Color(0, 0, 0, 100)).getRGB();
         Gui.k((double)(var6 - (var12 + 4.0F) - var15 - (float)var24), (double)var11 - (var17 ? (double)3.0F : (double)0.5F), (double)var6, (double)(var11 + var14) + (var18 ? (double)2.0F : (double)1.5F), var25);
         if ("Bar".equalsIgnoreCase("Bar")) {
            Gui.H(var6 - 1.0F, var11 - 1.0F, var6, var11 + var14 + (float)(var18 ? 2 : 1), var13);
         }

         ++var7;
      }

   }

   public void drawModuleNames(FontRenderCallback var1, HudContext var2, List var3, TTFFontRenderer var4) {
      Minecraft var6 = var2.mc;
      float var7 = (float)var2.scaledResolution.getScaledWidth() * this.getFloatForMinecraft(var6);
      int var8 = 0;
      float var9 = (float)(-var4.getFontHeight()) + 1.0F;
      float var10 = var2.fontRendererWrapper.minecraftFont ? 0.0F : 1.0F;

      for(Module var12 : client.util.DecompilerRuntime.<Module>asIterable(var3)) {
         float var13 = 9.0F + (moduleStates.containsKey(var12) ? ((float[])moduleStates.get(var12))[1] : var9);
         float var14 = (moduleStates.containsKey(var12) ? ((float[])moduleStates.get(var12))[0] : 0.0F) - 1.0F;
         String var15 = this.getModuleDisplayName(var12, var2);
         float var16 = var7 - var14 - 2.0F;
         int var17 = this.getThemeColor(var2, var8, (int)var13, 255);
         float var18 = "bar".equalsIgnoreCase("Bar") ? 2.5F : 1.5F;
         var1.drawTextWithShadow(var4, var15, var16 - var18, var13 + var10, var17);
         ++var8;
      }

   }

   public void renderArmorAndHeldItem(Minecraft var1, HudContext var2) {
      GlStateManager.pushMatrix();
      ArrayList var4 = new ArrayList();
      boolean var5 = var1.thePlayer.isEntityAlive() && var1.thePlayer.isInsideOfMaterial(Material.water);

      for(int var6 = 3; var6 >= 0; --var6) {
         ItemStack var7 = var1.thePlayer.inventory.armorInventory[var6];
         if (var7 != null) {
            var4.add(var7);
         }
      }

      if (var1.thePlayer.getCurrentEquippedItem() != null) {
         var4.add(var1.thePlayer.getCurrentEquippedItem());
      }

      int var11 = -3;

      for(ItemStack var8 : client.util.DecompilerRuntime.<ItemStack>asIterable(var4)) {
         if (var1.theWorld != null) {
            RenderHelper.enableGUIStandardItemLighting();
            var11 += 16;
         }

         if (!var8.isStackable()) {
            RenderHelper.disableStandardItemLighting();
         }

         GlStateManager.pushMatrix();
         GlStateManager.disableAlpha();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableBlend();
         float var9 = (float)var2.scaledResolution.getScaledWidth() * this.getFloatForMinecraft(var1);
         float var10 = (float)var2.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var1);
         var1.getRenderItem().zLevel = -150.0F;
         var1.getRenderItem().renderItemAndEffectIntoGUI(var8, var11 + (int)(var9 / 2.0F) - 4, (int)(var10 - (var5 ? 66.5F : 56.5F)));
         if (var8.isStackable()) {
            RenderHelper.disableStandardItemLighting();
         }

         var1.getRenderItem().zLevel = 0.0F;
         GlStateManager.enableBlend();
         GlStateManager.scale(0.5F, 0.5F, 0.5F);
         GlStateManager.disableDepth();
         GlStateManager.disableLighting();
         GlStateManager.enableDepth();
         GlStateManager.scale(2.0F, 2.0F, 2.0F);
         GlStateManager.enableAlpha();
         GlStateManager.popMatrix();
      }

      GlStateManager.popMatrix();
   }

   public void renderArmorDurability(FontRenderCallback var1, TTFFontRenderer var2, Minecraft var3, HudContext var4) {
      ArrayList var6 = new ArrayList();
      boolean var7 = var3.thePlayer.isEntityAlive() && var3.thePlayer.isInsideOfMaterial(Material.water);

      for(int var8 = 3; var8 >= 0; --var8) {
         ItemStack var9 = var3.thePlayer.inventory.armorInventory[var8];
         if (var9 != null) {
            var6.add(var9);
         }
      }

      if (var3.thePlayer.getCurrentEquippedItem() != null) {
         var6.add(var3.thePlayer.getCurrentEquippedItem());
      }

      int var17 = this.getIntForHudContext(var4);
      float var18 = (float)var4.scaledResolution.getScaledWidth() * this.getFloatForMinecraft(var3);
      float var10 = (float)var4.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var3);
      int var11 = -3;

      for(ItemStack var13 : client.util.DecompilerRuntime.<ItemStack>asIterable(var6)) {
         if (var3.theWorld != null) {
            var11 += 16;
         }

         int var14 = var13.getMaxDamage() - var13.getItemDamage();
         float var15 = var10 - (float)(var7 ? 68 : 58);
         float var16 = (float)var11 + var18 / 2.0F - 1.5F;
         if (!var13.isStackable() && !(var13.getItem() instanceof ItemPotion)) {
            var1.drawTextWithShadow(var2, String.valueOf(var14), var16, var15, var17);
         }

         if (var13.isStackable()) {
            var1.drawTextWithShadow(var2, String.valueOf(var13.stackSize), var16, var15, var17);
         }
      }

   }

   public void renderPotionEffects(FontRenderCallback var1, TTFFontRenderer var2, Minecraft var3, HudContext var4) {
      float var6 = 0.0F;
      int var7 = 0;
      int var8 = (int)((float)var4.scaledResolution.getScaledWidth() * this.getFloatForMinecraft(var3));
      int var9 = (int)((float)var4.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var3));
      float var10 = var4.showInfo ? (float)(var2.getFontHeight() + 14) : 12.5F;

      for(PotionEffect var12 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var3.thePlayer.getActivePotionEffects())) {
         Potion var13 = Potion.potionTypes[var12.getPotionID()];
         StringBuilder var14 = new StringBuilder(I18n.format(var13.getName(), new Object[0]));
         switch (var12.getAmplifier()) {
            case 1 -> var14.append(" II");
            case 2 -> var14.append(" III");
            case 3 -> var14.append(" IV");
            case 4 -> var14.append(" V");
         }

         if (var12.getDuration() < 600 && var12.getDuration() > 300) {
            var14.append(EnumChatFormatting.GRAY).append(EnumChatFormatting.GOLD).append(" ").append(Potion.getDurationString(var12));
         } else if (var12.getDuration() < 300) {
            var14.append(EnumChatFormatting.GRAY).append(EnumChatFormatting.RED).append(" ").append(Potion.getDurationString(var12));
         } else if (var12.getDuration() > 600) {
            var14.append(EnumChatFormatting.GRAY).append(EnumChatFormatting.GRAY).append(" ").append(Potion.getDurationString(var12));
         }

         int var15 = var3.ingameGUI.getChatGUI().getChatOpen() ? 5 : -10;
         String var16 = var14.toString();
         int var17 = this.getThemeColor(var4, var7, var7 * 9, 255);
         float var18 = (float)(var9 - var2.getFontHeight()) + var6 - var10 - (float)var15;
         float var19 = (float)var8 - var2.getStringWidth(var16) - 2.0F;
         var1.drawTextWithShadow(var2, var16, var19, var18, var17);
         ++var7;
         var6 -= (float)(var2.getFontHeight() + 1);
      }

   }

   public void renderClientInfo(FontRenderCallback var1, TTFFontRenderer var2, Minecraft var3, HudContext var4) {
      String var10000 = String.valueOf(EnumChatFormatting.RESET);
      String var11 = Client.buildVersion;
      String var12 = var10000;
      String var5 = "Build - " + var12 + var11;
      String var6 = Client.getAuthenticatedUser().getForumUsername();
      String var7 = Client.accountUid == -1 ? "Offline" : var6 + " UID " + Client.accountUid;
      var10000 = String.valueOf(EnumChatFormatting.GRAY);
      String var10002 = String.valueOf(EnumChatFormatting.GRAY);
      String var14 = String.valueOf(EnumChatFormatting.WHITE);
      String var15 = var10002;
      String var8 = var10000 + var5 + var15 + " | UID - " + var14 + var7;
      float var9 = (float)var4.scaledResolution.getScaledWidth() * this.getFloatForMinecraft(var3);
      float var10 = (float)var4.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var3);
      var1.drawTextWithShadow(var2, var8, var9 - var2.getStringWidth(var8) - 2.0F, var10 - (float)var2.getFontHeight() - 2.0F, -1);
   }

   public void renderCoordinates(FontRenderCallback var1, TTFFontRenderer var2, Minecraft var3, HudContext var4) {
      String var5 = String.format("§rXYZ:§f %.0f %.0f %.0f", var3.thePlayer.posX, var3.thePlayer.getEntityBoundingBox().minY, var3.thePlayer.posZ);
      int var6 = this.getIntForHudContext(var4);
      float var7 = (float)var4.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var3);
      var1.drawTextWithShadow(var2, var5, 1.0F, var7 - (float)var2.getFontHeight() * 1.2F, var6);
   }

   public void renderSpeed(FontRenderCallback var1, TTFFontRenderer var2, Minecraft var3, HudContext var4) {
      double var6 = var3.thePlayer.posX - var3.thePlayer.lastTickPosX;
      double var8 = var3.thePlayer.posZ - var3.thePlayer.lastTickPosZ;
      double var10 = Math.sqrt(var6 * var6 + var8 * var8) * (double)20.0F;
      if (var3.timer.timerSpeed >= 1.0F) {
         var10 *= (double)var3.timer.timerSpeed;
      }

      String var12 = String.format("%.2f", var10);
      int var13 = this.getIntForHudContext(var4);
      float var14 = (float)var4.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var3);
      float var15;
      if (var4.showCoords) {
         var15 = var14 - (float)var2.getFontHeight() * 2.2F - 2.0F;
      } else {
         var15 = var14 - (float)var2.getFontHeight() * 1.2F - 1.0F;
      }

      String var17 = String.valueOf(EnumChatFormatting.WHITE);
      var1.drawTextWithShadow(var2, "Speed: " + var17 + var12 + " b/s", 1.0F, var15, var13);
   }

   public void renderFps(FontRenderCallback var1, TTFFontRenderer var2, Minecraft var3, HudContext var4) {
      float var6 = (float)var4.scaledResolution.getScaledHeight() * this.getFloatForMinecraft(var3);
      float var7;
      if (var4.showCoords) {
         var7 = var6 - (float)var2.getFontHeight() * 3.2F - 3.0F;
      } else {
         var7 = var6 - (float)var2.getFontHeight() * 2.2F - 2.0F;
      }

      String var10000 = String.valueOf(EnumChatFormatting.RESET);
      String var10001 = String.valueOf(EnumChatFormatting.WHITE);
      int var9 = Minecraft.getDebugFPS();
      String var10 = var10001;
      String var8 = var10000 + "FPS: " + var10 + var9;
      var1.drawTextWithShadow(var2, var8, 1.0F, var7, this.getIntForHudContext(var4));
   }

   public void renderClientName(FontRenderCallback var1, TTFFontRenderer var2, HudContext var3, String var4) {
      String var6 = !var4.isEmpty() ? var4.charAt(0) + var4.substring(1) : "Novoline";
      float var7 = 1.0F;

      for(int var8 = 0; var8 < var6.length(); ++var8) {
         int var9 = this.getThemeColor(var3, var8, var8 * 6, 255);
         String var10 = String.valueOf(var6.charAt(var8));
         var1.drawTextWithShadow(var2, var10, var7, 4.5F, var9);
         var7 += var2.getStringWidth(var10);
      }

   }

   public void renderClientTime(FontRenderCallback var1, TTFFontRenderer var2, HudContext var3, String var4) {
      String var6 = !var4.isEmpty() ? var4.charAt(0) + var4.substring(1) : "Novoline";
      int var7 = 3;
      int var8 = 1;

      for(int var9 = 0; var9 < var6.length(); ++var9) {
         var8 = (int)((float)var8 + var2.getStringWidth(String.valueOf(var6.charAt(var9))));
      }

      if (var4.length() > 0) {
         var7 = var8 + 2;
      }

      String var10000 = String.valueOf(EnumChatFormatting.GRAY);
      String var10 = var10000 + "(" + String.valueOf(EnumChatFormatting.WHITE) + this.simpleDateFormat.format(new Date()) + String.valueOf(EnumChatFormatting.GRAY) + ")";
      var1.drawTextWithShadow(var2, var10, (float)var7, 4.0F, this.getIntForHudContext(var3));
   }

   public double lambda$sortedModules$1(TTFFontRenderer var1, HudContext var2, Module var3) {
      return (double)(-var1.getStringWidth(this.getModuleDisplayName(var3, var2)));
   }

   public void lambda$render$0(HudContext var1, TTFFontRenderer var2, Minecraft var3, TTFFontRenderer var4, String var5, List var6, TTFFontRenderer var7, FontRenderCallback var8) {
      if (var1.showFps) {
         this.renderFps(var8, var2, var3, var1);
      }

      if (var1.showTime) {
         this.renderClientTime(var8, var4, var1, var5);
      }

      if (var1.showPotion) {
         this.renderPotionEffects(var8, var2, var3, var1);
      }

      if (var1.showInfo) {
         this.renderClientInfo(var8, var2, var3, var1);
      }

      if (var5 != null && !var3.gameSettings.showDebugInfo) {
         this.renderClientName(var8, var4, var1, var5);
      }

      if (var1.showCoords) {
         this.renderCoordinates(var8, var2, var3, var1);
      }

      this.renderSpeed(var8, var2, var3, var1);
      if (var1.showArrayList && !var3.gameSettings.showDebugInfo && var6 != null) {
         this.drawModuleNames(var8, var1, var6, var2);
      }

      this.renderArmorDurability(var8, var7, var3, var1);
   }
}
