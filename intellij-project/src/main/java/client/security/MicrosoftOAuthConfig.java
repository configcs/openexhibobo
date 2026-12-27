package client.security;

import java.util.HashMap;
import java.util.Map;

public class MicrosoftOAuthConfig {
   public static final Map CONFIG_BY_AUTH_METHOD = new HashMap();
   public static final MicrosoftOAuthConfig INSTANCE = new MicrosoftOAuthConfig("00000000441cc96b", "https://login.live.com/oauth20_desktop.srf", "service::user.auth.xboxlive.com::MBI_SSL", "<access_token>");
   public static final MicrosoftOAuthConfig INSTANCE_2 = new MicrosoftOAuthConfig("00000000402b5328", "https://login.live.com/oauth20_desktop.srf", "service::user.auth.xboxlive.com::MBI_SSL", "<access_token>");
   public static final MicrosoftOAuthConfig INSTANCE_3 = new MicrosoftOAuthConfig("0add8caf-2cc6-4546-b798-c3d171217dd9", "http://localhost:6969/login", "XboxLive.signin%20offline_access", "d=<access_token>");
   public final String clientId;
   public final String redirectUri;
   public final String scope;
   public final String rpsTicketTemplate;

   public MicrosoftOAuthConfig(String var1, String var2, String var3, String var4) {
      this.clientId = var1;
      this.redirectUri = var2;
      this.scope = var3;
      this.rpsTicketTemplate = var4;
   }

   static {
      CONFIG_BY_AUTH_METHOD.put("MICROSOFT", INSTANCE);
      CONFIG_BY_AUTH_METHOD.put("AZURE_APP", INSTANCE_3);
      CONFIG_BY_AUTH_METHOD.put("TOKENLOGIN", INSTANCE_2);
   }
}
