package net.minecraft.client.network;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterables;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

public class OldServerPinger$2$1 extends SimpleChannelInboundHandler {
   final OldServerPinger$2 this$1;

   OldServerPinger$2$1(OldServerPinger$2 var1) {
      this.this$1 = var1;
   }

   public void channelActive(ChannelHandlerContext var1) throws Exception {
      super.channelActive(var1);
      ByteBuf var3 = Unpooled.buffer();

      try {
         var3.writeByte(254);
         var3.writeByte(1);
         var3.writeByte(250);
         char[] var4 = "MC|PingHost".toCharArray();
         var3.writeShort(var4.length);

         for(char var8 : var4) {
            var3.writeChar(var8);
         }

         var3.writeShort(7 + 2 * this.this$1.val$serveraddress.getIP().length());
         var3.writeByte(127);
         var4 = this.this$1.val$serveraddress.getIP().toCharArray();
         var3.writeShort(var4.length);

         for(char var16 : var4) {
            var3.writeChar(var16);
         }

         var3.writeInt(this.this$1.val$serveraddress.getPort());
         var1.channel().writeAndFlush(var3).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
      } finally {
         var3.release();
      }

   }

   public void channelRead0(ChannelHandlerContext var1, ByteBuf var2) throws Exception {
      short var3 = var2.readUnsignedByte();
      if (var3 == 255) {
         String var4 = new String(var2.readBytes(var2.readShort() * 2).array(), Charsets.UTF_16BE);
         String[] var5 = (String[])Iterables.toArray(OldServerPinger.PING_RESPONSE_SPLITTER.split(var4), String.class);
         if ("§1".equals(var5[0])) {
            int var6 = MathHelper.parseIntWithDefault(var5[1], 0);
            String var7 = var5[2];
            String var8 = var5[3];
            int var9 = MathHelper.parseIntWithDefault(var5[4], -1);
            int var10 = MathHelper.parseIntWithDefault(var5[5], -1);
            this.this$1.val$server.version = -1;
            this.this$1.val$server.gameVersion = var7;
            this.this$1.val$server.serverMOTD = var8;
            this.this$1.val$server.populationInfo = String.valueOf(EnumChatFormatting.GRAY) + var9 + String.valueOf(EnumChatFormatting.DARK_GRAY) + "/" + String.valueOf(EnumChatFormatting.GRAY) + var10;
         }
      }

      var1.close();
   }

   public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) throws Exception {
      var1.close();
   }

   public void channelRead0(ChannelHandlerContext var1, Object var2) throws Exception {
      this.channelRead0(var1, (ByteBuf)var2);
   }
}
