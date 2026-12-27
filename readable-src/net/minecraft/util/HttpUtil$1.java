package net.minecraft.util;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Logger;

public class HttpUtil$1 implements Runnable {
   final IProgressUpdate h;
   final String N;
   final Proxy L;
   final Map g;
   final File M;
   final int S;

   HttpUtil$1(IProgressUpdate var1, String var2, Proxy var3, Map var4, File var5, int var6) {
      this.h = var1;
      this.N = var2;
      this.L = var3;
      this.g = var4;
      this.M = var5;
      this.S = var6;
   }

   @Override
   public void run() {
      HttpURLConnection var2 = null;
      InputStream var3 = null;
      DataOutputStream var4 = null;
      if (this.h != null) {
         this.h.resetProgressAndMessage("Downloading Resource Pack");
         this.h.displayLoadingString("Making Request...");
      }

      try {
         byte[] var5 = new byte[4096];
         URL var23 = new URL(this.N);
         var2 = (HttpURLConnection)var23.openConnection(this.L);
         float var7 = 0.0F;
         float var8 = this.g.entrySet().size();

         for (Entry var10 : client.util.DecompilerRuntime.<Entry>asIterable(this.g.entrySet())) {
            var2.setRequestProperty((String)var10.getKey(), (String)var10.getValue());
            if (this.h != null) {
               this.h.setLoadingProgress((int)(++var7 / var8 * 100.0F));
            }
         }

         var3 = var2.getInputStream();
         var8 = var2.getContentLength();
         int var25 = var2.getContentLength();
         if (this.h != null) {
            this.h.displayLoadingString(String.format("Downloading file (%.2f MB)...", var8 / 1000.0F / 1000.0F));
         }

         if (this.M.exists()) {
            long var26 = this.M.length();
            if (var26 == var25) {
               if (this.h != null) {
                  this.h.setDoneWorking();
               }

               return;
            }

            Logger var10000 = HttpUtil.logger;
            String var10001 = String.valueOf(this.M);
            long var13 = var26;
            int var15 = var25;
            String var16 = var10001;
            var10000.warn("Deleting " + var16 + " as it does not match what we currently have (" + var15 + " vs our " + var13 + ").");
            FileUtils.deleteQuietly(this.M);
         } else if (this.M.getParentFile() != null) {
            this.M.getParentFile().mkdirs();
         }

         var4 = new DataOutputStream(new FileOutputStream(this.M));
         if (this.S > 0 && var8 > this.S) {
            if (this.h != null) {
               this.h.setDoneWorking();
            }

            throw new IOException("Filesize is bigger than maximum allowed (file is " + var7 + ", limit is " + this.S + ")");
         }

         int var27 = 0;

         while (true) {
            if ((var27 = var3.read(var5)) < 0) {
               if (this.h == null) {
                  return;
               }

               this.h.setDoneWorking();
               return;
            }

            var7 += var27;
            if (this.h != null) {
               this.h.setLoadingProgress((int)(var7 / var8 * 100.0F));
            }

            if (this.S > 0 && var7 > this.S) {
               if (this.h != null) {
                  this.h.setDoneWorking();
               }

               throw new IOException("Filesize was bigger than maximum allowed (got >= " + var7 + ", limit was " + this.S + ")");
            }

            if (Thread.interrupted()) {
               HttpUtil.logger.error("INTERRUPTED");
               if (this.h != null) {
                  this.h.setDoneWorking();
               }
               break;
            }

            var4.write(var5, 0, var27);
         }
      } catch (Throwable var21) {
         var21.printStackTrace();
         if (var2 != null) {
            InputStream var6 = var2.getErrorStream();

            try {
               HttpUtil.logger.error(IOUtils.toString(var6));
            } catch (IOException var20) {
               var20.printStackTrace();
            }
         }

         if (this.h != null) {
            this.h.setDoneWorking();
            return;
         }

         return;
      } finally {
         IOUtils.closeQuietly(var3);
         IOUtils.closeQuietly(var4);
      }
   }
}
