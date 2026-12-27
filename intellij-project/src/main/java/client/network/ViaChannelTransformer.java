package client.network;

import client.misc.StaticStringHolder;
import com.viaversion.viaversion.api.connection.UserConnection;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public abstract class ViaChannelTransformer extends ChannelInboundHandlerAdapter {
   public static final String VIA_DECODER = "via-decoder";
   public static final String VIA_ENCODER = "via-encoder";
   public final UserConnection userConnection;

   public ViaChannelTransformer(UserConnection var1) {
      this.userConnection = var1;
   }

   public void handlerAdded(ChannelHandlerContext var1) throws Exception {
      super.handlerAdded(var1);
      var1.pipeline().addBefore(this.getDecoderName(), "via-decoder", this.createDecoder());
      var1.pipeline().addBefore(this.getEncoderName(), "via-encoder", this.createEncoder());
   }

   public void userEventTriggered(ChannelHandlerContext var1, Object var2) throws Exception {
      super.userEventTriggered(var1, var2);
      if (var2 instanceof StaticStringHolder) {
         int var4 = var1.pipeline().names().indexOf(this.getDecompressName());
         if (var4 == -1) {
            return;
         }

         if (var4 > var1.pipeline().names().indexOf("via-decoder")) {
            ChannelHandler var5 = var1.pipeline().get("via-decoder");
            ChannelHandler var6 = var1.pipeline().get("via-encoder");
            var1.pipeline().remove(var5);
            var1.pipeline().remove(var6);
            var1.pipeline().addAfter(this.getDecompressName(), "via-decoder", var5);
            var1.pipeline().addAfter(this.getCompressName(), "via-encoder", var6);
         }
      }

   }

   public ViaPacketDecoder createDecoder() {
      return new ViaPacketDecoder(this.userConnection);
   }

   public ViaEncodeHandler createEncoder() {
      return new ViaEncodeHandler(this.userConnection);
   }

   public abstract String getDecoderName();

   public abstract String getEncoderName();

   public abstract String getDecompressName();

   public abstract String getCompressName();

   public UserConnection getUserConnection() {
      return this.userConnection;
   }
}
