package client.util;

import client.management.NcpCheckManager;
import java.util.UUID;

public class PlayerSnapshot {
   public final double x;
   public final double y;
   public final double z;
   public final float yaw;
   public long timestamp;
   public final UUID uuid;
   public double distanceDelta;
   public double yawDelta;
   public long elapsedTime;
   public boolean uuidChanged;

   public PlayerSnapshot(PositionRotation var1, UUID var2, long var3, PlayerSnapshot var5) {
      this.x = var1.getVal();
      this.y = var1.getVal_2();
      this.z = var1.getVal_3();
      this.yaw = var1.getAmount();
      this.timestamp = var3;
      this.uuid = var2;
      if (var5 != null) {
         this.distanceDelta = NcpCheckManager.squaredDistance(this.x, this.y, this.z, var5.x, var5.y, var5.z);
         this.yawDelta = (double)NcpCheckManager.angleDifference(this.yaw, var5.yaw);
         this.elapsedTime = Math.max(0L, var3 - var5.timestamp);
         this.uuidChanged = !var2.equals(var5.uuid);
      }

      this.distanceDelta = (double)0.0F;
      this.yawDelta = (double)0.0F;
      this.elapsedTime = 0L;
      this.uuidChanged = true;
   }

   public PlayerSnapshot(PlayerSnapshot var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      this.yaw = var1.yaw;
      this.timestamp = var1.timestamp;
      this.uuid = var1.uuid;
      this.distanceDelta = var1.distanceDelta;
      this.yawDelta = var1.yawDelta;
      this.elapsedTime = var1.elapsedTime;
      this.uuidChanged = var1.uuidChanged;
   }
}
