package exhibition.gui.altmanager;

import client.gui.altmanager.AccountType;
import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import client.gui.altmanager.MicrosoftAccount;
import client.management.NotificationType;
import client.security.MicrosoftOAuthConfig;
import com.mojang.authlib.Agent;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import java.io.IOException;
import java.net.Proxy;
import java.net.URL;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Session;
import org.json.JSONObject;

public final class AltLoginThread extends Thread {
   public AltAccount altAccount;
   public String status;
   public Minecraft mc = Minecraft.getMinecraft();

   public AltLoginThread(AltAccount var1) {
      super("Alt Login Thread");
      this.altAccount = var1;
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      this.status = var10001 + "Waiting...";
   }

   public Session computeSession(String var1, String var2) {
      try {
         YggdrasilAuthenticationService var3 = new YggdrasilAuthenticationService(Proxy.NO_PROXY, "");
         YggdrasilUserAuthentication var4 = (YggdrasilUserAuthentication)var3.createUserAuthentication(Agent.MINECRAFT);
         var4.setUsername(var1);
         var4.setPassword(var2);
         var4.logIn();
         return new Session(var4.getSelectedProfile().getName(), var4.getSelectedProfile().getId().toString(), var4.getAuthenticatedToken(), "mojang");
      } catch (Exception var5) {
         var5.printStackTrace();
         return null;
      }
   }

   public String getText() {
      return this.status;
   }

   public void run() {
      try {
         AccountType var2 = this.altAccount.getAccountType();
         if (var2 == AccountType.MICROSOFT || var2 == AccountType.REFRESH_TOKEN) {
            String var36 = String.valueOf(EnumChatFormatting.AQUA);
            this.status = var36 + "Logging in with Microsoft...";
            NotificationManager.getInstance().postNotification("Logging in", "Logging in to " + this.altAccount.getDisplayName(), 2000L, NotificationType.notificationType_3);

            try {
               String var21 = this.altAccount.getText_3();
               MicrosoftOAuthConfig var23 = var2 == AccountType.MICROSOFT ? MicrosoftOAuthConfig.INSTANCE_3 : MicrosoftOAuthConfig.INSTANCE_2;
               MicrosoftAccount var24 = MicrosoftAccount.computeMicrosoftAccount_2(var21, var23);
               String var25 = var24.getSessionData().getText();
               String var26 = var24.getSessionData().getText_2();
               String var27 = var24.getSessionData().getText_3();
               this.mc.session = new Session(var25, var26, var27, var24.getSessionData().getText_4());
               AltManager.altAccount = this.altAccount;
               this.altAccount.setText(var25);
               if (this.altAccount.getAltStatus().equals(AltStatus.Unchecked) || this.altAccount.getAltStatus().equals(AltStatus.NotWorking)) {
                  this.altAccount.setAltStatus(AltStatus.Working);
               }

               var36 = String.valueOf(EnumChatFormatting.GREEN);
               this.status = var36 + "Logged in. (" + var25 + ")";
               NotificationManager.getInstance().postNotification("Logged in!", "Logged in as " + var25, 2000L, NotificationType.notificationType_4);

               try {
                  Client.getFileManager().getAltFileForClass(Alts.class).save();
               } catch (IOException var15) {
                  var15.printStackTrace();
               }
            } catch (Exception var17) {
               var36 = String.valueOf(EnumChatFormatting.RED);
               this.status = var36 + "Microsoft login failed!";
               this.altAccount.setAltStatus(AltStatus.NotWorking);
               NotificationManager.getInstance().postNotification("Login Failed!", "Failed to login with Microsoft account", 2000L, NotificationType.notificationType_2);
               var17.printStackTrace();

               try {
                  Client.getFileManager().getAltFileForClass(Alts.class).save();
               } catch (IOException var14) {
                  var14.printStackTrace();
               }
            }

            return;
         }

         if (var2 == AccountType.ACCESS_TOKEN) {
            String var33 = String.valueOf(EnumChatFormatting.AQUA);
            this.status = var33 + "Logging in with AccessToken...";
            NotificationManager.getInstance().postNotification("Logging in", "Logging in to " + this.altAccount.getDisplayName(), 2000L, NotificationType.notificationType_3);

            try {
               String var19 = this.altAccount.getText_3();
               var19 = var19.trim();
               HashMap var22 = new HashMap();
               var22.put("Authorization", "Bearer " + var19);
               var22.put("User-Agent", "MojangSharp/0.1");
               var22.put("Charset", "UTF-8");
               var22.put("connection", "keep-alive");
               String var5 = HttpUtil.L(new URL("https://api.minecraftservices.com/minecraft/profile"), var22);
               JSONObject var6 = new JSONObject(var5);
               String var7 = var6.getString("name");
               String var8 = var6.getString("id");
               this.mc.session = new Session(var7, var8, var19, "msa");
               AltManager.altAccount = this.altAccount;
               this.altAccount.setText(var7);
               if (this.altAccount.getAltStatus().equals(AltStatus.Unchecked) || this.altAccount.getAltStatus().equals(AltStatus.NotWorking)) {
                  this.altAccount.setAltStatus(AltStatus.Working);
               }

               var33 = String.valueOf(EnumChatFormatting.GREEN);
               this.status = var33 + "Logged in. (" + var7 + ")";
               NotificationManager.getInstance().postNotification("Logged in!", "Logged in as " + var7, 2000L, NotificationType.notificationType_4);

               try {
                  Client.getFileManager().getAltFileForClass(Alts.class).save();
               } catch (IOException var11) {
                  var11.printStackTrace();
               }
            } catch (Exception var16) {
               var33 = String.valueOf(EnumChatFormatting.RED);
               this.status = var33 + "AccessToken login failed!";
               this.altAccount.setAltStatus(AltStatus.NotWorking);
               NotificationManager.getInstance().postNotification("Login Failed!", "AccessToken may be expired", 2000L, NotificationType.notificationType_2);
               var16.printStackTrace();

               try {
                  Client.getFileManager().getAltFileForClass(Alts.class).save();
               } catch (IOException var10) {
                  var10.printStackTrace();
               }
            }

            return;
         }

         if (this.altAccount.getText_2().contains("@alt.com")) {
            if (Client.altService.isMojangServer()) {
               String var10001 = String.valueOf(EnumChatFormatting.BLUE);
               this.status = var10001 + "Switching to correct service.";
               Client.altService.toggleServer();
            }
         } else if (!Client.altService.isMojangServer()) {
            String var28 = String.valueOf(EnumChatFormatting.BLUE);
            this.status = var28 + "Switching to correct service.";
            Client.altService.toggleServer();
         }

         if (this.altAccount.getText_3().equals("")) {
            this.mc.session = new Session(this.altAccount.getText_2(), "", "", "mojang");
            String var32 = String.valueOf(EnumChatFormatting.GREEN);
            this.status = var32 + "Logged in. (" + this.altAccount.getText_2() + " - offline name)";
            return;
         }

         String var29 = String.valueOf(EnumChatFormatting.AQUA);
         this.status = var29 + "Logging in...";
         NotificationManager.getInstance().postNotification("Logging in", "Logging in to " + this.altAccount.getDisplayName(), 2000L, NotificationType.notificationType_3);
         Session var3 = this.computeSession(this.altAccount.getText_2(), this.altAccount.getText_3());
         if (var3 == null) {
            var29 = String.valueOf(EnumChatFormatting.RED);
            this.status = var29 + "Login failed!";
            if (!this.altAccount.getAltStatus().equals(AltStatus.NotWorking)) {
               this.altAccount.setAltStatus(AltStatus.NotWorking);
            }

            String var4 = this.altAccount.getDisplayName().equals("") ? this.altAccount.getText_2() : this.altAccount.getDisplayName();
            NotificationManager.getInstance().postNotification("Logging Failed!", "Failed logging into " + var4, 2000L, NotificationType.notificationType_2);

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (IOException var13) {
               var13.printStackTrace();
            }
         } else {
            AltManager.altAccount = this.altAccount;
            var29 = String.valueOf(EnumChatFormatting.GREEN);
            this.status = var29 + "Logged in. (" + var3.N() + ")";
            this.altAccount.setText(var3.N());
            this.mc.session = var3;
            if (this.altAccount.getAltStatus().equals(AltStatus.Unchecked) || this.altAccount.getAltStatus().equals(AltStatus.NotWorking)) {
               this.altAccount.setAltStatus(AltStatus.Working);
            }

            NotificationManager.getInstance().postNotification("Logged in!", "Logged in as " + this.altAccount.getDisplayName(), 2000L, NotificationType.notificationType_4);

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (IOException var12) {
               var12.printStackTrace();
            }
         }
      } catch (Exception var18) {
         var18.printStackTrace();
      }

   }

   public void setText(String var1) {
      this.status = var1;
   }
}
