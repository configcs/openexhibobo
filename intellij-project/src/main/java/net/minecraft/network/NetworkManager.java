package net.minecraft.network;

import client.event.PacketEvent;
import client.management.NotificationType;
import client.misc.StaticStringHolder;
import client.network.ViaPacketTranslator;
import com.google.common.collect.Queues;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.crypto.SecretKey;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.LazyLoadBase;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class NetworkManager extends SimpleChannelInboundHandler {
   public static final Logger logger = LogManager.getLogger();
   public static final Marker logMarkerNetwork = MarkerManager.getMarker("NETWORK");
   public static final Marker logMarkerPackets;
   public static final AttributeKey attrKeyConnectionState;
   public static final LazyLoadBase CLIENT_NIO_EVENTLOOP;
   public static final LazyLoadBase CLIENT_EPOLL_EVENTLOOP;
   public static final LazyLoadBase CLIENT_LOCAL_EVENTLOOP;
   public final EnumPacketDirection direction;
   public final Queue outboundPacketsQueue = Queues.newConcurrentLinkedQueue();
   public final ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock();
   public Channel channel;
   public SocketAddress socketAddress;
   public INetHandler packetListener;
   public IChatComponent terminationReason;
   public boolean isEncrypted;
   public boolean disconnected;

   public NetworkManager(EnumPacketDirection var1) {
      this.direction = var1;
   }

   public void channelActive(ChannelHandlerContext var1) throws Exception {
      super.channelActive(var1);
      this.channel = var1.channel();
      this.socketAddress = this.channel.remoteAddress();

      try {
         this.setConnectionState(EnumConnectionState.HANDSHAKING);
      } catch (Throwable var3) {
         logger.fatal(var3);
      }

   }

   public void setConnectionState(EnumConnectionState var1) {
      this.channel.attr(attrKeyConnectionState).set(var1);
      this.channel.config().setAutoRead(true);
      logger.debug("Enabled auto read");
   }

   public void channelInactive(ChannelHandlerContext var1) throws Exception {
      this.closeChannel(new ChatComponentTranslation("disconnect.endOfStream", new Object[0]));
   }

   public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) throws Exception {
      ChatComponentTranslation var4;
      if (var2 instanceof TimeoutException) {
         var4 = new ChatComponentTranslation("disconnect.timeout", new Object[0]);
      } else {
         var4 = new ChatComponentTranslation("disconnect.genericReason", new Object[]{"Internal Exception: " + String.valueOf(var2)});
      }

      this.closeChannel(var4);
   }

   public void s(ChannelHandlerContext var1, Packet var2) throws Exception {
      PacketEvent var4 = new PacketEvent();
      var4.fire(var2, false);
      if (!var4.isCancelled()) {
         if (this.channel.isOpen()) {
            try {
               if (var2 instanceof S02PacketChat && Minecraft.getMinecraft().thePlayer != null) {
                  S02PacketChat var5 = (S02PacketChat)var2;
                  String var6 = var5.getChatComponent().getFormattedText();
                  if (var6.contains("Ground items will be removed in")) {
                     String var7 = var6.substring(var6.lastIndexOf("in "));
                     NotificationManager.getInstance().postNotification("Server Warning", "Clearlag " + var7, 2500L, NotificationType.notificationType);
                  } else if (var6.contains("Protect your bed and destroy the enemy beds.")) {
                     NotificationManager.getInstance().postNotification("§c§lBedwars Warning (Wait {s} s)", "§lBreaking other's bed will result in a WD ban.", 15000L, NotificationType.notificationType_2);
                  } else if (var6.contains("Use /report to continue helping out the server!")) {
                     NotificationManager.getInstance().postNotification("Ban Warning", "A player was banned in your lobby.", 2500L, NotificationType.notificationType_2);
                  } else if (var6.contains("Gather resources and equipment on your island")) {
                     long var10 = 10000L;
                     NotificationManager.getInstance().postNotification("§c§lSkyWars Warning (Wait {s} s)", "§lUsing LongJump may result in a ban.", var10, NotificationType.notificationType_2);
                     (new Thread(() -> NetworkManager.lambda$channelRead0$0(0))).start();
                  } else if (var6.contains("You are now in ") && !var6.contains("§achannel")) {
                     String var11 = var6.substring(var6.lastIndexOf("in ") + 3);
                     NotificationManager.getInstance().postNotification("Faction Warning", "Chunk: " + var11, 2500L, NotificationType.notificationType_3);
                  }
               }

               var2.processPacket(this.packetListener);
            } catch (ThreadQuickExitException var9) {
            }
         }

      }
   }

   public void setNetHandler(INetHandler var1) {
      Validate.notNull(var1, "packetListener", new Object[0]);
      logger.debug("Set listener of {} to {}", new Object[]{this, var1});
      this.packetListener = var1;
   }

   public void y(Packet var1) {
      if (!var1.getClass().getName().startsWith("net.minecraft.network.play.server") && Client.packetActionTracker != null) {
         Client.packetActionTracker.processPacket(var1);
      }

      if (!ViaPacketTranslator.isPacket(var1)) {
         this.sendPacket(var1);
      }
   }

   public void Z(Packet var1) {
      if (Client.packetLag != null) {
         Client.packetLag.processPacket(var1);
      }

      if (!var1.getClass().getName().startsWith("net.minecraft.network.play.server") && Client.packetActionTracker != null) {
         Client.packetActionTracker.processPacket(var1);
      }

      if (!ViaPacketTranslator.isPacket(var1)) {
         this.sendPacket(var1);
      }
   }

   public void sendPacket(Packet var1) {
      if (this.isChannelOpen()) {
         this.flushOutboundQueue();
         this.dispatchPacket(var1, (GenericFutureListener[])null);
      } else {
         this.readWriteLock.writeLock().lock();

         try {
            this.outboundPacketsQueue.add(new NetworkManager$InboundHandlerTuplePacketListener(var1, (GenericFutureListener[])null));
         } finally {
            this.readWriteLock.writeLock().unlock();
         }
      }

   }

   public void P(Packet var1) {
      PacketEvent var2 = new PacketEvent();
      var2.fire(var1, true);
      if (!var2.isCancelled()) {
         if (!var1.getClass().getName().startsWith("net.minecraft.network.play.server") && Client.packetActionTracker != null) {
            Client.packetActionTracker.processPacket(var1);
         }

         if (!ViaPacketTranslator.isPacket(var1)) {
            this.sendPacket(var1);
         }
      }
   }

   public void sendPacket(Packet var1, GenericFutureListener var2, GenericFutureListener[] var3) {
      if (!var1.getClass().getName().startsWith("net.minecraft.network.play.server") && Client.packetActionTracker != null) {
         Client.packetActionTracker.processPacket(var1);
      }

      if (!ViaPacketTranslator.isPacket(var1)) {
         if (this.isChannelOpen()) {
            this.flushOutboundQueue();
            this.dispatchPacket(var1, (GenericFutureListener[])ArrayUtils.add(var3, 0, var2));
         } else {
            this.readWriteLock.writeLock().lock();

            try {
               this.outboundPacketsQueue.add(new NetworkManager$InboundHandlerTuplePacketListener(var1, (GenericFutureListener[])ArrayUtils.add(var3, 0, var2)));
            } finally {
               this.readWriteLock.writeLock().unlock();
            }
         }

      }
   }

   public void dispatchPacket(Packet var1, GenericFutureListener[] var2) {
      EnumConnectionState var4 = EnumConnectionState.getFromPacket(var1);
      EnumConnectionState var5 = (EnumConnectionState)this.channel.attr(attrKeyConnectionState).get();
      if (var5 != var4) {
         logger.debug("Disabled auto read");
         this.channel.config().setAutoRead(false);
      }

      if (this.channel.eventLoop().inEventLoop()) {
         if (var4 != var5) {
            this.setConnectionState(var4);
         }

         ChannelFuture var6 = this.channel.writeAndFlush(var1);
         if (var2 != null) {
            var6.addListeners(var2);
         }

         var6.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
      } else {
         this.channel.eventLoop().execute(new NetworkManager$4(this, var4, var5, var1, var2));
      }

   }

   public void flushOutboundQueue() {
      if (this.channel != null && this.channel.isOpen()) {
         this.readWriteLock.readLock().lock();

         try {
            while(!this.outboundPacketsQueue.isEmpty()) {
               NetworkManager$InboundHandlerTuplePacketListener var2 = (NetworkManager$InboundHandlerTuplePacketListener)this.outboundPacketsQueue.poll();
               this.dispatchPacket(var2.packet, var2.futureListeners);
            }
         } finally {
            this.readWriteLock.readLock().unlock();
         }
      }

   }

   public void processReceivedPackets() {
      this.flushOutboundQueue();
      if (this.packetListener instanceof ITickable) {
         ((ITickable)this.packetListener).update();
      }

      this.channel.flush();
   }

   public SocketAddress getRemoteAddress() {
      return this.socketAddress;
   }

   public void closeChannel(IChatComponent var1) {
      if (this.channel.isOpen()) {
         this.channel.close().awaitUninterruptibly();
         this.terminationReason = var1;
      }

   }

   public boolean isLocalChannel() {
      return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
   }

   public static NetworkManager createNetworkManagerAndConnect(InetAddress var0, int var1, boolean var2) {
      NetworkManager var4 = new NetworkManager(EnumPacketDirection.CLIENTBOUND);
      Class var5;
      LazyLoadBase var6;
      if (Epoll.isAvailable() && var2) {
         var5 = EpollSocketChannel.class;
         var6 = CLIENT_EPOLL_EVENTLOOP;
      } else {
         var5 = NioSocketChannel.class;
         var6 = CLIENT_NIO_EVENTLOOP;
      }

      ((Bootstrap)((Bootstrap)((Bootstrap)(new Bootstrap()).group((EventLoopGroup)var6.getValue())).handler(new NetworkManager$5(var4))).channel(var5)).connect(var0, var1).syncUninterruptibly();
      return var4;
   }

   public static NetworkManager provideLocalClient(SocketAddress var0) {
      NetworkManager var1 = new NetworkManager(EnumPacketDirection.CLIENTBOUND);
      ((Bootstrap)((Bootstrap)((Bootstrap)(new Bootstrap()).group((EventLoopGroup)CLIENT_LOCAL_EVENTLOOP.getValue())).handler(new NetworkManager$6(var1))).channel(LocalChannel.class)).connect(var0).syncUninterruptibly();
      return var1;
   }

   public void enableEncryption(SecretKey var1) {
      this.isEncrypted = true;
      this.channel.pipeline().addBefore("splitter", "decrypt", new NettyEncryptingDecoder(CryptManager.createNetCipherInstance(2, var1)));
      this.channel.pipeline().addBefore("prepender", "encrypt", new NettyEncryptingEncoder(CryptManager.createNetCipherInstance(1, var1)));
   }

   public boolean getIsencrypted() {
      return this.isEncrypted;
   }

   public boolean isChannelOpen() {
      return this.channel != null && this.channel.isOpen();
   }

   public boolean hasNoChannel() {
      return this.channel == null;
   }

   public INetHandler getNetHandler() {
      return this.packetListener;
   }

   public IChatComponent getExitMessage() {
      return this.terminationReason;
   }

   public void disableAutoRead() {
      this.channel.config().setAutoRead(false);
   }

   public void setCompressionTreshold(int var1) {
      if (var1 >= 0) {
         if (this.channel.pipeline().get("decompress") instanceof NettyCompressionDecoder) {
            ((NettyCompressionDecoder)this.channel.pipeline().get("decompress")).setCompressionTreshold(var1);
         } else {
            this.channel.pipeline().addBefore("decoder", "decompress", new NettyCompressionDecoder(var1));
         }

         if (this.channel.pipeline().get("compress") instanceof NettyCompressionEncoder) {
            ((NettyCompressionEncoder)this.channel.pipeline().get("decompress")).setCompressionTreshold(var1);
         } else {
            this.channel.pipeline().addBefore("encoder", "compress", new NettyCompressionEncoder(var1));
         }
      } else {
         if (this.channel.pipeline().get("decompress") instanceof NettyCompressionDecoder) {
            this.channel.pipeline().remove("decompress");
         }

         if (this.channel.pipeline().get("compress") instanceof NettyCompressionEncoder) {
            this.channel.pipeline().remove("compress");
         }
      }

      this.channel.pipeline().fireUserEventTriggered(new StaticStringHolder());
   }

   public void checkDisconnected() {
      if (this.channel != null && !this.channel.isOpen()) {
         if (!this.disconnected) {
            this.disconnected = true;
            if (this.getExitMessage() != null) {
               this.getNetHandler().onDisconnect(this.getExitMessage());
            } else if (this.getNetHandler() != null) {
               this.getNetHandler().onDisconnect(new ChatComponentText("Disconnected"));
            }
         } else {
            logger.warn("handleDisconnection() called twice");
         }
      }

   }

   public void channelRead0(ChannelHandlerContext var1, Object var2) throws Exception {
      this.s(var1, (Packet)var2);
   }

   public static void lambda$channelRead0$0(long var0) {
      try {
         Thread.sleep(var0);
      } catch (Exception var3) {
      }

      NotificationManager.getInstance().postTyped(var0 / 1000L + " seconds has passed.", "You can now use LongJump.", NotificationType.notificationType_4);
   }

   static {
      logMarkerPackets = MarkerManager.getMarker("NETWORK_PACKETS", logMarkerNetwork);
      attrKeyConnectionState = AttributeKey.valueOf("protocol");
      CLIENT_NIO_EVENTLOOP = new NetworkManager$1();
      CLIENT_EPOLL_EVENTLOOP = new NetworkManager$2();
      CLIENT_LOCAL_EVENTLOOP = new NetworkManager$3();
   }
}
