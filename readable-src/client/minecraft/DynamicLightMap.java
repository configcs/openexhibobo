package client.minecraft;

import client.util.EntityOcclusionTracker;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DynamicLightMap {
   public final Map trackerMap = new HashMap();
   public final List trackerList = new ArrayList();
   public boolean isDirty = false;

   public EntityOcclusionTracker computeEntityOcclusionTracker(int var1, EntityOcclusionTracker var2) {
      EntityOcclusionTracker var3 = (EntityOcclusionTracker)this.trackerMap.put(var1, var2);
      this.markDirty();
      return var3;
   }

   public EntityOcclusionTracker computeEntityOcclusionTracker_2(int var1) {
      return (EntityOcclusionTracker)this.trackerMap.get(var1);
   }

   public int size() {
      return this.trackerMap.size();
   }

   public EntityOcclusionTracker computeEntityOcclusionTracker(int var1) {
      EntityOcclusionTracker var2 = (EntityOcclusionTracker)this.trackerMap.remove(var1);
      if (var2 != null) {
         this.markDirty();
      }

      return var2;
   }

   public void clear() {
      this.trackerMap.clear();
      this.trackerList.clear();
      this.markDirty();
   }

   public void markDirty() {
      this.isDirty = true;
   }

   public List getTrackers() {
      if (this.isDirty) {
         this.trackerList.clear();
         this.trackerList.addAll(this.trackerMap.values());
         this.isDirty = false;
      }

      return this.trackerList;
   }
}
