package client.util;

import com.google.common.base.Joiner;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Enumeration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.src.Config;

public class ShaderPackZip implements ShaderPackSource {
   public File file;
   public ZipFile zipFile;
   public String rootPrefix;

   public ShaderPackZip(String var1, File var2) {
      this.file = var2;
      this.zipFile = null;
      this.rootPrefix = "";
   }

   public void close() {
      if (this.zipFile != null) {
         try {
            this.zipFile.close();
         } catch (Exception var2) {
         }

         this.zipFile = null;
      }

   }

   public InputStream computeInputStream(String var1) {
      try {
         if (this.zipFile == null) {
            this.zipFile = new ZipFile(this.file);
            this.rootPrefix = this.getStringForZipFile(this.zipFile);
         }

         String var2 = StringPathUtils.removePrefix(var1, "/");
         if (var2.contains("..")) {
            var2 = this.normalizePath(var2);
         }

         ZipEntry var3 = this.zipFile.getEntry(this.rootPrefix + var2);
         return var3 == null ? null : this.zipFile.getInputStream(var3);
      } catch (Exception var4) {
         return null;
      }
   }

   public String normalizePath(String var1) {
      ArrayDeque var3 = new ArrayDeque();
      String[] var4 = Config.tokenize(var1, "/");

      for(int var5 = 0; var5 < var4.length; ++var5) {
         String var6 = var4[var5];
         if (var6.equals("..")) {
            if (var3.isEmpty()) {
               return "";
            }

            var3.removeLast();
         } else {
            var3.add(var6);
         }
      }

      String var7 = Joiner.on('/').join(var3);
      return var7;
   }

   public String getStringForZipFile(ZipFile var1) {
      ZipEntry var3 = var1.getEntry("shaders/");
      if (var3 != null && var3.isDirectory()) {
         return "";
      } else {
         Pattern var4 = Pattern.compile("([^/]+/)shaders/");
         Enumeration var5 = var1.entries();

         while(var5.hasMoreElements()) {
            ZipEntry var6 = (ZipEntry)var5.nextElement();
            String var7 = var6.getName();
            Matcher var8 = var4.matcher(var7);
            if (var8.matches()) {
               String var9 = var8.group(1);
               if (var9 != null) {
                  if (var9.equals("shaders/")) {
                     return "";
                  }

                  return var9;
               }
            }
         }

         return "";
      }
   }

   public boolean hasResource(String var1) {
      try {
         if (this.zipFile == null) {
            this.zipFile = new ZipFile(this.file);
            this.rootPrefix = this.getStringForZipFile(this.zipFile);
         }

         String var2 = StringPathUtils.removePrefix(var1, "/");
         String var10001 = this.rootPrefix;
         ZipEntry var3 = this.zipFile.getEntry(var10001 + var2);
         return var3 != null;
      } catch (IOException var4) {
         return false;
      }
   }

   public String getOff() {
      return this.file.getName();
   }
}
