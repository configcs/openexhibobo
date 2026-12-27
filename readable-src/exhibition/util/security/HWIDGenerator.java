package exhibition.util.security;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class HWIDGenerator {
   public static final String text = ".Lowendtalkaaum";
   public static final int VALUE = 128;
   public File file;
   public String text_2;

   public HWIDGenerator(File var1) {
      this.file = var1;
      if (!var1.exists()) {
         var1.mkdirs();
      }

      this.text_2 = this.getString_3();
   }

   public String getString_3() {
      File var1 = new File(this.file, ".Lowendtalkaaum");

      try {
         if (var1.exists()) {
            String var2 = new String(Files.readAllBytes(var1.toPath()), StandardCharsets.UTF_8);
            if (var2.length() == 128 && var2.matches("[a-zA-Z0-9]{128}")) {
               return var2;
            }

            System.out.println("[HWID] Invalid random ID file, regenerating...");
         }

         String var6 = this.computeString(128);
         Files.write(var1.toPath(), var6.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);

         try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
               Runtime.getRuntime().exec("attrib +H \"" + var1.getAbsolutePath() + "\"");
            }
         } catch (Exception var4) {
         }

         System.out.println("[HWID] Generated new random ID");
         return var6;
      } catch (Exception var5) {
         System.err.println("[HWID] Failed to handle random ID file: " + var5.getMessage());
         return this.computeString(128);
      }
   }

   public String computeString(int var1) {
      String var3 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
      SecureRandom var4 = new SecureRandom();
      StringBuilder var5 = new StringBuilder(var1);
      int var6 = 0;
      if (var6 < var1) {
         var5.append(var3.charAt(var4.nextInt(var3.length())));
         ++var6;
      }

      return var5.toString();
   }

   public List getList() {
      ArrayList var1 = new ArrayList();
      String var2 = this.getString_4();
      if (var2 != null && !var2.isEmpty()) {
         var1.add(var2);
      }

      String var3 = this.getString_5();
      if (var3 != null && !var3.isEmpty()) {
         var1.add(var3);
      }

      var2 = this.getString_6();
      if (var2 != null && !var2.isEmpty()) {
         var1.add(var2);
      }

      var2 = this.getString_7();
      if (var2 != null && !var2.isEmpty()) {
         var1.add(var2);
      }

      var2 = this.getString_8();
      if (var2 != null && !var2.isEmpty()) {
         var1.add(var2);
      }

      var2 = this.getString_9();
      if (var2 != null && !var2.isEmpty()) {
         var1.add(var2);
      }

      return var1;
   }

   public String getString_4() {
      try {
         String var1 = "powershell.exe -Command \"Get-CimInstance -ClassName Win32_NetworkAdapter | Where-Object { $_.PhysicalAdapter -eq $true -and $_.MACAddress -ne $null } | Select-Object -First 1 -ExpandProperty MACAddress\"";
         Process var2 = Runtime.getRuntime().exec(var1);
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         String var4 = var3.readLine();
         var3.close();
         var2.waitFor();
         if (var4 != null && !var4.isEmpty()) {
            return var4.trim().replace(":", "").replace("-", "");
         }
      } catch (Exception var5) {
      }

      return null;
   }

   public String getString_5() {
      try {
         String var1 = "powershell.exe -Command \"Get-CimInstance -Class Win32_ComputerSystemProduct | Select-Object -ExpandProperty UUID\"";
         Process var2 = Runtime.getRuntime().exec(var1);
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         String var4 = var3.readLine();
         var3.close();
         var2.waitFor();
         if (var4 != null && !var4.isEmpty()) {
            return var4.trim().replace("-", "");
         }
      } catch (Exception var5) {
      }

      return null;
   }

   public String getString_6() {
      try {
         Process var2 = Runtime.getRuntime().exec("wmic nic where \"NetConnectionStatus=2\" get MACAddress");
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         boolean var5 = false;

         String var4;
         while((var4 = var3.readLine()) != null) {
            var4 = var4.trim();
            if (!var4.isEmpty()) {
               if (!var5) {
                  var5 = true;
               }

               if (var4.matches("[0-9A-Fa-f:]+") && !var4.equals("00:00:00:00:00:00")) {
                  var3.close();
                  var2.destroy();
                  return var4.replace(":", "").replace("-", "");
               }
            }
         }

         var3.close();
         var2.waitFor();
      } catch (Exception var6) {
      }

      return null;
   }

   public String getString_7() {
      try {
         Process var2 = Runtime.getRuntime().exec("ip link");
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         String var5 = null;

         String var4;
         while((var4 = var3.readLine()) != null) {
            var4 = var4.trim();
            if (var4.contains(":") && !var4.contains("lo:")) {
               String[] var6 = var4.split(":");
               if (var6.length > 1) {
                  var5 = var6[1].trim();
               }
            }

            if (var4.contains("link/ether") && var5 != null) {
               String[] var11 = var4.split("\\s+");
               int var7 = 0;
               if (var7 < var11.length - 1) {
                  if (var11[var7].equals("link/ether")) {
                     String var8 = var11[var7 + 1].replace(":", "");
                     var3.close();
                     var2.destroy();
                     return var8;
                  }

                  ++var7;
               }
               break;
            }
         }

         var3.close();
         var2.waitFor();
      } catch (Exception var9) {
      }

      return null;
   }

   public String getString_8() {
      try {
         Process var2 = Runtime.getRuntime().exec("ifconfig");
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         String var5 = null;

         String var4;
         while((var4 = var3.readLine()) != null) {
            var4 = var4.trim();
            if (var4.matches("^[a-z0-9]+:.*") && !var4.startsWith("lo0:")) {
               var5 = var4.split(":")[0];
            }

            if (var4.contains("ether") && var5 != null) {
               String[] var6 = var4.split("\\s+");
               int var7 = 0;
               if (var7 < var6.length - 1) {
                  if (var6[var7].equals("ether")) {
                     String var8 = var6[var7 + 1].replace(":", "");
                     var3.close();
                     var2.destroy();
                     return var8;
                  }

                  ++var7;
               }
               break;
            }
         }

         var3.close();
         var2.waitFor();
      } catch (Exception var9) {
      }

      return null;
   }

   public String getString_9() {
      try {
         Process var1 = Runtime.getRuntime().exec("settings get secure android_id");
         BufferedReader var2 = new BufferedReader(new InputStreamReader(var1.getInputStream()));
         String var3 = var2.readLine();
         var2.close();
         var1.waitFor();
         if (var3 != null && !var3.isEmpty()) {
            return var3.trim();
         }
      } catch (Exception var4) {
      }

      return null;
   }

   public String computeString(String var1) {
      try {
         MessageDigest var3 = MessageDigest.getInstance("SHA-256");
         byte[] var4 = var3.digest(var1.getBytes(StandardCharsets.UTF_8));
         StringBuilder var5 = new StringBuilder();
         int var7 = var4.length;
         int var8 = 0;
         if (var8 < var7) {
            byte var9 = var4[var8];
            String var10 = Integer.toHexString(255 & var9);
            if (var10.length() == 1) {
               var5.append('0');
            }

            var5.append(var10);
            ++var8;
         }

         return var5.toString();
      } catch (Exception var11) {
         var11.printStackTrace();
         return var1;
      }
   }

   public String getString() {
      StringBuilder var2 = new StringBuilder();
      List var3 = this.getList();
      Iterator var4 = var3.iterator();
      if (var4.hasNext()) {
         String var5 = (String)var4.next();
         var2.append(var5);
      }

      var2.append(this.text_2);
      var2.append(this.computeString(this.text_2));
      String var6 = this.computeString(var2.toString());
      System.out.println("[HWID] Generated HWID: " + var6.substring(0, 16) + "...");
      return var6;
   }

   public String getString_2() {
      return this.getString();
   }

   public static void main(String[] var0) {
      File var1 = new File(System.getProperty("user.home"), ".minecraft");
      HWIDGenerator var2 = new HWIDGenerator(var1);
      System.out.println("HWID: " + var2.getString());
   }
}
