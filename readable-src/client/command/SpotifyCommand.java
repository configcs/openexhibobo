package client.command;

import client.management.spotify.SpotifyConfig;
import client.util.ChatUtil;

public class SpotifyCommand extends Command {
   public SpotifyCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "spotify secret <secret_id> | spotify client <client_id> | spotify status | spotify reset";
   }

   public void execute(String[] var1) {
      if (var1 != null && var1.length != 0) {
         switch (var1[0].toLowerCase()) {
            case "secret":
            case "sec":
               if (var1.length < 2) {
                  ChatUtil.sendClientMessage("Usage: spotify secret <client_secret>");
                  return;
               }

               this.setClientSecret(var1[1]);
               break;
            case "client":
               if (var1.length < 2) {
                  ChatUtil.sendClientMessage("Usage: spotify client <client_id>");
                  return;
               }

               this.setClientId(var1[1]);
               break;
            case "status":
               this.showStatus();
               break;
            case "reset":
               this.resetConfig();
               break;
            default:
               this.showUsage();
         }

      } else {
         this.showUsage();
      }
   }

   public void setClientSecret(String var1) {
      SpotifyConfig.clientSecret = var1;
      ChatUtil.sendClientMessage("Spotify Client Secret set: " + this.maskSecret(var1));
      client.management.SpotifyConfig.save();
      ChatUtil.sendClientMessage("Spotify configuration saved to file!");
      if (SpotifyConfig.clientId.isEmpty()) {
         ChatUtil.sendClientMessage("Set Client ID to complete configuration.");
      } else {
         ChatUtil.sendClientMessage("Spotify configuration is now complete!");
      }

   }

   public void setClientId(String var1) {
      SpotifyConfig.clientId = var1;
      ChatUtil.sendClientMessage("Spotify Client ID set: " + this.maskSecret(var1));
      client.management.SpotifyConfig.save();
      ChatUtil.sendClientMessage("Spotify configuration saved to file!");
      if (SpotifyConfig.clientSecret.isEmpty()) {
         ChatUtil.sendClientMessage("Set Client Secret to complete configuration.");
      } else {
         ChatUtil.sendClientMessage("Spotify configuration is now complete!");
      }

   }

   public void showStatus() {
      ChatUtil.sendClientMessage("=== Spotify Configuration Status ===");
      ChatUtil.sendClientMessage("Config file exists: " + (client.management.SpotifyConfig.configFileExists() ? "Yes" : "No"));
      ChatUtil.sendClientMessage("Config file path: " + client.management.SpotifyConfig.getConfigPath());
      ChatUtil.sendClientMessage("Client ID: " + (SpotifyConfig.clientId.isEmpty() ? "Not set" : this.maskSecret(SpotifyConfig.clientId)));
      ChatUtil.sendClientMessage("Client Secret: " + (SpotifyConfig.clientSecret.isEmpty() ? "Not set" : this.maskSecret(SpotifyConfig.clientSecret)));
      ChatUtil.sendClientMessage("Configuration valid: " + (client.management.SpotifyConfig.isConfigured() ? "Yes" : "No"));
   }

   public void resetConfig() {
      SpotifyConfig.clientId = "";
      SpotifyConfig.clientSecret = "";
      if (client.management.SpotifyConfig.deleteConfig()) {
         ChatUtil.sendClientMessage("Spotify configuration reset and file deleted.");
      } else {
         ChatUtil.sendClientMessage("Spotify configuration reset (no file to delete).");
      }

   }

   public String maskSecret(String var1) {
      if (var1 != null && var1.length() > 8) {
         String var10000 = var1.substring(0, 4);
         return var10000 + "****" + var1.substring(var1.length() - 4);
      } else {
         return "****";
      }
   }
}
