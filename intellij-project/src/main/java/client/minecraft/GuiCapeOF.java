package client.minecraft;

import client.gui.GuiOptionButton;
import client.util.LanguageFileLoader;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import java.math.BigInteger;
import java.net.URI;
import java.util.Random;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.src.Config;

public class GuiCapeOF extends TooltipGuiScreen {
   public final GuiScreen screen;
   public String title;
   public String statusMessage;
   public long messageExpireTime;
   public String editorLink;
   public GuiOptionButton guiOptionButton;
   public final FontRenderer fontRenderer;

   public GuiCapeOF(GuiScreen var1) {
      this.fontRenderer = Config.getMinecraft().fontRendererObj;
      this.screen = var1;
   }

   public void initGui() {
      int var2 = 0;
      this.title = I18n.format("of.options.capeOF.title", new Object[0]);
      var2 += 2;
      this.buttonList.add(new GuiOptionButton(210, this.width / 2 - 155, this.height / 6 + 24 * (var2 >> 1), 150, 20, I18n.format("of.options.capeOF.openEditor", new Object[0])));
      this.buttonList.add(new GuiOptionButton(220, this.width / 2 - 155 + 160, this.height / 6 + 24 * (var2 >> 1), 150, 20, I18n.format("of.options.capeOF.reloadCape", new Object[0])));
      var2 += 6;
      this.guiOptionButton = new GuiOptionButton(230, this.width / 2 - 100, this.height / 6 + 24 * (var2 >> 1), 200, 20, I18n.format("of.options.capeOF.copyEditorLink", new Object[0]));
      this.guiOptionButton.visible = this.editorLink != null;
      this.buttonList.add(this.guiOptionButton);
      var2 += 4;
      this.buttonList.add(new GuiOptionButton(200, this.width / 2 - 100, this.height / 6 + 24 * (var2 >> 1), I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id == 200) {
            this.mc.displayGuiScreen(this.screen);
         }

         if (var1.id == 210) {
            try {
               String var3 = this.mc.getSession().getProfile().getName();
               String var4 = this.mc.getSession().getProfile().getId().toString().replace("-", "");
               String var5 = this.mc.getSession().getToken();
               Random var6 = new Random();
               Random var7 = new Random((long)System.identityHashCode(new Object()));
               BigInteger var8 = new BigInteger(128, var6);
               BigInteger var9 = new BigInteger(128, var7);
               BigInteger var10 = var8.xor(var9);
               String var11 = var10.toString(16);
               this.mc.getSessionService().joinServer(this.mc.getSession().getProfile(), var5, var11);
               String var12 = "https://optifine.net/capeChange?u=" + var4 + "&n=" + var3 + "&s=" + var11;
               boolean var13 = Config.openLink(new URI(var12));
               if (var13) {
                  this.showStatusMessage(LanguageFileLoader.translate("of.message.capeOF.openEditor"), 10000L);
               } else {
                  this.showStatusMessage(LanguageFileLoader.translate("of.message.capeOF.openEditorError"), 10000L);
                  this.setEditorLink(var12);
               }
            } catch (InvalidCredentialsException var17) {
               Config.showMessageScreen(I18n.format("of.message.capeOF.error1", new Object[0]), I18n.format("of.message.capeOF.error2", new Object[]{var17.getMessage()}));
               Config.warn("Mojang authentication failed");
               String var21 = var17.getClass().getName();
               Config.warn(var21 + ": " + var17.getMessage());
            } catch (Exception var18) {
               Config.warn("Error opening OptiFine cape link");
               String var10000 = var18.getClass().getName();
               Config.warn(var10000 + ": " + var18.getMessage());
            }
         }

         if (var1.id == 220) {
            this.showStatusMessage(LanguageFileLoader.translate("of.message.capeOF.reloadCape"), 15000L);
            if (this.mc.thePlayer != null) {
               long var19 = 15000L;
               long var20 = System.currentTimeMillis() + var19;
               this.mc.thePlayer.M(var20);
            }
         }

         if (var1.id == 230 && this.editorLink != null) {
            setClipboardString(this.editorLink);
         }
      }

   }

   public void showStatusMessage(String var1, long var2) {
      this.statusMessage = var1;
      this.messageExpireTime = System.currentTimeMillis() + var2;
      this.setEditorLink((String)null);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRenderer, this.title, this.width / 2, 20, 16777215);
      if (this.statusMessage != null) {
         this.drawCenteredString(this.fontRenderer, this.statusMessage, this.width / 2, this.height / 6 + 60, 16777215);
         if (System.currentTimeMillis() > this.messageExpireTime) {
            this.statusMessage = null;
            this.setEditorLink((String)null);
         }
      }

      super.drawScreen(var1, var2, var3);
   }

   public void setEditorLink(String var1) {
      this.editorLink = var1;
      this.guiOptionButton.visible = var1 != null;
   }
}
