package net.minecraft.client.gui;

import client.event.EventBus;
import client.event.Render2DEvent;
import client.event.RenderGuiEvent;
import client.gui.GuiTheme;
import client.minecraft.CustomColors;
import client.module.combat.AutoBlockIn;
import client.module.misc.BanStatsAlert;
import client.module.movement.Scaffold;
import client.util.ColorUtil;
import client.util.FontRendererWrapper;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.hud.BetterHotbar;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.other.StreamerMode;
import exhibition.module.impl.render.Crosshair;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.world.border.WorldBorder;

public class GuiIngame extends Gui {
   public static final ResourceLocation vignetteTexPath = new ResourceLocation("textures/misc/vignette.png");
   public static final ResourceLocation widgetsTexPath = new ResourceLocation("textures/gui/widgets.png");
   public static final ResourceLocation pumpkinBlurTexPath = new ResourceLocation("textures/misc/pumpkinblur.png");
   public final Random rand = new Random();
   public final Minecraft mc;
   public final RenderItem itemRenderer;
   public final GuiNewChat persistantChatGUI;
   public final GuiStreamIndicator streamIndicator;
   public int updateCounter;
   public String recordPlaying = "";
   public int recordPlayingUpFor;
   public boolean recordIsPlaying;
   public float prevVignetteBrightness = 1.0F;
   public int remainingHighlightTicks;
   public ItemStack highlightingItemStack;
   public final GuiOverlayDebug overlayDebug;
   public final GuiSpectator spectatorGui;
   public final GuiPlayerTabOverlay overlayPlayerList;
   public int titlesTimer;
   public String displayedTitle = "";
   public String displayedSubTitle = "";
   public int titleFadeIn;
   public int titleDisplayTime;
   public int titleFadeOut;
   public int playerHealth = 0;
   public int lastPlayerHealth = 0;
   public long lastSystemTime = 0L;
   public long healthUpdateCounter = 0L;
   public String h = null;
   public FontRendererWrapper V = null;
   public String B = null;

   public GuiIngame(Minecraft var1) {
      this.mc = var1;
      this.itemRenderer = var1.getRenderItem();
      this.overlayDebug = new GuiOverlayDebug(var1);
      this.spectatorGui = new GuiSpectator(var1);
      this.persistantChatGUI = new GuiNewChat(var1);
      this.streamIndicator = new GuiStreamIndicator(var1);
      this.overlayPlayerList = new GuiPlayerTabOverlay(var1, this);
      this.setDefaultTitlesTimes();
   }

   public void setDefaultTitlesTimes() {
      this.titleFadeIn = 10;
      this.titleDisplayTime = 70;
      this.titleFadeOut = 20;
   }

   public void renderGameOverlay(float var1) {
      ScaledResolution var3 = new ScaledResolution(this.mc);
      Render2DEvent var4 = new Render2DEvent(var1);
      int var5 = var3.getScaledWidth();
      int var6 = var3.getScaledHeight();
      this.mc.entityRenderer.setupOverlayRendering();
      GlStateManager.enableBlend();
      EventBus.getEventForEvent(var4);
      if (Config.isVignetteEnabled()) {
         this.renderVignette(this.mc.thePlayer.getBrightness(var1), var3);
      } else {
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      }

      ItemStack var7 = this.mc.thePlayer.inventory.armorItemInSlot(3);
      if (this.mc.gameSettings.thirdPersonView == 0 && var7 != null && var7.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
         this.renderPumpkinOverlay(var3);
      }

      if (!this.mc.thePlayer.isPotionActive(Potion.confusion)) {
         float var8 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * var1;
         if (var8 > 0.0F) {
            this.renderPortal(var8, var3);
         }
      }

      if (this.mc.playerController.isSpectator()) {
         this.spectatorGui.renderTooltip(var3, var1);
      } else {
         this.renderTooltip(var3, var1);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(icons);
      GlStateManager.enableBlend();
      if (this.showCrosshair()) {
         GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
         GlStateManager.enableAlpha();
         this.drawTexturedModalRect(var5 / 2 - 7, var6 / 2 - 7, 0, 0, 16, 16);
      }

      GlStateManager.enableAlpha();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      this.mc.mcProfiler.startSection("bossHealth");
      this.renderBossHealth();
      this.mc.mcProfiler.endSection();
      if (this.mc.playerController.shouldDrawHUD()) {
         this.renderPlayerStats(var3);
      }

      GlStateManager.disableBlend();
      this.mc.mcProfiler.startSection("eventRenderGui");
      ((RenderGuiEvent)EventBus.getEventForClass(RenderGuiEvent.class)).processScaledResolution(var3);
      this.mc.mcProfiler.endSection();
      if (this.mc.thePlayer.getSleepTimer() > 0) {
         this.mc.mcProfiler.startSection("sleep");
         GlStateManager.disableDepth();
         GlStateManager.disableAlpha();
         int var13 = this.mc.thePlayer.getSleepTimer();
         float var9 = (float)var13 / 100.0F;
         if (var9 > 1.0F) {
            var9 = 1.0F - (float)(var13 - 100) / 10.0F;
         }

         int var10 = (int)(220.0F * var9) << 24 | 1052704;
         H(0.0F, 0.0F, (float)var5, (float)var6, var10);
         GlStateManager.enableAlpha();
         GlStateManager.enableDepth();
         this.mc.mcProfiler.endSection();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      int var14 = var5 / 2 - 91;
      if (this.mc.thePlayer.isRidingHorse()) {
         this.renderHorseJumpBar(var3, var14);
      } else if (this.mc.playerController.isSurvivalOrAdventure()) {
         this.renderExpBar(var3, var14);
      }

      if (this.mc.gameSettings.heldItemTooltips && !this.mc.playerController.isSpectator()) {
         this.renderSelectedItem(var3);
      } else if (this.mc.thePlayer.isSpectator()) {
         this.spectatorGui.renderSelectedItem(var3);
      }

      if (this.mc.r()) {
         this.renderDemo(var3);
      }

      if (this.mc.gameSettings.showDebugInfo) {
         this.overlayDebug.renderDebugInfo(var3);
      }

      if (!this.mc.gameSettings.hideGUI) {
         ChatOutput.getInstance().flush();
      }

      if (this.recordPlayingUpFor > 0) {
         this.mc.mcProfiler.startSection("overlayMessage");
         float var15 = (float)this.recordPlayingUpFor - var1;
         int var18 = (int)(var15 * 255.0F / 20.0F);
         if (var18 > 255) {
            var18 = 255;
         }

         if (var18 > 8) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)(var5 / 2), (float)(var6 - 68), 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            int var11 = 16777215;
            if (this.recordIsPlaying) {
               var11 = MathHelper.hsvToRGB(var15 / 50.0F, 0.7F, 0.6F) & 16777215;
            }

            this.getFontRenderer().drawStringWithShadow(this.recordPlaying, (float)(-this.getFontRenderer().getStringWidthCached(this.recordPlaying) / 2), -4.0F, var11 + (var18 << 24 & -16777216));
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
         }

         this.mc.mcProfiler.endSection();
      }

      if (this.titlesTimer > 0) {
         this.mc.mcProfiler.startSection("titleAndSubtitle");
         float var16 = (float)this.titlesTimer - var1;
         int var19 = 255;
         if (this.titlesTimer > this.titleFadeOut + this.titleDisplayTime) {
            float var22 = (float)(this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut) - var16;
            var19 = (int)(var22 * 255.0F / (float)this.titleFadeIn);
         }

         if (this.titlesTimer <= this.titleFadeOut) {
            var19 = (int)(var16 * 255.0F / (float)this.titleFadeOut);
         }

         var19 = MathHelper.clamp_int(var19, 0, 255);
         if (var19 > 8) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)(var5 / 2), (float)(var6 / 2), 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 4.0F, 4.0F);
            int var23 = var19 << 24 & -16777216;
            this.getFontRenderer().drawString(this.displayedTitle, (double)((float)(-this.getFontRenderer().getStringWidthCached(this.displayedTitle) / 2)), (double)-10.0F, 16777215 | var23, true);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scale(2.0F, 2.0F, 2.0F);
            this.getFontRenderer().drawString(this.displayedSubTitle, (double)((float)(-this.getFontRenderer().getStringWidthCached(this.displayedSubTitle) / 2)), (double)5.0F, 16777215 | var23, true);
            GlStateManager.popMatrix();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
         }

         this.mc.mcProfiler.endSection();
      }

      Scoreboard var17 = this.mc.theWorld.getScoreboard();
      ScoreObjective var21 = null;
      ScorePlayerTeam var24 = var17.getPlayersTeam(this.mc.thePlayer.getName());
      if (var24 != null) {
         int var12 = var24.getChatFormat().getColorIndex();
         if (var12 >= 0) {
            var21 = var17.getObjectiveInDisplaySlot(3 + var12);
         }
      }

      ScoreObjective var25 = var21 != null ? var21 : var17.getObjectiveInDisplaySlot(1);
      if (var25 != null) {
         this.renderScoreboard(var25, var3);
      }

      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableAlpha();
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0F, (float)(var6 - 48), 0.0F);
      this.mc.mcProfiler.startSection("chat");
      this.persistantChatGUI.drawChat(this.updateCounter);
      this.mc.mcProfiler.endSection();
      GlStateManager.popMatrix();
      var25 = var17.getObjectiveInDisplaySlot(0);
      if (!this.mc.gameSettings.keyBindPlayerList.isKeyDown() || this.mc.isIntegratedServerRunning() && this.mc.thePlayer.sendQueue.getPlayerInfoMap().size() <= 1 && var25 == null) {
         this.overlayPlayerList.updatePlayerList(false);
      } else {
         this.overlayPlayerList.updatePlayerList(true);
         this.overlayPlayerList.renderPlayerlist(var5, var17, var25);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableLighting();
      GlStateManager.enableAlpha();
   }

   public void renderTooltip(ScaledResolution var1, float var2) {
      if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(widgetsTexPath);
         EntityPlayer var4 = (EntityPlayer)this.mc.getRenderViewEntity();
         int var5 = var1.getScaledWidth() / 2;
         float var6 = this.zLevel;
         this.zLevel = -90.0F;
         this.drawTexturedModalRect(var5 - 91, var1.getScaledHeight() - 22, 0, 0, 182, 22);
         this.drawTexturedModalRect(var5 - 91 - 1 + var4.inventory.currentItem * 20, var1.getScaledHeight() - 22 - 1, 0, 22, 24, 22);
         this.zLevel = var6;
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         RenderHelper.enableGUIStandardItemLighting();

         for(int var7 = 0; var7 < 9; ++var7) {
            int var8 = var1.getScaledWidth() / 2 - 90 + var7 * 20 + 2;
            int var9 = var1.getScaledHeight() - 16 - 3;
            this.renderHotbarItem(var7, var8, var9, var2, var4);
         }

         RenderHelper.disableStandardItemLighting();
         GlStateManager.disableRescaleNormal();
         GlStateManager.disableBlend();
      }

   }

   public void renderHorseJumpBar(ScaledResolution var1, int var2) {
      this.mc.mcProfiler.startSection("jumpBar");
      this.mc.getTextureManager().bindTexture(Gui.icons);
      float var3 = this.mc.thePlayer.getHorseJumpPower();
      short var4 = 182;
      int var5 = (int)(var3 * (float)(var4 + 1));
      int var6 = var1.getScaledHeight() - 32 + 3;
      this.drawTexturedModalRect(var2, var6, 0, 84, var4, 5);
      if (var5 > 0) {
         this.drawTexturedModalRect(var2, var6, 0, 89, var5, 5);
      }

      this.mc.mcProfiler.endSection();
   }

   public void renderExpBar(ScaledResolution var1, int var2) {
      boolean var3 = Client.getModuleManager().isClass(BetterHotbar.class);
      byte var4 = 65;
      if (var3) {
         GlStateManager.translate(0.0F, (float)(-var4), 0.0F);
      }

      this.mc.mcProfiler.startSection("expBar");
      this.mc.getTextureManager().bindTexture(Gui.icons);
      int var5 = this.mc.thePlayer.xpBarCap();
      if (var5 > 0) {
         short var6 = 182;
         int var7 = (int)(this.mc.thePlayer.experience * (float)(var6 + 1));
         int var8 = var1.getScaledHeight() - 32 + 3;
         this.drawTexturedModalRect(var2, var8, 0, 64, var6, 5);
         if (var7 > 0) {
            this.drawTexturedModalRect(var2, var8, 0, 69, var7, 5);
         }
      }

      this.mc.mcProfiler.endSection();
      if (this.mc.thePlayer.experienceLevel > 0) {
         this.mc.mcProfiler.startSection("expLevel");
         int var11 = 8453920;
         if (Config.isCustomColors()) {
            var11 = CustomColors.getXpBarTextColor(var11);
         }

         String var12 = "" + this.mc.thePlayer.experienceLevel;
         int var13 = (var1.getScaledWidth() - this.getFontRenderer().getStringWidthCached(var12)) / 2;
         int var9 = var1.getScaledHeight() - 31 - 4;
         boolean var10 = false;
         this.getFontRenderer().drawStringWithShadow(var12, (float)(var13 + 1), (float)var9, 0);
         this.getFontRenderer().drawStringWithShadow(var12, (float)(var13 - 1), (float)var9, 0);
         this.getFontRenderer().drawStringWithShadow(var12, (float)var13, (float)(var9 + 1), 0);
         this.getFontRenderer().drawStringWithShadow(var12, (float)var13, (float)(var9 - 1), 0);
         this.getFontRenderer().drawStringWithShadow(var12, (float)var13, (float)var9, var11);
         this.mc.mcProfiler.endSection();
      }

      if (var3) {
         GlStateManager.translate(0.0F, (float)var4, 0.0F);
      }

   }

   public void renderSelectedItem(ScaledResolution var1) {
      this.mc.mcProfiler.startSection("selectedItemName");
      boolean var2 = Client.getModuleManager().isClass(BetterHotbar.class);
      byte var3 = 65;
      if (var2) {
         GlStateManager.translate(0.0F, (float)(-var3), 0.0F);
      }

      if (this.remainingHighlightTicks > 0 && this.highlightingItemStack != null) {
         String var4 = this.highlightingItemStack.getDisplayName();
         if (this.highlightingItemStack.hasDisplayName()) {
            String var10000 = String.valueOf(EnumChatFormatting.ITALIC);
            var4 = var10000 + var4;
         }

         int var5 = (var1.getScaledWidth() - this.getFontRenderer().getStringWidthCached(var4)) / 2;
         int var6 = var1.getScaledHeight() - 59;
         if (!this.mc.playerController.shouldDrawHUD()) {
            var6 += 14;
         }

         int var7 = (int)((float)this.remainingHighlightTicks * 256.0F / 10.0F);
         if (var7 > 255) {
            var7 = 255;
         }

         if (var7 > 0) {
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            this.getFontRenderer().drawStringWithShadow(var4, (double)((float)var5), (double)((float)var6), 16777215 + (var7 << 24));
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
         }
      }

      if (var2) {
         GlStateManager.translate(0.0F, (float)var3, 0.0F);
      }

      this.mc.mcProfiler.endSection();
   }

   public void renderDemo(ScaledResolution var1) {
      this.mc.mcProfiler.startSection("demo");
      String var3 = "";
      if (this.mc.theWorld.j() >= 120500L) {
         var3 = I18n.format("demo.demoExpired", new Object[0]);
      } else {
         var3 = I18n.format("demo.remainingTime", new Object[]{StringUtils.ticksToElapsedTime((int)(120500L - this.mc.theWorld.j()))});
      }

      int var4 = this.getFontRenderer().getStringWidthCached(var3);
      this.getFontRenderer().drawStringWithShadow(var3, (double)((float)(var1.getScaledWidth() - var4 - 10)), (double)5.0F, 16777215);
      this.mc.mcProfiler.endSection();
   }

   public boolean showCrosshair() {
      Crosshair var1 = (Crosshair)Client.getModuleManager().getObjectForClass(Crosshair.class);
      if ((!this.mc.gameSettings.showDebugInfo || this.mc.thePlayer.hasReducedDebug() || this.mc.gameSettings.reducedDebugInfo) && !var1.isEnabled()) {
         if (this.mc.playerController.isSpectator()) {
            if (this.mc.pointedEntity != null) {
               return true;
            } else {
               if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                  BlockPos var2 = this.mc.objectMouseOver.getBlockPos();
                  if (this.mc.theWorld.getTileEntity(var2) instanceof IInventory) {
                     return true;
                  }
               }

               return false;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public void renderStreamIndicator(ScaledResolution var1) {
      this.streamIndicator.render(var1.getScaledWidth() - 10, 10);
   }

   public void renderScoreboard(ScoreObjective var1, ScaledResolution var2) {
      if (!Client.getModuleManager().isClass(StreamerMode.class) || !StreamerMode.hideScoreboard) {
         Scoreboard var4 = var1.getScoreboard();
         Collection var5 = var4.getSortedScores(var1);
         ArrayList var6 = (ArrayList)var5.stream().filter((java.lang.Object p0) -> GuiIngame.lambda$renderScoreboard$0(((net.minecraft.scoreboard.Score) p0))).collect(Collectors.toCollection(() -> Lists.newArrayList()));
         ArrayList var7;
         if (var6.size() > 15) {
            var7 = Lists.newArrayList(Iterables.skip(var6, var5.size() - 15));
         } else {
            var7 = var6;
         }

         int var8 = this.getFontRenderer().getStringWidthCached(var1.getDisplayName());
         GuiTheme var9 = HUD.getGuiTheme();
         String var10 = var9 == GuiTheme.REMIX ? "§aRemix Client" : "§lwww.minesense.pub";

         for(Object var12 : var7) {
            ScorePlayerTeam var13 = var4.getPlayersTeam(((Score)var12).getPlayerName());
            String var14 = ScorePlayerTeam.formatPlayerName(var13, ((Score)var12).getPlayerName());
            String var10001 = String.valueOf(EnumChatFormatting.RED);
            int var27 = ((Score)var12).getScorePoints();
            String var28 = var10001;
            String var15 = var14 + ": " + var28 + var27;
            if (HypixelUtil.isOnHypixel() && StringUtils.Z(StringUtils.j(var14).replaceAll("[^§^\\x00-\\x7F]", "")).equals("www.hypixel.net")) {
               TTFFontRenderer var65 = Client.tTFFontRendererArray[4];
               String var10003 = String.valueOf(EnumChatFormatting.RED);
               int var29 = ((Score)var12).getScorePoints();
               String var30 = var10003;
               var8 = Math.max(var8, Math.round(var65.getStringWidth(var10 + ": " + var30 + var29)));
            } else {
               var8 = Math.max(var8, this.getFontRenderer().getStringWidthCached(var15));
            }
         }

         BanStatsAlert var41 = (BanStatsAlert)Client.getModuleManager().getObjectForClass(BanStatsAlert.class);
         boolean var42 = var41.isEnabled() && HypixelUtil.isOnHypixel();
         int var43 = var7.size() * this.getFontRenderer().FONT_HEIGHT;
         if (var42) {
            var43 += this.getFontRenderer().FONT_HEIGHT * 4;
         }

         int var44 = var2.getScaledHeight() / 2 + var43 / 3;
         byte var45 = 3;
         int var16 = var2.getScaledWidth() - var8 - var45;
         int var17 = 0;

         for(Object var19 : var7) {
            ++var17;
            ScorePlayerTeam var20 = var4.getPlayersTeam(((Score)var19).getPlayerName());
            String var21 = ScorePlayerTeam.formatPlayerName(var20, ((Score)var19).getPlayerName());
            int var22 = var44 - var17 * this.getFontRenderer().FONT_HEIGHT;
            int var23 = var2.getScaledWidth() - var45 + 2;
            H((float)(var16 - 2), (float)var22, (float)var23, (float)(var22 + this.getFontRenderer().FONT_HEIGHT), 1342177280);
            if (HypixelUtil.isOnHypixel() && StringUtils.Z(StringUtils.j(var21).replaceAll("[^§^\\x00-\\x7F]", "")).equals("www.hypixel.net")) {
               HUD var24 = (HUD)Client.getModuleManager().getObjectForClass(HUD.class);
               String var25 = ((ModeSetting)var24.computeSetting("COLOR").getValue()).getText_2();
               int var26 = !var25.equals("White") ? var24.getArrayColor() : -171;
               Client.tTFFontRendererArray[4].drawStringWithOutline(var10, (double)(var16 - 1), (double)(var22 - 1), var26, ColorUtil.grayscale(0, 150));
               RenderUtil.applyColor(1342177280);
            } else {
               this.getFontRenderer().drawStringWithShadow(var21, (float)var16, (float)var22, 553648127);
            }

            if (var17 == var6.size()) {
               if (var42) {
                  var22 -= 4 * this.getFontRenderer().FONT_HEIGHT;
               }

               String var60 = var1.getDisplayName();
               H((float)(var16 - 2), (float)(var22 - this.getFontRenderer().FONT_HEIGHT - 1), (float)var23, (float)(var22 - 1), 1610612736);
               H((float)(var16 - 2), (float)(var22 - 1), (float)var23, (float)var22, 1342177280);
               this.getFontRenderer().drawStringWithShadow(var60, (float)(var16 + var8 / 2 - this.getFontRenderer().getStringWidthCached(var60) / 2), (float)(var22 - this.getFontRenderer().FONT_HEIGHT), 553648127);
            }

            if (var17 == 1 && var42) {
               ++var17;
               int var49 = var44 - var17 * this.getFontRenderer().FONT_HEIGHT;
               int var53 = var2.getScaledWidth() - var45 + 2;
               H((float)(var16 - 2), (float)var49, (float)var53, (float)(var49 + this.getFontRenderer().FONT_HEIGHT), 1342177280);
               long var50 = var41.cumulativeBanDelta;
               ++var17;
               var22 = var44 - var17 * this.getFontRenderer().FONT_HEIGHT;
               var23 = var2.getScaledWidth() - var45 + 2;
               H((float)(var16 - 2), (float)var22, (float)var23, (float)(var22 + this.getFontRenderer().FONT_HEIGHT), 1342177280);
               FontRenderer var10000 = this.getFontRenderer();
               String var33 = var50 >= 75L ? "§a" : (var50 >= 50L ? "§e" : (var50 >= 25L ? "§6" : "§c"));
               var10000.drawStringWithShadow("Total: " + var33 + var50, (float)var16, (float)var22, 553648127);
               var50 = var41.totalRecentDelta;
               ++var17;
               var22 = var44 - var17 * this.getFontRenderer().FONT_HEIGHT;
               var23 = var2.getScaledWidth() - var45 + 2;
               H((float)(var16 - 2), (float)var22, (float)var23, (float)(var22 + this.getFontRenderer().FONT_HEIGHT), 1342177280);
               var10000 = this.getFontRenderer();
               String var36 = var50 >= 10L ? "§c§l" : (var50 == 0L ? "§a" : (var50 > 5L ? "§6" : "§e"));
               var10000.drawStringWithShadow("Last 5m: " + var36 + var50, (float)var16, (float)var22, 553648127);
               var50 = var41.lastBanDelta;
               ++var17;
               var22 = var44 - var17 * this.getFontRenderer().FONT_HEIGHT;
               var23 = var2.getScaledWidth() - var45 + 2;
               H((float)(var16 - 2), (float)var22, (float)var23, (float)(var22 + this.getFontRenderer().FONT_HEIGHT), 1342177280);
               String var61 = "";
               long var62 = (long)MathUtil.roundToMultiple((double)var41.timer.getElapsedTime(), (double)50.0F);
               if (var41.timer.getElapsedTime() > 30000L && var50 == 0L) {
                  var61 = " §a(" + StringUtils.ticksToElapsedTime((int)var62 / 50) + ")";
               }

               var10000 = this.getFontRenderer();
               String var40 = var50 == 0L ? "§a" : (var50 == 1L ? "§e§l+" : (var50 <= 3L ? "§6§l+" : "§c§l+"));
               var10000.drawStringWithShadow("Bans: " + var40 + var50 + var61, (float)var16, (float)var22, 553648127);
            }
         }

      }
   }

   public void renderPlayerStats(ScaledResolution var1) {
      if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         boolean var3 = Client.getModuleManager().isClass(BetterHotbar.class);
         byte var4 = 65;
         if (var3) {
            GlStateManager.translate(0.0F, (float)(-var4), 0.0F);
         }

         EntityPlayer var5 = (EntityPlayer)this.mc.getRenderViewEntity();
         int var6 = MathHelper.ceilFloat(var5.getHealth());
         boolean var7 = this.healthUpdateCounter > (long)this.updateCounter && (this.healthUpdateCounter - (long)this.updateCounter) / 3L % 2L == 1L;
         if (var6 < this.playerHealth && var5.hurtResistantTime > 0) {
            this.lastSystemTime = Minecraft.getSystemTime();
            this.healthUpdateCounter = (long)(this.updateCounter + 20);
         } else if (var6 > this.playerHealth && var5.hurtResistantTime > 0) {
            this.lastSystemTime = Minecraft.getSystemTime();
            this.healthUpdateCounter = (long)(this.updateCounter + 10);
         }

         if (Minecraft.getSystemTime() - this.lastSystemTime > 1000L) {
            this.playerHealth = var6;
            this.lastPlayerHealth = var6;
            this.lastSystemTime = Minecraft.getSystemTime();
         }

         this.playerHealth = var6;
         int var8 = this.lastPlayerHealth;
         this.rand.setSeed((long)(this.updateCounter * 312871));
         boolean var9 = false;
         FoodStats var10 = var5.getFoodStats();
         int var11 = var10.getFoodLevel();
         int var12 = var10.getPrevFoodLevel();
         IAttributeInstance var13 = var5.getEntityAttribute(SharedMonsterAttributes.maxHealth);
         int var14 = var1.getScaledWidth() / 2 - 91;
         int var15 = var1.getScaledWidth() / 2 + 91;
         int var16 = var1.getScaledHeight() - 39;
         float var17 = (float)var13.getAttributeValue();
         float var18 = var5.getAbsorptionAmount();
         int var19 = MathHelper.ceilFloat((var17 + var18) / 2.0F / 10.0F);
         int var20 = Math.max(10 - (var19 - 2), 3);
         int var21 = var16 - (var19 - 1) * var20 - 10;
         float var22 = var18;
         int var23 = var5.getTotalArmorValue();
         int var24 = -1;
         if (var5.isPotionActive(Potion.regeneration)) {
            var24 = this.updateCounter % MathHelper.ceilFloat(var17 + 5.0F);
         }

         this.mc.mcProfiler.startSection("armor");

         for(int var25 = 0; var25 < 10; ++var25) {
            if (var23 > 0) {
               int var26 = var14 + var25 * 8;
               if (var25 * 2 + 1 < var23) {
                  this.drawTexturedModalRect(var26, var21, 34, 9, 9, 9);
               }

               if (var25 * 2 + 1 == var23) {
                  this.drawTexturedModalRect(var26, var21, 25, 9, 9, 9);
               }

               if (var25 * 2 + 1 > var23) {
                  this.drawTexturedModalRect(var26, var21, 16, 9, 9, 9);
               }
            }
         }

         this.mc.mcProfiler.endStartSection("health");

         for(int var37 = MathHelper.ceilFloat((var17 + var18) / 2.0F) - 1; var37 >= 0; --var37) {
            int var39 = 16;
            if (var5.isPotionActive(Potion.poison)) {
               var39 += 36;
            } else if (var5.isPotionActive(Potion.wither)) {
               var39 += 72;
            }

            byte var27 = 0;
            if (var7) {
               var27 = 1;
            }

            int var28 = MathHelper.ceilFloat((float)(var37 + 1) / 10.0F) - 1;
            int var29 = var14 + var37 % 10 * 8;
            int var30 = var16 - var28 * var20;
            if (var6 <= 4) {
               var30 += this.rand.nextInt(2);
            }

            if (var37 == var24) {
               var30 -= 2;
            }

            byte var31 = 0;
            if (var5.worldObj.getWorldInfo().isHardcoreModeEnabled()) {
               var31 = 5;
            }

            this.drawTexturedModalRect(var29, var30, 16 + var27 * 9, 9 * var31, 9, 9);
            if (var7) {
               if (var37 * 2 + 1 < var8) {
                  this.drawTexturedModalRect(var29, var30, var39 + 54, 9 * var31, 9, 9);
               }

               if (var37 * 2 + 1 == var8) {
                  this.drawTexturedModalRect(var29, var30, var39 + 63, 9 * var31, 9, 9);
               }
            }

            if (var22 <= 0.0F) {
               if (var37 * 2 + 1 < var6) {
                  this.drawTexturedModalRect(var29, var30, var39 + 36, 9 * var31, 9, 9);
               }

               if (var37 * 2 + 1 == var6) {
                  this.drawTexturedModalRect(var29, var30, var39 + 45, 9 * var31, 9, 9);
               }
            } else {
               if (var22 == var18 && var18 % 2.0F == 1.0F) {
                  this.drawTexturedModalRect(var29, var30, var39 + 153, 9 * var31, 9, 9);
               } else {
                  this.drawTexturedModalRect(var29, var30, var39 + 144, 9 * var31, 9, 9);
               }

               var22 -= 2.0F;
            }
         }

         Entity var38 = var5.ridingEntity;
         if (var38 == null) {
            this.mc.mcProfiler.endStartSection("food");

            for(int var41 = 0; var41 < 10; ++var41) {
               int var44 = var16;
               int var47 = 16;
               byte var50 = 0;
               if (var5.isPotionActive(Potion.hunger)) {
                  var47 += 36;
                  var50 = 13;
               }

               if (var5.getFoodStats().getSaturationLevel() <= 0.0F && this.updateCounter % (var11 * 3 + 1) == 0) {
                  var44 = var16 + (this.rand.nextInt(3) - 1);
               }

               if (var9) {
                  var50 = 1;
               }

               int var53 = var15 - var41 * 8 - 9;
               this.drawTexturedModalRect(var53, var44, 16 + var50 * 9, 27, 9, 9);
               if (var9) {
                  if (var41 * 2 + 1 < var12) {
                     this.drawTexturedModalRect(var53, var44, var47 + 54, 27, 9, 9);
                  }

                  if (var41 * 2 + 1 == var12) {
                     this.drawTexturedModalRect(var53, var44, var47 + 63, 27, 9, 9);
                  }
               }

               if (var41 * 2 + 1 < var11) {
                  this.drawTexturedModalRect(var53, var44, var47 + 36, 27, 9, 9);
               }

               if (var41 * 2 + 1 == var11) {
                  this.drawTexturedModalRect(var53, var44, var47 + 45, 27, 9, 9);
               }
            }
         } else if (var38 instanceof EntityLivingBase) {
            this.mc.mcProfiler.endStartSection("mountHealth");
            EntityLivingBase var40 = (EntityLivingBase)var38;
            int var43 = (int)Math.ceil((double)var40.getHealth());
            float var46 = var40.getMaxHealth();
            int var49 = (int)(var46 + 0.5F) / 2;
            if (var49 > 30) {
               var49 = 30;
            }

            int var52 = var16;

            for(int var54 = 0; var49 > 0; var54 += 20) {
               int var32 = Math.min(var49, 10);
               var49 -= var32;

               for(int var33 = 0; var33 < var32; ++var33) {
                  byte var34 = 52;
                  byte var35 = 0;
                  if (var9) {
                     var35 = 1;
                  }

                  int var36 = var15 - var33 * 8 - 9;
                  this.drawTexturedModalRect(var36, var52, var34 + var35 * 9, 9, 9, 9);
                  if (var33 * 2 + 1 + var54 < var43) {
                     this.drawTexturedModalRect(var36, var52, var34 + 36, 9, 9, 9);
                  }

                  if (var33 * 2 + 1 + var54 == var43) {
                     this.drawTexturedModalRect(var36, var52, var34 + 45, 9, 9, 9);
                  }
               }

               var52 -= 10;
            }
         }

         this.mc.mcProfiler.endStartSection("air");
         if (var5.isInsideOfMaterial(Material.water)) {
            int var42 = this.mc.thePlayer.getAir();
            int var45 = MathHelper.ceilDouble((double)(var42 - 2) * (double)10.0F / (double)300.0F);
            int var48 = MathHelper.ceilDouble((double)var42 * (double)10.0F / (double)300.0F) - var45;

            for(int var51 = 0; var51 < var45 + var48; ++var51) {
               if (var51 < var45) {
                  this.drawTexturedModalRect(var15 - var51 * 8 - 9, var21, 16, 18, 9, 9);
               } else {
                  this.drawTexturedModalRect(var15 - var51 * 8 - 9, var21, 25, 18, 9, 9);
               }
            }
         }

         this.mc.mcProfiler.endSection();
         if (var3) {
            GlStateManager.translate(0.0F, (float)var4, 0.0F);
         }
      }

   }

   public void renderBossHealth() {
      if (BossStatus.bossName != null && BossStatus.statusBarTime > 0) {
         --BossStatus.statusBarTime;
         FontRenderer var1 = this.mc.fontRendererObj;
         ScaledResolution var2 = new ScaledResolution(this.mc);
         int var3 = var2.getScaledWidth();
         short var4 = 182;
         int var5 = var3 / 2 - var4 / 2;
         int var6 = (int)(BossStatus.healthScale * (float)(var4 + 1));
         byte var7 = 12;
         this.drawTexturedModalRect(var5, var7, 0, 74, var4, 5);
         this.drawTexturedModalRect(var5, var7, 0, 74, var4, 5);
         if (var6 > 0) {
            this.drawTexturedModalRect(var5, var7, 0, 79, var6, 5);
         }

         String var8 = BossStatus.bossName;
         this.getFontRenderer().drawStringWithShadow(var8, (double)((float)(var3 / 2 - this.getFontRenderer().getStringWidthCached(var8) / 2)), (double)((float)(var7 - 10)), 16777215);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(icons);
      }

   }

   public void renderPumpkinOverlay(ScaledResolution var1) {
      GlStateManager.disableDepth();
      GlStateManager.depthMask(false);
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableAlpha();
      this.mc.getTextureManager().bindTexture(pumpkinBlurTexPath);
      Tessellator var2 = Tessellator.getInstance();
      WorldRenderer var3 = var2.getWorldRenderer();
      var3.begin(7, DefaultVertexFormats.POSITION_TEX);
      var3.pos((double)0.0F, (double)var1.getScaledHeight(), (double)-90.0F).tex((double)0.0F, (double)1.0F).w();
      var3.pos((double)var1.getScaledWidth(), (double)var1.getScaledHeight(), (double)-90.0F).tex((double)1.0F, (double)1.0F).w();
      var3.pos((double)var1.getScaledWidth(), (double)0.0F, (double)-90.0F).tex((double)1.0F, (double)0.0F).w();
      var3.pos((double)0.0F, (double)0.0F, (double)-90.0F).tex((double)0.0F, (double)0.0F).w();
      var2.draw();
      GlStateManager.depthMask(true);
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void renderVignette(float var1, ScaledResolution var2) {
      if (!Config.isVignetteEnabled()) {
         GlStateManager.enableDepth();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      } else {
         var1 = 1.0F - var1;
         var1 = MathHelper.clamp_float(var1, 0.0F, 1.0F);
         WorldBorder var4 = this.mc.theWorld.getWorldBorder();
         float var5 = (float)var4.getClosestDistance(this.mc.thePlayer);
         double var6 = Math.min(var4.getResizeSpeed() * (double)var4.C() * (double)1000.0F, Math.abs(var4.getTargetSize() - var4.getDiameter()));
         double var8 = Math.max((double)var4.e(), var6);
         if ((double)var5 < var8) {
            var5 = 1.0F - (float)((double)var5 / var8);
         } else {
            var5 = 0.0F;
         }

         this.prevVignetteBrightness = (float)((double)this.prevVignetteBrightness + (double)(var1 - this.prevVignetteBrightness) * 0.01);
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         GlStateManager.tryBlendFuncSeparate(0, 769, 1, 0);
         if (var5 > 0.0F) {
            GlStateManager.color(0.0F, var5, var5, 1.0F);
         } else {
            GlStateManager.color(this.prevVignetteBrightness, this.prevVignetteBrightness, this.prevVignetteBrightness, 1.0F);
         }

         this.mc.getTextureManager().bindTexture(vignetteTexPath);
         Tessellator var10 = Tessellator.getInstance();
         WorldRenderer var11 = var10.getWorldRenderer();
         var11.begin(7, DefaultVertexFormats.POSITION_TEX);
         var11.pos((double)0.0F, (double)var2.getScaledHeight(), (double)-90.0F).tex((double)0.0F, (double)1.0F).w();
         var11.pos((double)var2.getScaledWidth(), (double)var2.getScaledHeight(), (double)-90.0F).tex((double)1.0F, (double)1.0F).w();
         var11.pos((double)var2.getScaledWidth(), (double)0.0F, (double)-90.0F).tex((double)1.0F, (double)0.0F).w();
         var11.pos((double)0.0F, (double)0.0F, (double)-90.0F).tex((double)0.0F, (double)0.0F).w();
         var10.draw();
         GlStateManager.depthMask(true);
         GlStateManager.enableDepth();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      }

   }

   public void renderPortal(float var1, ScaledResolution var2) {
      if (var1 < 1.0F) {
         var1 *= var1;
         var1 *= var1;
         var1 = var1 * 0.8F + 0.2F;
      }

      GlStateManager.disableAlpha();
      GlStateManager.disableDepth();
      GlStateManager.depthMask(false);
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(1.0F, 1.0F, 1.0F, var1);
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      TextureAtlasSprite var3 = this.mc.getBlockRendererDispatcher().getBlockModelShapes().getTexture(Blocks.portal.getDefaultState());
      float var4 = var3.getMinU();
      float var5 = var3.getMinV();
      float var6 = var3.getMaxU();
      float var7 = var3.getMaxV();
      Tessellator var8 = Tessellator.getInstance();
      WorldRenderer var9 = var8.getWorldRenderer();
      var9.begin(7, DefaultVertexFormats.POSITION_TEX);
      var9.pos((double)0.0F, (double)var2.getScaledHeight(), (double)-90.0F).tex((double)var4, (double)var7).w();
      var9.pos((double)var2.getScaledWidth(), (double)var2.getScaledHeight(), (double)-90.0F).tex((double)var6, (double)var7).w();
      var9.pos((double)var2.getScaledWidth(), (double)0.0F, (double)-90.0F).tex((double)var6, (double)var5).w();
      var9.pos((double)0.0F, (double)0.0F, (double)-90.0F).tex((double)var4, (double)var5).w();
      var8.draw();
      GlStateManager.depthMask(true);
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void renderHotbarItem(int var1, int var2, int var3, float var4, EntityPlayer var5) {
      ItemStack var6 = var5.inventory.mainInventory[var1];
      if (var6 != null) {
         float var7 = (float)var6.animationsToGo - var4;
         if (var7 > 0.0F) {
            GlStateManager.pushMatrix();
            float var8 = 1.0F + var7 / 5.0F;
            GlStateManager.translate((float)(var2 + 8), (float)(var3 + 12), 0.0F);
            GlStateManager.scale(1.0F / var8, (var8 + 1.0F) / 2.0F, 1.0F);
            GlStateManager.translate((float)(-(var2 + 8)), (float)(-(var3 + 12)), 0.0F);
         }

         this.itemRenderer.renderItemAndEffectIntoGUI(var6, var2, var3);
         if (var7 > 0.0F) {
            GlStateManager.popMatrix();
         }

         this.itemRenderer.renderItemOverlays(this.mc.fontRendererObj, var6, var2, var3);
      }

   }

   public void updateTick() {
      if (this.recordPlayingUpFor > 0) {
         --this.recordPlayingUpFor;
      }

      if (this.titlesTimer > 0) {
         --this.titlesTimer;
         if (this.titlesTimer <= 0) {
            this.displayedTitle = "";
            this.displayedSubTitle = "";
         }
      }

      ++this.updateCounter;
      this.streamIndicator.updateStreamAlpha();
      if (this.mc.thePlayer != null) {
         ItemStack var2 = this.mc.thePlayer.inventory.getCurrentItem();
         Scaffold var3 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
         if (var3.isEnabled() && (Boolean)var3.itemSpoof.getValue()) {
            int var4 = var3.getOriginalSlot();
            if (var4 >= 0) {
               var2 = this.mc.thePlayer.inventory.getStackInSlot(var4);
            }
         }

         AutoBlockIn var6 = (AutoBlockIn)((AutoBlockIn)Client.getModuleManager().getObjectForClass(AutoBlockIn.class)).getModule();
         if (var6.isEnabled() && (Boolean)var6.spoof.getValue()) {
            int var5 = var6.getPreviousSlot();
            if (var5 >= 0) {
               var2 = this.mc.thePlayer.inventory.getStackInSlot(var5);
            }
         }

         if (var2 == null) {
            this.remainingHighlightTicks = 0;
         } else if (this.highlightingItemStack != null && var2.getItem() == this.highlightingItemStack.getItem() && ItemStack.areItemStackTagsEqual(var2, this.highlightingItemStack) && (var2.isItemStackDamageable() || var2.getMetadata() == this.highlightingItemStack.getMetadata())) {
            if (this.remainingHighlightTicks > 0) {
               --this.remainingHighlightTicks;
            }
         } else {
            this.remainingHighlightTicks = 40;
         }

         this.highlightingItemStack = var2;
      }

   }

   public void setRecordPlayingMessage(String var1) {
      this.setRecordPlaying(I18n.format("record.nowPlaying", new Object[]{var1}), true);
   }

   public void setRecordPlaying(String var1, boolean var2) {
      this.recordPlaying = var1;
      this.recordPlayingUpFor = 60;
      this.recordIsPlaying = var2;
   }

   public void displayTitle(String var1, String var2, int var3, int var4, int var5) {
      if (var1 == null && var2 == null && var3 < 0 && var4 < 0 && var5 < 0) {
         this.displayedTitle = "";
         this.displayedSubTitle = "";
         this.titlesTimer = 0;
      } else if (var1 != null) {
         this.displayedTitle = var1;
         this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
      } else if (var2 != null) {
         this.displayedSubTitle = var2;
      } else {
         if (var3 >= 0) {
            this.titleFadeIn = var3;
         }

         if (var4 >= 0) {
            this.titleDisplayTime = var4;
         }

         if (var5 >= 0) {
            this.titleFadeOut = var5;
         }

         if (this.titlesTimer > 0) {
            this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
         }
      }

   }

   public void setRecordPlaying(IChatComponent var1, boolean var2) {
      this.setRecordPlaying(var1.getUnformattedText(), var2);
   }

   public GuiNewChat getChatGUI() {
      return this.persistantChatGUI;
   }

   public int getUpdateCounter() {
      return this.updateCounter;
   }

   public FontRenderer getFontRenderer() {
      return this.mc.fontRendererObj;
   }

   public GuiSpectator getSpectatorGui() {
      return this.spectatorGui;
   }

   public GuiPlayerTabOverlay getTabList() {
      return this.overlayPlayerList;
   }

   public void resetPlayersOverlayFooterHeader() {
      this.overlayPlayerList.resetFooterHeader();
   }

   public static boolean lambda$renderScoreboard$0(Score var0) {
      return var0.getPlayerName() != null && !var0.getPlayerName().startsWith("#");
   }
}
