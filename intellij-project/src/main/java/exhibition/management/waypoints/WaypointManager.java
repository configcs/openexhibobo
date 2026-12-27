package exhibition.management.waypoints;

import client.management.waypoints.Waypoint;
import exhibition.util.FileUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.util.Vec3;

public class WaypointManager {
   public final List waypoints = new CopyOnWriteArrayList();
   public final File file = FileUtils.computeFile("Waypoints");

   public WaypointManager() {
      this.loadWaypoints();
   }

   public void loadWaypoints() {
      try {
         for(String var4 : client.util.DecompilerRuntime.<String>asIterable(FileUtils.getListForFile(this.file))) {
            String[] var5 = var4.split(":");
            String var6 = var5[0];

            assert var5.length == 6;

            this.computeWaypoint_2(var6, new Vec3(Double.parseDouble(var5[1]), Double.parseDouble(var5[2]), Double.parseDouble(var5[3])), Integer.parseInt(var5[4]), var5[5]);
         }
      } catch (Exception var7) {
         System.out.println("[ERROR] Failed loading waypoints! Please check that waypoints.txt is in the valid format!");
         var7.printStackTrace();
      }

   }

   public void saveWaypoints() {
      ArrayList var2 = new ArrayList();

      for(Waypoint var4 : client.util.DecompilerRuntime.<Waypoint>asIterable(this.getWaypoints())) {
         if (!var4.isTemporary()) {
            String var5 = var4.getText();
            String var6 = String.valueOf(var4.getVec3().xCoord);
            String var7 = String.valueOf(var4.getVec3().yCoord);
            String var8 = String.valueOf(var4.getVec3().zCoord);
            var2.add(String.format("%s:%s:%s:%s:%s:%s", var5, var6, var7, var8, var4.getColor(), var4.getText_2()));
         }
      }

      FileUtils.processFile(this.file, var2, true);
   }

   public void processWaypoint(Waypoint var1) {
      this.waypoints.remove(var1);
   }

   public Waypoint computeWaypoint_2(String var1, Vec3 var2, int var3, String var4) {
      Waypoint var5 = new Waypoint(var1, var2, var3, var4);
      this.waypoints.add(var5);
      this.saveWaypoints();
      return var5;
   }

   public Waypoint computeWaypoint(String var1, Vec3 var2, int var3, String var4) {
      Waypoint var6 = new Waypoint(var1, var2, var3, var4, true);
      this.waypoints.add(var6);
      this.saveWaypoints();
      return var6;
   }

   public List getWaypoints() {
      return this.waypoints;
   }

   public boolean containsWaypoint(String var1) {
      for(Waypoint var4 : client.util.DecompilerRuntime.<Waypoint>asIterable(this.getWaypoints())) {
         if (var4.getText().equalsIgnoreCase(var1)) {
            return true;
         }
      }

      return false;
   }
}
