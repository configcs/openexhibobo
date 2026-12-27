package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class StructureMineshaftPieces$Room extends StructureComponent {
   public List roomsLinkedToTheRoom = Lists.newLinkedList();

   public StructureMineshaftPieces$Room() {
   }

   public StructureMineshaftPieces$Room(int var1, Random var2, int var3, int var4) {
      super(var1);
      this.boundingBox = new StructureBoundingBox(var3, 50, var4, var3 + 7 + var2.nextInt(6), 54 + var2.nextInt(6), var4 + 7 + var2.nextInt(6));
   }

   public void buildComponent(StructureComponent var1, List var2, Random var3) {
      int var5 = this.getComponentType();
      int var6 = this.boundingBox.getYSize() - 3 - 1;
      if (var6 <= 0) {
         var6 = 1;
      }

      int var7 = 0;

      for(boolean var8 = false; var7 < this.boundingBox.getXSize(); var7 += 4) {
         var7 += var3.nextInt(this.boundingBox.getXSize());
         if (var7 + 3 > this.boundingBox.getXSize()) {
            break;
         }

         StructureComponent var9 = StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + var7, this.boundingBox.minY + var3.nextInt(var6) + 1, this.boundingBox.minZ - 1, EnumFacing.NORTH, var5);
         if (var9 != null) {
            StructureBoundingBox var10 = var9.getBoundingBox();
            this.roomsLinkedToTheRoom.add(new StructureBoundingBox(var10.minX, var10.minY, this.boundingBox.minZ, var10.maxX, var10.maxY, this.boundingBox.minZ + 1));
         }
      }

      for(var7 = 0; var7 < this.boundingBox.getXSize(); var7 += 4) {
         var7 += var3.nextInt(this.boundingBox.getXSize());
         if (var7 + 3 > this.boundingBox.getXSize()) {
            break;
         }

         StructureComponent var18 = StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX + var7, this.boundingBox.minY + var3.nextInt(var6) + 1, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, var5);
         if (var18 != null) {
            StructureBoundingBox var21 = var18.getBoundingBox();
            this.roomsLinkedToTheRoom.add(new StructureBoundingBox(var21.minX, var21.minY, this.boundingBox.maxZ - 1, var21.maxX, var21.maxY, this.boundingBox.maxZ));
         }
      }

      for(var7 = 0; var7 < this.boundingBox.getZSize(); var7 += 4) {
         var7 += var3.nextInt(this.boundingBox.getZSize());
         if (var7 + 3 > this.boundingBox.getZSize()) {
            break;
         }

         StructureComponent var19 = StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.minX - 1, this.boundingBox.minY + var3.nextInt(var6) + 1, this.boundingBox.minZ + var7, EnumFacing.WEST, var5);
         if (var19 != null) {
            StructureBoundingBox var22 = var19.getBoundingBox();
            this.roomsLinkedToTheRoom.add(new StructureBoundingBox(this.boundingBox.minX, var22.minY, var22.minZ, this.boundingBox.minX + 1, var22.maxY, var22.maxZ));
         }
      }

      for(var7 = 0; var7 < this.boundingBox.getZSize(); var7 += 4) {
         var7 += var3.nextInt(this.boundingBox.getZSize());
         if (var7 + 3 > this.boundingBox.getZSize()) {
            break;
         }

         StructureComponent var20 = StructureMineshaftPieces.W(var1, var2, var3, this.boundingBox.maxX + 1, this.boundingBox.minY + var3.nextInt(var6) + 1, this.boundingBox.minZ + var7, EnumFacing.EAST, var5);
         if (var20 != null) {
            StructureBoundingBox var23 = var20.getBoundingBox();
            this.roomsLinkedToTheRoom.add(new StructureBoundingBox(this.boundingBox.maxX - 1, var23.minY, var23.minZ, this.boundingBox.maxX, var23.maxY, var23.maxZ));
         }
      }

   }

   public boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3) {
      if (this.isLiquidInStructureBoundingBox(var1, var3)) {
         return false;
      } else {
         this.fillWithBlocks(var1, var3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ, this.boundingBox.maxX, this.boundingBox.minY, this.boundingBox.maxZ, Blocks.dirt.getDefaultState(), Blocks.air.getDefaultState(), true);
         this.fillWithBlocks(var1, var3, this.boundingBox.minX, this.boundingBox.minY + 1, this.boundingBox.minZ, this.boundingBox.maxX, Math.min(this.boundingBox.minY + 3, this.boundingBox.maxY), this.boundingBox.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);

         for(StructureBoundingBox var6 : client.util.DecompilerRuntime.<StructureBoundingBox>asIterable(this.roomsLinkedToTheRoom)) {
            this.fillWithBlocks(var1, var3, var6.minX, var6.maxY - 2, var6.minZ, var6.maxX, var6.maxY, var6.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
         }

         this.randomlyRareFillWithBlocks(var1, var3, this.boundingBox.minX, this.boundingBox.minY + 4, this.boundingBox.minZ, this.boundingBox.maxX, this.boundingBox.maxY, this.boundingBox.maxZ, Blocks.air.getDefaultState(), false);
         return true;
      }
   }

   public void h(int var1, int var2, int var3) {
      super.h(var1, var2, var3);

      for(StructureBoundingBox var6 : client.util.DecompilerRuntime.<StructureBoundingBox>asIterable(this.roomsLinkedToTheRoom)) {
         var6.offset(var1, var2, var3);
      }

   }

   public void writeStructureToNBT(NBTTagCompound var1) {
      NBTTagList var3 = new NBTTagList();

      for(StructureBoundingBox var5 : client.util.DecompilerRuntime.<StructureBoundingBox>asIterable(this.roomsLinkedToTheRoom)) {
         var3.appendTag(var5.toNBTTagIntArray());
      }

      var1.setTag("Entrances", var3);
   }

   public void readStructureFromNBT(NBTTagCompound var1) {
      NBTTagList var3 = var1.getTagList("Entrances", 11);

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         this.roomsLinkedToTheRoom.add(new StructureBoundingBox(var3.getIntArrayAt(var4)));
      }

   }
}
