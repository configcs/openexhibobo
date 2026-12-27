package net.minecraft.client.gui;

import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import client.management.DiscordRpcManager;
import client.management.NotificationType;
import client.misc.StringPair;
import client.module.misc.BanStatsAlert;
import client.network.IpCheckThread;
import client.util.security.AuthServer;
import exhibition.Client;
import exhibition.gui.altmanager.AltLoginThread;
import exhibition.gui.altmanager.Alts;
import exhibition.gui.altmanager.GuiAltManager;
import exhibition.gui.generators.handlers.altening.AlteningGenHandler;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.IPUtil;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;

public class GuiDisconnected extends GuiScreen {
   public String reason;
   public IChatComponent message;
   public List multilineMessage;
   public final GuiScreen parentScreen;
   public int Z;
   public final long o;
   public final long q;

   public GuiDisconnected(GuiScreen var1, String var2, IChatComponent var3) {
      this.parentScreen = var1;
      this.reason = I18n.format(var2, new Object[0]);
      this.message = var3;
      boolean var5 = false;
      String var6 = "";
      if (Client.sessionTicks != -1L) {
         this.o = Client.sessionTicks * 50L;
         Client.sessionTicks = -1L;
         var6 = var6 + "Lasted: " + this.Q(this.o, false);
      } else {
         this.o = -1L;
      }

      if (Client.sessionStartTime != -1L) {
         this.q = System.currentTimeMillis() - Client.sessionStartTime;
         Client.sessionStartTime = -1L;
         var6 = var6 + "/" + this.Q(this.q, false);
      } else {
         this.q = -1L;
      }

      BanStatsAlert var7 = (BanStatsAlert)Client.getModuleManager().getObjectForClass(BanStatsAlert.class);
      if (var7.isEnabled() && this.o != -1L) {
         var6 = var6 + " Bans: " + var7.cumulativeBanDelta;
      }

      DiscordRpcManager.updatePresence("Disconnect Screen", var6);
      String var8 = this.message.getUnformattedText();
      String var9 = this.Q(this.o, true);
      String var10 = "Permanent";
      if (var8.contains("WATCHDOG")) {
         String var10000 = "Watchdog";
      } else if (!var8.toLowerCase().contains("compromised") && !var8.toLowerCase().contains("alert")) {
         String var35 = "Staff Ban";
      } else {
         String var34 = "Security Alert";
      }

      String var12 = Client.getAuthenticatedUser().getForumUsername();
      if (var8.split("\n")[0].contains("temporarily banned for")) {
         for(AltAccount var14 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
            if (var14.getDisplayName() != null && var14.getDisplayName().equals(Minecraft.getMinecraft().session.N()) || var14.getText_2().equals(Minecraft.getMinecraft().session.N())) {
               String var15 = var8.split("\n")[0].replace("\n", "");
               long var16 = 0L;
               String var18 = var15.substring(31).replace(" from this server!", "");
               String[] var19 = var15.substring(31).replace(" from this server!", "").split(" ");
               var10 = var18.replace(" from this server!", "");

               for(String var23 : var19) {
                  if (var23.length() != 0) {
                     String var24 = var23.substring(var23.length() - 1);
                     long var25 = Long.parseLong(var23.substring(0, var23.length() - 1));
                     switch (var24) {
                        case "d":
                           var16 += var25 * 86400000L;
                           break;
                        case "h":
                           var16 += var25 * 3600000L;
                           break;
                        case "m":
                           var16 += var25 * 60000L;
                           break;
                        case "s":
                           var16 += var25 * 1000L;
                     }
                  }
               }

               long var33 = System.currentTimeMillis() + var16;
               var14.setTime(var33);
               var14.setAltStatus(AltStatus.TempBan);
               NotificationManager var36 = NotificationManager.getInstance();
               String var10002 = var14.getDisplayName();
               var36.postTyped("Temp Banned Account", var10002 + " has been marked §6Temp Banned§r for " + TimeUnit.MILLISECONDS.toDays(var16) + " days!", NotificationType.notificationType);
               var5 = true;
               break;
            }
         }
      } else if (var8.split("\n")[0].contains("permanently banned from this server")) {
         for(AltAccount var32 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
            if (var32.getDisplayName().equals(Minecraft.getMinecraft().session.N()) || var32.getText_2().equals(Minecraft.getMinecraft().session.N())) {
               var32.setAltStatus(AltStatus.Banned);
               NotificationManager.getInstance().postTyped("Banned Account", var32.getDisplayName() + " has been marked §cBanned§r!", NotificationType.notificationType_2);
               var5 = true;
               break;
            }
         }
      }

      if (var5) {
         try {
            Client.getFileManager().getAltFileForClass(Alts.class).save();
         } catch (IOException var29) {
            var29.printStackTrace();
         }
      }

      if (var8.contains("bann")) {
         (new Thread(IPUtil::reportBannedIp)).start();
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
   }

   public void initGui() {
      this.buttonList.clear();
      this.multilineMessage = this.fontRendererObj.listFormattedStringToWidth(this.message.getFormattedText(), this.width - 50);
      this.Z = this.multilineMessage.size() * this.fontRendererObj.FONT_HEIGHT;
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT, I18n.format("gui.toMenu", new Object[0])));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 25, 100, 20, "Reconnect"));
      this.buttonList.add(new GuiButton(2, this.width / 2, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 50, 100, 20, "Delete Alt"));
      this.buttonList.add(new GuiButton(3, this.width / 2, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 25, 100, 20, "Random Alt"));
      this.buttonList.add(new GuiButton(4, this.width / 2 + 100, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 25, 100, 20, "Random Unbanned"));
      this.buttonList.add(new GuiButton(6, this.width / 2 + 100, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT, 100, 20, "Check IP"));
      if (!Client.altService.isMojangServer()) {
         this.buttonList.add(new GuiButton(8, this.width / 2 - 200, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 25, 100, 20, "Generate Alt"));
      }

      if (!this.message.getUnformattedText().split("\n")[0].contains("permanently banned from this server")) {
         this.buttonList.add(new GuiButton(5, this.width / 2 + 100, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 50, 100, 20, "Set Banned"));
      }

      this.buttonList.add(new GuiButton(7, this.width / 2 - 200, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT, 100, 20, "Alt Manager"));
      if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
         this.buttonList.add(new GuiButton(5, this.width / 2 + 100, this.height / 2 + this.Z / 2 + this.fontRendererObj.FONT_HEIGHT + 50, 100, 20, "Set Banned"));
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (var1.id == 1) {
         try {
            GuiMultiplayer var3 = (GuiMultiplayer)this.parentScreen;
            var3.g();
         } catch (Exception var12) {
            var12.printStackTrace();
         }
      } else if (var1.id == 2) {
         for(AltAccount var4 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
            if (var4.getText_2().equalsIgnoreCase(Minecraft.getMinecraft().session.N()) || var4.getDisplayName().equalsIgnoreCase(Minecraft.getMinecraft().session.N())) {
               NotificationManager.getInstance().postTyped("Removed Alt", var4.getText_2() + " has been removed from manager!", NotificationType.notificationType_2);
               AltManager.alts.remove(var4);
               break;
            }
         }

         try {
            Client.getFileManager().getAltFileForClass(Alts.class).save();
         } catch (Exception var11) {
         }
      } else if (var1.id == 3) {
         Random var14 = new Random();
         if (AltManager.alts.isEmpty()) {
            return;
         }

         List var17 = (List)AltManager.alts.stream().filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isValidForAltService()).collect(Collectors.toList());
         AltAccount var5 = (AltAccount)var17.get(var14.nextInt(var17.size()));

         try {
            if (!var5.isValidForAltService()) {
               if (!Client.altService.toggleServer()) {
                  NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
                  return;
               }

               if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
                  Client.sSLVerification.enableTrustAll();
               } else {
                  Client.sSLVerification.restoreDefaultSsl();
               }

               NotificationManager.getInstance().postTyped("Swapped Service", "Logging in with " + Client.altService.getAuthServer().getText_2(), NotificationType.notificationType_4);
            }

            (new AltLoginThread(var5)).start();
         } catch (Exception var10) {
         }
      } else if (var1.id == 4 && !AltManager.alts.isEmpty()) {
         List var16 = AltManager.alts;
         Random var19 = new Random();
         List var20 = (List)var16.stream().filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isNotBanned()).filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isValidForAltService()).filter((java.lang.Object p0) -> GuiDisconnected.lambda$actionPerformed$0(((client.gui.altmanager.AltAccount) p0))).collect(Collectors.toList());
         if (var20.isEmpty()) {
            NotificationManager.getInstance().postTyped("No Unbanned Alts", "Looks like you're all out of alts!", NotificationType.notificationType);
            return;
         }

         AltAccount var6 = (AltAccount)var20.get(var19.nextInt(var20.size()));
         if (!var6.isValidForAltService()) {
            if (!Client.altService.toggleServer()) {
               NotificationManager.getInstance().postTyped("ERROR", "Error switching auth service!", NotificationType.notificationType_2);
               return;
            }

            if (Client.altService.getAuthServer() == AuthServer.authServer_2) {
               Client.sSLVerification.enableTrustAll();
            } else {
               Client.sSLVerification.restoreDefaultSsl();
            }
         }

         try {
            (new AltLoginThread(var6)).start();
         } catch (Exception var9) {
         }
      } else if (var1.id == 5) {
         for(AltAccount var18 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
            if (var18.getText_2().equalsIgnoreCase(Minecraft.getMinecraft().session.N()) || var18.getDisplayName().equalsIgnoreCase(Minecraft.getMinecraft().session.N())) {
               var18.setAltStatus(AltStatus.Banned);
               NotificationManager.getInstance().postTyped("Banned Account", var18.getDisplayName() + " has been marked §cBanned§r!", NotificationType.notificationType);
               break;
            }
         }

         try {
            Client.getFileManager().getAltFileForClass(Alts.class).save();
         } catch (Exception var8) {
         }
      } else if (var1.id == 6) {
         (new IpCheckThread()).start();
      } else if (var1.id == 7) {
         this.mc.displayGuiScreen(new GuiAltManager(this));
      } else if (var1.id == 8) {
         (new Thread(GuiDisconnected::lambda$actionPerformed$1)).start();
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.reason, this.width / 2, this.height / 2 - this.Z / 2 - this.fontRendererObj.FONT_HEIGHT * 2, 11184810);
      int var5 = this.height / 2 - this.Z / 2;
      if (this.multilineMessage != null) {
         for(String var7 : client.util.DecompilerRuntime.<String>asIterable(this.multilineMessage)) {
            this.drawCenteredString(this.fontRendererObj, var7, this.width / 2, var5, 16777215);
            var5 += this.fontRendererObj.FONT_HEIGHT;
         }
      }

      StringBuilder var11 = new StringBuilder(Minecraft.getMinecraft().session.N());

      for(AltAccount var8 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
         if (var8.getDisplayName().contentEquals(var11)) {
            if (var8.getAltStatus() == AltStatus.Banned) {
               var11.insert(0, "§c");
            } else if (var8.getAltStatus() == AltStatus.TempBan) {
               var11.insert(0, "§6");
            }
         }
      }

      String var13 = "Current Alt: " + String.valueOf(var11);
      this.fontRendererObj.drawStringWithShadow(var13, (double)((float)this.width / 2.0F - (float)this.fontRendererObj.getStringWidthCached(var13) - 5.0F), (double)((float)this.height / 2.0F + (float)this.Z / 2.0F + (float)this.fontRendererObj.FONT_HEIGHT + 50.0F), -1);
      String var14 = "Unbanned Alts: " + AltManager.alts.stream().filter((java.lang.Object p0) -> ((client.gui.altmanager.AltAccount) p0).isNotBanned()).count();
      this.fontRendererObj.drawStringWithShadow(var14, (double)((float)this.width / 2.0F - (float)this.fontRendererObj.getStringWidthCached(var13) / 2.0F - (float)this.fontRendererObj.getStringWidthCached(var14) / 2.0F - 5.0F), (double)((float)this.height / 2.0F + (float)this.Z / 2.0F + (float)this.fontRendererObj.FONT_HEIGHT + 62.0F), -1);
      if (this.o != -1L && this.message.getUnformattedText().contains("ban")) {
         String var9 = "Playtime: " + this.Q(this.o, true) + " / " + this.Q(this.q, true);
         this.fontRendererObj.drawStringWithShadow(var9, (double)this.width / (double)2.0F - (double)this.fontRendererObj.getStringWidthCached(var9) / (double)2.0F, (double)12.0F, -1);
      }

      BanStatsAlert var15 = (BanStatsAlert)Client.getModuleManager().getObjectForClass(BanStatsAlert.class);
      if (var15.isEnabled() && this.o != -1L) {
         String var10 = "Bans since connect: " + var15.cumulativeBanDelta;
         this.fontRendererObj.drawStringWithShadow(var10, (double)this.width / (double)2.0F - (double)this.fontRendererObj.getStringWidthCached(var10) / (double)2.0F, (double)22.0F, -1);
      }

      super.drawScreen(var1, var2, var3);
   }

   public String Q(long var1, boolean var3) {
      long var4 = var1 / 1000L % 60L;
      long var6 = var1 / 60000L % 60L;
      long var8 = var1 / 3600000L % 24L;
      long var10 = var1 / 86400000L;
      StringBuilder var12 = new StringBuilder();
      if (var10 > 0L) {
         var12.append(var10).append("d").append(var3 ? " " : "");
      }

      if (var8 > 0L) {
         var12.append(var8).append("h").append(var3 ? " " : "");
      }

      if (var6 > 0L) {
         var12.append(var6).append("m").append(var3 ? " " : "");
      }

      if (var4 >= 0L && (var3 || var8 == 0L)) {
         var12.append(var4).append("s");
      }

      return var12.toString();
   }

   public static void lambda$actionPerformed$1() {
      AlteningGenHandler var1 = Client.alteningGenHandler;
      String var2 = var1.getText_3();
      if (var2 != null && !var2.equals("") && var2.startsWith("api-") && var2.length() == 18) {
         if (var1.getAlteningAlt() == null) {
            var1.setAlteningAlt(var1.getAlteningAlt_2());
         }

         if (var1.getAlteningAlt().isLimitReached()) {
            NotificationManager.getInstance().postNotification("Error Generating Alt", "You have reached your daily limit!", 1000L, NotificationType.notificationType_2);
         } else {
            if (var1.getAlteningAlt().hasValidLicense()) {
               StringPair var3 = var1.getStringPair();
               if (var3 == null) {
                  NotificationManager.getInstance().postNotification("Error Generating Alt", "Could not generate alt!", 1000L, NotificationType.notificationType_2);
               } else {
                  NotificationManager.getInstance().postNotification("Generated Alt", "Username: " + var3.getText(), 1000L, NotificationType.notificationType_4);
                  (new AltLoginThread(new AltAccount(var3.getText_2(), "password", var3.getText(), AltStatus.Working))).start();
               }
            } else {
               NotificationManager.getInstance().postNotification("Error Generating Alt", "You do not have a subscription!", 1000L, NotificationType.notificationType_2);
            }

         }
      } else {
         NotificationManager.getInstance().postNotification("Invalid Key", "Please set your Altening key in the Alt Manager.", 1000L, NotificationType.notificationType_2);
      }
   }

   public static boolean lambda$actionPerformed$0(AltAccount var0) {
      return !var0.isFavorite();
   }
}
