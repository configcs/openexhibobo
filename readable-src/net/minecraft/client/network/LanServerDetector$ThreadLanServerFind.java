package net.minecraft.client.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import org.apache.logging.log4j.Logger;

public class LanServerDetector$ThreadLanServerFind extends Thread {
   public final LanServerDetector$LanServerList localServerList;
   public final InetAddress broadcastAddress;
   public final MulticastSocket socket;

   public LanServerDetector$ThreadLanServerFind(LanServerDetector$LanServerList var1) throws IOException {
      super("LanServerDetector #" + LanServerDetector.M.incrementAndGet());
      this.localServerList = var1;
      this.setDaemon(true);
      this.socket = new MulticastSocket(4445);
      this.broadcastAddress = InetAddress.getByName("224.0.2.60");
      this.socket.setSoTimeout(5000);
      this.socket.joinGroup(this.broadcastAddress);
   }

   public void run() {
      byte[] var2 = new byte[1024];

      while(!this.isInterrupted()) {
         DatagramPacket var3 = new DatagramPacket(var2, var2.length);

         try {
            this.socket.receive(var3);
         } catch (SocketTimeoutException var6) {
            continue;
         } catch (IOException var7) {
            LanServerDetector.logger.error("Couldn't ping server", var7);
            break;
         }

         String var4 = new String(var3.getData(), var3.getOffset(), var3.getLength());
         Logger var10000 = LanServerDetector.logger;
         String var10001 = String.valueOf(var3.getAddress());
         var10000.debug(var10001 + ": " + var4);
         this.localServerList.D(var4, var3.getAddress());
      }

      try {
         this.socket.leaveGroup(this.broadcastAddress);
      } catch (IOException var5) {
      }

      this.socket.close();
   }
}
