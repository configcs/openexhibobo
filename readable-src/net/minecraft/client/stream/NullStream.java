package net.minecraft.client.stream;

import tv.twitch.ErrorCode;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.chat.ChatUserInfo;

public class NullStream implements IStream {
   public final Throwable q;

   public NullStream(Throwable var1) {
      this.q = var1;
   }

   public void shutdownStream() {
   }

   public void updateStream() {
   }

   public void captureAndSubmitFrame() {
   }

   public boolean isLoggedIn() {
      return false;
   }

   public boolean isReadyToBroadcast() {
      return false;
   }

   public boolean isBroadcasting() {
      return false;
   }

   public void sendActionMetadata(Metadata var1, long var2) {
   }

   public void sendMetadataSpan(Metadata var1, long var2, long var4) {
   }

   public boolean isPaused() {
      return false;
   }

   public void requestCommercial() {
   }

   public void pauseStream() {
   }

   public void resumeStream() {
   }

   public void updateStreamVolume() {
   }

   public void startBroadcasting() {
   }

   public void stopBroadcasting() {
   }

   public IngestServer[] getIngestServers() {
      return new IngestServer[0];
   }

   public void startIngestTest() {
   }

   public IngestServerTester getIngestServerTester() {
      return null;
   }

   public boolean isIngestTestRunning() {
      return false;
   }

   public int getViewerCount() {
      return 0;
   }

   public boolean hasMatchingChatChannel() {
      return false;
   }

   public String getChatChannelName() {
      return null;
   }

   public ChatUserInfo getChatUserInfo(String var1) {
      return null;
   }

   public void sendChatMessage(String var1) {
   }

   public boolean isStreamingAvailable() {
      return false;
   }

   public ErrorCode getErrorCode() {
      return null;
   }

   public boolean isAuthenticated() {
      return false;
   }

   public void muteMicrophone(boolean var1) {
   }

   public boolean isMicrophoneMuted() {
      return false;
   }

   public IStream$AuthFailureReason getAuthFailureReason() {
      return IStream$AuthFailureReason.ERROR;
   }

   public Throwable X() {
      return this.q;
   }
}
