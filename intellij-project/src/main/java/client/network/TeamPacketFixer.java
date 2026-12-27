package client.network;

import net.minecraft.network.play.server.S3EPacketTeams;

public class TeamPacketFixer {
   public static void processS3EPacketTeams(S3EPacketTeams var0) {
      if (var0.getColor() > 15) {
         var0.color = -1;
      }

   }
}
