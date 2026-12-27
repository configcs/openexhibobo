package net.minecraft.client.renderer;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.ImageObserver;

public class ImageBufferDownload implements IImageBuffer {
   public int[] imageData;
   public int imageWidth;
   public int J;

   public BufferedImage parseUserSkin(BufferedImage var1) {
      if (var1 == null) {
         return null;
      } else {
         this.imageWidth = 64;
         this.J = 64;
         int var3 = var1.getWidth();
         int var4 = var1.getHeight();

         int var5;
         for(var5 = 1; this.imageWidth < var3 || this.J < var4; var5 *= 2) {
            this.imageWidth *= 2;
            this.J *= 2;
         }

         BufferedImage var6 = new BufferedImage(this.imageWidth, this.J, 2);
         Graphics var7 = var6.getGraphics();
         var7.drawImage(var1, 0, 0, (ImageObserver)null);
         if (var1.getHeight() == 32 * var5) {
            var7.drawImage(var6, 24 * var5, 48 * var5, 20 * var5, 52 * var5, 4 * var5, 16 * var5, 8 * var5, 20 * var5, (ImageObserver)null);
            var7.drawImage(var6, 28 * var5, 48 * var5, 24 * var5, 52 * var5, 8 * var5, 16 * var5, 12 * var5, 20 * var5, (ImageObserver)null);
            var7.drawImage(var6, 20 * var5, 52 * var5, 16 * var5, 64 * var5, 8 * var5, 20 * var5, 12 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 24 * var5, 52 * var5, 20 * var5, 64 * var5, 4 * var5, 20 * var5, 8 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 28 * var5, 52 * var5, 24 * var5, 64 * var5, 0 * var5, 20 * var5, 4 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 32 * var5, 52 * var5, 28 * var5, 64 * var5, 12 * var5, 20 * var5, 16 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 40 * var5, 48 * var5, 36 * var5, 52 * var5, 44 * var5, 16 * var5, 48 * var5, 20 * var5, (ImageObserver)null);
            var7.drawImage(var6, 44 * var5, 48 * var5, 40 * var5, 52 * var5, 48 * var5, 16 * var5, 52 * var5, 20 * var5, (ImageObserver)null);
            var7.drawImage(var6, 36 * var5, 52 * var5, 32 * var5, 64 * var5, 48 * var5, 20 * var5, 52 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 40 * var5, 52 * var5, 36 * var5, 64 * var5, 44 * var5, 20 * var5, 48 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 44 * var5, 52 * var5, 40 * var5, 64 * var5, 40 * var5, 20 * var5, 44 * var5, 32 * var5, (ImageObserver)null);
            var7.drawImage(var6, 48 * var5, 52 * var5, 44 * var5, 64 * var5, 52 * var5, 20 * var5, 56 * var5, 32 * var5, (ImageObserver)null);
         }

         var7.dispose();
         this.imageData = ((DataBufferInt)var6.getRaster().getDataBuffer()).getData();
         this.setAreaOpaque(0 * var5, 0 * var5, 32 * var5, 16 * var5);
         this.setAreaTransparent(32 * var5, 0 * var5, 64 * var5, 32 * var5);
         this.setAreaOpaque(0 * var5, 16 * var5, 64 * var5, 32 * var5);
         this.setAreaTransparent(0 * var5, 32 * var5, 16 * var5, 48 * var5);
         this.setAreaTransparent(16 * var5, 32 * var5, 40 * var5, 48 * var5);
         this.setAreaTransparent(40 * var5, 32 * var5, 56 * var5, 48 * var5);
         this.setAreaTransparent(0 * var5, 48 * var5, 16 * var5, 64 * var5);
         this.setAreaOpaque(16 * var5, 48 * var5, 48 * var5, 64 * var5);
         this.setAreaTransparent(48 * var5, 48 * var5, 64 * var5, 64 * var5);
         return var6;
      }
   }

   public void skinAvailable() {
   }

   public void setAreaTransparent(int var1, int var2, int var3, int var4) {
      if (!this.hasTransparency(var1, var2, var3, var4)) {
         for(int var6 = var1; var6 < var3; ++var6) {
            for(int var7 = var2; var7 < var4; ++var7) {
               int[] var10000 = this.imageData;
               int var10001 = var6 + var7 * this.imageWidth;
               var10000[var10001] &= 16777215;
            }
         }
      }

   }

   public void setAreaOpaque(int var1, int var2, int var3, int var4) {
      for(int var6 = var1; var6 < var3; ++var6) {
         for(int var7 = var2; var7 < var4; ++var7) {
            int[] var10000 = this.imageData;
            int var10001 = var6 + var7 * this.imageWidth;
            var10000[var10001] |= -16777216;
         }
      }

   }

   public boolean hasTransparency(int var1, int var2, int var3, int var4) {
      for(int var6 = var1; var6 < var3; ++var6) {
         for(int var7 = var2; var7 < var4; ++var7) {
            int var8 = this.imageData[var6 + var7 * this.imageWidth];
            if ((var8 >> 24 & 255) < 128) {
               return true;
            }
         }
      }

      return false;
   }
}
