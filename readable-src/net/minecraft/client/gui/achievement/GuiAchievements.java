package net.minecraft.client.gui.achievement;

import java.io.IOException;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

public class GuiAchievements extends GuiScreen implements IProgressMeter {
   public static final int t;
   public static final int F;
   public static final int L;
   public static final int K;
   public static final ResourceLocation ACHIEVEMENT_BACKGROUND;
   public GuiScreen parentScreen;
   public int d = 256;
   public int Y = 202;
   public int g;
   public int V;
   public float C = 1.0F;
   public double s;
   public double I;
   public double r;
   public double o;
   public double T;
   public double b;
   public int x;
   public StatFileWriter statFileWriter;
   public boolean loadingAchievements = true;
   public static final long w = 150L;

   public GuiAchievements(GuiScreen var1, StatFileWriter var2) {
      this.parentScreen = var1;
      this.statFileWriter = var2;
      short var3 = 141;
      short var4 = 141;
      this.s = this.r = this.T = (double)(AchievementList.openInventory.displayColumn * 24 - var3 / 2 - 12);
      this.I = this.o = this.b = (double)(AchievementList.openInventory.displayRow * 24 - var4 / 2);
   }

   public void initGui() {
      this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus$EnumState.REQUEST_STATS));
      this.buttonList.clear();
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (!this.loadingAchievements && var1.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      } else {
         super.keyTyped(var1, var2);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      if (this.loadingAchievements) {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats", new Object[0]), this.width / 2, this.height / 2, 16777215);
         this.drawCenteredString(this.fontRendererObj, lanSearchStates[(int)(Minecraft.getSystemTime() / w % (long)lanSearchStates.length)], this.width / 2, this.height / 2 + this.fontRendererObj.FONT_HEIGHT * 2, 16777215);
      }

      if (Mouse.isButtonDown(0)) {
         int var5 = (this.width - this.d) / 2;
         int var6 = (this.height - this.Y) / 2;
         int var7 = var5 + 8;
         int var8 = var6 + 17;
         if ((this.x == 0 || this.x == 1) && var1 >= var7 && var1 < var7 + 224 && var2 >= var8 && var2 < var8 + 155) {
            if (this.x == 0) {
               this.x = 1;
            }

            this.r -= (double)((float)(var1 - this.g) * this.C);
            this.o -= (double)((float)(var2 - this.V) * this.C);
            this.T = this.s = this.r;
            this.b = this.I = this.o;
            this.g = var1;
            this.V = var2;
         }
      }

      this.x = 0;
      int var12 = Mouse.getDWheel();
      float var13 = this.C;
      if (var12 < 0) {
         this.C += 0.25F;
      }

      if (var12 > 0) {
         this.C -= 0.25F;
      }

      this.C = MathHelper.clamp_float(this.C, 1.0F, 2.0F);
      if (this.C != var13) {
         float var10000 = var13 - this.C;
         float var14 = var13 * (float)this.d;
         float var9 = var13 * (float)this.Y;
         float var10 = this.C * (float)this.d;
         float var11 = this.C * (float)this.Y;
         this.r -= (double)((var10 - var14) * 0.5F);
         this.o -= (double)((var11 - var9) * 0.5F);
         this.T = this.s = this.r;
         this.b = this.I = this.o;
      }

      if (this.T < (double)t) {
         this.T = (double)t;
      }

      if (this.b < (double)F) {
         this.b = (double)F;
      }

      if (this.T >= (double)L) {
         this.T = (double)(L - 1);
      }

      if (this.b >= (double)K) {
         this.b = (double)(K - 1);
      }

      this.drawDefaultBackground();
      this.drawAchievementScreen(var1, var2, var3);
      GlStateManager.disableLighting();
      GlStateManager.disableDepth();
      this.drawTitle();
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
   }

   public void doneLoading() {
      if (this.loadingAchievements) {
         this.loadingAchievements = false;
      }

   }

   public void updateScreen() {
      if (!this.loadingAchievements) {
         this.s = this.r;
         this.I = this.o;
         double var2 = this.T - this.r;
         double var4 = this.b - this.o;
         if (var2 * var2 + var4 * var4 < (double)4.0F) {
            this.r += var2;
            this.o += var4;
         }

         this.r += var2 * 0.85;
         this.o += var4 * 0.85;
      }

   }

   public void drawTitle() {
      int var1 = (this.width - this.d) / 2;
      int var2 = (this.height - this.Y) / 2;
      this.fontRendererObj.drawStringWithShadow(I18n.format("gui.achievements", new Object[0]), (float)(var1 + 15), (float)(var2 + 5), 4210752);
   }

   public void drawAchievementScreen(int var1, int var2, float var3) {
      int var5 = MathHelper.floorDouble(this.s + (this.r - this.s) * (double)var3);
      int var6 = MathHelper.floorDouble(this.I + (this.o - this.I) * (double)var3);
      if (var5 < t) {
         var5 = t;
      }

      if (var6 < F) {
         var6 = F;
      }

      if (var5 >= L) {
         var5 = L - 1;
      }

      if (var6 >= K) {
         var6 = K - 1;
      }

      int var7 = (this.width - this.d) / 2;
      int var8 = (this.height - this.Y) / 2;
      int var9 = var7 + 16;
      int var10 = var8 + 17;
      this.zLevel = 0.0F;
      GlStateManager.depthFunc(518);
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var9, (float)var10, -200.0F);
      GlStateManager.scale(1.0F / this.C, 1.0F / this.C, 0.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();
      int var11 = var5 + 288 >> 4;
      int var12 = var6 + 288 >> 4;
      int var13 = (var5 + 288) % 16;
      int var14 = (var6 + 288) % 16;
      boolean var15 = true;
      boolean var16 = true;
      boolean var17 = true;
      boolean var18 = true;
      boolean var19 = true;
      Random var20 = new Random();
      float var21 = 16.0F / this.C;
      float var22 = 16.0F / this.C;

      for(int var23 = 0; (float)var23 * var21 - (float)var14 < 155.0F; ++var23) {
         float var24 = 0.6F - (float)(var12 + var23) / 25.0F * 0.3F;
         GlStateManager.color(var24, var24, var24, 1.0F);

         for(int var25 = 0; (float)var25 * var22 - (float)var13 < 224.0F; ++var25) {
            var20.setSeed((long)(this.mc.getSession().getPlayerID().hashCode() + var11 + var25 + (var12 + var23) * 16));
            int var26 = var20.nextInt(1 + var12 + var23) + (var12 + var23) / 2;
            TextureAtlasSprite var27 = this.w(Blocks.sand);
            if (var26 <= 37 && var12 + var23 != 35) {
               if (var26 == 22) {
                  if (var20.nextInt(2) == 0) {
                     var27 = this.w(Blocks.diamond_ore);
                  } else {
                     var27 = this.w(Blocks.redstone_ore);
                  }
               } else if (var26 == 10) {
                  var27 = this.w(Blocks.iron_ore);
               } else if (var26 == 8) {
                  var27 = this.w(Blocks.coal_ore);
               } else if (var26 > 4) {
                  var27 = this.w(Blocks.stone);
               } else if (var26 > 0) {
                  var27 = this.w(Blocks.dirt);
               }
            } else {
               Block var28 = Blocks.bedrock;
               var27 = this.w(var28);
            }

            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.drawTexturedModalRect(var25 * 16 - var13, var23 * 16 - var14, var27, 16, 16);
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);

      for(int var34 = 0; var34 < AchievementList.achievementList.size(); ++var34) {
         Achievement var36 = (Achievement)AchievementList.achievementList.get(var34);
         if (var36.parentAchievement != null) {
            int var38 = var36.displayColumn * 24 - var5 + 11;
            int var40 = var36.displayRow * 24 - var6 + 11;
            int var43 = var36.parentAchievement.displayColumn * 24 - var5 + 11;
            int var46 = var36.parentAchievement.displayRow * 24 - var6 + 11;
            boolean var29 = this.statFileWriter.hasAchievementUnlocked(var36);
            boolean var30 = this.statFileWriter.canUnlockAchievement(var36);
            int var31 = this.statFileWriter.J(var36);
            if (var31 <= 4) {
               int var32 = -16777216;
               if (var29) {
                  var32 = -6250336;
               } else if (var30) {
                  var32 = -16711936;
               }

               this.l(var38, var43, var40, var32);
               this.q(var43, var40, var46, var32);
               if (var38 > var43) {
                  this.drawTexturedModalRect(var38 - 11 - 7, var40 - 5, 114, 234, 7, 11);
               } else if (var38 < var43) {
                  this.drawTexturedModalRect(var38 + 11, var40 - 5, 107, 234, 7, 11);
               } else if (var40 > var46) {
                  this.drawTexturedModalRect(var38 - 5, var40 - 11 - 7, 96, 234, 11, 7);
               } else if (var40 < var46) {
                  this.drawTexturedModalRect(var38 - 5, var40 + 11, 96, 241, 11, 7);
               }
            }
         }
      }

      Achievement var35 = null;
      float var37 = (float)(var1 - var9) * this.C;
      float var39 = (float)(var2 - var10) * this.C;
      RenderHelper.enableGUIStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableColorMaterial();

      for(int var41 = 0; var41 < AchievementList.achievementList.size(); ++var41) {
         Achievement var44 = (Achievement)AchievementList.achievementList.get(var41);
         int var47 = var44.displayColumn * 24 - var5;
         int var49 = var44.displayRow * 24 - var6;
         if (var47 >= -24 && var49 >= -24 && (float)var47 <= 224.0F * this.C && (float)var49 <= 155.0F * this.C) {
            int var51 = this.statFileWriter.J(var44);
            if (this.statFileWriter.hasAchievementUnlocked(var44)) {
               float var53 = 0.75F;
               GlStateManager.color(var53, var53, var53, 1.0F);
            } else if (this.statFileWriter.canUnlockAchievement(var44)) {
               float var54 = 1.0F;
               GlStateManager.color(var54, var54, var54, 1.0F);
            } else if (var51 < 3) {
               float var55 = 0.3F;
               GlStateManager.color(var55, var55, var55, 1.0F);
            } else if (var51 == 3) {
               float var56 = 0.2F;
               GlStateManager.color(var56, var56, var56, 1.0F);
            } else {
               if (var51 != 4) {
                  continue;
               }

               float var57 = 0.1F;
               GlStateManager.color(var57, var57, var57, 1.0F);
            }

            this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
            if (var44.getSpecial()) {
               this.drawTexturedModalRect(var47 - 2, var49 - 2, 26, 202, 26, 26);
            } else {
               this.drawTexturedModalRect(var47 - 2, var49 - 2, 0, 202, 26, 26);
            }

            if (!this.statFileWriter.canUnlockAchievement(var44)) {
               float var58 = 0.1F;
               GlStateManager.color(var58, var58, var58, 1.0F);
               this.itemRender.isNotRenderingEffectsInGUI(false);
            }

            GlStateManager.enableLighting();
            GlStateManager.enableCull();
            this.itemRender.renderItemAndEffectIntoGUI(var44.theItemStack, var47 + 3, var49 + 3);
            GlStateManager.blendFunc(770, 771);
            GlStateManager.disableLighting();
            if (!this.statFileWriter.canUnlockAchievement(var44)) {
               this.itemRender.isNotRenderingEffectsInGUI(true);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (var37 >= (float)var47 && var37 <= (float)(var47 + 22) && var39 >= (float)var49 && var39 <= (float)(var49 + 22)) {
               var35 = var44;
            }
         }
      }

      GlStateManager.disableDepth();
      GlStateManager.enableBlend();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
      this.drawTexturedModalRect(var7, var8, 0, 0, this.d, this.Y);
      this.zLevel = 0.0F;
      GlStateManager.depthFunc(515);
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      super.drawScreen(var1, var2, var3);
      if (var35 != null) {
         String var42 = var35.getStatName().getUnformattedText();
         String var45 = var35.getDescription();
         int var48 = var1 + 12;
         int var50 = var2 - 4;
         int var52 = this.statFileWriter.J(var35);
         if (this.statFileWriter.canUnlockAchievement(var35)) {
            int var59 = Math.max(this.fontRendererObj.getStringWidthCached(var42), 120);
            int var62 = this.fontRendererObj.splitStringWidth(var45, var59);
            if (this.statFileWriter.hasAchievementUnlocked(var35)) {
               var62 += 12;
            }

            this.drawGradientRect(var48 - 3, var50 - 3, var48 + var59 + 3, var50 + var62 + 3 + 12, -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(var45, var48, var50 + 12, var59, -6250336);
            if (this.statFileWriter.hasAchievementUnlocked(var35)) {
               this.fontRendererObj.drawStringWithShadow(I18n.format("achievement.taken", new Object[0]), (double)((float)var48), (double)((float)(var50 + var62 + 4)), -7302913);
            }
         } else if (var52 == 3) {
            var42 = I18n.format("achievement.unknown", new Object[0]);
            int var60 = Math.max(this.fontRendererObj.getStringWidthCached(var42), 120);
            String var63 = (new ChatComponentTranslation("achievement.requires", new Object[]{var35.parentAchievement.getStatName()})).getUnformattedText();
            int var33 = this.fontRendererObj.splitStringWidth(var63, var60);
            this.drawGradientRect(var48 - 3, var50 - 3, var48 + var60 + 3, var50 + var33 + 12 + 3, -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(var63, var48, var50 + 12, var60, -9416624);
         } else if (var52 < 3) {
            int var61 = Math.max(this.fontRendererObj.getStringWidthCached(var42), 120);
            String var64 = (new ChatComponentTranslation("achievement.requires", new Object[]{var35.parentAchievement.getStatName()})).getUnformattedText();
            int var65 = this.fontRendererObj.splitStringWidth(var64, var61);
            this.drawGradientRect(var48 - 3, var50 - 3, var48 + var61 + 3, var50 + var65 + 12 + 3, -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(var64, var48, var50 + 12, var61, -9416624);
         } else {
            var42 = null;
         }

         if (var42 != null) {
            this.fontRendererObj.drawStringWithShadow(var42, (double)((float)var48), (double)((float)var50), this.statFileWriter.canUnlockAchievement(var35) ? (var35.getSpecial() ? -128 : -1) : (var35.getSpecial() ? -8355776 : -8355712));
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.enableLighting();
      RenderHelper.disableStandardItemLighting();
   }

   public TextureAtlasSprite w(Block var1) {
      return Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(var1.getDefaultState());
   }

   public boolean doesGuiPauseGame() {
      return !this.loadingAchievements;
   }

   static {
      t = AchievementList.minDisplayColumn * 24 - 112;
      F = AchievementList.minDisplayRow * 24 - 112;
      L = AchievementList.maxDisplayColumn * 24 - 77;
      K = AchievementList.maxDisplayRow * 24 - 77;
      ACHIEVEMENT_BACKGROUND = new ResourceLocation("textures/gui/achievement/achievement_background.png");
   }
}
