package net.minecraft.client.renderer;

import client.minecraft.CapeImageProcessor;
import client.minecraft.TextureUtils;
import client.network.HttpRequestUtil;
import client.network.HttpResponse;
import client.network.OptiFineHttpRequest;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadDownloadImageData extends SimpleTexture {
   public static final Logger logger = LogManager.getLogger();
   public static final AtomicInteger threadDownloadCounter = new AtomicInteger(0);
   public final File cacheFile;
   public final String imageUrl;
   public final IImageBuffer imageBuffer;
   public BufferedImage bufferedImage;
   public Thread imageThread;
   public boolean Z;
   public Boolean T = null;
   public boolean a = false;

   public ThreadDownloadImageData(File var1, String var2, ResourceLocation var3, IImageBuffer var4) {
      super(var3);
      this.cacheFile = var1;
      this.imageUrl = var2;
      this.imageBuffer = var4;
   }

   public void b() {
      if (!this.Z && this.bufferedImage != null) {
         this.Z = true;
         if (this.textureLocation != null) {
            this.deleteGlTexture();
         }

         if (Config.isShaders()) {
            TextureUtils.uploadBufferedImage(super.getGlTextureId(), this.bufferedImage, false, false, Config.getResourceManager(), this.textureLocation, this.getMultiTexID());
         } else {
            TextureUtil.uploadTextureImage(super.getGlTextureId(), this.bufferedImage);
         }
      }

   }

   public int getGlTextureId() {
      this.b();
      return super.getGlTextureId();
   }

   public void setBufferedImage(BufferedImage var1) {
      this.bufferedImage = var1;
      if (this.imageBuffer != null) {
         this.imageBuffer.skinAvailable();
      }

      this.T = this.bufferedImage != null;
   }

   public void loadTexture(IResourceManager var1) throws IOException {
      if (this.bufferedImage == null && this.textureLocation != null) {
         super.loadTexture(var1);
      }

      if (this.imageThread == null) {
         if (this.cacheFile != null && this.cacheFile.isFile()) {
            logger.debug("Loading http texture from local cache ({})", new Object[]{this.cacheFile});

            try {
               this.bufferedImage = ImageIO.read(this.cacheFile);
               if (this.imageBuffer != null) {
                  this.setBufferedImage(this.imageBuffer.parseUserSkin(this.bufferedImage));
               }

               this.checkTextureUploaded();
            } catch (IOException var4) {
               logger.error("Couldn't load skin " + String.valueOf(this.cacheFile), var4);
               this.loadTextureFromServer();
            }
         } else {
            this.loadTextureFromServer();
         }
      }

   }

   public void loadTextureFromServer() {
      this.imageThread = new ThreadDownloadImageData$1(this, "Texture Downloader #" + threadDownloadCounter.incrementAndGet());
      this.imageThread.setDaemon(true);
      this.imageThread.start();
   }

   public boolean U() {
      if (!this.a) {
         return false;
      } else {
         Proxy var1 = Minecraft.getMinecraft().getProxy();
         return var1.type() != Type.DIRECT && var1.type() != Type.SOCKS ? false : this.imageUrl.startsWith("http://");
      }
   }

   public void v() {
      try {
         OptiFineHttpRequest var2 = HttpRequestUtil.computeOptiFineHttpRequest(this.imageUrl, Minecraft.getMinecraft().getProxy());
         HttpResponse var3 = HttpRequestUtil.computeHttpResponse(var2);
         if (var3.getStatusCode() / 100 == 2) {
            byte[] var4 = var3.getByteValArray();
            ByteArrayInputStream var5 = new ByteArrayInputStream(var4);
            BufferedImage var6;
            if (this.cacheFile != null) {
               FileUtils.copyInputStreamToFile(var5, this.cacheFile);
               var6 = ImageIO.read(this.cacheFile);
            } else {
               var6 = TextureUtil.readBufferedImage(var5);
            }

            if (this.imageBuffer != null) {
               var6 = this.imageBuffer.parseUserSkin(var6);
            }

            this.setBufferedImage(var6);
            return;
         }
      } catch (Exception var10) {
         logger.error("Couldn't download http texture: " + var10.getClass().getName() + ": " + var10.getMessage());
         return;
      } finally {
         this.checkTextureUploaded();
      }

   }

   public void checkTextureUploaded() {
      this.T = this.bufferedImage != null;
      if (this.imageBuffer instanceof CapeImageProcessor) {
         CapeImageProcessor var1 = (CapeImageProcessor)this.imageBuffer;
         var1.clearPlayer();
      }

   }

   public IImageBuffer G() {
      return this.imageBuffer;
   }
}
