package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.gui.component.ScrollingText;
import client.management.NotificationType;
import client.management.SpotifyController;
import client.management.SpotifyMediaSession;
import client.management.spotify.SpotifyConfig;
import client.management.spotify.SpotifyPlaybackState;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.ModeSetting;
import client.util.RenderCallback;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import com.google.common.base.Charsets;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.management.spotify.Base64Renderer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class Spotify extends Module {
   public static final ResourceLocation resource = new ResourceLocation("textures/spotify.png");
   public static final ResourceLocation resource_2 = new ResourceLocation("textures/track.png");
   public static final ResourceLocation resource_3 = new ResourceLocation("textures/icons.png");
   public static final String MODE_KEY = "MODE";
   public static final String X_KEY = "X";
   public static final String Y_KEY = "Y";
   public ScrollingText scrollingText;
   public ScrollingText scrollingText_2;
   public static final ExecutorService executorService = Executors.newSingleThreadExecutor(Spotify::lambda$static$0);
   public Base64Renderer base64Renderer;
   public int loadedArtId = -1;
   public int pendingArtId = -1;
   public String currentMediaKey = "";
   public volatile BufferedImage bufferedImage;
   public volatile int fetchedArtId = -1;
   public int artRequestId;
   public static SpotifyController spotifyController;
   public static SpotifyMediaSession spotifyMediaSession;
   public final exhibition.util.Timer timer = new exhibition.util.Timer();
   public String activeService = "";
   public boolean dragging;
   public double dragStartMouseX;
   public double dragStartMouseY;
   public double dragStartWidgetX;
   public double dragStartWidgetY;

   public Spotify(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("MODE", new Setting("MODE", new ModeSetting("Mode", "Spotify", new String[]{"Spotify", "SMTC"}), "Media source for now playing info."));
      this.settingMap.put("X", new Setting("X", 1880, "X position for media player.", (double)1.0F, (double)1.0F, (double)2560.0F));
      this.settingMap.put("Y", new Setting("Y", 950, "Y position for media player.", (double)1.0F, (double)1.0F, (double)1440.0F));
   }

   public boolean isSpotifyMode() {
      return this.getMediaMode().equals("Spotify");
   }

   public boolean isSmtcMode() {
      return this.getMediaMode().equals("SMTC");
   }

   public String getMediaMode() {
      return ((ModeSetting)((Setting)this.settingMap.get("MODE")).getValue()).getText_2();
   }

   public static boolean isSpotifySelected() {
      if (!Client.getModuleManager().isClass(Spotify.class)) {
         return false;
      } else {
         Spotify var0 = (Spotify)Client.getModuleManager().getObjectForClass(Spotify.class);
         return var0 != null && "Spotify".equals(var0.getMediaMode());
      }
   }

   public void onEnable() {
      this.activeService = this.getMediaMode();
      if (!this.initMediaService(this.activeService)) {
         this.toggle();
      }

   }

   public boolean initMediaService(String var1) {
      if (var1.equals("Spotify")) {
         if (!SpotifyController.isSpotifyApiAvailable()) {
            NotificationManager.getInstance().postNotification("Error", "Spotify is unavailable on this platform.", 3000L, NotificationType.notificationType_5);
            return false;
         } else if (SpotifyConfig.clientId.isEmpty()) {
            NotificationManager.getInstance().postNotification("Error", "Spotify Client ID is empty.", 3000L, NotificationType.notificationType_5);
            return false;
         } else if (SpotifyConfig.clientSecret.isEmpty()) {
            NotificationManager.getInstance().postNotification("Error", "Spotify Client secret is empty.", 3000L, NotificationType.notificationType_5);
            return false;
         } else {
            if (spotifyController == null) {
               spotifyController = new SpotifyController();
            }

            if (!spotifyController.isInitialized()) {
               NotificationManager.getInstance().postNotification("Error", "Spotify SDK not found. Ensure libs.jar is on the classpath.", 3000L, NotificationType.notificationType_5);
               return false;
            } else {
               spotifyController.authorize();
               return true;
            }
         }
      } else if (var1.equals("SMTC")) {
         if (spotifyMediaSession == null) {
            spotifyMediaSession = new SpotifyMediaSession();
         }

         return spotifyMediaSession != null && spotifyMediaSession.isAvailable();
      } else {
         return false;
      }
   }

   public void cleanupMedia() {
      if (spotifyController != null) {
         spotifyController.shutdown();
         spotifyController = null;
      }

      if (spotifyMediaSession != null) {
         spotifyMediaSession.reset();
         spotifyMediaSession = null;
      }

      this.resetAlbumArt();
      this.scrollingText = null;
      this.scrollingText_2 = null;
      this.currentMediaKey = "";
   }

   public void checkModeChange() {
      String var1 = this.getMediaMode();
      if (!var1.equals(this.activeService)) {
         this.cleanupMedia();
         this.activeService = var1;
         if (!this.initMediaService(var1)) {
            NotificationManager.getInstance().postNotification("MediaPlayer", "Failed to switch to " + var1 + ".", 3000L, NotificationType.notificationType_2);
            this.toggle();
         }

      }
   }

   public void onDisable() {
      this.cleanupMedia();
      this.activeService = "";
   }

   public Category getCategory() {
      return Category.category_8;
   }

   public void renderPlayer(float var1, float var2, ScaledResolution var3) {
      if (this.isSpotifyMode()) {
         if (spotifyController != null) {
            this.renderSpotifyPanel(var1, var2, var3);
         }
      } else {
         if (this.isSmtcMode()) {
            if (spotifyMediaSession == null) {
               return;
            }

            this.renderSmtcPanel(var1, var2, var3);
         }

      }
   }

   public void handleWidgetDrag(float var1, float var2, ScaledResolution var3, int var4, int var5) {
      if (!Mouse.isButtonDown(0)) {
         this.dragging = false;
      }

      boolean var6 = mc.currentScreen instanceof GuiChat && (float)var4 >= var1 && (float)var4 <= var1 + (float)this.getWidgetWidth() && (float)var5 >= var2 - 2.0F && (float)var5 <= var2 + 17.0F;
      if (var6 && !this.dragging && Mouse.isButtonDown(0)) {
         double var7 = (double)var3.getScaleFactor() / Math.pow((double)var3.getScaleFactor(), (double)2.0F);
         this.dragging = true;
         this.dragStartWidgetX = (double)var1 / var7;
         this.dragStartWidgetY = (double)var2 / var7;
         int var9 = Mouse.getX();
         int var10 = mc.displayHeight - Mouse.getY();
         this.dragStartMouseX = (double)var9;
         this.dragStartMouseY = (double)var10;
      }

      if (this.dragging) {
         int var11 = Mouse.getX();
         int var8 = mc.displayHeight - Mouse.getY();
         int var12 = (int)((double)var11 - this.dragStartMouseX);
         int var13 = (int)((double)var8 - this.dragStartMouseY);
         ((Setting)this.settingMap.get("X")).setValue((int)(this.dragStartWidgetX + (double)var12));
         ((Setting)this.settingMap.get("Y")).setValue((int)(this.dragStartWidgetY + (double)var13));
      }

   }

   public void renderSpotifyPanel(float var1, float var2, ScaledResolution var3) {
      int var5 = var3.getScaledWidth();
      int var6 = var3.getScaledHeight();
      int var7 = Mouse.getX() * var5 / mc.displayWidth;
      int var8 = var6 - Mouse.getY() * var6 / mc.displayHeight - 1;
      this.handleWidgetDrag(var1, var2, var3, var7, var8);
      SpotifyPlaybackState var9 = spotifyController.isAuthenticated() ? spotifyController.getSpotifyPlaybackState() : SpotifyPlaybackState.INSTANCE;
      float var10 = var1 + (float)this.getWidgetWidth() - 4.0F;
      int var11 = this.getWidgetHeight() - 2;
      RenderUtil.drawRectImmediate((double)var1, (double)var2, (double)(var1 + (float)this.getWidgetWidth()), (double)(var2 + (float)this.getWidgetHeight() - 2.0F), -15592942);
      RenderUtil.drawRectImmediate((double)var1, (double)(var2 + (float)this.getWidgetHeight() - 2.0F), (double)(var1 + (float)this.getWidgetWidth()), (double)(var2 + (float)this.getWidgetHeight() - 2.0F + (float)(var9.hasTrack() ? 16 : 0)), -15198184);
      RenderUtil.drawRectImmediate((double)var1, (double)(var2 + (float)this.getWidgetHeight() - 2.0F), (double)(var1 + (float)this.getWidgetWidth()), (double)(var2 + (float)this.getWidgetHeight()) - (double)1.5F, -14145496);
      RenderUtil.drawRectImmediate((double)var1, (double)var2, (double)(var1 + (float)var11), (double)(var2 + (float)var11), -16777216);
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      mc.getTextureManager().bindTexture(resource);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10241, 9729);
      GlStateManager.translate(var1, var2, 0.0F);
      GlStateManager.pushMatrix();
      Gui.drawModalRectWithCustomSizedTexture(var11 / 2 - 9, var11 / 2 - 9, 0.0F, 0.0F, 18, 18, 18.0F, 18.0F);
      GlStateManager.popMatrix();
      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.popMatrix();
      float var12 = var1 + (float)var11 + 4.0F;
      float var13 = var2 + 3.0F;
      boolean var14 = Mouse.getEventButton() == 0 && Mouse.getEventButtonState();
      if (var9.hasTrack()) {
         this.renderPlaybackControls(var1, var2, var7, var8, var14, var9);
      }

      int var15 = (int)(var10 - var12);
      String var16 = var9.hasTrack() && !var9.getText().isEmpty() ? var9.getText() : (spotifyController.isAuthenticated() ? "No song." : "Spotify Connection Error?");
      this.updateScrollingTitle(var16, var12, var13, var15, var3);
      this.updateScrollingArtist(var9.getText_2(), var12, var13, var15, var3);
      long var17;
      long var19;
      if (var9.isConnected() && var9.getTime_2() > 0L) {
         long var21 = System.currentTimeMillis() - var9.getTime_2() - (long)((double)var9.getTime_4() * (double)1.5F);
         var17 = var9.isPlaying() ? var9.getTime_5() + var21 : var9.getTime();
         var19 = var9.hasTrack() ? var9.getTime_3() : 1000L;
      } else {
         var17 = 0L;
         var19 = 1000L;
      }

      this.renderProgressBar(var12, var10, var2, var7, var8, var14, var9.hasTrack(), var17, var19, var9.hasTrack());
      if (var9.hasTrack()) {
         this.renderVolumeSlider(var1, var2, var7, var8, var14, (double)(var2 + (float)this.getWidgetHeight() - 8.0F + 2.5F + 12.5F));
      }

   }

   public void renderSmtcPanel(float var1, float var2, ScaledResolution var3) {
      int var5 = var3.getScaledWidth();
      int var6 = var3.getScaledHeight();
      int var7 = Mouse.getX() * var5 / mc.displayWidth;
      int var8 = var6 - Mouse.getY() * var6 / mc.displayHeight - 1;
      this.handleWidgetDrag(var1, var2, var3, var7, var8);
      boolean var9 = spotifyMediaSession.isPlaying();
      float var10 = var1 + (float)this.getWidgetWidth() - 4.0F;
      int var11 = this.getWidgetHeight() - 2;
      RenderUtil.drawRectImmediate((double)var1, (double)var2, (double)(var1 + (float)this.getWidgetWidth() + 10.0F), (double)(var2 + (float)this.getWidgetHeight() - 2.0F), -15592942);
      RenderUtil.drawRectImmediate((double)var1, (double)var2, (double)(var1 + (float)var11), (double)(var2 + (float)var11), -16777216);
      if (!var9) {
         if (!this.currentMediaKey.isEmpty()) {
            this.currentMediaKey = "";
            this.resetAlbumArt();
         }

         this.renderAlbumCover(var1, var2, var11, (Base64Renderer)null);
      } else {
         String var12 = spotifyMediaSession.getText();
         if (!var12.equals(this.currentMediaKey)) {
            this.currentMediaKey = var12;
            this.resetAlbumArt();
         }

         int var13 = spotifyMediaSession.getAlbumArtVersion();
         if (var13 > 0) {
            this.requestAlbumArt(var13);
            this.applyLoadedAlbumArt();
            this.renderAlbumCover(var1, var2, var11, this.base64Renderer);
         } else {
            this.renderAlbumCover(var1, var2, var11, (Base64Renderer)null);
         }
      }

      float var20 = var1 + (float)var11 + 4.0F;
      float var21 = var2 + 3.0F;
      int var14 = (int)(var10 - var20);
      String var15 = var9 ? spotifyMediaSession.getText() : (spotifyMediaSession.isAvailable() ? "No media." : "SMTC unavailable.");
      this.updateScrollingTitle(var15, var20, var21, var14, var3);
      this.updateScrollingArtist(spotifyMediaSession.getText_2(), var20, var21, var14, var3);
      long var16 = spotifyMediaSession.getTime();
      long var18 = spotifyMediaSession.getTime_2() > 0L ? spotifyMediaSession.getTime_2() : 1000L;
      this.renderProgressBar(var20 + 2.0F, var10 + 8.0F, var2, var7, var8, false, false, var16, var18, var9);
   }

   public void resetAlbumArt() {
      ++this.artRequestId;
      this.loadedArtId = -1;
      this.pendingArtId = -1;
      this.bufferedImage = null;
      this.fetchedArtId = -1;
      if (this.base64Renderer != null) {
         this.base64Renderer.clear();
         this.base64Renderer = null;
      }

   }

   public void requestAlbumArt(int var1) {
      if (var1 > 0 && var1 != this.loadedArtId && var1 != this.pendingArtId) {
         this.pendingArtId = var1;
         int var2 = this.artRequestId;
         executorService.execute(() -> this.lambda$requestSmtcAlbumArtLoad$1(0, 0));
      }
   }

   public void applyLoadedAlbumArt() {
      BufferedImage var1 = this.bufferedImage;
      int var2 = this.fetchedArtId;
      if (var1 != null && var2 > 0) {
         if (var2 == this.loadedArtId) {
            this.bufferedImage = null;
            this.fetchedArtId = -1;
         } else {
            if (this.base64Renderer != null) {
               this.base64Renderer.clear();
            }

            String var3 = "smtc/" + var2;
            this.base64Renderer = Base64Renderer.computeBase64Renderer_2(var1, var3);
            this.base64Renderer.setSmoothTexture(true);
            this.loadedArtId = var2;
            this.pendingArtId = -1;
            this.bufferedImage = null;
            this.fetchedArtId = -1;
         }
      }
   }

   public BufferedImage computeBufferedImage(String var1) {
      ByteBuf var2 = Unpooled.copiedBuffer(var1, Charsets.UTF_8);
      ByteBuf var3 = Base64.decode(var2);

      BufferedImage var5;
      try {
         ByteBufInputStream var4 = new ByteBufInputStream(var3);

         try {
            var5 = ImageIO.read(var4);
         } catch (Throwable var13) {
            try {
               ((InputStream)var4).close();
            } catch (Throwable var12) {
               var13.addSuppressed(var12);
            }

            throw var13;
         }

         ((InputStream)var4).close();
         return var5;
      } catch (Exception var14) {
         System.out.println("Could not decode SMTC album art: " + var14.getMessage());
         var5 = null;
      } finally {
         var2.release();
         var3.release();
      }

      return var5;
   }

   public void renderAlbumCover(float var1, float var2, int var3, Base64Renderer var4) {
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.translate(var1, var2, 0.0F);
      if (var4 != null) {
         var4.drawDefault(0, 0, var3, var3);
      } else {
         mc.getTextureManager().bindTexture(resource_2);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
         Gui.drawModalRectWithCustomSizedTexture(0, 0, 0.0F, 0.0F, var3, var3, (float)var3, (float)var3);
      }

      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.popMatrix();
   }

   public void updateScrollingTitle(String var1, float var2, float var3, int var4, ScaledResolution var5) {
      if (var1.equals("") || this.scrollingText != null && var1.equals(this.scrollingText.getText())) {
         if (this.scrollingText != null && var1.equals("")) {
            this.scrollingText = null;
         }
      } else {
         this.scrollingText = new ScrollingText(var1, var4, 8, -15592942, -1);
      }

      if (this.scrollingText != null) {
         this.scrollingText.setScrollingText_2(this.scrollingText_2);
         this.scrollingText.setAmount_2((float)var5.getScaleFactor());
         this.scrollingText.render(var2, var3);
      }

   }

   public void updateScrollingArtist(String var1, float var2, float var3, int var4, ScaledResolution var5) {
      if (var1.equals("") || this.scrollingText_2 != null && var1.equals(this.scrollingText_2.getText())) {
         if (this.scrollingText_2 != null && var1.equals("")) {
            this.scrollingText_2 = null;
         }
      } else {
         this.scrollingText_2 = new ScrollingText(var1, var4, 5, -15592942, -1);
      }

      if (this.scrollingText_2 != null) {
         this.scrollingText_2.setScrollingText(this.scrollingText);
         this.scrollingText_2.setAmount_2((float)var5.getScaleFactor());
         this.scrollingText_2.render(var2, var3 + 9.0F);
      }

   }

   public void renderProgressBar(float var1, float var2, float var3, int var4, int var5, boolean var6, boolean var7, long var8, long var10, boolean var12) {
      float var14 = var3 + (float)this.getWidgetHeight() - 8.0F;
      float var15 = var14 + 2.5F;
      float var16 = var1 + 13.0F;
      float var17 = var2 - 13.0F;
      float var18 = var17 - var16;
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)var16 + (double)0.5F, (double)var14, (double)var17 - (double)0.5F, (double)var15, -1);
      RenderUtil.drawRectImmediate((double)var16, (double)var14 + (double)0.5F, (double)var17, (double)var15 - (double)0.5F, -1);
      ScissorUtil.applyEqualDepth();
      RenderUtil.drawRectImmediate((double)var16, (double)var14, (double)var17, (double)var15, -11316397);
      boolean var19 = var7 && (float)var4 >= var16 - 1.0F && (float)var4 <= var17 && (float)var5 >= var14 && (float)var5 <= var15 && mc.currentScreen instanceof GuiChat;
      if (var7 && var12 && var19) {
         double var20 = (double)(((float)var4 - var16) / var18);
         RenderUtil.drawRectImmediate((double)var16, (double)var14, (double)var16 + var20 * (double)var18, (double)var15, ColorUtil.grayscale(255, 35));
         ScissorUtil.applyDepthFunc(515);
         long var22 = Math.round((double)var10 * var20);
         String var24 = "Jump to " + this.formatDuration(var22);
         float var25 = (float)mc.fontRendererObj.getStringWidthCached(var24);
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)var4 - var25 / 4.0F, (float)(var5 - 8), 1000.0F);
         GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
         mc.fontRendererObj.drawStringWithShadow(var24, (double)0.0F, (double)0.0F, var6 && Display.isActive() ? -1 : ColorUtil.grayscale(240));
         GlStateManager.popMatrix();
         boolean var26 = var19 && var6 && Display.isActive();
         if (var26 && this.timer.matches(300L)) {
            this.timer.reset();
            (new Thread(() -> Spotify.lambda$renderProgressBar$2(0))).start();
         } else if (var26 && var6) {
            this.timer.reset();
         }
      }

      ScissorUtil.applyEqualDepth();
      double var27 = Math.max((double)0.0F, Math.min((double)1.0F, (double)var8 / (double)var10));
      RenderUtil.drawRectImmediate((double)var16, (double)var14, (double)var16 + var27 * (double)var18 - (double)0.5F, (double)var15, var19 ? -14829228 : -5000269);
      RenderUtil.drawRectImmediate((double)var16 + var27 * (double)var18 - (double)0.5F, (double)var14 + (double)0.5F, (double)var16 + var27 * (double)var18, (double)var15 - (double)0.5F, var19 ? -14829228 : -5000269);
      if (var19) {
         GlStateManager.pushMatrix();
         GlStateManager.translate((double)var16 + var27 * (double)var18, (double)var15 - (double)1.25F, (double)0.0F);
         RenderUtil.drawFilledCircle(0, 0, (double)2.0F, -1);
         GlStateManager.popMatrix();
      }

      ScissorUtil.endScissor();
      this.drawScaledString(this.formatDuration(var8), var1 - 2.5F, var14 - 0.5F, -5000269, 0.5F);
      this.drawScaledString(this.formatDuration(var10), var17 + 3.0F, var14 - 0.5F, -5000269, 0.5F);
   }

   public void renderVolumeSlider(float var1, float var2, int var3, int var4, boolean var5, double var6) {
      double var9 = (double)(var1 + (float)this.getWidgetWidth()) - (double)1.5F - (double)35.0F;
      double var11 = (double)(var1 + (float)this.getWidgetWidth() - 1.5F);
      double var13 = var6 + (double)2.5F;
      boolean var15 = (double)var3 >= var9 && (double)var3 <= var11 && (double)var4 >= var6 && (double)var4 <= var13 && mc.currentScreen instanceof GuiChat;
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate(var9 + (double)0.5F, var6, var11 - (double)0.5F, var13, -1);
      RenderUtil.drawRectImmediate(var9, var6 + (double)0.5F, var11, var13 - (double)0.5F, -1);
      ScissorUtil.applyEqualDepth();
      RenderUtil.drawRectImmediate(var9, var6, var11, var13, -11316397);
      double var16 = (var11 - var9) * (double)((float)spotifyController.getVolume() / 100.0F);
      RenderUtil.drawRectImmediate(var9, var6, var9 + var16 - (double)0.5F, var13, var15 ? -14829228 : -5000269);
      RenderUtil.drawRectImmediate(var9 + var16 - (double)0.5F, var6 + (double)0.5F, var9 + var16, var13 - (double)0.5F, var15 ? -14829228 : -5000269);
      ScissorUtil.endScissor();
      if (var15) {
         GlStateManager.pushMatrix();
         GlStateManager.translate(var9 + var16, var13 - (double)1.25F, (double)0.0F);
         RenderUtil.drawFilledCircle(0, 0, (double)2.0F, -1);
         GlStateManager.popMatrix();
      }

      GlStateManager.pushMatrix();
      float var18 = (float)mc.fontRendererObj.getStringWidthCached(spotifyController.getVolume() + "%");
      GlStateManager.translate((double)(var1 + (float)this.getWidgetWidth()) - (double)1.5F - (double)17.5F - (double)(var18 / 4.0F), var13 - (double)9.0F, (double)0.0F);
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
      mc.fontRendererObj.drawStringWithShadow(spotifyController.getVolume() + "%", (double)0.0F, (double)0.0F, -5000269);
      GlStateManager.popMatrix();
      boolean var19 = var15 && var5 && Display.isActive();
      if (var15) {
         double var20 = ((double)var3 - var9) / (var11 - var9);
         int var22 = Math.round((float)((double)100.0F * var20));
         String var23 = "Set volume " + var22 + "%";
         float var24 = (float)mc.fontRendererObj.getStringWidthCached(var23);
         GlStateManager.pushMatrix();
         GlStateManager.translate((double)var3 - (double)(var24 / 2.0F) * (double)0.5F, (double)(var4 + 12), (double)0.0F);
         GlStateManager.scale(0.51, 0.51, 0.51);
         mc.fontRendererObj.drawStringWithShadow(var23, (double)0.0F, (double)0.0F, var19 ? -1 : ColorUtil.grayscale(240));
         GlStateManager.popMatrix();
         if (var19 && this.timer.matches(300L)) {
            this.timer.reset();
            (new Thread(() -> Spotify.lambda$renderVolumeSlider$3(0))).start();
         } else if (var19 && var5) {
            this.timer.reset();
         }
      }

   }

   public void renderPlaybackControls(float var1, float var2, int var3, int var4, boolean var5, SpotifyPlaybackState var6) {
      this.drawButton((double)(var1 + (float)this.getWidgetWidth() / 2.0F - 4.0F), (double)(var2 + (float)this.getWidgetHeight() + 2.0F), var3, var4, var5, var6.isPlaying() ? 8 : 16, 8, true, Spotify::lambda$renderSpotifyControls$4);
      this.drawButton((double)(var1 + (float)this.getWidgetWidth() / 2.0F - 4.0F - 16.0F), (double)(var2 + (float)this.getWidgetHeight() + 2.0F), var3, var4, var5, 0, 8, false, Spotify::lambda$renderSpotifyControls$5);
      this.drawButtonRotated((double)(var1 + (float)this.getWidgetWidth() / 2.0F - 4.0F + 16.0F), (double)(var2 + (float)this.getWidgetHeight() + 2.0F), var3, var4, var5, 0, 8, false, true, Spotify::lambda$renderSpotifyControls$6);
      this.drawToggleButton((double)(var1 + (float)this.getWidgetWidth() / 2.0F - 4.0F - 32.0F), (double)(var2 + (float)this.getWidgetHeight() + 2.0F), var3, var4, var5, var6.isShuffled(), 16, 0, () -> Spotify.lambda$renderSpotifyControls$7((client.management.spotify.SpotifyPlaybackState)null));
      this.drawToggleButton((double)(var1 + (float)this.getWidgetWidth() / 2.0F - 4.0F - 48.0F), (double)(var2 + (float)this.getWidgetHeight() + 2.0F), var3, var4, var5, !var6.getText_3().equals("off"), var6.getText_3().equals("track") ? 0 : 8, 0, Spotify::lambda$renderSpotifyControls$8);
   }

   public void drawButton(double var1, double var3, int var5, int var6, boolean var7, int var8, int var9, boolean var10, RenderCallback var11) {
      this.drawButtonRotated(var1, var3, var5, var6, var7, var8, var9, var10, false, var11);
   }

   public void drawButtonRotated(double var1, double var3, int var5, int var6, boolean var7, int var8, int var9, boolean var10, boolean var11, RenderCallback var12) {
      boolean var14 = (double)var5 >= var1 && (double)var5 <= var1 + (double)8.0F && (double)var6 >= var3 && (double)var6 <= var3 + (double)8.0F && mc.currentScreen instanceof GuiChat;
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      mc.getTextureManager().bindTexture(resource_3);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10241, 9729);
      if (var10) {
         double var15 = var14 && !var7 ? (double)1.25F : 1.15;
         RenderUtil.applyColor(-1);
         GlStateManager.translate(var1 + (double)4.0F, var3 + (double)4.0F, (double)0.0F);
         GlStateManager.scale(var15, var15, (double)1.0F);
         GlStateManager.pushMatrix();
         Gui.drawModalRectWithCustomSizedTexture(-4, -4, (float)var8, (float)var9, 8, 8, 24.0F, 16.0F);
      } else {
         RenderUtil.applyColor(var14 && !var7 ? ColorUtil.grayscale(255) : ColorUtil.grayscale(179));
         GlStateManager.translate(var1, var3, (double)0.0F);
         if (var11) {
            GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
         }

         GlStateManager.pushMatrix();
         Gui.drawModalRectWithCustomSizedTexture(var11 ? -8 : 0, var11 ? -8 : 0, (float)var8, (float)var9, 8, 8, 24.0F, 16.0F);
      }

      GlStateManager.popMatrix();
      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.popMatrix();
      boolean var17 = var14 && var7 && Display.isActive();
      if (var17 && this.timer.matches(300L)) {
         this.timer.reset();
         Objects.requireNonNull(var12);
         (new Thread(var12::onClick)).start();
      } else if (var17 && var7) {
         this.timer.reset();
      }

   }

   public void drawToggleButton(double var1, double var3, int var5, int var6, boolean var7, boolean var8, int var9, int var10, RenderCallback var11) {
      boolean var13 = (double)var5 >= var1 && (double)var5 <= var1 + (double)8.0F && (double)var6 >= var3 && (double)var6 <= var3 + (double)8.0F && mc.currentScreen instanceof GuiChat;
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      mc.getTextureManager().bindTexture(resource_3);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10241, 9729);
      GlStateManager.translate(var1, var3, (double)0.0F);
      GlStateManager.pushMatrix();
      RenderUtil.applyColor(var8 ? -14829228 : ColorUtil.grayscale(179));
      Gui.drawModalRectWithCustomSizedTexture(0, 0, (float)var9, (float)var10, 8, 8, 24.0F, 16.0F);
      RenderUtil.applyColor(-1);
      GlStateManager.popMatrix();
      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.popMatrix();
      if (var8) {
         GlStateManager.pushMatrix();
         GlStateManager.translate(var1 + (double)4.0F, var3 + (double)9.0F, (double)0.0F);
         RenderUtil.drawRectImmediate((double)-1.0F, (double)-1.0F, (double)1.0F, (double)1.0F, ColorUtil.withAlpha(-14829228, 125));
         RenderUtil.drawRectImmediate((double)-0.5F, (double)-1.0F, (double)0.5F, (double)1.0F, ColorUtil.withAlpha(-14829228, 200));
         RenderUtil.drawRectImmediate((double)-1.0F, (double)-0.5F, (double)1.0F, (double)0.5F, ColorUtil.withAlpha(-14829228, 200));
         GlStateManager.popMatrix();
      }

      boolean var14 = var13 && var7 && Display.isActive();
      if (var14 && this.timer.matches(300L)) {
         this.timer.reset();
         Objects.requireNonNull(var11);
         (new Thread(var11::onClick)).start();
      } else if (var14 && var7) {
         this.timer.reset();
      }

   }

   public String formatDuration(long var1) {
      return String.format("%02d:%02d", TimeUnit.MILLISECONDS.toMinutes(var1), TimeUnit.MILLISECONDS.toSeconds(var1) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(var1)));
   }

   public void drawScaledString(String var1, float var2, float var3, int var4, float var5) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(var2, var3, 0.0F);
      GlStateManager.scale(var5, var5, var5);
      Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var1, 0.0F, 0.0F, var4);
      GlStateManager.popMatrix();
   }

   public int getWidgetWidth() {
      return 120;
   }

   public int getWidgetHeight() {
      return 28;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (this.isEnabled()) {
         this.checkModeChange();
      }

      ScaledResolution var2 = new ScaledResolution(mc);
      double var3 = (double)var2.getScaleFactor() / Math.pow((double)var2.getScaleFactor(), (double)2.0F);
      float var5 = ((Number)((Setting)this.settingMap.get("X")).getValue()).floatValue() * (float)var3;
      float var6 = ((Number)((Setting)this.settingMap.get("Y")).getValue()).floatValue() * (float)var3;
      RenderGuiEvent var7 = (RenderGuiEvent)var1.getEvent();
      GlStateManager.pushMatrix();

      try {
         this.renderPlayer(var5, var6, var7.getScaledResolution());
      } catch (Exception var9) {
      }

      GlStateManager.popMatrix();
   }

   public static void lambda$renderSpotifyControls$8() {
      spotifyController.cycleRepeatMode();
   }

   public static void lambda$renderSpotifyControls$7(SpotifyPlaybackState var0) {
      spotifyController.setShuffle(!var0.isShuffled());
   }

   public static void lambda$renderSpotifyControls$6() {
      spotifyController.nextTrack();
   }

   public static void lambda$renderSpotifyControls$5() {
      spotifyController.previousOrRestart();
   }

   public static void lambda$renderSpotifyControls$4() {
      spotifyController.togglePlayPause();
   }

   public static void lambda$renderVolumeSlider$3(int var0) {
      spotifyController.setVolume(var0);
   }

   public static void lambda$renderProgressBar$2(long var0) {
      spotifyController.seekTo(var0);
   }

   public void lambda$requestSmtcAlbumArtLoad$1(int var1, int var2) {
      String var3 = spotifyMediaSession.getText_3();
      if (var3 != null && !var3.isEmpty()) {
         BufferedImage var4 = this.computeBufferedImage(var3);
         if (var2 == this.artRequestId) {
            if (var4 == null) {
               if (var1 == this.pendingArtId) {
                  this.pendingArtId = -1;
               }

            } else {
               this.bufferedImage = var4;
               this.fetchedArtId = var1;
            }
         }
      } else {
         if (var1 == this.pendingArtId) {
            this.pendingArtId = -1;
         }

      }
   }

   public static Thread lambda$static$0(Runnable var0) {
      Thread var1 = new Thread(var0, "SMTC Album Art");
      var1.setDaemon(true);
      return var1;
   }
}
