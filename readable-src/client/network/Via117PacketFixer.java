package client.network;

import client.network.via.CursorItemFixHandler;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ServerboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ClientboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;

public class Via117PacketFixer {
   public static void processProtocol1_17To1_16_4(Protocol1_17To1_16_4 var0) {
      if (var0 != null) {
         var0.registerClientbound(ClientboundPackets1_17.PING, ClientboundPackets1_16_2.CONTAINER_ACK, Via117PacketFixer::lambda$fix$0, true);
         var0.registerServerbound(ServerboundPackets1_16_2.CONTAINER_ACK, ServerboundPackets1_17.PONG, Via117PacketFixer::lambda$fix$1, true);
         var0.registerServerbound(ServerboundPackets1_16_2.CONTAINER_CLICK, ServerboundPackets1_17.CONTAINER_CLICK, new CursorItemFixHandler(var0), true);
      }
   }

   public static void lambda$fix$1(PacketWrapper var0) throws InformativeException {
      var0.cancel();
      int var1 = (Integer)var0.read(Types.INT);
      PacketWrapper var2 = var0.create(ServerboundPackets1_17.PONG);
      var2.write(Types.INT, var1);
      var2.sendToServer(Protocol1_17To1_16_4.class);
   }

   public static void lambda$fix$0(PacketWrapper var0) throws InformativeException {
      var0.cancel();
      int var1 = (Integer)var0.read(Types.INT);
      PacketWrapper var2 = var0.create(ClientboundPackets1_16_2.CONTAINER_ACK);
      var2.write(Types.INT, var1);
      var2.send(Protocol1_17To1_16_4.class);
   }
}
