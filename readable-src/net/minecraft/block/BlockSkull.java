package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.block.state.pattern.BlockPattern$PatternHelper;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.block.state.pattern.FactoryBlockPattern;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StatCollector;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSkull extends BlockContainer {
   public static final PropertyDirection FACING = PropertyDirection.create("facing");
   public static final PropertyBool NODROP = PropertyBool.create("nodrop");
   public static final Predicate IS_WITHER_SKELETON = new BlockSkull$1();
   public BlockPattern witherBasePattern;
   public BlockPattern witherPattern;

   public BlockSkull() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(NODROP, false));
      this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("tile.skull.skeleton.name");
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      switch (BlockSkull$2.$SwitchMap$net$minecraft$util$EnumFacing[((EnumFacing)var1.getBlockState(var2).getValue(FACING)).ordinal()]) {
         case 1:
         default:
            this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
            break;
         case 2:
            this.setBlockBounds(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
            break;
         case 3:
            this.setBlockBounds(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
            break;
         case 4:
            this.setBlockBounds(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
            break;
         case 5:
            this.setBlockBounds(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      this.setBlockBoundsBasedOnState(var1, var2);
      return super.getCollisionBoundingBox(var1, var2, var3);
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, var8.getHorizontalFacing()).withProperty(NODROP, false);
   }

   @Override
   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntitySkull();
   }

   @Override
   public Item getItem(World var1, BlockPos var2) {
      return Items.skull;
   }

   @Override
   public int getDamageValue(World var1, BlockPos var2) {
      TileEntity var3 = var1.getTileEntity(var2);
      return var3 instanceof TileEntitySkull ? ((TileEntitySkull)var3).getSkullType() : super.getDamageValue(var1, var2);
   }

   @Override
   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
   }

   @Override
   public void onBlockHarvested(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4) {
      if (var4.capabilities.isCreativeMode) {
         var3 = var3.withProperty(NODROP, true);
         var1.setBlockState(var2, var3, 4);
      }

      super.onBlockHarvested(var1, var2, var3, var4);
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      if (!var1.isRemote) {
         if (!(Boolean)var3.getValue(NODROP) && var1.getTileEntity(var2) instanceof TileEntitySkull var5) {
            ItemStack var6 = new ItemStack(Items.skull, 1, this.getDamageValue(var1, var2));
            if (var5.getSkullType() == 3 && var5.getPlayerProfile() != null) {
               var6.setTagCompound(new NBTTagCompound());
               NBTTagCompound var7 = new NBTTagCompound();
               NBTUtil.writeGameProfile(var7, var5.getPlayerProfile());
               var6.getTagCompound().setTag("SkullOwner", var7);
            }

            spawnAsEntity(var1, var2, var6);
         }

         super.breakBlock(var1, var2, var3);
      }
   }

   @Override
   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.skull;
   }

   public boolean canDispenserPlace(World var1, BlockPos var2, ItemStack var3) {
      return var3.getMetadata() == 1 && var2.getY() >= 2 && var1.getDifficulty() != EnumDifficulty.PEACEFUL && !var1.isRemote
         ? this.getWitherBasePattern().match(var1, var2) != null
         : false;
   }

   public void checkWitherSpawn(World var1, BlockPos var2, TileEntitySkull var3) {
      if (var3.getSkullType() == 1 && var2.getY() >= 2 && var1.getDifficulty() != EnumDifficulty.PEACEFUL && !var1.isRemote) {
         BlockPattern var5 = this.getWitherPattern();
         BlockPattern$PatternHelper var6 = var5.match(var1, var2);
         if (var6 != null) {
            for (int var7 = 0; var7 < 3; var7++) {
               BlockWorldState var8 = var6.translateOffset(var7, 0, 0);
               var1.setBlockState(var8.getPos(), var8.getBlockState().withProperty(NODROP, true), 2);
            }

            for (int var13 = 0; var13 < var5.getPalmLength(); var13++) {
               for (int var15 = 0; var15 < var5.getThumbLength(); var15++) {
                  BlockWorldState var9 = var6.translateOffset(var13, var15, 0);
                  var1.setBlockState(var9.getPos(), Blocks.air.getDefaultState(), 2);
               }
            }

            BlockPos var14 = var6.translateOffset(1, 0, 0).getPos();
            EntityWither var16 = new EntityWither(var1);
            BlockPos var17 = var6.translateOffset(1, 2, 0).getPos();
            var16.setLocationAndAngles(
               var17.getX() + 0.5, var17.getY() + 0.55, var17.getZ() + 0.5, var6.e().getAxis() == EnumFacing$Axis.X ? 0.0F : 90.0F, 0.0F
            );
            var16.renderYawOffset = var6.e().getAxis() == EnumFacing$Axis.X ? 0.0F : 90.0F;
            var16.zAlt();

            for (EntityPlayer var11 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(var1.getEntitiesWithinAABB(EntityPlayer.class, var16.getEntityBoundingBox().p(50.0, 50.0, 50.0)))) {
               var11.triggerAchievement(AchievementList.spawnWither);
            }

            var1.spawnEntityInWorld(var16);

            for (int var18 = 0; var18 < 120; var18++) {
               var1.spawnParticle(
                  EnumParticleTypes.SNOWBALL,
                  var14.getX() + var1.rand.nextDouble(),
                  var14.getY() - 2 + var1.rand.nextDouble() * 3.9,
                  var14.getZ() + var1.rand.nextDouble(),
                  0.0,
                  0.0,
                  0.0,
                  new int[0]
               );
            }

            for (int var19 = 0; var19 < var5.getPalmLength(); var19++) {
               for (int var20 = 0; var20 < var5.getThumbLength(); var20++) {
                  BlockWorldState var12 = var6.translateOffset(var19, var20, 0);
                  var1.notifyNeighborsRespectDebug(var12.getPos(), Blocks.air);
               }
            }
         }
      }
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.a(var1 & 7)).withProperty(NODROP, (var1 & 8) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((EnumFacing)var1.getValue(FACING)).getIndex();
      if ((Boolean)var1.getValue(NODROP)) {
         var2 |= 8;
      }

      return var2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, NODROP});
   }

   public BlockPattern getWitherBasePattern() {
      if (this.witherBasePattern == null) {
         this.witherBasePattern = FactoryBlockPattern.start()
            .aisle(new String[]{"   ", "###", "~#~"})
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.soul_sand)))
            .where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air)))
            .build();
      }

      return this.witherBasePattern;
   }

   public BlockPattern getWitherPattern() {
      if (this.witherPattern == null) {
         this.witherPattern = FactoryBlockPattern.start()
            .aisle(new String[]{"^^^", "###", "~#~"})
            .where('#', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.soul_sand)))
            .where('^', IS_WITHER_SKELETON)
            .where('~', BlockWorldState.hasState(BlockStateHelper.forBlock(Blocks.air)))
            .build();
      }

      return this.witherPattern;
   }
}
