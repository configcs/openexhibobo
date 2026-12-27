package client.management.waypoints;

import net.minecraft.util.Vec3;

public class Waypoint {
   public final String name;
   public final Vec3 vec3;
   public final int color;
   public final String server;
   public final boolean isTemporary;

   public Waypoint(String var1, Vec3 var2, int var3, String var4) {
      this(var1, var2, var3, var4, false);
   }

   public Waypoint(String var1, Vec3 var2, int var3, String var4, boolean var5) {
      this.name = var1;
      this.vec3 = var2;
      this.color = var3;
      this.server = var4;
      this.isTemporary = var5;
   }

   public String getText() {
      return this.name;
   }

   public Vec3 getVec3() {
      return this.vec3;
   }

   public int getColor() {
      return this.color;
   }

   public String getText_2() {
      return this.server;
   }

   public boolean isTemporary() {
      return this.isTemporary;
   }
}
