package net.minecraft.block;

import client.event.BlockBoundsEvent;
import client.event.EventBus;
import client.module.Module;
import client.util.Setting;
import com.google.common.collect.UnmodifiableIterator;
import exhibition.Client;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.render.Xray;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ObjectIntIdentityMap;
import net.minecraft.util.RegistryNamespacedDefaultedByKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class Block {
   public static final ResourceLocation AIR_ID = new ResourceLocation("air");
   public static final RegistryNamespacedDefaultedByKey blockRegistry;
   public static final ObjectIntIdentityMap BLOCK_STATE_IDS;
   public CreativeTabs displayOnCreativeTab;
   public static final Block$SoundType soundTypeStone;
   public static final Block$SoundType soundTypeWood;
   public static final Block$SoundType n;
   public static final Block$SoundType C;
   public static final Block$SoundType u;
   public static final Block$SoundType G;
   public static final Block$SoundType g;
   public static final Block$SoundType q;
   public static final Block$SoundType s;
   public static final Block$SoundType W;
   public static final Block$SoundType t;
   public static final Block$SoundType z;
   public static final Block$SoundType l;
   public boolean c;
   public int lightOpacity;
   public boolean translucent;
   public int lightValue;
   public boolean useNeighborBrightness;
   public float blockHardness;
   public float blockResistance;
   public boolean enableStats;
   public boolean needsRandomTick;
   public boolean o;
   public double minX;
   public double minY;
   public double minZ;
   public double maxX;
   public double maxY;
   public double maxZ;
   public Block$SoundType stepSound;
   public float blockParticleGravity;
   public final Material blockMaterial;
   public final MapColor blockMapColor;
   public float slipperiness;
   public final BlockState blockState;
   public IBlockState defaultBlockState;
   public String unlocalizedName;
   public float j;
   public static final AxisAlignedBB y;

   public static int getIdFromBlock(Block var0) {
      return blockRegistry.getIDForObject(var0);
   }

   public static int getStateId(IBlockState var0) {
      Block var1 = var0.getBlock();
      return getIdFromBlock(var1) + (var1.getMetaFromState(var0) << 12);
   }

   public static Block getBlockById(int var0) {
      return (Block)blockRegistry.getObjectById(var0);
   }

   public static IBlockState getStateById(int var0) {
      int var1 = var0 & 4095;
      int var2 = var0 >> 12 & 15;
      return getBlockById(var1).getStateFromMeta(var2);
   }

   public static Block getBlockFromItem(Item var0) {
      return var0 instanceof ItemBlock ? ((ItemBlock)var0).getBlock() : null;
   }

   public static Block getBlockFromName(String var0) {
      ResourceLocation var1 = new ResourceLocation(var0);
      if (blockRegistry.containsKey(var1)) {
         return (Block)blockRegistry.getObject(var1);
      } else {
         try {
            return (Block)blockRegistry.getObjectById(Integer.parseInt(var0));
         } catch (NumberFormatException var3) {
            return null;
         }
      }
   }

   public boolean a() {
      return this.c;
   }

   public int getLightOpacity() {
      return this.lightOpacity;
   }

   public boolean isTranslucent() {
      return this.translucent;
   }

   public int getLightValue() {
      return this.lightValue;
   }

   public boolean getUseNeighborBrightness() {
      return this.useNeighborBrightness;
   }

   public Material getMaterial() {
      return this.blockMaterial;
   }

   public MapColor getMapColor(IBlockState var1) {
      return this.blockMapColor;
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState();
   }

   public int getMetaFromState(IBlockState var1) {
      if (var1 != null && !var1.getPropertyNames().isEmpty()) {
         throw new IllegalArgumentException("Don't know how to convert " + String.valueOf(var1) + " back into data...");
      } else {
         return 0;
      }
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return var1;
   }

   public Block(Material var1, MapColor var2) {
      this.j = 1.0F;
      this.enableStats = true;
      this.stepSound = soundTypeStone;
      this.blockParticleGravity = 1.0F;
      this.slipperiness = 0.6F;
      this.blockMaterial = var1;
      this.blockMapColor = var2;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      this.c = this.isOpaqueCube();
      this.lightOpacity = this.isOpaqueCube() ? 255 : 0;
      this.translucent = !var1.blocksLight();
      this.blockState = this.createBlockState();
      this.setDefaultState(this.blockState.getBaseState());
   }

   public float Y() {
      return this.j;
   }

   public Block(Material var1) {
      this(var1, var1.getMaterialMapColor());
   }

   public Block setStepSound(Block$SoundType var1) {
      this.stepSound = var1;
      return this;
   }

   public Block setLightOpacity(int var1) {
      this.lightOpacity = var1;
      return this;
   }

   public Block setLightLevel(float var1) {
      this.lightValue = (int)(15.0F * var1);
      return this;
   }

   public Block setResistance(float var1) {
      this.blockResistance = var1 * 3.0F;
      return this;
   }

   public boolean h() {
      return this.blockMaterial.blocksMovement() && this.isFullCube();
   }

   public boolean isNormalCube() {
      return this.blockMaterial.isOpaque() && this.isFullCube() && !this.canProvidePower();
   }

   public boolean isVisuallyOpaque() {
      return this.blockMaterial.blocksMovement() && this.isFullCube();
   }

   public boolean isFullCube() {
      return true;
   }

   public boolean isPassable(IBlockAccess var1, BlockPos var2) {
      return !this.blockMaterial.blocksMovement();
   }

   public int getRenderType() {
      return 3;
   }

   public boolean isReplaceable(World var1, BlockPos var2) {
      return false;
   }

   public Block setHardness(float var1) {
      this.blockHardness = var1;
      if (this.blockResistance < var1 * 5.0F) {
         this.blockResistance = var1 * 5.0F;
      }

      return this;
   }

   public Block setBlockUnbreakable() {
      this.setHardness(-1.0F);
      return this;
   }

   public float getBlockHardness(World var1, BlockPos var2) {
      return this.blockHardness;
   }

   public Block setTickRandomly(boolean var1) {
      this.needsRandomTick = var1;
      return this;
   }

   public boolean getTickRandomly() {
      return this.needsRandomTick;
   }

   public boolean F() {
      return this.o;
   }

   public final void setBlockBounds(float var1, float var2, float var3, float var4, float var5, float var6) {
      this.minX = (double)var1;
      this.minY = (double)var2;
      this.minZ = (double)var3;
      this.maxX = (double)var4;
      this.maxY = (double)var5;
      this.maxZ = (double)var6;
   }

   public final void R(AxisAlignedBB var1) {
      this.minX = var1.minX;
      this.minY = var1.minY;
      this.minZ = var1.minZ;
      this.maxX = var1.maxX;
      this.maxY = var1.maxY;
      this.maxZ = var1.maxZ;
   }

   public int getMixedBrightnessForBlock(IBlockAccess var1, BlockPos var2) {
      Block var3 = var1.getBlockState(var2).getBlock();
      int var4 = var1.getCombinedLight(var2, var3.getLightValue());
      if (var4 == 0 && var3 instanceof BlockSlab) {
         var2 = var2.down();
         var3 = var1.getBlockState(var2).getBlock();
         return var1.getCombinedLight(var2, var3.getLightValue());
      } else {
         return var4;
      }
   }

   public boolean shouldSideBeRendered(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      Xray var5 = (Xray)Client.getModuleManager().getObjectForClass(Xray.class);
      if (var5.isEnabled() && !(Boolean)((Setting)var5.getSettingMap().get("CAVE")).getValue() && var5.matches(getIdFromBlock(this))) {
         return true;
      } else {
         Module var6 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
         if (var6 != null && var6.isEnabled()) {
            Aimbot var7 = (Aimbot)var6;
            if (var7.isAutoWallEnabled() && var7.isShowWallsEnabled()) {
               Block[] var8 = new Block[]{Blocks.wooden_slab, Blocks.acacia_stairs, Blocks.oak_stairs, Blocks.planks, Blocks.double_wooden_slab, Blocks.birch_stairs, Blocks.dark_oak_stairs, Blocks.spruce_stairs, Blocks.jungle_stairs, Blocks.log, Blocks.log2};
               boolean var9 = false;

               for(Block var13 : var8) {
                  if (var1.getBlockState(var2).getBlock() == var13) {
                     var9 = true;
                     break;
                  }
               }

               if (!var9) {
                  for(Block var17 : var8) {
                     if (var1.getBlockState(var2.add(0, 1, 0)).getBlock() == var17) {
                        return true;
                     }

                     if (var1.getBlockState(var2.add(0, -1, 0)).getBlock() == var17) {
                        return true;
                     }

                     if (var1.getBlockState(var2.add(1, 0, 0)).getBlock() == var17) {
                        return true;
                     }

                     if (var1.getBlockState(var2.add(-1, 0, 0)).getBlock() == var17) {
                        return true;
                     }

                     if (var1.getBlockState(var2.add(0, 0, 1)).getBlock() == var17) {
                        return true;
                     }

                     if (var1.getBlockState(var2.add(0, 0, -1)).getBlock() == var17) {
                        return true;
                     }
                  }
               }
            }
         }

         return var3 == EnumFacing.DOWN && this.minY > (double)0.0F || var3 == EnumFacing.UP && this.maxY < (double)1.0F || var3 == EnumFacing.NORTH && this.minZ > (double)0.0F || var3 == EnumFacing.SOUTH && this.maxZ < (double)1.0F || var3 == EnumFacing.WEST && this.minX > (double)0.0F || var3 == EnumFacing.EAST && this.maxX < (double)1.0F || !var1.getBlockState(var2).getBlock().isOpaqueCube();
      }
   }

   public boolean isBlockSolid(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      return var1.getBlockState(var2).getBlock().getMaterial().isSolid();
   }

   public AxisAlignedBB getSelectedBoundingBox(World var1, BlockPos var2) {
      return new AxisAlignedBB((double)var2.getX() + this.minX, (double)var2.getY() + this.minY, (double)var2.getZ() + this.minZ, (double)var2.getX() + this.maxX, (double)var2.getY() + this.maxY, (double)var2.getZ() + this.maxZ);
   }

   public void addCollisionBoxesToList(World var1, BlockPos var2, IBlockState var3, AxisAlignedBB var4, List var5, Entity var6) {
      AxisAlignedBB var7 = this.getCollisionBoundingBox(var1, var2, var3);
      BlockBoundsEvent var8 = (BlockBoundsEvent)EventBus.getEventForClass(BlockBoundsEvent.class);
      var8.fire(this, var2, var7);
      if (var6 == Minecraft.getMinecraft().thePlayer) {
         var7 = var8.getBoundingBox();
      }

      if (var7 != null && var4.intersectsWith(var7)) {
         var5.add(var7);
      }

   }

   public static void G(BlockPos var0, AxisAlignedBB var1, List var2, AxisAlignedBB var3) {
      if (var3 != y) {
         AxisAlignedBB var4 = var3.B(var0);
         if (var1.intersectsWith(var4)) {
            var2.add(var4);
         }
      }

   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return new AxisAlignedBB((double)var2.getX() + this.minX, (double)var2.getY() + this.minY, (double)var2.getZ() + this.minZ, (double)var2.getX() + this.maxX, (double)var2.getY() + this.maxY, (double)var2.getZ() + this.maxZ);
   }

   public boolean isOpaqueCube() {
      return true;
   }

   public boolean canCollideCheck(IBlockState var1, boolean var2) {
      return this.isCollidable();
   }

   public boolean isCollidable() {
      return true;
   }

   public void randomTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      this.updateTick(var1, var2, var3, var4);
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
   }

   public void onBlockDestroyedByPlayer(World var1, BlockPos var2, IBlockState var3) {
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
   }

   public int tickRate(World var1) {
      return 10;
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
   }

   public int quantityDropped(Random var1) {
      return 1;
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(this);
   }

   public float G(EntityPlayer var1, World var2, BlockPos var3) {
      float var4 = this.getBlockHardness(var2, var3);
      return var4 < 0.0F ? 0.0F : (!var1.canHarvestBlock(this) ? var1.getToolDigEfficiency(this) / var4 / 100.0F : var1.getToolDigEfficiency(this) / var4 / 30.0F);
   }

   public final void dropBlockAsItem(World var1, BlockPos var2, IBlockState var3, int var4) {
      this.dropBlockAsItemWithChance(var1, var2, var3, 1.0F, var4);
   }

   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
      if (!var1.isRemote) {
         int var7 = this.quantityDroppedWithBonus(var5, var1.rand);

         for(int var8 = 0; var8 < var7; ++var8) {
            if (var1.rand.nextFloat() <= var4) {
               Item var9 = this.getItemDropped(var3, var1.rand, var5);
               if (var9 != null) {
                  spawnAsEntity(var1, var2, new ItemStack(var9, 1, this.damageDropped(var3)));
               }
            }
         }
      }

   }

   public static void spawnAsEntity(World var0, BlockPos var1, ItemStack var2) {
      if (!var0.isRemote && var0.getGameRules().getBoolean("doTileDrops")) {
         float var3 = 0.5F;
         double var4 = (double)(var0.rand.nextFloat() * var3) + (double)(1.0F - var3) * (double)0.5F;
         double var6 = (double)(var0.rand.nextFloat() * var3) + (double)(1.0F - var3) * (double)0.5F;
         double var8 = (double)(var0.rand.nextFloat() * var3) + (double)(1.0F - var3) * (double)0.5F;
         EntityItem var10 = new EntityItem(var0, (double)var1.getX() + var4, (double)var1.getY() + var6, (double)var1.getZ() + var8, var2);
         var10.setDefaultPickupDelay();
         var0.spawnEntityInWorld(var10);
      }

   }

   public void dropXpOnBlockBreak(World var1, BlockPos var2, int var3) {
      if (!var1.isRemote) {
         while(var3 > 0) {
            int var5 = EntityXPOrb.getXPSplit(var3);
            var3 -= var5;
            var1.spawnEntityInWorld(new EntityXPOrb(var1, (double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)0.5F, (double)var2.getZ() + (double)0.5F, var5));
         }
      }

   }

   public int damageDropped(IBlockState var1) {
      return 0;
   }

   public float getExplosionResistance(Entity var1) {
      return this.blockResistance / 5.0F;
   }

   public MovingObjectPosition collisionRayTrace(World var1, BlockPos var2, Vec3 var3, Vec3 var4) {
      this.setBlockBoundsBasedOnState(var1, var2);
      var3 = var3.addVector((double)(-var2.getX()), (double)(-var2.getY()), (double)(-var2.getZ()));
      var4 = var4.addVector((double)(-var2.getX()), (double)(-var2.getY()), (double)(-var2.getZ()));
      Vec3 var5 = var3.j(var4, this.minX);
      Vec3 var6 = var3.j(var4, this.maxX);
      Vec3 var7 = var3.u(var4, this.minY);
      Vec3 var8 = var3.u(var4, this.maxY);
      Vec3 var9 = var3.i(var4, this.minZ);
      Vec3 var10 = var3.i(var4, this.maxZ);
      if (!this.q(var5)) {
         var5 = null;
      }

      if (!this.q(var6)) {
         var6 = null;
      }

      if (!this.S(var7)) {
         var7 = null;
      }

      if (!this.S(var8)) {
         var8 = null;
      }

      if (!this.y(var9)) {
         var9 = null;
      }

      if (!this.y(var10)) {
         var10 = null;
      }

      Vec3 var11 = null;
      if (var5 != null && (var11 == null || var3.b(var5) < var3.b(var11))) {
         var11 = var5;
      }

      if (var6 != null && (var11 == null || var3.b(var6) < var3.b(var11))) {
         var11 = var6;
      }

      if (var7 != null && (var11 == null || var3.b(var7) < var3.b(var11))) {
         var11 = var7;
      }

      if (var8 != null && (var11 == null || var3.b(var8) < var3.b(var11))) {
         var11 = var8;
      }

      if (var9 != null && (var11 == null || var3.b(var9) < var3.b(var11))) {
         var11 = var9;
      }

      if (var10 != null && (var11 == null || var3.b(var10) < var3.b(var11))) {
         var11 = var10;
      }

      if (var11 == null) {
         return null;
      } else {
         EnumFacing var12 = null;
         if (var11 == var5) {
            var12 = EnumFacing.WEST;
         }

         if (var11 == var6) {
            var12 = EnumFacing.EAST;
         }

         if (var11 == var7) {
            var12 = EnumFacing.DOWN;
         }

         if (var11 == var8) {
            var12 = EnumFacing.UP;
         }

         if (var11 == var9) {
            var12 = EnumFacing.NORTH;
         }

         if (var11 == var10) {
            var12 = EnumFacing.SOUTH;
         }

         return new MovingObjectPosition(var11.addVector((double)var2.getX(), (double)var2.getY(), (double)var2.getZ()), var12, var2);
      }
   }

   public boolean q(Vec3 var1) {
      return var1 == null ? false : var1.yCoord >= this.minY && var1.yCoord <= this.maxY && var1.zCoord >= this.minZ && var1.zCoord <= this.maxZ;
   }

   public boolean S(Vec3 var1) {
      return var1 == null ? false : var1.xCoord >= this.minX && var1.xCoord <= this.maxX && var1.zCoord >= this.minZ && var1.zCoord <= this.maxZ;
   }

   public boolean y(Vec3 var1) {
      return var1 == null ? false : var1.xCoord >= this.minX && var1.xCoord <= this.maxX && var1.yCoord >= this.minY && var1.yCoord <= this.maxY;
   }

   public void onBlockDestroyedByExplosion(World var1, BlockPos var2, Explosion var3) {
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.SOLID;
   }

   public boolean canReplace(World var1, BlockPos var2, EnumFacing var3, ItemStack var4) {
      return this.canPlaceBlockOnSide(var1, var2, var3);
   }

   public boolean canPlaceBlockOnSide(World var1, BlockPos var2, EnumFacing var3) {
      return this.canPlaceBlockAt(var1, var2);
   }

   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return var1.getBlockState(var2).getBlock().blockMaterial.L();
   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      return false;
   }

   public void onEntityCollidedWithBlock(World var1, BlockPos var2, Entity var3) {
   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getStateFromMeta(var7);
   }

   public void onBlockClicked(World var1, BlockPos var2, EntityPlayer var3) {
   }

   public Vec3 modifyAcceleration(World var1, BlockPos var2, Entity var3, Vec3 var4) {
      return var4;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
   }

   public final double getBlockBoundsMinX() {
      return this.minX;
   }

   public final double getBlockBoundsMaxX() {
      return this.maxX;
   }

   public final double getBlockBoundsMinY() {
      return this.minY;
   }

   public final double getBlockBoundsMaxY() {
      return this.maxY;
   }

   public final double getBlockBoundsMinZ() {
      return this.minZ;
   }

   public final double getBlockBoundsMaxZ() {
      return this.maxZ;
   }

   public int getBlockColor() {
      return 16777215;
   }

   public int getRenderColor(IBlockState var1) {
      return 16777215;
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return 16777215;
   }

   public final int colorMultiplier(IBlockAccess var1, BlockPos var2) {
      return this.colorMultiplier(var1, var2, 0);
   }

   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return 0;
   }

   public boolean canProvidePower() {
      return false;
   }

   public void onEntityCollidedWithBlock(World var1, BlockPos var2, IBlockState var3, Entity var4) {
   }

   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return 0;
   }

   public void setBlockBoundsForItemRender() {
   }

   public void harvestBlock(World var1, EntityPlayer var2, BlockPos var3, IBlockState var4, TileEntity var5) {
      var2.triggerAchievement(StatList.mineBlockStatArray[getIdFromBlock(this)]);
      var2.addExhaustion(0.025F);
      if (this.canSilkHarvest() && EnchantmentHelper.getSilkTouchModifier(var2)) {
         ItemStack var8 = this.createStackedBlock(var4);
         if (var8 != null) {
            spawnAsEntity(var1, var3, var8);
         }
      } else {
         int var7 = EnchantmentHelper.P(var2);
         this.dropBlockAsItem(var1, var3, var4, var7);
      }

   }

   public boolean canSilkHarvest() {
      return this.isFullCube() && !this.o;
   }

   public ItemStack createStackedBlock(IBlockState var1) {
      int var2 = 0;
      Item var3 = Item.getItemFromBlock(this);
      if (var3 != null && var3.getHasSubtypes()) {
         var2 = this.getMetaFromState(var1);
      }

      return new ItemStack(var3, 1, var2);
   }

   public int quantityDroppedWithBonus(int var1, Random var2) {
      return this.quantityDropped(var2);
   }

   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
   }

   public boolean canSpawnInBlock() {
      return !this.blockMaterial.isSolid() && !this.blockMaterial.isLiquid();
   }

   public Block setUnlocalizedName(String var1) {
      this.unlocalizedName = var1;
      return this;
   }

   public String getLocalizedName() {
      String var10000 = this.getUnlocalizedName();
      return StatCollector.translateToLocal(var10000 + ".name");
   }

   public String getUnlocalizedName() {
      return "tile." + this.unlocalizedName;
   }

   public boolean onBlockEventReceived(World var1, BlockPos var2, IBlockState var3, int var4, int var5) {
      return false;
   }

   public boolean getEnableStats() {
      return this.enableStats;
   }

   public Block disableStats() {
      this.enableStats = false;
      return this;
   }

   public int getMobilityFlag() {
      return this.blockMaterial.getMaterialMobility();
   }

   public float getAmbientOcclusionLightValue() {
      if (Client.getModuleManager().isClass(Xray.class)) {
         return 1.0F;
      } else {
         return this.h() ? 0.2F : 1.0F;
      }
   }

   public void onFallenUpon(World var1, BlockPos var2, Entity var3, float var4) {
      var3.fall(var4, 1.0F);
   }

   public void onLanded(World var1, Entity var2) {
      var2.motionY = (double)0.0F;
   }

   public Item getItem(World var1, BlockPos var2) {
      return Item.getItemFromBlock(this);
   }

   public int getDamageValue(World var1, BlockPos var2) {
      return this.damageDropped(var1.getBlockState(var2));
   }

   public void getSubBlocks(Item var1, CreativeTabs var2, List var3) {
      var3.add(new ItemStack(var1, 1, 0));
   }

   public CreativeTabs getCreativeTabToDisplayOn() {
      return this.displayOnCreativeTab;
   }

   public Block setCreativeTab(CreativeTabs var1) {
      this.displayOnCreativeTab = var1;
      return this;
   }

   public void onBlockHarvested(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4) {
   }

   public void fillWithRain(World var1, BlockPos var2) {
   }

   public boolean isFlowerPot() {
      return false;
   }

   public boolean m() {
      return true;
   }

   public boolean canDropFromExplosion(Explosion var1) {
      return true;
   }

   public boolean isAssociatedBlock(Block var1) {
      return this == var1;
   }

   public static boolean isEqualTo(Block var0, Block var1) {
      return var0 != null && var1 != null ? (var0 == var1 ? true : var0.isAssociatedBlock(var1)) : false;
   }

   public boolean hasComparatorInputOverride() {
      return false;
   }

   public int getComparatorInputOverride(World var1, BlockPos var2) {
      return 0;
   }

   public IBlockState getStateForEntityRender(IBlockState var1) {
      return var1;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[0]);
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public final void setDefaultState(IBlockState var1) {
      this.defaultBlockState = var1;
   }

   public final IBlockState getDefaultState() {
      return this.defaultBlockState;
   }

   public Block$EnumOffsetType getOffsetType() {
      return Block$EnumOffsetType.NONE;
   }

   public String toString() {
      return "Block{" + String.valueOf(blockRegistry.getNameForObject(this)) + "}";
   }

   public static void registerBlocks() {
      registerBlock(0, (ResourceLocation)AIR_ID, (new BlockAir()).setUnlocalizedName("air"));
      registerBlock(1, (String)"stone", (new BlockStone()).setHardness(1.5F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stone"));
      registerBlock(2, (String)"grass", (new BlockGrass()).setHardness(0.6F).setStepSound(C).setUnlocalizedName("grass"));
      registerBlock(3, (String)"dirt", (new BlockDirt()).setHardness(0.5F).setStepSound(n).setUnlocalizedName("dirt"));
      Block var1 = (new Block(Material.rock)).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stonebrick").setCreativeTab(CreativeTabs.tabBlock);
      registerBlock(4, (String)"cobblestone", var1);
      Block var2 = (new BlockPlanks()).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("wood");
      registerBlock(5, (String)"planks", var2);
      registerBlock(6, (String)"sapling", (new BlockSapling()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("sapling"));
      registerBlock(7, (String)"bedrock", (new Block(Material.rock)).setBlockUnbreakable().setResistance(6000000.0F).setStepSound(u).setUnlocalizedName("bedrock").disableStats().setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(8, (String)"flowing_water", (new BlockDynamicLiquid(Material.water)).setHardness(100.0F).setLightOpacity(3).setUnlocalizedName("water").disableStats());
      registerBlock(9, (String)"water", (new BlockStaticLiquid(Material.water)).setHardness(100.0F).setLightOpacity(3).setUnlocalizedName("water").disableStats());
      registerBlock(10, (String)"flowing_lava", (new BlockDynamicLiquid(Material.lava)).setHardness(100.0F).setLightLevel(1.0F).setUnlocalizedName("lava").disableStats());
      registerBlock(11, (String)"lava", (new BlockStaticLiquid(Material.lava)).setHardness(100.0F).setLightLevel(1.0F).setUnlocalizedName("lava").disableStats());
      registerBlock(12, (String)"sand", (new BlockSand()).setHardness(0.5F).setStepSound(s).setUnlocalizedName("sand"));
      registerBlock(13, (String)"gravel", (new BlockGravel()).setHardness(0.6F).setStepSound(n).setUnlocalizedName("gravel"));
      registerBlock(14, (String)"gold_ore", (new BlockOre()).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreGold"));
      registerBlock(15, (String)"iron_ore", (new BlockOre()).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreIron"));
      registerBlock(16, (String)"coal_ore", (new BlockOre()).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreCoal"));
      registerBlock(17, (String)"log", (new BlockOldLog()).setUnlocalizedName("log"));
      registerBlock(18, (String)"leaves", (new BlockOldLeaf()).setUnlocalizedName("leaves"));
      registerBlock(19, (String)"sponge", (new BlockSponge()).setHardness(0.6F).setStepSound(C).setUnlocalizedName("sponge"));
      registerBlock(20, (String)"glass", (new BlockGlass(Material.glass, false)).setHardness(0.3F).setStepSound(g).setUnlocalizedName("glass"));
      registerBlock(21, (String)"lapis_ore", (new BlockOre()).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreLapis"));
      registerBlock(22, (String)"lapis_block", (new Block(Material.iron, MapColor.r)).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("blockLapis").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(23, (String)"dispenser", (new BlockDispenser()).setHardness(3.5F).setStepSound(u).setUnlocalizedName("dispenser"));
      Block var3 = (new BlockSandStone()).setStepSound(u).setHardness(0.8F).setUnlocalizedName("sandStone");
      registerBlock(24, (String)"sandstone", var3);
      registerBlock(25, (String)"noteblock", (new BlockNote()).setHardness(0.8F).setUnlocalizedName("musicBlock"));
      registerBlock(26, (String)"bed", (new BlockBed()).setStepSound(soundTypeWood).setHardness(0.2F).setUnlocalizedName("bed").disableStats());
      registerBlock(27, (String)"golden_rail", (new BlockRailPowered()).setHardness(0.7F).setStepSound(G).setUnlocalizedName("goldenRail"));
      registerBlock(28, (String)"detector_rail", (new BlockRailDetector()).setHardness(0.7F).setStepSound(G).setUnlocalizedName("detectorRail"));
      registerBlock(29, (String)"sticky_piston", (new BlockPistonBase(true)).setUnlocalizedName("pistonStickyBase"));
      registerBlock(30, (String)"web", (new BlockWeb()).setLightOpacity(1).setHardness(4.0F).setUnlocalizedName("web"));
      registerBlock(31, (String)"tallgrass", (new BlockTallGrass()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("tallgrass"));
      registerBlock(32, (String)"deadbush", (new BlockDeadBush()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("deadbush"));
      registerBlock(33, (String)"piston", (new BlockPistonBase(false)).setUnlocalizedName("pistonBase"));
      registerBlock(34, (String)"piston_head", (new BlockPistonExtension()).setUnlocalizedName("pistonBase"));
      registerBlock(35, (String)"wool", (new BlockColored(Material.cloth)).setHardness(0.8F).setStepSound(q).setUnlocalizedName("cloth"));
      registerBlock(36, (String)"piston_extension", new BlockPistonMoving());
      registerBlock(37, (String)"yellow_flower", (new BlockYellowFlower()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("flower1"));
      registerBlock(38, (String)"red_flower", (new BlockRedFlower()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("flower2"));
      Block var4 = (new BlockMushroom()).setHardness(0.0F).setStepSound(C).setLightLevel(0.125F).setUnlocalizedName("mushroom");
      registerBlock(39, (String)"brown_mushroom", var4);
      Block var5 = (new BlockMushroom()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("mushroom");
      registerBlock(40, (String)"red_mushroom", var5);
      registerBlock(41, (String)"gold_block", (new Block(Material.iron, MapColor.u)).setHardness(3.0F).setResistance(10.0F).setStepSound(G).setUnlocalizedName("blockGold").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(42, (String)"iron_block", (new Block(Material.iron, MapColor.G)).setHardness(5.0F).setResistance(10.0F).setStepSound(G).setUnlocalizedName("blockIron").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(43, (String)"double_stone_slab", (new BlockDoubleStoneSlab()).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stoneSlab"));
      registerBlock(44, (String)"stone_slab", (new BlockHalfStoneSlab()).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stoneSlab"));
      Block var6 = (new Block(Material.rock, MapColor.redColor)).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("brick").setCreativeTab(CreativeTabs.tabBlock);
      registerBlock(45, (String)"brick_block", var6);
      registerBlock(46, (String)"tnt", (new BlockTNT()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("tnt"));
      registerBlock(47, (String)"bookshelf", (new BlockBookshelf()).setHardness(1.5F).setStepSound(soundTypeWood).setUnlocalizedName("bookshelf"));
      registerBlock(48, (String)"mossy_cobblestone", (new Block(Material.rock)).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stoneMoss").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(49, (String)"obsidian", (new BlockObsidian()).setHardness(50.0F).setResistance(2000.0F).setStepSound(u).setUnlocalizedName("obsidian"));
      registerBlock(50, (String)"torch", (new BlockTorch()).setHardness(0.0F).setLightLevel(0.9375F).setStepSound(soundTypeWood).setUnlocalizedName("torch"));
      registerBlock(51, (String)"fire", (new BlockFire()).setHardness(0.0F).setLightLevel(1.0F).setStepSound(q).setUnlocalizedName("fire").disableStats());
      registerBlock(52, (String)"mob_spawner", (new BlockMobSpawner()).setHardness(5.0F).setStepSound(G).setUnlocalizedName("mobSpawner").disableStats());
      registerBlock(53, (String)"oak_stairs", (new BlockStairs(var2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks$EnumType.OAK))).setUnlocalizedName("stairsWood"));
      registerBlock(54, (String)"chest", (new BlockChest(0)).setHardness(2.5F).setStepSound(soundTypeWood).setUnlocalizedName("chest"));
      registerBlock(55, (String)"redstone_wire", (new BlockRedstoneWire()).setHardness(0.0F).setStepSound(soundTypeStone).setUnlocalizedName("redstoneDust").disableStats());
      registerBlock(56, (String)"diamond_ore", (new BlockOre()).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreDiamond"));
      registerBlock(57, (String)"diamond_block", (new Block(Material.iron, MapColor.diamondColor)).setHardness(5.0F).setResistance(10.0F).setStepSound(G).setUnlocalizedName("blockDiamond").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(58, (String)"crafting_table", (new BlockWorkbench()).setHardness(2.5F).setStepSound(soundTypeWood).setUnlocalizedName("workbench"));
      registerBlock(59, (String)"wheat", (new BlockCrops()).setUnlocalizedName("crops"));
      Block var7 = (new BlockFarmland()).setHardness(0.6F).setStepSound(n).setUnlocalizedName("farmland");
      registerBlock(60, (String)"farmland", var7);
      registerBlock(61, (String)"furnace", (new BlockFurnace(false)).setHardness(3.5F).setStepSound(u).setUnlocalizedName("furnace").setCreativeTab(CreativeTabs.tabDecorations));
      registerBlock(62, (String)"lit_furnace", (new BlockFurnace(true)).setHardness(3.5F).setStepSound(u).setLightLevel(0.875F).setUnlocalizedName("furnace"));
      registerBlock(63, (String)"standing_sign", (new BlockStandingSign()).setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("sign").disableStats());
      registerBlock(64, (String)"wooden_door", (new BlockDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorOak").disableStats());
      registerBlock(65, (String)"ladder", (new BlockLadder()).setHardness(0.4F).setStepSound(t).setUnlocalizedName("ladder"));
      registerBlock(66, (String)"rail", (new BlockRail()).setHardness(0.7F).setStepSound(G).setUnlocalizedName("rail"));
      registerBlock(67, (String)"stone_stairs", (new BlockStairs(var1.getDefaultState())).setUnlocalizedName("stairsStone"));
      registerBlock(68, (String)"wall_sign", (new BlockWallSign()).setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("sign").disableStats());
      registerBlock(69, (String)"lever", (new BlockLever()).setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("lever"));
      registerBlock(70, (String)"stone_pressure_plate", (new BlockPressurePlate(Material.rock, BlockPressurePlate$Sensitivity.MOBS)).setHardness(0.5F).setStepSound(u).setUnlocalizedName("pressurePlateStone"));
      registerBlock(71, (String)"iron_door", (new BlockDoor(Material.iron)).setHardness(5.0F).setStepSound(G).setUnlocalizedName("doorIron").disableStats());
      registerBlock(72, (String)"wooden_pressure_plate", (new BlockPressurePlate(Material.wood, BlockPressurePlate$Sensitivity.EVERYTHING)).setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("pressurePlateWood"));
      registerBlock(73, (String)"redstone_ore", (new BlockRedstoneOre(false)).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreRedstone").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(74, (String)"lit_redstone_ore", (new BlockRedstoneOre(true)).setLightLevel(0.625F).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreRedstone"));
      registerBlock(75, (String)"unlit_redstone_torch", (new BlockRedstoneTorch(false)).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("notGate"));
      registerBlock(76, (String)"redstone_torch", (new BlockRedstoneTorch(true)).setHardness(0.0F).setLightLevel(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("notGate").setCreativeTab(CreativeTabs.tabRedstone));
      registerBlock(77, (String)"stone_button", (new BlockButtonStone()).setHardness(0.5F).setStepSound(u).setUnlocalizedName("button"));
      registerBlock(78, (String)"snow_layer", (new BlockSnow()).setHardness(0.1F).setStepSound(W).setUnlocalizedName("snow").setLightOpacity(0));
      registerBlock(79, (String)"ice", (new BlockIce()).setHardness(0.5F).setLightOpacity(3).setStepSound(g).setUnlocalizedName("ice"));
      registerBlock(80, (String)"snow", (new BlockSnowBlock()).setHardness(0.2F).setStepSound(W).setUnlocalizedName("snow"));
      registerBlock(81, (String)"cactus", (new BlockCactus()).setHardness(0.4F).setStepSound(q).setUnlocalizedName("cactus"));
      registerBlock(82, (String)"clay", (new BlockClay()).setHardness(0.6F).setStepSound(n).setUnlocalizedName("clay"));
      registerBlock(83, (String)"reeds", (new BlockReed()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("reeds").disableStats());
      registerBlock(84, (String)"jukebox", (new BlockJukebox()).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("jukebox"));
      registerBlock(85, (String)"fence", (new BlockFence(Material.wood, BlockPlanks$EnumType.OAK.getMapColor())).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("fence"));
      Block var8 = (new BlockPumpkin()).setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("pumpkin");
      registerBlock(86, (String)"pumpkin", var8);
      registerBlock(87, (String)"netherrack", (new BlockNetherrack()).setHardness(0.4F).setStepSound(u).setUnlocalizedName("hellrock"));
      registerBlock(88, (String)"soul_sand", (new BlockSoulSand()).setHardness(0.5F).setStepSound(s).setUnlocalizedName("hellsand"));
      registerBlock(89, (String)"glowstone", (new BlockGlowstone(Material.glass)).setHardness(0.3F).setStepSound(g).setLightLevel(1.0F).setUnlocalizedName("lightgem"));
      registerBlock(90, (String)"portal", (new BlockPortal()).setHardness(-1.0F).setStepSound(g).setLightLevel(0.75F).setUnlocalizedName("portal"));
      registerBlock(91, (String)"lit_pumpkin", (new BlockPumpkin()).setHardness(1.0F).setStepSound(soundTypeWood).setLightLevel(1.0F).setUnlocalizedName("litpumpkin"));
      registerBlock(92, (String)"cake", (new BlockCake()).setHardness(0.5F).setStepSound(q).setUnlocalizedName("cake").disableStats());
      registerBlock(93, (String)"unpowered_repeater", (new BlockRedstoneRepeater(false)).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("diode").disableStats());
      registerBlock(94, (String)"powered_repeater", (new BlockRedstoneRepeater(true)).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("diode").disableStats());
      registerBlock(95, (String)"stained_glass", (new BlockStainedGlass(Material.glass)).setHardness(0.3F).setStepSound(g).setUnlocalizedName("stainedGlass"));
      registerBlock(96, (String)"trapdoor", (new BlockTrapDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("trapdoor").disableStats());
      registerBlock(97, (String)"monster_egg", (new BlockSilverfish()).setHardness(0.75F).setUnlocalizedName("monsterStoneEgg"));
      Block var9 = (new BlockStoneBrick()).setHardness(1.5F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stonebricksmooth");
      registerBlock(98, (String)"stonebrick", var9);
      registerBlock(99, (String)"brown_mushroom_block", (new BlockHugeMushroom(Material.wood, MapColor.dirtColor, var4)).setHardness(0.2F).setStepSound(soundTypeWood).setUnlocalizedName("mushroom"));
      registerBlock(100, (String)"red_mushroom_block", (new BlockHugeMushroom(Material.wood, MapColor.redColor, var5)).setHardness(0.2F).setStepSound(soundTypeWood).setUnlocalizedName("mushroom"));
      registerBlock(101, (String)"iron_bars", (new BlockPane(Material.iron, true)).setHardness(5.0F).setResistance(10.0F).setStepSound(G).setUnlocalizedName("fenceIron"));
      registerBlock(102, (String)"glass_pane", (new BlockPane(Material.glass, false)).setHardness(0.3F).setStepSound(g).setUnlocalizedName("thinGlass"));
      Block var10 = (new BlockMelon()).setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("melon");
      registerBlock(103, (String)"melon_block", var10);
      registerBlock(104, (String)"pumpkin_stem", (new BlockStem(var8)).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("pumpkinStem"));
      registerBlock(105, (String)"melon_stem", (new BlockStem(var10)).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("pumpkinStem"));
      registerBlock(106, (String)"vine", (new BlockVine()).setHardness(0.2F).setStepSound(C).setUnlocalizedName("vine"));
      registerBlock(107, (String)"fence_gate", (new BlockFenceGate(BlockPlanks$EnumType.OAK)).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("fenceGate"));
      registerBlock(108, (String)"brick_stairs", (new BlockStairs(var6.getDefaultState())).setUnlocalizedName("stairsBrick"));
      registerBlock(109, (String)"stone_brick_stairs", (new BlockStairs(var9.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick$EnumType.DEFAULT))).setUnlocalizedName("stairsStoneBrickSmooth"));
      registerBlock(110, (String)"mycelium", (new BlockMycelium()).setHardness(0.6F).setStepSound(C).setUnlocalizedName("mycel"));
      registerBlock(111, (String)"waterlily", (new BlockLilyPad()).setHardness(0.0F).setStepSound(C).setUnlocalizedName("waterlily"));
      Block var11 = (new BlockNetherBrick()).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("netherBrick").setCreativeTab(CreativeTabs.tabBlock);
      registerBlock(112, (String)"nether_brick", var11);
      registerBlock(113, (String)"nether_brick_fence", (new BlockFence(Material.rock, MapColor.J)).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("netherFence"));
      registerBlock(114, (String)"nether_brick_stairs", (new BlockStairs(var11.getDefaultState())).setUnlocalizedName("stairsNetherBrick"));
      registerBlock(115, (String)"nether_wart", (new BlockNetherWart()).setUnlocalizedName("netherStalk"));
      registerBlock(116, (String)"enchanting_table", (new BlockEnchantmentTable()).setHardness(5.0F).setResistance(2000.0F).setUnlocalizedName("enchantmentTable"));
      registerBlock(117, (String)"brewing_stand", (new BlockBrewingStand()).setHardness(0.5F).setLightLevel(0.125F).setUnlocalizedName("brewingStand"));
      registerBlock(118, (String)"cauldron", (new BlockCauldron()).setHardness(2.0F).setUnlocalizedName("cauldron"));
      registerBlock(119, (String)"end_portal", (new BlockEndPortal(Material.portal)).setHardness(-1.0F).setResistance(6000000.0F));
      registerBlock(120, (String)"end_portal_frame", (new BlockEndPortalFrame()).setStepSound(g).setLightLevel(0.125F).setHardness(-1.0F).setUnlocalizedName("endPortalFrame").setResistance(6000000.0F).setCreativeTab(CreativeTabs.tabDecorations));
      registerBlock(121, (String)"end_stone", (new Block(Material.rock, MapColor.sandColor)).setHardness(3.0F).setResistance(15.0F).setStepSound(u).setUnlocalizedName("whiteStone").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(122, (String)"dragon_egg", (new BlockDragonEgg()).setHardness(3.0F).setResistance(15.0F).setStepSound(u).setLightLevel(0.125F).setUnlocalizedName("dragonEgg"));
      registerBlock(123, (String)"redstone_lamp", (new BlockRedstoneLight(false)).setHardness(0.3F).setStepSound(g).setUnlocalizedName("redstoneLight").setCreativeTab(CreativeTabs.tabRedstone));
      registerBlock(124, (String)"lit_redstone_lamp", (new BlockRedstoneLight(true)).setHardness(0.3F).setStepSound(g).setUnlocalizedName("redstoneLight"));
      registerBlock(125, (String)"double_wooden_slab", (new BlockDoubleWoodSlab()).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("woodSlab"));
      registerBlock(126, (String)"wooden_slab", (new BlockHalfWoodSlab()).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("woodSlab"));
      registerBlock(127, (String)"cocoa", (new BlockCocoa()).setHardness(0.2F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("cocoa"));
      registerBlock(128, (String)"sandstone_stairs", (new BlockStairs(var3.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone$EnumType.SMOOTH))).setUnlocalizedName("stairsSandStone"));
      registerBlock(129, (String)"emerald_ore", (new BlockOre()).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("oreEmerald"));
      registerBlock(130, (String)"ender_chest", (new BlockEnderChest()).setHardness(22.5F).setResistance(1000.0F).setStepSound(u).setUnlocalizedName("enderChest").setLightLevel(0.5F));
      registerBlock(131, (String)"tripwire_hook", (new BlockTripWireHook()).setUnlocalizedName("tripWireSource"));
      registerBlock(132, (String)"tripwire", (new BlockTripWire()).setUnlocalizedName("tripWire"));
      registerBlock(133, (String)"emerald_block", (new Block(Material.iron, MapColor.b)).setHardness(5.0F).setResistance(10.0F).setStepSound(G).setUnlocalizedName("blockEmerald").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(134, (String)"spruce_stairs", (new BlockStairs(var2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks$EnumType.SPRUCE))).setUnlocalizedName("stairsWoodSpruce"));
      registerBlock(135, (String)"birch_stairs", (new BlockStairs(var2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks$EnumType.BIRCH))).setUnlocalizedName("stairsWoodBirch"));
      registerBlock(136, (String)"jungle_stairs", (new BlockStairs(var2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks$EnumType.JUNGLE))).setUnlocalizedName("stairsWoodJungle"));
      registerBlock(137, (String)"command_block", (new BlockCommandBlock()).setBlockUnbreakable().setResistance(6000000.0F).setUnlocalizedName("commandBlock"));
      registerBlock(138, (String)"beacon", (new BlockBeacon()).setUnlocalizedName("beacon").setLightLevel(1.0F));
      registerBlock(139, (String)"cobblestone_wall", (new BlockWall(var1)).setUnlocalizedName("cobbleWall"));
      registerBlock(140, (String)"flower_pot", (new BlockFlowerPot()).setHardness(0.0F).setStepSound(soundTypeStone).setUnlocalizedName("flowerPot"));
      registerBlock(141, (String)"carrots", (new BlockCarrot()).setUnlocalizedName("carrots"));
      registerBlock(142, (String)"potatoes", (new BlockPotato()).setUnlocalizedName("potatoes"));
      registerBlock(143, (String)"wooden_button", (new BlockButtonWood()).setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("button"));
      registerBlock(144, (String)"skull", (new BlockSkull()).setHardness(1.0F).setStepSound(u).setUnlocalizedName("skull"));
      registerBlock(145, (String)"anvil", (new BlockAnvil()).setHardness(5.0F).setStepSound(z).setResistance(2000.0F).setUnlocalizedName("anvil"));
      registerBlock(146, (String)"trapped_chest", (new BlockChest(1)).setHardness(2.5F).setStepSound(soundTypeWood).setUnlocalizedName("chestTrap"));
      registerBlock(147, (String)"light_weighted_pressure_plate", (new BlockPressurePlateWeighted(Material.iron, 15, MapColor.u)).setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("weightedPlate_light"));
      registerBlock(148, (String)"heavy_weighted_pressure_plate", (new BlockPressurePlateWeighted(Material.iron, 150)).setHardness(0.5F).setStepSound(soundTypeWood).setUnlocalizedName("weightedPlate_heavy"));
      registerBlock(149, (String)"unpowered_comparator", (new BlockRedstoneComparator(false)).setHardness(0.0F).setStepSound(soundTypeWood).setUnlocalizedName("comparator").disableStats());
      registerBlock(150, (String)"powered_comparator", (new BlockRedstoneComparator(true)).setHardness(0.0F).setLightLevel(0.625F).setStepSound(soundTypeWood).setUnlocalizedName("comparator").disableStats());
      registerBlock(151, (String)"daylight_detector", new BlockDaylightDetector(false));
      registerBlock(152, (String)"redstone_block", (new BlockCompressedPowered(Material.iron, MapColor.tntColor)).setHardness(5.0F).setResistance(10.0F).setStepSound(G).setUnlocalizedName("blockRedstone").setCreativeTab(CreativeTabs.tabRedstone));
      registerBlock(153, (String)"quartz_ore", (new BlockOre(MapColor.J)).setHardness(3.0F).setResistance(5.0F).setStepSound(u).setUnlocalizedName("netherquartz"));
      registerBlock(154, (String)"hopper", (new BlockHopper()).setHardness(3.0F).setResistance(8.0F).setStepSound(G).setUnlocalizedName("hopper"));
      Block var12 = (new BlockQuartz()).setStepSound(u).setHardness(0.8F).setUnlocalizedName("quartzBlock");
      registerBlock(155, (String)"quartz_block", var12);
      registerBlock(156, (String)"quartz_stairs", (new BlockStairs(var12.getDefaultState().withProperty(BlockQuartz.VARIANT, BlockQuartz$EnumType.DEFAULT))).setUnlocalizedName("stairsQuartz"));
      registerBlock(157, (String)"activator_rail", (new BlockRailPowered()).setHardness(0.7F).setStepSound(G).setUnlocalizedName("activatorRail"));
      registerBlock(158, (String)"dropper", (new BlockDropper()).setHardness(3.5F).setStepSound(u).setUnlocalizedName("dropper"));
      registerBlock(159, (String)"stained_hardened_clay", (new BlockColored(Material.rock)).setHardness(1.25F).setResistance(7.0F).setStepSound(u).setUnlocalizedName("clayHardenedStained"));
      registerBlock(160, (String)"stained_glass_pane", (new BlockStainedGlassPane()).setHardness(0.3F).setStepSound(g).setUnlocalizedName("thinStainedGlass"));
      registerBlock(161, (String)"leaves2", (new BlockNewLeaf()).setUnlocalizedName("leaves"));
      registerBlock(162, (String)"log2", (new BlockNewLog()).setUnlocalizedName("log"));
      registerBlock(163, (String)"acacia_stairs", (new BlockStairs(var2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks$EnumType.ACACIA))).setUnlocalizedName("stairsWoodAcacia"));
      registerBlock(164, (String)"dark_oak_stairs", (new BlockStairs(var2.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks$EnumType.DARK_OAK))).setUnlocalizedName("stairsWoodDarkOak"));
      registerBlock(165, (String)"slime", (new BlockSlime()).setUnlocalizedName("slime").setStepSound(l));
      registerBlock(166, (String)"barrier", (new BlockBarrier()).setUnlocalizedName("barrier"));
      registerBlock(167, (String)"iron_trapdoor", (new BlockTrapDoor(Material.iron)).setHardness(5.0F).setStepSound(G).setUnlocalizedName("ironTrapdoor").disableStats());
      registerBlock(168, (String)"prismarine", (new BlockPrismarine()).setHardness(1.5F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("prismarine"));
      registerBlock(169, (String)"sea_lantern", (new BlockSeaLantern(Material.glass)).setHardness(0.3F).setStepSound(g).setLightLevel(1.0F).setUnlocalizedName("seaLantern"));
      registerBlock(170, (String)"hay_block", (new BlockHay()).setHardness(0.5F).setStepSound(C).setUnlocalizedName("hayBlock").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(171, (String)"carpet", (new BlockCarpet()).setHardness(0.1F).setStepSound(q).setUnlocalizedName("woolCarpet").setLightOpacity(0));
      registerBlock(172, (String)"hardened_clay", (new BlockHardenedClay()).setHardness(1.25F).setResistance(7.0F).setStepSound(u).setUnlocalizedName("clayHardened"));
      registerBlock(173, (String)"coal_block", (new Block(Material.rock, MapColor.blackColor)).setHardness(5.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("blockCoal").setCreativeTab(CreativeTabs.tabBlock));
      registerBlock(174, (String)"packed_ice", (new BlockPackedIce()).setHardness(0.5F).setStepSound(g).setUnlocalizedName("icePacked"));
      registerBlock(175, (String)"double_plant", new BlockDoublePlant());
      registerBlock(176, (String)"standing_banner", (new BlockBanner$BlockBannerStanding()).setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("banner").disableStats());
      registerBlock(177, (String)"wall_banner", (new BlockBanner$BlockBannerHanging()).setHardness(1.0F).setStepSound(soundTypeWood).setUnlocalizedName("banner").disableStats());
      registerBlock(178, (String)"daylight_detector_inverted", new BlockDaylightDetector(true));
      Block var13 = (new BlockRedSandstone()).setStepSound(u).setHardness(0.8F).setUnlocalizedName("redSandStone");
      registerBlock(179, (String)"red_sandstone", var13);
      registerBlock(180, (String)"red_sandstone_stairs", (new BlockStairs(var13.getDefaultState().withProperty(BlockRedSandstone.TYPE, BlockRedSandstone$EnumType.SMOOTH))).setUnlocalizedName("stairsRedSandStone"));
      registerBlock(181, (String)"double_stone_slab2", (new BlockDoubleStoneSlabNew()).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stoneSlab2"));
      registerBlock(182, (String)"stone_slab2", (new BlockHalfStoneSlabNew()).setHardness(2.0F).setResistance(10.0F).setStepSound(u).setUnlocalizedName("stoneSlab2"));
      registerBlock(183, (String)"spruce_fence_gate", (new BlockFenceGate(BlockPlanks$EnumType.SPRUCE)).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("spruceFenceGate"));
      registerBlock(184, (String)"birch_fence_gate", (new BlockFenceGate(BlockPlanks$EnumType.BIRCH)).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("birchFenceGate"));
      registerBlock(185, (String)"jungle_fence_gate", (new BlockFenceGate(BlockPlanks$EnumType.JUNGLE)).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("jungleFenceGate"));
      registerBlock(186, (String)"dark_oak_fence_gate", (new BlockFenceGate(BlockPlanks$EnumType.DARK_OAK)).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("darkOakFenceGate"));
      registerBlock(187, (String)"acacia_fence_gate", (new BlockFenceGate(BlockPlanks$EnumType.ACACIA)).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("acaciaFenceGate"));
      registerBlock(188, (String)"spruce_fence", (new BlockFence(Material.wood, BlockPlanks$EnumType.SPRUCE.getMapColor())).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("spruceFence"));
      registerBlock(189, (String)"birch_fence", (new BlockFence(Material.wood, BlockPlanks$EnumType.BIRCH.getMapColor())).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("birchFence"));
      registerBlock(190, (String)"jungle_fence", (new BlockFence(Material.wood, BlockPlanks$EnumType.JUNGLE.getMapColor())).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("jungleFence"));
      registerBlock(191, (String)"dark_oak_fence", (new BlockFence(Material.wood, BlockPlanks$EnumType.DARK_OAK.getMapColor())).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("darkOakFence"));
      registerBlock(192, (String)"acacia_fence", (new BlockFence(Material.wood, BlockPlanks$EnumType.ACACIA.getMapColor())).setHardness(2.0F).setResistance(5.0F).setStepSound(soundTypeWood).setUnlocalizedName("acaciaFence"));
      registerBlock(193, (String)"spruce_door", (new BlockDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorSpruce").disableStats());
      registerBlock(194, (String)"birch_door", (new BlockDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorBirch").disableStats());
      registerBlock(195, (String)"jungle_door", (new BlockDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorJungle").disableStats());
      registerBlock(196, (String)"acacia_door", (new BlockDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorAcacia").disableStats());
      registerBlock(197, (String)"dark_oak_door", (new BlockDoor(Material.wood)).setHardness(3.0F).setStepSound(soundTypeWood).setUnlocalizedName("doorDarkOak").disableStats());
      blockRegistry.validateKey();

      for(Block var15 : client.util.DecompilerRuntime.<Block>asIterable(blockRegistry)) {
         if (var15.blockMaterial == Material.air) {
            var15.useNeighborBrightness = false;
         } else {
            boolean var16 = false;
            boolean var17 = var15 instanceof BlockStairs;
            boolean var18 = var15 instanceof BlockSlab;
            boolean var19 = var15 == var7;
            boolean var20 = var15.translucent;
            boolean var21 = var15.lightOpacity == 0;
            if (var17 || var18 || var19 || var20 || var21) {
               var16 = true;
            }

            var15.useNeighborBrightness = var16;
         }
      }

      for(Block var23 : client.util.DecompilerRuntime.<Block>asIterable(blockRegistry)) {
         UnmodifiableIterator var24 = var23.getBlockState().getValidStates().iterator();

         while(var24.hasNext()) {
            IBlockState var25 = (IBlockState)var24.next();
            int var26 = blockRegistry.getIDForObject(var23) << 4 | var23.getMetaFromState(var25);
            BLOCK_STATE_IDS.put(var25, var26);
         }
      }

   }

   public static void registerBlock(int var0, ResourceLocation var1, Block var2) {
      blockRegistry.register(var0, var1, var2);
   }

   public static void registerBlock(int var0, String var1, Block var2) {
      registerBlock(var0, new ResourceLocation(var1), var2);
   }

   static {
      blockRegistry = new RegistryNamespacedDefaultedByKey(AIR_ID);
      BLOCK_STATE_IDS = new ObjectIntIdentityMap();
      soundTypeStone = new Block$SoundType("stone", 1.0F, 1.0F);
      soundTypeWood = new Block$SoundType("wood", 1.0F, 1.0F);
      n = new Block$SoundType("gravel", 1.0F, 1.0F);
      C = new Block$SoundType("grass", 1.0F, 1.0F);
      u = new Block$SoundType("stone", 1.0F, 1.0F);
      G = new Block$SoundType("stone", 1.0F, 1.5F);
      g = new Block$1("stone", 1.0F, 1.0F);
      q = new Block$SoundType("cloth", 1.0F, 1.0F);
      s = new Block$SoundType("sand", 1.0F, 1.0F);
      W = new Block$SoundType("snow", 1.0F, 1.0F);
      t = new Block$2("ladder", 1.0F, 1.0F);
      z = new Block$3("anvil", 0.3F, 1.0F);
      l = new Block$4("slime", 1.0F, 1.0F);
      y = null;
   }
}
