package exhibition.util;

import exhibition.Client;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class FileUtils {
   public static List getListForFile(File var0) {
      ArrayList var2 = new ArrayList();

      try {
         BufferedReader var3 = new BufferedReader(new InputStreamReader(new FileInputStream(var0), StandardCharsets.UTF_8));

         String var4;
         while((var4 = var3.readLine()) != null) {
            var2.add(var4);
         }

         var3.close();
      } catch (Exception var5) {
         var5.printStackTrace();
      }

      return var2;
   }

   public static void processFile(File var0, List var1, boolean var2) {
      try {
         BufferedWriter var4 = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(var0), StandardCharsets.UTF_8));
         Iterator var5 = var1.iterator();
         if (var5.hasNext()) {
            String var6 = (String)var5.next();
            ((Writer)var4).write(var6 + System.getProperty("line.separator"));
         }

         ((Writer)var4).close();
      } catch (Exception var7) {
         var7.printStackTrace();
      }

   }

   public static File getFile() {
      File var0 = new File(Minecraft.getMinecraft().mcDataDir, Client.clientFolderName);
      if (!var0.exists()) {
         var0.mkdir();
      }

      return var0;
   }

   public static File computeFile(String var0) {
      File var1 = new File(getFile(), String.format("%s.txt", var0));
      if (!var1.exists()) {
         try {
            var1.createNewFile();
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }

      return var1;
   }
}
