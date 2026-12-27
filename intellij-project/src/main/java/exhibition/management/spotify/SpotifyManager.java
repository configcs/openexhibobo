package exhibition.management.spotify;

import client.management.NotificationType;
import client.management.spotify.SpotifyAuthThread;
import client.management.spotify.SpotifyConfig;
import client.management.spotify.SpotifyLocalServer;
import client.management.spotify.SpotifyPlaybackState;
import com.google.gson.Gson;
import com.wrapper.spotify.SpotifyApi;
import com.wrapper.spotify.SpotifyHttpManager;
import com.wrapper.spotify.exceptions.SpotifyWebApiException;
import com.wrapper.spotify.model_objects.credentials.AuthorizationCodeCredentials;
import com.wrapper.spotify.model_objects.miscellaneous.CurrentlyPlaying;
import com.wrapper.spotify.model_objects.miscellaneous.CurrentlyPlayingContext;
import com.wrapper.spotify.model_objects.specification.Track;
import com.wrapper.spotify.requests.authorization.authorization_code.AuthorizationCodeUriRequest;
import com.wrapper.spotify.requests.data.player.GetInformationAboutUsersCurrentPlaybackRequest;
import com.wrapper.spotify.requests.data.player.GetUsersCurrentlyPlayingTrackRequest;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.other.Spotify;
import exhibition.util.Timer;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import org.apache.hc.core5.http.ParseException;

public class SpotifyManager {
   public static final Gson GSON = new Gson();
   public static final String AUTH_SCOPES = "user-read-playback-state user-read-currently-playing user-read-recently-played user-read-playback-position user-modify-playback-state";
   public final URI uri = SpotifyHttpManager.makeUri("http://127.0.0.1:8888/callback");
   public boolean authorized;
   public SpotifyApi spotifyApi;
   public AuthorizationCodeUriRequest authorizationCodeUriRequest;
   public Timer timer = new Timer();
   boolean pollingActive = false;
   public CurrentlyPlayingContext currentlyPlayingContext = null;
   public GetInformationAboutUsersCurrentPlaybackRequest getInformationAboutUsersCurrentPlayb = null;
   public GetUsersCurrentlyPlayingTrackRequest getUsersCurrentlyPlayingTrackRequest = null;
   public boolean playing = false;
   public long tokenExpiryTime = 0L;
   public int volume = 100;
   public String repeatState = "off";
   public boolean reauthenticating;
   public boolean forbiddenNotified;
   public boolean usingFallbackEndpoint;
   public boolean tokenRefreshFailed;
   public long playbackTimestamp;
   public long latencyCompensation;
   public long adjustedProgress;

   public SpotifyManager() {
      System.out.println("Initializing Spotify runtime!");
      this.initSpotifyApi();
   }

   public void initSpotifyApi() {
      this.spotifyApi = (new SpotifyApi.Builder()).setClientId(SpotifyConfig.clientId).setClientSecret(SpotifyConfig.clientSecret).setRedirectUri(this.uri).build();
      this.authorizationCodeUriRequest = this.spotifyApi.authorizationCodeUri().scope("user-read-playback-state user-read-currently-playing user-read-recently-played user-read-playback-position user-modify-playback-state").show_dialog(true).build();
   }

   public void startAuthThread() {
      if (Spotify.isSpotifySelected()) {
         (new SpotifyAuthThread(this, "Spotify Auth Thread")).start();
      }
   }

   public void startPollingThread() {
      if (Spotify.isSpotifySelected()) {
         if (this.isAuthorized() && !this.pollingActive && Spotify.spotifyController != null) {
            try {
               this.pollingActive = true;
               (new Thread(this::lambda$onEvent$0)).start();
            } catch (Exception var2) {
               var2.printStackTrace();
            }
         }

      }
   }

   public void openAuthorizationPage() {
      if (Spotify.isSpotifySelected()) {
         URI var1 = this.authorizationCodeUriRequest.execute();

         try {
            SpotifyLocalServer.performRequest();
            SpotifyLocalServer.startListening();
            Desktop.getDesktop().browse(var1);
         } catch (IOException var3) {
            var3.printStackTrace();
            System.out.println("Spotify Error opening auth url.");
         }

      }
   }

   public boolean completeAuthorization() {
      if (SpotifyLocalServer.authCode != null && !SpotifyLocalServer.authCode.equals("")) {
         try {
            AuthorizationCodeCredentials var1 = this.spotifyApi.authorizationCode(SpotifyLocalServer.authCode).build().execute();
            this.spotifyApi.setAccessToken(var1.getAccessToken());
            this.spotifyApi.setRefreshToken(var1.getRefreshToken());
            NotificationManager.getInstance().postTyped("Spotify Linked", "Token expires in " + var1.getExpiresIn() + "s!", NotificationType.notificationType_5);
            this.tokenExpiryTime = System.currentTimeMillis() + (long)var1.getExpiresIn() * 1000L;
            this.reauthenticating = false;
            this.forbiddenNotified = false;
            SpotifyLocalServer.authCode = null;
            return true;
         } catch (SpotifyWebApiException | ParseException | IOException var2) {
            System.out.println("Spotify Error: " + ((Exception)var2).getMessage());
            return false;
         }
      } else {
         return false;
      }
   }

   public void pollPlaybackState() {
      if (this.reauthenticating) {
         if (!Spotify.isSpotifySelected()) {
            this.reauthenticating = false;
         } else {
            try {
               Thread.sleep(10000L);
               if (!Spotify.isSpotifySelected() || Spotify.spotifyController == null) {
                  this.reauthenticating = false;
                  return;
               }

               this.setAuthorized(false);
               this.currentlyPlayingContext = null;
               this.getInformationAboutUsersCurrentPlayb = null;
               this.getUsersCurrentlyPlayingTrackRequest = null;
               this.usingFallbackEndpoint = false;
               this.forbiddenNotified = false;
               if (SpotifyLocalServer.authCode != null) {
                  SpotifyLocalServer.authCode = null;
               }

               this.openAuthorizationPage();
               int var13 = 0;

               while(!this.completeAuthorization() && Spotify.isSpotifySelected() && Client.getModuleManager().isClass(Spotify.class)) {
                  this.tokenRefreshFailed = false;

                  try {
                     Thread.sleep(1000L);
                  } catch (Exception var8) {
                  }

                  if (Spotify.spotifyController == null) {
                     break;
                  }

                  ++var13;
                  if (var13 > 3) {
                     break;
                  }
               }

               if (var13 <= 3) {
                  this.setAuthorized(true);
                  this.reauthenticating = false;
               } else {
                  NotificationManager.getInstance().postNotification("Spotify Error", "Could not authenticate, toggle MediaPlayer to try again!", 5000L, NotificationType.notificationType_5);
               }
            } catch (Exception var10) {
               var10.printStackTrace();
            }

         }
      } else {
         try {
            if (System.currentTimeMillis() >= this.tokenExpiryTime && !this.tokenRefreshFailed) {
               try {
                  AuthorizationCodeCredentials var2 = this.spotifyApi.authorizationCodeRefresh().build().execute();
                  this.spotifyApi.setAccessToken(var2.getAccessToken());
                  this.spotifyApi.setRefreshToken(var2.getRefreshToken());
                  this.tokenExpiryTime = System.currentTimeMillis() + (long)var2.getExpiresIn() * 1000L;
                  NotificationManager.getInstance().postNotification("Token Refresh", "New token expires in " + var2.getExpiresIn() + "s!", 2500L, NotificationType.notificationType_5);
                  this.getInformationAboutUsersCurrentPlayb = null;
                  this.getUsersCurrentlyPlayingTrackRequest = null;
                  this.forbiddenNotified = false;
               } catch (SpotifyWebApiException | ParseException | IOException var9) {
                  ((Exception)var9).printStackTrace();
                  System.out.println("Spotify Refresh Error: " + ((Exception)var9).getMessage());
                  this.tokenRefreshFailed = true;
               }
            }

            CurrentlyPlayingContext var12 = this.currentlyPlayingContext;
            long var14 = System.currentTimeMillis();
            this.currentlyPlayingContext = this.getCurrentlyPlayingContext_2();
            if (this.currentlyPlayingContext != null) {
               if (this.currentlyPlayingContext.getDevice() != null) {
                  int var5 = this.currentlyPlayingContext.getDevice().getVolume_percent();
                  if (this.volume != var5) {
                     this.volume = var5;
                  }
               }

               this.repeatState = this.currentlyPlayingContext.getRepeat_state() != null ? this.currentlyPlayingContext.getRepeat_state() : "off";
               this.playing = this.currentlyPlayingContext.getIs_playing() != null && this.currentlyPlayingContext.getIs_playing();
               if (this.playbackTimestamp != this.currentlyPlayingContext.getTimestamp() && Math.abs(this.currentlyPlayingContext.getTimestamp() - this.playbackTimestamp) > 150L) {
                  this.playbackTimestamp = this.currentlyPlayingContext.getTimestamp();
                  this.latencyCompensation = 1500L + (System.currentTimeMillis() - var14);
                  this.adjustedProgress = (long)this.currentlyPlayingContext.getProgress_ms();
                  long var15 = this.adjustedProgress + (System.currentTimeMillis() - this.playbackTimestamp) - this.latencyCompensation;
                  this.adjustedProgress += this.adjustedProgress - var15;
               } else if (this.currentlyPlayingContext.getTimestamp() != this.playbackTimestamp) {
                  this.playbackTimestamp += this.currentlyPlayingContext.getTimestamp() - this.playbackTimestamp;
               }

               if (this.currentlyPlayingContext.getItem() instanceof Track && (var12 == null || var12.getItem() instanceof Track) && (var12 == null || !((Track)this.currentlyPlayingContext.getItem()).getUri().equals(((Track)var12.getItem()).getUri()))) {
                  Track var16 = (Track)this.currentlyPlayingContext.getItem();
                  String var6 = "";
                  if (var16.getArtists() != null) {
                     var6 = " by " + var16.getArtists()[0].getName();
                  }

                  String var7 = var16.getName();
                  if (var7.contains(" (")) {
                     var7 = var7.split(" \\(")[0];
                  }

                  if (var7.contains(" -")) {
                     var7 = var7.split(" -")[0];
                  }

                  NotificationManager.getInstance().postNotification("Now Playing", var7 + var6, 1250L, NotificationType.notificationType_5);
               }
            }
         } catch (SpotifyWebApiException | ParseException | IOException var11) {
            System.out.println("Info Error: " + ((Exception)var11).getMessage());
            String var3 = ((Exception)var11).getMessage() != null ? ((Exception)var11).getMessage().toLowerCase() : "";
            if (var3.contains("forbidden")) {
               this.handleForbidden();
            } else if (var3.contains("expired")) {
               NotificationManager.getInstance().postNotification("Token Expired", "Re-authenticating in 10 seconds!", 10000L, NotificationType.notificationType_5);
               this.reauthenticating = true;
            }
         }

      }
   }

   public CurrentlyPlayingContext getCurrentlyPlayingContext_2() throws IOException, SpotifyWebApiException, ParseException {
      if (!this.usingFallbackEndpoint) {
         try {
            if (this.getInformationAboutUsersCurrentPlayb == null) {
               this.getInformationAboutUsersCurrentPlayb = this.spotifyApi.getInformationAboutUsersCurrentPlayback().build();
            }

            return this.getInformationAboutUsersCurrentPlayb.execute();
         } catch (SpotifyWebApiException var2) {
            if (this.isSpotifyWebApiException(var2)) {
               this.usingFallbackEndpoint = true;
               this.getInformationAboutUsersCurrentPlayb = null;
               return this.getCurrentlyPlayingContext_3();
            } else {
               throw var2;
            }
         }
      } else {
         return this.getCurrentlyPlayingContext_3();
      }
   }

   public CurrentlyPlayingContext getCurrentlyPlayingContext_3() throws IOException, SpotifyWebApiException, ParseException {
      if (this.getUsersCurrentlyPlayingTrackRequest == null) {
         this.getUsersCurrentlyPlayingTrackRequest = this.spotifyApi.getUsersCurrentlyPlayingTrack().build();
      }

      CurrentlyPlaying var1 = this.getUsersCurrentlyPlayingTrackRequest.execute();
      return var1 == null ? null : this.getCurrentlyPlayingContextForCurrentlyPlaying(var1);
   }

   public CurrentlyPlayingContext getCurrentlyPlayingContextForCurrentlyPlaying(CurrentlyPlaying var1) {
      return (new CurrentlyPlayingContext.Builder()).setContext(var1.getContext()).setTimestamp(var1.getTimestamp()).setProgress_ms(var1.getProgress_ms()).setIs_playing(var1.getIs_playing()).setItem(var1.getItem()).setCurrentlyPlayingType(var1.getCurrentlyPlayingType()).setActions(var1.getActions()).build();
   }

   public boolean isSpotifyWebApiException(SpotifyWebApiException var1) {
      String var2 = var1.getMessage();
      return var2 != null && var2.toLowerCase().contains("forbidden");
   }

   public void handleForbidden() {
      if (!this.forbiddenNotified) {
         this.forbiddenNotified = true;
         NotificationManager.getInstance().postNotification("Spotify Forbidden", "Missing permissions or account not allowed. Re-open MediaPlayer to re-authorize, and ensure your Spotify account is added in the Developer Dashboard.", 8000L, NotificationType.notificationType_5);
         this.reauthenticating = true;
      }
   }

   public SpotifyPlaybackState getSpotifyPlaybackState() {
      if (!this.isAuthorized()) {
         return SpotifyPlaybackState.INSTANCE;
      } else {
         CurrentlyPlayingContext var2 = this.currentlyPlayingContext;
         if (var2 == null) {
            return new SpotifyPlaybackState(true, false, "", "", false, 0L, 0L, 1000L, false, "off", this.latencyCompensation, this.adjustedProgress);
         } else {
            Track var3 = var2.getItem() instanceof Track ? (Track)var2.getItem() : null;
            StringBuilder var4 = new StringBuilder();
            if (var3 != null && var3.getArtists() != null) {
               for(int var5 = 0; var5 < var3.getArtists().length; ++var5) {
                  if (var5 > 0) {
                     var4.append(", ");
                  }

                  var4.append(var3.getArtists()[var5].getName());
               }
            }

            return new SpotifyPlaybackState(true, var3 != null, var3 != null ? var3.getName() : null, var4.toString(), var2.getIs_playing() != null && var2.getIs_playing(), var2.getProgress_ms() != null ? (long)var2.getProgress_ms() : 0L, var2.getTimestamp(), var3 != null ? (long)var3.getDurationMs() : 1000L, var2.getShuffle_state() != null && var2.getShuffle_state(), var2.getRepeat_state() != null ? var2.getRepeat_state() : this.repeatState, this.latencyCompensation, this.adjustedProgress);
         }
      }
   }

   public CurrentlyPlayingContext getCurrentlyPlayingContext() {
      return this.currentlyPlayingContext;
   }

   public void resumePlayback() {
      try {
         this.spotifyApi.startResumeUsersPlayback().build().execute();
         NotificationManager.getInstance().postTyped("Status", "Spotify is now playing.", NotificationType.notificationType_5);
      } catch (SpotifyWebApiException | ParseException | IOException var2) {
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var2).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void pausePlayback() {
      try {
         String var1 = this.spotifyApi.pauseUsersPlayback().build().execute();
         NotificationManager.getInstance().postNotification("Status", "Spotify is now paused.", 1250L, NotificationType.notificationType_5);
      } catch (SpotifyWebApiException | ParseException | IOException var2) {
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var2).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void setShuffle(boolean var1) {
      try {
         String var2 = this.spotifyApi.toggleShuffleForUsersPlayback(var1).build().execute();
         NotificationManager.getInstance().postNotification("Status", "Spotify is " + (var1 ? "now" : "no longer") + " shuffled.", 1250L, NotificationType.notificationType_5);
      } catch (SpotifyWebApiException | ParseException | IOException var3) {
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var3).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void skipToNextTrack() {
      try {
         String var1 = this.spotifyApi.skipUsersPlaybackToNextTrack().build().execute();
      } catch (SpotifyWebApiException | ParseException | IOException var2) {
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var2).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void restartOrPreviousTrack() {
      try {
         if (this.currentlyPlayingContext.getProgress_ms() > 2500) {
            String var2 = this.spotifyApi.seekToPositionInCurrentlyPlayingTrack(0).build().execute();
         } else {
            String var4 = this.spotifyApi.skipUsersPlaybackToPreviousTrack().build().execute();
         }
      } catch (SpotifyWebApiException | ParseException | IOException var3) {
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var3).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void cycleRepeatMode() {
      try {
         String var2 = "off";
         switch (this.repeatState) {
            case "context" -> var2 = "track";
            case "off" -> var2 = "context";
         }

         Object var3 = this.spotifyApi.setRepeatModeOnUsersPlayback(var2).build().execute();
         NotificationManager.getInstance().postNotification("Status", "Spotify repeat is " + var2 + ".", 1250L, NotificationType.notificationType_5);
      } catch (SpotifyWebApiException | ParseException | IOException var5) {
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var5).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void togglePlayPause() {
      if (this.playing) {
         this.pausePlayback();
         this.playing = false;
      } else {
         this.resumePlayback();
         this.playing = true;
      }

   }

   public void setAuthorized(boolean var1) {
      this.authorized = var1;
   }

   public boolean isAuthorized() {
      return this.authorized;
   }

   public int getVolume() {
      return this.volume;
   }

   public long getTime_3() {
      return this.latencyCompensation;
   }

   public long getTime_4() {
      return this.adjustedProgress;
   }

   public void setVolume(int var1) {
      try {
         this.volume = var1;
         this.spotifyApi.setVolumeForUsersPlayback(var1).build().execute();
      } catch (SpotifyWebApiException | ParseException | IOException var3) {
         ((Exception)var3).printStackTrace();
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var3).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void seekToPosition(long var1) {
      try {
         this.spotifyApi.seekToPositionInCurrentlyPlayingTrack(Math.max(0, (int)var1)).build().execute();
      } catch (SpotifyWebApiException | ParseException | IOException var4) {
         ((Exception)var4).printStackTrace();
         NotificationManager.getInstance().postTyped("Spotify Error", ((Exception)var4).getMessage(), NotificationType.notificationType_5);
      }

   }

   public void cleanup() {
      System.out.println("Cleaning up Spotify Manager...");
      this.setAuthorized(false);
      this.reauthenticating = false;
      SpotifyLocalServer.performRequest_2();
      if (this.spotifyApi != null) {
         this.spotifyApi.setAccessToken((String)null);
         this.spotifyApi.setRefreshToken((String)null);
      }

      this.pollingActive = false;
      this.currentlyPlayingContext = null;
      this.getInformationAboutUsersCurrentPlayb = null;
      this.getUsersCurrentlyPlayingTrackRequest = null;
      this.playing = false;
      this.usingFallbackEndpoint = false;
      this.forbiddenNotified = false;
      this.volume = 50;
      System.out.println("Spotify Manager cleanup completed");
   }

   public void lambda$onEvent$0() {
      while(this.isAuthorized() && Spotify.isSpotifySelected() && Client.getModuleManager().isClass(Spotify.class) && Spotify.spotifyController != null) {
         synchronized(SpotifyManager.class) {
            this.pollPlaybackState();
         }

         try {
            Thread.sleep(450L);
         } catch (InterruptedException var4) {
            var4.printStackTrace();
         }
      }

      this.setAuthorized(false);
      this.pollingActive = false;
   }
}
