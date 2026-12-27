package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDirt$DirtType;
import net.minecraft.block.BlockStone;
import net.minecraft.block.BlockStone$EnumType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.MapData$MapInfo;

public class ItemMap extends ItemMapBase {
   public ItemMap() {
      this.setHasSubtypes(true);
   }

   public static MapData loadMapData(int var0, World var1) {
      String var2 = "map_" + var0;
      MapData var3 = (MapData)var1.loadItemData(MapData.class, var2);
      if (var3 == null) {
         var3 = new MapData(var2);
         var1.setItemData(var2, var3);
      }

      return var3;
   }

   public MapData getMapData(ItemStack var1, World var2) {
      String var3 = "map_" + var1.getMetadata();
      MapData var4 = (MapData)var2.loadItemData(MapData.class, var3);
      if (var4 == null && !var2.isRemote) {
         var1.setItemDamage(var2.getUniqueDataId("map"));
         var3 = "map_" + var1.getMetadata();
         var4 = new MapData(var3);
         var4.scale = 3;
         var4.calculateMapCenter((double)var2.getWorldInfo().s(), (double)var2.getWorldInfo().C(), var4.scale);
         var4.O = (byte)var2.provider.getDimensionId();
         var4.markDirty();
         var2.setItemData(var3, var4);
      }

      return var4;
   }

   public void updateMapData(World var1, Entity var2, MapData var3) {
      if (var1.provider.getDimensionId() == var3.O && var2 instanceof EntityPlayer) {
         int var5 = 1 << var3.scale;
         int var6 = var3.xCenter;
         int var7 = var3.zCenter;
         int var8 = MathHelper.floorDouble(var2.posX - (double)var6) / var5 + 64;
         int var9 = MathHelper.floorDouble(var2.posZ - (double)var7) / var5 + 64;
         int var10 = 128 / var5;
         if (var1.provider.T()) {
            var10 /= 2;
         }

         MapData$MapInfo var11 = var3.getMapInfo((EntityPlayer)var2);
         ++var11.w;
         boolean var12 = false;

         for(int var13 = var8 - var10 + 1; var13 < var8 + var10; ++var13) {
            if ((var13 & 15) == (var11.w & 15) || var12) {
               var12 = false;
               double var14 = (double)0.0F;

               for(int var16 = var9 - var10 - 1; var16 < var9 + var10; ++var16) {
                  if (var13 >= 0 && var16 >= -1 && var13 < 128 && var16 < 128) {
                     int var17 = var13 - var8;
                     int var18 = var16 - var9;
                     boolean var19 = var17 * var17 + var18 * var18 > (var10 - 2) * (var10 - 2);
                     int var20 = (var6 / var5 + var13 - 64) * var5;
                     int var21 = (var7 / var5 + var16 - 64) * var5;
                     HashMultiset var22 = HashMultiset.create();
                     Chunk var23 = var1.getChunkFromBlockCoords(new BlockPos(var20, 0, var21));
                     if (!var23.isEmpty()) {
                        int var24 = var20 & 15;
                        int var25 = var21 & 15;
                        int var26 = 0;
                        double var27 = (double)0.0F;
                        if (var1.provider.T()) {
                           int var29 = var20 + var21 * 231871;
                           var29 = var29 * var29 * 31287121 + var29 * 11;
                           if ((var29 >> 20 & 1) == 0) {
                              var22.add(Blocks.dirt.getMapColor(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.DIRT)), 10);
                           } else {
                              var22.add(Blocks.stone.getMapColor(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone$EnumType.STONE)), 100);
                           }

                           var27 = (double)100.0F;
                        } else {
                           BlockPos$MutableBlockPos var38 = new BlockPos$MutableBlockPos();

                           for(int var30 = 0; var30 < var5; ++var30) {
                              for(int var31 = 0; var31 < var5; ++var31) {
                                 int var32 = var23.getHeightValue(var30 + var24, var31 + var25) + 1;
                                 IBlockState var33 = Blocks.air.getDefaultState();
                                 if (var32 > 1) {
                                    do {
                                       --var32;
                                       var33 = var23.getBlockState(var38.set(var30 + var24, var32, var31 + var25));
                                    } while(var33.getBlock().getMapColor(var33) == MapColor.airColor && var32 > 0);

                                    if (var32 > 0 && var33.getBlock().getMaterial().isLiquid()) {
                                       int var34 = var32 - 1;

                                       Block var35;
                                       do {
                                          var35 = var23.getBlock(var30 + var24, var34--, var31 + var25);
                                          ++var26;
                                       } while(var34 > 0 && var35.getMaterial().isLiquid());
                                    }
                                 }

                                 var27 += (double)var32 / (double)(var5 * var5);
                                 var22.add(var33.getBlock().getMapColor(var33));
                              }
                           }
                        }

                        var26 /= var5 * var5;
                        double var39 = (var27 - var14) * (double)4.0F / (double)(var5 + 4) + ((double)(var13 + var16 & 1) - (double)0.5F) * 0.4;
                        byte var41 = 1;
                        if (var39 > 0.6) {
                           var41 = 2;
                        }

                        if (var39 < -0.6) {
                           var41 = 0;
                        }

                        MapColor var42 = (MapColor)Iterables.getFirst(Multisets.copyHighestCountFirst(var22), MapColor.airColor);
                        if (var42 == MapColor.d) {
                           var39 = (double)var26 * 0.1 + (double)(var13 + var16 & 1) * 0.2;
                           var41 = 1;
                           if (var39 < (double)0.5F) {
                              var41 = 2;
                           }

                           if (var39 > 0.9) {
                              var41 = 0;
                           }
                        }

                        var14 = var27;
                        if (var16 >= 0 && var17 * var17 + var18 * var18 < var10 * var10 && (!var19 || (var13 + var16 & 1) != 0)) {
                           byte var43 = var3.colors[var13 + var16 * 128];
                           byte var44 = (byte)(var42.colorIndex * 4 + var41);
                           if (var43 != var44) {
                              var3.colors[var13 + var16 * 128] = var44;
                              var3.updateMapData(var13, var16);
                              var12 = true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

   }

   public void onUpdate(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
      if (!var2.isRemote) {
         MapData var6 = this.getMapData(var1, var2);
         if (var3 instanceof EntityPlayer) {
            EntityPlayer var7 = (EntityPlayer)var3;
            var6.updateVisiblePlayers(var7, var1);
         }

         if (var5) {
            this.updateMapData(var2, var3, var6);
         }
      }

   }

   public Packet createMapDataPacket(ItemStack var1, World var2, EntityPlayer var3) {
      return this.getMapData(var1, var2).getMapPacket(var1, var2, var3);
   }

   public void onCreated(ItemStack var1, World var2, EntityPlayer var3) {
      if (var1.hasTagCompound() && var1.getTagCompound().getBoolean("map_is_scaling")) {
         MapData var4 = Items.filled_map.getMapData(var1, var2);
         var1.setItemDamage(var2.getUniqueDataId("map"));
         MapData var5 = new MapData("map_" + var1.getMetadata());
         var5.scale = (byte)(var4.scale + 1);
         if (var5.scale > 4) {
            var5.scale = 4;
         }

         var5.calculateMapCenter((double)var4.xCenter, (double)var4.zCenter, var5.scale);
         var5.O = var4.O;
         var5.markDirty();
         var2.setItemData("map_" + var1.getMetadata(), var5);
      }

   }

   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      MapData var6 = this.getMapData(var1, var2.worldObj);
      if (var4) {
         if (var6 == null) {
            var3.add("Unknown map");
         } else {
            var3.add("Scaling at 1:" + (1 << var6.scale));
            var3.add("(Level " + var6.scale + "/4)");
         }
      }

   }
}
