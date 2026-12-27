package client.network;

import client.minecraft.MinecraftHolder;
import client.minecraft.PacketTryUseItem;
import client.minecraft.PacketUseItem;
import client.minecraft.ServerboundPlayerActionPacket;
import client.minecraft.ViaLoadingBase;
import client.misc.PlayerActionSwitchMap;
import client.util.ProtocolVersionUtil;
import com.viaversion.viabackwards.protocol.v1_19_1to1_19.Protocol1_19_1To1_19;
import com.viaversion.viabackwards.protocol.v1_19_3to1_19_1.Protocol1_19_3To1_19_1;
import com.viaversion.viabackwards.protocol.v1_19_4to1_19_3.Protocol1_19_4To1_19_3;
import com.viaversion.viabackwards.protocol.v1_19to1_18_2.Protocol1_19To1_18_2;
import com.viaversion.viabackwards.protocol.v1_20_2to1_20.Protocol1_20_2To1_20;
import com.viaversion.viabackwards.protocol.v1_20_5to1_20_3.Protocol1_20_5To1_20_3;
import com.viaversion.viabackwards.protocol.v1_20to1_19_4.Protocol1_20To1_19_4;
import com.viaversion.viabackwards.protocol.v1_21_2to1_21.Protocol1_21_2To1_21;
import com.viaversion.viarewind.protocol.v1_9to1_8.Protocol1_9To1_8;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.ProtocolInfo;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocol.packet.PacketWrapperImpl;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ServerboundPackets1_19;
import com.viaversion.viaversion.protocols.v1_19_1to1_19_3.packet.ServerboundPackets1_19_3;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.packet.ServerboundPackets1_19_4;
import com.viaversion.viaversion.protocols.v1_19to1_19_1.packet.ServerboundPackets1_19_1;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ServerboundPackets1_20_5;
import com.viaversion.viaversion.protocols.v1_20to1_20_2.packet.ServerboundPackets1_20_2;
import com.viaversion.viaversion.protocols.v1_21to1_21_2.packet.ServerboundPackets1_21_2;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_9;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.network.NoOpPacket;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class ViaPacketTranslator implements MinecraftHolder {
   public static ConcurrentLinkedDeque concurrentLinkedDeque = new ConcurrentLinkedDeque();
   static final PacketMapping[] packetMappingArray = new PacketMapping[]{
      new PacketMapping(
         ProtocolVersion.v1_21_2,
         ServerboundPackets1_19.USE_ITEM,
         ServerboundPackets1_19.USE_ITEM_ON,
         Protocol1_19To1_18_2.class,
         (java.lang.Object p0, java.lang.Object p1) -> ViaPacketHelper.writeUseItemWithSequence(((com.viaversion.viaversion.api.protocol.packet.PacketWrapper) p0), ((net.minecraft.network.play.client.C08PacketPlayerBlockPlacement) p1)),
         (java.lang.Object p0, java.lang.Object p1) -> ViaPacketHelper.writeItemOnBlockWithSequence(((com.viaversion.viaversion.api.protocol.packet.PacketWrapper) p0), ((net.minecraft.network.play.client.C08PacketPlayerBlockPlacement) p1))
      ),
      new PacketMapping(
         null,
         ServerboundPackets1_21_2.USE_ITEM,
         ServerboundPackets1_21_2.USE_ITEM_ON,
         Protocol1_21_2To1_21.class,
         (java.lang.Object p0, java.lang.Object p1) -> ViaPacketHelper.writeUseItemWithRotation(((com.viaversion.viaversion.api.protocol.packet.PacketWrapper) p0), ((net.minecraft.network.play.client.C08PacketPlayerBlockPlacement) p1)),
         (java.lang.Object p0, java.lang.Object p1) -> ViaPacketHelper.writeItemOnBlockWithWorldBorder(((com.viaversion.viaversion.api.protocol.packet.PacketWrapper) p0), ((net.minecraft.network.play.client.C08PacketPlayerBlockPlacement) p1))
      )
   };
   static final boolean ASSERTIONS_ENABLED = !ViaPacketTranslator.class.desiredAssertionStatus();

   public static boolean isPacket(Packet var0) {
      ProtocolVersion var2 = ViaLoadingBase.getINSTANCE().getProtocolVersion();
      if (!var2.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
         return false;
      }

      Set var3 = Via.getManager().getConnectionManager().getConnections();
      if (var3.isEmpty()) {
         return false;
      }

      UserConnection var4 = (UserConnection)var3.iterator().next();
      if (var4 == null) {
         return false;
      }

      if (var0 instanceof C02PacketUseEntity var5) {
         switch (PlayerActionSwitchMap.valueArray[var5.getAction().ordinal()]) {
            case 1:
               return false;
            case 2:
               Vec3 var6 = var5.getHitVec();
               Entity var7 = var5.getEntityFromWorld(mc.theWorld);
               if (var6 != null) {
                  if (var7 == null) {
                  }

                  if (!(var7 instanceof EntityItemFrame)) {
                     if (var7 instanceof EntityFireball) {
                     }

                     float var8 = var7.width;
                     float var9 = var7.height;
                     var5.j(
                        new Vec3(
                           Math.max(-(var8 / 2.0), Math.min(var8 / 2.0, var6.xCoord)),
                           Math.max(0.0, Math.min(var9, var6.yCoord)),
                           Math.max(-(var8 / 2.0), Math.min(var8 / 2.0, var6.zCoord))
                        )
                     );
                  }
               }
         }
      }

      if (var0 instanceof C08PacketPlayerBlockPlacement var15) {
         if (!var2.newerThanOrEqualTo(ProtocolVersion.v1_19)) {
            return false;
         }

         ProtocolInfo var21 = var4.getProtocolInfo();
         PacketMapping var27 = Arrays.stream(packetMappingArray).filter((java.lang.Object p0) -> ViaPacketTranslator.lambda$shouldBlockPacket$0((com.viaversion.viaversion.api.protocol.version.ProtocolVersion)null, ((client.network.PacketMapping) p0))).findFirst().orElseThrow();
         PacketWrapper var32 = PacketWrapper.create(var27.getServerboundPacketType(), var4);
         PacketWrapper var35 = PacketWrapper.create(var27.getServerboundPacketType_2(), var4);
         Class var10 = var27.getClazz();
         if (var15.L) {
            var27.getBiConsumer().accept(var32, var15);
            if (var21.getPipeline().contains(var10)) {
               var32.sendToServer(var10);
            }

            return true;
         }

         if (var15.r) {
            var27.getBiConsumer_2().accept(var35, var15);
            if (var21.getPipeline().contains(var10)) {
               var35.sendToServer(var10);
            }

            return true;
         }
      }

      if (var0 instanceof C16PacketClientStatus var20) {
         if (!ProtocolVersionUtil.isAtLeast1_19()) {
            return false;
         }

         C16PacketClientStatus$EnumState var26 = var20.getStatus();
         if (var26 == C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
            return false;
         }

         PacketWrapper var31 = PacketWrapper.create(ServerboundPackets1_19.CLIENT_COMMAND, var4);
         var31.write(Types.VAR_INT, var26.ordinal());
         var31.sendToServer(Protocol1_19To1_18_2.class);
         return true;
      } else if (!(var0 instanceof C0BPacketEntityAction var16)) {
         if (var0 instanceof C07PacketPlayerDigging var19) {
            if (!var2.newerThanOrEqualTo(ProtocolVersion.v1_19)) {
               return false;
            }

            PacketWrapper var25 = PacketWrapper.create(
               ServerboundPackets1_19.PLAYER_ACTION, (UserConnection)Via.getManager().getConnectionManager().getConnections().iterator().next()
            );
            var25.write(Types.VAR_INT, var19.getStatus().ordinal());
            var25.write(Types.BLOCK_POSITION1_14, new BlockPosition(var19.getPosition().getX(), var19.getPosition().getY(), var19.getPosition().getZ()));
            var25.write(Types.BYTE, (byte)var19.getFacing().getIndex());
            var25.write(Types.VAR_INT, Math.max(var19.B(), 0));
            var25.sendToServer(Protocol1_19To1_18_2.class);
            return true;
         } else if (var0 instanceof C0EPacketClickWindow var18) {
            if (!var18.h) {
               return false;
            }

            ProtocolInfo var24 = var4.getProtocolInfo();
            Class var30 = null;
            PacketWrapperImpl var34 = null;
            if (var2 == ProtocolVersion.v1_20_5) {
               var34 = (PacketWrapperImpl)PacketWrapper.create(ServerboundPackets1_20_5.CONTAINER_CLICK, var4);
               var30 = Protocol1_20_5To1_20_3.class;
            } else if (var2 == ProtocolVersion.v1_20) {
               var34 = (PacketWrapperImpl)PacketWrapper.create(ServerboundPackets1_19_4.CONTAINER_CLICK, var4);
               var30 = Protocol1_20To1_19_4.class;
            } else if (var2 == ProtocolVersion.v1_19_4) {
               var34 = (PacketWrapperImpl)PacketWrapper.create(ServerboundPackets1_19_4.CONTAINER_CLICK, var4);
               var30 = Protocol1_19_4To1_19_3.class;
            } else if (var2 == ProtocolVersion.v1_19_3) {
               var34 = (PacketWrapperImpl)PacketWrapper.create(ServerboundPackets1_19_3.CONTAINER_CLICK, var4);
               var30 = Protocol1_19_3To1_19_1.class;
            } else if (var2 == ProtocolVersion.v1_19_1) {
               var34 = (PacketWrapperImpl)PacketWrapper.create(ServerboundPackets1_19_1.CONTAINER_CLICK, var4);
               var30 = Protocol1_19_1To1_19.class;
            } else if (var2 == ProtocolVersion.v1_19) {
               var34 = (PacketWrapperImpl)PacketWrapper.create(ServerboundPackets1_19.CONTAINER_CLICK, var4);
               var30 = Protocol1_19To1_18_2.class;
            }

            int var37 = ViaPacketDecoder.lastWindowStateId;
            assert var34 != null;
            var34.write(Types.BYTE, (byte)var18.getWindowId());
            var34.write(Types.VAR_INT, var37);
            var34.write(Types.SHORT, (short)var18.getSlotId());
            var34.write(Types.BYTE, (byte)var18.getUsedButton());
            var34.write(Types.VAR_INT, var18.getMode());
            var34.write(Types.VAR_INT, 0);
            var34.write(Types.BYTE, (byte)0);
            if (var24.getPipeline().contains(var30)) {
               var34.sendToServer(var30);
            }

            return true;
         } else {
            if (var0 instanceof C09PacketHeldItemChange) {
               return false;
            }

            boolean var17 = ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() > 47;
            if (var0 instanceof NoOpPacket) {
               if (var17) {
                  Iterator var23 = Via.getManager().getConnectionManager().getConnections().iterator();
                  if (var23.hasNext()) {
                     UserConnection var29 = (UserConnection)var23.next();
                     if (var0 instanceof PacketTryUseItem var33) {
                        PacketWrapper var13 = PacketWrapper.create(ServerboundPackets1_9.USE_ITEM, null, var29);
                        var13.write(Types.VAR_INT, var33.getEnumHand().ordinal());
                        var13.sendToServer(Protocol1_9To1_8.class);
                     }

                     if (var0 instanceof PacketPlayerAction) {
                        PacketWrapper var39 = PacketWrapper.create(ServerboundPackets1_9.PLAYER_ACTION, null, var29);
                        var39.write(Types.VAR_INT, C07PacketPlayerDigging$Action.SWAP_HELD_ITEMS.ordinal());
                        var39.write(Types.BLOCK_POSITION1_8, new BlockPosition(BlockPos.ORIGIN.getX(), BlockPos.ORIGIN.getY(), BlockPos.ORIGIN.getZ()));
                        var39.write(Types.UNSIGNED_BYTE, (short)0);
                        var39.sendToServer(Protocol1_9To1_8.class);
                     }

                     if (var0 instanceof ServerboundPlayerActionPacket var36) {
                        PacketWrapper var40 = PacketWrapper.create(ServerboundPackets1_19.PLAYER_ACTION, var29);
                        var40.write(Types.VAR_INT, var36.getAction().ordinal());
                        var40.write(
                           Types.BLOCK_POSITION1_14, new BlockPosition(var36.getBlockPos().getX(), var36.getBlockPos().getY(), var36.getBlockPos().getZ())
                        );
                        var40.write(Types.BYTE, (byte)var36.getFacing().ordinal());
                        var40.write(Types.VAR_INT, var36.getSequence());
                        var40.sendToServer(Protocol1_19To1_18_2.class);
                     }

                     if (var0 instanceof PacketUseItem var38) {
                        PacketWrapper var41 = PacketWrapper.create(ServerboundPackets1_20_2.USE_ITEM, null, var29);
                        var41.write(Types.VAR_INT, var38.getEnumHand().ordinal());
                        var41.write(Types.VAR_INT, var38.getSequence());
                        var41.sendToServer(Protocol1_20_2To1_20.class);
                     }

                     if (var0 instanceof ServerBoundPlayerCommandPacket var11) {
                        PacketWrapper var42 = PacketWrapper.create(ServerboundPackets1_19.PLAYER_COMMAND, var29);
                        var42.write(Types.VAR_INT, var11.getEntityId());
                        var42.write(Types.VAR_INT, var11.getPlayerCommandAction().ordinal());
                        var42.write(Types.VAR_INT, var11.getData());
                        var42.sendToServer(Protocol1_19To1_18_2.class);
                     }

                     if (var0 instanceof HandPacket var12) {
                        UserConnection var43 = (UserConnection)Via.getManager().getConnectionManager().getConnections().iterator().next();
                        PacketWrapper var14 = PacketWrapper.create(ServerboundPackets1_9.SWING, var43);
                        var14.write(Types.VAR_INT, var12.enumHand.ordinal());
                        var14.sendToServer(Protocol1_9To1_8.class);
                     }
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         int var22 = var16.getAction().ordinal();
         if (ProtocolVersionUtil.isAtLeast1_19() && (var22 < 5 || var22 > 6)) {
            PacketWrapper var28 = PacketWrapper.create(ServerboundPackets1_19.PLAYER_COMMAND, var4);
            var28.write(Types.VAR_INT, mc.thePlayer.getEntityId());
            var28.write(Types.VAR_INT, var16.getAction().ordinal());
            var28.write(Types.VAR_INT, 0);
            var28.sendToServer(Protocol1_19To1_18_2.class);
            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean lambda$shouldBlockPacket$0(ProtocolVersion var0, PacketMapping var1) {
      return var1.getProtocolVersion() == null || var0.olderThan(var1.getProtocolVersion());
   }
}
