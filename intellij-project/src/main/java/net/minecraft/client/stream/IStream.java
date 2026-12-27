package net.minecraft.client.stream;

import tv.twitch.ErrorCode;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.chat.ChatUserInfo;

public interface IStream {
   void shutdownStream();

   void updateStream();

   void captureAndSubmitFrame();

   boolean isLoggedIn();

   boolean isReadyToBroadcast();

   boolean isBroadcasting();

   void sendActionMetadata(Metadata var1, long var2);

   void sendMetadataSpan(Metadata var1, long var2, long var4);

   boolean isPaused();

   void requestCommercial();

   void pauseStream();

   void resumeStream();

   void updateStreamVolume();

   void startBroadcasting();

   void stopBroadcasting();

   IngestServer[] getIngestServers();

   void startIngestTest();

   IngestServerTester getIngestServerTester();

   boolean isIngestTestRunning();

   int getViewerCount();

   boolean hasMatchingChatChannel();

   String getChatChannelName();

   ChatUserInfo getChatUserInfo(String var1);

   void sendChatMessage(String var1);

   boolean isStreamingAvailable();

   ErrorCode getErrorCode();

   boolean isAuthenticated();

   void muteMicrophone(boolean var1);

   boolean isMicrophoneMuted();

   IStream$AuthFailureReason getAuthFailureReason();
}
