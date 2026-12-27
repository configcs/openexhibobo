package net.minecraft.client.stream;

import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.UserInfo;

public class BroadcastController$1 implements IStreamCallbacks {
   final BroadcastController z;

   BroadcastController$1(BroadcastController var1) {
      this.z = var1;
   }

   public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
      if (ErrorCode.succeeded(var1)) {
         this.z.authenticationToken = var2;
         this.z.setBroadcastState(BroadcastController$BroadcastState.Authenticated);
      } else {
         this.z.authenticationToken.data = "";
         this.z.setBroadcastState(BroadcastController$BroadcastState.Initialized);
         String var4 = ErrorCode.getString(var1);
         this.z.logError(String.format("RequestAuthTokenDoneCallback got failure: %s", var4));
      }

      try {
         if (this.z.broadcastListener != null) {
            this.z.broadcastListener.onRequestAuthToken(var1, var2);
         }
      } catch (Exception var5) {
         this.z.logError(var5.toString());
      }

   }

   public void loginCallback(ErrorCode var1, ChannelInfo var2) {
      if (ErrorCode.succeeded(var1)) {
         this.z.channelInfo = var2;
         this.z.setBroadcastState(BroadcastController$BroadcastState.LoggedIn);
         this.z.loggedIn = true;
      } else {
         this.z.setBroadcastState(BroadcastController$BroadcastState.Initialized);
         this.z.loggedIn = false;
         String var4 = ErrorCode.getString(var1);
         this.z.logError(String.format("LoginCallback got failure: %s", var4));
      }

      try {
         if (this.z.broadcastListener != null) {
            this.z.broadcastListener.onLogin(var1);
         }
      } catch (Exception var5) {
         this.z.logError(var5.toString());
      }

   }

   public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
      if (ErrorCode.succeeded(var1)) {
         this.z.ingestList = var2;
         this.z.ingestServ = this.z.ingestList.getDefaultServer();
         this.z.setBroadcastState(BroadcastController$BroadcastState.ReceivedIngestServers);

         try {
            if (this.z.broadcastListener != null) {
               this.z.broadcastListener.onIngestList(var2);
            }
         } catch (Exception var5) {
            this.z.logError(var5.toString());
         }
      } else {
         String var4 = ErrorCode.getString(var1);
         this.z.logError(String.format("IngestListCallback got failure: %s", var4));
         this.z.setBroadcastState(BroadcastController$BroadcastState.LoggingIn);
      }

   }

   public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
      this.z.userInfo = var2;
      if (ErrorCode.failed(var1)) {
         String var3 = ErrorCode.getString(var1);
         this.z.logError(String.format("UserInfoDoneCallback got failure: %s", var3));
      }

   }

   public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
      if (ErrorCode.succeeded(var1)) {
         this.z.streamInfo = var2;

         try {
            if (this.z.broadcastListener != null) {
               this.z.broadcastListener.onStreamInfo(var2);
            }
         } catch (Exception var5) {
            this.z.logError(var5.toString());
         }
      } else {
         String var4 = ErrorCode.getString(var1);
         this.z.logWarning(String.format("StreamInfoDoneCallback got failure: %s", var4));
      }

   }

   public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
      this.z.archivingState = var2;
      if (ErrorCode.failed(var1)) {
      }

   }

   public void runCommercialCallback(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         String var2 = ErrorCode.getString(var1);
         this.z.logWarning(String.format("RunCommercialCallback got failure: %s", var2));
      }

   }

   public void setStreamInfoCallback(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         String var2 = ErrorCode.getString(var1);
         this.z.logWarning(String.format("SetStreamInfoCallback got failure: %s", var2));
      }

   }

   public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
      if (ErrorCode.failed(var1)) {
         String var3 = ErrorCode.getString(var1);
         this.z.logError(String.format("GameNameListCallback got failure: %s", var3));
      }

      try {
         if (this.z.broadcastListener != null) {
            this.z.broadcastListener.onGameNameList(var1, var2 == null ? new GameInfo[0] : var2.list);
         }
      } catch (Exception var4) {
         this.z.logError(var4.toString());
      }

   }

   public void bufferUnlockCallback(long var1) {
      FrameBuffer var3 = FrameBuffer.lookupBuffer(var1);
      this.z.freeBuffers.add(var3);
   }

   public void startCallback(ErrorCode var1) {
      if (ErrorCode.succeeded(var1)) {
         try {
            if (this.z.broadcastListener != null) {
               this.z.broadcastListener.onBroadcastStarted();
            }
         } catch (Exception var5) {
            this.z.logError(var5.toString());
         }

         this.z.setBroadcastState(BroadcastController$BroadcastState.Broadcasting);
      } else {
         this.z.videoParamaters = null;
         this.z.audioParamaters = null;
         this.z.setBroadcastState(BroadcastController$BroadcastState.ReadyToBroadcast);

         try {
            if (this.z.broadcastListener != null) {
               this.z.broadcastListener.onBroadcastStartFailed(var1);
            }
         } catch (Exception var4) {
            this.z.logError(var4.toString());
         }

         String var3 = ErrorCode.getString(var1);
         this.z.logError(String.format("startCallback got failure: %s", var3));
      }

   }

   public void stopCallback(ErrorCode var1) {
      if (ErrorCode.succeeded(var1)) {
         this.z.videoParamaters = null;
         this.z.audioParamaters = null;
         this.z.freeFrameBuffers();

         try {
            if (this.z.broadcastListener != null) {
               this.z.broadcastListener.onBroadcastStopped();
            }
         } catch (Exception var4) {
            this.z.logError(var4.toString());
         }

         if (this.z.loggedIn) {
            this.z.setBroadcastState(BroadcastController$BroadcastState.ReadyToBroadcast);
         } else {
            this.z.setBroadcastState(BroadcastController$BroadcastState.Initialized);
         }
      } else {
         this.z.setBroadcastState(BroadcastController$BroadcastState.ReadyToBroadcast);
         String var3 = ErrorCode.getString(var1);
         this.z.logError(String.format("stopCallback got failure: %s", var3));
      }

   }

   public void sendActionMetaDataCallback(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         String var2 = ErrorCode.getString(var1);
         this.z.logError(String.format("sendActionMetaDataCallback got failure: %s", var2));
      }

   }

   public void sendStartSpanMetaDataCallback(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         String var2 = ErrorCode.getString(var1);
         this.z.logError(String.format("sendStartSpanMetaDataCallback got failure: %s", var2));
      }

   }

   public void sendEndSpanMetaDataCallback(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         String var2 = ErrorCode.getString(var1);
         this.z.logError(String.format("sendEndSpanMetaDataCallback got failure: %s", var2));
      }

   }
}
