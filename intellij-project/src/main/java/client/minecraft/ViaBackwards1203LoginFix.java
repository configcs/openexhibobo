package client.minecraft;

import com.mojang.authlib.GameProfile;
import com.viaversion.viabackwards.protocol.v1_20_3to1_20_2.Protocol1_20_3To1_20_2;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.protocols.base.ServerboundLoginPackets;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.client.Minecraft;

public class ViaBackwards1203LoginFix {
   public static void fix(Protocol1_20_3To1_20_2 var0) {
      if (var0 != null) {
         var0.registerServerbound(State.LOGIN, ServerboundLoginPackets.HELLO, ViaBackwards1203LoginFix::lambda$fix$0);
      }
   }

   public static void lambda$fix$0(PacketWrapper var0) throws InformativeException {
      var0.cancel();
      PacketWrapper var2 = PacketWrapper.create(ServerboundLoginPackets.HELLO, var0.user());
      Minecraft var3 = Minecraft.getMinecraft();
      GameProfile var4 = var3.getSession().getProfile();
      var2.write(Types.STRING, var4.getName());
      UUID var5 = var4.getId();
      if (var5 != null) {
         System.out.println("Online Login.");
         var2.write(Types.UUID, var5);
      } else {
         System.out.println("Offline Login");
         var2.write(Types.UUID, UUID.nameUUIDFromBytes(var4.getName().getBytes(StandardCharsets.UTF_8)));
      }

      var2.sendToServer(Protocol1_20_3To1_20_2.class);
   }
}
