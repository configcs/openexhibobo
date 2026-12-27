package net.minecraft.world;

import client.minecraft.CachedBlockPos;
import client.minecraft.Reflector;
import client.minecraft.ReflectorForge;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLiving$SpawnPlacementType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase$SpawnListEntry;
import net.minecraft.world.chunk.Chunk;

public final class SpawnerAnimals {
   public static final int MOB_COUNT_DIV = (int)Math.pow((double)17.0F, (double)2.0F);
   public final Set eligibleChunksForSpawning = Sets.newHashSet();
   public Map d = new HashMap();
   public int l = Integer.MAX_VALUE;
   public int U = Integer.MAX_VALUE;
   public int n;

   public int findChunksForSpawning(WorldServer var1, boolean var2, boolean var3, boolean var4) {
      if (!var2 && !var3) {
         return 0;
      } else {
         boolean var6 = true;
         EntityPlayer var7 = null;
         if (var1.playerEntities.size() == 1) {
            var7 = (EntityPlayer)var1.playerEntities.get(0);
            if (this.eligibleChunksForSpawning.size() > 0 && var7 != null && var7.chunkCoordX == this.l && var7.chunkCoordZ == this.U) {
               var6 = false;
            }
         }

         if (var6) {
            this.eligibleChunksForSpawning.clear();
            int var8 = 0;
            Iterator var9 = var1.playerEntities.iterator();
            if (var9.hasNext()) {
               EntityPlayer var10 = (EntityPlayer)var9.next();
               if (!var10.isSpectator()) {
                  int var11 = MathHelper.floorDouble(var10.posX / (double)16.0F);
                  int var12 = MathHelper.floorDouble(var10.posZ / (double)16.0F);
                  byte var13 = 8;
                  int var14 = -var13;
                  if (var14 <= var13) {
                     int var15 = -var13;
                     if (var15 <= var13) {
                        boolean var16 = var14 == -var13 || var14 == var13 || var15 == -var13 || var15 == var13;
                        ChunkCoordIntPair var17 = new ChunkCoordIntPair(var14 + var11, var15 + var12);
                        if (!this.eligibleChunksForSpawning.contains(var17)) {
                           ++var8;
                           if (!var16 && var1.getWorldBorder().contains(var17)) {
                              this.eligibleChunksForSpawning.add(var17);
                           }
                        }

                        ++var15;
                     }

                     ++var14;
                  }
               }
            }

            this.n = var8;
            if (var7 != null) {
               this.l = var7.chunkCoordX;
               this.U = var7.chunkCoordZ;
            }
         }

         int var41 = 0;
         BlockPos var42 = var1.getSpawnPoint();
         CachedBlockPos var43 = new CachedBlockPos(0, 0, 0);
         new BlockPos$MutableBlockPos();
         EnumCreatureType[] var44 = EnumCreatureType.values();
         int var45 = var44.length;
         int var46 = 0;
         if (var46 < var45) {
            EnumCreatureType var49 = var44[var46];
            if ((!var49.o() || var3) && (var49.o() || var2) && (!var49.c() || var4)) {
               int var51 = Reflector.reflectorMethod_87.exists() ? Reflector.invokeInt(var1, Reflector.reflectorMethod_87, new Object[]{var49, true}) : var1.countEntities(var49.getCreatureClass());
               int var52 = var49.getMaxNumberOfCreature() * this.n / MOB_COUNT_DIV;
               if (var51 <= var52) {
                  Object var53 = this.eligibleChunksForSpawning;
                  if (Reflector.reflectorClass_22.exists()) {
                     ArrayList var18 = Lists.newArrayList((Iterable)var53);
                     Collections.shuffle(var18);
                     var53 = var18;
                  }

                  Iterator var54 = ((Collection)var53).iterator();
                  if (var54.hasNext()) {
                     ChunkCoordIntPair var19 = (ChunkCoordIntPair)var54.next();
                     CachedBlockPos var20 = Q(var1, var19.chunkXPos, var19.chunkZPos, var43);
                     int var21 = ((BlockPos)var20).getX();
                     int var22 = ((BlockPos)var20).getY();
                     int var23 = ((BlockPos)var20).getZ();
                     Block var24 = var1.getBlockState(var20).getBlock();
                     if (!var24.isNormalCube()) {
                        int var25 = 0;
                        int var26 = 0;
                        if (var26 < 3) {
                           byte var30 = 6;
                           BiomeGenBase$SpawnListEntry var31 = null;
                           Object var32 = null;
                           int var33 = 0;
                           if (var33 < 4) {
                              int var27 = var21 + (var1.rand.nextInt(var30) - var1.rand.nextInt(var30));
                              int var28 = var22 + (var1.rand.nextInt(1) - var1.rand.nextInt(1));
                              int var29 = var23 + (var1.rand.nextInt(var30) - var1.rand.nextInt(var30));
                              BlockPos var34 = new BlockPos(var27, var28, var29);
                              float var35 = (float)var27 + 0.5F;
                              float var36 = (float)var29 + 0.5F;
                              if (!var1.isAnyPlayerWithinRangeAt((double)var35, (double)var28, (double)var36, (double)24.0F) && var42.X((double)var35, (double)var28, (double)var36) >= (double)576.0F) {
                                 if (var31 == null) {
                                    var31 = var1.getSpawnListEntryForTypeAt(var49, var34);
                                    if (var31 == null) {
                                    }
                                 }

                                 if (var1.canCreatureTypeSpawnHere(var49, var31, var34) && canCreatureTypeSpawnAtLocation(EntitySpawnPlacementRegistry.getPlacementForEntity(var31.entityClass), var1, var34)) {
                                    EntityLiving var37;
                                    try {
                                       var37 = (EntityLiving)this.d.get(var31.entityClass);
                                       if (var37 == null) {
                                          var37 = (EntityLiving)var31.entityClass.getConstructor(World.class).newInstance(var1);
                                          this.d.put(var31.entityClass, var37);
                                       }
                                    } catch (Exception var40) {
                                       var40.printStackTrace();
                                       return var41;
                                    }

                                    var37.setLocationAndAngles((double)var35, (double)var28, (double)var36, var1.rand.nextFloat() * 360.0F, 0.0F);
                                    boolean var38 = Reflector.reflectorMethod_38.exists() ? ReflectorForge.isEntityLiving(var37, var1, var35, (float)var28, var36) : var37.getCanSpawnHere() && var37.isNotColliding();
                                    if (var38) {
                                       this.d.remove(var31.entityClass);
                                       if (!ReflectorForge.isEntityLiving(var37, var1, var35, var28, var36)) {
                                          var37.onInitialSpawn(var1.getDifficultyForLocation(new BlockPos(var37)), (IEntityLivingData)var32);
                                       }

                                       if (var37.isNotColliding()) {
                                          ++var25;
                                          var1.spawnEntityInWorld(var37);
                                       }

                                       int var39 = Reflector.reflectorMethod_40.exists() ? Reflector.invokeStaticInt(Reflector.reflectorMethod_40, new Object[]{var37}) : var37.getMaxSpawnedInChunk();
                                       if (var25 >= var39) {
                                       }
                                    }

                                    var41 += var25;
                                 }
                              }

                              ++var33;
                           }

                           ++var26;
                        }
                     }
                  }
               }
            }

            ++var46;
         }

         return var41;
      }
   }

   public static BlockPos getRandomChunkPosition(World var0, int var1, int var2) {
      Chunk var3 = var0.getChunkFromChunkCoords(var1, var2);
      int var4 = var1 * 16 + var0.rand.nextInt(16);
      int var5 = var2 * 16 + var0.rand.nextInt(16);
      int var6 = MathHelper.roundUp(var3.getHeight(new BlockPos(var4, 0, var5)) + 1, 16);
      int var7 = var0.rand.nextInt(var6 > 0 ? var6 : var3.getTopFilledSegment() + 16 - 1);
      return new BlockPos(var4, var7, var5);
   }

   public static CachedBlockPos Q(World var0, int var1, int var2, CachedBlockPos var3) {
      Chunk var4 = var0.getChunkFromChunkCoords(var1, var2);
      int var5 = var1 * 16 + var0.rand.nextInt(16);
      int var6 = var2 * 16 + var0.rand.nextInt(16);
      int var7 = MathHelper.roundUp(var4.getHeightValue(var5 & 15, var6 & 15) + 1, 16);
      int var8 = var0.rand.nextInt(var7 > 0 ? var7 : var4.getTopFilledSegment() + 16 - 1);
      var3.setPosition(var5, var8, var6);
      return var3;
   }

   public static boolean canCreatureTypeSpawnAtLocation(EntityLiving$SpawnPlacementType var0, World var1, BlockPos var2) {
      if (!var1.getWorldBorder().contains(var2)) {
         return false;
      } else if (var0 == null) {
         return false;
      } else {
         Block var3 = var1.getBlockState(var2).getBlock();
         if (var0 == EntityLiving$SpawnPlacementType.IN_WATER) {
            return var3.getMaterial().isLiquid() && var1.getBlockState(var2.down()).getBlock().getMaterial().isLiquid() && !var1.getBlockState(var2.up()).getBlock().isNormalCube();
         } else {
            BlockPos var4 = var2.down();
            IBlockState var5 = var1.getBlockState(var4);
            boolean var6 = Reflector.reflectorMethod_21.exists() ? Reflector.invokeBoolean(var5.getBlock(), Reflector.reflectorMethod_21, new Object[]{var1, var4, var0}) : World.P(var1, var4);
            if (!var6) {
               return false;
            } else {
               Block var7 = var1.getBlockState(var4).getBlock();
               boolean var8 = var7 != Blocks.bedrock && var7 != Blocks.barrier;
               return var8 && !var3.isNormalCube() && !var3.getMaterial().isLiquid() && !var1.getBlockState(var2.up()).getBlock().isNormalCube();
            }
         }
      }
   }

   public static void performWorldGenSpawning(World var0, BiomeGenBase var1, int var2, int var3, int var4, int var5, Random var6) {
      List var8 = var1.getSpawnableList(EnumCreatureType.CREATURE);
      if (!var8.isEmpty()) {
         while(var6.nextFloat() < var1.getSpawningChance()) {
            BiomeGenBase$SpawnListEntry var9 = (BiomeGenBase$SpawnListEntry)WeightedRandom.getRandomItem(var0.rand, var8);
            int var10 = var9.minGroupCount + var6.nextInt(1 + var9.maxGroupCount - var9.minGroupCount);
            IEntityLivingData var11 = null;
            int var12 = var2 + var6.nextInt(var4);
            int var13 = var3 + var6.nextInt(var5);
            int var14 = var12;
            int var15 = var13;

            for(int var16 = 0; var16 < var10; ++var16) {
               boolean var17 = false;

               for(int var18 = 0; !var17 && var18 < 4; ++var18) {
                  BlockPos var19 = var0.getTopSolidOrLiquidBlock(new BlockPos(var12, 0, var13));
                  if (canCreatureTypeSpawnAtLocation(EntityLiving$SpawnPlacementType.ON_GROUND, var0, var19)) {
                     EntityLiving var20;
                     try {
                        var20 = (EntityLiving)var9.entityClass.getConstructor(World.class).newInstance(var0);
                     } catch (Exception var22) {
                        var22.printStackTrace();
                        continue;
                     }

                     if (Reflector.reflectorMethod_38.exists()) {
                        Object var21 = Reflector.invokeStaticObject(Reflector.reflectorMethod_38, new Object[]{var20, var0, (float)var12 + 0.5F, var19.getY(), (float)var13 + 0.5F});
                        if (var21 == ReflectorForge.DENY) {
                           continue;
                        }
                     }

                     var20.setLocationAndAngles((double)((float)var12 + 0.5F), (double)var19.getY(), (double)((float)var13 + 0.5F), var6.nextFloat() * 360.0F, 0.0F);
                     var0.spawnEntityInWorld(var20);
                     var11 = var20.onInitialSpawn(var0.getDifficultyForLocation(new BlockPos(var20)), var11);
                     var17 = true;
                  }

                  var12 += var6.nextInt(5) - var6.nextInt(5);

                  for(var13 += var6.nextInt(5) - var6.nextInt(5); var12 < var2 || var12 >= var2 + var4 || var13 < var3 || var13 >= var3 + var4; var13 = var15 + var6.nextInt(5) - var6.nextInt(5)) {
                     var12 = var14 + var6.nextInt(5) - var6.nextInt(5);
                  }
               }
            }
         }
      }

   }
}
