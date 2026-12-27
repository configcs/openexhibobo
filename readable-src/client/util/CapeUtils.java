package client.util;

import client.minecraft.CapeImageProcessor;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.File;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class CapeUtils {
   public static final Pattern PATTERN = Pattern.compile("[a-zA-Z0-9_]+");

   public static void processAbstractClientPlayer(AbstractClientPlayer var0) {
      String var1 = var0.e();
      if (var1 != null && !var1.isEmpty() && !var1.contains("\u0000") && PATTERN.matcher(var1).matches()) {
         String var2 = "http://s.optifine.net/capes/" + var1 + ".png";
         ResourceLocation var3 = new ResourceLocation("capeof/" + var1);
         TextureManager var4 = Minecraft.getMinecraft().getTextureManager();
         ITextureObject var5 = var4.getTexture(var3);
         if (var5 != null && var5 instanceof ThreadDownloadImageData) {
            ThreadDownloadImageData var6 = (ThreadDownloadImageData)var5;
            if (var6.T != null) {
               if (var6.T) {
                  var0.e(var3);
                  if (var6.G() instanceof CapeImageProcessor) {
                     CapeImageProcessor var9 = (CapeImageProcessor)var6.G();
                     var0.W(var9.isCapeFound());
                  }
               }

               return;
            }
         }

         CapeImageProcessor var8 = new CapeImageProcessor(var0, var3);
         ThreadDownloadImageData var7 = new ThreadDownloadImageData((File)null, var2, (ResourceLocation)null, var8);
         var7.a = true;
         var4.loadTexture(var3, var7);
      }

   }

   public static BufferedImage getBufferedImageForBufferedImage(BufferedImage var0) {
      int var2 = 64;
      int var3 = 32;
      int var4 = var0.getWidth();

      for(int var5 = var0.getHeight(); var2 < var4 || var3 < var5; var3 *= 2) {
         var2 *= 2;
      }

      BufferedImage var7 = new BufferedImage(var2, var3, 2);
      Graphics var6 = var7.getGraphics();
      var6.drawImage(var0, 0, 0, (ImageObserver)null);
      var6.dispose();
      return var7;
   }

   public static boolean isBufferedImage(BufferedImage var0, BufferedImage var1) {
      return var0.getWidth() > var1.getHeight();
   }

   public static void processAbstractClientPlayer_2(AbstractClientPlayer var0) {
      String var1 = var0.e();
      ResourceLocation var2 = new ResourceLocation("capeof/" + var1);
      TextureManager var3 = Config.getTextureManager();
      ITextureObject var4 = var3.getTexture(var2);
      if (var4 instanceof SimpleTexture var5) {
         var5.deleteGlTexture();
         var3.deleteTexture(var2);
      }

      var0.e((ResourceLocation)null);
      var0.W(false);
      processAbstractClientPlayer(var0);
   }
}
