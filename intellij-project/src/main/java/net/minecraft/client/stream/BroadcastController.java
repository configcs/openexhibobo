package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ThreadSafeBoundList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.MessageLevel;
import tv.twitch.StandardCoreAPI;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioDeviceType;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.DesktopStreamAPI;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.StreamInfoForSetting;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;

public class BroadcastController {
   public static final Logger logger = LogManager.getLogger();
   public final int streamInfoRefreshInterval = 30;
   public final int frameBufferCount = 3;
   public static final ThreadSafeBoundList ERROR_LOG = new ThreadSafeBoundList(String.class, 50);
   public String lastError = null;
   public BroadcastController$BroadcastListener broadcastListener = null;
   public String clientId = "";
   public String defaultGameName = "";
   public String defaultTitle = "";
   public boolean y = true;
   public Core streamCore = null;
   public Stream theStream = null;
   public List allocatedBuffers = Lists.newArrayList();
   public List freeBuffers = Lists.newArrayList();
   public boolean initialized = false;
   public boolean loggedIn = false;
   public boolean shuttingDown = false;
   public BroadcastController$BroadcastState broadcastState;
   public String a;
   public VideoParams videoParamaters;
   public AudioParams audioParamaters;
   public IngestList ingestList;
   public IngestServer ingestServ;
   public AuthToken authenticationToken;
   public ChannelInfo channelInfo;
   public UserInfo userInfo;
   public StreamInfo streamInfo;
   public ArchivingState archivingState;
   public long lastStreamInfoTime;
   public IngestServerTester ingestServTester;
   public ErrorCode errorCode;
   public IStreamCallbacks streamCallback;
   public IStatCallbacks statCallbacks;

   public void setBroadcastListener(BroadcastController$BroadcastListener var1) {
      this.broadcastListener = var1;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public void setClientId(String var1) {
      this.clientId = var1;
   }

   public StreamInfo getStreamInfo() {
      return this.streamInfo;
   }

   public ChannelInfo getChannelInfo() {
      return this.channelInfo;
   }

   public boolean isBroadcasting() {
      return this.broadcastState == BroadcastController$BroadcastState.Broadcasting || this.broadcastState == BroadcastController$BroadcastState.Paused;
   }

   public boolean isReadyToBroadcast() {
      return this.broadcastState == BroadcastController$BroadcastState.ReadyToBroadcast;
   }

   public boolean isIngestTesting() {
      return this.broadcastState == BroadcastController$BroadcastState.IngestTesting;
   }

   public boolean isPaused() {
      return this.broadcastState == BroadcastController$BroadcastState.Paused;
   }

   public boolean isLoggedIn() {
      return this.loggedIn;
   }

   public IngestServer getIngestServer() {
      return this.ingestServ;
   }

   public void setIngestServer(IngestServer var1) {
      this.ingestServ = var1;
   }

   public IngestList getIngestList() {
      return this.ingestList;
   }

   public void setMicrophoneVolume(float var1) {
      this.theStream.setVolume(AudioDeviceType.TTV_RECORDER_DEVICE, var1);
   }

   public void setSystemVolume(float var1) {
      this.theStream.setVolume(AudioDeviceType.TTV_PLAYBACK_DEVICE, var1);
   }

   public IngestServerTester isReady() {
      return this.ingestServTester;
   }

   public long getStreamTime() {
      return this.theStream.getStreamTime();
   }

   public boolean canCaptureAudio() {
      return true;
   }

   public ErrorCode getErrorCode() {
      return this.errorCode;
   }

   public BroadcastController() {
      this.broadcastState = BroadcastController$BroadcastState.Uninitialized;
      this.a = null;
      this.videoParamaters = null;
      this.audioParamaters = null;
      this.ingestList = new IngestList(new IngestServer[0]);
      this.ingestServ = null;
      this.authenticationToken = new AuthToken();
      this.channelInfo = new ChannelInfo();
      this.userInfo = new UserInfo();
      this.streamInfo = new StreamInfo();
      this.archivingState = new ArchivingState();
      this.lastStreamInfoTime = 0L;
      this.ingestServTester = null;
      this.streamCallback = new BroadcastController$1(this);
      this.statCallbacks = new BroadcastController$2(this);
      this.streamCore = Core.getInstance();
      if (Core.getInstance() == null) {
         this.streamCore = new Core(new StandardCoreAPI());
      }

      this.theStream = new Stream(new DesktopStreamAPI());
   }

   public PixelFormat getPixelFormat() {
      return PixelFormat.TTV_PF_RGBA;
   }

   public boolean initializeCore() {
      if (this.initialized) {
         return false;
      } else {
         this.theStream.setStreamCallbacks(this.streamCallback);
         ErrorCode var1 = this.streamCore.initialize(this.clientId, System.getProperty("java.library.path"));
         if (!this.checkErrorCode(var1)) {
            this.theStream.setStreamCallbacks((IStreamCallbacks)null);
            this.errorCode = var1;
            return false;
         } else {
            var1 = this.streamCore.setTraceLevel(MessageLevel.TTV_ML_ERROR);
            if (!this.checkErrorCode(var1)) {
               this.theStream.setStreamCallbacks((IStreamCallbacks)null);
               this.streamCore.shutdown();
               this.errorCode = var1;
               return false;
            } else if (ErrorCode.succeeded(var1)) {
               this.initialized = true;
               this.setBroadcastState(BroadcastController$BroadcastState.Initialized);
               return true;
            } else {
               this.errorCode = var1;
               this.streamCore.shutdown();
               return false;
            }
         }
      }
   }

   public boolean shutdownCore() {
      if (!this.initialized) {
         return true;
      } else if (this.isIngestTesting()) {
         return false;
      } else {
         this.shuttingDown = true;
         this.logout();
         this.theStream.setStreamCallbacks((IStreamCallbacks)null);
         this.theStream.setStatCallbacks((IStatCallbacks)null);
         ErrorCode var1 = this.streamCore.shutdown();
         this.checkErrorCode(var1);
         this.initialized = false;
         this.shuttingDown = false;
         this.setBroadcastState(BroadcastController$BroadcastState.Uninitialized);
         return true;
      }
   }

   public void statCallback() {
      if (this.broadcastState != BroadcastController$BroadcastState.Uninitialized) {
         if (this.ingestServTester != null) {
            this.ingestServTester.cancel();
         }

         for(; this.ingestServTester != null; this.update()) {
            try {
               Thread.sleep(200L);
            } catch (Exception var3) {
               this.logError(var3.toString());
            }
         }

         this.shutdownCore();
      }

   }

   public boolean setAuthToken(String var1, AuthToken var2) {
      if (this.isIngestTesting()) {
         return false;
      } else {
         this.logout();
         if (var1 != null && !var1.isEmpty()) {
            if (var2 != null && var2.data != null && !var2.data.isEmpty()) {
               this.a = var1;
               this.authenticationToken = var2;
               if (this.isInitialized()) {
                  this.setBroadcastState(BroadcastController$BroadcastState.Authenticated);
               }

               return true;
            } else {
               this.logError("Auth token must be valid");
               return false;
            }
         } else {
            this.logError("Username must be valid");
            return false;
         }
      }
   }

   public boolean logout() {
      if (this.isIngestTesting()) {
         return false;
      } else {
         if (this.isBroadcasting()) {
            this.theStream.stop(false);
         }

         this.a = "";
         this.authenticationToken = new AuthToken();
         if (!this.loggedIn) {
            return false;
         } else {
            this.loggedIn = false;
            if (!this.shuttingDown) {
               try {
                  if (this.broadcastListener != null) {
                     this.broadcastListener.onLoggedOut();
                  }
               } catch (Exception var2) {
                  this.logError(var2.toString());
               }
            }

            this.setBroadcastState(BroadcastController$BroadcastState.Initialized);
            return true;
         }
      }
   }

   public boolean setStreamInfo(String var1, String var2, String var3) {
      if (!this.loggedIn) {
         return false;
      } else {
         if (var1 == null || var1.equals("")) {
            var1 = this.a;
         }

         if (var2 == null) {
            var2 = "";
         }

         if (var3 == null) {
            var3 = "";
         }

         StreamInfoForSetting var4 = new StreamInfoForSetting();
         var4.streamTitle = var3;
         var4.gameName = var2;
         ErrorCode var5 = this.theStream.setStreamInfo(this.authenticationToken, var1, var4);
         this.checkErrorCode(var5);
         return ErrorCode.succeeded(var5);
      }
   }

   public boolean requestCommercial() {
      if (!this.isBroadcasting()) {
         return false;
      } else {
         ErrorCode var1 = this.theStream.runCommercial(this.authenticationToken);
         this.checkErrorCode(var1);
         return ErrorCode.succeeded(var1);
      }
   }

   public VideoParams createVideoParams(int var1, int var2, float var3, float var4) {
      int[] var5 = this.theStream.getMaxResolution(var1, var2, var3, var4);
      VideoParams var6 = new VideoParams();
      var6.maxKbps = var1;
      var6.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
      var6.pixelFormat = this.getPixelFormat();
      var6.targetFps = var2;
      var6.outputWidth = var5[0];
      var6.outputHeight = var5[1];
      var6.disableAdaptiveBitrate = false;
      var6.verticalFlip = false;
      return var6;
   }

   public boolean startBroadcasting(VideoParams var1) {
      if (var1 != null && this.isReadyToBroadcast()) {
         this.videoParamaters = var1.clone();
         this.audioParamaters = new AudioParams();
         this.audioParamaters.audioEnabled = this.y && this.canCaptureAudio();
         this.audioParamaters.enableMicCapture = this.audioParamaters.audioEnabled;
         this.audioParamaters.enablePlaybackCapture = this.audioParamaters.audioEnabled;
         this.audioParamaters.enablePassthroughAudio = false;
         if (!this.allocateFrameBuffers()) {
            this.videoParamaters = null;
            this.audioParamaters = null;
            return false;
         } else {
            ErrorCode var2 = this.theStream.start(var1, this.audioParamaters, this.ingestServ, StartFlags.None, true);
            if (ErrorCode.failed(var2)) {
               this.freeFrameBuffers();
               String var3 = ErrorCode.getString(var2);
               this.logError(String.format("Error while starting to broadcast: %s", var3));
               this.videoParamaters = null;
               this.audioParamaters = null;
               return false;
            } else {
               this.setBroadcastState(BroadcastController$BroadcastState.Starting);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public boolean stopBroadcasting() {
      if (!this.isBroadcasting()) {
         return false;
      } else {
         ErrorCode var1 = this.theStream.stop(true);
         if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.logError(String.format("Error while stopping the broadcast: %s", var2));
            return false;
         } else {
            this.setBroadcastState(BroadcastController$BroadcastState.Stopping);
            return ErrorCode.succeeded(var1);
         }
      }
   }

   public boolean pauseBroadcast() {
      if (!this.isBroadcasting()) {
         return false;
      } else {
         ErrorCode var2 = this.theStream.pauseVideo();
         if (ErrorCode.failed(var2)) {
            this.stopBroadcasting();
            String var3 = ErrorCode.getString(var2);
            this.logError(String.format("Error pausing stream: %s\n", var3));
         } else {
            this.setBroadcastState(BroadcastController$BroadcastState.Paused);
         }

         return ErrorCode.succeeded(var2);
      }
   }

   public boolean resumeBroadcast() {
      if (!this.isPaused()) {
         return false;
      } else {
         this.setBroadcastState(BroadcastController$BroadcastState.Broadcasting);
         return true;
      }
   }

   public boolean sendActionMetadata(String var1, long var2, String var4, String var5) {
      ErrorCode var6 = this.theStream.sendActionMetaData(this.authenticationToken, var1, var2, var4, var5);
      if (ErrorCode.failed(var6)) {
         String var7 = ErrorCode.getString(var6);
         this.logError(String.format("Error while sending meta data: %s\n", var7));
         return false;
      } else {
         return true;
      }
   }

   public long sendStartSpanMetadata(String var1, long var2, String var4, String var5) {
      long var6 = this.theStream.sendStartSpanMetaData(this.authenticationToken, var1, var2, var4, var5);
      if (var6 == -1L) {
         this.logError(String.format("Error in SendStartSpanMetaData\n"));
      }

      return var6;
   }

   public boolean sendEndSpanMetadata(String var1, long var2, long var4, String var6, String var7) {
      if (var4 == -1L) {
         this.logError(String.format("Invalid sequence id: %d\n", var4));
         return false;
      } else {
         ErrorCode var8 = this.theStream.sendEndSpanMetaData(this.authenticationToken, var1, var2, var4, var6, var7);
         if (ErrorCode.failed(var8)) {
            String var9 = ErrorCode.getString(var8);
            this.logError(String.format("Error in SendStopSpanMetaData: %s\n", var9));
            return false;
         } else {
            return true;
         }
      }
   }

   public void setBroadcastState(BroadcastController$BroadcastState var1) {
      if (var1 != this.broadcastState) {
         this.broadcastState = var1;

         try {
            if (this.broadcastListener != null) {
               this.broadcastListener.onBroadcastStateChanged(var1);
            }
         } catch (Exception var3) {
            this.logError(var3.toString());
         }
      }

   }

   public void update() {
      if (this.theStream != null && this.initialized) {
         ErrorCode var2 = this.theStream.pollTasks();
         this.checkErrorCode(var2);
         if (this.isIngestTesting()) {
            this.ingestServTester.update();
            if (this.ingestServTester.isFinished()) {
               this.ingestServTester = null;
               this.setBroadcastState(BroadcastController$BroadcastState.ReadyToBroadcast);
            }
         }

         switch (this.broadcastState.ordinal()) {
            case 0:
            case 1:
            case 2:
            case 4:
            case 6:
            case 8:
            case 9:
            case 11:
            case 13:
            default:
               break;
            case 3:
               this.setBroadcastState(BroadcastController$BroadcastState.LoggingIn);
               var2 = this.theStream.login(this.authenticationToken);
               if (ErrorCode.failed(var2)) {
                  String var10 = ErrorCode.getString(var2);
                  this.logError(String.format("Error in TTV_Login: %s\n", var10));
               }
               break;
            case 5:
               this.setBroadcastState(BroadcastController$BroadcastState.FindingIngestServer);
               var2 = this.theStream.getIngestServers(this.authenticationToken);
               if (ErrorCode.failed(var2)) {
                  this.setBroadcastState(BroadcastController$BroadcastState.LoggedIn);
                  String var9 = ErrorCode.getString(var2);
                  this.logError(String.format("Error in TTV_GetIngestServers: %s\n", var9));
               }
               break;
            case 7:
               this.setBroadcastState(BroadcastController$BroadcastState.ReadyToBroadcast);
               var2 = this.theStream.getUserInfo(this.authenticationToken);
               if (ErrorCode.failed(var2)) {
                  String var3 = ErrorCode.getString(var2);
                  this.logError(String.format("Error in TTV_GetUserInfo: %s\n", var3));
               }

               this.refreshStreamInfo();
               var2 = this.theStream.getArchivingState(this.authenticationToken);
               if (ErrorCode.failed(var2)) {
                  String var8 = ErrorCode.getString(var2);
                  this.logError(String.format("Error in TTV_GetArchivingState: %s\n", var8));
               }
               break;
            case 10:
            case 12:
               this.refreshStreamInfo();
         }
      }

   }

   public void refreshStreamInfo() {
      long var1 = System.nanoTime();
      long var3 = (var1 - this.lastStreamInfoTime) / 1000000000L;
      if (var3 >= 30L) {
         this.lastStreamInfoTime = var1;
         ErrorCode var5 = this.theStream.getStreamInfo(this.authenticationToken, this.a);
         if (ErrorCode.failed(var5)) {
            String var6 = ErrorCode.getString(var5);
            this.logError(String.format("Error in TTV_GetStreamInfo: %s", var6));
         }
      }

   }

   public IngestServerTester startIngestTest() {
      if (this.isReadyToBroadcast() && this.ingestList != null) {
         if (this.isIngestTesting()) {
            return null;
         } else {
            this.ingestServTester = new IngestServerTester(this.theStream, this.ingestList);
            this.ingestServTester.start();
            this.setBroadcastState(BroadcastController$BroadcastState.IngestTesting);
            return this.ingestServTester;
         }
      } else {
         return null;
      }
   }

   public boolean allocateFrameBuffers() {
      for(int var2 = 0; var2 < 3; ++var2) {
         FrameBuffer var3 = this.theStream.allocateFrameBuffer(this.videoParamaters.outputWidth * this.videoParamaters.outputHeight * 4);
         if (!var3.getIsValid()) {
            this.logError(String.format("Error while allocating frame buffer"));
            return false;
         }

         this.allocatedBuffers.add(var3);
         this.freeBuffers.add(var3);
      }

      return true;
   }

   public void freeFrameBuffers() {
      for(int var2 = 0; var2 < this.allocatedBuffers.size(); ++var2) {
         FrameBuffer var3 = (FrameBuffer)this.allocatedBuffers.get(var2);
         var3.free();
      }

      this.freeBuffers.clear();
      this.allocatedBuffers.clear();
   }

   public FrameBuffer acquireFrameBuffer() {
      if (this.freeBuffers.size() == 0) {
         this.logError(String.format("Out of free buffers, this should never happen"));
         return null;
      } else {
         FrameBuffer var1 = (FrameBuffer)this.freeBuffers.get(this.freeBuffers.size() - 1);
         this.freeBuffers.remove(this.freeBuffers.size() - 1);
         return var1;
      }
   }

   public void captureFramebuffer(FrameBuffer var1) {
      try {
         this.theStream.captureFrameBuffer_ReadPixels(var1);
      } catch (Throwable var5) {
         CrashReport var3 = CrashReport.makeCrashReport(var5, "Trying to submit a frame to Twitch");
         CrashReportCategory var4 = var3.makeCategory("Broadcast State");
         var4.addCrashSection("Last reported errors", Arrays.toString(ERROR_LOG.Q()));
         var4.addCrashSection("Buffer", var1);
         var4.addCrashSection("Free buffer count", this.freeBuffers.size());
         var4.addCrashSection("Capture buffer count", this.allocatedBuffers.size());
         throw new ReportedException(var3);
      }
   }

   public ErrorCode submitStreamFrame(FrameBuffer var1) {
      if (this.isPaused()) {
         this.resumeBroadcast();
      } else if (!this.isBroadcasting()) {
         return ErrorCode.TTV_EC_STREAM_NOT_STARTED;
      }

      ErrorCode var3 = this.theStream.submitVideoFrame(var1);
      if (var3 != ErrorCode.TTV_EC_SUCCESS) {
         String var4 = ErrorCode.getString(var3);
         if (ErrorCode.succeeded(var3)) {
            this.logWarning(String.format("Warning in SubmitTexturePointer: %s\n", var4));
         } else {
            this.logError(String.format("Error in SubmitTexturePointer: %s\n", var4));
            this.stopBroadcasting();
         }

         if (this.broadcastListener != null) {
            this.broadcastListener.onSubmitFrameError(var3);
         }
      }

      return var3;
   }

   public boolean checkErrorCode(ErrorCode var1) {
      if (ErrorCode.failed(var1)) {
         this.logError(ErrorCode.getString(var1));
         return false;
      } else {
         return true;
      }
   }

   public void logError(String var1) {
      this.lastError = var1;
      ERROR_LOG.s("<Error> " + var1);
      logger.error(TwitchStream.STREAM_MARKER, "[Broadcast controller] {}", new Object[]{var1});
   }

   public void logWarning(String var1) {
      ERROR_LOG.s("<Warning> " + var1);
      logger.warn(TwitchStream.STREAM_MARKER, "[Broadcast controller] {}", new Object[]{var1});
   }
}
