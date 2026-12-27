package client.minecraft;

import client.gui.component.ProtocolSlider;
import client.misc.ViaLoadingBaseBuilder;
import client.network.Protocol1203Fix;
import client.network.Via117PacketFixer;
import client.network.ViaTeamPacketFix;
import client.network.via.Protocol1_9To1_8Fixer;
import com.viaversion.viabackwards.protocol.v1_11to1_10.Protocol1_11To1_10;
import com.viaversion.viabackwards.protocol.v1_13to1_12_2.Protocol1_13To1_12_2;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.Protocol1_17_1To1_17;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viabackwards.protocol.v1_20_3to1_20_2.Protocol1_20_3To1_20_2;
import com.viaversion.viabackwards.protocol.v1_20_5to1_20_3.Protocol1_20_5To1_20_3;
import com.viaversion.viabackwards.protocol.v1_21_2to1_21.Protocol1_21_2To1_21;
import com.viaversion.viarewind.protocol.v1_9to1_8.Protocol1_9To1_8;
import com.viaversion.viarewind.protocol.v1_9to1_8.storage.WindowTracker;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.ProtocolManager;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;
import com.viaversion.viaversion.protocols.base.ServerboundLoginPackets;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ServerboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ClientboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ClientboundPackets1_8;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ClientboundPackets1_9;
import com.viaversion.viaversion.protocols.v1_9_1to1_9_3.packet.ClientboundPackets1_9_3;
import java.io.File;
import lombok.Generated;

public class ViaMCP {
   public static final int DEFAULT_PROTOCOL_VERSION = 47;
   public static ViaMCP INSTANCE;
   public UserConnection userConnection;
   public ProtocolSlider protocolSlider;

   public static void init() {
      INSTANCE = new ViaMCP();
   }

   public ViaMCP() {
      ViaLoadingBaseBuilder.getViaLoadingBaseBuilder().getViaLoadingBaseBuilderForFile(new File("ViaMCP")).computeViaLoadingBaseBuilder(47).getViaLoadingBaseBuilderForConsumer_3((java.lang.Object p0) -> this.lambda$new$0(((com.viaversion.viaversion.api.protocol.version.ProtocolVersion) p0))).build();
      ProtocolManager var2 = Via.getManager().getProtocolManager();
      Protocol1_20_5To1_20_3 var3 = (Protocol1_20_5To1_20_3)var2.getProtocol(Protocol1_20_5To1_20_3.class);
      var3.registerServerbound(State.LOGIN, ServerboundLoginPackets.LOGIN_ACKNOWLEDGED, this::lambda$new$1);
      Protocol1_21_2To1_21 var4 = (Protocol1_21_2To1_21)var2.getProtocol(Protocol1_21_2To1_21.class);
      var4.registerServerbound(State.LOGIN, ServerboundLoginPackets.LOGIN_ACKNOWLEDGED, this::lambda$new$2);
      Protocol1_11To1_10 var5 = (Protocol1_11To1_10)var2.getProtocol(Protocol1_11To1_10.class);
      var5.registerClientbound(ClientboundPackets1_9_3.ENTITY_EVENT, ClientboundPackets1_9_3.ENTITY_EVENT, ViaMCP::lambda$new$3, true);
      Protocol1_9To1_8Fixer.processProtocol1_9To1_8((Protocol1_9To1_8)var2.getProtocol(Protocol1_9To1_8.class));
      ViaTeamPacketFix.processProtocol1_13To1_12_2((Protocol1_13To1_12_2)var2.getProtocol(Protocol1_13To1_12_2.class));
      Via117PacketFixer.processProtocol1_17To1_16_4((Protocol1_17To1_16_4)var2.getProtocol(Protocol1_17To1_16_4.class));
      ViaBackwards1171Fix.processProtocol1_17_1To1_17((Protocol1_17_1To1_17)var2.getProtocol(Protocol1_17_1To1_17.class));
      ViaBackwards1203LoginFix.fix((Protocol1_20_3To1_20_2)var2.getProtocol(Protocol1_20_3To1_20_2.class));
      Protocol1203Fix.registerFix((Protocol1_20_3To1_20_2)var2.getProtocol(Protocol1_20_3To1_20_2.class));
      Protocol1_9To1_8 var6 = (Protocol1_9To1_8)var2.getProtocol(Protocol1_9To1_8.class);
      var6.registerClientbound(ClientboundPackets1_9.PLAYER_POSITION, ClientboundPackets1_8.PLAYER_POSITION, ViaMCP::lambda$new$4, true);
      var6.registerClientbound(ClientboundPackets1_9.ENTITY_EVENT, ClientboundPackets1_8.ENTITY_EVENT, ViaMCP::lambda$new$5, true);
      var6.registerClientbound(ClientboundPackets1_9.CONTAINER_SET_SLOT, ClientboundPackets1_8.CONTAINER_SET_SLOT, (com.viaversion.viaversion.api.protocol.packet.PacketWrapper p0) -> lambda$new$6(var6, p0), true);
      fixTransactions();
   }

   public static void fixTransactions() {
      Protocol1_17To1_16_4 var0 = (Protocol1_17To1_16_4)Via.getManager().getProtocolManager().getProtocol(Protocol1_17To1_16_4.class);
      var0.registerClientbound(ClientboundPackets1_17.PING, ClientboundPackets1_16_2.CONTAINER_ACK, ViaMCP::lambda$fixTransactions$7, true);
      var0.registerServerbound(ServerboundPackets1_16_2.CONTAINER_ACK, ServerboundPackets1_17.PONG, ViaMCP::lambda$fixTransactions$8, true);
   }

   public void initDefaultSlider() {
      this.initSlider(5, 5, 110, 20);
   }

   public void initSlider(int var1, int var2, int var3, int var4) {
      this.protocolSlider = new ProtocolSlider(-1, var1, var2, Math.max(var3, 110), var4);
   }

   @Generated
   public UserConnection getUserConnection() {
      return this.userConnection;
   }

   @Generated
   public ProtocolSlider getProtocolSlider() {
      return this.protocolSlider;
   }

   public static void lambda$fixTransactions$8(PacketWrapper var0) throws InformativeException {
   }

   public static void lambda$fixTransactions$7(PacketWrapper var0) throws InformativeException {
   }

   public static void lambda$new$6(Protocol1_9To1_8 var0, PacketWrapper var1) throws InformativeException {
      byte var3 = (Byte)var1.passthrough(Types.BYTE);
      short var4 = (Short)var1.passthrough(Types.SHORT);
      Item var5 = (Item)var1.passthrough(Types.ITEM1_8);
      var0.getItemRewriter().handleItemToClient(var1.user(), var5);
      WindowTracker var6 = (WindowTracker)var1.user().get(WindowTracker.class);
      String var7 = var6.get((short)var3);
      if (var7 != null && var7.equalsIgnoreCase("minecraft:brewing_stand")) {
         if (var4 > 4) {
            var1.set(Types.SHORT, 0, (short)(var4 - 1));
         } else if (var4 == 4) {
            var1.cancel();
            WindowTracker.updateBrewingStand(var1.user(), (Item)var1.get(Types.ITEM1_8, 0), (short)var3);
         } else {
            var6.getBrewingItems((short)var3)[var4] = (Item)var1.get(Types.ITEM1_8, 0);
         }
      }

   }

   public static void lambda$new$5(PacketWrapper var0) throws InformativeException {
   }

   public static void lambda$new$4(PacketWrapper var0) throws InformativeException {
   }

   public static void lambda$new$3(PacketWrapper var0) throws InformativeException {
      int var1 = (Integer)var0.passthrough(Types.INT);
      byte var2 = (Byte)var0.passthrough(Types.BYTE);
      if (var2 == 35) {
         var0.setPacketType(ClientboundPackets1_9_3.ENTITY_EVENT);
      }

   }

   public void lambda$new$2(PacketWrapper var1) throws InformativeException {
      this.userConnection = var1.user();
   }

   public void lambda$new$1(PacketWrapper var1) throws InformativeException {
      this.userConnection = var1.user();
   }

   public void lambda$new$0(ProtocolVersion var1) {
      if (this.getProtocolSlider() != null) {
         this.getProtocolSlider().setProtocolVersion(var1.getVersion());
      }

   }

   public static int getInt() {
      return 0;
   }
}
