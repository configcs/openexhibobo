package net.minecraft.client.stream;

import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.mojang.authlib.properties.Property;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.stream.GuiTwitchUserMode;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent$Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Util;
import net.minecraft.util.Util$EnumOS;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.lwjgl.opengl.GL11;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.VideoParams;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

public class TwitchStream implements BroadcastController$BroadcastListener, ChatController$ChatListener, IngestServerTester$IngestTestListener, IStream {
   public static final Logger LOGGER = LogManager.getLogger();
   public static final Marker STREAM_MARKER = MarkerManager.getMarker("STREAM");
   public final BroadcastController broadcastController;
   public final ChatController chatController;
   public String channelName;
   public final Minecraft mc;
   public final IChatComponent twitchComponent = new ChatComponentText("Twitch");
   public final Map chatUserInfoMap = Maps.newHashMap();
   public Framebuffer framebuffer;
   public boolean r;
   public int targetFPS = 30;
   public long lastFrameTime = 0L;
   public boolean isIngestTestFinished = false;
   public boolean authenticated;
   public boolean isStreamPaused;
   public boolean microphoneMuted;
   public IStream$AuthFailureReason authFailureReason;
   public static boolean isNativeLibraryLoaded;

   public TwitchStream(Minecraft var1, Property var2) {
      this.authFailureReason = IStream$AuthFailureReason.ERROR;
      this.mc = var1;
      this.broadcastController = new BroadcastController();
      this.chatController = new ChatController();
      this.broadcastController.setBroadcastListener(this);
      this.chatController.i(this);
      this.broadcastController.setClientId("nmt37qblda36pvonovdkbopzfzw3wlq");
      this.chatController.g("nmt37qblda36pvonovdkbopzfzw3wlq");
      this.twitchComponent.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE);
      if (var2 != null && !Strings.isNullOrEmpty(var2.getValue()) && OpenGlHelper.framebufferSupported) {
         TwitchStream$1 var3 = new TwitchStream$1(this, "Twitch authenticator", var2);
         ((Thread)var3).setDaemon(true);
         ((Thread)var3).start();
      }

   }

   public void shutdownStream() {
      LOGGER.debug(STREAM_MARKER, "Shutdown streaming");
      this.broadcastController.statCallback();
      this.chatController.R();
   }

   public void updateStream() {
      int var2 = this.mc.gameSettings.d2;
      boolean var3 = this.channelName != null && this.chatController.C(this.channelName);
      boolean var4 = this.chatController.L() == ChatController$ChatState.Initialized && (this.channelName == null || this.chatController.L(this.channelName) == ChatController$EnumChannelState.Disconnected);
      if (var2 == 2) {
         if (var3) {
            LOGGER.debug(STREAM_MARKER, "Disconnecting from twitch chat per user options");
            this.chatController.H(this.channelName);
         }
      } else if (var2 == 1) {
         if (var4 && this.broadcastController.isLoggedIn()) {
            LOGGER.debug(STREAM_MARKER, "Connecting to twitch chat per user options");
            this.connectChat();
         }
      } else if (var2 == 0) {
         if (var3 && !this.isBroadcasting()) {
            LOGGER.debug(STREAM_MARKER, "Disconnecting from twitch chat as user is no longer streaming");
            this.chatController.H(this.channelName);
         } else if (var4 && this.isBroadcasting()) {
            LOGGER.debug(STREAM_MARKER, "Connecting to twitch chat as user is streaming");
            this.connectChat();
         }
      }

      this.broadcastController.update();
      this.chatController.C();
   }

   public void connectChat() {
      ChatController$ChatState var2 = this.chatController.L();
      String var3 = this.broadcastController.getChannelInfo().name;
      this.channelName = var3;
      if (var2 != ChatController$ChatState.Initialized) {
         LOGGER.warn("Invalid twitch chat state {}", new Object[]{var2});
      } else if (this.chatController.L(this.channelName) == ChatController$EnumChannelState.Disconnected) {
         this.chatController.L2(var3);
      } else {
         LOGGER.warn("Invalid twitch chat state {}", new Object[]{var2});
      }

   }

   public void captureAndSubmitFrame() {
      if (this.broadcastController.isBroadcasting() && !this.broadcastController.isPaused()) {
         long var1 = System.nanoTime();
         long var3 = (long)(1000000000 / this.targetFPS);
         long var5 = var1 - this.lastFrameTime;
         boolean var7 = var5 >= var3;
         if (var7) {
            FrameBuffer var8 = this.broadcastController.acquireFrameBuffer();
            Framebuffer var9 = this.mc.getFramebuffer();
            this.framebuffer.bindFramebuffer(true);
            GlStateManager.matrixMode(5889);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.ortho((double)0.0F, (double)this.framebuffer.framebufferWidth, (double)this.framebuffer.framebufferHeight, (double)0.0F, (double)1000.0F, (double)3000.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, 0.0F, -2000.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.viewport(0, 0, this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight);
            GlStateManager.enableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.disableBlend();
            float var10 = (float)this.framebuffer.framebufferWidth;
            float var11 = (float)this.framebuffer.framebufferHeight;
            float var12 = (float)var9.framebufferWidth / (float)var9.framebufferTextureWidth;
            float var13 = (float)var9.framebufferHeight / (float)var9.framebufferTextureHeight;
            var9.bindFramebufferTexture();
            GL11.glTexParameterf(3553, 10241, 9729.0F);
            GL11.glTexParameterf(3553, 10240, 9729.0F);
            Tessellator var14 = Tessellator.getInstance();
            WorldRenderer var15 = var14.getWorldRenderer();
            var15.begin(7, DefaultVertexFormats.POSITION_TEX);
            var15.pos((double)0.0F, (double)var11, (double)0.0F).tex((double)0.0F, (double)var13).w();
            var15.pos((double)var10, (double)var11, (double)0.0F).tex((double)var12, (double)var13).w();
            var15.pos((double)var10, (double)0.0F, (double)0.0F).tex((double)var12, (double)0.0F).w();
            var15.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).w();
            var14.draw();
            var9.unbindFramebufferTexture();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.broadcastController.captureFramebuffer(var8);
            this.framebuffer.unbindFramebuffer();
            this.broadcastController.submitStreamFrame(var8);
            this.lastFrameTime = var1;
         }
      }

   }

   public boolean isLoggedIn() {
      return this.broadcastController.isLoggedIn();
   }

   public boolean isReadyToBroadcast() {
      return this.broadcastController.isReadyToBroadcast();
   }

   public boolean isBroadcasting() {
      return this.broadcastController.isBroadcasting();
   }

   public void sendActionMetadata(Metadata var1, long var2) {
      if (this.isBroadcasting() && this.r) {
         long var5 = this.broadcastController.getStreamTime();
         if (!this.broadcastController.sendActionMetadata(var1.I(), var5 + var2, var1.m(), var1.x())) {
            LOGGER.warn(STREAM_MARKER, "Couldn't send stream metadata action at {}: {}", new Object[]{var5 + var2, var1});
         } else {
            LOGGER.debug(STREAM_MARKER, "Sent stream metadata action at {}: {}", new Object[]{var5 + var2, var1});
         }
      }

   }

   public void sendMetadataSpan(Metadata var1, long var2, long var4) {
      if (this.isBroadcasting() && this.r) {
         long var7 = this.broadcastController.getStreamTime();
         String var9 = var1.m();
         String var10 = var1.x();
         long var11 = this.broadcastController.sendStartSpanMetadata(var1.I(), var7 + var2, var9, var10);
         if (var11 < 0L) {
            LOGGER.warn(STREAM_MARKER, "Could not send stream metadata sequence from {} to {}: {}", new Object[]{var7 + var2, var7 + var4, var1});
         } else if (this.broadcastController.sendEndSpanMetadata(var1.I(), var7 + var4, var11, var9, var10)) {
            LOGGER.debug(STREAM_MARKER, "Sent stream metadata sequence from {} to {}: {}", new Object[]{var7 + var2, var7 + var4, var1});
         } else {
            LOGGER.warn(STREAM_MARKER, "Half-sent stream metadata sequence from {} to {}: {}", new Object[]{var7 + var2, var7 + var4, var1});
         }
      }

   }

   public boolean isPaused() {
      return this.broadcastController.isPaused();
   }

   public void requestCommercial() {
      if (this.broadcastController.requestCommercial()) {
         LOGGER.debug(STREAM_MARKER, "Requested commercial from Twitch");
      } else {
         LOGGER.warn(STREAM_MARKER, "Could not request commercial from Twitch");
      }

   }

   public void pauseStream() {
      this.broadcastController.pauseBroadcast();
      this.isStreamPaused = true;
      this.updateStreamVolume();
   }

   public void resumeStream() {
      this.broadcastController.resumeBroadcast();
      this.isStreamPaused = false;
      this.updateStreamVolume();
   }

   public void updateStreamVolume() {
      if (this.isBroadcasting()) {
         float var1 = this.mc.gameSettings.streamSystemVolume;
         boolean var2 = this.isStreamPaused || var1 <= 0.0F;
         this.broadcastController.setSystemVolume(var2 ? 0.0F : var1);
         this.broadcastController.setMicrophoneVolume(this.isMicrophoneMuted() ? 0.0F : this.mc.gameSettings.streamMicVolume);
      }

   }

   public void startBroadcasting() {
      GameSettings var2 = this.mc.gameSettings;
      VideoParams var3 = this.broadcastController.createVideoParams(formatStreamKbps(var2.streamKbps), formatStreamFps(var2.streamFps), formatStreamBps(var2.streamBytesPerPixel), (float)this.mc.displayWidth / (float)this.mc.displayHeight);
      switch (var2.streamCompression) {
         case 0 -> var3.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_LOW;
         case 1 -> var3.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_MEDIUM;
         case 2 -> var3.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
      }

      if (this.framebuffer == null) {
         this.framebuffer = new Framebuffer(var3.outputWidth, var3.outputHeight, false);
      } else {
         this.framebuffer.createBindFramebuffer(var3.outputWidth, var3.outputHeight);
      }

      if (var2.streamPreferredServer != null && var2.streamPreferredServer.length() > 0) {
         for(IngestServer var7 : this.getIngestServers()) {
            if (var7.serverUrl.equals(var2.streamPreferredServer)) {
               this.broadcastController.setIngestServer(var7);
               break;
            }
         }
      }

      this.targetFPS = var3.targetFps;
      this.r = var2.streamSendMetadata;
      this.broadcastController.startBroadcasting(var3);
      LOGGER.info(STREAM_MARKER, "Streaming at {}/{} at {} kbps to {}", new Object[]{var3.outputWidth, var3.outputHeight, var3.maxKbps, this.broadcastController.getIngestServer().serverUrl});
      this.broadcastController.setStreamInfo((String)null, "Minecraft", (String)null);
   }

   public void stopBroadcasting() {
      if (this.broadcastController.stopBroadcasting()) {
         LOGGER.info(STREAM_MARKER, "Stopped streaming to Twitch");
      } else {
         LOGGER.warn(STREAM_MARKER, "Could not stop streaming to Twitch");
      }

   }

   public void onRequestAuthToken(ErrorCode var1, AuthToken var2) {
   }

   public void onLogin(ErrorCode var1) {
      if (ErrorCode.succeeded(var1)) {
         LOGGER.debug(STREAM_MARKER, "Login attempt successful");
         this.authenticated = true;
      } else {
         LOGGER.warn(STREAM_MARKER, "Login attempt unsuccessful: {} (error code {})", new Object[]{ErrorCode.getString(var1), var1.getValue()});
         this.authenticated = false;
      }

   }

   public void onGameNameList(ErrorCode var1, GameInfo[] var2) {
   }

   public void onBroadcastStateChanged(BroadcastController$BroadcastState var1) {
      LOGGER.debug(STREAM_MARKER, "Broadcast state changed to {}", new Object[]{var1});
      if (var1 == BroadcastController$BroadcastState.Initialized) {
         this.broadcastController.setBroadcastState(BroadcastController$BroadcastState.Authenticated);
      }

   }

   public void onLoggedOut() {
      LOGGER.info(STREAM_MARKER, "Logged out of twitch");
   }

   public void onStreamInfo(StreamInfo var1) {
      LOGGER.debug(STREAM_MARKER, "Stream info updated; {} viewers on stream ID {}", new Object[]{var1.viewers, var1.streamId});
   }

   public void onIngestList(IngestList var1) {
   }

   public void onSubmitFrameError(ErrorCode var1) {
      LOGGER.warn(STREAM_MARKER, "Issue submitting frame: {} (Error code {})", new Object[]{ErrorCode.getString(var1), var1.getValue()});
      this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new ChatComponentText("Issue streaming frame: " + String.valueOf(var1) + " (" + ErrorCode.getString(var1) + ")"), 2);
   }

   public void onBroadcastStarted() {
      this.updateStreamVolume();
      LOGGER.info(STREAM_MARKER, "Broadcast to Twitch has started");
   }

   public void onBroadcastStopped() {
      LOGGER.info(STREAM_MARKER, "Broadcast to Twitch has stopped");
   }

   public void onBroadcastStartFailed(ErrorCode var1) {
      if (var1 == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
         ChatComponentTranslation var3 = new ChatComponentTranslation("stream.unavailable.soundflower.chat.link", new Object[0]);
         var3.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent$Action.OPEN_URL, "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"));
         var3.getChatStyle().setUnderlined(true);
         ChatComponentTranslation var4 = new ChatComponentTranslation("stream.unavailable.soundflower.chat", new Object[]{var3});
         var4.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
         this.mc.ingameGUI.getChatGUI().printChatMessage(var4);
      } else {
         ChatComponentTranslation var5 = new ChatComponentTranslation("stream.unavailable.unknown.chat", new Object[]{ErrorCode.getString(var1)});
         var5.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
         this.mc.ingameGUI.getChatGUI().printChatMessage(var5);
      }

   }

   public void onIngestTestStateChanged(IngestServerTester var1, IngestServerTester$IngestTestState var2) {
      LOGGER.debug(STREAM_MARKER, "Ingest test state changed to {}", new Object[]{var2});
      if (var2 == IngestServerTester$IngestTestState.Finished) {
         this.isIngestTestFinished = true;
      }

   }

   public static int formatStreamFps(float var0) {
      return MathHelper.floorFloat(10.0F + var0 * 50.0F);
   }

   public static int formatStreamKbps(float var0) {
      return MathHelper.floorFloat(230.0F + var0 * 3270.0F);
   }

   public static float formatStreamBps(float var0) {
      return 0.1F + var0 * 0.1F;
   }

   public IngestServer[] getIngestServers() {
      return this.broadcastController.getIngestList().getServers();
   }

   public void startIngestTest() {
      IngestServerTester var1 = this.broadcastController.startIngestTest();
      if (var1 != null) {
         var1.setIngestTestListener(this);
      }

   }

   public IngestServerTester getIngestServerTester() {
      return this.broadcastController.isReady();
   }

   public boolean isIngestTestRunning() {
      return this.broadcastController.isIngestTesting();
   }

   public int getViewerCount() {
      return this.isBroadcasting() ? this.broadcastController.getStreamInfo().viewers : 0;
   }

   public void onChatInitialization(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         LOGGER.error(STREAM_MARKER, "Chat failed to initialize");
      }

   }

   public void onChatShutdown(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         LOGGER.error(STREAM_MARKER, "Chat failed to shutdown");
      }

   }

   public void onChatStateChanged(ChatController$ChatState var1) {
   }

   public void onChatRawMessage(String var1, ChatRawMessage[] var2) {
      for(ChatRawMessage var7 : var2) {
         this.updateChatUserInfo(var7.userName, var7);
         if (this.shouldShowChatMessage(var7.modes, var7.subscriptions, this.mc.gameSettings.streamChatUserFilter)) {
            ChatComponentText var8 = new ChatComponentText(var7.userName);
            ChatComponentTranslation var9 = new ChatComponentTranslation("chat.stream." + (var7.action ? "emote" : "text"), new Object[]{this.twitchComponent, var8, EnumChatFormatting.getTextWithoutFormattingCodes(var7.message)});
            if (var7.action) {
               var9.getChatStyle().setItalic(true);
            }

            ChatComponentText var10 = new ChatComponentText("");
            var10.appendSibling(new ChatComponentTranslation("stream.userinfo.chatTooltip", new Object[0]));

            for(IChatComponent var12 : client.util.DecompilerRuntime.<IChatComponent>asIterable(GuiTwitchUserMode.C(var7.modes, var7.subscriptions, (IStream)null))) {
               var10.appendText("\n");
               var10.appendSibling(var12);
            }

            var8.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent$Action.SHOW_TEXT, var10));
            var8.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent$Action.TWITCH_USER_INFO, var7.userName));
            this.mc.ingameGUI.getChatGUI().printChatMessage(var9);
         }
      }

   }

   public void onChatTokenizedMessage(String var1, ChatTokenizedMessage[] var2) {
   }

   public void updateChatUserInfo(String var1, ChatRawMessage var2) {
      ChatUserInfo var3 = (ChatUserInfo)this.chatUserInfoMap.get(var1);
      if (var3 == null) {
         var3 = new ChatUserInfo();
         var3.displayName = var1;
         this.chatUserInfoMap.put(var1, var3);
      }

      var3.subscriptions = var2.subscriptions;
      var3.modes = var2.modes;
      var3.nameColorARGB = var2.nameColorARGB;
   }

   public boolean shouldShowChatMessage(Set var1, Set var2, int var3) {
      return var1.contains(ChatUserMode.TTV_CHAT_USERMODE_BANNED) ? false : (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR) ? true : (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_MODERATOR) ? true : (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_STAFF) ? true : (var3 == 0 ? true : (var3 == 1 ? var2.contains(ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) : false)))));
   }

   public void onChatUserChange(String var1, ChatUserInfo[] var2, ChatUserInfo[] var3, ChatUserInfo[] var4) {
      for(ChatUserInfo var9 : var3) {
         this.chatUserInfoMap.remove(var9.displayName);
      }

      for(ChatUserInfo var16 : var4) {
         this.chatUserInfoMap.put(var16.displayName, var16);
      }

      for(ChatUserInfo var17 : var2) {
         this.chatUserInfoMap.put(var17.displayName, var17);
      }

   }

   public void onChatConnected(String var1) {
      LOGGER.debug(STREAM_MARKER, "Chat connected");
   }

   public void onChatDisconnected(String var1) {
      LOGGER.debug(STREAM_MARKER, "Chat disconnected");
      this.chatUserInfoMap.clear();
   }

   public void onChatCleared(String var1, String var2) {
   }

   public void onEmoticonDataReady() {
   }

   public void onEmoticonDataCleared() {
   }

   public void onChatBadgesReady(String var1) {
   }

   public void onChatBadgesCleared(String var1) {
   }

   public boolean hasMatchingChatChannel() {
      return this.channelName != null && this.channelName.equals(this.broadcastController.getChannelInfo().name);
   }

   public String getChatChannelName() {
      return this.channelName;
   }

   public ChatUserInfo getChatUserInfo(String var1) {
      return (ChatUserInfo)this.chatUserInfoMap.get(var1);
   }

   public void sendChatMessage(String var1) {
      this.chatController.W(this.channelName, var1);
   }

   public boolean isStreamingAvailable() {
      return isNativeLibraryLoaded && this.broadcastController.isInitialized();
   }

   public ErrorCode getErrorCode() {
      return !isNativeLibraryLoaded ? ErrorCode.TTV_EC_OS_TOO_OLD : this.broadcastController.getErrorCode();
   }

   public boolean isAuthenticated() {
      return this.authenticated;
   }

   public void muteMicrophone(boolean var1) {
      this.microphoneMuted = var1;
      this.updateStreamVolume();
   }

   public boolean isMicrophoneMuted() {
      boolean var1 = this.mc.gameSettings.streamMicToggleBehavior == 1;
      return this.isStreamPaused || this.mc.gameSettings.streamMicVolume <= 0.0F || var1 != this.microphoneMuted;
   }

   public IStream$AuthFailureReason getAuthFailureReason() {
      return this.authFailureReason;
   }

   static {
      try {
         if (Util.getOSType() == Util$EnumOS.WINDOWS) {
            System.loadLibrary("avutil-ttv-51");
            System.loadLibrary("swresample-ttv-0");
            System.loadLibrary("libmp3lame-ttv");
            if (System.getProperty("os.arch").contains("64")) {
               System.loadLibrary("libmfxsw64");
            } else {
               System.loadLibrary("libmfxsw32");
            }
         }

         isNativeLibraryLoaded = true;
      } catch (Throwable var15) {
         isNativeLibraryLoaded = false;
      }

   }
}
