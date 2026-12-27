package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;

public class StructureNetherBridgePieces$Start extends StructureNetherBridgePieces$Crossing3 {
   public StructureNetherBridgePieces$PieceWeight theNetherBridgePieceWeight;
   public List primaryWeights;
   public List secondaryWeights;
   public List p = Lists.newArrayList();

   public StructureNetherBridgePieces$Start() {
   }

   public StructureNetherBridgePieces$Start(Random var1, int var2, int var3) {
      super(var1, var2, var3);
      this.primaryWeights = Lists.newArrayList();

      for(StructureNetherBridgePieces$PieceWeight var8 : StructureNetherBridgePieces.A) {
         var8.h = 0;
         this.primaryWeights.add(var8);
      }

      this.secondaryWeights = Lists.newArrayList();

      for(StructureNetherBridgePieces$PieceWeight var12 : StructureNetherBridgePieces.h) {
         var12.h = 0;
         this.secondaryWeights.add(var12);
      }

   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      super.readStructureFromNBT(var1);
   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      super.writeStructureToNBT(var1);
   }
}
