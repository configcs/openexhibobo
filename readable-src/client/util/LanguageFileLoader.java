package client.util;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class LanguageFileLoader {
   public static final Splitter splitter = Splitter.on('=').limit(2);
   public static final Pattern PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");

   public static void loadLanguageFiles() {
      Map var1 = I18n.S();
      ArrayList var2 = new ArrayList();
      String var3 = "optifine/lang/";
      String var4 = "en_US";
      String var5 = ".lang";
      var2.add(var3 + var4 + var5);
      if (!Config.getGameSettings().language.equals(var4)) {
         var2.add(var3 + Config.getGameSettings().language + var5);
      }

      String[] var6 = (String[])var2.toArray(new String[var2.size()]);
      loadFromResourcePack(Config.getDefaultResourcePack(), var6, var1);
      IResourcePack[] var7 = Config.getResourcePacks();
      int var8 = 0;
      if (var8 < var7.length) {
         IResourcePack var9 = var7[var8];
         loadFromResourcePack(var9, var6, var1);
         ++var8;
      }

   }

   public static void loadFromResourcePack(IResourcePack var0, String[] var1, Map var2) {
      try {
         for(int var4 = 0; var4 < var1.length; ++var4) {
            String var5 = var1[var4];
            ResourceLocation var6 = new ResourceLocation(var5);
            if (var0.resourceExists(var6)) {
               InputStream var7 = var0.getInputStream(var6);
               if (var7 != null) {
                  loadFromStream(var7, var2);
               }
            }
         }
      } catch (IOException var8) {
         var8.printStackTrace();
      }

   }

   public static void loadFromStream(InputStream var0, Map var1) throws IOException {
      Iterator var3 = IOUtils.readLines(var0, Charsets.UTF_8).iterator();
      var0.close();

      while(var3.hasNext()) {
         String var4 = (String)var3.next();
         if (!var4.isEmpty() && var4.charAt(0) != '#') {
            String[] var5 = (String[])Iterables.toArray(splitter.split(var4), String.class);
            if (var5 != null && var5.length == 2) {
               String var6 = var5[0];
               String var7 = PATTERN.matcher(var5[1]).replaceAll("%$1s");
               var1.put(var6, var7);
            }
         }
      }

   }

   public static String translate(String var0) {
      return I18n.format(var0, new Object[0]);
   }

   public static String translateOrFallback(String var0, String var1) {
      String var2 = I18n.format(var0, new Object[0]);
      return var2 != null && !var2.equals(var0) ? var2 : var1;
   }

   public static String getOnText() {
      return I18n.format("options.on", new Object[0]);
   }

   public static String getOffText() {
      return I18n.format("options.off", new Object[0]);
   }

   public static String getFastGraphicsText() {
      return I18n.format("options.graphics.fast", new Object[0]);
   }

   public static String getFancyGraphicsText() {
      return I18n.format("options.graphics.fancy", new Object[0]);
   }

   public static String getDefaultText() {
      return I18n.format("generator.default", new Object[0]);
   }
}
