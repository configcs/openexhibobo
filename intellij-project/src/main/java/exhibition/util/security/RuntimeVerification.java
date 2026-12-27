package exhibition.util.security;

import client.misc.OperationResult;
import client.obf.ReflectionNameResolver;
import client.security.AuthenticationUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.Client;
import exhibition.module.impl.combat.AutoPot;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class RuntimeVerification {
   public static String[] textArray = new String[]{"Runtime.class", "String.class", "StringBuilder.class", "SystemClassLoaderAction.class", "System.class"};

   public static List getJvmInputArguments() {
      List var0 = null;
      boolean var1 = false;

      try {
         Class var2 = Class.forName("sun.management.ManagementFactoryHelper");
         Field var3 = var2.getDeclaredField("jvm");
         var3.setAccessible(true);
         Class var4 = Class.forName("sun.management.VMManagementImpl");
         Method var5 = var4.getMethod("getVmArguments0");
         var5.setAccessible(true);
         Class var6 = Class.forName("java.lang.reflect.Modifier");
         Method var7 = var6.getMethod("isNative", Integer.TYPE);
         if ((Boolean)((Method)var7).invoke((Object)null, var5.getModifiers())) {
            var1 = ((Method)var7).invoke((Object)null, var5.getModifiers()).equals(true);
         }

         if (var1) {
            var0 = Arrays.asList((String[])var5.invoke(var3.get(var4)));
         }
      } catch (Exception var8) {
         var1 = false;
      }

      return var0;
   }

   public static Object verifyRuntime(String var0) {
      boolean var2 = false;
      boolean var3 = false;
      boolean var4 = var3;
      boolean var5 = false;
      Object var6 = null;
      Object var7 = null;
      Object var8 = null;
      List var9 = null;
      boolean var10 = true;
      boolean var11 = true;

      try {
         Class var36 = Class.forName("java.lang.management.ManagementFactory");
         var7 = var36.getDeclaredMethod("getRuntimeMXBean").invoke((Object)null);
         Class var10000 = var7.getClass();
         Class[] var10003 = new Class[0];
         Method var38 = var10000.getMethod(ReflectionNameResolver.resolveMethodName("getInputArguments", var10000, var10003), var10003);
         var38.setAccessible(true);
         var9 = (List)var38.invoke(var7);
         String[] var12 = textArray;
         int var13 = var12.length;
         int var14 = 0;
         if (var14 < var13) {
            String var15 = var12[var14];
            String var16 = System.class.getResource(var15).toString();
            String var17 = "contains";
            String var18 = "rt.jar!";
            boolean var19 = (Boolean)var16.getClass().getDeclaredMethod(var17, CharSequence.class).invoke(var16, var18);
            String var20 = "runtime";
            boolean var21 = (Boolean)var16.getClass().getDeclaredMethod(var17, CharSequence.class).invoke(var16, var20);
            String var22 = "minecraft";
            boolean var23 = (Boolean)var16.getClass().getDeclaredMethod(var17, CharSequence.class).invoke(var16, var22);
            String var24 = "lib/rt.jar";
            boolean var25 = (Boolean)var16.getClass().getDeclaredMethod(var17, CharSequence.class).invoke(var16, var24);
            if (!var25 || !var19 || var23 && !var21) {
               SnitchReporter.snitch(5, new String[]{var16, Boolean.toString(var25), Boolean.toString(var19), Boolean.toString(var23), Boolean.toString(var21), Client.latestVersion});
               var2 = true;
            }

            ++var14;
         }
      } catch (Exception var35) {
         var35.printStackTrace();
         AutoPot.matches(42069);
      }

      ArrayList var39 = new ArrayList();
      if (AuthenticationUtil.getMagicConstant() != 32161752) {
         try {
            String var40 = "launcher_profiles.json";
            FileReader var43 = new FileReader(new File(var40));
            JsonElement var45 = JsonParser.parseReader(var43);
            var0.getBytes();
            JsonObject var48 = (JsonObject)var45;
            JsonElement var50 = var48.get("profiles");
            Iterator var52 = var50.getAsJsonObject().entrySet().iterator();
            if (var52.hasNext()) {
               Map.Entry var53 = (Map.Entry)var52.next();
               JsonElement var54 = ((JsonElement)var53.getValue()).getAsJsonObject().get("lastVersionId");
               JsonElement var55 = ((JsonElement)var53.getValue()).getAsJsonObject().get("javaArgs");
               ArrayList var56 = new ArrayList();
               if (var54 != null && var55 != null) {
                  String var57 = var55.getAsString().trim();
                  boolean var58 = Arrays.equals(var54.getAsString().getBytes(), "Exhibition".getBytes());
                  if (var58) {
                     String[] var59 = var57.split(" ");
                     int var26 = var59.length;
                     int var27 = 0;
                     if (var27 < var26) {
                        String var28 = var59[var27];
                        var56.add(var28);
                        if (!var4) {
                           var4 = Arrays.equals(var28.getBytes(), "-XX:+DisableAttachMechanism".getBytes());
                        }

                        if (var28.contains("javaagent")) {
                           var10 = false;
                        }

                        if (var28.contains("classpath")) {
                           var11 = false;
                        }

                        ++var27;
                     }

                     if (!var4) {
                        try {
                           SnitchReporter.snitch(0, (String[])getJvmInputArguments().toArray(new String[0]));
                        } catch (Exception var33) {
                           return null;
                        }
                     }

                     if (!var11) {
                        SnitchReporter.snitch(10, var57.split(" "));
                     }

                     if (!var10) {
                        SnitchReporter.snitch(9, var57.split(" "));
                     }

                     for(String var62 : client.util.DecompilerRuntime.<String>asIterable(var56)) {
                        if (var9.contains(var62)) {
                           break;
                        }

                        if (!var62.startsWith("-XX:HeapDumpPath=") && !var62.startsWith("-Dminecraft.") && !var62.startsWith("-Djava.") && !var62.startsWith("-Dos.")) {
                           if (var62.equals("")) {
                           }

                           var5 = true;
                           var39.add(var62);
                           break;
                        }
                     }

                     for(String var63 : client.util.DecompilerRuntime.<String>asIterable(getJvmInputArguments())) {
                        String var65 = var63.trim();
                        if (!var65.startsWith("-XX:HeapDumpPath=") && !var65.startsWith("-Dminecraft.") && !var65.startsWith("-Djava.") && !var65.startsWith("-Dos.")) {
                           if (var65.equals("")) {
                           }

                           if (!var56.contains(var65)) {
                              var5 = true;
                              var39.add(var65);
                           }
                           break;
                        }
                     }

                     var3 = var4 && var10 && var11 && !var5;
                  }
               }
            }
         } catch (Exception var34) {
            var34.printStackTrace();
            throw new RuntimeException();
         }
      }

      if (var5) {
         var3 = false;

         try {
            SnitchReporter.snitch(8, (String[])var39.toArray(new String[0]));
         } catch (Exception var32) {
         }
      }

      List var41 = null;

      try {
         var41 = Arrays.asList(((String)Class.forName("java.lang.System").getDeclaredMethod("getProperty", String.class).invoke((Object)null, "java.class.path")).split(";"));
      } catch (Exception var31) {
      }

      ArrayList var44 = new ArrayList();
      Iterator var46 = var41.iterator();
      if (var46.hasNext()) {
         String var49 = (String)var46.next();

         try {
            boolean var51 = var49.contains((new File(Client.class.getProtectionDomain().getCodeSource().getLocation().toURI())).getPath());
            if (!var51 && AuthenticationUtil.getMagicConstant() != 32161752 && !var49.contains(System.getProperty("user.home")) && !var49.contains((new File("")).getAbsolutePath()) && var49.contains(".minecraft\\libraries")) {
               var2 = true;
               var44.add(var49);
            }
         } catch (Exception var30) {
            var2 = true;
         }
      }

      if (var2) {
         SnitchReporter.snitch(5, (String[])var44.toArray(new String[0]));
      }

      if (!var3) {
         SnitchReporter.snitch(7, new String[]{String.valueOf(var4), String.valueOf(var10), String.valueOf(var11), String.valueOf(!var5)});
      }

      if (!var4) {
         try {
            SnitchReporter.snitch(0, (String[])getJvmInputArguments().toArray(new String[0]));
         } catch (Exception var29) {
            return null;
         }
      }

      boolean var47 = var2 || !var3 || !var4 || var5 || !getListForList(var9).isEmpty();
      return new OperationResult(var41, var47);
   }

   public static List getListForList(List var0) {
      String[] var2 = null;
      boolean var3 = !var0.isEmpty();
      ArrayList var4 = new ArrayList();

      try {
         Class var5 = Class.forName("sun.management.ManagementFactoryHelper");
         Field var6 = var5.getDeclaredField("jvm");
         var6.setAccessible(true);
         Class var7 = Class.forName("sun.management.VMManagementImpl");
         Method var8 = var7.getMethod("getVmArguments0");
         var8.setAccessible(true);
         Class var9 = Class.forName("java.lang.reflect.Modifier");
         Method var10 = var9.getMethod("isNative", Integer.TYPE);
         if ((Boolean)var10.invoke((Object)null, var8.getModifiers())) {
            var3 = var10.invoke((Object)null, var8.getModifiers()).equals(true);
         }

         if (var3) {
            var2 = (String[])var8.invoke(var6.get(var7));
         }
      } catch (Exception var11) {
         var3 = false;
         return var4;
      }

      int var13 = var2.length;
      int var14 = 0;
      if (var14 < var13) {
         String var16 = var2[var14];
         if (!var0.contains(var16)) {
            var4.add(var16);
         }

         ++var14;
      }

      return var4;
   }
}
