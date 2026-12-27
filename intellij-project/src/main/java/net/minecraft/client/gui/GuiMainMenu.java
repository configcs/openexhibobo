package net.minecraft.client.gui;

import client.management.RealmsNotificationManager;
import client.minecraft.CustomPanorama;
import client.minecraft.CustomPanoramaProperties;
import client.minecraft.Reflector;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

public class GuiMainMenu extends GuiScreen implements GuiYesNoCallback {
   public static final AtomicInteger o = new AtomicInteger(0);
   public static final Logger logger = LogManager.getLogger();
   public static final Random RANDOM = new Random();
   public float updateCounter;
   public String splashText = "missingno";
   public GuiButton buttonResetDemo;
   public int panoramaTimer;
   public DynamicTexture viewportTexture;
   public boolean s = true;
   public final Object threadLock = new Object();
   public String openGLWarning1;
   public String openGLWarning2 = "Please click §nhere§r for more information.";
   public String openGLWarningLink;
   public static final ResourceLocation splashTexts = new ResourceLocation("texts/splashes.txt");
   public static final ResourceLocation minecraftTitleTextures = new ResourceLocation("textures/gui/title/minecraft.png");
   public static final ResourceLocation[] titlePanoramaPaths = new ResourceLocation[]{new ResourceLocation("textures/gui/title/background/panorama_0.png"), new ResourceLocation("textures/gui/title/background/panorama_1.png"), new ResourceLocation("textures/gui/title/background/panorama_2.png"), new ResourceLocation("textures/gui/title/background/panorama_3.png"), new ResourceLocation("textures/gui/title/background/panorama_4.png"), new ResourceLocation("textures/gui/title/background/panorama_5.png")};
   public static final String Q;
   public int H;
   public int w;
   public int y;
   public int l;
   public int n;
   public int Z;
   public ResourceLocation backgroundTexture;
   public GuiButton realmsButton;
   public boolean q = false;
   public GuiScreen c;
   public GuiButton g;
   public GuiScreen z;
   public static final long jb = 1000L;

   public GuiMainMenu() {
      BufferedReader var2 = null;

      try {
         ArrayList var3 = Lists.newArrayList();
         var2 = new BufferedReader(new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(splashTexts).getInputStream(), Charsets.UTF_8));

         String var4;
         while((var4 = var2.readLine()) != null) {
            var4 = var4.trim();
            if (!var4.isEmpty()) {
               var3.add(var4);
            }
         }

         if (!var3.isEmpty()) {
            do {
               this.splashText = (String)var3.get(RANDOM.nextInt(var3.size()));
            } while(this.splashText.hashCode() == 125780783);
         }
      } catch (IOException var13) {
      } finally {
         if (var2 != null) {
            try {
               var2.close();
            } catch (IOException var12) {
            }
         }

      }

      this.updateCounter = RANDOM.nextFloat();
      this.openGLWarning1 = "";
      if (!GLContext.getCapabilities().OpenGL20 && !OpenGlHelper.areShadersSupported()) {
         this.openGLWarning1 = I18n.format("title.oldgl1", new Object[0]);
         this.openGLWarning2 = I18n.format("title.oldgl2", new Object[0]);
         this.openGLWarningLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
      }

   }

   public boolean J() {
      return Minecraft.getMinecraft().gameSettings.getOptionOrdinalValue(GameSettings$Options.REALMS_NOTIFICATIONS) && this.c != null;
   }

   public void updateScreen() {
      ++this.panoramaTimer;
      if (this.J()) {
         this.c.updateScreen();
      }

   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void keyTyped(char var1, int var2) throws IOException {
   }

   public void P() {
      this.viewportTexture = new DynamicTexture(256, 256);
      this.backgroundTexture = this.mc.getTextureManager().getDynamicTextureLocation("background", this.viewportTexture);
   }

   public void initGui() {
      this.P();
      Calendar var2 = Calendar.getInstance();
      var2.setTime(new Date());
      if (var2.get(2) + 1 == 12 && var2.get(5) == 24) {
         this.splashText = "Merry X-mas!";
      } else if (var2.get(2) + 1 == 1 && var2.get(5) == 1) {
         this.splashText = "Happy new year!";
      } else if (var2.get(2) + 1 == 10 && var2.get(5) == 31) {
         this.splashText = "OOoooOOOoooo! Spooky!";
      }

      boolean var3 = true;
      int var4 = this.height / 4 + 48;
      if (this.mc.r()) {
         this.addDemoButtons(var4, 24);
      } else {
         this.addSingleplayerMultiplayerButtons(var4, 24);
      }

      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, var4 + 72 + 12, 98, 20, I18n.format("menu.options", new Object[0])));
      this.buttonList.add(new GuiButton(4, this.width / 2 + 2, var4 + 72 + 12, 98, 20, I18n.format("menu.quit", new Object[0])));
      this.buttonList.add(new GuiButtonLanguage(5, this.width / 2 - 124, var4 + 72 + 12));
      synchronized(this.threadLock) {
         this.w = this.fontRendererObj.getStringWidthCached(this.openGLWarning1);
         this.H = this.fontRendererObj.getStringWidthCached(this.openGLWarning2);
         int var6 = Math.max(this.w, this.H);
         this.y = (this.width - var6) / 2;
         this.l = ((GuiButton)this.buttonList.get(0)).yPosition - 24;
         this.n = this.y + var6;
         this.Z = this.l + 24;
      }

      this.mc.setConnectedToRealms(false);
      if (RealmsNotificationManager.isRealmsAvailable() && Minecraft.getMinecraft().gameSettings.getOptionOrdinalValue(GameSettings$Options.REALMS_NOTIFICATIONS) && !this.q) {
         this.c = RealmsNotificationManager.getGuiScreenForGuiScreen(this);
         this.q = true;
      }

      if (this.J()) {
         this.c.setGuiSize(this.width, this.height);
         this.c.initGui();
      }

   }

   public void addSingleplayerMultiplayerButtons(int var1, int var2) {
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, var1, I18n.format("menu.singleplayer", new Object[0])));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 100, var1 + var2 * 1, I18n.format("menu.multiplayer", new Object[0])));
      if (Reflector.reflectorConstructor_7.exists()) {
         this.buttonList.add(this.realmsButton = new GuiButton(14, this.width / 2 + 2, var1 + var2 * 2, 98, 20, I18n.format("menu.online", new Object[0]).replace("Minecraft", "").trim()));
         this.buttonList.add(this.g = new GuiButton(6, this.width / 2 - 100, var1 + var2 * 2, 98, 20, I18n.format("fml.menu.mods", new Object[0])));
      } else {
         this.buttonList.add(this.realmsButton = new GuiButton(14, this.width / 2 - 100, var1 + var2 * 2, I18n.format("menu.online", new Object[0])));
      }

   }

   public void addDemoButtons(int var1, int var2) {
      this.buttonList.add(new GuiButton(11, this.width / 2 - 100, var1, I18n.format("menu.playdemo", new Object[0])));
      this.buttonList.add(this.buttonResetDemo = new GuiButton(12, this.width / 2 - 100, var1 + var2 * 1, I18n.format("menu.resetdemo", new Object[0])));
      ISaveFormat var3 = this.mc.getSaveLoader();
      WorldInfo var4 = var3.getWorldInfo("Demo_World");
      if (var4 == null) {
         this.buttonResetDemo.enabled = false;
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
      }

      if (var1.id == 5) {
         this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
      }

      if (var1.id == 1) {
         this.mc.displayGuiScreen(new GuiSelectWorld(this));
      }

      if (var1.id == 2) {
         this.mc.displayGuiScreen(new GuiMultiplayer(this));
      }

      if (var1.id == 14 && this.realmsButton.visible) {
         this.R();
      }

      if (var1.id == 4) {
         this.mc.shutdown();
      }

      if (var1.id == 6 && Reflector.reflectorConstructor_7.exists()) {
         this.mc.displayGuiScreen((GuiScreen)Reflector.newInstance(Reflector.reflectorConstructor_7, new Object[]{this}));
      }

      if (var1.id == 11) {
         this.mc.launchIntegratedServer("Demo_World", "Demo_World", DemoWorldServer.demoWorldSettings);
      }

      if (var1.id == 12) {
         ISaveFormat var2 = this.mc.getSaveLoader();
         WorldInfo var3 = var2.getWorldInfo("Demo_World");
         if (var3 != null) {
            GuiYesNo var4 = GuiSelectWorld.makeDeleteWorldYesNo(this, var3.getWorldName(), 12);
            this.mc.displayGuiScreen(var4);
         }
      }

   }

   public void R() {
      RealmsNotificationManager.processGuiScreen(this);
   }

   public void confirmClicked(boolean var1, int var2) {
      if (var1 && var2 == 12) {
         ISaveFormat var7 = this.mc.getSaveLoader();
         var7.flushCache();
         var7.deleteWorldDirectory("Demo_World");
         this.mc.displayGuiScreen(this);
      } else if (var2 == 13) {
         if (var1) {
            try {
               Class var4 = Class.forName("java.awt.Desktop");
               Object var5 = var4.getMethod("getDesktop").invoke((Object)null);
               var4.getMethod("browse", URI.class).invoke(var5, new URI(this.openGLWarningLink));
            } catch (Throwable var6) {
               logger.error("Couldn't open link", var6);
            }
         }

         this.mc.displayGuiScreen(this);
      }

   }

   public void drawPanorama(int var1, int var2, float var3) {
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      GlStateManager.matrixMode(5889);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
      GlStateManager.matrixMode(5888);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.disableCull();
      GlStateManager.depthMask(false);
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      byte var7 = 8;
      int var8 = 64;
      CustomPanoramaProperties var9 = CustomPanorama.getCustomPanoramaProperties();
      if (var9 != null) {
         var8 = var9.getBlur1();
      }

      for(int var10 = 0; var10 < var8; ++var10) {
         GlStateManager.pushMatrix();
         float var11 = ((float)(var10 % var7) / (float)var7 - 0.5F) / 64.0F;
         float var12 = ((float)(var10 / var7) / (float)var7 - 0.5F) / 64.0F;
         float var13 = 0.0F;
         GlStateManager.translate(var11, var12, var13);
         GlStateManager.rotate(MathHelper.sin(((float)this.panoramaTimer + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(-((float)this.panoramaTimer + var3) * 0.1F, 0.0F, 1.0F, 0.0F);

         for(int var14 = 0; var14 < 6; ++var14) {
            GlStateManager.pushMatrix();
            if (var14 == 1) {
               GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var14 == 2) {
               GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var14 == 3) {
               GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var14 == 4) {
               GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var14 == 5) {
               GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            ResourceLocation[] var15 = titlePanoramaPaths;
            if (var9 != null) {
               var15 = var9.getResourceArray();
            }

            this.mc.getTextureManager().bindTexture(var15[var14]);
            var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            int var16 = 255 / (var10 + 1);
            float var17 = 0.0F;
            var6.pos((double)-1.0F, (double)-1.0F, (double)1.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var16).w();
            var6.pos((double)1.0F, (double)-1.0F, (double)1.0F).tex((double)1.0F, (double)0.0F).color(255, 255, 255, var16).w();
            var6.pos((double)1.0F, (double)1.0F, (double)1.0F).tex((double)1.0F, (double)1.0F).color(255, 255, 255, var16).w();
            var6.pos((double)-1.0F, (double)1.0F, (double)1.0F).tex((double)0.0F, (double)1.0F).color(255, 255, 255, var16).w();
            var5.draw();
            GlStateManager.popMatrix();
         }

         GlStateManager.popMatrix();
         GlStateManager.colorMask(true, true, true, false);
      }

      var6.setTranslation((double)0.0F, (double)0.0F, (double)0.0F);
      GlStateManager.colorMask(true, true, true, true);
      GlStateManager.matrixMode(5889);
      GlStateManager.popMatrix();
      GlStateManager.matrixMode(5888);
      GlStateManager.popMatrix();
      GlStateManager.depthMask(true);
      GlStateManager.enableCull();
      GlStateManager.enableDepth();
   }

   public void rotateAndBlurSkybox(float var1) {
      this.mc.getTextureManager().bindTexture(this.backgroundTexture);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.colorMask(true, true, true, false);
      Tessellator var3 = Tessellator.getInstance();
      WorldRenderer var4 = var3.getWorldRenderer();
      var4.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      GlStateManager.disableAlpha();
      byte var5 = 3;
      int var6 = 3;
      CustomPanoramaProperties var7 = CustomPanorama.getCustomPanoramaProperties();
      if (var7 != null) {
         var6 = var7.getBlur2();
      }

      for(int var8 = 0; var8 < var6; ++var8) {
         float var9 = 1.0F / (float)(var8 + 1);
         int var10 = this.width;
         int var11 = this.height;
         float var12 = (float)(var8 - var5 / 2) / 256.0F;
         var4.pos((double)var10, (double)var11, (double)this.zLevel).tex((double)(0.0F + var12), (double)1.0F).color(1.0F, 1.0F, 1.0F, var9).w();
         var4.pos((double)var10, (double)0.0F, (double)this.zLevel).tex((double)(1.0F + var12), (double)1.0F).color(1.0F, 1.0F, 1.0F, var9).w();
         var4.pos((double)0.0F, (double)0.0F, (double)this.zLevel).tex((double)(1.0F + var12), (double)0.0F).color(1.0F, 1.0F, 1.0F, var9).w();
         var4.pos((double)0.0F, (double)var11, (double)this.zLevel).tex((double)(0.0F + var12), (double)0.0F).color(1.0F, 1.0F, 1.0F, var9).w();
      }

      var3.draw();
      GlStateManager.enableAlpha();
      GlStateManager.colorMask(true, true, true, true);
   }

   public void renderSkybox(int var1, int var2, float var3) {
      this.mc.getFramebuffer().unbindFramebuffer();
      GlStateManager.viewport(0, 0, 256, 256);
      this.drawPanorama(var1, var2, var3);
      this.rotateAndBlurSkybox(var3);
      int var5 = 3;
      CustomPanoramaProperties var6 = CustomPanorama.getCustomPanoramaProperties();
      if (var6 != null) {
         var5 = var6.getBlur3();
      }

      for(int var7 = 0; var7 < var5; ++var7) {
         this.rotateAndBlurSkybox(var3);
         this.rotateAndBlurSkybox(var3);
      }

      this.mc.getFramebuffer().bindFramebuffer(true);
      GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      float var14 = this.width > this.height ? 120.0F / (float)this.width : 120.0F / (float)this.height;
      float var8 = (float)this.height * var14 / 256.0F;
      float var9 = (float)this.width * var14 / 256.0F;
      int var10 = this.width;
      int var11 = this.height;
      Tessellator var12 = Tessellator.getInstance();
      WorldRenderer var13 = var12.getWorldRenderer();
      var13.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var13.pos((double)0.0F, (double)var11, (double)this.zLevel).tex((double)(0.5F - var8), (double)(0.5F + var9)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var13.pos((double)var10, (double)var11, (double)this.zLevel).tex((double)(0.5F - var8), (double)(0.5F - var9)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var13.pos((double)var10, (double)0.0F, (double)this.zLevel).tex((double)(0.5F + var8), (double)(0.5F - var9)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var13.pos((double)0.0F, (double)0.0F, (double)this.zLevel).tex((double)(0.5F + var8), (double)(0.5F + var9)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var12.draw();
   }

   public void drawScreen(int var1, int var2, float var3) {
      GlStateManager.disableAlpha();
      this.renderSkybox(var1, var2, var3);
      GlStateManager.enableAlpha();
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      short var7 = 274;
      int var8 = this.width / 2 - var7 / 2;
      byte var9 = 30;
      int var10 = -2130706433;
      int var11 = 16777215;
      int var12 = 0;
      int var13 = Integer.MIN_VALUE;
      CustomPanoramaProperties var14 = CustomPanorama.getCustomPanoramaProperties();
      if (var14 != null) {
         var10 = var14.getOverlay1Top();
         var11 = var14.getOverlay1Bottom();
         var12 = var14.getOverlay2Top();
         var13 = var14.getOverlay2Bottom();
      }

      if (var10 != 0 || var11 != 0) {
         this.drawGradientRect(0, 0, this.width, this.height, var10, var11);
      }

      if (var12 != 0 || var13 != 0) {
         this.drawGradientRect(0, 0, this.width, this.height, var12, var13);
      }

      this.mc.getTextureManager().bindTexture(minecraftTitleTextures);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      if ((double)this.updateCounter < 1.0E-4) {
         this.drawTexturedModalRect(var8 + 0, var9 + 0, 0, 0, 99, 44);
         this.drawTexturedModalRect(var8 + 99, var9 + 0, 129, 0, 27, 44);
         this.drawTexturedModalRect(var8 + 99 + 26, var9 + 0, 126, 0, 3, 44);
         this.drawTexturedModalRect(var8 + 99 + 26 + 3, var9 + 0, 99, 0, 26, 44);
         this.drawTexturedModalRect(var8 + 155, var9 + 0, 0, 45, 155, 44);
      } else {
         this.drawTexturedModalRect(var8 + 0, var9 + 0, 0, 0, 155, 44);
         this.drawTexturedModalRect(var8 + 155, var9 + 0, 0, 45, 155, 44);
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate((float)(this.width / 2 + 90), 70.0F, 0.0F);
      GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
      float var15 = 1.8F - MathHelper.abs(MathHelper.sin((float)(Minecraft.getSystemTime() % jb) / 1000.0F * (float)Math.PI * 2.0F) * 0.1F);
      var15 = var15 * 100.0F / (float)(this.fontRendererObj.getStringWidthCached(this.splashText) + 32);
      GlStateManager.scale(var15, var15, var15);
      this.drawCenteredString(this.fontRendererObj, this.splashText, 0, -8, -256);
      GlStateManager.popMatrix();
      String var16 = "Minecraft 1.8.9";
      if (this.mc.r()) {
         var16 = var16 + " Demo";
      }

      if (Reflector.reflectorMethod_14.exists()) {
         Object var17 = Reflector.invokeStaticObject(Reflector.reflectorMethod_17, new Object[0]);
         List var18 = Lists.reverse((List)Reflector.invokeObject(var17, Reflector.reflectorMethod_14, new Object[]{true}));

         for(int var19 = 0; var19 < var18.size(); ++var19) {
            String var20 = (String)var18.get(var19);
            if (!Strings.isNullOrEmpty(var20)) {
               this.Q(this.fontRendererObj, var20, 2, this.height - (10 + var19 * (this.fontRendererObj.FONT_HEIGHT + 1)), 16777215);
            }
         }

         if (Reflector.reflectorMethod_71.exists()) {
            Reflector.invokeStaticObject(Reflector.reflectorMethod_71, new Object[]{this, this.fontRendererObj, this.width, this.height});
         }
      } else {
         this.Q(this.fontRendererObj, var16, 2, this.height - 10, -1);
      }

      String var22 = "Copyright Mojang AB. Do not distribute!";
      this.Q(this.fontRendererObj, var22, this.width - this.fontRendererObj.getStringWidthCached(var22) - 2, this.height - 10, -1);
      if (this.openGLWarning1 != null && this.openGLWarning1.length() > 0) {
         H((float)(this.y - 2), (float)(this.l - 2), (float)(this.n + 2), (float)(this.Z - 1), 1428160512);
         this.Q(this.fontRendererObj, this.openGLWarning1, this.y, this.l, -1);
         this.Q(this.fontRendererObj, this.openGLWarning2, (this.width - this.H) / 2, ((GuiButton)this.buttonList.get(0)).yPosition - 12, -1);
      }

      super.drawScreen(var1, var2, var3);
      if (this.J()) {
         this.c.drawScreen(var1, var2, var3);
      }

      if (this.z != null) {
         this.z.drawScreen(var1, var2, var3);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      synchronized(this.threadLock) {
         if (this.openGLWarning1.length() > 0 && var1 >= this.y && var1 <= this.n && var2 >= this.l && var2 <= this.Z) {
            GuiConfirmOpenLink var5 = new GuiConfirmOpenLink(this, this.openGLWarningLink, 13, true);
            var5.disableSecurityWarning();
            this.mc.displayGuiScreen(var5);
         }
      }

      if (this.J()) {
         this.c.mouseClicked(var1, var2, var3);
      }

   }

   public void onGuiClosed() {
      if (this.c != null) {
         this.c.onGuiClosed();
      }

   }

   static {
      Q = "Please click " + String.valueOf(EnumChatFormatting.UNDERLINE) + "here" + String.valueOf(EnumChatFormatting.RESET) + " for more information.";
   }
}
