package client.misc;

import client.management.waypoints.Waypoint;

public class TimedEntry {
   public Waypoint waypoint;
   public long createdAt;

   public TimedEntry(Waypoint var1, long var2) {
      this.waypoint = var1;
      this.createdAt = var2;
   }
}
