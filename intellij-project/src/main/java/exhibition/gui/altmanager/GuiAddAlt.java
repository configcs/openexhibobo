package exhibition.gui.altmanager;

import client.gui.altmanager.AccountType;
import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltAuthenticationThread;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import client.gui.altmanager.MicrosoftAccount;
import client.gui.altmanager.MicrosoftAddAltHandler;
import client.gui.component.CustomTextField;
import client.management.AccountData;
import client.management.NotificationType;
import client.security.MicrosoftAuthenticator;
import client.security.MicrosoftOAuthConfig;
import client.security.MicrosoftOAuthServer;
import client.util.ArchiveUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.Client;
import exhibition.gui.screen.PanoramaScreen;
import exhibition.management.notifications.NotificationManager;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Session;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.lwjgl.input.Keyboard;

public class GuiAddAlt extends PanoramaScreen {
   public final GuiAltManager guiAltManager;
   public CustomTextField customTextField;
   public String statusText;
   public GuiTextField guiTextField;
   public GuiTextField guiTextField_2;
   public MicrosoftOAuthServer microsoftOAuthServer;

   GuiAddAlt(GuiAltManager var1) {
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      this.statusText = var10001 + "Idle...";
      this.guiAltManager = var1;
   }

   public void actionPerformed(GuiButton var1) {
      switch (var1.id) {
         case 0:
            if (this.guiTextField.getText().contains("@alt.com")) {
               this.customTextField.setText("password");
            }

            AltAuthenticationThread var33 = new AltAuthenticationThread(this, this.guiTextField.getText(), this.customTextField.getTextWithoutSpaces());
            var33.start();
            break;
         case 1:
            this.mc.displayGuiScreen(this.guiAltManager);
            break;
         case 2:
            String var32;
            try {
               var32 = (String)Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            } catch (Exception var25) {
               break;
            }

            if (var32.contains(":")) {
               String[] var37 = var32.split(":");
               this.guiTextField.setText(var37[0]);
               this.customTextField.setText(var37[1]);
            }
            break;
         case 3:
            try {
               if (this.microsoftOAuthServer != null && this.microsoftOAuthServer.isRunning()) {
                  this.microsoftOAuthServer.stop(true);
               }

               this.microsoftOAuthServer = MicrosoftAccount.computeMicrosoftOAuthServer(new MicrosoftAddAltHandler(this), MicrosoftOAuthConfig.INSTANCE_3);
            } catch (Exception var24) {
               var24.printStackTrace();
               String var55 = String.valueOf(EnumChatFormatting.RED);
               this.statusText = var55 + "Error: " + var24.getMessage();
            }
            break;
         case 4:
            try {
               String var30;
               if (this.guiTextField_2.getText().isEmpty()) {
                  JOptionPane var35 = new JOptionPane("Access Token");
                  var35.setWantsInput(true);
                  JDialog var39 = var35.createDialog("Access Token Login");
                  var39.setAlwaysOnTop(true);
                  var39.setVisible(true);
                  var39.dispose();
                  var30 = (String)var35.getInputValue();
               } else {
                  var30 = this.guiTextField_2.getText();
               }

               if (!Objects.equals(var30, "") && var30 != null) {
                  var30 = var30.trim();
                  HttpURLConnection var36 = (HttpURLConnection)(new URL("https://api.minecraftservices.com/minecraft/profile/")).openConnection();
                  var36.setRequestProperty("Content-type", "application/json");
                  var36.setRequestProperty("Authorization", "Bearer " + var30);
                  var36.setDoOutput(true);
                  JsonObject var40 = (new JsonParser()).parse(IOUtils.toString(var36.getInputStream())).getAsJsonObject();
                  String var42 = var40.get("name").getAsString();
                  String var43 = var40.get("id").getAsString();
                  if (!isAccountValid(var30)) {
                     NotificationManager.getInstance().postNotification("Failed", "Account check failed!", 2000L, NotificationType.notificationType_2);
                     String var53 = String.valueOf(EnumChatFormatting.RED);
                     this.statusText = var53 + "Account check failed!";
                  } else {
                     AltAccount var44 = new AltAccount(var42, var30, var42, AltStatus.Working, -1L, AccountType.ACCESS_TOKEN);
                     AltManager.alts.add(var44);
                     Session var45 = new Session(var42, var43, var30, "msa");
                     this.mc.session = var45;
                     AltManager.altAccount = var44;

                     try {
                        Client.getFileManager().getAltFileForClass(Alts.class).save();
                     } catch (Exception var23) {
                     }

                     NotificationManager.getInstance().postNotification("Success", "Added and logged in to " + var42, 2000L, NotificationType.notificationType_4);
                     String var54 = String.valueOf(EnumChatFormatting.GREEN);
                     this.statusText = var54 + "Added AccessToken account: " + var42;
                  }
               }
            } catch (IOException var27) {
               if (var27.getMessage().indexOf("Server returned HTTP response code: 401 for URL") != -1) {
                  NotificationManager.getInstance().postNotification("Oops", "AccessToken may be expired.", 2000L, NotificationType.notificationType_2);
                  String var52 = String.valueOf(EnumChatFormatting.RED);
                  this.statusText = var52 + "AccessToken expired!";
               } else {
                  NotificationManager.getInstance().postNotification("Oops", "Something went wrong.", 2000L, NotificationType.notificationType_2);
                  String var51 = String.valueOf(EnumChatFormatting.RED);
                  this.statusText = var51 + "Error!";
                  var27.printStackTrace();
               }
            } catch (Throwable var28) {
               NotificationManager.getInstance().postNotification("Oops", "Something went wrong.", 2000L, NotificationType.notificationType_2);
               String var50 = String.valueOf(EnumChatFormatting.RED);
               this.statusText = var50 + "Error!";
               var28.printStackTrace();
            }
            break;
         case 5:
            try {
               JFrame var29 = new JFrame();
               var29.setAlwaysOnTop(true);
               String var34;
               if (this.guiTextField_2.getText().isEmpty()) {
                  var34 = JOptionPane.showInputDialog(var29, "Refresh Token?");
               } else {
                  var34 = this.guiTextField_2.getText();
               }

               if (var34 != null && !var34.isEmpty()) {
                  var29.dispose();
                  MicrosoftAccount var38 = MicrosoftAccount.computeMicrosoftAccount_2(var34, MicrosoftOAuthConfig.INSTANCE_2);
                  String var41 = var38.getSessionData().getText();
                  String var7 = var38.getSessionData().getText_2();
                  String var8 = var38.getSessionData().getText_3();
                  String var9 = var38.getText_4();
                  AltAccount var10 = new AltAccount(var41, var9, var41, AltStatus.Working, -1L, AccountType.REFRESH_TOKEN);
                  AltManager.alts.add(var10);
                  this.mc.session = new Session(var41, var7, var8, var38.getSessionData().getText_4());
                  AltManager.altAccount = var10;

                  try {
                     Client.getFileManager().getAltFileForClass(Alts.class).save();
                  } catch (Exception var22) {
                  }

                  NotificationManager.getInstance().postNotification("Success", "Added and logged in to " + var41, 2000L, NotificationType.notificationType_4);
                  String var49 = String.valueOf(EnumChatFormatting.GREEN);
                  this.statusText = var49 + "Added RefreshToken account: " + var41;
               } else {
                  var29.dispose();
               }
            } catch (Throwable var26) {
               NotificationManager.getInstance().postNotification("Oops", "Failed to add account with token", 2000L, NotificationType.notificationType_2);
               String var48 = String.valueOf(EnumChatFormatting.RED);
               this.statusText = var48 + "Failed to add RefreshToken account!";
               var26.printStackTrace();
            }
            break;
         case 6:
            JFileChooser var3 = new JFileChooser();
            var3.setDialogTitle("Select cookie file or archive (.txt, .zip, .rar)");
            var3.setFileFilter(new FileNameExtensionFilter("Cookie files (*.txt, *.zip, *.rar)", new String[]{"txt", "zip", "rar"}));
            JFrame var4 = new JFrame();
            var4.setAlwaysOnTop(true);
            var4.setLocationRelativeTo((Component)null);

            int var5;
            try {
               var5 = var3.showOpenDialog(var4);
            } finally {
               var4.dispose();
            }

            if (var5 == 0) {
               File var6 = var3.getSelectedFile();
               if (!ArchiveUtil.isFile_2(var6)) {
                  String var10001 = String.valueOf(EnumChatFormatting.RED);
                  this.statusText = var10001 + "Invalid file. Choose .txt, .zip, or .rar.";
               } else if (ArchiveUtil.isFile(var6)) {
                  String var46 = String.valueOf(EnumChatFormatting.GRAY);
                  this.statusText = var46 + "Batch importing cookie alts...";
                  this.processFile_2(var6);
               } else {
                  String var47 = String.valueOf(EnumChatFormatting.GRAY);
                  this.statusText = var47 + "Logging in with cookie file...";
                  this.processFile(var6);
               }
            }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.renderPanorama(var1, var2, var3);
      this.guiTextField.drawTextBox();
      this.customTextField.drawTextBox();
      this.guiTextField_2.drawTextBox();
      this.drawCenteredString(this.fontRendererObj, "Add Alt", this.width / 2, 20, -1);
      if (this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Username / E-Mail", this.width / 2 - 96, 66, -7829368);
      }

      if (this.customTextField.getTextWithoutSpaces().isEmpty() && !this.customTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Password", this.width / 2 - 96, 96, -7829368);
      }

      if (this.guiTextField_2.getText().isEmpty() && !this.guiTextField_2.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Tokens", this.width / 2 - 96, 126, -7829368);
      }

      this.drawCenteredString(this.fontRendererObj, this.statusText, this.width / 2, 30, -1);
      super.drawScreen(var1, var2, var3);
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 92 + 12, "Login"));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 100, this.height / 4 + 92 - 10, "Import user:pass"));
      this.buttonList.add(new GuiButton(3, this.width / 2 - 100, this.height / 4 + 92 + 12 + 24, "Microsoft Account"));
      this.buttonList.add(new GuiButton(4, this.width / 2 - 100, this.height / 4 + 92 + 12 + 48, "Access Token"));
      this.buttonList.add(new GuiButton(5, this.width / 2 - 100, this.height / 4 + 92 + 12 + 72, "Refresh Token"));
      this.buttonList.add(new GuiButton(6, this.width / 2 - 100, this.height / 4 + 92 + 12 + 96, "Cookie Alts"));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 92 + 12 + 120, "Back"));
      this.guiTextField = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.guiTextField.setMaxStringLength(128);
      this.customTextField = new CustomTextField(this.mc.fontRendererObj, this.width / 2 - 100, 90, 200, 20);
      this.customTextField.setMaxStringLength(128);
      this.guiTextField_2 = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 120, 200, 20);
      this.guiTextField_2.setMaxStringLength(65536);
      super.initGui();
   }

   public void keyTyped(char var1, int var2) {
      this.guiTextField.textboxKeyTyped(var1, var2);
      this.customTextField.matches(var1, var2);
      this.guiTextField_2.textboxKeyTyped(var1, var2);
      if (var1 == '\t' && (this.guiTextField.isFocused() || this.customTextField.isFocused() || this.guiTextField_2.isFocused())) {
         this.guiTextField.setFocused(!this.guiTextField.isFocused());
         this.customTextField.setFocused(!this.customTextField.isFocused());
         this.guiTextField_2.setFocused(!this.guiTextField_2.isFocused());
      }

      if (var1 == '\r') {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var5) {
         var5.printStackTrace();
      }

      this.guiTextField.mouseClicked(var1, var2, var3);
      this.customTextField.mouseClicked(var1, var2, var3);
      this.guiTextField_2.mouseClicked(var1, var2, var3);
   }

   public static void setStatus(GuiAddAlt var0, String var1) {
      var0.statusText = var1;
   }

   public void processFile(File var1) {
      (new Thread(() -> this.lambda$startSingleCookieImport$4((java.io.File)null), "CookieLogin")).start();
   }

   public void processFile_2(File var1) {
      (new Thread(() -> this.lambda$startCookieArchiveImport$9((java.io.File)null), "CookieBatchImport")).start();
   }

   public static boolean isAccountValid(String var0) {
      return isAccountValid(var0, false);
   }

   public static boolean isAccountValid(String var0, boolean var1) {
      HashMap var2 = new HashMap();
      var2.put("Authorization", "Bearer " + var0);
      var2.put("User-Agent", "MojangSharp/0.1");
      var2.put("Charset", "UTF-8");
      var2.put("connection", "keep-alive");

      try {
         String var3 = HttpUtil.L(new URL("https://api.minecraftservices.com/player/attributes"), var2);
         JSONObject var4 = new JSONObject(var3);
         JSONObject var5 = var4.getJSONObject("privileges");
         JSONObject var6 = var5.getJSONObject("multiplayerServer");
         if (!var6.getBoolean("enabled")) {
            if (!var1) {
               NotificationManager.getInstance().postNotification("Oops", "This player doesn't have privilege to play online server.", 2000L, NotificationType.notificationType_2);
            }

            return false;
         }

         if (var4.has("banStatus")) {
            JSONObject var7 = var4.getJSONObject("banStatus").getJSONObject("bannedScopes");
            if (var7.has("MULTIPLAYER")) {
               JSONObject var8 = var7.getJSONObject("MULTIPLAYER");
               if (!var7.has("expires") || var8.get("expires") == null || var8.getLong("expires") >= System.currentTimeMillis()) {
                  if (!var1) {
                     NotificationManager.getInstance().postNotification("Oops", "This player got banned from Mojang", 2000L, NotificationType.notificationType_2);
                  }

                  return false;
               }
            }
         }
      } catch (Throwable var9) {
         if (!var1) {
            NotificationManager.getInstance().postNotification("Oops", "Failed to get player attributes.", 2000L, NotificationType.notificationType_2);
         }

         var9.printStackTrace();
      }

      return true;
   }

   public void lambda$startCookieArchiveImport$9(File var1) {
      try {
         List var3 = ArchiveUtil.getListForFile(var1);
         if (var3.isEmpty()) {
            this.mc.addScheduledTask(this::lambda$startCookieArchiveImport$5);
            return;
         }

         int var4 = 0;
         int var5 = 0;
         int var6 = var3.size();

         for(int var7 = 0; var7 < var6; ++var7) {
            if (var7 > 0) {
               try {
                  Thread.sleep(5000L);
               } catch (InterruptedException var11) {
                  Thread.currentThread().interrupt();
                  break;
               }
            }

            int var8 = var7 + 1;
            this.mc.addScheduledTask(() -> this.lambda$startCookieArchiveImport$6(0, 0));
            AccountData var9 = MicrosoftAuthenticator.computeAccountData((String)var3.get(var7));
            if (var9 != null && isAccountValid(var9.getText(), true)) {
               AltAccount var10 = new AltAccount(var9.getText_4(), var9.getText(), var9.getText_4(), AltStatus.Working, -1L, AccountType.ACCESS_TOKEN);
               AltManager.alts.add(var10);
               ++var4;
            } else {
               ++var5;
            }
         }

         this.mc.addScheduledTask(() -> this.lambda$startCookieArchiveImport$7(0, 0));
      } catch (Throwable var12) {
         var12.printStackTrace();
         this.mc.addScheduledTask(() -> this.lambda$startCookieArchiveImport$8((java.lang.Throwable)null));
      }

   }

   public void lambda$startCookieArchiveImport$8(Throwable var1) {
      NotificationManager.getInstance().postNotification("Cookie batch", "Error: " + var1.getMessage(), 5000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Batch import error.";
   }

   public void lambda$startCookieArchiveImport$7(int var1, int var2) {
      try {
         Client.getFileManager().getAltFileForClass(Alts.class).save();
      } catch (Exception var4) {
      }

      NotificationManager.getInstance().postNotification("Cookie batch", "Added " + var1 + " alts, " + var2 + " failed.", 8000L, var1 > 0 ? NotificationType.notificationType_4 : NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.GREEN);
      this.statusText = var10001 + "Batch import: " + var1 + " added, " + var2 + " failed.";
   }

   public String lambda$startCookieArchiveImport$6(int var1, int var2) throws Exception {
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      return this.statusText = var10001 + "Importing cookie alts " + var1 + "/" + var2 + "...";
   }

   public void lambda$startCookieArchiveImport$5() {
      NotificationManager.getInstance().postNotification("Cookie batch", "No .txt files found in archive.", 5000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "No .txt files in archive.";
   }

   public void lambda$startSingleCookieImport$4(File var1) {
      try {
         AccountData var2 = MicrosoftAuthenticator.getAccountDataForFile(var1);
         if (var2 == null) {
            this.mc.addScheduledTask(this::lambda$startSingleCookieImport$0);
            return;
         }

         String var3 = var2.getText();
         String var4 = var2.getText_4();
         String var5 = var2.getText_3();
         if (!isAccountValid(var3)) {
            this.mc.addScheduledTask(this::lambda$startSingleCookieImport$1);
            return;
         }

         this.mc.addScheduledTask(() -> this.lambda$startSingleCookieImport$2((java.lang.String)null, (java.lang.String)null, (java.lang.String)null));
      } catch (Throwable var6) {
         var6.printStackTrace();
         this.mc.addScheduledTask(() -> this.lambda$startSingleCookieImport$3((java.lang.Throwable)null));
      }

   }

   public void lambda$startSingleCookieImport$3(Throwable var1) {
      NotificationManager.getInstance().postNotification("Cookie login", "Error: " + var1.getMessage(), 5000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Cookie login error.";
   }

   public void lambda$startSingleCookieImport$2(String var1, String var2, String var3) {
      AltAccount var4 = new AltAccount(var1, var2, var1, AltStatus.Working, -1L, AccountType.ACCESS_TOKEN);
      AltManager.alts.add(var4);
      this.mc.session = new Session(var1, var3, var2, "msa");
      AltManager.altAccount = var4;

      try {
         Client.getFileManager().getAltFileForClass(Alts.class).save();
      } catch (Exception var6) {
      }

      NotificationManager.getInstance().postNotification("Success", "Added and logged in (cookie): " + var1, 5000L, NotificationType.notificationType_4);
      String var10001 = String.valueOf(EnumChatFormatting.GREEN);
      this.statusText = var10001 + "Cookie login: " + var1;
   }

   public void lambda$startSingleCookieImport$1() {
      NotificationManager.getInstance().postNotification("Failed", "Account check failed!", 2000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Account check failed!";
   }

   public void lambda$startSingleCookieImport$0() {
      NotificationManager.getInstance().postNotification("Cookie login", "Failed — check cookie export format and that the session is valid.", 8000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Cookie login failed.";
   }

   public static Minecraft getMinecraftForGuiAddAlt(GuiAddAlt var0) {
      return var0.mc;
   }
}
