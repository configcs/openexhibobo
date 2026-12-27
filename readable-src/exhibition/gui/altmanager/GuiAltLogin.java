package exhibition.gui.altmanager;

import client.gui.altmanager.AltAccount;
import client.gui.altmanager.MicrosoftAccount;
import client.gui.component.CustomTextField;
import client.gui.screen.MicrosoftLoginHandler;
import client.management.AccountData;
import client.management.NotificationType;
import client.security.MicrosoftAuthenticator;
import client.security.MicrosoftOAuthConfig;
import client.security.MicrosoftOAuthServer;
import exhibition.gui.screen.PanoramaScreen;
import exhibition.management.notifications.NotificationManager;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Objects;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Session;
import org.json.JSONObject;
import org.lwjgl.input.Keyboard;

public final class GuiAltLogin extends PanoramaScreen {
   public CustomTextField customTextField;
   public final GuiScreen screen;
   public AltLoginThread altLoginThread;
   public GuiTextField guiTextField;
   public MicrosoftOAuthServer microsoftOAuthServer;
   public String statusText;

   public GuiAltLogin(GuiScreen var1) {
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      this.statusText = var10001 + "Idle...";
      this.screen = var1;
   }

   public void actionPerformed(GuiButton var1) {
      try {
         switch (var1.id) {
            case 0:
               (this.altLoginThread = new AltLoginThread(new AltAccount(this.guiTextField.getText(), this.customTextField.getTextWithoutSpaces()))).start();
               break;
            case 1:
               this.mc.displayGuiScreen(this.screen);
               break;
            case 2:
               String var29 = (String)Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
               if (var29.contains(":")) {
                  String[] var32 = var29.split(":");
                  this.guiTextField.setText(var32[0]);
                  this.customTextField.setText(var32[1]);
               }
               break;
            case 3:
               try {
                  if (this.microsoftOAuthServer != null && this.microsoftOAuthServer.isRunning()) {
                     this.microsoftOAuthServer.stop(true);
                  }

                  this.microsoftOAuthServer = MicrosoftAccount.computeMicrosoftOAuthServer(new MicrosoftLoginHandler(this), MicrosoftOAuthConfig.INSTANCE_3);
               } catch (Exception var22) {
                  var22.printStackTrace();
               }
               break;
            case 4:
               try {
                  JOptionPane var28 = new JOptionPane("Access Token Login");
                  var28.setWantsInput(true);
                  JDialog var31 = var28.createDialog("Token Login Dialog");
                  var31.setAlwaysOnTop(true);
                  var31.setVisible(true);
                  var31.dispose();
                  String var34 = (String)var28.getInputValue();
                  if (!Objects.equals(var34, "") && var34 != null) {
                     var34 = var34.trim();
                     HashMap var36 = new HashMap();
                     var36.put("Authorization", "Bearer " + var34);
                     var36.put("User-Agent", "MojangSharp/0.1");
                     var36.put("Charset", "UTF-8");
                     var36.put("connection", "keep-alive");
                     String var7 = HttpUtil.L(new URL("https://api.minecraftservices.com/minecraft/profile"), var36);
                     JSONObject var8 = new JSONObject(var7);
                     String var9 = var8.getString("name");
                     String var10 = var8.getString("id");
                     if (!isAccountValid(var34)) {
                        NotificationManager.getInstance().postNotification("Nope", "Nope.", 2000L, NotificationType.notificationType_2);
                     } else {
                        Session var11 = new Session(var9, var10, var34, "msa");
                        this.mc.session = var11;
                        NotificationManager.getInstance().postNotification("Success", "Logged in to " + var9, 2000L, NotificationType.notificationType_4);
                     }
                  }
               } catch (IOException var23) {
                  if (var23.getMessage().indexOf("Server returned HTTP response code: 401 for URL") != -1) {
                     NotificationManager.getInstance().postNotification("Oops", "Oops, something went wrong. accesstoken may expired.", 2000L, NotificationType.notificationType_2);
                  } else {
                     NotificationManager.getInstance().postNotification("Oops", "Oops, something went wrong.", 2000L, NotificationType.notificationType_2);
                     var23.printStackTrace();
                  }
               } catch (Throwable var24) {
                  NotificationManager.getInstance().postNotification("Oops", "Oops, something went wrong.", 2000L, NotificationType.notificationType_2);
                  var24.printStackTrace();
               }
               break;
            case 5:
               try {
                  JFrame var27 = new JFrame();
                  var27.setAlwaysOnTop(true);
                  String var30 = JOptionPane.showInputDialog(var27, "Refresh Token?");
                  if (var30 != null) {
                     var27.dispose();
                     MicrosoftAccount var33 = MicrosoftAccount.computeMicrosoftAccount_2(var30, MicrosoftOAuthConfig.INSTANCE_2);
                     this.mc.session = new Session(var33.getSessionData().getText(), var33.getSessionData().getText_2(), var33.getSessionData().getText_3(), var33.getSessionData().getText_4());
                     NotificationManager.getInstance().postNotification("Success", "Logged in to " + var33.getSessionData().getText(), 2000L, NotificationType.notificationType_4);
                  }
               } catch (Throwable var21) {
                  NotificationManager.getInstance().postNotification("Oops", "Failed login with token", 2000L, NotificationType.notificationType_2);
                  var21.printStackTrace();
               }
               break;
            case 6:
               JFileChooser var3 = new JFileChooser();
               var3.setDialogTitle("Select Netscape cookie export (e.g. cookies.txt)");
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
                  if (var6 != null && var6.isFile()) {
                     String var37 = String.valueOf(EnumChatFormatting.GRAY);
                     this.statusText = var37 + "Logging in with cookie file...";
                     (new Thread(() -> this.handler$actionPerformed$4((java.io.File)null), "CookieLogin")).start();
                  } else {
                     String var10001 = String.valueOf(EnumChatFormatting.RED);
                     this.statusText = var10001 + "Invalid cookie file.";
                  }
               }
         }
      } catch (UnsupportedFlavorException var25) {
         NotificationManager.getInstance().postNotification("Import user:pass Failed", "Not a valid input?", 2000L, NotificationType.notificationType_2);
      } catch (Throwable var26) {
         throw new RuntimeException();
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.renderPanorama(var1, var2, var3);
      this.guiTextField.drawTextBox();
      this.customTextField.drawTextBox();
      this.drawCenteredString(this.mc.fontRendererObj, "Alt Login", this.width / 2, 20, -1);
      this.drawCenteredString(this.mc.fontRendererObj, this.altLoginThread == null ? this.statusText : this.altLoginThread.getText(), this.width / 2, 29, -1);
      if (this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Username / E-Mail", this.width / 2 - 96, 66, -7829368);
      }

      if (this.customTextField.getTextWithoutSpaces().isEmpty() && !this.customTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Password", this.width / 2 - 96, 106, -7829368);
      }

      super.drawScreen(var1, var2, var3);
   }

   public void initGui() {
      int var1 = this.height / 4 + 24;
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, var1 + 72 + 12 + 24 + 24 + 24 + 24, "Login"));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, var1 + 72 + 12 + 24 + 24 + 24 + 24 + 24, "Back"));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 100, var1 + 72 + 12 - 24, "Import user:pass"));
      this.buttonList.add(new GuiButton(3, this.width / 2 - 100, var1 + 72 + 12, "Microsoft Login"));
      this.buttonList.add(new GuiButton(4, this.width / 2 - 100, var1 + 72 + 12 + 24, "Access token"));
      this.buttonList.add(new GuiButton(5, this.width / 2 - 100, var1 + 72 + 12 + 24 + 24, "Refresh Token"));
      this.buttonList.add(new GuiButton(6, this.width / 2 - 100, var1 + 72 + 12 + 24 + 24 + 24, "Cookie file"));
      this.guiTextField = new GuiTextField(var1, this.mc.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.customTextField = new CustomTextField(this.mc.fontRendererObj, this.width / 2 - 100, 100, 200, 20);
      this.guiTextField.setFocused(true);
      this.guiTextField.setMaxStringLength(1000);
      this.customTextField.setMaxStringLength(1000);
      Keyboard.enableRepeatEvents(true);
      super.initGui();
   }

   public void keyTyped(char var1, int var2) {
      try {
         super.keyTyped(var1, var2);
      } catch (IOException var5) {
         var5.printStackTrace();
      }

      if (var1 == '\t') {
         if (!this.guiTextField.isFocused() && !this.customTextField.isFocused()) {
            this.guiTextField.setFocused(true);
         } else {
            this.guiTextField.setFocused(this.customTextField.isFocused());
            this.customTextField.setFocused(!this.guiTextField.isFocused());
         }
      }

      if (var1 == '\r') {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }

      this.guiTextField.textboxKeyTyped(var1, var2);
      this.customTextField.matches(var1, var2);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var5) {
         var5.printStackTrace();
      }

      this.guiTextField.mouseClicked(var1, var2, var3);
      this.customTextField.mouseClicked(var1, var2, var3);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void updateScreen() {
      this.guiTextField.updateCursorCounter();
      this.customTextField.updateCursorCounter();
   }

   public static boolean isAccountValid(String var0) {
      HashMap var1 = new HashMap();
      var1.put("Authorization", "Bearer " + var0);
      var1.put("User-Agent", "MojangSharp/0.1");
      var1.put("Charset", "UTF-8");
      var1.put("connection", "keep-alive");

      try {
         String var2 = HttpUtil.L(new URL("https://api.minecraftservices.com/player/attributes"), var1);
         JSONObject var3 = new JSONObject(var2);
         JSONObject var4 = var3.getJSONObject("privileges");
         JSONObject var5 = var4.getJSONObject("multiplayerServer");
         if (!var5.getBoolean("enabled")) {
            NotificationManager.getInstance().postNotification("Oops", "this player don't have privilege to play online server.", 2000L, NotificationType.notificationType_2);
            return false;
         }

         if (var3.has("banStatus")) {
            JSONObject var6 = var3.getJSONObject("banStatus").getJSONObject("bannedScopes");
            if (var6.has("MULTIPLAYER")) {
               JSONObject var7 = var6.getJSONObject("MULTIPLAYER");
               if (!var6.has("expires") || var7.get("expires") == null || var7.getLong("expires") >= System.currentTimeMillis()) {
                  NotificationManager.getInstance().postNotification("Oops", "this player got banned from mojang", 2000L, NotificationType.notificationType_2);
                  return false;
               }
            }
         }
      } catch (Throwable var8) {
         NotificationManager.getInstance().postNotification("Oops", "Failed to get player attributes.", 2000L, NotificationType.notificationType_2);
         var8.printStackTrace();
      }

      return true;
   }

   public void handler$actionPerformed$4(File var1) {
      try {
         AccountData var2 = MicrosoftAuthenticator.getAccountDataForFile(var1);
         if (var2 == null) {
            this.mc.addScheduledTask(this::handler$actionPerformed$0);
            return;
         }

         String var3 = var2.getText();
         String var4 = var2.getText_4();
         String var5 = var2.getText_3();
         if (!isAccountValid(var3)) {
            this.mc.addScheduledTask(this::handler$actionPerformed$1);
            return;
         }

         this.mc.addScheduledTask(() -> this.handler$actionPerformed$2((java.lang.String)null, (java.lang.String)null, (java.lang.String)null));
      } catch (Throwable var6) {
         var6.printStackTrace();
         this.mc.addScheduledTask(() -> this.handler$actionPerformed$3((java.lang.Throwable)null));
      }

   }

   public void handler$actionPerformed$3(Throwable var1) {
      NotificationManager.getInstance().postNotification("Cookie login", "Error: " + var1.getMessage(), 5000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Cookie login error.";
   }

   public void handler$actionPerformed$2(String var1, String var2, String var3) {
      this.mc.session = new Session(var1, var2, var3, "msa");
      NotificationManager.getInstance().postNotification("Success", "Logged in to " + var1, 2000L, NotificationType.notificationType_4);
      String var10001 = String.valueOf(EnumChatFormatting.GREEN);
      this.statusText = var10001 + "Logged in to " + var1 + "!";
   }

   public void handler$actionPerformed$1() {
      NotificationManager.getInstance().postNotification("Nope", "Nope.", 2000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Account check failed.";
   }

   public void handler$actionPerformed$0() {
      NotificationManager.getInstance().postNotification("Cookie login", "Failed — check cookie export format and that the session is valid.", 8000L, NotificationType.notificationType_2);
      String var10001 = String.valueOf(EnumChatFormatting.RED);
      this.statusText = var10001 + "Cookie login failed.";
   }

   public static Minecraft getMinecraftForGuiAltLogin(GuiAltLogin var0) {
      return var0.mc;
   }
}
