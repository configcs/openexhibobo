package client.management.spotify;

import client.management.NotificationType;
import exhibition.management.notifications.NotificationManager;
import exhibition.management.spotify.SpotifyManager;
import exhibition.module.impl.other.Spotify;

public class SpotifyAuthThread extends Thread {
   final SpotifyManager spotifyManager;

   public SpotifyAuthThread(SpotifyManager var1, String var2) {
      super(var2);
      this.spotifyManager = var1;
   }

   public void run() {
      if (Spotify.isSpotifySelected() && Spotify.spotifyController != null) {
         NotificationManager.getInstance().postNotification("Spotify Enabled", "Opening Spotify Auth page in {s}s!", 5000L, NotificationType.notificationType_5);

         try {
            Thread.sleep(5000L);
         } catch (Exception var4) {
         }

         if (Spotify.isSpotifySelected() && Spotify.spotifyController != null) {
            this.spotifyManager.openAuthorizationPage();
            boolean var2 = false;

            while(!var2 && Spotify.spotifyController != null && Spotify.isSpotifySelected()) {
               var2 = this.spotifyManager.completeAuthorization();
               if (!var2) {
                  try {
                     Thread.sleep(1000L);
                  } catch (InterruptedException var5) {
                     var5.printStackTrace();
                     break;
                  }
               }

               if (Spotify.spotifyController == null || !Spotify.isSpotifySelected()) {
                  break;
               }
            }

            if (var2 && Spotify.isSpotifySelected() && Spotify.spotifyController != null) {
               this.spotifyManager.setAuthorized(true);
            } else if (Spotify.isSpotifySelected() && Spotify.spotifyController != null) {
               NotificationManager.getInstance().postNotification("Spotify Error", "Authentication was not completed.", 5000L, NotificationType.notificationType_5);
            }

         }
      }
   }
}
