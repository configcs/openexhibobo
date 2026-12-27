package net.minecraft.client.gui;

import client.gui.click.ClickGuiSettings;
import client.management.DiscordRpcManager;
import client.management.NcpCheckManager;
import client.management.NotificationType;
import client.management.TargetManager;
import client.minecraft.LoadingScreenBackground;
import client.minecraft.optifine.CustomLoadingScreenManager;
import client.module.Module;
import client.module.combat.KillAura;
import client.module.combat.LagExploit;
import client.module.movement.Scaffold;
import client.module.player.AutoFish;
import client.module.player.InventoryCleaner;
import exhibition.Client;
import exhibition.management.command.impl.Teleport;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.movement.Fly;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Phase;
import exhibition.module.impl.movement.Speed;
import exhibition.module.impl.other.ChestStealer;
import exhibition.module.impl.other.HackerDetect;
import exhibition.module.impl.other.PingSpoof;
import exhibition.util.HypixelUtil;
import java.io.IOException;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.client.C00PacketKeepAlive;

public class GuiDownloadTerrain extends GuiScreen {
   public NetHandlerPlayClient netHandlerPlayClient;
   public int progress;
   public boolean L;
   public GuiScreen C;
   public LoadingScreenBackground Q = CustomLoadingScreenManager.getLoadingScreenBackground();
   public static final long c = -2717602318433386497L;
   public static final long d = 1500L;

   public GuiDownloadTerrain(NetHandlerPlayClient var1) {
      this.netHandlerPlayClient = var1;
   }

   public void keyTyped(char var1, int var2) throws IOException {
   }

   public void initGui() {
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.cancel", new Object[0])));
      Module[] var2 = new Module[]{(Module)Client.getModuleManager().getObjectForClass(Phase.class), (Module)Client.getModuleManager().getObjectForClass(PingSpoof.class), (Module)Client.getModuleManager().getObjectForClass(LagExploit.class), (Module)Client.getModuleManager().getObjectForClass(KillAura.class), (Module)Client.getModuleManager().getObjectForClass(Fly.class), (Module)Client.getModuleManager().getObjectForClass(Speed.class), (Module)Client.getModuleManager().getObjectForClass(Scaffold.class), (Module)Client.getModuleManager().getObjectForClass(LongJump.class), (Module)Client.getModuleManager().getObjectForClass(ChestStealer.class), (Module)Client.getModuleManager().getObjectForClass(InventoryCleaner.class)};

      for(Module var6 : var2) {
         if (var6.isEnabled()) {
            var6.toggle();
         }
      }

      Client.tickCountdown = 0;
      Client.entityLivingBase = null;
      if (Client.getModuleManager().isClass(AutoFish.class)) {
         ((AutoFish)Client.getModuleManager().getObjectForClass(AutoFish.class)).toggle();
         NotificationManager.getInstance().postNotification("Server Change", "Blub Blub Blub.", d, NotificationType.notificationType);
      }

      if (Client.getModuleManager().isClass(HackerDetect.class)) {
         HackerDetect var7 = (HackerDetect)((HackerDetect)Client.getModuleManager().getObjectForClass(HackerDetect.class)).getModule();
         var7.resetCageTracking();
      }

      NcpCheckManager.INSTANCE.reset();
      if (Teleport.teleportActive) {
         Teleport.cancelRequested = true;
      }

      Client.INSTANCE.arrayBlockingQueue.clear();
      if (Client.INSTANCE.hypixelApiKey != null && Client.INSTANCE.hypixelApiKey.equals("")) {
         Client.INSTANCE.hypixelApiKey = null;
      }

      if (!(Boolean)ClickGuiSettings.keepPriority.getValue()) {
         TargetManager.clear();
      }

      for(Module var11 : (Module[])Client.getModuleManager().getObjArray()) {
         var11.onWorldJoin();
      }

      if (this.mc.getCurrentServerData() != null) {
         if (HypixelUtil.isHypixelScoreboard()) {
            DiscordRpcManager.updatePresence("In Game", "Playing Hypixel");
         } else {
            DiscordRpcManager.updatePresence("In Game", "Playing on a server");
         }
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 0) {
         this.L = true;
         this.mc.displayGuiScreen(this.C);
      }

   }

   public void updateScreen() {
      ++this.progress;
      if (this.progress % 20 == 0) {
         this.netHandlerPlayClient.addToSendQueue(new C00PacketKeepAlive());
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      if (this.Q != null) {
         this.Q.renderBackground(this.width, this.height);
      } else {
         this.drawBackground(0);
      }

      this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingTerrain", new Object[0]), this.width / 2, this.height / 2 - 50, (int)c);
      super.drawScreen(var1, var2, var3);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
