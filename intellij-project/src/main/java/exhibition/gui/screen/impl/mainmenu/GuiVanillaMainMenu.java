package exhibition.gui.screen.impl.mainmenu;

import client.gui.ClientMainMenu;
import client.management.RealmsNotificationManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiButtonLanguage;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GLContext;

public class GuiVanillaMainMenu extends ClientMainMenu {
   public static final AtomicInteger counter = new AtomicInteger(0);
   public static final Logger LOGGER = LogManager.getLogger();
   public static final Random RANDOM = new Random();
   public float splashTextScale;
   public String splashText;
   public GuiButton guiButton;
   public boolean unusedFlag = true;
   public final Object threadLock = new Object();
   public String openGlWarning1;
   public String openGlWarning2;
   public String openGlWarningLink;
   public static final ResourceLocation resource = new ResourceLocation("texts/splashes.txt");
   public static final String DEFAULT_WARNING_LINK_TEXT;
   public int openGlWarning2Width;
   public int openGlWarning1Width;
   public int warningBoxLeft;
   public int warningBoxTop;
   public int warningBoxRight;
   public int warningBoxBottom;
   public GuiButton guiButton_2;
   public static final long WARNING_BOX_COLOR = -2288477574539509760L;
   public static final long SPLASH_PERIOD_MS = 1000L;

   public GuiVanillaMainMenu() {
      this.openGlWarning2 = DEFAULT_WARNING_LINK_TEXT;
      this.splashText = "missingno";

      try {
         this.loadSplashText();
      } catch (IOException var2) {
      }

      this.splashTextScale = RANDOM.nextFloat();
      this.openGlWarning1 = "";
      if (!GLContext.getCapabilities().OpenGL20 && !OpenGlHelper.areShadersSupported()) {
         this.openGlWarning1 = I18n.format("title.oldgl1", new Object[0]);
         this.openGlWarning2 = I18n.format("title.oldgl2", new Object[0]);
         this.openGlWarningLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
      }

   }

   public void loadSplashText() throws IOException {
      BufferedReader var1 = null;
      ArrayList var2 = new ArrayList();
      var1 = new BufferedReader(new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(resource).getInputStream(), Charsets.UTF_8));

      String var3;
      while((var3 = var1.readLine()) != null) {
         var3 = var3.trim();
         if (!var3.isEmpty()) {
            var2.add(var3);
         }
      }

      if (!var2.isEmpty()) {
         do {
            this.splashText = (String)var2.get(RANDOM.nextInt(var2.size()));
         } while(this.splashText.hashCode() == 125780783);
      }

      var1.close();
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void initGui() {
      super.initGui();
      Calendar var2 = Calendar.getInstance();
      var2.setTime(new Date());
      if (var2.get(2) + 1 == 11 && var2.get(5) == 9) {
         this.splashText = "Happy birthday, ez!";
      } else if (var2.get(2) + 1 == 6 && var2.get(5) == 1) {
         this.splashText = "Happy birthday, Notch!";
      } else if (var2.get(2) + 1 == 12 && var2.get(5) == 24) {
         this.splashText = "Merry X-mas!";
      } else if (var2.get(2) + 1 == 1 && var2.get(5) == 1) {
         this.splashText = "Happy new year!";
      } else if (var2.get(2) + 1 == 10 && var2.get(5) == 31) {
         this.splashText = "OOoooOOOoooo! Spooky!";
      }

      boolean var3 = true;
      int var4 = this.height / 4 + 48;
      this.addSingleplayerMultiplayerButtons(var4, 24);
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, var4 + 72 + 12, 98, 20, I18n.format("menu.options", new Object[0])));
      this.buttonList.add(new GuiButton(4, this.width / 2 + 2, var4 + 72 + 12, 98, 20, I18n.format("menu.quit", new Object[0])));
      this.buttonList.add(new GuiButtonLanguage(5, this.width / 2 - 124, var4 + 72 + 12));
      synchronized(this.threadLock) {
         this.openGlWarning1Width = this.fontRendererObj.getStringWidthCached(this.openGlWarning1);
         this.openGlWarning2Width = this.fontRendererObj.getStringWidthCached(this.openGlWarning2);
         int var7 = Math.max(this.openGlWarning1Width, this.openGlWarning2Width);
         this.warningBoxLeft = (this.width - var7) / 2;
         this.warningBoxTop = ((GuiButton)this.buttonList.get(0)).yPosition - 24;
         this.warningBoxRight = this.warningBoxLeft + var7;
         this.warningBoxBottom = this.warningBoxTop + 24;
      }
   }

   public void addSingleplayerMultiplayerButtons(int var1, int var2) {
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, var1, I18n.format("menu.singleplayer", new Object[0])));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 100, var1 + var2 * 1, I18n.format("menu.multiplayer", new Object[0])));
      this.buttonList.add(this.guiButton_2 = new GuiButton(14, this.width / 2 - 100, var1 + var2 * 2, I18n.format("menu.online", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
      } else if (var1.id == 5) {
         this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
      } else if (var1.id == 1) {
         this.mc.displayGuiScreen(new GuiSelectWorld(this));
      } else if (var1.id == 2) {
         this.mc.displayGuiScreen(new GuiMultiplayer(this));
      } else if (var1.id == 14 && this.guiButton_2.visible) {
         this.openRealms();
      } else if (var1.id == 4) {
         this.mc.shutdown();
      }

   }

   public void openRealms() {
      RealmsNotificationManager.processGuiScreen(this);
   }

   public void confirmClicked(boolean var1, int var2) {
      if (var2 == 13) {
         if (var1) {
            try {
               Class var3 = Class.forName("java.awt.Desktop");
               Object var4 = var3.getMethod("getDesktop").invoke((Object)null);
               var3.getMethod("browse", URI.class).invoke(var4, new URI(this.openGlWarningLink));
            } catch (Throwable var5) {
               LOGGER.error("Couldn't open link", var5);
            }
         }

         this.mc.displayGuiScreen(this);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      GlStateManager.enableAlpha();
      Tessellator var4 = Tessellator.getInstance();
      WorldRenderer var5 = var4.getWorldRenderer();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)(this.width / 2 + 90), 55.0F, 0.0F);
      GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
      float var6 = 1.8F;
      float var7 = var6 - MathHelper.abs(MathHelper.sin((float)(Minecraft.getSystemTime() % SPLASH_PERIOD_MS) / 1000.0F * (float)Math.PI * 2.0F) * 0.1F);
      var7 = var7 * 100.0F / (float)(this.fontRendererObj.getStringWidthCached(this.splashText) + 32);
      GlStateManager.scale(var7, var7, var7);
      this.drawCenteredString(this.fontRendererObj, this.splashText, 0, -8, -256);
      GlStateManager.popMatrix();
      String var8 = "Minecraft 1.8";
      this.Q(this.fontRendererObj, var8, 2, this.height - 10, -1);
      String var9 = "Copyright Mojang AB. Do not distribute!";
      this.Q(this.fontRendererObj, var9, this.width - this.fontRendererObj.getStringWidthCached(var9) - 2, this.height - 10, -1);
      if (this.openGlWarning1 != null && this.openGlWarning1.length() > 0) {
         H((float)(this.warningBoxLeft - 2), (float)(this.warningBoxTop - 2), (float)(this.warningBoxRight + 2), (float)(this.warningBoxBottom - 1), (int)WARNING_BOX_COLOR);
         this.Q(this.fontRendererObj, this.openGlWarning1, this.warningBoxLeft, this.warningBoxTop, -1);
         this.Q(this.fontRendererObj, this.openGlWarning2, (this.width - this.openGlWarning2Width) / 2, ((GuiButton)this.buttonList.get(0)).yPosition - 12, -1);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      synchronized(this.threadLock) {
         if (this.openGlWarning1.length() > 0 && var1 >= this.warningBoxLeft && var1 <= this.warningBoxRight && var2 >= this.warningBoxTop && var2 <= this.warningBoxBottom) {
            GuiConfirmOpenLink var5 = new GuiConfirmOpenLink(this, this.openGlWarningLink, 13, true);
            var5.disableSecurityWarning();
            this.mc.displayGuiScreen(var5);
         }

      }
   }

   static {
      DEFAULT_WARNING_LINK_TEXT = "Please click " + String.valueOf(EnumChatFormatting.UNDERLINE) + "here" + String.valueOf(EnumChatFormatting.RESET) + " for more information.";
   }
}
