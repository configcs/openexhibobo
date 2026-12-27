package net.minecraft.client.renderer;

import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.src.Config;
import org.apache.commons.io.FileUtils;

public class ThreadDownloadImageData$1 extends Thread {
   final ThreadDownloadImageData J;

   ThreadDownloadImageData$1(ThreadDownloadImageData var1, String var2) {
      super(var2);
      this.J = var1;
   }

   public void run() {
      HttpURLConnection var2 = null;
      ThreadDownloadImageData.logger.debug("Downloading http texture from {} to {}", new Object[]{this.J.imageUrl, this.J.cacheFile});
      if (this.J.U()) {
         this.J.v();
      } else {
         try {
            var2 = (HttpURLConnection)(new URL(this.J.imageUrl)).openConnection(Minecraft.getMinecraft().getProxy());
            var2.setDoInput(true);
            var2.setDoOutput(false);
            var2.connect();
            if (var2.getResponseCode() / 100 == 2) {
               BufferedImage var3;
               if (this.J.cacheFile != null) {
                  FileUtils.copyInputStreamToFile(var2.getInputStream(), this.J.cacheFile);
                  var3 = ImageIO.read(this.J.cacheFile);
               } else {
                  var3 = TextureUtil.readBufferedImage(var2.getInputStream());
               }

               if (this.J.imageBuffer != null) {
                  var3 = this.J.imageBuffer.parseUserSkin(var3);
               }

               this.J.setBufferedImage(var3);
               return;
            }

            if (var2.getErrorStream() != null) {
               Config.readAllBytes(var2.getErrorStream());
            }

            return;
         } catch (Exception var7) {
            ThreadDownloadImageData.logger.error("Couldn't download http texture: " + var7.getClass().getName() + ": " + var7.getMessage());
         } finally {
            if (var2 != null) {
               var2.disconnect();
            }

            this.J.checkTextureUploaded();
         }

      }
   }
}
