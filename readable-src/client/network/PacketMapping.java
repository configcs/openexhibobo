package client.network;

import com.viaversion.viaversion.api.protocol.packet.ServerboundPacketType;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.function.BiConsumer;

public record PacketMapping(
   ProtocolVersion protocolVersion,
   ServerboundPacketType serverboundPacketType,
   ServerboundPacketType serverboundPacketType_2,
   Class clazz,
   BiConsumer biConsumer,
   BiConsumer biConsumer_2
) {

   public ProtocolVersion getProtocolVersion() {
      return this.protocolVersion;
   }

   public ServerboundPacketType getServerboundPacketType() {
      return this.serverboundPacketType;
   }

   public ServerboundPacketType getServerboundPacketType_2() {
      return this.serverboundPacketType_2;
   }

   public Class getClazz() {
      return this.clazz;
   }

   public BiConsumer getBiConsumer() {
      return this.biConsumer;
   }

   public BiConsumer getBiConsumer_2() {
      return this.biConsumer_2;
   }
}
