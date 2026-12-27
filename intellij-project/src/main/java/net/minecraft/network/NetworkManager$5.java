package net.minecraft.network;

import client.minecraft.ViaLoadingBase;
import client.network.via.CompressionNames;
import com.viaversion.viaversion.connection.UserConnectionImpl;
import com.viaversion.viaversion.protocol.ProtocolPipelineImpl;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.minecraft.util.MessageDeserializer;
import net.minecraft.util.MessageDeserializer2;
import net.minecraft.util.MessageSerializer;
import net.minecraft.util.MessageSerializer2;

public class NetworkManager$5 extends ChannelInitializer {
   final NetworkManager val$networkmanager;

   NetworkManager$5(NetworkManager var1) {
      this.val$networkmanager = var1;
   }

   public void initChannel(Channel var1) throws Exception {
      try {
         var1.config().setOption(ChannelOption.TCP_NODELAY, Boolean.TRUE);
      } catch (ChannelException var3) {
      }

      var1.pipeline().addLast("timeout", new ReadTimeoutHandler(30)).addLast("splitter", new MessageDeserializer2()).addLast("decoder", new MessageDeserializer(EnumPacketDirection.CLIENTBOUND)).addLast("prepender", new MessageSerializer2()).addLast("encoder", new MessageSerializer(EnumPacketDirection.SERVERBOUND)).addLast("packet_handler", this.val$networkmanager);
      if (var1 instanceof SocketChannel && ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() != 47) {
         UserConnectionImpl var2 = new UserConnectionImpl(var1, true);
         new ProtocolPipelineImpl(var2);
         var1.pipeline().addLast(new ChannelHandler[]{new CompressionNames(var2)});
      }

   }
}
