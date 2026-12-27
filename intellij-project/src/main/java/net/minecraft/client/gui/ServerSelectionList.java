package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.LanServerDetector$LanServer;

public class ServerSelectionList extends GuiListExtended {
   public final GuiMultiplayer owner;
   public final List serverListInternet = Lists.newArrayList();
   public final List serverListLan = Lists.newArrayList();
   public final GuiListExtended$IGuiListEntry lanScanEntry = new ServerListEntryLanScan();
   public int selectedSlotIndex = -1;

   public ServerSelectionList(GuiMultiplayer var1, Minecraft var2, int var3, int var4, int var5, int var6, int var7) {
      super(var2, var3, var4, var5, var6, var7);
      this.owner = var1;
   }

   public GuiListExtended$IGuiListEntry getListEntry(int var1) {
      if (var1 < this.serverListInternet.size()) {
         return (GuiListExtended$IGuiListEntry)this.serverListInternet.get(var1);
      } else {
         var1 -= this.serverListInternet.size();
         if (var1 == 0) {
            return this.lanScanEntry;
         } else {
            --var1;
            return (GuiListExtended$IGuiListEntry)this.serverListLan.get(var1);
         }
      }
   }

   public int getSize() {
      return this.serverListInternet.size() + 1 + this.serverListLan.size();
   }

   public void setSelectedSlotIndex(int var1) {
      this.selectedSlotIndex = var1;
   }

   public boolean isSelected(int var1) {
      return var1 == this.selectedSlotIndex;
   }

   public int v() {
      return this.selectedSlotIndex;
   }

   public void d(ServerList var1) {
      this.serverListInternet.clear();

      for(int var3 = 0; var3 < var1.countServers(); ++var3) {
         this.serverListInternet.add(new ServerListEntryNormal(this.owner, var1.getServerData(var3)));
      }

   }

   public void E(List var1) {
      this.serverListLan.clear();

      for(LanServerDetector$LanServer var4 : client.util.DecompilerRuntime.<LanServerDetector$LanServer>asIterable(var1)) {
         this.serverListLan.add(new ServerListEntryLanDetected(this.owner, var4));
      }

   }

   public int getScrollBarX() {
      return super.getScrollBarX() + 30;
   }

   public int getListWidth() {
      return super.getListWidth() + 85;
   }
}
