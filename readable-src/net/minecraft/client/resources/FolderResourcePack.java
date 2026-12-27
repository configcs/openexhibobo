package net.minecraft.client.resources;

import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

public class FolderResourcePack extends AbstractResourcePack {
   public static final String b = "assets/";

   public FolderResourcePack(File var1) {
      super(var1);
   }

   public InputStream getInputStreamByName(String var1) throws IOException {
      return new BufferedInputStream(new FileInputStream(new File(this.resourcePackFile, var1)));
   }

   public boolean hasResourceName(String var1) {
      return (new File(this.resourcePackFile, var1)).isFile();
   }

   public Set getResourceDomains() {
      HashSet var2 = Sets.newHashSet();
      File var3 = new File(this.resourcePackFile, "assets/");
      if (var3.isDirectory()) {
         File[] var4 = var3.listFiles((java.io.FileFilter)DirectoryFileFilter.DIRECTORY);
         int var5 = var4.length;
         int var6 = 0;
         if (var6 < var5) {
            File var7 = var4[var6];
            String var8 = getRelativeName(var3, var7);
            if (!var8.equals(var8.toLowerCase())) {
               this.logNameNotLowercase(var8);
            }

            var2.add(var8.substring(0, var8.length() - 1));
            ++var6;
         }
      }

      return var2;
   }
}
