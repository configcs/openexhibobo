package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.world.World;

public class MapGenNetherBridge$Start extends StructureStart {
   public MapGenNetherBridge$Start() {
   }

   public MapGenNetherBridge$Start(World var1, Random var2, int var3, int var4) {
      super(var3, var4);
      StructureNetherBridgePieces$Start var6 = new StructureNetherBridgePieces$Start(var2, (var3 << 4) + 2, (var4 << 4) + 2);
      this.components.add(var6);
      var6.buildComponent(var6, this.components, var2);
      List var7 = var6.p;

      while(!var7.isEmpty()) {
         int var8 = var2.nextInt(var7.size());
         StructureComponent var9 = (StructureComponent)var7.remove(var8);
         var9.buildComponent(var6, this.components, var2);
      }

      this.updateBoundingBox();
      this.setRandomHeight(var1, var2, 48, 70);
   }
}
