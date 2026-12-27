package client.minecraft;

import com.viaversion.viabackwards.protocol.v1_17_1to1_17.Protocol1_17_1To1_17;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.storage.InventoryStateIds;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;

public class ViaBackwards1171Fix {
   public static void processProtocol1_17_1To1_17(Protocol1_17_1To1_17 var0) {
      if (var0 != null) {
         var0.registerServerbound(ServerboundPackets1_17.CONTAINER_CLICK, ServerboundPackets1_17.CONTAINER_CLICK, ViaBackwards1171Fix::lambda$fix$0, true);
      }
   }

   public static void lambda$fix$0(PacketWrapper var0) throws InformativeException {
      byte var1 = (Byte)var0.passthrough(Types.BYTE);
      int var2 = Integer.MAX_VALUE;
      InventoryStateIds var3 = (InventoryStateIds)var0.user().get(InventoryStateIds.class);
      if (var3 != null) {
         var2 = var3.removeStateId(var1);
         var3.setStateId(var1, var2);
      }

      var0.write(Types.VAR_INT, var2 == Integer.MAX_VALUE ? 0 : var2);
   }
}
