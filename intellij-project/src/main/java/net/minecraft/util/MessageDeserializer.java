package net.minecraft.util;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class MessageDeserializer extends ByteToMessageDecoder {
   public static final Logger logger = LogManager.getLogger();
   public static final Marker RECEIVED_PACKET_MARKER;
   public final EnumPacketDirection direction;

   public MessageDeserializer(EnumPacketDirection var1) {
      this.direction = var1;
   }

   public void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) throws IOException, InstantiationException, IllegalAccessException, Exception {
      if (var2.readableBytes() != 0) {
         PacketBuffer var4 = new PacketBuffer(var2);
         int var5 = var4.readVarIntFromBuffer();
         Packet var6 = ((EnumConnectionState)var1.channel().attr(NetworkManager.attrKeyConnectionState).get()).getPacket(this.direction, var5);
         if (var6 == null) {
            throw new IOException("Bad packet id " + var5);
         }

         var6.readPacketData(var4);
         if (var4.readableBytes() > 0) {
            int var10002 = ((EnumConnectionState)var1.channel().attr(NetworkManager.attrKeyConnectionState).get()).getId();
            String var10004 = var6.getClass().getSimpleName();
            int var8 = var4.readableBytes();
            String var9 = var10004;
            int var11 = var10002;
            throw new IOException("Packet " + var11 + "/" + var5 + " (" + var9 + ") was larger than I expected, found " + var8 + " bytes extra whilst reading packet " + var5);
         }

         var3.add(var6);
         if (logger.isDebugEnabled()) {
            logger.debug(RECEIVED_PACKET_MARKER, " IN: [{}:{}] {}", new Object[]{var1.channel().attr(NetworkManager.attrKeyConnectionState).get(), var5, var6.getClass().getName()});
         }
      }

   }

   static {
      RECEIVED_PACKET_MARKER = MarkerManager.getMarker("PACKET_RECEIVED", NetworkManager.logMarkerPackets);
   }
}
