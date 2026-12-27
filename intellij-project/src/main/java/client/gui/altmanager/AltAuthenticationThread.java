package client.gui.altmanager;

import com.mojang.authlib.Agent;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
import exhibition.Client;
import exhibition.gui.altmanager.Alts;
import exhibition.gui.altmanager.GuiAddAlt;
import java.net.Proxy;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Session;

public class AltAuthenticationThread extends Thread {
   public final String password;
   public final String username;
   final GuiAddAlt guiAddAlt;

   public AltAuthenticationThread(GuiAddAlt var1, String var2, String var3) {
      this.guiAddAlt = var1;
      this.username = var2;
      this.password = var3;
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      GuiAddAlt.setStatus(var1, var10001 + "Idle...");
   }

   public void authenticate(String var1, String var2) {
      YggdrasilAuthenticationService var3 = new YggdrasilAuthenticationService(Proxy.NO_PROXY, "");
      YggdrasilUserAuthentication var4 = (YggdrasilUserAuthentication)var3.createUserAuthentication(Agent.MINECRAFT);
      var4.setUsername(var1);
      var4.setPassword(var2);

      try {
         var4.logIn();
         AltAccount var5 = new AltAccount(var1, var2, var4.getSelectedProfile().getName(), AltStatus.Working);
         AltManager.alts.add(var5);
         Minecraft.getMinecraft().session = new Session(var4.getSelectedProfile().getName(), var4.getSelectedProfile().getId().toString(), var4.getAuthenticatedToken(), "mojang");
         AltManager.altAccount = var5;

         try {
            Client.getFileManager().getAltFileForClass(Alts.class).save();
         } catch (Exception var7) {
         }

         GuiAddAlt.setStatus(this.guiAddAlt, "Alt added. (" + var1 + ")");
      } catch (AuthenticationException var8) {
         GuiAddAlt var10000 = this.guiAddAlt;
         String var10001 = String.valueOf(EnumChatFormatting.RED);
         GuiAddAlt.setStatus(var10000, var10001 + "Alt failed!");
         var8.printStackTrace();
      }

   }

   public void run() {
      if (this.password.equals("")) {
         AltManager.alts.add(new AltAccount(this.username, ""));
         GuiAddAlt var1 = this.guiAddAlt;
         String var2 = String.valueOf(EnumChatFormatting.GREEN);
         GuiAddAlt.setStatus(var1, var2 + "Alt added. (" + this.username + " - offline name)");
      } else {
         GuiAddAlt var10000 = this.guiAddAlt;
         String var10001 = String.valueOf(EnumChatFormatting.AQUA);
         GuiAddAlt.setStatus(var10000, var10001 + "Trying alt...");
         this.authenticate(this.username, this.password);
      }
   }
}
