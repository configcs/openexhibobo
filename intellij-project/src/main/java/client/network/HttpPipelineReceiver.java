package client.network;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import net.minecraft.src.Config;

public class HttpPipelineReceiver extends Thread {
   public HttpPipeline httpPipeline = null;
   public static final Charset charset;
   public static final String CONTENT_LENGTH = "Content-Length";
   public static final char CH = '\r';
   public static final char CH_2 = '\n';

   public HttpPipelineReceiver(HttpPipeline var1) {
      super("HttpPipelineReceiver");
      this.httpPipeline = var1;
   }

   public void run() {
      while(!Thread.interrupted()) {
         HttpRequestTask var2 = null;

         try {
            var2 = this.httpPipeline.getHttpRequestTask_2();
            InputStream var3 = this.httpPipeline.getInputStream();
            HttpResponse var4 = this.getHttpResponseForInputStream(var3);
            this.httpPipeline.handleResponse(var2, var4);
         } catch (InterruptedException var5) {
            return;
         } catch (Exception var6) {
            this.httpPipeline.handleReceiveException(var2, var6);
         }
      }

   }

   public HttpResponse getHttpResponseForInputStream(InputStream var1) throws IOException {
      String var2 = this.getStringForInputStream(var1);
      String[] var3 = Config.tokenize(var2, " ");
      if (var3.length < 3) {
         throw new IOException("Invalid status line: " + var2);
      } else {
         String var4 = var3[0];
         int var5 = Config.parseInt(var3[1], 0);
         String var6 = var3[2];
         LinkedHashMap var7 = new LinkedHashMap();

         while(true) {
            String var8 = this.getStringForInputStream(var1);
            if (var8.length() <= 0) {
               byte[] var12 = null;
               String var13 = (String)var7.get("Content-Length");
               if (var13 != null) {
                  int var14 = Config.parseInt(var13, -1);
                  if (var14 > 0) {
                     var12 = new byte[var14];
                     this.readFully(var12, var1);
                  }
               } else {
                  String var15 = (String)var7.get("Transfer-Encoding");
                  if (Config.equals(var15, "chunked")) {
                     var12 = this.getByteValArrayForInputStream(var1);
                  }
               }

               return new HttpResponse(var5, var2, var7, var12);
            }

            int var9 = var8.indexOf(":");
            if (var9 > 0) {
               String var10 = var8.substring(0, var9).trim();
               String var11 = var8.substring(var9 + 1).trim();
               var7.put(var10, var11);
            }
         }
      }
   }

   public byte[] getByteValArrayForInputStream(InputStream var1) throws IOException {
      ByteArrayOutputStream var3 = new ByteArrayOutputStream();

      int var6;
      do {
         String var4 = this.getStringForInputStream(var1);
         String[] var5 = Config.tokenize(var4, "; ");
         var6 = Integer.parseInt(var5[0], 16);
         byte[] var7 = new byte[var6];
         this.readFully(var7, var1);
         var3.write(var7);
         this.getStringForInputStream(var1);
      } while(var6 != 0);

      return var3.toByteArray();
   }

   public void readFully(byte[] var1, InputStream var2) throws IOException {
      int var4;
      for(int var5 = 0; var5 < var1.length; var5 += var4) {
         var4 = var2.read(var1, var5, var1.length - var5);
         if (var4 < 0) {
            throw new EOFException();
         }
      }

   }

   public String getStringForInputStream(InputStream var1) throws IOException {
      ByteArrayOutputStream var3 = new ByteArrayOutputStream();
      int var4 = -1;
      boolean var5 = false;

      while(true) {
         int var6 = var1.read();
         if (var6 < 0) {
            break;
         }

         var3.write(var6);
         if (var4 == 13 && var6 == 10) {
            var5 = true;
            break;
         }

         var4 = var6;
      }

      byte[] var8 = var3.toByteArray();
      String var7 = new String(var8, charset);
      if (var5) {
         var7 = var7.substring(0, var7.length() - 2);
      }

      return var7;
   }

   static {
      charset = StandardCharsets.US_ASCII;
   }
}
