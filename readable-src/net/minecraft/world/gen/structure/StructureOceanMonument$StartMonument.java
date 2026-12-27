package net.minecraft.world.gen.structure;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public class StructureOceanMonument$StartMonument extends StructureStart {
   public Set N = Sets.newHashSet();
   public boolean P;

   public StructureOceanMonument$StartMonument() {
   }

   public StructureOceanMonument$StartMonument(World var1, Random var2, int var3, int var4) {
      super(var3, var4);
      this.x(var1, var2, var3, var4);
   }

   public void x(World var1, Random var2, int var3, int var4) {
      var2.setSeed(var1.getTotalWorldTime());
      long var5 = var2.nextLong();
      long var7 = var2.nextLong();
      long var9 = (long)var3 * var5;
      long var11 = (long)var4 * var7;
      var2.setSeed(var9 ^ var11 ^ var1.getTotalWorldTime());
      int var13 = var3 * 16 + 8 - 29;
      int var14 = var4 * 16 + 8 - 29;
      EnumFacing var15 = EnumFacing$Plane.HORIZONTAL.random(var2);
      this.components.add(new StructureOceanMonumentPieces$MonumentBuilding(var2, var13, var14, var15));
      this.updateBoundingBox();
      this.P = true;
   }

   public void generateStructure(World var1, Random var2, StructureBoundingBox var3) {
      if (!this.P) {
         this.components.clear();
         this.x(var1, var2, this.getChunkPosX(), this.getChunkPosZ());
      }

      super.generateStructure(var1, var2, var3);
   }

   public boolean J(ChunkCoordIntPair var1) {
      return this.N.contains(var1) ? false : super.J(var1);
   }

   public void k(ChunkCoordIntPair var1) {
      super.k(var1);
      this.N.add(var1);
   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      NBTTagList var3 = new NBTTagList();

      for(ChunkCoordIntPair var5 : client.util.DecompilerRuntime.<ChunkCoordIntPair>asIterable(this.N)) {
         NBTTagCompound var6 = new NBTTagCompound();
         var6.setInteger("X", var5.chunkXPos);
         var6.setInteger("Z", var5.chunkZPos);
         var3.appendTag(var6);
      }

      var1.setTag("Processed", var3);
   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      if (var1.hasKey("Processed", 9)) {
         NBTTagList var3 = var1.getTagList("Processed", 10);

         for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
            NBTTagCompound var5 = var3.getCompoundTagAt(var4);
            this.N.add(new ChunkCoordIntPair(var5.getInteger("X"), var5.getInteger("Z")));
         }
      }

   }
}
