package exhibition.gui.screen.impl.mainmenu;

import client.gui.ClientMainMenu;
import client.gui.altmanager.AccountButton;
import client.gui.component.BlinkGuiTextField;
import client.gui.component.CustomTextField;
import client.gui.component.PasswordField;
import client.gui.component.ProgressBar;
import client.management.DiscordRpcManager;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.SmoothTransition;
import exhibition.Client;
import exhibition.gui.click.virtue.VirtueClickGui;
import exhibition.gui.screen.LoginScreenState;
import exhibition.gui.screen.LoginThread;
import exhibition.gui.screen.PanoramaScreen;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.Timer;
import exhibition.util.security.Crypto;
import exhibition.util.security.LoginUtil;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.List;
import net.minecraft.client.audio.ISound$AttenuationType;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.CryptManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public class GuiLoginMenu extends PanoramaScreen {
   public CustomTextField customTextField;
   public GuiTextField guiTextField;
   public ProgressBar progressBar;
   public LoginScreenState loginScreenState;
   public final boolean fadeIn;
   public final Timer timer;
   public PositionedSoundRecord positionedSoundRecord;
   public ResourceLocation resource;
   public boolean initialized;
   public SmoothTransition smoothTransition;
   public static final ResourceLocation resource_2 = new ResourceLocation("textures/logo.png");
   public LoginThread loginThread;
   public boolean firstDraw;
   public String storedPassword;
   public static final long SUCCESS_DELAY_MS = 300L;

   public GuiLoginMenu(boolean var1) {
      this.loginScreenState = LoginScreenState.loginScreenState;
      this.timer = new Timer();
      this.resource = new ResourceLocation("sounds/music/fortnut.ogg");
      this.firstDraw = true;
      this.storedPassword = null;
      this.fadeIn = var1;
      this.positionedSoundRecord = new PositionedSoundRecord(new ResourceLocation("sounds/music/fortnut.ogg"), 1.0F, 1.0F, true, 0, ISound$AttenuationType.LINEAR, 0.0F, 0.0F, 0.0F);
      GuiModdedMainMenu.positionedSoundRecord = new PositionedSoundRecord(new ResourceLocation("sounds/music/fortnat.ogg"), 1.0F, 1.0F, true, 0, ISound$AttenuationType.LINEAR, 0.0F, 0.0F, 0.0F);
      DiscordRpcManager.updatePresence("Logging In", "");
   }

   public void initGui() {
      if (!this.initialized) {
         this.progressBar = new ProgressBar((double)(this.width / 2 - 50), (double)47.0F, (double)100.0F, (double)8.0F);
         this.mc.getSoundHandler().A(this.resource);
         this.mc.getSoundHandler().A(new ResourceLocation("sounds/music/fortnat.ogg"));
         this.mc.getSoundHandler().playSound(GuiModdedMainMenu.positionedSoundRecord);
         this.mc.getSoundHandler().stopSound(GuiModdedMainMenu.positionedSoundRecord);
         if (!this.mc.getSoundHandler().isSoundPlaying(this.positionedSoundRecord)) {
            this.mc.getSoundHandler().playSound(this.positionedSoundRecord);
         }

         this.smoothTransition = new SmoothTransition(this.fadeIn ? 300.0F : 0.0F);
         this.initialized = true;
      }

      this.progressBar.setPosition((double)((float)this.width / 2.0F - 50.0F), (double)47.0F);
      int var1 = this.height / 4 + 24;
      this.buttonList.add(new AccountButton(0, this.width / 2 - 100, var1 + 72 + 12, 200, 12, "Login"));
      this.buttonList.add(new AccountButton(1, this.width / 2 - 100, var1 + 72 + 36, 200, 12, "Offline Login"));
      this.guiTextField = new BlinkGuiTextField(var1, this.mc.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.customTextField = new PasswordField(this.mc.fontRendererObj, this.width / 2 - 100, 100, 200, 20);
      this.customTextField.setBackgroundEnabled(false);
      this.customTextField.setMaxStringLength(256);
      this.guiTextField.setFocused(true);
      List var2 = LoginUtil.loadEntries();

      try {
         if (!var2.isEmpty() && var2.size() > 1) {
            this.guiTextField.setText((String)var2.get(0));
            this.customTextField.setText((String)var2.get(1));
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      Keyboard.enableRepeatEvents(true);
      super.initGui();
   }

   public String encrypt(String var1) throws Exception {
      return Crypto.encrypt(CryptManager.T(), var1);
   }

   public String decrypt(String var1) throws Exception {
      return Crypto.decrypt(CryptManager.T(), var1);
   }

   public boolean canStartLogin() {
      return this.loginThread == null || this.loginThread.failed || !this.loginThread.isRunning();
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.id == 0) {
         if (!this.guiTextField.getText().trim().isEmpty() && !this.customTextField.getTextWithoutSpaces().isEmpty()) {
            if (this.canStartLogin()) {
               this.guiTextField.setEnabled(false);
               this.customTextField.isEnabled = false;
               this.loginThread = new LoginThread(this, false);
               this.loginThread.start();
            }

         } else {
            NotificationManager.getInstance().post("Blank textbox", "Please enter your username and password");
         }
      } else {
         if (var1.id == 1) {
            if (this.guiTextField.getText().trim().isEmpty()) {
               NotificationManager.getInstance().post("Blank textbox", "Please enter a username for offline login");
               return;
            }

            if (this.canStartLogin()) {
               this.guiTextField.setEnabled(false);
               this.customTextField.isEnabled = false;
               this.loginThread = new LoginThread(this, true);
               this.loginThread.start();
            }
         }

      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      if (this.firstDraw) {
         this.smoothTransition.setAmount(this.fadeIn ? 300.0F : 0.0F);
         this.smoothTransition.update(300.0F, 0);
         this.firstDraw = false;
      }

      this.renderPanorama(var1, var2, var3);
      if (!this.loginScreenState.equals(LoginScreenState.loginScreenState_3) && (this.loginThread == null || this.loginThread.failed || !this.loginThread.isRunning())) {
         this.guiTextField.setEnabled(true);
         this.customTextField.isEnabled = true;
      }

      this.drawCenteredString(this.mc.fontRendererObj, this.loginScreenState.getText(), this.width / 2, 32, -1);
      GuiButton var5 = (GuiButton)this.buttonList.get(0);
      var5.enabled = !this.loginScreenState.equals(LoginScreenState.loginScreenState_2);
      if (this.loginScreenState.equals(LoginScreenState.loginScreenState_2)) {
         this.guiTextField.setEnabled(false);
         this.customTextField.isEnabled = false;
      }

      RenderUtil.drawBorderedRect((double)((float)this.width / 2.0F - 100.0F), (double)61.5F, (double)((float)this.width / 2.0F + 100.0F), (double)76.5F, (double)0.5F, ColorUtil.grayscale(41), ColorUtil.grayscale(0));
      RenderUtil.drawBorderedRect((double)((float)this.width / 2.0F) - (double)99.5F, (double)62.0F, (double)((float)this.width / 2.0F) + (double)99.5F, (double)76.0F, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(this.guiTextField.isFocused() ? 130 : 80));
      RenderUtil.drawBorderedRect((double)((float)this.width / 2.0F - 100.0F), (double)101.5F, (double)((float)this.width / 2.0F + 100.0F), (double)116.5F, (double)0.5F, ColorUtil.grayscale(41), ColorUtil.grayscale(0));
      RenderUtil.drawBorderedRect((double)((float)this.width / 2.0F) - (double)99.5F, (double)102.0F, (double)((float)this.width / 2.0F) + (double)99.5F, (double)116.0F, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(this.customTextField.isFocused() ? 130 : 80));
      String var6 = "Your current build is " + (Client.buildVersion.equals(Client.latestVersion) ? "§aLatest" : (Client.isBetaBuild() ? "§bBeta" : "§cOutdated")) + "§f!";
      this.mc.fontRendererObj.drawStringWithShadow(var6, (double)(this.width - this.mc.fontRendererObj.getStringWidthCached(var6) - 1), (double)(this.height - 10), -1);
      boolean var7 = this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused();
      if (var7) {
         Client.tTFFontRenderer_4.drawStringWithOutline("Forum Username", (double)((float)this.width / 2.0F - 96.0F), (double)67.0F, ColorUtil.grayscale(90), ColorUtil.grayscale(0));
      }

      boolean var8 = this.customTextField.getTextWithoutSpaces().isEmpty() && !this.customTextField.isFocused();
      if (var8) {
         Client.tTFFontRenderer_4.drawStringWithOutline("Forum Password", (double)((float)this.width / 2.0F - 96.0F), (double)107.0F, ColorUtil.grayscale(90), ColorUtil.grayscale(0));
      }

      boolean var9 = false;
      if (this.storedPassword == null) {
         this.storedPassword = LoginUtil.getPassword();
      }

      if (this.storedPassword.equals("")) {
         var9 = true;
      } else {
         try {
            String var10000 = Client.buildVersion.substring(0, 2);
            String var10 = var10000 + "/" + Client.buildVersion.substring(2, 4) + "/20" + Client.buildVersion.substring(4, 6);
            String var11 = "03/15/2021";
            SimpleDateFormat var12 = new SimpleDateFormat("MM/dd/yyyy");
            var9 = var12.parse(var10).after(var12.parse(var11));
         } catch (Exception var20) {
            var9 = true;
         }
      }

      if (!this.guiTextField.getText().isEmpty() && !this.customTextField.getTextWithoutSpaces().isEmpty() && var9) {
         RenderUtil.drawBorderedRect((double)((float)this.width / 2.0F - 70.0F), (double)128.0F, (double)((float)this.width / 2.0F + 70.0F), (double)151.0F, (double)0.5F, ColorUtil.grayscale(40, 150), ColorUtil.grayscale(150, 150));
         String var22 = "§7- §cMake sure to use your Forum login details! §7-";
         String var24 = "§7- §bYou can change your login on the forums. §7-";
         String var26 = "§7- §dMake sure you have some friends! §7-";
         Client.tTFFontRenderer_5.drawStringWithOutline(var22, (double)((float)this.width / 2.0F - Client.tTFFontRenderer_5.getStringWidth(var22) / 2.0F), (double)131.0F, ColorUtil.toArgb(255, 100, 100), ColorUtil.grayscale(0));
         Client.tTFFontRenderer_5.drawStringWithOutline(var24, (double)((float)this.width / 2.0F - Client.tTFFontRenderer_5.getStringWidth(var24) / 2.0F), (double)138.0F, ColorUtil.toArgb(255, 160, 100), ColorUtil.grayscale(0));
         Client.tTFFontRenderer_5.drawStringWithOutline(var26, (double)((float)this.width / 2.0F - Client.tTFFontRenderer_5.getStringWidth(var26) / 2.0F), (double)145.0F, ColorUtil.toArgb(255, 160, 100), ColorUtil.grayscale(0));
      }

      this.guiTextField.drawTextBox();
      this.customTextField.drawTextBox();
      if (this.loginScreenState != LoginScreenState.loginScreenState_3) {
         this.timer.reset();
      }

      if (this.loginScreenState == LoginScreenState.loginScreenState_3 && this.timer.matches(SUCCESS_DELAY_MS) && !var7 && Client.getAuthenticatedUser() != null && (Client.offlineMode || !var8)) {
         this.mc.getSoundHandler().stopSound(this.positionedSoundRecord);
         Client.fontRenderer = new FontRenderer(this.mc.gameSettings, new ResourceLocation("textures/ascii.png"), this.mc.getTextureManager(), false);
         if (this.mc.gameSettings.language != null) {
            this.mc.fontRendererObj.setUnicodeFlag(this.mc.isUnicode());
            this.mc.fontRendererObj.setBidiFlag(this.mc.getLanguageManager().isCurrentLanguageBidirectional());
         }

         this.mc.mcResourceManager.registerReloadListener(Client.fontRenderer);
         Client.fontRenderer_2 = new FontRenderer(this.mc.gameSettings, new ResourceLocation("textures/blocky.png"), this.mc.getTextureManager(), false);
         if (this.mc.gameSettings.language != null) {
            this.mc.fontRendererObj.setUnicodeFlag(this.mc.isUnicode());
            this.mc.fontRendererObj.setBidiFlag(this.mc.getLanguageManager().isCurrentLanguageBidirectional());
         }

         this.mc.mcResourceManager.registerReloadListener(Client.fontRenderer_2);
         VirtueClickGui.resetInstance();
         this.mc.displayGuiScreen((GuiScreen)(this.loginScreenState == LoginScreenState.loginScreenState_3 ? new ClientMainMenu() : new GuiGameOver()));
      }

      boolean var23 = var1 > 2 && var1 < 2 + this.mc.fontRendererObj.getStringWidthCached("MineSense Forums") && var2 > this.height - 12 && var2 < this.height - 1;
      String var25 = (var23 ? "§n" : "") + "MineSense Forums";
      this.mc.fontRendererObj.drawStringWithShadow(var25, (double)2.0F, (double)(this.height - 10), -1);
      this.progressBar.render();
      super.drawScreen(var1, var2, var3);
      ScaledResolution var27 = new ScaledResolution(this.mc);
      short var13 = 256;
      short var14 = 256;
      float var15 = (255.0F - MathHelper.clamp_float(this.smoothTransition.getIntValue(), 0.0F, 255.0F)) / 255.0F;
      float var16 = 1.0F - var15 * var15;
      int var17 = (int)(255.0F * var16);
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)(((float)var27.getScaledWidth() - (float)var13 * var16) / 2.0F), (double)(((float)var27.getScaledHeight() - (float)var14 * var16) / 2.0F), (double)(((float)var27.getScaledWidth() + (float)var13 * var16) / 2.0F), (double)(((float)var27.getScaledHeight() + (float)var14 * var16) / 2.0F), -1);
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      ScissorUtil.applyDepthFunc(513);
      GlStateManager.color(2.0F, 2.0F, 1.0F, (float)var17 / 255.0F);
      this.mc.getTextureManager().bindTexture(resource_2);
      Tessellator var18 = Tessellator.getInstance();
      WorldRenderer var19 = var18.getWorldRenderer();
      var19.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var19.pos((double)0.0F, (double)this.mc.displayHeight, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var17).w();
      var19.pos((double)this.mc.displayWidth, (double)this.mc.displayHeight, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var17).w();
      var19.pos((double)this.mc.displayWidth, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var17).w();
      var19.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var17).w();
      var18.draw();
      ScissorUtil.endScissor();
      GlStateManager.color(1.0F, 1.0F, 1.0F, (float)var17 / 255.0F);
      GlStateManager.translate((float)(-var13) / 2.0F * var16, (float)(-var14) / 2.0F * var16, 0.0F);
      GlStateManager.translate((float)var27.getScaledWidth() / 2.0F, (float)var27.getScaledHeight() / 2.0F, 0.0F);
      GlStateManager.scale(var16, var16, 0.0F);
      this.mc.b(0.0F, 0.0F, 0, 0, var13, var14, 255, 255, 255, var17);
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.0F);
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
      this.smoothTransition.update(0.0F, 5);
   }

   public void keyTyped(char var1, int var2) {
      if (!(this.smoothTransition.getIntValue() > 50.0F)) {
         if (var1 == '\t') {
            if (!this.guiTextField.isFocused() && !this.customTextField.isFocused()) {
               this.guiTextField.setFocused(true);
            } else {
               this.guiTextField.setFocused(this.customTextField.isFocused());
               this.customTextField.setFocused(!this.guiTextField.isFocused());
            }
         }

         if (this.buttonList.size() > 0 && ((GuiButton)this.buttonList.get(0)).enabled && var1 == '\r') {
            this.actionPerformed((GuiButton)this.buttonList.get(0));
         }

         this.guiTextField.textboxKeyTyped(var1, var2);
         this.customTextField.matches(var1, var2);
      }
   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var7) {
         var7.printStackTrace();
      }

      this.guiTextField.mouseClicked(var1, var2, var3);
      this.customTextField.mouseClicked(var1, var2, var3);
      boolean var4 = var1 > 2 && var1 < 2 + this.mc.fontRendererObj.getStringWidthCached("MineSense Forums") && var2 > this.height - 12 && var2 < this.height - 1;

      try {
         if (var4 && var3 == 0) {
            this.processURI(new URI("https://mcsense.org/forum/"));
         }
      } catch (URISyntaxException var6) {
         var6.printStackTrace();
      }

   }

   public void setProgress(double var1) {
      this.progressBar.setVal_5(var1);
   }

   public void setInvalidCredentials(boolean var1) {
      this.loginScreenState = var1 ? LoginScreenState.loginScreenState_6 : LoginScreenState.loginScreenState_7;
   }

   public void onFrameUpdate() {
      if (this.loginScreenState == LoginScreenState.loginScreenState_2) {
         this.loginScreenState = LoginScreenState.loginScreenState_5;
      }

   }

   public void setLoginError() {
      if (this.loginScreenState == LoginScreenState.loginScreenState_2) {
         this.loginScreenState = LoginScreenState.loginScreenState_4;
      }

   }

   public void setInvalidHwid() {
      this.loginScreenState = LoginScreenState.loginScreenState_7;
   }

   public void processURI(URI var1) {
      try {
         Class var2 = Class.forName("java.awt.Desktop");
         Object var3 = var2.getMethod("getDesktop").invoke((Object)null);
         var2.getMethod("browse", URI.class).invoke(var3, var1);
      } catch (Throwable var4) {
      }

   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void updateScreen() {
      this.guiTextField.updateCursorCounter();
      this.customTextField.updateCursorCounter();
   }
}
