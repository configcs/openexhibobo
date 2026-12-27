package client.security;

import client.gui.altmanager.MicrosoftAccount;
import client.gui.screen.MicrosoftLoginCallback;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URISyntaxException;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class MicrosoftOAuthServer {
   public MicrosoftLoginCallback microsoftLoginCallback;
   public MicrosoftOAuthConfig microsoftOAuthConfig;
   public HttpServer httpServer;
   public String contextPath;
   public ThreadPoolExecutor executor;
   public boolean isRunning;

   public MicrosoftOAuthServer(MicrosoftLoginCallback var1, MicrosoftOAuthConfig var2) throws IOException {
      this.microsoftLoginCallback = var1;
      this.microsoftOAuthConfig = var2;
      this.httpServer = HttpServer.create(new InetSocketAddress("localhost", 6969), 0);
      this.contextPath = "/login";
      this.executor = (ThreadPoolExecutor)Executors.newFixedThreadPool(10);
      this.isRunning = false;
   }

   public void start() throws IOException, URISyntaxException {
      this.httpServer.createContext(this.contextPath, new OAuthCallbackHandler(this, this.microsoftOAuthConfig));
      this.httpServer.setExecutor(this.executor);
      this.httpServer.start();
      this.microsoftLoginCallback.openLoginUrl(MicrosoftAccount.applyOAuthConfig(this.microsoftOAuthConfig, "https://login.live.com/oauth20_authorize.srf?client_id=<client_id>&redirect_uri=<redirect_uri>&response_type=code&display=touch&scope=<scope>&prompt=select_account"));
      this.isRunning = true;
   }

   public void stop(boolean var1) {
      this.httpServer.stop(0);
      this.executor.shutdown();
      if (var1) {
         this.microsoftLoginCallback.onLoginError("Has been interrupted");
      }

      this.isRunning = false;
   }

   public boolean isRunning() {
      return this.isRunning;
   }
}
