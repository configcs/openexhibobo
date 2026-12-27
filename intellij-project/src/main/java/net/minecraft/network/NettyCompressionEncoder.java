package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.util.zip.Deflater;

public class NettyCompressionEncoder extends MessageToByteEncoder {
   public final byte[] buffer = new byte[8192];
   public final Deflater deflater;
   public int treshold;

   public NettyCompressionEncoder(int var1) {
      this.treshold = var1;
      this.deflater = new Deflater();
   }

   public void encode(ChannelHandlerContext var1, ByteBuf var2, ByteBuf var3) throws Exception {
      int var5 = var2.readableBytes();
      PacketBuffer var6 = new PacketBuffer(var3);
      if (var5 < this.treshold) {
         var6.writeVarIntToBuffer(0);
         var6.writeBytes(var2);
      } else {
         byte[] var7 = new byte[var5];
         var2.readBytes(var7);
         var6.writeVarIntToBuffer(var7.length);
         this.deflater.setInput(var7, 0, var5);
         this.deflater.finish();

         while(!this.deflater.finished()) {
            int var8 = this.deflater.deflate(this.buffer);
            var6.writeBytes((byte[])this.buffer, 0, var8);
         }

         this.deflater.reset();
      }

   }

   public void setCompressionTreshold(int var1) {
      this.treshold = var1;
   }

   public void encode(ChannelHandlerContext var1, Object var2, ByteBuf var3) throws Exception {
      this.encode(var1, (ByteBuf)var2, var3);
   }
}
