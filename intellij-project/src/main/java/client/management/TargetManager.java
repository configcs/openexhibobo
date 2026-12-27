package client.management;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;

public class TargetManager {
   public static final List targetedPlayers = new ArrayList();

   public static void processEntityPlayer(EntityPlayer var0) {
      if (!targetedPlayers.contains(var0.getName())) {
         targetedPlayers.add(var0.getName());
      }

   }

   public static void addPlayer(String var0) {
      if (!targetedPlayers.contains(var0)) {
         targetedPlayers.add(var0);
      }

   }

   public static boolean isEntityPlayer(EntityPlayer var0) {
      return targetedPlayers.contains(var0.getName());
   }

   public static boolean isTargeted(String var0) {
      return targetedPlayers.contains(var0);
   }

   public static void processEntityPlayer_2(EntityPlayer var0) {
      targetedPlayers.remove(var0.getName());
   }

   public static void removePlayer(String var0) {
      targetedPlayers.remove(var0);
   }

   public static void clear() {
      targetedPlayers.clear();
   }
}
