package exhibition.gui.screen.impl.mainmenu;

import client.gui.altmanager.AccountButton;
import client.gui.screen.ParticleBackground;
import client.management.DiscordRpcManager;
import client.network.ForumContentFetcher;
import client.security.AuthenticationUtil;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.SmoothTransition;
import client.util.SmoothValue;
import exhibition.Client;
import exhibition.gui.altmanager.GuiAltManager;
import exhibition.module.impl.hud.HUD;
import java.awt.Color;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalDate;
import java.time.Month;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;

public class GuiModdedMainMenu extends GuiMainMenu {
   public ResourceLocation resource = new ResourceLocation("textures/skeetchainmail.png");
   public SmoothValue smoothValue;
   public SmoothTransition smoothTransition;
   public boolean fadingOut;
   public float cubeRotation = (float)MathUtil.randomInt(-90, 90);
   public String[] textArray = new String[]{"."};
   public String[] textArray_2 = new String[]{"."};
   public ParticleBackground particleBackground;
   public boolean isBirthday;
   public static boolean musicStarted = false;
   public static PositionedSoundRecord positionedSoundRecord;
   int spinTicks = 0;
   int unusedTickCount = 0;
   int unusedFrameCount = 0;
   float hue = (float)Math.random();
   public static final long AUTH_TOKEN = -9193201987512254504L;

   public GuiModdedMainMenu() {
      try {
         (new Thread(this::lambda$new$0)).start();
      } catch (Exception var2) {
      }

   }

   public void initGui() {
      this.P();
      this.mc.setConnectedToRealms(false);
      DiscordRpcManager.updatePresence("Main Menu", "");
      LocalDate var1 = LocalDate.now();
      LocalDate var2 = var1.withMonth(Month.JANUARY.getValue()).withDayOfMonth(10);
      LocalDate var3 = var2.plusDays(1L);
      this.isBirthday = !var1.isBefore(var2) && var1.isBefore(var3);
      this.particleBackground = new ParticleBackground((double)-50.0F, (double)-50.0F, (double)(this.width + 50), (double)(this.height + 50), 300, (double)0.5F, -1);
      this.smoothValue = new SmoothValue((double)MathUtil.randomInt(this.width - 20, 20), (double)MathUtil.randomInt(this.height - 20, 20));
      this.smoothTransition = new SmoothTransition(0.0F);
      this.buttonList.clear();
      String var4 = "Singleplayer";
      String var5 = "Multiplayer";
      String var6 = "Options";
      String var7 = "§cExit Game";
      String var8 = "Language";
      String var9 = "Accounts";
      int var10 = this.height / 4 + 48;
      byte var11 = 12;
      byte var12 = 63;
      int var13 = this.width / 2 - var12 / 2;
      this.buttonList.add(new AccountButton(0, var13, var10, var12, var11, var4));
      this.buttonList.add(new AccountButton(1, var13, var10 + 20, var12, var11, var5));
      this.buttonList.add(new AccountButton(2, var13, var10 + 80, var12, var11, var6));
      this.buttonList.add(new AccountButton(3, var13, var10 + 60, var12, var11, var8));
      this.buttonList.add(new AccountButton(4, var13, var10 + 40, var12, var11, var9));
      this.buttonList.add(new AccountButton(5, var13, var10 + 100, var12, var11, var7));
      if (AuthenticationUtil.getMagicConstant() == (int)AUTH_TOKEN && this.mc.displayWidth < 1920 && this.mc.displayHeight < 1080) {
         this.buttonList.add(new AccountButton(6, 2, this.height - 30, var12, var11, "Resize 1080p"));
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);

      try {
         if (var1 > 2 && var1 < 2 + this.mc.fontRendererObj.getStringWidthCached("Click Me!") && var2 > this.height - 12 && var2 < this.height - 1 && var3 == 0) {
            this.processURI((new URL("https://www.youtube.com/watch?v=dQw4w9WgXcQ")).toURI());
         }
      } catch (URISyntaxException var5) {
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(new GuiSelectWorld(this));
      } else if (var1.id == 1) {
         if (!Client.getAuthenticatedUser().isVerified()) {
            this.mc.displayGuiScreen(new GuiMultiplayer(this));
         }
      } else if (var1.id == 2) {
         this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
      } else if (var1.id == 3) {
         this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
      } else if (var1.id == 4) {
         this.mc.displayGuiScreen(new GuiAltManager(this));
      } else if (var1.id == 5) {
         this.mc.shutdown();
      } else if (var1.id == 6) {
         try {
            DisplayMode var3 = new DisplayMode(1920, 1080);
            Display.setDisplayMode(var3);
            this.mc.resize(1920, 1080);
            Display.setResizable(true);
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      GlStateManager.disableAlpha();
      super.renderSkybox(var1, var2, var3);
      GlStateManager.enableAlpha();
      ScaledResolution var5 = new ScaledResolution(Minecraft.getMinecraft());
      float var6 = (float)Math.cos((double)this.cubeRotation * (Math.PI / 180D));
      float var7 = (float)Math.sin((double)this.cubeRotation * (Math.PI / 180D));
      float var8 = -(1.0F * var6 - 1.0F * var7);
      float var9 = -(1.0F * var6 + 1.0F * var7);
      float var10 = this.smoothValue.getPrimaryValue() + var9;
      float var11 = this.smoothValue.getSecondaryValue() + var8;
      this.smoothValue.transitionTo((double)var10, (double)var11, 1.0F);
      this.smoothTransition.update(this.fadingOut ? 0.0F : 255.0F, 5);
      if (this.smoothTransition.getIntValue() >= 255.0F) {
         this.fadingOut = true;
      } else if (this.smoothTransition.getIntValue() == 0.0F) {
         this.fadingOut = false;
      }

      if (this.smoothValue.getPrimaryValue() + var9 < 15.0F || this.smoothValue.getSecondaryValue() + var8 < 15.0F || this.smoothValue.getPrimaryValue() + var9 > (float)(this.width - 15) || this.smoothValue.getSecondaryValue() + var8 > (float)(this.height - 15)) {
         this.cubeRotation += (float)(120 + MathUtil.randomInt(15, -15));
      }

      double var12 = (double)this.smoothValue.getPrimaryValue();
      double var14 = (double)this.smoothValue.getSecondaryValue();
      double var16 = (double)0.0F;
      double var18 = (double)0.0F;
      double var20 = (double)-20.0F;
      double var22 = (double)0.0F;
      this.particleBackground.render(var5.getScaledWidth_double() / (double)2.0F, (double)var5.getScaledHeight(), (double)var1, (double)var2);
      GlStateManager.pushMatrix();
      float var24 = (float)(++this.spinTicks / 2);
      GlStateManager.translate(var12, var14, var16);
      GlStateManager.rotate(this.smoothValue.getPrimaryValue() * 3.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(this.smoothValue.getSecondaryValue() * 5.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(var24, 0.0F, 0.0F, 1.0F);
      GlStateManager.scale(5.0F, 5.0F, 5.0F);
      GL11.glLineWidth(1.5F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glDisable(2929);
      GL11.glDisable(2896);
      GL11.glDepthMask(false);
      GL11.glHint(3154, 4354);
      RenderUtil.applyColor(ColorUtil.toArgb(Color.getHSBColor(this.hue = (float)((double)this.hue + 0.0015), 0.8F, 1.0F), 150));
      GL11.glBegin(4);
      GL11.glVertex3d(var18 - (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)25.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 - (double)2.5F);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18 - (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 + (double)2.5F);
      GL11.glVertex3d(var18, var20 + (double)25.0F, var22);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18 + (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)25.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 + (double)2.5F);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18 + (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 - (double)2.5F);
      GL11.glVertex3d(var18, var20 + (double)25.0F, var22);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18, var20 + (double)15.0F, var22);
      GL11.glVertex3d(var18 - (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 - (double)2.5F);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18 - (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)15.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 + (double)2.5F);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18 + (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 + (double)2.5F);
      GL11.glVertex3d(var18, var20 + (double)15.0F, var22);
      GL11.glEnd();
      GL11.glBegin(4);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 - (double)2.5F);
      GL11.glVertex3d(var18 + (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)15.0F, var22);
      GL11.glEnd();
      RenderUtil.applyColor(ColorUtil.toArgb(Color.getHSBColor(this.hue, 0.8F, 1.0F), 200));
      GL11.glBegin(2);
      GL11.glVertex3d(var18 - (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)25.0F, var22);
      GL11.glVertex3d(var18 + (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)15.0F, var22);
      GL11.glEnd();
      GL11.glBegin(2);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 - (double)2.5F);
      GL11.glVertex3d(var18, var20 + (double)25.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 + (double)2.5F);
      GL11.glVertex3d(var18, var20 + (double)15.0F, var22);
      GL11.glEnd();
      GL11.glBegin(2);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 - (double)2.5F);
      GL11.glVertex3d(var18 + (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glVertex3d(var18, var20 + (double)20.0F, var22 + (double)2.5F);
      GL11.glVertex3d(var18 - (double)2.5F, var20 + (double)20.0F, var22);
      GL11.glEnd();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
      if (this.isBirthday) {
         String var25 = "Happy Birthday, Arithmo!";
         this.mc.fontRendererObj.drawStringWithShadow(var25, (double)((float)(this.width / 2) - (float)this.mc.fontRendererObj.getStringWidthCached(var25) / 2.0F), (double)2.0F, -1);
      }

      RenderUtil.drawBorderedRect(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F - (double)0.5F, (double)this.height / (double)4.0F + (double)30.0F - (double)0.5F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F + (double)0.5F, (double)this.height / (double)4.0F + (double)175.0F + (double)0.5F, (double)0.5F, ColorUtil.grayscale(60), ColorUtil.grayscale(10));
      RenderUtil.drawBorderedRect(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)0.5F, (double)this.height / (double)4.0F + (double)30.0F + (double)0.5F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F - (double)0.5F, (double)this.height / (double)4.0F + (double)175.0F - (double)0.5F, (double)1.5F, ColorUtil.grayscale(60), ColorUtil.grayscale(40));
      RenderUtil.drawBorderedRect(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)2.5F, (double)this.height / (double)4.0F + (double)30.0F + (double)2.5F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F - (double)2.5F, (double)this.height / (double)4.0F + (double)175.0F - (double)2.5F, (double)0.5F, ColorUtil.grayscale(22), ColorUtil.grayscale(12));
      GlStateManager.pushMatrix();
      GlStateManager.color(2.0F, 2.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(this.resource);
      GlStateManager.translate(var5.getScaledWidth_double() / (double)2.0F - (double)60.0F, (double)this.height / (double)4.0F + (double)30.0F, (double)0.0F);
      this.drawScaledTexture((double)1.0F, (double)4.0F, 0.0F, 0.0F, (double)117.5F, (double)138.0F, 406.0F, 344.0F);
      GlStateManager.popMatrix();
      RenderUtil.drawHorizontalGradient(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)3.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)3.0F, var5.getScaledWidth_double() / (double)2.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)4.0F, ColorUtil.toArgb(55, 177, 218), ColorUtil.toArgb(204, 77, 198));
      RenderUtil.drawHorizontalGradient(var5.getScaledWidth_double() / (double)2.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)3.0F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F - (double)3.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)4.0F, ColorUtil.toArgb(204, 77, 198), ColorUtil.toArgb(204, 227, 53));
      RenderUtil.drawRectImmediate(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)3.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)3.5F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F - (double)3.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)4.0F, ColorUtil.grayscale(0, 110));
      RenderUtil.drawBorderedRect(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)6.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)8.0F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F - (double)6.5F, (double)this.height / (double)4.0F + (double)169.0F, (double)0.5F, ColorUtil.grayscale(48), ColorUtil.grayscale(10));
      RenderUtil.drawRectImmediate(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)6.0F + (double)1.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)9.0F, var5.getScaledWidth_double() / (double)2.0F + (double)62.0F - (double)7.5F, (double)this.height / (double)4.0F + (double)169.0F - (double)1.0F, ColorUtil.grayscale(17));
      RenderUtil.drawRectImmediate(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)6.0F + (double)4.5F, (double)this.height / (double)4.0F + (double)30.0F + (double)8.0F, var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)35.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)9.0F, ColorUtil.grayscale(17));
      GlStateManager.pushMatrix();
      GlStateManager.translate(var5.getScaledWidth_double() / (double)2.0F - (double)62.0F + (double)6.0F + (double)5.0F, (double)this.height / (double)4.0F + (double)30.0F + (double)8.0F, (double)0.0F);
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
      this.mc.fontRendererObj.drawStringWithShadow("Main Menu", (double)0.0F, (double)0.0F, -1);
      GlStateManager.popMatrix();
      GL11.glColor3f(1.0F, 1.0F, 1.0F);

      for(GuiButton var26 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
         var26.drawButton(this.mc, var1, var2);
      }

      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GlStateManager.pushMatrix();
      String var37 = (new ChatComponentText(((HUD)Client.getModuleManager().getObjectForClass(HUD.class)).computeSetting("CLIENT-NAME").getValue().toString().replace("&", "§"))).getFormattedText();
      GlStateManager.translate((float)(this.width / 2 - this.mc.fontRendererObj.getStringWidthCached(var37)), 50.0F, 0.0F);
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      this.mc.fontRendererObj.drawStringWithShadow(var37, (double)0.0F, (double)0.0F, ColorPalette.colorRGBA_7.toArgb());
      GlStateManager.popMatrix();
      String var38 = "Welcome" + (Client.firstLaunch ? "" : " back") + ", §e" + Client.getAuthenticatedUser().getForumUsername();
      this.mc.fontRendererObj.drawStringWithShadow(var38, (double)(this.width - this.mc.fontRendererObj.getStringWidthCached(var38) - 2), (double)(this.height - 24), ColorUtil.grayscale(255, 150));
      String var27 = "Your current build is " + (Client.buildVersion.equals(Client.latestVersion) ? "§aLatest" : (Client.isBetaBuild() ? "§bBeta" : "§cOutdated")) + "§f!";
      this.mc.fontRendererObj.drawStringWithShadow(var27, (double)(this.width - this.mc.fontRendererObj.getStringWidthCached(var27) - 1), (double)(this.height - 10), ColorUtil.grayscale(255, 150));
      boolean var28 = var1 > 2 && var1 < 2 + this.mc.fontRendererObj.getStringWidthCached("Click Me!") && var2 > this.height - 12 && var2 < this.height - 1;
      String var29 = (var28 ? "§n" : "") + "Click Me!";
      this.mc.fontRendererObj.drawStringWithShadow(var29, (double)2.0F, (double)(this.height - 10), -1);
      int var30 = 24;
      GlStateManager.enableBlend();
      this.mc.fontRendererObj.drawStringWithShadow("< §cChangelog §f>", (double)2.0F, (double)2.0F, ColorUtil.grayscale(255, 150));
      this.mc.fontRendererObj.drawStringWithShadow("< §cAnnouncements §f>", (double)(this.width - this.fontRendererObj.getStringWidthCached("< Announcements >") - 2), (double)2.0F, ColorUtil.grayscale(255, 150));
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);

      for(String var34 : this.textArray) {
         String var35 = var34.trim();
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
         this.mc.fontRendererObj.drawStringWithShadow(var35, 4.0F, (float)var30, ColorUtil.grayscale(255));
         ScissorUtil.applyDepthFunc(513);
         this.mc.fontRendererObj.drawStringWithShadow(var35, 3.0F, (float)var30, ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var35, 5.0F, (float)var30, ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var35, 4.0F, (float)(var30 + 1), ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var35, 4.0F, (float)(var30 - 1), ColorUtil.grayscale(5, 175));
         ScissorUtil.endScissor();
         if (var35.startsWith(">")) {
            var35 = "§6" + var35;
         } else if (var35.startsWith("?")) {
            var35 = "§9" + var35;
         } else if (var35.startsWith("+")) {
            var35 = "§a" + var35;
         } else if (var35.startsWith("-")) {
            var35 = "§c" + var35;
         }

         this.mc.fontRendererObj.drawStringWithShadow(var35, 4.0F, (float)var30, ColorUtil.grayscale(255, 175));
         var30 += 12;
      }

      var30 = 24;

      for(String var43 : this.textArray_2) {
         String var44 = var43.trim();
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
         this.mc.fontRendererObj.drawStringWithShadow(var44, (float)(this.width * 2 - this.fontRendererObj.getStringWidthCached(var44) - 4), (float)var30, ColorUtil.grayscale(255));
         ScissorUtil.applyDepthFunc(518);
         RenderUtil.drawRectImmediate((double)(this.width * 2 - this.fontRendererObj.getStringWidthCached(var44) - 4), (double)var30, (double)(this.width * 2 - 4), (double)(var30 + 10), ColorUtil.grayscale(255, 175));
         ScissorUtil.applyDepthFunc(513);
         this.mc.fontRendererObj.drawStringWithShadow(var44, (float)(this.width * 2 - this.fontRendererObj.getStringWidthCached(var44) - 4 - 1), (float)var30, ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var44, (float)(this.width * 2 - this.fontRendererObj.getStringWidthCached(var44) - 4 + 1), (float)var30, ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var44, (float)(this.width * 2 - this.fontRendererObj.getStringWidthCached(var44) - 4), (float)(var30 + 1), ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var44, (float)(this.width * 2 - this.fontRendererObj.getStringWidthCached(var44) - 4), (float)(var30 - 1), ColorUtil.grayscale(5, 175));
         ScissorUtil.endScissor();
         var30 += 12;
      }

      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GlStateManager.disableBlend();
   }

   public void drawScaledTexture(double var1, double var3, float var5, float var6, double var7, double var9, float var11, float var12) {
      float var13 = 1.0F / var11;
      float var14 = 1.0F / var12;
      Tessellator var15 = Tessellator.getInstance();
      WorldRenderer var16 = var15.getWorldRenderer();
      var16.begin(7, DefaultVertexFormats.POSITION_TEX);
      var16.pos(var1, var3 + var9, (double)0.0F).tex((double)(var5 * var13), (double)((var6 + (float)var9) * var14)).w();
      var16.pos(var1 + var7, var3 + var9, (double)0.0F).tex((double)((var5 + (float)var7) * var13), (double)((var6 + (float)var9) * var14)).w();
      var16.pos(var1 + var7, var3, (double)0.0F).tex((double)((var5 + (float)var7) * var13), (double)(var6 * var14)).w();
      var16.pos(var1, var3, (double)0.0F).tex((double)(var5 * var13), (double)(var6 * var14)).w();
      var15.draw();
   }

   public void processURI(URI var1) {
      try {
         Class var2 = Class.forName("java.awt.Desktop");
         Object var3 = var2.getMethod("getDesktop").invoke((Object)null);
         var2.getMethod("browse", URI.class).invoke(var3, var1);
      } catch (Throwable var4) {
         LogManager.getLogger().error("Couldn't open link", var4);
      }

   }

   public void lambda$new$0() {
      try {
         if (!musicStarted) {
            this.mc.getSoundHandler().stopSounds();
            this.mc.getSoundHandler().playSound(positionedSoundRecord);
            musicStarted = true;
         }

         this.textArray = ForumContentFetcher.getTextArray();
         this.textArray_2 = ForumContentFetcher.getTextArray_2();
      } catch (Exception var2) {
      }

   }
}
