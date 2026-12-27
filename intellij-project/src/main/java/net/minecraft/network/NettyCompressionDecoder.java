package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public class NettyCompressionDecoder extends ByteToMessageDecoder {
   public final Inflater inflater;
   public int treshold;
   public static final long b = 7992908131831119872L;

   public NettyCompressionDecoder(int var1) {
      this.treshold = var1;
      this.inflater = new Inflater();
   }

   public void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) throws DataFormatException, Exception {
      if (var2.readableBytes() != 0) {
         PacketBuffer var5 = new PacketBuffer(var2);
         int var6 = var5.readVarIntFromBuffer();
         if (var6 == 0) {
            var3.add(var5.readBytes(var5.readableBytes()));
         } else {
            if (var6 < this.treshold) {
               throw new DecoderException("Badly compressed packet - size of " + var6 + " is below server threshold of " + this.treshold);
            }

            if (var6 > (int)b) {
               throw new DecoderException("Badly compressed packet - size of " + var6 + " is larger than protocol maximum of 2097152");
            }

            byte[] var7 = new byte[var5.readableBytes()];
            var5.readBytes(var7);
            this.inflater.setInput(var7);
            byte[] var8 = new byte[var6];
            this.inflater.inflate(var8);
            var3.add(Unpooled.wrappedBuffer(var8));
            this.inflater.reset();
         }
      }

   }

   public void setCompressionTreshold(int var1) {
      this.treshold = var1;
   }
}
