package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.world.World;

public class MapGenStronghold$Start extends StructureStart {
   public MapGenStronghold$Start() {
   }

   public MapGenStronghold$Start(World var1, Random var2, int var3, int var4) {
      super(var3, var4);
      StructureStrongholdPieces.prepareStructurePieces();
      StructureStrongholdPieces$Stairs2 var6 = new StructureStrongholdPieces$Stairs2(0, var2, (var3 << 4) + 2, (var4 << 4) + 2);
      this.components.add(var6);
      var6.buildComponent(var6, this.components, var2);
      List var7 = var6.y;

      while(!var7.isEmpty()) {
         int var8 = var2.nextInt(var7.size());
         StructureComponent var9 = (StructureComponent)var7.remove(var8);
         var9.buildComponent(var6, this.components, var2);
      }

      this.updateBoundingBox();
      this.markAvailableHeight(var1, var2, 10);
   }
}
