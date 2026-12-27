package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.List;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.VideoParams;

public class IngestServerTester {
   public IngestServerTester$IngestTestListener g = null;
   public Stream stream = null;
   public IngestList ingestList = null;
   public IngestServerTester$IngestTestState testState;
   public long testDurationMillis;
   public long stopTimeoutMillis;
   public long bytesSent;
   public RTMPState rtmpState;
   public VideoParams r;
   public AudioParams audioParameters;
   public long testStartTime;
   public List frameBuffers;
   public boolean isServerTestActive;
   public IStreamCallbacks x;
   public IStatCallbacks previousStatCallbacks;
   public IngestServer currentServer;
   public boolean isCancelled;
   public boolean skipCurrentServer;
   public int currentServerIndex;
   public int frameBufferIndex;
   public long lastBytesSent;
   public float totalProgress;
   public float currentProgress;
   public boolean isStreamStarted;
   public boolean isStartingStream;
   public boolean isStoppingStream;
   public IStreamCallbacks testStreamCallbacks;
   public IStatCallbacks testStatCallbacks;
   public static String[] stringValArray = new String[]{null, null, null, null};
   public static final String a = "Stop failed: ";

   public void setIngestTestListener(IngestServerTester$IngestTestListener var1) {
      this.g = var1;
   }

   public IngestServer getCurrentServer() {
      return this.currentServer;
   }

   public int getCurrentServerIndex() {
      return this.currentServerIndex;
   }

   public boolean isFinished() {
      return this.testState == IngestServerTester$IngestTestState.Finished || this.testState == IngestServerTester$IngestTestState.Cancelled || this.testState == IngestServerTester$IngestTestState.Failed;
   }

   public float getCurrentProgress() {
      return this.currentProgress;
   }

   public IngestServerTester(Stream var1, IngestList var2) {
      this.testState = IngestServerTester$IngestTestState.Uninitalized;
      this.testDurationMillis = 8000L;
      this.stopTimeoutMillis = 2000L;
      this.bytesSent = 0L;
      this.rtmpState = RTMPState.Invalid;
      this.r = null;
      this.audioParameters = null;
      this.testStartTime = 0L;
      this.frameBuffers = null;
      this.isServerTestActive = false;
      this.x = null;
      this.previousStatCallbacks = null;
      this.currentServer = null;
      this.isCancelled = false;
      this.skipCurrentServer = false;
      this.currentServerIndex = -1;
      this.frameBufferIndex = 0;
      this.lastBytesSent = 0L;
      this.totalProgress = 0.0F;
      this.currentProgress = 0.0F;
      this.isStreamStarted = false;
      this.isStartingStream = false;
      this.isStoppingStream = false;
      this.testStreamCallbacks = new IngestServerTester$1(this);
      this.testStatCallbacks = new IngestServerTester$2(this);
      this.stream = var1;
      this.ingestList = var2;
   }

   public void start() {
      if (this.testState == IngestServerTester$IngestTestState.Uninitalized) {
         this.currentServerIndex = 0;
         this.isCancelled = false;
         this.skipCurrentServer = false;
         this.isStreamStarted = false;
         this.isStartingStream = false;
         this.isStoppingStream = false;
         this.previousStatCallbacks = this.stream.getStatCallbacks();
         this.stream.setStatCallbacks(this.testStatCallbacks);
         this.x = this.stream.getStreamCallbacks();
         this.stream.setStreamCallbacks(this.testStreamCallbacks);
         this.r = new VideoParams();
         this.r.targetFps = 60;
         this.r.maxKbps = 3500;
         this.r.outputWidth = 1280;
         this.r.outputHeight = 720;
         this.r.pixelFormat = PixelFormat.TTV_PF_BGRA;
         this.r.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
         this.r.disableAdaptiveBitrate = true;
         this.r.verticalFlip = false;
         this.stream.getDefaultParams(this.r);
         this.audioParameters = new AudioParams();
         this.audioParameters.audioEnabled = false;
         this.audioParameters.enableMicCapture = false;
         this.audioParameters.enablePlaybackCapture = false;
         this.audioParameters.enablePassthroughAudio = false;
         this.frameBuffers = Lists.newArrayList();
         byte var2 = 3;

         for(int var3 = 0; var3 < var2; ++var3) {
            FrameBuffer var4 = this.stream.allocateFrameBuffer(this.r.outputWidth * this.r.outputHeight * 4);
            if (!var4.getIsValid()) {
               this.cleanup();
               this.setTestState(IngestServerTester$IngestTestState.Failed);
               return;
            }

            this.frameBuffers.add(var4);
            this.stream.randomizeFrameBuffer(var4);
         }

         this.setTestState(IngestServerTester$IngestTestState.Starting);
         this.testStartTime = System.currentTimeMillis();
      }

   }

   public void update() {
      if (!this.isFinished() && this.testState != IngestServerTester$IngestTestState.Uninitalized && !this.isStartingStream && !this.isStoppingStream) {
         switch (this.testState.ordinal()) {
            case 1:
            case 4:
               if (this.currentServer == null) {
                  this.testStartTime = 0L;
                  this.skipCurrentServer = false;
                  this.isServerTestActive = true;
                  if (this.testState != IngestServerTester$IngestTestState.Starting) {
                     ++this.currentServerIndex;
                  }

                  if (this.currentServerIndex < this.ingestList.getServers().length) {
                     this.currentServer = this.ingestList.getServers()[this.currentServerIndex];
                     this.startServerTest(this.currentServer);
                  } else {
                     this.setTestState(IngestServerTester$IngestTestState.Finished);
                  }
                  break;
               }

               if (this.skipCurrentServer || !this.isServerTestActive) {
                  this.currentServer.bitrateKbps = 0.0F;
               }

               this.stopServerTest(this.currentServer);
               break;
            case 2:
            case 3:
               this.tickServerTest(this.currentServer);
            case 5:
            default:
               break;
            case 6:
               this.setTestState(IngestServerTester$IngestTestState.Cancelled);
         }

         this.updateProgress();
         if (this.testState == IngestServerTester$IngestTestState.Cancelled || this.testState == IngestServerTester$IngestTestState.Finished) {
            this.cleanup();
         }
      }

   }

   public void cancel() {
      if (!this.isFinished() && !this.isCancelled) {
         this.isCancelled = true;
         if (this.currentServer != null) {
            this.currentServer.bitrateKbps = 0.0F;
         }
      }

   }

   public boolean startServerTest(IngestServer var1) {
      this.isServerTestActive = true;
      this.bytesSent = 0L;
      this.rtmpState = RTMPState.Idle;
      this.currentServer = var1;
      this.isStartingStream = true;
      this.setTestState(IngestServerTester$IngestTestState.ConnectingToServer);
      ErrorCode var2 = this.stream.start(this.r, this.audioParameters, var1, StartFlags.TTV_Start_BandwidthTest, true);
      if (ErrorCode.failed(var2)) {
         this.isStartingStream = false;
         this.isServerTestActive = false;
         this.setTestState(IngestServerTester$IngestTestState.DoneTestingServer);
         return false;
      } else {
         this.lastBytesSent = this.bytesSent;
         var1.bitrateKbps = 0.0F;
         this.frameBufferIndex = 0;
         return true;
      }
   }

   public void stopServerTest(IngestServer var1) {
      if (this.isStartingStream) {
         this.skipCurrentServer = true;
      } else if (this.isStreamStarted) {
         this.isStoppingStream = true;
         ErrorCode var3 = this.stream.stop(true);
         if (ErrorCode.failed(var3)) {
            this.testStreamCallbacks.stopCallback(ErrorCode.TTV_EC_SUCCESS);
            System.out.println("Stop failed: " + var3.toString());
         }

         this.stream.pollStats();
      } else {
         this.testStreamCallbacks.stopCallback(ErrorCode.TTV_EC_SUCCESS);
      }

   }

   public long getElapsedTime() {
      return System.currentTimeMillis() - this.testStartTime;
   }

   public void updateProgress() {
      float var2 = (float)this.getElapsedTime();
      switch (this.testState.ordinal()) {
         case 0:
         case 1:
         case 2:
         case 5:
         case 7:
         case 8:
            this.currentProgress = 0.0F;
            break;
         case 3:
         case 6:
         default:
            this.currentProgress = var2 / (float)this.testDurationMillis;
            break;
         case 4:
            this.currentProgress = 1.0F;
      }

      switch (this.testState.ordinal()) {
         case 5:
         case 7:
         case 8:
            this.totalProgress = 1.0F;
            break;
         case 6:
         default:
            this.totalProgress = (float)this.currentServerIndex / (float)this.ingestList.getServers().length;
            this.totalProgress += this.currentProgress / (float)this.ingestList.getServers().length;
      }

   }

   public boolean tickServerTest(IngestServer var1) {
      if (!this.skipCurrentServer && !this.isCancelled && this.getElapsedTime() < this.testDurationMillis) {
         if (!this.isStartingStream && !this.isStoppingStream) {
            ErrorCode var2 = this.stream.submitVideoFrame((FrameBuffer)this.frameBuffers.get(this.frameBufferIndex));
            if (ErrorCode.failed(var2)) {
               this.isServerTestActive = false;
               this.setTestState(IngestServerTester$IngestTestState.DoneTestingServer);
               return false;
            } else {
               this.frameBufferIndex = (this.frameBufferIndex + 1) % this.frameBuffers.size();
               this.stream.pollStats();
               if (this.rtmpState == RTMPState.SendVideo) {
                  this.setTestState(IngestServerTester$IngestTestState.TestingServer);
                  long var3 = this.getElapsedTime();
                  if (var3 > 0L && this.bytesSent > this.lastBytesSent) {
                     var1.bitrateKbps = (float)(this.bytesSent * 8L) / (float)this.getElapsedTime();
                     this.lastBytesSent = this.bytesSent;
                  }
               }

               return true;
            }
         } else {
            return true;
         }
      } else {
         this.setTestState(IngestServerTester$IngestTestState.DoneTestingServer);
         return true;
      }
   }

   public void cleanup() {
      this.currentServer = null;
      if (this.frameBuffers != null) {
         for(int var2 = 0; var2 < this.frameBuffers.size(); ++var2) {
            ((FrameBuffer)this.frameBuffers.get(var2)).free();
         }

         this.frameBuffers = null;
      }

      if (this.stream.getStatCallbacks() == this.testStatCallbacks) {
         this.stream.setStatCallbacks(this.previousStatCallbacks);
         this.previousStatCallbacks = null;
      }

      if (this.stream.getStreamCallbacks() == this.testStreamCallbacks) {
         this.stream.setStreamCallbacks(this.x);
         this.x = null;
      }

   }

   public void setTestState(IngestServerTester$IngestTestState var1) {
      if (var1 != this.testState) {
         this.testState = var1;
         if (this.g != null) {
            this.g.onIngestTestStateChanged(this, var1);
         }
      }

   }
}
