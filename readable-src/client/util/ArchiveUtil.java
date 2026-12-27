package client.util;

import com.github.junrar.Archive;
import com.github.junrar.rarfile.FileHeader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.apache.commons.io.IOUtils;

public final class ArchiveUtil {
   public ArchiveUtil() {
   }

   public static boolean isFile(File var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getName().toLowerCase();
         return var1.endsWith(".zip") || var1.endsWith(".rar");
      }
   }

   public static boolean isFile_2(File var0) {
      if (var0 != null && var0.isFile()) {
         String var1 = var0.getName().toLowerCase();
         return var1.endsWith(".txt") || var1.endsWith(".zip") || var1.endsWith(".rar");
      } else {
         return false;
      }
   }

   public static List getListForFile(File var0) throws IOException {
      String var1 = var0.getName().toLowerCase();
      if (var1.endsWith(".zip")) {
         return getListForFile_2(var0);
      } else if (var1.endsWith(".rar")) {
         return getListForFile_3(var0);
      } else {
         throw new IOException("Unsupported archive: " + var0.getName());
      }
   }

   public static boolean isTextFile(String var0) {
      return var0 != null && var0.toLowerCase().endsWith(".txt");
   }

   public static List getListForFile_2(File var0) throws IOException {
      ArrayList var2 = new ArrayList();
      ZipFile var3 = new ZipFile(var0);

      try {
         Enumeration var4 = var3.entries();

         while(var4.hasMoreElements()) {
            ZipEntry var5 = (ZipEntry)var4.nextElement();
            if (!var5.isDirectory()) {
               if (!isTextFile(var5.getName())) {
               }

               InputStream var6 = var3.getInputStream(var5);

               try {
                  var2.add(IOUtils.toString(var6, StandardCharsets.UTF_8));
               } catch (Throwable var14) {
                  if (var6 != null) {
                     try {
                        var6.close();
                     } catch (Throwable var13) {
                        var14.addSuppressed(var13);
                     }
                  }

                  throw var14;
               }

               if (var6 != null) {
                  var6.close();
               }
               break;
            }
         }
      } finally {
         var3.close();
      }

      return var2;
   }

   public static List getListForFile_3(File var0) throws IOException {
      ArrayList var2 = new ArrayList();
      Archive var3 = null;

      try {
         var3 = new Archive(var0);

         for(FileHeader var5 : var3.getFileHeaders()) {
            if (!var5.isDirectory()) {
               if (!isTextFile(var5.getFileNameString())) {
               }

               ByteArrayOutputStream var6 = new ByteArrayOutputStream();
               var3.extractFile(var5, var6);
               var2.add(var6.toString(StandardCharsets.UTF_8.name()));
               break;
            }
         }
      } catch (Exception var14) {
         throw new IOException("Failed to read RAR archive: " + var14.getMessage(), var14);
      } finally {
         if (var3 != null) {
            try {
               var3.close();
            } catch (IOException var13) {
            }
         }

      }

      return var2;
   }
}
