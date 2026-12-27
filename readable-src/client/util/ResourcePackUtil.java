package client.util;

import client.minecraft.OrderedProperties;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class ResourcePackUtil {
   public static String[] computeTextArray(String var0, String var1) {
      return computeTextArray(new String[]{var0}, new String[]{var1});
   }

   public static String[] computeTextArray(String[] var0, String[] var1) {
      LinkedHashSet var3 = new LinkedHashSet();
      IResourcePack[] var4 = Config.getResourcePacks();
      int var5 = 0;
      if (var5 < var4.length) {
         IResourcePack var6 = var4[var5];
         String[] var7 = computeTextArray((IResourcePack)var6, (String[])var0, (String[])var1, (String[])null);
         var3.addAll(Arrays.asList(var7));
         ++var5;
      }

      String[] var9 = (String[])var3.toArray(new String[var3.size()]);
      return var9;
   }

   public static String[] computeTextArray(IResourcePack var0, String var1, String var2, String[] var3) {
      return computeTextArray(var0, new String[]{var1}, new String[]{var2}, var3);
   }

   public static String[] computeTextArray(IResourcePack var0, String[] var1, String[] var2) {
      return computeTextArray((IResourcePack)var0, (String[])var1, (String[])var2, (String[])null);
   }

   public static String[] computeTextArray(IResourcePack var0, String[] var1, String[] var2, String[] var3) {
      if (var0 instanceof DefaultResourcePack) {
         return computeTextArray(var0, var3);
      } else if (!(var0 instanceof AbstractResourcePack)) {
         Config.warn("Unknown resource pack type: " + String.valueOf(var0));
         return new String[0];
      } else {
         AbstractResourcePack var4 = (AbstractResourcePack)var0;
         File var5 = var4.resourcePackFile;
         if (var5 == null) {
            return new String[0];
         } else if (var5.isDirectory()) {
            return computeTextArray(var5, "", var1, var2);
         } else if (var5.isFile()) {
            return computeTextArray(var5, var1, var2);
         } else {
            Config.warn("Unknown resource pack file: " + String.valueOf(var5));
            return new String[0];
         }
      }
   }

   public static String[] computeTextArray(IResourcePack var0, String[] var1) {
      if (var1 == null) {
         return new String[0];
      } else {
         ArrayList var3 = new ArrayList();
         int var4 = 0;
         if (var4 < var1.length) {
            String var5 = var1[var4];
            ResourceLocation var6 = new ResourceLocation(var5);
            if (var0.resourceExists(var6)) {
               var3.add(var5);
            }

            ++var4;
         }

         String[] var8 = (String[])var3.toArray(new String[var3.size()]);
         return var8;
      }
   }

   public static String[] computeTextArray(File var0, String var1, String[] var2, String[] var3) {
      ArrayList var5 = new ArrayList();
      String var6 = "assets/minecraft/";
      File[] var7 = var0.listFiles();
      if (var7 == null) {
         return new String[0];
      } else {
         int var8 = 0;
         if (var8 < var7.length) {
            File var9 = var7[var8];
            if (var9.isFile()) {
               String var10 = var1 + var9.getName();
               if (var10.startsWith(var6)) {
                  var10 = var10.substring(var6.length());
                  if (StringPathUtils.startsWithAny(var10, var2) && StringPathUtils.endsWithAny(var10, var3)) {
                     var5.add(var10);
                  }
               }
            }

            if (var9.isDirectory()) {
               String var15 = var1 + var9.getName() + "/";
               String[] var11 = computeTextArray(var9, var15, var2, var3);
               Collections.addAll(var5, var11);
            }

            ++var8;
         }

         String[] var13 = (String[])var5.toArray(new String[var5.size()]);
         return var13;
      }
   }

   public static String[] computeTextArray(File var0, String[] var1, String[] var2) {
      ArrayList var4 = new ArrayList();
      String var5 = "assets/minecraft/";

      try {
         ZipFile var6 = new ZipFile(var0);
         Enumeration var7 = var6.entries();
         if (var7.hasMoreElements()) {
            ZipEntry var8 = (ZipEntry)var7.nextElement();
            String var9 = var8.getName();
            if (var9.startsWith(var5)) {
               var9 = var9.substring(var5.length());
               if (StringPathUtils.startsWithAny(var9, var1) && StringPathUtils.endsWithAny(var9, var2)) {
                  var4.add(var9);
               }
            }
         }

         var6.close();
         String[] var11 = (String[])var4.toArray(new String[var4.size()]);
         return var11;
      } catch (IOException var10) {
         var10.printStackTrace();
         return new String[0];
      }
   }

   public static boolean isLowerCase(String var0) {
      return var0.equals(var0.toLowerCase(Locale.ROOT));
   }

   public static Properties computeProperties(String var0, String var1) {
      ResourceLocation var2 = new ResourceLocation(var0);

      try {
         InputStream var3 = Config.getResourceStream(var2);
         if (var3 == null) {
            return null;
         } else {
            OrderedProperties var4 = new OrderedProperties();
            ((Properties)var4).load(var3);
            var3.close();
            Config.info(var1 + ": Loading " + var0);
            return var4;
         }
      } catch (FileNotFoundException var5) {
         return null;
      } catch (IOException var6) {
         Config.warn(var1 + ": Error reading " + var0);
         return null;
      }
   }

   public static Properties computeProperties(InputStream var0, String var1) {
      if (var0 == null) {
         return null;
      } else {
         try {
            OrderedProperties var2 = new OrderedProperties();
            ((Properties)var2).load(var0);
            var0.close();
            return var2;
         } catch (FileNotFoundException var3) {
            return null;
         } catch (IOException var4) {
            return null;
         }
      }
   }
}
