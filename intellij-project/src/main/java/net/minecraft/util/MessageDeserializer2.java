package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.CorruptedFrameException;
import java.util.List;
import net.minecraft.network.PacketBuffer;

public class MessageDeserializer2 extends ByteToMessageDecoder {
   public static final String a = "length wider than 21-bit";

   public void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) throws Exception {
      var2.markReaderIndex();
      byte[] var5 = new byte[3];

      for(int var6 = 0; var6 < var5.length; ++var6) {
         if (!var2.isReadable()) {
            var2.resetReaderIndex();
            return;
         }

         var5[var6] = var2.readByte();
         if (var5[var6] >= 0) {
            PacketBuffer var7 = new PacketBuffer(Unpooled.wrappedBuffer(var5));

            try {
               int var8 = var7.readVarIntFromBuffer();
               if (var2.readableBytes() < var8) {
                  var2.resetReaderIndex();
                  return;
               }

               var3.add(var2.readBytes(var8));
            } finally {
               var7.release();
            }

            return;
         }
      }

      throw new CorruptedFrameException("length wider than 21-bit");
   }
}
