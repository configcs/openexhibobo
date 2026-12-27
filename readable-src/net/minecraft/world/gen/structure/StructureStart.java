package net.minecraft.world.gen.structure;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public abstract class StructureStart {
   public LinkedList components = new LinkedList();
   public StructureBoundingBox boundingBox;
   public int chunkPosX;
   public int chunkPosZ;

   public StructureStart() {
   }

   public StructureStart(int var1, int var2) {
      this.chunkPosX = var1;
      this.chunkPosZ = var2;
   }

   public StructureBoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   public LinkedList getComponents() {
      return this.components;
   }

   public void generateStructure(World var1, Random var2, StructureBoundingBox var3) {
      Iterator var5 = this.components.iterator();

      while(var5.hasNext()) {
         StructureComponent var6 = (StructureComponent)var5.next();
         if (var6.getBoundingBox().intersectsWith(var3) && !var6.addComponentParts(var1, var2, var3)) {
            var5.remove();
         }
      }

   }

   public void updateBoundingBox() {
      this.boundingBox = StructureBoundingBox.getNewBoundingBox();

      for(StructureComponent var3 : client.util.DecompilerRuntime.<StructureComponent>asIterable(this.components)) {
         this.boundingBox.expandTo(var3.getBoundingBox());
      }

   }

   public NBTTagCompound writeStructureComponentsToNBT(int var1, int var2) {
      NBTTagCompound var4 = new NBTTagCompound();
      var4.setString("id", MapGenStructureIO.getStructureStartName(this));
      var4.setInteger("ChunkX", var1);
      var4.setInteger("ChunkZ", var2);
      var4.setTag("BB", this.boundingBox.toNBTTagIntArray());
      NBTTagList var5 = new NBTTagList();

      for(StructureComponent var7 : client.util.DecompilerRuntime.<StructureComponent>asIterable(this.components)) {
         var5.appendTag(var7.createStructureBaseNBT());
      }

      var4.setTag("Children", var5);
      this.writeToNBT(var4);
      return var4;
   }

   public void writeToNBT(NBTTagCompound var1) {
   }

   public void readStructureComponentsFromNBT(World var1, NBTTagCompound var2) {
      this.chunkPosX = var2.getInteger("ChunkX");
      this.chunkPosZ = var2.getInteger("ChunkZ");
      if (var2.hasKey("BB")) {
         this.boundingBox = new StructureBoundingBox(var2.getIntArray("BB"));
      }

      NBTTagList var4 = var2.getTagList("Children", 10);

      for(int var5 = 0; var5 < var4.tagCount(); ++var5) {
         this.components.add(MapGenStructureIO.getStructureComponent(var4.getCompoundTagAt(var5), var1));
      }

      this.readFromNBT(var2);
   }

   public void readFromNBT(NBTTagCompound var1) {
   }

   public void markAvailableHeight(World var1, Random var2, int var3) {
      int var5 = var1.a() - var3;
      int var6 = this.boundingBox.getYSize() + 1;
      if (var6 < var5) {
         var6 += var2.nextInt(var5 - var6);
      }

      int var7 = var6 - this.boundingBox.maxY;
      this.boundingBox.offset(0, var7, 0);

      for(StructureComponent var9 : client.util.DecompilerRuntime.<StructureComponent>asIterable(this.components)) {
         var9.h(0, var7, 0);
      }

   }

   public void setRandomHeight(World var1, Random var2, int var3, int var4) {
      int var6 = var4 - var3 + 1 - this.boundingBox.getYSize();
      int var7 = 1;
      if (var6 > 1) {
         var7 = var3 + var2.nextInt(var6);
      } else {
         var7 = var3;
      }

      int var8 = var7 - this.boundingBox.minY;
      this.boundingBox.offset(0, var8, 0);

      for(StructureComponent var10 : client.util.DecompilerRuntime.<StructureComponent>asIterable(this.components)) {
         var10.h(0, var8, 0);
      }

   }

   public boolean isSizeableStructure() {
      return true;
   }

   public boolean J(ChunkCoordIntPair var1) {
      return true;
   }

   public void k(ChunkCoordIntPair var1) {
   }

   public int getChunkPosX() {
      return this.chunkPosX;
   }

   public int getChunkPosZ() {
      return this.chunkPosZ;
   }
}
