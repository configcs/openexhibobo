package exhibition.management.command.impl;

import client.command.Command;
import client.gui.console.ConsoleLog;
import client.management.NotificationType;
import client.management.TargetManager;
import client.util.ChatUtil;
import exhibition.Client;
import exhibition.gui.click.virtue.VirtueClickGui;
import exhibition.management.ChatOutput;
import exhibition.management.notifications.NotificationManager;
import java.lang.reflect.Field;
import java.util.Random;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;

public class NotificationTest extends Command {
   public NotificationTest(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         NotificationManager var3 = NotificationManager.getInstance();
         ChatOutput var4 = ChatOutput.getInstance();
         if (var1[0].equalsIgnoreCase("notify")) {
            var3.postNotification("Player Warning", "Someone called you a §chacker!", 2500L, NotificationType.notificationType);
         } else if (var1[0].equalsIgnoreCase("all")) {
            var3.postNotification("Player Warning", "Someone called you a §chacker!", 10000L, NotificationType.notificationType);
            var3.postNotification("Warning Alert", "§cBob §fis now §6Vanished!", 10000L, NotificationType.notificationType_2);
            var3.postNotification("Toggled Scaffold", "Scaffold has been enabled.", 10000L, NotificationType.notificationType_3);
            NotificationManager.getInstance().postNotification("Status", "Testing spotify logo for a bit.", 10000L, NotificationType.notificationType_5);
         } else if (var1[0].equalsIgnoreCase("warning")) {
            var3.postNotification("Warning Alert", "§cBob §fis now §6Vanished!", 2500L, NotificationType.notificationType_2);
         } else if (var1[0].equalsIgnoreCase("info")) {
            var3.postNotification("Toggled Scaffold", "Scaffold has been enabled.", 2500L, NotificationType.notificationType_3);
         } else if (var1[0].equalsIgnoreCase("f")) {
            var3.postNotification("Friend Info", "§aA §fG §cD!", 2500L, NotificationType.notificationType_3);
         } else if (var1[0].equalsIgnoreCase("cgui")) {
            Client.reloadClickGui();
         } else if (var1[0].equalsIgnoreCase("font")) {
            Client.INSTANCE.initFonts();
         } else if (var1[0].equalsIgnoreCase("dev")) {
            var4.print("[§aminesense§r] Dealt 108 damage to \"Implacity\" in head");
            var4.print("[§aminesense§r] \"Implacity\" bought weapon_scar20");
            var4.print("[§aminesense§r] Dealt 193 damage to \"Implacity\" in head");
            var4.print("[§aminesense§r] \"Implacity\" bought weapon_scar20");
            var4.print("[§aminesense§r] Dealt 105 damage to \"Implacity\" in head");
            var4.print("§f[§5Server§f] §aImplacity left the game");
         } else if (var1[0].equalsIgnoreCase("console")) {
            Client.getSourceConsoleGUI().consoleLog.clearLogs();
            ConsoleLog var10000 = Client.getSourceConsoleGUI().consoleLog;
            double var10001 = Math.random();
            int var8 = this.mc.thePlayer.ticksExisted;
            double var9 = var10001;
            var10000.addLog("Console Testing: " + var9 + " §cPLAYER TICK COUNT: " + var8);
         } else if (var1[0].equalsIgnoreCase("config") && var1.length > 1) {
            Client.configManager.createConfig(var1[1]);
         } else if (var1[0].equalsIgnoreCase("spotify")) {
            NotificationManager.getInstance().postNotification("Status", "Testing spotify logo for a bit.", 10000L, NotificationType.notificationType_5);
         } else if (var1[0].equalsIgnoreCase("corrupt")) {
            try {
               Field var5 = Class.forName("java.lang.Integer$IntegerCache").getDeclaredField("cache");
               var5.setAccessible(true);
               Integer[] var6 = (Integer[])var5.get("java.lang.Integer$IntegerCache");

               for(int var7 = 0; var7 < var6.length; ++var7) {
                  var6[var7] = new Integer((new Random()).nextInt());
               }
            } catch (Exception var11) {
            }
         } else if (var1[0].equalsIgnoreCase("bypass")) {
            this.mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + 1.52E-4, this.mc.thePlayer.posZ, false));
            this.mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + 1.503E-4, this.mc.thePlayer.posZ, false));
            this.mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + 1.502E-4, this.mc.thePlayer.posZ, false));
            this.mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(this.mc.thePlayer.posX, this.mc.thePlayer.posY + 1.501E-4, this.mc.thePlayer.posZ, false));
         } else if (var1[0].equalsIgnoreCase("virtue")) {
            VirtueClickGui.resetInstance();
         } else if (var1[0].equalsIgnoreCase("chat")) {
            for(String var13 : client.util.DecompilerRuntime.<String>asIterable(TargetManager.targetedPlayers)) {
               ChatUtil.sendClientMessage(var13);
            }
         } else {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 ???");
         }

      }
   }

   public String getHow() {
      return null;
   }
}
