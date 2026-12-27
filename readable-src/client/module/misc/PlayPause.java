package client.module.misc;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;
import exhibition.module.impl.other.Spotify;

public class PlayPause extends Module {
   public PlayPause(ModuleInfo var1) {
      super(var1);
   }

   public void onEvent(Event var1) {
   }

   public void onEnable() {
      if (Spotify.spotifyController != null && Spotify.spotifyController.isAuthenticated()) {
         Spotify.spotifyController.togglePlayPause();
      }

      this.toggle();
   }
}
