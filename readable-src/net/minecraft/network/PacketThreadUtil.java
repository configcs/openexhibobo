package net.minecraft.network;

import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.src.Config;
import net.minecraft.util.IThreadListener;

public class PacketThreadUtil {
   public static int T = Integer.MIN_VALUE;

   public static void checkThreadAndEnqueue(Packet var0, INetHandler var1, IThreadListener var2) throws ThreadQuickExitException {
      if (!var2.isCallingFromMinecraftThread()) {
         var2.addScheduledTask(new PacketThreadUtil$1(var0, var1));
         throw ThreadQuickExitException.INSTANCE;
      } else {
         A(var0);
      }
   }

   public static void A(Packet var0) {
      if (var0 instanceof S08PacketPlayerPosLook) {
         Config.getRenderGlobal().applyPendingReload();
      }

      if (var0 instanceof S07PacketRespawn var2) {
         T = var2.getDimensionID();
      } else if (var0 instanceof S01PacketJoinGame var3) {
         T = var3.getDimension();
      } else {
         T = Integer.MIN_VALUE;
      }

   }
}
