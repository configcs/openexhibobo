package client.network;

import client.minecraft.MinecraftHolder;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;

public class ViaPacketHelper implements MinecraftHolder {
   public static void writeHand(PacketWrapper var0, C08PacketPlayerBlockPlacement var1) {
      var0.write(Types.VAR_INT, var1.y().ordinal());
   }

   public static void writeItemOnBlock(PacketWrapper var0, C08PacketPlayerBlockPlacement var1) {
      var0.write(Types.VAR_INT, var1.y().ordinal());
      var0.write(Types.BLOCK_POSITION1_14, new BlockPosition(var1.getPosition().getX(), var1.getPosition().getY(), var1.getPosition().getZ()));
      var0.write(Types.VAR_INT, var1.getPlacedBlockDirection());
      var0.write(Types.FLOAT, var1.L());
      var0.write(Types.FLOAT, var1.u());
      var0.write(Types.FLOAT, var1.D());
      var0.write(Types.BOOLEAN, false);
   }

   public static void writeItemOnBlockWithSequence(PacketWrapper var0, C08PacketPlayerBlockPlacement var1) {
      writeItemOnBlock(var0, var1);
      var0.write(Types.VAR_INT, Math.max(0, var1.a));
   }

   public static void writeUseItemWithSequence(PacketWrapper var0, C08PacketPlayerBlockPlacement var1) {
      writeHand(var0, var1);
      var0.write(Types.VAR_INT, Math.max(0, var1.a));
   }

   public static void writeUseItemWithRotation(PacketWrapper var0, C08PacketPlayerBlockPlacement var1) {
      float var2 = mc.thePlayer.rotationYaw;
      float var3 = mc.thePlayer.rotationPitch;
      writeUseItemWithSequence(var0, var1);
      var0.write(Types.FLOAT, var2);
      var0.write(Types.FLOAT, var3);
   }

   public static void writeItemOnBlockWithWorldBorder(PacketWrapper var0, C08PacketPlayerBlockPlacement var1) {
      writeItemOnBlock(var0, var1);
      var0.write(Types.BOOLEAN, false);
      var0.write(Types.VAR_INT, Math.max(0, var1.a));
   }
}
