package net.minecraft.client.stream;

import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;

public interface BroadcastController$BroadcastListener {
   void onRequestAuthToken(ErrorCode var1, AuthToken var2);

   void onLogin(ErrorCode var1);

   void onGameNameList(ErrorCode var1, GameInfo[] var2);

   void onBroadcastStateChanged(BroadcastController$BroadcastState var1);

   void onLoggedOut();

   void onStreamInfo(StreamInfo var1);

   void onIngestList(IngestList var1);

   void onSubmitFrameError(ErrorCode var1);

   void onBroadcastStarted();

   void onBroadcastStopped();

   void onBroadcastStartFailed(ErrorCode var1);
}
