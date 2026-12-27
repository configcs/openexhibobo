package client.network;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.type.types.VarIntType;
import com.viaversion.viaversion.exception.CancelCodecException;
import com.viaversion.viaversion.exception.CancelDecoderException;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.util.PipelineUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.util.List;

@Sharable
public class ViaPacketDecoder extends MessageToMessageDecoder {
   public final UserConnection userConnection;
   public static int lastWindowStateId;

   public ViaPacketDecoder(UserConnection var1) {
      this.userConnection = var1;
   }

   public void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) throws Exception {
      if (!this.userConnection.checkIncomingPacket()) {
         throw CancelDecoderException.generate((Throwable)null);
      } else if (!this.userConnection.shouldTransformPacket()) {
         var3.add(var2.retain());
      } else {
         ByteBuf var5 = var1.alloc().buffer().writeBytes(var2);
         ByteBuf var6 = var5.copy();

         try {
            var6.markReaderIndex();
            int var7 = (new VarIntType()).readPrimitive(var6);
            this.userConnection.transformIncoming(var5, CancelDecoderException::generate);
            var3.add(var5.retain());
            if (var7 == 20 || var7 == 22) {
               var6.resetReaderIndex();
               (new VarIntType()).readPrimitive(var6);
               var6.readUnsignedByte();
               lastWindowStateId = (new VarIntType()).readPrimitive(var6);
            }
         } finally {
            var5.release();
            var6.release();
         }

      }
   }

   public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) throws Exception {
      if (!PipelineUtil.containsCause(var2, CancelCodecException.class)) {
         if (PipelineUtil.containsCause(var2, InformativeException.class) && this.userConnection.getProtocolInfo().getServerState() != State.HANDSHAKE || Via.getManager().debugHandler().enabled()) {
            var2.printStackTrace();
         }

      }
   }

   public void decode(ChannelHandlerContext var1, Object var2, List var3) throws Exception {
      this.decode(var1, (ByteBuf)var2, var3);
   }
}
