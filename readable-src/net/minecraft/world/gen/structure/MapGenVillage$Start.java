package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class MapGenVillage$Start extends StructureStart {
   public boolean hasMoreThanTwoComponents;

   public MapGenVillage$Start() {
   }

   public MapGenVillage$Start(World var1, Random var2, int var3, int var4, int var5) {
      super(var3, var4);
      List var7 = StructureVillagePieces.getStructureVillageWeightedPieceList(var2, var5);
      StructureVillagePieces$Start var8 = new StructureVillagePieces$Start(var1.getWorldChunkManager(), 0, var2, (var3 << 4) + 2, (var4 << 4) + 2, var7, var5);
      this.components.add(var8);
      var8.buildComponent(var8, this.components, var2);
      List var9 = var8.m;
      List var10 = var8.W;

      while(!var9.isEmpty() || !var10.isEmpty()) {
         if (var9.isEmpty()) {
            int var11 = var2.nextInt(var10.size());
            StructureComponent var12 = (StructureComponent)var10.remove(var11);
            var12.buildComponent(var8, this.components, var2);
         } else {
            int var14 = var2.nextInt(var9.size());
            StructureComponent var16 = (StructureComponent)var9.remove(var14);
            var16.buildComponent(var8, this.components, var2);
         }
      }

      this.updateBoundingBox();
      int var15 = 0;

      for(StructureComponent var13 : client.util.DecompilerRuntime.<StructureComponent>asIterable(this.components)) {
         if (!(var13 instanceof StructureVillagePieces$Road)) {
            ++var15;
         }
      }

      this.hasMoreThanTwoComponents = var15 > 2;
   }

   public boolean isSizeableStructure() {
      return this.hasMoreThanTwoComponents;
   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      var1.setBoolean("Valid", this.hasMoreThanTwoComponents);
   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      this.hasMoreThanTwoComponents = var1.getBoolean("Valid");
   }
}
