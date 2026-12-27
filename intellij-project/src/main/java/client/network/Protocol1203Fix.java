package client.network;

import client.minecraft.MinecraftHolder;
import com.viaversion.viabackwards.protocol.v1_20_3to1_20_2.Protocol1_20_3To1_20_2;
import com.viaversion.viaversion.api.protocol.packet.ClientboundPacketType;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.protocols.v1_20_2to1_20_3.packet.ClientboundPackets1_20_3;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;

public class Protocol1203Fix implements MinecraftHolder {
   public static void registerFix(Protocol1_20_3To1_20_2 var0) {
      if (var0 != null) {
         var0.registerClientbound(ClientboundPackets1_20_3.BLOCK_CHANGED_ACK, (com.viaversion.viaversion.protocols.v1_20to1_20_2.packet.ClientboundPacket1_20_2)null, (com.viaversion.viaversion.api.protocol.packet.PacketWrapper p0) -> Protocol1203Fix.lambda$fix$1(p0), true);
      }
   }

   public static Object getObjectForSupplier(Supplier var0) {
      try {
         Minecraft var10000 = mc;
         Objects.requireNonNull(var0);
         return var10000.addScheduledTask(var0::get).get();
      } catch (Throwable var3) {
         Protocol1203Fix.<RuntimeException>throwUnchecked(var3);
         return null;
      }

   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> void throwUnchecked(Throwable var0) throws T {
      throw (T)var0;
   }

   static boolean isUnavailable() {
      return mc == null || mc.thePlayer == null || mc.theWorld == null || mc.thePlayer.sendQueue == null;
   }

   public static void lambda$fix$1(PacketWrapper var0) throws InformativeException {
      int var1 = (Integer)var0.read(Types.VAR_INT);
      if (!isUnavailable() && mc.theWorld.Y().isPredictionEnabled()) {
         getObjectForSupplier(() -> Protocol1203Fix.lambda$fix$0(0));
      }

      var0.cancel();
   }

   public static Object lambda$fix$0(int var0) {
      mc.theWorld.Y().acknowledgeBlockChanges(var0, mc.theWorld);
      return null;
   }
}
