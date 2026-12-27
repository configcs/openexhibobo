package net.minecraft.client.multiplayer;

import java.net.IDN;
import java.util.Hashtable;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;

public class ServerAddress {
   public final String ipAddress;
   public final int serverPort;

   public ServerAddress(String var1, int var2) {
      this.ipAddress = var1;
      this.serverPort = var2;
   }

   public String getIP() {
      return IDN.toASCII(this.ipAddress);
   }

   public int getPort() {
      return this.serverPort;
   }

   public static ServerAddress fromString(String var0) {
      if (var0 == null) {
         return null;
      } else {
         String[] var2 = var0.split(":");
         if (var0.startsWith("[")) {
            int var3 = var0.indexOf("]");
            if (var3 > 0) {
               String var4 = var0.substring(1, var3);
               String var5 = var0.substring(var3 + 1).trim();
               if (var5.startsWith(":") && var5.length() > 0) {
                  var5 = var5.substring(1);
                  var2 = new String[]{var4, var5};
               } else {
                  var2 = new String[]{var4};
               }
            }
         }

         if (var2.length > 2) {
            var2 = new String[]{var0};
         }

         String var6 = var2[0];
         int var7 = var2.length > 1 ? parseIntWithDefault(var2[1], 25565) : 25565;
         if (var7 == 25565) {
            String[] var9 = getServerAddress(var6);
            var6 = var9[0];
            var7 = parseIntWithDefault(var9[1], 25565);
         }

         return new ServerAddress(var6, var7);
      }
   }

   public static String[] getServerAddress(String var0) {
      try {
         String var1 = "com.sun.jndi.dns.DnsContextFactory";
         Class.forName("com.sun.jndi.dns.DnsContextFactory");
         Hashtable var2 = new Hashtable();
         var2.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
         var2.put("java.naming.provider.url", "dns:");
         var2.put("com.sun.jndi.dns.timeout.retries", "1");
         InitialDirContext var3 = new InitialDirContext(var2);
         Attributes var4 = var3.getAttributes("_minecraft._tcp." + var0, new String[]{"SRV"});
         String[] var5 = var4.get("srv").get().toString().split(" ", 4);
         return new String[]{var5[3], var5[2]};
      } catch (Throwable var6) {
         return new String[]{var0, Integer.toString(25565)};
      }
   }

   public static int parseIntWithDefault(String var0, int var1) {
      try {
         return Integer.parseInt(var0.trim());
      } catch (Exception var3) {
         return var1;
      }
   }
}
