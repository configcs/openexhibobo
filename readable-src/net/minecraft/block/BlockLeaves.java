package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public abstract class BlockLeaves extends BlockLeavesBase {
   public static final PropertyBool DECAYABLE = PropertyBool.create("decayable");
   public static final PropertyBool CHECK_DECAY = PropertyBool.create("check_decay");
   int[] surroundings;
   public int iconIndex;
   public boolean isTransparent;

   public BlockLeaves() {
      super(Material.leaves, false);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setHardness(0.2F);
      this.setLightOpacity(1);
      this.setStepSound(C);
   }

   public int getBlockColor() {
      return ColorizerFoliage.getFoliageColor((double)0.5F, (double)1.0F);
   }

   public int getRenderColor(IBlockState var1) {
      return ColorizerFoliage.getFoliageColorBasic();
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return BiomeColorHelper.H(var1, var2);
   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      byte var5 = 1;
      int var6 = var5 + 1;
      int var7 = var2.getX();
      int var8 = var2.getY();
      int var9 = var2.getZ();
      if (var1.isAreaLoaded(new BlockPos(var7 - var6, var8 - var6, var9 - var6), new BlockPos(var7 + var6, var8 + var6, var9 + var6))) {
         for(int var10 = -var5; var10 <= var5; ++var10) {
            for(int var11 = -var5; var11 <= var5; ++var11) {
               for(int var12 = -var5; var12 <= var5; ++var12) {
                  BlockPos var13 = var2.add(var10, var11, var12);
                  IBlockState var14 = var1.getBlockState(var13);
                  if (var14.getBlock().getMaterial() == Material.leaves && !(Boolean)var14.getValue(CHECK_DECAY)) {
                     var1.setBlockState(var13, var14.withProperty(CHECK_DECAY, true), 4);
                  }
               }
            }
         }
      }

   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote && (Boolean)var3.getValue(CHECK_DECAY) && (Boolean)var3.getValue(DECAYABLE)) {
         byte var6 = 4;
         int var7 = var6 + 1;
         int var8 = var2.getX();
         int var9 = var2.getY();
         int var10 = var2.getZ();
         byte var11 = 32;
         int var12 = var11 * var11;
         int var13 = var11 / 2;
         if (this.surroundings == null) {
            this.surroundings = new int[var11 * var11 * var11];
         }

         if (var1.isAreaLoaded(new BlockPos(var8 - var7, var9 - var7, var10 - var7), new BlockPos(var8 + var7, var9 + var7, var10 + var7))) {
            BlockPos$MutableBlockPos var14 = new BlockPos$MutableBlockPos();

            for(int var15 = -var6; var15 <= var6; ++var15) {
               for(int var16 = -var6; var16 <= var6; ++var16) {
                  for(int var17 = -var6; var17 <= var6; ++var17) {
                     Block var18 = var1.getBlockState(var14.set(var8 + var15, var9 + var16, var10 + var17)).getBlock();
                     if (var18 != Blocks.log && var18 != Blocks.log2) {
                        if (var18.getMaterial() == Material.leaves) {
                           this.surroundings[(var15 + var13) * var12 + (var16 + var13) * var11 + var17 + var13] = -2;
                        } else {
                           this.surroundings[(var15 + var13) * var12 + (var16 + var13) * var11 + var17 + var13] = -1;
                        }
                     } else {
                        this.surroundings[(var15 + var13) * var12 + (var16 + var13) * var11 + var17 + var13] = 0;
                     }
                  }
               }
            }

            for(int var20 = 1; var20 <= 4; ++var20) {
               for(int var21 = -var6; var21 <= var6; ++var21) {
                  for(int var22 = -var6; var22 <= var6; ++var22) {
                     for(int var23 = -var6; var23 <= var6; ++var23) {
                        if (this.surroundings[(var21 + var13) * var12 + (var22 + var13) * var11 + var23 + var13] == var20 - 1) {
                           if (this.surroundings[(var21 + var13 - 1) * var12 + (var22 + var13) * var11 + var23 + var13] == -2) {
                              this.surroundings[(var21 + var13 - 1) * var12 + (var22 + var13) * var11 + var23 + var13] = var20;
                           }

                           if (this.surroundings[(var21 + var13 + 1) * var12 + (var22 + var13) * var11 + var23 + var13] == -2) {
                              this.surroundings[(var21 + var13 + 1) * var12 + (var22 + var13) * var11 + var23 + var13] = var20;
                           }

                           if (this.surroundings[(var21 + var13) * var12 + (var22 + var13 - 1) * var11 + var23 + var13] == -2) {
                              this.surroundings[(var21 + var13) * var12 + (var22 + var13 - 1) * var11 + var23 + var13] = var20;
                           }

                           if (this.surroundings[(var21 + var13) * var12 + (var22 + var13 + 1) * var11 + var23 + var13] == -2) {
                              this.surroundings[(var21 + var13) * var12 + (var22 + var13 + 1) * var11 + var23 + var13] = var20;
                           }

                           if (this.surroundings[(var21 + var13) * var12 + (var22 + var13) * var11 + (var23 + var13 - 1)] == -2) {
                              this.surroundings[(var21 + var13) * var12 + (var22 + var13) * var11 + (var23 + var13 - 1)] = var20;
                           }

                           if (this.surroundings[(var21 + var13) * var12 + (var22 + var13) * var11 + var23 + var13 + 1] == -2) {
                              this.surroundings[(var21 + var13) * var12 + (var22 + var13) * var11 + var23 + var13 + 1] = var20;
                           }
                        }
                     }
                  }
               }
            }
         }

         int var19 = this.surroundings[var13 * var12 + var13 * var11 + var13];
         if (var19 >= 0) {
            var1.setBlockState(var2, var3.withProperty(CHECK_DECAY, false), 4);
         } else {
            this.destroy(var1, var2);
         }
      }

   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (var1.isRainingAt(var2.up()) && !World.P(var1, var2.down()) && var4.nextInt(15) == 1) {
         double var5 = (double)((float)var2.getX() + var4.nextFloat());
         double var7 = (double)var2.getY() - 0.05;
         double var9 = (double)((float)var2.getZ() + var4.nextFloat());
         var1.spawnParticle(EnumParticleTypes.DRIP_WATER, var5, var7, var9, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

   }

   public void destroy(World var1, BlockPos var2) {
      this.dropBlockAsItem(var1, var2, var1.getBlockState(var2), 0);
      var1.setBlockToAir(var2);
   }

   public int quantityDropped(Random var1) {
      return var1.nextInt(20) == 0 ? 1 : 0;
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(Blocks.sapling);
   }

   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
      if (!var1.isRemote) {
         int var6 = this.getSaplingDropChance(var3);
         if (var5 > 0) {
            var6 -= 2 << var5;
            if (var6 < 10) {
               var6 = 10;
            }
         }

         if (var1.rand.nextInt(var6) == 0) {
            Item var7 = this.getItemDropped(var3, var1.rand, var5);
            spawnAsEntity(var1, var2, new ItemStack(var7, 1, this.damageDropped(var3)));
         }

         var6 = 200;
         if (var5 > 0) {
            var6 -= 10 << var5;
            if (var6 < 40) {
               var6 = 40;
            }
         }

         this.dropApple(var1, var2, var3, var6);
      }

   }

   public void dropApple(World var1, BlockPos var2, IBlockState var3, int var4) {
   }

   public int getSaplingDropChance(IBlockState var1) {
      return 20;
   }

   public boolean isOpaqueCube() {
      return !this.fancyGraphics;
   }

   public void setGraphicsLevel(boolean var1) {
      this.isTransparent = var1;
      this.fancyGraphics = var1;
      this.iconIndex = var1 ? 0 : 1;
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return this.isTransparent ? EnumWorldBlockLayer.CUTOUT_MIPPED : EnumWorldBlockLayer.SOLID;
   }

   public boolean isVisuallyOpaque() {
      return false;
   }

   public abstract BlockPlanks$EnumType getWoodType(int var1);
}
