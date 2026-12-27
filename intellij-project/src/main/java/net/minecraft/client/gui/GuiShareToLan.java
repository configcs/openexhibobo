package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings$GameType;

public class GuiShareToLan extends GuiScreen {
   public final GuiScreen c;
   public GuiButton R;
   public GuiButton Y;
   public String S = "survival";
   public boolean Z;

   public GuiShareToLan(GuiScreen var1) {
      this.c = var1;
   }

   public void initGui() {
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(101, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("lanServer.start", new Object[0])));
      this.buttonList.add(new GuiButton(102, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel", new Object[0])));
      this.buttonList.add(this.Y = new GuiButton(104, this.width / 2 - 155, 100, 150, 20, I18n.format("selectWorld.gameMode", new Object[0])));
      this.buttonList.add(this.R = new GuiButton(103, this.width / 2 + 5, 100, 150, 20, I18n.format("selectWorld.allowCommands", new Object[0])));
      this.c();
   }

   public void c() {
      GuiButton var10000 = this.Y;
      String var10001 = I18n.format("selectWorld.gameMode", new Object[0]);
      var10000.displayString = var10001 + " " + I18n.format("selectWorld.gameMode." + this.S, new Object[0]);
      this.R.displayString = I18n.format("selectWorld.allowCommands", new Object[0]) + " ";
      if (this.Z) {
         var10001 = this.R.displayString;
         this.R.displayString = var10001 + I18n.format("options.on", new Object[0]);
      } else {
         var10001 = this.R.displayString;
         this.R.displayString = var10001 + I18n.format("options.off", new Object[0]);
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 102) {
         this.mc.displayGuiScreen(this.c);
      } else if (var1.id == 104) {
         if (this.S.equals("spectator")) {
            this.S = "creative";
         } else if (this.S.equals("creative")) {
            this.S = "adventure";
         } else if (this.S.equals("adventure")) {
            this.S = "survival";
         } else {
            this.S = "spectator";
         }

         this.c();
      } else if (var1.id == 103) {
         this.Z = !this.Z;
         this.c();
      } else if (var1.id == 101) {
         this.mc.displayGuiScreen((GuiScreen)null);
         String var3 = this.mc.getIntegratedServer().shareToLAN(WorldSettings$GameType.getByName(this.S), this.Z);
         Object var4;
         if (var3 != null) {
            var4 = new ChatComponentTranslation("commands.publish.started", new Object[]{var3});
         } else {
            var4 = new ChatComponentText("commands.publish.failed");
         }

         this.mc.ingameGUI.getChatGUI().printChatMessage((IChatComponent)var4);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("lanServer.title", new Object[0]), this.width / 2, 50, 16777215);
      this.drawCenteredString(this.fontRendererObj, I18n.format("lanServer.otherPlayers", new Object[0]), this.width / 2, 82, 16777215);
      super.drawScreen(var1, var2, var3);
   }
}
