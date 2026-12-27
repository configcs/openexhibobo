package client.minecraft;

import client.minecraft.optifine.PlayerConfigCallback;
import client.network.HttpRequestUtil;
import net.minecraft.client.Minecraft;

public class DownloadThread extends Thread {
   public String url = null;
   public PlayerConfigCallback playerConfigCallback = null;

   public DownloadThread(String var1, PlayerConfigCallback var2) {
      this.url = var1;
      this.playerConfigCallback = var2;
   }

   public void run() {
      try {
         byte[] var1 = HttpRequestUtil.computeByteValArray(this.url, Minecraft.getMinecraft().getProxy());
         this.playerConfigCallback.onPlayerConfigDownloaded(this.url, var1, (Throwable)null);
      } catch (Exception var2) {
         this.playerConfigCallback.onPlayerConfigDownloaded(this.url, (byte[])null, var2);
      }

   }

   public String getText() {
      return this.url;
   }

   public PlayerConfigCallback getPlayerConfigCallback() {
      return this.playerConfigCallback;
   }
}
