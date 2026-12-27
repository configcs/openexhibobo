package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$2 implements Callable {
   final WorldInfo this$0;
   public static final String a = "ID %02d - %s, ver %d. Features enabled: %b";

   WorldInfo$2(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return String.format("ID %02d - %s, ver %d. Features enabled: %b", this.this$0.terrainType.p(), this.this$0.terrainType.getWorldTypeName(), this.this$0.terrainType.P(), this.this$0.mapFeaturesEnabled);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
