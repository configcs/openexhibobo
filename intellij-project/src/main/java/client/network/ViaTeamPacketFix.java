package client.network;

import com.viaversion.viabackwards.protocol.v1_13to1_12_2.Protocol1_13To1_12_2;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.libs.gson.JsonElement;
import com.viaversion.viaversion.protocols.v1_12_2to1_13.packet.ClientboundPackets1_13;
import com.viaversion.viaversion.protocols.v1_12to1_12_1.packet.ClientboundPackets1_12_1;

public class ViaTeamPacketFix {
   public static void processProtocol1_13To1_12_2(Protocol1_13To1_12_2 var0) {
      if (var0 != null) {
         var0.registerClientbound(ClientboundPackets1_13.SET_PLAYER_TEAM, ClientboundPackets1_12_1.SET_PLAYER_TEAM, (com.viaversion.viaversion.api.protocol.packet.PacketWrapper p0) -> ViaTeamPacketFix.lambda$fix$0((com.viaversion.viabackwards.protocol.v1_13to1_12_2.Protocol1_13To1_12_2)null, p0), true);
      }
   }

   public static void lambda$fix$0(Protocol1_13To1_12_2 var0, PacketWrapper var1) throws InformativeException {
      var1.passthrough(Types.STRING);
      byte var2 = (Byte)var1.passthrough(Types.BYTE);
      if (var2 == 0 || var2 == 2) {
         JsonElement var3 = (JsonElement)var1.read(Types.COMPONENT);
         byte var4 = (Byte)var1.read(Types.BYTE);
         String var5 = (String)var1.read(Types.STRING);
         String var6 = (String)var1.read(Types.STRING);
         int var7 = (Integer)var1.read(Types.VAR_INT);
         JsonElement var8 = (JsonElement)var1.read(Types.COMPONENT);
         JsonElement var9 = (JsonElement)var1.read(Types.COMPONENT);
         String var10 = var0.jsonToLegacy(var1.user(), var3);
         String var11 = var0.jsonToLegacy(var1.user(), var8);
         String var12 = var0.jsonToLegacy(var1.user(), var9);
         if (var7 == 21) {
            var7 = -1;
         }

         var1.write(Types.STRING, var10);
         var1.write(Types.STRING, var11);
         var1.write(Types.STRING, var12);
         var1.write(Types.BYTE, var4);
         var1.write(Types.STRING, var5);
         var1.write(Types.STRING, var6);
         var1.write(Types.BYTE, (byte)var7);
      }

      if (var2 == 0 || var2 == 3 || var2 == 4) {
         var1.passthrough(Types.STRING_ARRAY);
      }

   }
}
