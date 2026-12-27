package client.gui.screen;

import client.gui.altmanager.MicrosoftAccount;
import java.io.IOException;
import java.net.URISyntaxException;

public interface MicrosoftLoginCallback {
   void openLoginUrl(String var1) throws IOException, URISyntaxException;

   void processMicrosoftAccount(MicrosoftAccount var1);

   void onLoginError(String var1);
}
