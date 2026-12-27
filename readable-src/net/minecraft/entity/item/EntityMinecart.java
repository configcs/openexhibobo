package net.minecraft.entity.item;

import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRailBase$EnumRailDirection;
import net.minecraft.block.BlockRailPowered;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityMinecart extends Entity implements IWorldNameable {
   public boolean isInReverse;
   public String entityName;
   public static final int[][][] matrix = new int[][][]{
      {{0, 0, -1}, {0, 0, 1}},
      {{-1, 0, 0}, {1, 0, 0}},
      {{-1, -1, 0}, {1, 0, 0}},
      {{-1, 0, 0}, {1, -1, 0}},
      {{0, 0, -1}, {0, -1, 1}},
      {{0, -1, -1}, {0, 0, 1}},
      {{0, 0, 1}, {1, 0, 0}},
      {{0, 0, 1}, {-1, 0, 0}},
      {{0, 0, -1}, {-1, 0, 0}},
      {{0, 0, -1}, {1, 0, 0}}
   };
   public int turnProgress;
   public double nh;
   public double n7;
   public double n9;
   public double nB;
   public double nI;
   public double velocityX;
   public double velocityY;
   public double velocityZ;

   public EntityMinecart(World var1) {
      super(var1);
      this.preventEntitySpawning = true;
      this.setSize(0.98F, 0.7F);
   }

   public static EntityMinecart getMinecart(World var0, double var1, double var3, double var5, EntityMinecart$EnumMinecartType var7) {
      switch (var7) {
         case CHEST:
            return new EntityMinecartChest(var0, var1, var3, var5);
         case FURNACE:
            return new EntityMinecartFurnace(var0, var1, var3, var5);
         case TNT:
            return new EntityMinecartTNT(var0, var1, var3, var5);
         case SPAWNER:
            return new EntityMinecartMobSpawner(var0, var1, var3, var5);
         case HOPPER:
            return new EntityMinecartHopper(var0, var1, var3, var5);
         case COMMAND_BLOCK:
            return new EntityMinecartCommandBlock(var0, var1, var3, var5);
         default:
            return new EntityMinecartEmpty(var0, var1, var3, var5);
      }
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(1));
      this.dataWatcher.addObject(19, new Float(0.0F));
      this.dataWatcher.addObject(20, new Integer(0));
      this.dataWatcher.addObject(21, new Integer(6));
      this.dataWatcher.addObject(22, (byte)0);
   }

   @Override
   public AxisAlignedBB getCollisionBox(Entity var1) {
      return var1.canBePushed() ? var1.getEntityBoundingBox() : null;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox() {
      return null;
   }

   @Override
   public boolean canBePushed() {
      return true;
   }

   public EntityMinecart(World var1, double var2, double var4, double var6) {
      this(var1);
      this.setPosition(var2, var4, var6);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = var2;
      this.prevPosY = var4;
      this.prevPosZ = var6;
   }

   @Override
   public double getMountedYOffset() {
      return 0.0;
   }

   @Override
   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.worldObj.isRemote || this.isDead) {
         return true;
      }

      if (this.isEntityInvulnerable(var1)) {
         return false;
      }

      this.setRollingDirection(-this.getRollingDirection());
      this.setRollingAmplitude(10);
      this.setBeenAttacked();
      this.setDamage(this.getDamage() + var2 * 10.0F);
      boolean var4 = var1.getEntity() instanceof EntityPlayer && ((EntityPlayer)var1.getEntity()).capabilities.isCreativeMode;
      if (var4 || this.getDamage() > 40.0F) {
         if (this.riddenByEntity != null) {
            this.riddenByEntity.mountEntity((Entity)null);
         }

         if (var4 && !this.hasCustomName()) {
            this.setDead();
         } else {
            this.killMinecart(var1);
         }
      }

      return true;
   }

   public void killMinecart(DamageSource var1) {
      this.setDead();
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         ItemStack var2 = new ItemStack(Items.minecart, 1);
         if (this.entityName != null) {
            var2.setStackDisplayName(this.entityName);
         }

         this.entityDropItem(var2, 0.0F);
      }
   }

   @Override
   public void performHurtAnimation() {
      this.setRollingDirection(-this.getRollingDirection());
      this.setRollingAmplitude(10);
      this.setDamage(this.getDamage() + this.getDamage() * 10.0F);
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public void setDead() {
      super.setDead();
   }

   @Override
   public void onUpdate() {
      if (this.getRollingAmplitude() > 0) {
         this.setRollingAmplitude(this.getRollingAmplitude() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      if (this.posY < -64.0) {
         this.kill();
      }

      if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
         label116: {
            this.worldObj.theProfiler.startSection("portal");
            MinecraftServer var2 = ((WorldServer)this.worldObj).getMinecraftServer();
            int var3 = this.getMaxInPortalTime();
            if (this.inPortal) {
               if (!var2.getAllowNether()) {
                  break label116;
               }

               if (this.ridingEntity == null && this.portalCounter++ >= var3) {
                  this.portalCounter = var3;
                  this.timeUntilPortal = this.getPortalCooldown();
                  if (this.worldObj.provider.getDimensionId() == -1) {
                     boolean var4 = false;
                  }

                  byte var18 = -1;
                  this.travelToDimension(var18);
               }

               this.inPortal = false;
            }

            if (this.portalCounter > 0) {
               this.portalCounter -= 4;
            }

            if (this.portalCounter < 0) {
               this.portalCounter = 0;
            }
         }

         if (this.timeUntilPortal > 0) {
            this.timeUntilPortal--;
         }

         this.worldObj.theProfiler.endSection();
      }

      if (this.worldObj.isRemote) {
         if (this.turnProgress > 0) {
            double var15 = this.posX + (this.nh - this.posX) / this.turnProgress;
            double var19 = this.posY + (this.n7 - this.posY) / this.turnProgress;
            double var6 = this.posZ + (this.n9 - this.posZ) / this.turnProgress;
            double var8 = MathHelper.wrapAngleTo180_double(this.nB - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + var8 / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + (this.nI - this.rotationPitch) / this.turnProgress);
            this.turnProgress--;
            this.setPosition(var15, var19, var6);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         }

         this.setPosition(this.posX, this.posY, this.posZ);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY -= 0.04F;
      int var16 = MathHelper.floorDouble(this.posX);
      int var17 = MathHelper.floorDouble(this.posY);
      int var20 = MathHelper.floorDouble(this.posZ);
      if (BlockRailBase.isRailBlock(this.worldObj, new BlockPos(var16, var17 - 1, var20))) {
         var17--;
      }

      label96: {
         BlockPos var5 = new BlockPos(var16, var17, var20);
         IBlockState var21 = this.worldObj.getBlockState(var5);
         if (BlockRailBase.p(var21)) {
            this.w(var5, var21);
            if (var21.getBlock() != Blocks.activator_rail) {
               break label96;
            }

            this.onActivatorRailPass(var16, var17, var20, (Boolean)var21.getValue(BlockRailPowered.POWERED));
         }

         this.moveDerailedMinecart();
      }

      this.doBlockCollisions();
      this.rotationPitch = 0.0F;
      double var7 = this.prevPosX - this.posX;
      double var9 = this.prevPosZ - this.posZ;
      if (var7 * var7 + var9 * var9 > 0.001) {
         this.rotationYaw = (float)(MathHelper.atan2(var9, var7) * 180.0 / Math.PI);
         if (this.isInReverse) {
            this.rotationYaw += 180.0F;
         }
      }

      double var11 = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
      if (var11 < -170.0 || var11 >= 170.0) {
         this.rotationYaw += 180.0F;
         this.isInReverse = !this.isInReverse;
      }

      this.setRotation(this.rotationYaw, this.rotationPitch);
      Iterator var13 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().p(0.2F, 0.0, 0.2F)).iterator();
      if (var13.hasNext()) {
         Entity var14 = (Entity)var13.next();
         if (var14 != this.riddenByEntity && var14.canBePushed() && var14 instanceof EntityMinecart) {
            var14.applyEntityCollision(this);
         }
      }

      if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
         if (this.riddenByEntity.ridingEntity == this) {
            this.riddenByEntity.ridingEntity = null;
         }

         this.riddenByEntity = null;
      }

      this.handleWaterMovement();
   }

   public double getMaximumSpeed() {
      return 0.4;
   }

   public void onActivatorRailPass(int var1, int var2, int var3, boolean var4) {
   }

   public void moveDerailedMinecart() {
      double var1 = this.getMaximumSpeed();
      this.motionX = MathHelper.clampDouble(this.motionX, -var1, var1);
      this.motionZ = MathHelper.clampDouble(this.motionZ, -var1, var1);
      if (this.onGround) {
         this.motionX *= 0.5;
         this.motionY *= 0.5;
         this.motionZ *= 0.5;
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (!this.onGround) {
         this.motionX *= 0.95F;
         this.motionY *= 0.95F;
         this.motionZ *= 0.95F;
      }
   }

   public void w(BlockPos var1, IBlockState var2) {
      this.fallDistance = 0.0F;
      Vec3 var4 = this.y(this.posX, this.posY, this.posZ);
      this.posY = var1.getY();
      boolean var5 = false;
      boolean var6 = false;
      BlockRailBase var7 = (BlockRailBase)var2.getBlock();
      if (var7 == Blocks.golden_rail) {
         var5 = (Boolean)var2.getValue(BlockRailPowered.POWERED);
         var6 = !var5;
      }

      double var8 = 0.0078125;
      BlockRailBase$EnumRailDirection var10 = (BlockRailBase$EnumRailDirection)var2.getValue(var7.getShapeProperty());
      switch (EntityMinecart$1.x[var10.ordinal()]) {
         case 1:
            this.motionX -= 0.0078125;
            this.posY++;
         case 2:
            this.motionX += 0.0078125;
            this.posY++;
         case 3:
            this.motionZ += 0.0078125;
            this.posY++;
         case 4:
            this.motionZ -= 0.0078125;
            this.posY++;
      }

      int[][] var11 = matrix[var10.getMetadata()];
      double var12 = var11[1][0] - var11[0][0];
      double var14 = var11[1][2] - var11[0][2];
      double var16 = Math.sqrt(var12 * var12 + var14 * var14);
      double var18 = this.motionX * var12 + this.motionZ * var14;
      if (var18 < 0.0) {
         var12 = -var12;
         var14 = -var14;
      }

      double var20 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (var20 > 2.0) {
         var20 = 2.0;
      }

      this.motionX = var20 * var12 / var16;
      this.motionZ = var20 * var14 / var16;
      if (this.riddenByEntity instanceof EntityLivingBase) {
         double var22 = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (var22 > 0.0) {
            double var24 = -Math.sin(this.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F);
            double var26 = Math.cos(this.riddenByEntity.rotationYaw * (float) Math.PI / 180.0F);
            double var28 = this.motionX * this.motionX + this.motionZ * this.motionZ;
            if (var28 < 0.01) {
               this.motionX += var24 * 0.1;
               this.motionZ += var26 * 0.1;
               var6 = false;
            }
         }
      }

      if (var6) {
         double var49 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var49 < 0.03) {
            this.motionX *= 0.0;
            this.motionY *= 0.0;
            this.motionZ *= 0.0;
         }

         this.motionX *= 0.5;
         this.motionY *= 0.0;
         this.motionZ *= 0.5;
      }

      double var50 = 0.0;
      double var54 = var1.getX() + 0.5 + var11[0][0] * 0.5;
      double var55 = var1.getZ() + 0.5 + var11[0][2] * 0.5;
      double var56 = var1.getX() + 0.5 + var11[1][0] * 0.5;
      double var30 = var1.getZ() + 0.5 + var11[1][2] * 0.5;
      var12 = var56 - var54;
      var14 = var30 - var55;
      if (var12 == 0.0) {
         this.posX = var1.getX() + 0.5;
         var50 = this.posZ - var1.getZ();
      }

      if (var14 == 0.0) {
         this.posZ = var1.getZ() + 0.5;
         var50 = this.posX - var1.getX();
      }

      double var32 = this.posX - var54;
      double var34 = this.posZ - var55;
      var50 = (var32 * var12 + var34 * var14) * 2.0;
      this.posX = var54 + var12 * var50;
      this.posZ = var55 + var14 * var50;
      this.setPosition(this.posX, this.posY, this.posZ);
      var32 = this.motionX;
      var34 = this.motionZ;
      if (this.riddenByEntity != null) {
         var32 *= 0.75;
         var34 *= 0.75;
      }

      double var36 = this.getMaximumSpeed();
      var32 = MathHelper.clampDouble(var32, -var36, var36);
      var34 = MathHelper.clampDouble(var34, -var36, var36);
      this.moveEntity(var32, 0.0, var34);
      if (var11[0][1] != 0 && MathHelper.floorDouble(this.posX) - var1.getX() == var11[0][0] && MathHelper.floorDouble(this.posZ) - var1.getZ() == var11[0][2]) {
         this.setPosition(this.posX, this.posY + var11[0][1], this.posZ);
      }

      if (var11[1][1] != 0 && MathHelper.floorDouble(this.posX) - var1.getX() == var11[1][0] && MathHelper.floorDouble(this.posZ) - var1.getZ() == var11[1][2]) {
         this.setPosition(this.posX, this.posY + var11[1][1], this.posZ);
      }

      this.applyDrag();
      Vec3 var38 = this.y(this.posX, this.posY, this.posZ);
      if (var38 != null && var4 != null) {
         double var39 = (var4.yCoord - var38.yCoord) * 0.05;
         var20 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var20 > 0.0) {
            this.motionX = this.motionX / var20 * (var20 + var39);
            this.motionZ = this.motionZ / var20 * (var20 + var39);
         }

         this.setPosition(this.posX, var38.yCoord, this.posZ);
      }

      int var61 = MathHelper.floorDouble(this.posX);
      int var40 = MathHelper.floorDouble(this.posZ);
      if (var61 != var1.getX() || var40 != var1.getZ()) {
         var20 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.motionX = var20 * (var61 - var1.getX());
         this.motionZ = var20 * (var40 - var1.getZ());
      }

      if (var5) {
         double var41 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var41 > 0.01) {
            double var43 = 0.06;
            this.motionX = this.motionX + this.motionX / var41 * var43;
            this.motionZ = this.motionZ + this.motionZ / var41 * var43;
         }

         if (var10 == BlockRailBase$EnumRailDirection.EAST_WEST) {
            if (this.worldObj.getBlockState(var1.west()).getBlock().isNormalCube()) {
               this.motionX = 0.02;
            }

            if (!this.worldObj.getBlockState(var1.east()).getBlock().isNormalCube()) {
               return;
            }

            this.motionX = -0.02;
         }

         if (var10 == BlockRailBase$EnumRailDirection.NORTH_SOUTH) {
            if (this.worldObj.getBlockState(var1.north()).getBlock().isNormalCube()) {
               this.motionZ = 0.02;
            }

            if (this.worldObj.getBlockState(var1.south()).getBlock().isNormalCube()) {
               this.motionZ = -0.02;
            }
         }
      }
   }

   public void applyDrag() {
      if (this.riddenByEntity != null) {
         this.motionX *= 0.997F;
         this.motionY *= 0.0;
         this.motionZ *= 0.997F;
      }

      this.motionX *= 0.96F;
      this.motionY *= 0.0;
      this.motionZ *= 0.96F;
   }

   @Override
   public void setPosition(double var1, double var3, double var5) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      float var7 = this.width / 2.0F;
      float var8 = this.height;
      this.setEntityBoundingBox(new AxisAlignedBB(var1 - var7, var3, var5 - var7, var1 + var7, var3 + var8, var5 + var7));
   }

   public Vec3 n(double var1, double var3, double var5, double var7) {
      int var10 = MathHelper.floorDouble(var1);
      int var11 = MathHelper.floorDouble(var3);
      int var12 = MathHelper.floorDouble(var5);
      if (BlockRailBase.isRailBlock(this.worldObj, new BlockPos(var10, var11 - 1, var12))) {
         var11--;
      }

      IBlockState var13 = this.worldObj.getBlockState(new BlockPos(var10, var11, var12));
      if (BlockRailBase.p(var13)) {
         BlockRailBase$EnumRailDirection var14 = (BlockRailBase$EnumRailDirection)var13.getValue(((BlockRailBase)var13.getBlock()).getShapeProperty());
         var3 = var11;
         if (var14.isAscending()) {
            var3 = var11 + 1;
         }

         int[][] var15 = matrix[var14.getMetadata()];
         double var16 = var15[1][0] - var15[0][0];
         double var18 = var15[1][2] - var15[0][2];
         double var20 = Math.sqrt(var16 * var16 + var18 * var18);
         var16 /= var20;
         var18 /= var20;
         var1 += var16 * var7;
         var5 += var18 * var7;
         if (var15[0][1] != 0 && MathHelper.floorDouble(var1) - var10 == var15[0][0] && MathHelper.floorDouble(var5) - var12 == var15[0][2]) {
            var3 += var15[0][1];
         }

         if (var15[1][1] != 0 && MathHelper.floorDouble(var1) - var10 == var15[1][0] && MathHelper.floorDouble(var5) - var12 == var15[1][2]) {
            var3 += var15[1][1];
         }

         return this.y(var1, var3, var5);
      } else {
         return null;
      }
   }

   public Vec3 y(double var1, double var3, double var5) {
      int var8 = MathHelper.floorDouble(var1);
      int var9 = MathHelper.floorDouble(var3);
      int var10 = MathHelper.floorDouble(var5);
      if (BlockRailBase.isRailBlock(this.worldObj, new BlockPos(var8, var9 - 1, var10))) {
         var9--;
      }

      IBlockState var11 = this.worldObj.getBlockState(new BlockPos(var8, var9, var10));
      if (BlockRailBase.p(var11)) {
         BlockRailBase$EnumRailDirection var12 = (BlockRailBase$EnumRailDirection)var11.getValue(((BlockRailBase)var11.getBlock()).getShapeProperty());
         int[][] var13 = matrix[var12.getMetadata()];
         double var14 = 0.0;
         double var16 = var8 + 0.5 + var13[0][0] * 0.5;
         double var18 = var9 + 0.0625 + var13[0][1] * 0.5;
         double var20 = var10 + 0.5 + var13[0][2] * 0.5;
         double var22 = var8 + 0.5 + var13[1][0] * 0.5;
         double var24 = var9 + 0.0625 + var13[1][1] * 0.5;
         double var26 = var10 + 0.5 + var13[1][2] * 0.5;
         double var28 = var22 - var16;
         double var30 = (var24 - var18) * 2.0;
         double var32 = var26 - var20;
         if (var28 == 0.0) {
            var1 = var8 + 0.5;
            var14 = var5 - var10;
         }

         if (var32 == 0.0) {
            var5 = var10 + 0.5;
            var14 = var1 - var8;
         }

         double var34 = var1 - var16;
         double var36 = var5 - var20;
         var14 = (var34 * var28 + var36 * var32) * 2.0;
         var1 = var16 + var28 * var14;
         var3 = var18 + var30 * var14;
         var5 = var20 + var32 * var14;
         if (var30 < 0.0) {
            var3++;
         }

         if (var30 > 0.0) {
            var3 += 0.5;
         }

         return new Vec3(var1, var3, var5);
      } else {
         return null;
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound var1) {
      if (var1.getBoolean("CustomDisplayTile")) {
         int var3 = var1.getInteger("DisplayData");
         if (var1.hasKey("DisplayTile", 8)) {
            Block var4 = Block.getBlockFromName(var1.getString("DisplayTile"));
            if (var4 == null) {
               this.A(Blocks.air.getDefaultState());
            } else {
               this.A(var4.getStateFromMeta(var3));
            }
         } else {
            Block var5 = Block.getBlockById(var1.getInteger("DisplayTile"));
            if (var5 == null) {
               this.A(Blocks.air.getDefaultState());
            } else {
               this.A(var5.getStateFromMeta(var3));
            }
         }

         this.setDisplayTileOffset(var1.getInteger("DisplayOffset"));
      }

      if (var1.hasKey("CustomName", 8) && var1.getString("CustomName").length() > 0) {
         this.entityName = var1.getString("CustomName");
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound var1) {
      if (this.hasDisplayTile()) {
         var1.setBoolean("CustomDisplayTile", true);
         IBlockState var2 = this.getDisplayTile();
         ResourceLocation var3 = (ResourceLocation)Block.blockRegistry.getNameForObject(var2.getBlock());
         var1.setString("DisplayTile", var3 == null ? "" : var3.toString());
         var1.setInteger("DisplayData", var2.getBlock().getMetaFromState(var2));
         var1.setInteger("DisplayOffset", this.getDisplayTileOffset());
      }

      if (this.entityName != null && this.entityName.length() > 0) {
         var1.setString("CustomName", this.entityName);
      }
   }

   @Override
   public void applyEntityCollision(Entity var1) {
      if (!this.worldObj.isRemote && !var1.noClip && !this.noClip && var1 != this.riddenByEntity) {
         if (var1 instanceof EntityLivingBase
            && !(var1 instanceof EntityPlayer)
            && !(var1 instanceof EntityIronGolem)
            && this.getMinecartType() == EntityMinecart$EnumMinecartType.RIDEABLE
            && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.01
            && this.riddenByEntity == null
            && var1.ridingEntity == null) {
            var1.mountEntity(this);
         }

         double var3 = var1.posX - this.posX;
         double var5 = var1.posZ - this.posZ;
         double var7 = var3 * var3 + var5 * var5;
         if (var7 >= 1.0E-4F) {
            var7 = MathHelper.sqrt_double(var7);
            var3 /= var7;
            var5 /= var7;
            double var9 = 1.0 / var7;
            if (var9 > 1.0) {
               var9 = 1.0;
            }

            var3 *= var9;
            var5 *= var9;
            var3 *= 0.1F;
            var5 *= 0.1F;
            var3 *= 1.0F - this.entityCollisionReduction;
            var5 *= 1.0F - this.entityCollisionReduction;
            var3 *= 0.5;
            var5 *= 0.5;
            if (var1 instanceof EntityMinecart) {
               double var11 = var1.posX - this.posX;
               double var13 = var1.posZ - this.posZ;
               Vec3 var15 = new Vec3(var11, 0.0, var13).normalize();
               Vec3 var16 = new Vec3(
                     MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F)
                  )
                  .normalize();
               double var17 = Math.abs(var15.dotProduct(var16));
               if (var17 < 0.8F) {
                  return;
               }

               double var19 = var1.motionX + this.motionX;
               double var21 = var1.motionZ + this.motionZ;
               if (((EntityMinecart)var1).getMinecartType() == EntityMinecart$EnumMinecartType.FURNACE
                  && this.getMinecartType() != EntityMinecart$EnumMinecartType.FURNACE) {
                  this.motionX *= 0.2F;
                  this.motionZ *= 0.2F;
                  this.addVelocity(var1.motionX - var3, 0.0, var1.motionZ - var5);
                  var1.motionX *= 0.95F;
                  var1.motionZ *= 0.95F;
               } else if (((EntityMinecart)var1).getMinecartType() != EntityMinecart$EnumMinecartType.FURNACE
                  && this.getMinecartType() == EntityMinecart$EnumMinecartType.FURNACE) {
                  var1.motionX *= 0.2F;
                  var1.motionZ *= 0.2F;
                  var1.addVelocity(this.motionX + var3, 0.0, this.motionZ + var5);
                  this.motionX *= 0.95F;
                  this.motionZ *= 0.95F;
               } else {
                  var19 /= 2.0;
                  var21 /= 2.0;
                  this.motionX *= 0.2F;
                  this.motionZ *= 0.2F;
                  this.addVelocity(var19 - var3, 0.0, var21 - var5);
                  var1.motionX *= 0.2F;
                  var1.motionZ *= 0.2F;
                  var1.addVelocity(var19 + var3, 0.0, var21 + var5);
               }
            } else {
               this.addVelocity(-var3, 0.0, -var5);
               var1.addVelocity(var3 / 4.0, 0.0, var5 / 4.0);
            }
         }
      }
   }

   @Override
   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      this.nh = var1;
      this.n7 = var3;
      this.n9 = var5;
      this.nB = var7;
      this.nI = var8;
      this.turnProgress = var9 + 2;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   @Override
   public void setVelocity(double var1, double var3, double var5) {
      this.velocityX = this.motionX = var1;
      this.velocityY = this.motionY = var3;
      this.velocityZ = this.motionZ = var5;
   }

   public void setDamage(float var1) {
      this.dataWatcher.updateObject(19, var1);
   }

   public float getDamage() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public void setRollingAmplitude(int var1) {
      this.dataWatcher.updateObject(17, var1);
   }

   public int getRollingAmplitude() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setRollingDirection(int var1) {
      this.dataWatcher.updateObject(18, var1);
   }

   public int getRollingDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public abstract EntityMinecart$EnumMinecartType getMinecartType();

   public IBlockState getDisplayTile() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTile() : Block.getStateById(this.getDataWatcher().getWatchableObjectInt(20));
   }

   public IBlockState getDefaultDisplayTile() {
      return Blocks.air.getDefaultState();
   }

   public int getDisplayTileOffset() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTileOffset() : this.getDataWatcher().getWatchableObjectInt(21);
   }

   public int getDefaultDisplayTileOffset() {
      return 6;
   }

   public void A(IBlockState var1) {
      this.getDataWatcher().updateObject(20, Block.getStateId(var1));
      this.setHasDisplayTile(true);
   }

   public void setDisplayTileOffset(int var1) {
      this.getDataWatcher().updateObject(21, var1);
      this.setHasDisplayTile(true);
   }

   public boolean hasDisplayTile() {
      return this.getDataWatcher().getWatchableObjectByte(22) == 1;
   }

   public void setHasDisplayTile(boolean var1) {
      this.getDataWatcher().updateObject(22, (byte)(var1 ? 1 : 0));
   }

   @Override
   public void setCustomNameTag(String var1) {
      this.entityName = var1;
   }

   @Override
   public String getName() {
      return this.entityName != null ? this.entityName : super.getName();
   }

   @Override
   public boolean hasCustomName() {
      return this.entityName != null;
   }

   @Override
   public String getCustomNameTag() {
      return this.entityName;
   }

   @Override
   public IChatComponent getDisplayName() {
      if (this.hasCustomName()) {
         ChatComponentText var2 = new ChatComponentText(this.entityName);
         var2.getChatStyle().setChatHoverEvent(this.getHoverEvent());
         var2.getChatStyle().setInsertion(this.getUniqueID().toString());
         return var2;
      } else {
         ChatComponentTranslation var1 = new ChatComponentTranslation(this.getName(), new Object[0]);
         var1.getChatStyle().setChatHoverEvent(this.getHoverEvent());
         var1.getChatStyle().setInsertion(this.getUniqueID().toString());
         return var1;
      }
   }
}
