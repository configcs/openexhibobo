package client.command;

import client.management.waypoints.Waypoint;
import client.util.ChatUtil;
import client.util.ColorUtil;
import client.util.MathUtil;
import exhibition.Client;
import net.minecraft.util.Vec3;

public class WaypointCommand extends Command {
   public WaypointCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else if (var1.length > 1) {
         if (!var1[0].equalsIgnoreCase("d") && !var1[0].equalsIgnoreCase("del")) {
            if (var1[0].equalsIgnoreCase("a") || var1[0].equalsIgnoreCase("add")) {
               String var6 = this.mc.getCurrentServerData() == null ? "SINGLEPLAYER" : this.mc.getCurrentServerData().serverIP;
               if (var1.length == 2) {
                  if (!Client.waypointManager.containsWaypoint(var1[1])) {
                     int var8 = ColorUtil.toArgb((int)((double)255.0F * Math.random()), (int)((double)255.0F * Math.random()), (int)((double)255.0F * Math.random()));
                     Client.waypointManager.computeWaypoint_2(var1[1], new Vec3(MathUtil.round(this.mc.thePlayer.posX, 3), MathUtil.round(this.mc.thePlayer.posY + (double)1.0F, 3), MathUtil.round(this.mc.thePlayer.posZ, 3)), var8, var6);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §7Waypoint §c" + var1[1] + "§7 has been successfully created.");
                  } else {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §7Waypoint §c" + var1[1] + "§7 already exists.");
                     this.showUsage();
                  }
               } else if (var1.length == 5) {
                  if (!Client.waypointManager.containsWaypoint(var1[1])) {
                     int var7 = ColorUtil.toArgb((int)((double)255.0F * Math.random()), (int)((double)255.0F * Math.random()), (int)((double)255.0F * Math.random()));
                     Client.waypointManager.computeWaypoint_2(var1[1], new Vec3(Double.parseDouble(var1[2]), Double.parseDouble(var1[3]), Double.parseDouble(var1[4])), var7, var6);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §7Waypoint §c" + var1[1] + " §7has been successfully created.");
                  } else {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §7Waypoint §c" + var1[1] + " §7already exists.");
                     this.showUsage();
                  }
               } else {
                  this.showUsage();
               }
            }
         } else if (var1.length == 2) {
            for(Waypoint var4 : client.util.DecompilerRuntime.<Waypoint>asIterable(Client.waypointManager.getWaypoints())) {
               if (var4.getText().equalsIgnoreCase(var1[1])) {
                  Client.waypointManager.processWaypoint(var4);
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §7Waypoint §c" + var1[1] + "§7 has been removed.");
                  return;
               }
            }

            ChatUtil.sendClientMessage("§4[§cE§4]§7 §7No Waypoint under the name §c" + var1[1] + "§7 was found.");
         } else {
            this.showUsage();
         }
      } else if (var1[0].equalsIgnoreCase("list")) {
         int var3 = Client.waypointManager.getWaypoints().size();
         if (var3 < 1) {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 You have no waypoints saved.");
         } else {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 §7 " + (var3 > 1 ? "Waypoints:" : "Waypoints:"));
            Client.waypointManager.getWaypoints().forEach((java.lang.Object p0) -> WaypointCommand.lambda$fire$0(((client.management.waypoints.Waypoint) p0)));
         }
      } else {
         this.showUsage();
      }
   }

   public String getHow() {
      return "add/del <name> or add <name> <x> <y> <z>";
   }

   public static void lambda$fire$0(Waypoint var0) {
      String var10000 = var0.getText();
      String var10001 = var0.getText_2();
      String var1 = String.valueOf(var0.getVec3());
      String var2 = var10001;
      String var3 = var10000;
      ChatUtil.sendClientMessage("§4[§cE§4]§7 §7" + var3 + " | " + var2 + " | " + var1);
   }
}
