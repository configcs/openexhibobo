package net.minecraft.client.gui;

import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import client.management.DiscordRpcManager;
import client.minecraft.ViaMCP;
import client.network.IpCheckThread;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import exhibition.gui.altmanager.GuiAltManager;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.LanServerDetector$LanServer;
import net.minecraft.client.network.LanServerDetector$LanServerList;
import net.minecraft.client.network.LanServerDetector$ThreadLanServerFind;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.resources.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

public class GuiMultiplayer extends GuiScreen implements GuiYesNoCallback {
   public static final Logger logger = LogManager.getLogger();
   public final OldServerPinger oldServerPinger = new OldServerPinger();
   public GuiScreen parentScreen;
   public ServerSelectionList serverListSelector;
   public ServerList savedServerList;
   public GuiButton btnEditServer;
   public GuiButton btnSelectServer;
   public GuiButton btnDeleteServer;
   public boolean deletingServer;
   public boolean addingServer;
   public boolean editingServer;
   public boolean directConnect;
   public String hoveringText;
   public ServerData selectedServer;
   public LanServerDetector$LanServerList lanServerList;
   public LanServerDetector$ThreadLanServerFind lanServerDetector;
   public boolean initialized;

   public GuiMultiplayer(GuiScreen var1) {
      this.parentScreen = var1;
   }

   public void initGui() {
      DiscordRpcManager.updatePresence("Multiplayer Menu", "Browsing Servers");
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      if (!this.initialized) {
         this.initialized = true;
         this.savedServerList = new ServerList(this.mc);
         this.savedServerList.loadServerList();
         this.lanServerList = new LanServerDetector$LanServerList();

         try {
            this.lanServerDetector = new LanServerDetector$ThreadLanServerFind(this.lanServerList);
            this.lanServerDetector.start();
         } catch (Exception var3) {
            logger.warn("Unable to start LAN server detection: " + var3.getMessage());
         }

         this.serverListSelector = new ServerSelectionList(this, this.mc, this.width, this.height, 32, this.height - 64, 36);
         this.serverListSelector.d(this.savedServerList);
      } else {
         this.serverListSelector.setDimensions(this.width, this.height, 32, this.height - 64);
      }

      this.createButtons();
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.serverListSelector.handleMouseInput();
   }

   public void createButtons() {
      this.buttonList.add(this.btnEditServer = new GuiButton(7, this.width / 2 - 154, this.height - 28, 70, 20, I18n.format("selectServer.edit", new Object[0])));
      this.buttonList.add(this.btnDeleteServer = new GuiButton(2, this.width / 2 - 74, this.height - 28, 70, 20, I18n.format("selectServer.delete", new Object[0])));
      this.buttonList.add(this.btnSelectServer = new GuiButton(1, this.width / 2 - 154, this.height - 52, 100, 20, I18n.format("selectServer.select", new Object[0])));
      this.buttonList.add(new GuiButton(4, this.width / 2 - 50, this.height - 52, 100, 20, I18n.format("selectServer.direct", new Object[0])));
      this.buttonList.add(new GuiButton(3, this.width / 2 + 4 + 50, this.height - 52, 100, 20, I18n.format("selectServer.add", new Object[0])));
      this.buttonList.add(new GuiButton(8, this.width / 2 + 4, this.height - 28, 70, 20, I18n.format("selectServer.refresh", new Object[0])));
      this.buttonList.add(new GuiButton(0, this.width / 2 + 4 + 76, this.height - 28, 75, 20, I18n.format("gui.cancel", new Object[0])));
      this.buttonList.add(new GuiButton(420, this.width / 2 + 4 + 154, this.height - 52, 50, 20, "Check IP"));
      this.buttonList.add(new GuiButton(6969, this.width / 2 + 4 + 154, this.height - 28, 50, 20, "Alt Man"));
      this.buttonList.add(ViaMCP.INSTANCE.getProtocolSlider());
      this.selectServer(this.serverListSelector.v());
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.lanServerList.getWasUpdated()) {
         List var1 = this.lanServerList.getLanServers();
         this.lanServerList.setWasNotUpdated();
         this.serverListSelector.E(var1);
      }

      this.oldServerPinger.pingPendingNetworks();
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      if (this.lanServerDetector != null) {
         this.lanServerDetector.interrupt();
         this.lanServerDetector = null;
      }

      this.oldServerPinger.clearPendingNetworks();
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         GuiListExtended$IGuiListEntry var3 = this.serverListSelector.v() < 0 ? null : this.serverListSelector.getListEntry(this.serverListSelector.v());
         if (var1.id == 2 && var3 instanceof ServerListEntryNormal) {
            String var10 = ((ServerListEntryNormal)var3).getServerData().serverName;
            if (var10 != null) {
               this.deletingServer = true;
               String var5 = I18n.format("selectServer.deleteQuestion", new Object[0]);
               String var6 = "'" + var10 + "' " + I18n.format("selectServer.deleteWarning", new Object[0]);
               String var7 = I18n.format("selectServer.deleteButton", new Object[0]);
               String var8 = I18n.format("gui.cancel", new Object[0]);
               GuiYesNo var9 = new GuiYesNo(this, var5, var6, var7, var8, this.serverListSelector.v());
               this.mc.displayGuiScreen(var9);
            }
         } else if (var1.id == 1) {
            this.connectToSelected();
         } else if (var1.id == 4) {
            this.directConnect = true;
            this.mc.displayGuiScreen(new GuiScreenServerList(this, this.selectedServer = new ServerData(I18n.format("selectServer.defaultName", new Object[0]), "", false)));
         } else if (var1.id == 3) {
            this.addingServer = true;
            this.mc.displayGuiScreen(new GuiScreenAddServer(this, this.selectedServer = new ServerData(I18n.format("selectServer.defaultName", new Object[0]), "", false)));
         } else if (var1.id == 7 && var3 instanceof ServerListEntryNormal) {
            this.editingServer = true;
            ServerData var4 = ((ServerListEntryNormal)var3).getServerData();
            this.selectedServer = new ServerData(var4.serverName, var4.serverIP, false);
            this.selectedServer.copyFrom(var4);
            this.mc.displayGuiScreen(new GuiScreenAddServer(this, this.selectedServer));
         } else if (var1.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (var1.id == 8) {
            this.refreshServerList();
         } else if (var1.id == 420) {
            (new IpCheckThread()).start();
         } else if (var1.id == 6969) {
            this.mc.displayGuiScreen(new GuiAltManager(this));
         }
      }

   }

   public void refreshServerList() {
      this.mc.displayGuiScreen(new GuiMultiplayer(this.parentScreen));
   }

   public void confirmClicked(boolean var1, int var2) {
      GuiListExtended$IGuiListEntry var4 = this.serverListSelector.v() < 0 ? null : this.serverListSelector.getListEntry(this.serverListSelector.v());
      if (this.deletingServer) {
         this.deletingServer = false;
         if (var1 && var4 instanceof ServerListEntryNormal) {
            this.savedServerList.removeServerData(this.serverListSelector.v());
            this.savedServerList.saveServerList();
            this.serverListSelector.setSelectedSlotIndex(-1);
            this.serverListSelector.d(this.savedServerList);
         }

         this.mc.displayGuiScreen(this);
      } else if (this.directConnect) {
         this.directConnect = false;
         if (var1) {
            this.E(this.selectedServer);
         } else {
            this.mc.displayGuiScreen(this);
         }
      } else if (this.addingServer) {
         this.addingServer = false;
         if (var1) {
            this.savedServerList.addServerData(this.selectedServer);
            this.savedServerList.saveServerList();
            this.serverListSelector.setSelectedSlotIndex(-1);
            this.serverListSelector.d(this.savedServerList);
         }

         this.mc.displayGuiScreen(this);
      } else if (this.editingServer) {
         this.editingServer = false;
         if (var1 && var4 instanceof ServerListEntryNormal) {
            ServerData var5 = ((ServerListEntryNormal)var4).getServerData();
            var5.serverName = this.selectedServer.serverName;
            var5.serverIP = this.selectedServer.serverIP;
            var5.copyFrom(this.selectedServer);
            this.savedServerList.saveServerList();
            this.serverListSelector.d(this.savedServerList);
         }

         this.mc.displayGuiScreen(this);
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      int var4 = this.serverListSelector.v();
      GuiListExtended$IGuiListEntry var5 = var4 < 0 ? null : this.serverListSelector.getListEntry(var4);
      if (var2 == 63) {
         this.refreshServerList();
      } else if (var4 >= 0) {
         if (var2 == 200) {
            if (isShiftKeyDown()) {
               if (var4 > 0 && var5 instanceof ServerListEntryNormal) {
                  this.savedServerList.swapServers(var4, var4 - 1);
                  this.selectServer(this.serverListSelector.v() - 1);
                  this.serverListSelector.scrollBy(-this.serverListSelector.getSlotHeight());
                  this.serverListSelector.d(this.savedServerList);
               }
            } else if (var4 > 0) {
               this.selectServer(this.serverListSelector.v() - 1);
               this.serverListSelector.scrollBy(-this.serverListSelector.getSlotHeight());
               if (this.serverListSelector.getListEntry(this.serverListSelector.v()) instanceof ServerListEntryLanScan) {
                  if (this.serverListSelector.v() > 0) {
                     this.selectServer(this.serverListSelector.getSize() - 1);
                     this.serverListSelector.scrollBy(-this.serverListSelector.getSlotHeight());
                  } else {
                     this.selectServer(-1);
                  }
               }
            } else {
               this.selectServer(-1);
            }
         } else if (var2 == 208) {
            if (isShiftKeyDown()) {
               if (var4 < this.savedServerList.countServers() - 1) {
                  this.savedServerList.swapServers(var4, var4 + 1);
                  this.selectServer(var4 + 1);
                  this.serverListSelector.scrollBy(this.serverListSelector.getSlotHeight());
                  this.serverListSelector.d(this.savedServerList);
               }
            } else if (var4 < this.serverListSelector.getSize()) {
               this.selectServer(this.serverListSelector.v() + 1);
               this.serverListSelector.scrollBy(this.serverListSelector.getSlotHeight());
               if (this.serverListSelector.getListEntry(this.serverListSelector.v()) instanceof ServerListEntryLanScan) {
                  if (this.serverListSelector.v() < this.serverListSelector.getSize() - 1) {
                     this.selectServer(this.serverListSelector.getSize() + 1);
                     this.serverListSelector.scrollBy(this.serverListSelector.getSlotHeight());
                  } else {
                     this.selectServer(-1);
                  }
               }
            } else {
               this.selectServer(-1);
            }
         } else if (var2 != 28 && var2 != 156) {
            super.keyTyped(var1, var2);
         } else {
            this.actionPerformed((GuiButton)this.buttonList.get(2));
         }
      } else {
         super.keyTyped(var1, var2);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.hoveringText = null;
      this.drawDefaultBackground();
      this.serverListSelector.drawScreen(var1, var2, var3);
      StringBuilder var5 = new StringBuilder(Minecraft.getMinecraft().session.N());

      for(AltAccount var7 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
         if (var7.getDisplayName().contentEquals(var5)) {
            if (var7.getAltStatus() == AltStatus.Banned) {
               var5.insert(0, "§c");
            }

            if (var7.getAltStatus() == AltStatus.TempBan) {
               var5.insert(0, "§6");
            }
         }
      }

      String var8 = "Current Alt: " + String.valueOf(var5);
      this.drawCenteredString(this.fontRendererObj, var8, this.width / 2, 5, 16777215);
      this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.title", new Object[0]), this.width / 2, 20, 16777215);
      super.drawScreen(var1, var2, var3);
      if (this.hoveringText != null) {
         this.drawHoveringText(Lists.newArrayList(Splitter.on("\n").split(this.hoveringText)), var1, var2);
      }

   }

   public void connectToSelected() {
      GuiListExtended$IGuiListEntry var2 = this.serverListSelector.v() < 0 ? null : this.serverListSelector.getListEntry(this.serverListSelector.v());
      if (var2 instanceof ServerListEntryNormal) {
         this.E(((ServerListEntryNormal)var2).getServerData());
      } else if (var2 instanceof ServerListEntryLanDetected) {
         LanServerDetector$LanServer var3 = ((ServerListEntryLanDetected)var2).getLanServer();
         this.E(new ServerData(var3.C(), var3.J(), true));
      }

   }

   public void E(ServerData var1) {
      String var3 = Minecraft.getMinecraft().session.N();
      if (var1.serverIP.toLowerCase().contains("hypixel")) {
         for(AltAccount var5 : client.util.DecompilerRuntime.<AltAccount>asIterable(AltManager.alts)) {
            if (var5.getDisplayName().equals(var3) && (var5.getAltStatus() == AltStatus.Banned || var5.getAltStatus() == AltStatus.TempBan)) {
               GuiIngame$1 var6 = new GuiIngame$1(this, var1);
               this.mc.displayGuiScreen(new GuiYesNo(var6, "§cBanned Account Warning", "You are attempting to connect with a banned account.\nDo you wish to continue?", 9999));
               return;
            }
         }
      }

      this.mc.displayGuiScreen(new GuiConnecting(this, this.mc, var1));
   }

   public void selectServer(int var1) {
      this.serverListSelector.setSelectedSlotIndex(var1);
      GuiListExtended$IGuiListEntry var2 = var1 < 0 ? null : this.serverListSelector.getListEntry(var1);
      this.btnSelectServer.enabled = false;
      this.btnEditServer.enabled = false;
      this.btnDeleteServer.enabled = false;
      if (var2 != null && !(var2 instanceof ServerListEntryLanScan)) {
         this.btnSelectServer.enabled = true;
         if (var2 instanceof ServerListEntryNormal) {
            this.btnEditServer.enabled = true;
            this.btnDeleteServer.enabled = true;
         }
      }

   }

   public OldServerPinger getOldServerPinger() {
      return this.oldServerPinger;
   }

   public void setHoveringText(String var1) {
      this.hoveringText = var1;
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      this.serverListSelector.mouseClicked(var1, var2, var3);
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      this.serverListSelector.mouseReleased(var1, var2, var3);
   }

   public ServerList getServerList() {
      return this.savedServerList;
   }

   public boolean Q(ServerListEntryNormal var1, int var2) {
      return var2 > 0;
   }

   public boolean E(ServerListEntryNormal var1, int var2) {
      return var2 < this.savedServerList.countServers() - 1;
   }

   public void c(ServerListEntryNormal var1, int var2, boolean var3) {
      int var4 = var3 ? 0 : var2 - 1;
      this.savedServerList.swapServers(var2, var4);
      if (this.serverListSelector.v() == var2) {
         this.selectServer(var4);
      }

      this.serverListSelector.d(this.savedServerList);
   }

   public void b(ServerListEntryNormal var1, int var2, boolean var3) {
      int var4 = var3 ? this.savedServerList.countServers() - 1 : var2 + 1;
      this.savedServerList.swapServers(var2, var4);
      if (this.serverListSelector.v() == var2) {
         this.selectServer(var4);
      }

      this.serverListSelector.d(this.savedServerList);
   }

   public void g() {
      if (this.directConnect) {
         this.E(this.selectedServer);
      } else {
         this.connectToSelected();
      }

   }
}
