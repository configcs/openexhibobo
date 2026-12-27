package net.minecraft.client.multiplayer;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadLanServerPing extends Thread {
   public static final AtomicInteger v = new AtomicInteger(0);
   public static final Logger logger = LogManager.getLogger();
   public final String j;
   public final DatagramSocket socket;
   public boolean isStopping = true;
   public final String l;
   public static final long c = 1500L;

   public ThreadLanServerPing(String var1, String var2) throws IOException {
      super("LanServerPinger #" + v.incrementAndGet());
      this.j = var1;
      this.l = var2;
      this.setDaemon(true);
      this.socket = new DatagramSocket();
   }

   public void run() {
      String var2 = getPingResponse(this.j, this.l);
      byte[] var3 = var2.getBytes();

      while(!this.isInterrupted() && this.isStopping) {
         try {
            InetAddress var4 = InetAddress.getByName("224.0.2.60");
            DatagramPacket var5 = new DatagramPacket(var3, var3.length, var4, 4445);
            this.socket.send(var5);
         } catch (IOException var7) {
            logger.warn("LanServerPinger: " + var7.getMessage());
            break;
         }

         try {
            sleep(c);
         } catch (InterruptedException var6) {
            break;
         }
      }

   }

   public void interrupt() {
      super.interrupt();
      this.isStopping = false;
   }

   public static String getPingResponse(String var0, String var1) {
      return "[MOTD]" + var0 + "[/MOTD][AD]" + var1 + "[/AD]";
   }

   public static String getMotdFromPingResponse(String var0) {
      int var1 = var0.indexOf("[MOTD]");
      if (var1 < 0) {
         return "missing no";
      } else {
         int var2 = var0.indexOf("[/MOTD]", var1 + "[MOTD]".length());
         return var2 < var1 ? "missing no" : var0.substring(var1 + "[MOTD]".length(), var2);
      }
   }

   public static String getAdFromPingResponse(String var0) {
      int var1 = var0.indexOf("[/MOTD]");
      if (var1 < 0) {
         return null;
      } else {
         int var2 = var0.indexOf("[/MOTD]", var1 + "[/MOTD]".length());
         if (var2 >= 0) {
            return null;
         } else {
            int var3 = var0.indexOf("[AD]", var1 + "[/MOTD]".length());
            if (var3 < 0) {
               return null;
            } else {
               int var4 = var0.indexOf("[/AD]", var3 + "[AD]".length());
               return var4 < var3 ? null : var0.substring(var3 + "[AD]".length(), var4);
            }
         }
      }
   }
}
