package client.network.via;

import com.viaversion.viarewind.protocol.v1_9to1_8.Protocol1_9To1_8;
import com.viaversion.viarewind.protocol.v1_9to1_8.storage.EntityTracker1_9;
import com.viaversion.viarewind.protocol.v1_9to1_8.storage.LevitationStorage;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ClientboundPackets1_8;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ClientboundPackets1_9;
import net.minecraft.client.Minecraft;

public class Protocol1_9To1_8Fixer {
   public static void processProtocol1_9To1_8(Protocol1_9To1_8 var0) {
      if (var0 != null) {
         var0.registerClientbound(ClientboundPackets1_9.PLAYER_POSITION, ClientboundPackets1_8.PLAYER_POSITION, Protocol1_9To1_8Fixer::lambda$fix$0, true);
         var0.registerClientbound(ClientboundPackets1_9.ENTITY_EVENT, ClientboundPackets1_8.ENTITY_EVENT, Protocol1_9To1_8Fixer::lambda$fix$1, true);
         var0.registerClientbound(ClientboundPackets1_9.SET_EQUIPPED_ITEM, ClientboundPackets1_8.SET_EQUIPPED_ITEM, Protocol1_9To1_8Fixer::lambda$fix$2, true);
         var0.registerClientbound(ClientboundPackets1_9.UPDATE_MOB_EFFECT, ClientboundPackets1_8.UPDATE_MOB_EFFECT, Protocol1_9To1_8Fixer::lambda$fix$3, true);
         var0.registerClientbound(ClientboundPackets1_9.REMOVE_MOB_EFFECT, ClientboundPackets1_8.REMOVE_MOB_EFFECT, Protocol1_9To1_8Fixer::lambda$fix$4, true);
      }
   }

   public static void lambda$fix$4(PacketWrapper var0) throws InformativeException {
      int var1 = (Integer)var0.passthrough(Types.VAR_INT);
      byte var2 = (Byte)var0.passthrough(Types.BYTE);
      if (var2 > 23) {
         var0.cancel();
      }

      EntityTracker1_9 var3 = (EntityTracker1_9)var0.user().getEntityTracker(Protocol1_9To1_8.class);
      if (var2 == 25 && var1 == var3.clientEntityId()) {
         ((LevitationStorage)var0.user().get(LevitationStorage.class)).setActive(false);
      }

      if (var2 == 28 && var1 == Minecraft.getMinecraft().thePlayer.getEntityId()) {
         Minecraft.getMinecraft().thePlayer.p(false);
      }

   }

   public static void lambda$fix$3(PacketWrapper var0) throws InformativeException {
      int var1 = (Integer)var0.passthrough(Types.VAR_INT);
      byte var2 = (Byte)var0.passthrough(Types.BYTE);
      byte var3 = (Byte)var0.passthrough(Types.BYTE);
      int var4 = (Integer)var0.passthrough(Types.VAR_INT);
      if (var2 > 23) {
         var0.cancel();
      }

      EntityTracker1_9 var5 = (EntityTracker1_9)var0.user().getEntityTracker(Protocol1_9To1_8.class);
      if (var2 == 25 && var1 == var5.clientEntityId()) {
         LevitationStorage var6 = (LevitationStorage)var0.user().get(LevitationStorage.class);
         var6.setActive(true);
         var6.setAmplifier(var3);
      }

      if (var2 == 28 && var1 == Minecraft.getMinecraft().thePlayer.getEntityId()) {
         Minecraft.getMinecraft().thePlayer.p(true);
      }

   }

   public static void lambda$fix$2(PacketWrapper var0) throws InformativeException {
      int var1 = (Integer)var0.passthrough(Types.VAR_INT);
      int var2 = (Integer)var0.read(Types.VAR_INT);
      Item var3 = (Item)var0.read(Types.ITEM1_8);
      if (var2 == 1) {
         var0.cancel();
      } else {
         int var4 = var2 > 1 ? var2 - 1 : var2;
         var0.write(Types.SHORT, (short)var4);
         var0.write(Types.ITEM1_8, var3);
      }
   }

   public static void lambda$fix$1(PacketWrapper var0) throws InformativeException {
   }

   public static void lambda$fix$0(PacketWrapper var0) throws InformativeException {
   }
}
