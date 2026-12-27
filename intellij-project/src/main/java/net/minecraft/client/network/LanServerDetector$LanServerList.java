package net.minecraft.client.network;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.multiplayer.ThreadLanServerPing;

public class LanServerDetector$LanServerList {
   public List listOfLanServers = Lists.newArrayList();
   boolean wasUpdated;

   public synchronized boolean getWasUpdated() {
      return this.wasUpdated;
   }

   public synchronized void setWasNotUpdated() {
      this.wasUpdated = false;
   }

   public synchronized List getLanServers() {
      return Collections.unmodifiableList(this.listOfLanServers);
   }

   public synchronized void D(String var1, InetAddress var2) {
      String var4 = ThreadLanServerPing.getMotdFromPingResponse(var1);
      String var5 = ThreadLanServerPing.getAdFromPingResponse(var1);
      if (var5 != null) {
         String var10000 = var2.getHostAddress();
         var5 = var10000 + ":" + var5;
         boolean var6 = false;

         for(LanServerDetector$LanServer var8 : client.util.DecompilerRuntime.<LanServerDetector$LanServer>asIterable(this.listOfLanServers)) {
            if (var8.J().equals(var5)) {
               var8.updateLastSeen();
               var6 = true;
               break;
            }
         }

         if (!var6) {
            this.listOfLanServers.add(new LanServerDetector$LanServer(var4, var5));
            this.wasUpdated = true;
         }
      }

   }
}
