package exhibition.util.security;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class LibraryIntegrityChecker {
   public static Object systemInfo;

   public static Object getVerifiedSystemInfo() {
      try {
         boolean var1 = false;
         List var2 = null;
         Class var3 = Class.forName("oshi.hardware.CentralProcessor");
         Class var4 = Class.forName("java.security.ProtectionDomain");
         Object var5 = var4.getMethod("getCodeSource").invoke(Class.class.getMethod("getProtectionDomain").invoke(var3));
         Class var6 = Class.forName("java.security.CodeSource");
         var6.getMethod("getLocation").invoke(var5);
         File var7 = new File(((URL)var6.getMethod("getLocation").invoke(var5)).toURI());
         Class var8 = Class.forName("java.security.MessageDigest");
         String var9 = "libraries/com/github/oshi/oshi-core/5.7.0/oshi-core-5.7.0.jar";
         Object var10 = var8.getMethod("getInstance", String.class).invoke((Object)null, "SHA-256");

         try {
            FileInputStream var11 = new FileInputStream(var7);

            try {
               byte[] var12 = new byte[4096];
               int var13;
               if ((var13 = ((InputStream)var11).read(var12)) > 0) {
                  var8.getMethod("update", byte[].class, Integer.TYPE, Integer.TYPE).invoke(var10, var12, 0, var13);
               }
            } catch (Throwable var21) {
               try {
                  ((InputStream)var11).close();
               } catch (Throwable var20) {
                  var21.addSuppressed(var20);
               }

               throw var21;
            }

            ((InputStream)var11).close();
         } catch (Exception var22) {
            SnitchReporter.snitch(18, new String[]{var7.getAbsolutePath()});
         }

         String var24 = (String)Class.forName("javax.xml.bind.DatatypeConverter").getMethod("printHexBinary", byte[].class).invoke((Object)null, (byte[])var8.getMethod("digest").invoke(var10));
         if ((new File(var9)).exists() && var7.getAbsolutePath().equals((new File(var9)).getAbsolutePath())) {
            if (Integer.valueOf("1656719637").equals(var24.hashCode())) {
               Class var25 = Class.forName("sun.management.ManagementFactoryHelper");
               Field var26 = var25.getDeclaredField("jvm");
               var26.setAccessible(true);
               Class var14 = Class.forName("sun.management.VMManagementImpl");
               Method var15 = var14.getMethod("getVmArguments0");
               var15.setAccessible(true);
               Class var16 = Class.forName("java.lang.reflect.Modifier");
               Method var17 = var16.getMethod("isNative", Integer.TYPE);
               if ((Boolean)var17.invoke((Object)null, var15.getModifiers())) {
                  var1 = var17.invoke((Object)null, var15.getModifiers()).equals(true);
               }

               if (var1) {
                  var2 = Arrays.asList((String[])var15.invoke(var26.get(var14)));
               }

               Iterator var18 = var2.iterator();
               if (var18.hasNext()) {
                  String var19 = (String)var18.next();
                  if (var19.equalsIgnoreCase("-XX:+DisableAttachMechanism")) {
                     return systemInfo == null ? (systemInfo = Class.forName("java.lang.Class").getMethod("newInstance").invoke(Class.forName("oshi.SystemInfo"))) : systemInfo;
                  }
               }

               return null;
            }

            SnitchReporter.snitch(17, new String[]{var24, "" + var24.hashCode()});
         }

         SnitchReporter.snitch(16, new String[]{var7.getAbsolutePath(), (new File(var9)).getAbsolutePath(), var24});
      } catch (Exception var23) {
         var23.printStackTrace();
         SnitchReporter.snitch(15, new String[]{var23.getMessage()});
      }

      return null;
   }
}
