package net.minecraft.network;

import com.google.common.collect.Lists;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.LazyLoadBase;
import net.minecraft.util.ReportedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetworkSystem {
   public static final Logger logger = LogManager.getLogger();
   public static final LazyLoadBase eventLoops = new NetworkSystem$1();
   public static final LazyLoadBase SERVER_EPOLL_EVENTLOOP = new NetworkSystem$2();
   public static final LazyLoadBase L = new NetworkSystem$3();
   public final MinecraftServer mcServer;
   public volatile boolean isAlive;
   public final List endpoints = Collections.synchronizedList(Lists.newArrayList());
   public final List networkManagers = Collections.synchronizedList(Lists.newArrayList());

   public NetworkSystem(MinecraftServer var1) {
      this.mcServer = var1;
      this.isAlive = true;
   }

   public void addLanEndpoint(InetAddress var1, int var2) throws IOException {
      synchronized(this.endpoints) {
         Class var5;
         LazyLoadBase var6;
         if (Epoll.isAvailable() && this.mcServer.shouldUseNativeTransport()) {
            var5 = EpollServerSocketChannel.class;
            var6 = SERVER_EPOLL_EVENTLOOP;
            logger.info("Using epoll channel type");
         } else {
            var5 = NioServerSocketChannel.class;
            var6 = eventLoops;
            logger.info("Using default channel type");
         }

         this.endpoints.add(((ServerBootstrap)((ServerBootstrap)(new ServerBootstrap()).channel(var5)).childHandler(new NetworkSystem$4(this)).group((EventLoopGroup)var6.getValue()).localAddress(var1, var2)).bind().syncUninterruptibly());
      }
   }

   public SocketAddress addLocalEndpoint() {
      ChannelFuture var1;
      synchronized(this.endpoints) {
         var1 = ((ServerBootstrap)((ServerBootstrap)(new ServerBootstrap()).channel(LocalServerChannel.class)).childHandler(new NetworkSystem$5(this)).group((EventLoopGroup)eventLoops.getValue()).localAddress(LocalAddress.ANY)).bind().syncUninterruptibly();
         this.endpoints.add(var1);
      }

      return var1.channel().localAddress();
   }

   public void terminateEndpoints() {
      this.isAlive = false;

      for(ChannelFuture var3 : client.util.DecompilerRuntime.<ChannelFuture>asIterable(this.endpoints)) {
         try {
            var3.channel().close().sync();
         } catch (InterruptedException var5) {
            logger.error("Interrupted whilst closing channel");
         }
      }

   }

   public void networkTick() {
      synchronized(this.networkManagers) {
         Iterator var3 = this.networkManagers.iterator();

         while(var3.hasNext()) {
            NetworkManager var4 = (NetworkManager)var3.next();
            if (!var4.hasNoChannel()) {
               if (!var4.isChannelOpen()) {
                  var3.remove();
                  var4.checkDisconnected();
               } else {
                  try {
                     var4.processReceivedPackets();
                  } catch (Exception var9) {
                     if (var4.isLocalChannel()) {
                        CrashReport var11 = CrashReport.makeCrashReport(var9, "Ticking memory connection");
                        CrashReportCategory var7 = var11.makeCategory("Ticking connection");
                        var7.addCrashSectionCallable("Connection", new NetworkSystem$6(this, var4));
                        throw new ReportedException(var11);
                     }

                     logger.warn("Failed to handle packet for " + String.valueOf(var4.getRemoteAddress()), var9);
                     ChatComponentText var6 = new ChatComponentText("Internal server error");
                     var4.sendPacket(new S40PacketDisconnect(var6), new NetworkSystem$7(this, var4, var6), new GenericFutureListener[0]);
                     var4.disableAutoRead();
                  }
               }
            }
         }

      }
   }

   public MinecraftServer getServer() {
      return this.mcServer;
   }
}
