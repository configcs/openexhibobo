package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.block.state.pattern.BlockPattern$PatternHelper;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.block.state.pattern.FactoryBlockPattern;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockPumpkin extends BlockDirectional {
   public BlockPattern snowmanBasePattern;
   public BlockPattern snowmanPattern;
   public BlockPattern golemBasePattern;
   public BlockPattern golemPattern;
   public static final Predicate V = new BlockPumpkin$1();

   public BlockPumpkin() {
      super(Material.gourd, MapColor.adobeColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      super.onBlockAdded(var1, var2, var3);
      this.trySpawnGolem(var1, var2);
   }

   public boolean canDispenserPlace(World var1, BlockPos var2) {
      return this.getSnowmanBasePattern().match(var1, var2) != null || this.getGolemBasePattern().match(var1, var2) != null;
   }

   public void trySpawnGolem(World var1, BlockPos var2) {
      BlockPattern$PatternHelper var4;
      if ((var4 = this.getSnowmanPattern().match(var1, var2)) != null) {
         for(int var5 = 0; var5 < this.getSnowmanPattern().getThumbLength(); ++var5) {
            BlockWorldState var6 = var4.translateOffset(0, var5, 0);
            var1.setBlockState(var6.getPos(), Blocks.air.getDefaultState(), 2);
         }

         EntitySnowman var11 = new EntitySnowman(var1);
         BlockPos var14 = var4.translateOffset(0, 2, 0).getPos();
         var11.setLocationAndAngles((double)var14.getX() + (double)0.5F, (double)var14.getY() + 0.05, (double)var14.getZ() + (double)0.5F, 0.0F, 0.0F);
         var1.spawnEntityInWorld(var11);

         for(int var7 = 0; var7 < 120; ++var7) {
            var1.spawnParticle(EnumParticleTypes.SNOW_SHOVEL, (double)var14.getX() + var1.rand.nextDouble(), (double)var14.getY() + var1.rand.nextDouble() * (double)2.5F, (double)var14.getZ() + var1.rand.nextDouble(), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }

         for(int var17 = 0; var17 < this.getSnowmanPattern().getThumbLength(); ++var17) {
            BlockWorldState var8 = var4.translateOffset(0, var17, 0);
            var1.notifyNeighborsRespectDebug(var8.getPos(), Blocks.air);
         }
      } else if ((var4 = this.getGolemPattern().match(var1, var2)) != null) {
         for(int var12 = 0; var12 < this.getGolemPattern().getPalmLength(); ++var12) {
            for(int var15 = 0; var15 < this.getGolemPattern().getThumbLength(); ++var15) {
               var1.setBlockState(var4.translateOffset(var12, var15, 0).getPos(), Blocks.air.getDefaultState(), 2);
            }
         }

         BlockPos var13 = var4.translateOffset(1, 2, 0).getPos();
         EntityIronGolem var16 = new EntityIronGolem(var1);
         var16.setPlayerCreated(true);
         var16.setLocationAndAngles((double)var13.getX() + (double)0.5F, (double)var13.getY() + 0.05, (double)var13.getZ() + (double)0.5F, 0.0F, 0.0F);
         var1.spawnEntityInWorld(var16);

         for(int var18 = 0; var18 < 120; ++var18) {
            var1.spawnParticle(EnumParticleTypes.SNOWBALL, (double)var13.getX() + var1.rand.nextDouble(), (double)var13.getY() + var1.rand.nextDouble() * 3.9, (double)var13.getZ() + var1.rand.nextDouble(), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }

         for(int var19 = 0; var19 < this.getGolemPattern().getPalmLength(); ++var19) {
            for(int var20 = 0; var20 < this.getGolemPattern().getThumbLength(); ++var20) {
               BlockWorldState var9 = var4.translateOffset(var19, var20, 0);
               var1.notifyNeighborsRespectDebug(var9.getPos(), Blocks.air);
            }
         }
      }

   }

   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return var1.getBlockState(var2).getBlock().blockMaterial.L() && World.P(var1, var2.down());
   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, var8.getHorizontalFacing().getOpposite());
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(var1));
   }

   public int getMetaFromState(IBlockState var1) {
      return ((EnumFacing)var1.getValue(FACING)).getHorizontalIndex();
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING});
   }

   public BlockPattern getSnowmanBasePattern() {
      if (this.snowmanBasePattern == null) {
         this.snowmanBasePattern = FactoryBlockPattern.start().aisle(new String[]{" ", "#", "#"}).where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.snow))).build();
      }

      return this.snowmanBasePattern;
   }

   public BlockPattern getSnowmanPattern() {
      if (this.snowmanPattern == null) {
         this.snowmanPattern = FactoryBlockPattern.start().aisle(new String[]{"^", "#", "#"}).where('^', BlockWorldState.hasState(V)).where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.snow))).build();
      }

      return this.snowmanPattern;
   }

   public BlockPattern getGolemBasePattern() {
      if (this.golemBasePattern == null) {
         this.golemBasePattern = FactoryBlockPattern.start().aisle(new String[]{"~ ~", "###", "~#~"}).where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.iron_block))).where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air))).build();
      }

      return this.golemBasePattern;
   }

   public BlockPattern getGolemPattern() {
      if (this.golemPattern == null) {
         this.golemPattern = FactoryBlockPattern.start().aisle(new String[]{"~^~", "###", "~#~"}).where('^', BlockWorldState.hasState(V)).where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.iron_block))).where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air))).build();
      }

      return this.golemPattern;
   }
}
