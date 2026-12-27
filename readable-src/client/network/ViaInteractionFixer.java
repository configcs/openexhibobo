package client.network;

import client.minecraft.MinecraftHolder;
import client.minecraft.ViaLoadingBase;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;

public class ViaInteractionFixer implements MinecraftHolder {
   public static void processMovingObjectPosition(MovingObjectPosition var0) {
      if (var0 != null && var0.typeOfHit != MovingObjectPosition$MovingObjectType.ENTITY) {
         mc.thePlayer.swingItem();
      }

   }

   public static void attackEntity(EntityPlayer var0, Entity var1) {
      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
         mc.thePlayer.swingItem();
         mc.playerController.attackEntity(var0, var1);
      }

      mc.playerController.attackEntity(var0, var1);
      mc.thePlayer.swingItem();
   }
}
