package client.minecraft;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.src.Config;

public class GuiChatOF extends GuiChat {
   public static final String RELOAD_SHADERS_COMMAND = "/reloadShaders";
   public static final String RELOAD_CHUNKS_COMMAND = "/reloadChunks";

   public GuiChatOF(GuiChat var1) {
      super(GuiVideoSettings.getChatInputText(var1));
   }

   public void sendChatMessage(String var1) {
      if (this.handleReloadCommand(var1)) {
         this.mc.ingameGUI.getChatGUI().addToSentMessages(var1);
      } else {
         super.sendChatMessage(var1);
      }

   }

   public boolean handleReloadCommand(String var1) {
      if (var1 == null) {
         return false;
      } else {
         var1 = var1.trim();
         if (var1.equals("/reloadShaders")) {
            if (Config.isShaders()) {
               Shaders.uninit();
               Shaders.processFile_2();
            }

            return true;
         } else if (var1.equals("/reloadChunks")) {
            this.mc.renderGlobal.loadRenderers();
            return true;
         } else {
            return false;
         }
      }
   }
}
