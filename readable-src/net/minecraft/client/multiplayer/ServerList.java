package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import java.io.File;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerList {
   public static final Logger logger = LogManager.getLogger();
   public final Minecraft mc;
   public final List servers = Lists.newArrayList();

   public ServerList(Minecraft var1) {
      this.mc = var1;
      this.loadServerList();
   }

   public void loadServerList() {
      try {
         this.servers.clear();
         NBTTagCompound var2 = CompressedStreamTools.read(new File(this.mc.mcDataDir, "servers.dat"));
         if (var2 == null) {
            return;
         }

         NBTTagList var3 = var2.getTagList("servers", 10);
         int var4 = 0;
         if (var4 < var3.tagCount()) {
            this.servers.add(ServerData.getServerDataFromNBTCompound(var3.getCompoundTagAt(var4)));
            ++var4;
         }
      } catch (Exception var5) {
         logger.error("Couldn't load server list", var5);
      }

   }

   public void saveServerList() {
      try {
         NBTTagList var2 = new NBTTagList();
         Iterator var3 = this.servers.iterator();
         if (var3.hasNext()) {
            ServerData var4 = (ServerData)var3.next();
            var2.appendTag(var4.getNBTCompound());
         }

         NBTTagCompound var6 = new NBTTagCompound();
         var6.setTag("servers", var2);
         CompressedStreamTools.safeWrite(var6, new File(this.mc.mcDataDir, "servers.dat"));
      } catch (Exception var5) {
         logger.error("Couldn't save server list", var5);
      }

   }

   public ServerData getServerData(int var1) {
      return (ServerData)this.servers.get(var1);
   }

   public void removeServerData(int var1) {
      this.servers.remove(var1);
   }

   public void addServerData(ServerData var1) {
      this.servers.add(var1);
   }

   public int countServers() {
      return this.servers.size();
   }

   public void swapServers(int var1, int var2) {
      ServerData var3 = this.getServerData(var1);
      this.servers.set(var1, this.getServerData(var2));
      this.servers.set(var2, var3);
      this.saveServerList();
   }

   public void a(int var1, ServerData var2) {
      this.servers.set(var1, var2);
   }

   public static void l(ServerData var0) {
      ServerList var2 = new ServerList(Minecraft.getMinecraft());
      var2.loadServerList();
      int var3 = 0;
      if (var3 < var2.countServers()) {
         ServerData var4 = var2.getServerData(var3);
         if (var4.serverName.equals(var0.serverName) && var4.serverIP.equals(var0.serverIP)) {
            var2.a(var3, var0);
         }

         ++var3;
      }

      var2.saveServerList();
   }
}
