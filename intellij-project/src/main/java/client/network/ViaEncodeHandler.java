package client.network;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.exception.CancelCodecException;
import com.viaversion.viaversion.exception.CancelEncoderException;
import com.viaversion.viaversion.util.PipelineUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;

@Sharable
public class ViaEncodeHandler extends MessageToMessageEncoder {
   public final UserConnection userConnection;

   public ViaEncodeHandler(UserConnection var1) {
      this.userConnection = var1;
   }

   public void encode(ChannelHandlerContext var1, ByteBuf var2, List var3) throws Exception {
      if (!this.userConnection.checkOutgoingPacket()) {
         throw CancelEncoderException.generate((Throwable)null);
      } else if (!this.userConnection.shouldTransformPacket()) {
         var3.add(var2.retain());
      } else {
         ByteBuf var5 = var1.alloc().buffer().writeBytes(var2);

         try {
            this.userConnection.transformOutgoing(var5, CancelEncoderException::generate);
            var3.add(var5.retain());
         } finally {
            var5.release();
         }

      }
   }

   public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) throws Exception {
      if (!PipelineUtil.containsCause(var2, CancelCodecException.class)) {
         super.exceptionCaught(var1, var2);
      }
   }

   public void encode(final ChannelHandlerContext var1, Object var2, List var3) throws Exception {
      this.encode(var1, (ByteBuf)var2, var3);
   }
}
