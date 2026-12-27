package net.minecraft.block;

import client.event.BlockCollisionEvent;
import client.event.EventBus;
import client.minecraft.ViaLoadingBase;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public abstract class BlockLiquid extends Block {
   public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 15);
   public static final long p = -2631373144794857473L;

   public BlockLiquid(Material var1) {
      super(var1);
      this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      this.setTickRandomly(true);
   }

   public boolean isPassable(IBlockAccess var1, BlockPos var2) {
      return this.blockMaterial != Material.lava;
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return this.blockMaterial == Material.water ? BiomeColorHelper.c(var1, var2) : (int)p;
   }

   public static float getLiquidHeightPercent(int var0) {
      if (var0 >= 8) {
         var0 = 0;
      }

      return (float)(var0 + 1) / 9.0F;
   }

   public int getLevel(IBlockAccess var1, BlockPos var2) {
      return var1.getBlockState(var2).getBlock().getMaterial() == this.blockMaterial ? (Integer)var1.getBlockState(var2).getValue(LEVEL) : -1;
   }

   public int getEffectiveFlowDecay(IBlockAccess var1, BlockPos var2) {
      int var3 = this.getLevel(var1, var2);
      return var3 >= 8 ? 0 : var3;
   }

   public boolean isFullCube() {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean canCollideCheck(IBlockState var1, boolean var2) {
      return var2 && (Integer)var1.getValue(LEVEL) == 0;
   }

   public boolean isBlockSolid(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() > ProtocolVersion.v1_12.getVersion()) {
         return this.u(var1, var2, var3);
      } else {
         Material var4 = var1.getBlockState(var2).getBlock().getMaterial();
         return var4 == this.blockMaterial ? false : (var3 == EnumFacing.UP ? true : (var4 == Material.ice ? false : super.isBlockSolid(var1, var2, var3)));
      }
   }

   public boolean shouldSideBeRendered(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      return var1.getBlockState(var2).getBlock().getMaterial() == this.blockMaterial ? false : (var3 == EnumFacing.UP ? true : super.shouldSideBeRendered(var1, var2, var3));
   }

   public boolean shouldRenderSides(IBlockAccess var1, BlockPos var2) {
      for(int var4 = -1; var4 <= 1; ++var4) {
         for(int var5 = -1; var5 <= 1; ++var5) {
            IBlockState var6 = var1.getBlockState(var2.add(var4, 0, var5));
            Block var7 = var6.getBlock();
            Material var8 = var7.getMaterial();
            if (var8 != this.blockMaterial && !var7.a()) {
               return true;
            }
         }
      }

      return false;
   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      BlockCollisionEvent var4 = (BlockCollisionEvent)EventBus.getEventForClass(BlockCollisionEvent.class);
      var4.fire(this, var2, new AxisAlignedBB((double)var2.getX() + this.minX, (double)var2.getY() + this.minY, (double)var2.getZ() + this.minZ, (double)var2.getX() + this.maxX, (double)var2.getY() + this.maxY, (double)var2.getZ() + this.maxZ));
      return var4.isCancelled() ? var4.getBoundingBox() : null;
   }

   public int getRenderType() {
      return 1;
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return null;
   }

   public int quantityDropped(Random var1) {
      return 0;
   }

   public static boolean I(Block var0) {
      return var0 instanceof BlockLeaves || var0 instanceof BlockTrapDoor || var0 == Blocks.beacon || var0 == Blocks.cauldron || var0 == Blocks.glass || var0 == Blocks.glowstone || var0 == Blocks.ice || var0 == Blocks.sea_lantern || var0 == Blocks.stained_glass;
   }

   public static boolean c(Block var0) {
      return I(var0) || var0 == Blocks.piston || var0 == Blocks.sticky_piston || var0 == Blocks.piston_head;
   }

   public boolean u(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      IBlockState var4 = var1.getBlockState(var2);
      Block var5 = var4.getBlock();
      Material var6 = var4.getBlock().getMaterial();
      if (var6 == this.getMaterial()) {
         return false;
      } else if (var3 == EnumFacing.UP) {
         return true;
      } else if (var6 == Material.ice) {
         return false;
      } else {
         boolean var7 = c(var5) || var5 instanceof BlockStairs;
         return !var7 && var4.getBlock().isBlockSolid(var1, var2, var3);
      }
   }

   public Vec3 getFlowVector(IBlockAccess var1, BlockPos var2) {
      Vec3 var4 = new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
      int var5 = this.getEffectiveFlowDecay(var1, var2);

      for(EnumFacing var7 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         BlockPos var8 = var2.offset(var7);
         int var9 = this.getEffectiveFlowDecay(var1, var8);
         if (var9 < 0) {
            if (!var1.getBlockState(var8).getBlock().getMaterial().blocksMovement()) {
               var9 = this.getEffectiveFlowDecay(var1, var8.down());
               if (var9 >= 0) {
                  int var10 = var9 - (var5 - 8);
                  var4 = var4.addVector((double)((var8.getX() - var2.getX()) * var10), (double)((var8.getY() - var2.getY()) * var10), (double)((var8.getZ() - var2.getZ()) * var10));
               }
            }
         } else if (var9 >= 0) {
            int var15 = var9 - var5;
            var4 = var4.addVector((double)((var8.getX() - var2.getX()) * var15), (double)((var8.getY() - var2.getY()) * var15), (double)((var8.getZ() - var2.getZ()) * var15));
         }
      }

      if ((Integer)var1.getBlockState(var2).getValue(LEVEL) >= 8) {
         for(EnumFacing var12 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            BlockPos var13 = var2.offset(var12);
            if (this.isBlockSolid(var1, var13, var12) || this.isBlockSolid(var1, var13.up(), var12)) {
               var4 = var4.normalize().addVector((double)0.0F, (double)-6.0F, (double)0.0F);
               break;
            }
         }
      }

      return var4.normalize();
   }

   public Vec3 modifyAcceleration(World var1, BlockPos var2, Entity var3, Vec3 var4) {
      return var4.add(this.getFlowVector(var1, var2));
   }

   public int tickRate(World var1) {
      return this.blockMaterial == Material.water ? 5 : (this.blockMaterial == Material.lava ? (var1.provider.T() ? 10 : 30) : 0);
   }

   public int getMixedBrightnessForBlock(IBlockAccess var1, BlockPos var2) {
      int var3 = var1.getCombinedLight(var2, 0);
      int var4 = var1.getCombinedLight(var2.up(), 0);
      int var5 = var3 & 255;
      int var6 = var4 & 255;
      int var7 = var3 >> 16 & 255;
      int var8 = var4 >> 16 & 255;
      return (var5 > var6 ? var5 : var6) | (var7 > var8 ? var7 : var8) << 16;
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return this.blockMaterial == Material.water ? EnumWorldBlockLayer.TRANSLUCENT : EnumWorldBlockLayer.SOLID;
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      double var6 = (double)var2.getX();
      double var8 = (double)var2.getY();
      double var10 = (double)var2.getZ();
      if (this.blockMaterial == Material.water) {
         int var12 = (Integer)var3.getValue(LEVEL);
         if (var12 > 0 && var12 < 8) {
            if (var4.nextInt(64) == 0) {
               var1.playSound(var6 + (double)0.5F, var8 + (double)0.5F, var10 + (double)0.5F, "liquid.water", var4.nextFloat() * 0.25F + 0.75F, var4.nextFloat() * 1.0F + 0.5F, false);
            }
         } else if (var4.nextInt(10) == 0) {
            var1.spawnParticle(EnumParticleTypes.SUSPENDED, var6 + (double)var4.nextFloat(), var8 + (double)var4.nextFloat(), var10 + (double)var4.nextFloat(), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      }

      if (this.blockMaterial == Material.lava && var1.getBlockState(var2.up()).getBlock().getMaterial() == Material.air && !var1.getBlockState(var2.up()).getBlock().isOpaqueCube()) {
         if (var4.nextInt(100) == 0) {
            double var19 = var6 + (double)var4.nextFloat();
            double var14 = var8 + this.maxY;
            double var16 = var10 + (double)var4.nextFloat();
            var1.spawnParticle(EnumParticleTypes.LAVA, var19, var14, var16, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            var1.playSound(var19, var14, var16, "liquid.lavapop", 0.2F + var4.nextFloat() * 0.2F, 0.9F + var4.nextFloat() * 0.15F, false);
         }

         if (var4.nextInt(200) == 0) {
            var1.playSound(var6, var8, var10, "liquid.lava", 0.2F + var4.nextFloat() * 0.2F, 0.9F + var4.nextFloat() * 0.15F, false);
         }
      }

      if (var4.nextInt(10) == 0 && World.P(var1, var2.down())) {
         Material var20 = var1.getBlockState(var2.down(2)).getBlock().getMaterial();
         if (!var20.blocksMovement() && !var20.isLiquid()) {
            double var13 = var6 + (double)var4.nextFloat();
            double var15 = var8 - 1.05;
            double var17 = var10 + (double)var4.nextFloat();
            if (this.blockMaterial == Material.water) {
               var1.spawnParticle(EnumParticleTypes.DRIP_WATER, var13, var15, var17, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            } else {
               var1.spawnParticle(EnumParticleTypes.DRIP_LAVA, var13, var15, var17, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }
      }

   }

   public static double getFlowDirection(IBlockAccess var0, BlockPos var1, Material var2) {
      Vec3 var3 = getFlowingBlock(var2).getFlowVector(var0, var1);
      return var3.xCoord == (double)0.0F && var3.zCoord == (double)0.0F ? (double)-1000.0F : MathHelper.atan2(var3.zCoord, var3.xCoord) - (Math.PI / 2D);
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      this.checkForMixing(var1, var2, var3);
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      this.checkForMixing(var1, var2, var3);
   }

   public boolean checkForMixing(World var1, BlockPos var2, IBlockState var3) {
      if (this.blockMaterial == Material.lava) {
         boolean var5 = false;

         for(EnumFacing var9 : EnumFacing.values()) {
            if (var9 != EnumFacing.DOWN && var1.getBlockState(var2.offset(var9)).getBlock().getMaterial() == Material.water) {
               var5 = true;
               break;
            }
         }

         if (var5) {
            Integer var10 = (Integer)var3.getValue(LEVEL);
            if (var10 == 0) {
               var1.setBlockState(var2, Blocks.obsidian.getDefaultState());
               this.triggerMixEffects(var1, var2);
               return true;
            }

            if (var10 <= 4) {
               var1.setBlockState(var2, Blocks.cobblestone.getDefaultState());
               this.triggerMixEffects(var1, var2);
               return true;
            }
         }
      }

      return false;
   }

   public void triggerMixEffects(World var1, BlockPos var2) {
      double var4 = (double)var2.getX();
      double var6 = (double)var2.getY();
      double var8 = (double)var2.getZ();
      var1.playSoundEffect(var4 + (double)0.5F, var6 + (double)0.5F, var8 + (double)0.5F, "random.fizz", 0.5F, 2.6F + (var1.rand.nextFloat() - var1.rand.nextFloat()) * 0.8F);

      for(int var10 = 0; var10 < 8; ++var10) {
         var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var4 + Math.random(), var6 + 1.2, var8 + Math.random(), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(LEVEL, var1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Integer)var1.getValue(LEVEL);
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{LEVEL});
   }

   public static BlockDynamicLiquid getFlowingBlock(Material var0) {
      if (var0 == Material.water) {
         return Blocks.flowing_water;
      } else if (var0 == Material.lava) {
         return Blocks.flowing_lava;
      } else {
         throw new IllegalArgumentException("Invalid material");
      }
   }

   public static BlockStaticLiquid getStaticBlock(Material var0) {
      if (var0 == Material.water) {
         return Blocks.water;
      } else if (var0 == Material.lava) {
         return Blocks.lava;
      } else {
         throw new IllegalArgumentException("Invalid material");
      }
   }
}
