package net.minecraft.client.resources;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class Locale {
   public static final Splitter splitter = Splitter.on('=').limit(2);
   public static final Pattern pattern = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
   Map properties = Maps.newHashMap();
   public boolean unicode;

   public synchronized void loadLocaleDataFiles(IResourceManager var1, List var2) {
      this.properties.clear();
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         String var5 = (String)var4.next();
         String var6 = String.format("lang/%s.lang", var5);
         Iterator var7 = var1.getResourceDomains().iterator();
         if (var7.hasNext()) {
            String var8 = (String)var7.next();

            try {
               this.loadLocaleData(var1.getAllResources(new ResourceLocation(var8, var6)));
            } catch (IOException var10) {
            }
         }
      }

      this.checkUnicode();
   }

   public boolean isUnicode() {
      return this.unicode;
   }

   public void checkUnicode() {
      this.unicode = false;
      int var2 = 0;
      int var3 = 0;
      Iterator var4 = this.properties.values().iterator();
      if (var4.hasNext()) {
         String var5 = (String)var4.next();
         int var6 = var5.length();
         var3 += var6;
         int var7 = 0;
         if (var7 < var6) {
            if (var5.charAt(var7) >= 256) {
               ++var2;
            }

            ++var7;
         }
      }

      float var8 = (float)var2 / (float)var3;
      this.unicode = (double)var8 > 0.1;
   }

   public void loadLocaleData(List var1) throws IOException {
      Iterator var3 = var1.iterator();
      if (var3.hasNext()) {
         IResource var4 = (IResource)var3.next();
         InputStream var5 = var4.getInputStream();

         try {
            this.loadLocaleData(var5);
         } finally {
            IOUtils.closeQuietly(var5);
         }
      }

   }

   public void loadLocaleData(InputStream var1) throws IOException {
      Iterator var3 = IOUtils.readLines(var1, Charsets.UTF_8).iterator();
      if (var3.hasNext()) {
         String var4 = (String)var3.next();
         if (!var4.isEmpty() && var4.charAt(0) != '#') {
            String[] var5 = (String[])Iterables.toArray(splitter.split(var4), String.class);
            if (var5 != null && var5.length == 2) {
               String var6 = var5[0];
               String var7 = pattern.matcher(var5[1]).replaceAll("%$1s");
               this.properties.put(var6, var7);
            }
         }
      }

   }

   public String translateKeyPrivate(String var1) {
      String var2 = (String)this.properties.get(var1);
      return var2 == null ? var1 : var2;
   }

   public String formatMessage(String var1, Object[] var2) {
      String var3 = this.translateKeyPrivate(var1);

      try {
         return String.format(var3, var2);
      } catch (IllegalFormatException var5) {
         return "Format error: " + var3;
      }
   }
}
