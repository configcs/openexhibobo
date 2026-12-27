package net.minecraft.network;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.net.InetSocketAddress;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PingResponseHandler extends ChannelInboundHandlerAdapter {
   public static final Logger logger = LogManager.getLogger();
   public NetworkSystem networkSystem;
   public static final long b = -1038611594268835841L;

   public PingResponseHandler(NetworkSystem var1) {
      this.networkSystem = var1;
   }

   public void channelRead(ChannelHandlerContext var1, Object var2) throws Exception {
      ByteBuf var4 = (ByteBuf)var2;
      var4.markReaderIndex();
      boolean var5 = true;

      try {
         if (var4.readUnsignedByte() == 254) {
            InetSocketAddress var6 = (InetSocketAddress)var1.channel().remoteAddress();
            MinecraftServer var7 = this.networkSystem.getServer();
            int var8 = var4.readableBytes();
            switch (var8) {
               case 0:
                  logger.debug("Ping: (<1.3.x) from {}:{}", new Object[]{var6.getAddress(), var6.getPort()});
                  String var9 = String.format("%s§%d§%d", var7.getMOTD(), var7.getCurrentPlayerCount(), var7.getMaxPlayers());
                  this.writeAndFlush(var1, this.getStringBuffer(var9));
                  break;
               case 1:
                  if (var4.readUnsignedByte() != 1) {
                     return;
                  }

                  logger.debug("Ping: (1.4-1.5.x) from {}:{}", new Object[]{var6.getAddress(), var6.getPort()});
                  String var10 = String.format("§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", 127, var7.getMinecraftVersion(), var7.getMOTD(), var7.getCurrentPlayerCount(), var7.getMaxPlayers());
                  this.writeAndFlush(var1, this.getStringBuffer(var10));
                  break;
               default:
                  boolean var11 = var4.readUnsignedByte() == 1;
                  var11 &= var4.readUnsignedByte() == 250;
                  var11 &= "MC|PingHost".equals(new String(var4.readBytes(var4.readShort() * 2).array(), Charsets.UTF_16BE));
                  int var12 = var4.readUnsignedShort();
                  var11 &= var4.readUnsignedByte() >= 73;
                  var11 &= 3 + var4.readBytes(var4.readShort() * 2).array().length + 4 == var12;
                  var11 &= var4.readInt() <= (int)b;
                  var11 &= var4.readableBytes() == 0;
                  if (!var11) {
                     return;
                  }

                  logger.debug("Ping: (1.6) from {}:{}", new Object[]{var6.getAddress(), var6.getPort()});
                  String var13 = String.format("§1\u0000%d\u0000%s\u0000%s\u0000%d\u0000%d", 127, var7.getMinecraftVersion(), var7.getMOTD(), var7.getCurrentPlayerCount(), var7.getMaxPlayers());
                  ByteBuf var14 = this.getStringBuffer(var13);

                  try {
                     this.writeAndFlush(var1, var14);
                  } finally {
                     var14.release();
                  }
            }

            var4.release();
            var5 = false;
         }
      } catch (RuntimeException var24) {
      } finally {
         if (var5) {
            var4.resetReaderIndex();
            var1.channel().pipeline().remove("legacy_query");
            var1.fireChannelRead(var2);
         }

      }
   }

   public void writeAndFlush(ChannelHandlerContext var1, ByteBuf var2) {
      var1.pipeline().firstContext().writeAndFlush(var2).addListener(ChannelFutureListener.CLOSE);
   }

   public ByteBuf getStringBuffer(String var1) {
      ByteBuf var3 = Unpooled.buffer();
      var3.writeByte(255);
      char[] var4 = var1.toCharArray();
      var3.writeShort(var4.length);

      for(char var8 : var4) {
         var3.writeChar(var8);
      }

      return var3;
   }
}
