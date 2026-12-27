package exhibition.gui.screen;

import exhibition.Client;
import exhibition.gui.screen.impl.mainmenu.GuiLoginMenu;
import exhibition.management.IrcManager;
import exhibition.management.OnlineUsersManager;
import exhibition.util.security.AuthLogger;
import exhibition.util.security.AuthenticatedUser;
import exhibition.util.security.LoginUtil;

public class LoginThread extends Thread implements Runnable {
   public boolean offlineMode;
   public final GuiLoginMenu screen;
   public boolean failed;
   public boolean running;

   public LoginThread(GuiLoginMenu var1, boolean var2) {
      this.screen = var1;
      this.offlineMode = var2;
   }

   public boolean isRunning() {
      return this.running;
   }

   public void clearRunning() {
      this.running = false;
   }

   public void run() {
      this.running = true;
      this.failed = false;
      if (this.offlineMode) {
         this.offlineLogin();
         this.running = false;
      } else {
         this.onlineLogin();
         this.running = false;
      }
   }

   public void offlineLogin() {
      String var1 = this.screen.guiTextField.getText().trim();
      if (var1.isEmpty()) {
         this.screen.setLoginError();
         this.screen.setProgress((double)0.0F);
         this.failed = true;
      } else {
         try {
            this.screen.loginScreenState = LoginScreenState.loginScreenState_2;
            this.screen.setProgress((double)0.5F);
            offlineMode = true;
            Client.accountUsername = null;
            Client.accountPassword = null;
            Client.accountUid = -1;
            IrcManager.getIrcManager().disconnect();
            OnlineUsersManager.getInstance().stop();
            Object var2 = AuthenticatedUser.create(new Object[]{var1});
            Client.setAuthenticatedUser(var2);
            Client.getAuthenticatedUser().onAuthenticated(Client.INSTANCE);
            this.screen.loginScreenState = LoginScreenState.loginScreenState_3;
            this.screen.setProgress((double)1.0F);
            LoginUtil.save(var1, "");
            AuthLogger.debugAuth("Offline login: " + var1);
         } catch (Exception var3) {
            AuthLogger.errorAuth("Offline login failed: " + var3.getMessage());
            this.screen.setLoginError();
            this.screen.setProgress((double)0.0F);
            this.failed = true;
         }

      }
   }

   public void onlineLogin() {
      try {
         String var2 = this.screen.guiTextField.getText().trim();
         String var3 = this.screen.customTextField.getTextWithoutSpaces();
         if (var2.isEmpty() || var3.isEmpty()) {
            this.screen.setLoginError();
            this.screen.setProgress((double)0.0F);
            this.failed = true;
            return;
         }

         offlineMode = false;
         this.screen.loginScreenState = LoginScreenState.loginScreenState_2;

         try {
            boolean var4 = LoginController.login(this.screen, var2, var3);
            if (var4) {
               try {
                  Object var5 = AuthenticatedUser.create(new Object[]{var2});
                  Client.setAuthenticatedUser(var5);
                  Client.getAuthenticatedUser().onAuthenticated(Client.INSTANCE);
                  this.screen.loginScreenState = LoginScreenState.loginScreenState_3;
                  this.screen.setProgress((double)1.0F);
                  LoginUtil.save(var2, var3);
                  AuthLogger.debugAuth("Online login ok: " + var2);
                  return;
               } catch (Exception var6) {
                  AuthLogger.errorAuth("Post-login setup failed: " + var6.getMessage());
                  this.screen.setLoginError();
                  this.screen.setProgress((double)0.0F);
                  this.failed = true;
               }
            }

            this.failed = true;
            if (this.screen.loginScreenState == LoginScreenState.loginScreenState_6) {
               AuthLogger.errorAuth("Password error — closing client");
            }
         } catch (Exception var7) {
            AuthLogger.errorAuth("Online login error: " + var7.getMessage());
            this.screen.setLoginError();
            this.screen.setProgress((double)0.0F);
            this.failed = true;
         }
      } catch (Exception var8) {
         AuthLogger.errorAuth("Online login error: " + var8.getMessage());
         this.screen.setLoginError();
         this.screen.setProgress((double)0.0F);
         this.failed = true;
      }

   }
}
