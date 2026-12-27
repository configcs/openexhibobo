package net.minecraft.world.gen.structure;

import java.util.Map;
import net.minecraft.util.MathHelper;

public class MapGenMineshaft extends MapGenStructure {
   public double N = 0.004;

   public MapGenMineshaft() {
   }

   public String getStructureName() {
      return "Mineshaft";
   }

   public MapGenMineshaft(Map var1) {
      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
         if (((String)var4.getKey()).equals("chance")) {
            this.N = MathHelper.parseDoubleWithDefault((String)var4.getValue(), this.N);
         }
      }

   }

   public boolean canSpawnStructureAtCoords(int var1, int var2) {
      return this.rand.nextDouble() < this.N && this.rand.nextInt(80) < Math.max(Math.abs(var1), Math.abs(var2));
   }

   public StructureStart getStructureStart(int var1, int var2) {
      return new StructureMineshaftStart(this.worldObj, this.rand, var1, var2);
   }
}
