package client.minecraft;

import client.util.ShaderPackSource;
import client.util.StringPathUtils;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class DirectoryResourcePack implements ShaderPackSource {
   public File file;

   public DirectoryResourcePack(String var1, File var2) {
      this.file = var2;
   }

   public void close() {
   }

   public InputStream computeInputStream(String var1) {
      try {
         String var2 = StringPathUtils.stripPrefixAndSuffix(var1, "/", "/");
         File var3 = new File(this.file, var2);
         return !var3.exists() ? null : new BufferedInputStream(new FileInputStream(var3));
      } catch (Exception var4) {
         return null;
      }
   }

   public boolean hasResource(String var1) {
      File var2 = new File(this.file, var1.substring(1));
      return var2.exists() && var2.isDirectory();
   }

   public String getOff() {
      return this.file.getName();
   }
}
