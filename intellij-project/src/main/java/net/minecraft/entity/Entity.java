package net.minecraft.entity;

import client.event.AimEvent;
import client.event.BooleanEvent;
import client.event.EventBus;
import client.event.MovementEvent;
import client.event.StrafeEvent;
import client.event.VelocityEvent;
import client.minecraft.MinecraftHolder;
import client.minecraft.ViaLoadingBase;
import client.module.Module;
import client.module.combat.KillAura;
import client.module.movement.FastWeb;
import client.module.player.ViaVersionFix;
import client.module.render.ThirdPerson;
import client.util.ProtocolVersionUtil;
import client.util.RotationUtil;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import exhibition.Client;
import exhibition.module.impl.player.AntiObby;
import exhibition.module.impl.render.Freecam;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Block$SoundType;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern$PatternHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.CommandResultStats$Type;
import net.minecraft.command.ICommandSender;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent$Action;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$AxisDirection;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class Entity implements ICommandSender {
   public static final AxisAlignedBB ZERO_AABB = new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F);
   public static int nextEntityID;
   public int entityId;
   public double renderDistanceWeight;
   public boolean preventEntitySpawning;
   public Entity riddenByEntity;
   public Entity ridingEntity;
   public boolean forceSpawn;
   public World worldObj;
   public double prevPosX;
   public double prevPosY;
   public double prevPosZ;
   public double posX;
   public double posY;
   public double posZ;
   public double motionX;
   public double motionY;
   public double motionZ;
   public float rotationYaw;
   public float rotationPitch;
   public float prevRotationYaw;
   public float prevRotationPitch;
   public float thirdPersonYaw;
   public float thirdPersonPitch;
   public AxisAlignedBB boundingBox;
   public boolean onGround;
   public boolean isCollidedHorizontally;
   public boolean isCollidedVertically;
   public boolean isCollided;
   public boolean velocityChanged;
   public boolean isInWeb;
   public boolean isOutsideBorder;
   public boolean isDead;
   public float width;
   public float height;
   public float prevDistanceWalkedModified;
   public float distanceWalkedModified;
   public float distanceWalkedOnStepModified;
   public float fallDistance;
   public int nextStepDistance;
   public double lastTickPosX;
   public double lastTickPosY;
   public double lastTickPosZ;
   public float stepHeight;
   public boolean noClip;
   public float entityCollisionReduction;
   public Random rand;
   public int ticksExisted;
   public int fireResistance;
   public int fire;
   public boolean inWater;
   public int hurtResistantTime;
   public boolean firstUpdate;
   public boolean isImmuneToFire;
   public DataWatcher dataWatcher;
   public double entityRiderPitchDelta;
   public double entityRiderYawDelta;
   public boolean addedToChunk;
   public int chunkCoordX;
   public int chunkCoordY;
   public int chunkCoordZ;
   public int serverPosX;
   public int serverPosY;
   public int serverPosZ;
   public boolean ignoreFrustumCheck;
   public boolean isAirBorne;
   public int timeUntilPortal;
   public boolean inPortal;
   public int portalCounter;
   public int dimension;
   public BlockPos lastPortalPos;
   public Vec3 lastPortalVec;
   public EnumFacing teleportDirection;
   public boolean invulnerable;
   public UUID entityUniqueID;
   public final CommandResultStats cmdResultStats;
   public final Optional mainSupportingBlockPos = Optional.empty();

   public int getEntityId() {
      return this.entityId;
   }

   public void setEntityId(int var1) {
      this.entityId = var1;
   }

   public void onKillCommand() {
      this.setDead();
   }

   public Entity(World var1) {
      this.entityId = nextEntityID++;
      this.renderDistanceWeight = (double)1.0F;
      this.boundingBox = ZERO_AABB;
      this.width = 0.6F;
      this.height = 1.8F;
      this.nextStepDistance = 1;
      this.rand = new Random();
      this.fireResistance = 1;
      this.firstUpdate = true;
      this.entityUniqueID = MathHelper.getRandomUuid(this.rand);
      this.cmdResultStats = new CommandResultStats();
      this.worldObj = var1;
      this.setPosition((double)0.0F, (double)0.0F, (double)0.0F);
      if (var1 != null) {
         this.dimension = var1.provider.getDimensionId();
      }

      this.dataWatcher = new DataWatcher(this);
      this.dataWatcher.addObject(0, (byte)0);
      this.dataWatcher.addObject(1, (short)300);
      this.dataWatcher.addObject(3, (byte)0);
      this.dataWatcher.addObject(2, "");
      this.dataWatcher.addObject(4, (byte)0);
      this.entityInit();
   }

   public abstract void entityInit();

   public DataWatcher getDataWatcher() {
      return this.dataWatcher;
   }

   public boolean equals(Object var1) {
      return var1 instanceof Entity ? ((Entity)var1).entityId == this.entityId : false;
   }

   public int hashCode() {
      return this.entityId;
   }

   public void preparePlayerToSpawn() {
      if (this.worldObj != null) {
         while(true) {
            if (this.posY > (double)0.0F && this.posY < (double)256.0F) {
               this.setPosition(this.posX, this.posY, this.posZ);
               if (!this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()) {
                  ++this.posY;
                  continue;
               }
            }

            this.motionX = this.motionY = this.motionZ = (double)0.0F;
            this.rotationPitch = 0.0F;
            break;
         }
      }

   }

   public void setDead() {
      this.isDead = true;
   }

   public void setSize(float var1, float var2) {
      if (var1 != this.width || var2 != this.height) {
         float var3 = this.width;
         this.width = var1;
         this.height = var2;
         this.setEntityBoundingBox(new AxisAlignedBB(this.getEntityBoundingBox().minX, this.getEntityBoundingBox().minY, this.getEntityBoundingBox().minZ, this.getEntityBoundingBox().minX + (double)this.width, this.getEntityBoundingBox().minY + (double)this.height, this.getEntityBoundingBox().minZ + (double)this.width));
         if (this.width > var3 && !this.firstUpdate && !this.worldObj.isRemote) {
            this.moveEntity((double)(var3 - this.width), (double)0.0F, (double)(var3 - this.width));
         }
      }

   }

   public void setRotation(float var1, float var2) {
      this.rotationYaw = var1 % 360.0F;
      this.rotationPitch = var2 % 360.0F;
   }

   public void setPosition(double var1, double var3, double var5) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      float var7 = this.width / 2.0F;
      float var8 = this.height;
      this.setEntityBoundingBox(new AxisAlignedBB(var1 - (double)var7, var3, var5 - (double)var7, var1 + (double)var7, var3 + (double)var8, var5 + (double)var7));
   }

   public void setAngles(float var1, float var2) {
      float var3 = this.rotationPitch;
      float var4 = this.rotationYaw;
      Module var5 = (Module)Client.getModuleManager().getObjectForClass(ThirdPerson.class);
      if (var5 == null || !var5.isEnabled()) {
         this.rotationYaw = (float)((double)this.rotationYaw + (double)var1 * 0.15);
         this.rotationPitch = (float)((double)this.rotationPitch - (double)var2 * 0.15);
         this.rotationPitch = MathHelper.clamp_float(this.rotationPitch, -90.0F, 90.0F);
         this.prevRotationPitch += this.rotationPitch - var3;
         this.prevRotationYaw += this.rotationYaw - var4;
         this.thirdPersonYaw = this.rotationYaw;
         this.thirdPersonPitch = this.rotationPitch;
      }

      this.thirdPersonPitch = (float)((double)this.thirdPersonPitch - (double)var2 * 0.15);
      this.thirdPersonPitch = MathHelper.clamp_float(this.thirdPersonPitch, -90.0F, 90.0F);
      this.thirdPersonYaw = (float)((double)this.thirdPersonYaw + (double)var1 * 0.15);
   }

   public void onUpdate() {
      this.onEntityUpdate();
   }

   public void onEntityUpdate() {
      this.worldObj.theProfiler.startSection("entityBaseTick");
      if (this.ridingEntity != null && this.ridingEntity.isDead) {
         this.ridingEntity = null;
      }

      this.prevDistanceWalkedModified = this.distanceWalkedModified;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYaw = this.rotationYaw;
      if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
         this.worldObj.theProfiler.startSection("portal");
         MinecraftServer var2 = ((WorldServer)this.worldObj).getMinecraftServer();
         int var3 = this.getMaxInPortalTime();
         if (this.inPortal) {
            if (var2.getAllowNether()) {
               if (this.ridingEntity == null && this.portalCounter++ >= var3) {
                  this.portalCounter = var3;
                  this.timeUntilPortal = this.getPortalCooldown();
                  byte var4;
                  if (this.worldObj.provider.getDimensionId() == -1) {
                     var4 = 0;
                  } else {
                     var4 = -1;
                  }

                  this.travelToDimension(var4);
               }

               this.inPortal = false;
            }
         } else {
            if (this.portalCounter > 0) {
               this.portalCounter -= 4;
            }

            if (this.portalCounter < 0) {
               this.portalCounter = 0;
            }
         }

         if (this.timeUntilPortal > 0) {
            --this.timeUntilPortal;
         }

         this.worldObj.theProfiler.endSection();
      }

      this.spawnRunningParticles();
      if (ProtocolVersionUtil.isAtLeast1_13()) {
         this.worldObj.handleMaterialAcceleration(this.boundingBox.D(0.001, 0.001, 0.001), Material.lava, this);
      }

      this.handleWaterMovement();
      if (this.worldObj.isRemote) {
         this.fire = 0;
      } else if (this.fire > 0) {
         if (this.isImmuneToFire) {
            this.fire -= 4;
            if (this.fire < 0) {
               this.fire = 0;
            }
         } else {
            if (this.fire % 20 == 0) {
               this.attackEntityFrom(DamageSource.onFire, 1.0F);
            }

            --this.fire;
         }
      }

      if (this.isInLava()) {
         this.setOnFireFromLava();
         this.fallDistance *= 0.5F;
      }

      if (this.posY < (double)-64.0F) {
         this.kill();
      }

      if (!this.worldObj.isRemote) {
         this.setFlag(0, this.fire > 0);
      }

      this.firstUpdate = false;
      this.worldObj.theProfiler.endSection();
   }

   public int getMaxInPortalTime() {
      return 0;
   }

   public void setOnFireFromLava() {
      if (!this.isImmuneToFire) {
         this.attackEntityFrom(DamageSource.lava, 4.0F);
         this.setFire(15);
      }

   }

   public void setFire(int var1) {
      int var2 = var1 * 20;
      var2 = EnchantmentProtection.getFireTimeForEntity(this, var2);
      if (this.fire < var2) {
         this.fire = var2;
      }

   }

   public void extinguish() {
      this.fire = 0;
   }

   public void kill() {
      this.setDead();
   }

   public boolean isOffsetPositionInLiquid(double var1, double var3, double var5) {
      AxisAlignedBB var7 = this.getEntityBoundingBox().offset(var1, var3, var5);
      return this.isLiquidPresentInAABB(var7);
   }

   public boolean isLiquidPresentInAABB(AxisAlignedBB var1) {
      return this.worldObj.getCollidingBoundingBoxes(this, var1).isEmpty() && !this.worldObj.isAnyLiquid(var1);
   }

   public float getBlockSpeedFactor() {
      IBlockState var1 = this.worldObj.getBlockState(this.getOnPos(0.2F));
      float var2 = var1.getBlock().Y();
      if (var1.getBlock() != Blocks.water) {
         return (double)var2 == (double)1.0F ? this.worldObj.getBlockState(this.getOnPos(0.500001F)).getBlock().Y() : var2;
      } else {
         return var2;
      }
   }

   public boolean isInputAlignedWith(Vec3 var1) {
      if (MinecraftHolder.mc.thePlayer != null && MinecraftHolder.mc.theWorld.isRemote) {
         float var2 = (RotationUtil.isSilentRotationActive() ? RotationUtil.getAmountArray()[0] : MinecraftHolder.mc.thePlayer.rotationYaw) * ((float)Math.PI / 180F);
         double var3 = (double)MathHelper.sin(var2);
         double var5 = (double)MathHelper.cos(var2);
         double var7 = (double)MinecraftHolder.mc.thePlayer.movementInput.moveForward * var5 - (double)MinecraftHolder.mc.thePlayer.movementInput.moveStrafe * var3;
         double var9 = (double)MinecraftHolder.mc.thePlayer.movementInput.moveStrafe * var5 + (double)MinecraftHolder.mc.thePlayer.movementInput.moveForward * var3;
         double var11 = var7 * var7 + var9 * var9;
         double var13 = var1.xCoord * var1.xCoord + var1.zCoord * var1.zCoord;
         if (var11 >= (double)1.0E-5F && var13 >= (double)1.0E-5F) {
            double var15 = var7 * var1.xCoord + var9 * var1.zCoord;
            double var17 = Math.acos(var15 / Math.sqrt(var11 * var13));
            return var17 < (double)0.13962634F;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public BlockPos getOnPos() {
      return this.getOnPos(0.2F);
   }

   public BlockPos getOnPos(float var1) {
      if (!ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_20) && !this.mainSupportingBlockPos.isEmpty()) {
         BlockPos var2 = (BlockPos)this.mainSupportingBlockPos.get();
         if (var1 <= 1.0E-5F) {
            return var2;
         } else {
            Block var3 = this.worldObj.getBlockState(var2).getBlock();
            return (!(var1 <= 0.5F) || !(var3 instanceof BlockFence)) && !(var3 instanceof BlockWall) && !(var3 instanceof BlockFenceGate) ? new BlockPos(var2.getX(), MathHelper.floorDouble(this.posY - (double)var1), var2.getZ()) : var2;
         }
      } else {
         return new BlockPos(this.posX, this.posY - (double)var1, this.posZ);
      }
   }

   public void moveEntity(double var1, double var3, double var5) {
      if (this.noClip) {
         this.setEntityBoundingBox(this.getEntityBoundingBox().offset(var1, var3, var5));
         this.resetPositionToBB();
      } else {
         this.worldObj.theProfiler.startSection("move");
         double var8 = this.posX;
         double var10 = this.posY;
         double var12 = this.posZ;
         if (this.isInWeb) {
            this.isInWeb = false;
            if (this != Minecraft.getMinecraft().thePlayer || !FastWeb.bypassWebSlowdown) {
               var1 *= (double)0.25F;
               var3 *= (double)0.05F;
               var5 *= (double)0.25F;
               this.motionX = (double)0.0F;
               this.motionY = (double)0.0F;
               this.motionZ = (double)0.0F;
            }
         }

         double var14 = var1;
         double var16 = var3;
         double var18 = var5;
         BooleanEvent var20 = new BooleanEvent();
         var20.fire(false);
         boolean var21 = this.onGround && (this.isSneaking() || var20.isValue()) && this instanceof EntityPlayer;
         if (var21) {
            double var22;
            for(var22 = 0.05; var1 != (double)0.0F && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(var1, (double)-1.0F, (double)0.0F)).isEmpty(); var14 = var1) {
               if (var1 < var22 && var1 >= -var22) {
                  var1 = (double)0.0F;
               } else if (var1 > (double)0.0F) {
                  var1 -= var22;
               } else {
                  var1 += var22;
               }
            }

            for(; var5 != (double)0.0F && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset((double)0.0F, (double)-1.0F, var5)).isEmpty(); var18 = var5) {
               if (var5 < var22 && var5 >= -var22) {
                  var5 = (double)0.0F;
               } else if (var5 > (double)0.0F) {
                  var5 -= var22;
               } else {
                  var5 += var22;
               }
            }

            for(; var1 != (double)0.0F && var5 != (double)0.0F && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().offset(var1, (double)-1.0F, var5)).isEmpty(); var18 = var5) {
               if (var1 < var22 && var1 >= -var22) {
                  var1 = (double)0.0F;
               } else if (var1 > (double)0.0F) {
                  var1 -= var22;
               } else {
                  var1 += var22;
               }

               var14 = var1;
               if (var5 < var22 && var5 >= -var22) {
                  var5 = (double)0.0F;
               } else if (var5 > (double)0.0F) {
                  var5 -= var22;
               } else {
                  var5 += var22;
               }
            }
         }

         List var87 = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(var1, var3, var5));
         AxisAlignedBB var23 = this.getEntityBoundingBox();

         for(AxisAlignedBB var25 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var87)) {
            var3 = var25.X(this.getEntityBoundingBox(), var3);
         }

         this.setEntityBoundingBox(this.getEntityBoundingBox().offset((double)0.0F, var3, (double)0.0F));
         boolean var88 = this.onGround || var16 != var3 && var16 < (double)0.0F;
         if (ProtocolVersionUtil.isNewerThan1_13_2() && Math.abs(var1) < Math.abs(var5)) {
            for(AxisAlignedBB var96 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var87)) {
               var5 = var96.p(this.getEntityBoundingBox(), var5);
            }

            this.setEntityBoundingBox(this.getEntityBoundingBox().offset((double)0.0F, (double)0.0F, var5));

            for(AxisAlignedBB var97 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var87)) {
               var1 = var97.u(this.getEntityBoundingBox(), var1);
            }

            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(var1, (double)0.0F, (double)0.0F));
         } else {
            for(AxisAlignedBB var26 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var87)) {
               var1 = var26.u(this.getEntityBoundingBox(), var1);
            }

            this.setEntityBoundingBox(this.getEntityBoundingBox().offset(var1, (double)0.0F, (double)0.0F));

            for(AxisAlignedBB var95 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var87)) {
               var5 = var95.p(this.getEntityBoundingBox(), var5);
            }

            this.setEntityBoundingBox(this.getEntityBoundingBox().offset((double)0.0F, (double)0.0F, var5));
         }

         if (this.stepHeight > 0.0F && var88 && (var14 != var1 || var18 != var5)) {
            MovementEvent var93 = (MovementEvent)EventBus.getEventForClass(MovementEvent.class);
            if (this == Minecraft.getMinecraft().thePlayer) {
               var93.fire(true, (double)this.stepHeight);
            }

            if (!var93.isCancelled()) {
               double var98 = var1;
               double var28 = var3;
               double var30 = var5;
               AxisAlignedBB var32 = this.getEntityBoundingBox();
               this.setEntityBoundingBox(var23);
               var3 = (double)this.stepHeight;
               List var33 = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(var14, var3, var18));
               AxisAlignedBB var34 = this.getEntityBoundingBox();
               AxisAlignedBB var35 = var34.addCoord(var14, (double)0.0F, var18);
               double var36 = var3;

               for(AxisAlignedBB var39 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var36 = var39.X(var35, var36);
               }

               var34 = var34.offset((double)0.0F, var36, (double)0.0F);
               double var111 = var14;

               for(AxisAlignedBB var41 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var111 = var41.u(var34, var111);
               }

               var34 = var34.offset(var111, (double)0.0F, (double)0.0F);
               double var112 = var18;

               for(AxisAlignedBB var43 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var112 = var43.p(var34, var112);
               }

               var34 = var34.offset((double)0.0F, (double)0.0F, var112);
               AxisAlignedBB var113 = this.getEntityBoundingBox();
               double var117 = var3;

               for(AxisAlignedBB var46 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var117 = var46.X(var113, var117);
               }

               var113 = var113.offset((double)0.0F, var117, (double)0.0F);
               double var118 = var14;

               for(AxisAlignedBB var48 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var118 = var48.u(var113, var118);
               }

               var113 = var113.offset(var118, (double)0.0F, (double)0.0F);
               double var119 = var18;

               for(AxisAlignedBB var50 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var119 = var50.p(var113, var119);
               }

               var113 = var113.offset((double)0.0F, (double)0.0F, var119);
               double var120 = var111 * var111 + var112 * var112;
               double var51 = var118 * var118 + var119 * var119;
               if (var120 > var51) {
                  var1 = var111;
                  var5 = var112;
                  var3 = -var36;
                  this.setEntityBoundingBox(var34);
               } else {
                  var1 = var118;
                  var5 = var119;
                  var3 = -var117;
                  this.setEntityBoundingBox(var113);
               }

               for(AxisAlignedBB var54 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var33)) {
                  var3 = var54.X(this.getEntityBoundingBox(), var3);
               }

               this.setEntityBoundingBox(this.getEntityBoundingBox().offset((double)0.0F, var3, (double)0.0F));
               if (var98 * var98 + var30 * var30 >= var1 * var1 + var5 * var5) {
                  var1 = var98;
                  var3 = var28;
                  var5 = var30;
                  this.setEntityBoundingBox(var32);
                  if (this instanceof EntityPlayerSP && var93.isModified() && var93.getVal() > (double)0.0F && var88 && (var14 != var98 || var18 != var30)) {
                     AxisAlignedBB var59 = this.getEntityBoundingBox();
                     this.setEntityBoundingBox(var23);
                     var3 = var93.getVal();
                     List var60 = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().addCoord(var14, var3, var18));
                     AxisAlignedBB var61 = this.getEntityBoundingBox();
                     AxisAlignedBB var62 = var61.addCoord(var14, (double)0.0F, var18);
                     double var63 = var3;

                     for(AxisAlignedBB var66 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var63 = var66.X(var62, var63);
                     }

                     var61 = var61.offset((double)0.0F, var63, (double)0.0F);
                     double var124 = var14;

                     for(AxisAlignedBB var68 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var124 = var68.u(var61, var124);
                     }

                     var61 = var61.offset(var124, (double)0.0F, (double)0.0F);
                     double var125 = var18;

                     for(AxisAlignedBB var70 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var125 = var70.p(var61, var125);
                     }

                     var61 = var61.offset((double)0.0F, (double)0.0F, var125);
                     AxisAlignedBB var126 = this.getEntityBoundingBox();
                     double var130 = var3;

                     for(AxisAlignedBB var73 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var130 = var73.X(var126, var130);
                     }

                     var126 = var126.offset((double)0.0F, var130, (double)0.0F);
                     double var131 = var14;

                     for(AxisAlignedBB var75 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var131 = var75.u(var126, var131);
                     }

                     var126 = var126.offset(var131, (double)0.0F, (double)0.0F);
                     double var132 = var18;

                     for(AxisAlignedBB var77 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var132 = var77.p(var126, var132);
                     }

                     var126 = var126.offset((double)0.0F, (double)0.0F, var132);
                     double var133 = var124 * var124 + var125 * var125;
                     double var78 = var131 * var131 + var132 * var132;
                     double var80;
                     if (var133 > var78) {
                        var1 = var124;
                        var5 = var125;
                        var3 = -var63;
                        var80 = var3;
                        this.setEntityBoundingBox(var61);
                     } else {
                        var1 = var131;
                        var5 = var132;
                        var3 = -var130;
                        var80 = var3;
                        this.setEntityBoundingBox(var126);
                     }

                     for(AxisAlignedBB var83 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var60)) {
                        var3 = var83.X(this.getEntityBoundingBox(), var3);
                     }

                     this.setEntityBoundingBox(this.getEntityBoundingBox().offset((double)0.0F, var3, (double)0.0F));
                     if (var98 * var98 + var30 * var30 >= var1 * var1 + var5 * var5) {
                        var1 = var98;
                        var3 = var28;
                        var5 = var30;
                        this.setEntityBoundingBox(var59);
                     } else {
                        KillAura var134 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
                        if (var134.isEnabled() && var134.hasCritTarget()) {
                           if (this == Minecraft.getMinecraft().thePlayer && KillAura.critJumpTicks == -2 && var134.isEnabled()) {
                              KillAura.critJumpTicks = KillAura.jumpRequested ? 2 : 1;
                              KillAura.critJumpActive = true;
                              var1 = var98;
                              var3 = var28;
                              var5 = var30;
                              this.setEntityBoundingBox(var59);
                           }
                        } else if (this == Minecraft.getMinecraft().thePlayer) {
                           var93.fire(false, (double)this.stepHeight, var3 - var80);
                           if (KillAura.critJumpActive) {
                              KillAura.critJumpActive = false;
                           }
                        }
                     }
                  }
               }
            }
         }

         this.worldObj.theProfiler.endSection();
         this.worldObj.theProfiler.startSection("rest");
         this.resetPositionToBB();
         this.isCollidedHorizontally = var14 != var1 || var18 != var5;
         this.isCollidedVertically = var16 != var3;
         this.onGround = this.isCollidedVertically && var16 < (double)0.0F;
         this.isCollided = this.isCollidedHorizontally || this.isCollidedVertically;
         if (this.isCollidedHorizontally) {
            ViaVersionFix.setCollisionAligned(this.isInputAlignedWith(new Vec3(var14, var16, var18)));
         } else {
            ViaVersionFix.setCollisionAligned(false);
         }

         int var94 = MathHelper.floorDouble(this.posX);
         int var99 = MathHelper.floorDouble(this.posY - (double)0.2F);
         int var27 = MathHelper.floorDouble(this.posZ);
         BlockPos var100 = this.getOnPos();
         Block var29 = this.worldObj.getBlockState(var100).getBlock();
         if (var29.getMaterial() == Material.air) {
            Block var101 = this.worldObj.getBlockState(var100.down()).getBlock();
            if (var101 instanceof BlockFence || var101 instanceof BlockWall || var101 instanceof BlockFenceGate) {
               var29 = var101;
               var100 = var100.down();
            }
         }

         this.updateFallState(var3, this.onGround, var29, var100);
         this.updateFallState(var3, this.onGround, var29, var100);
         if (var14 != var1) {
            this.motionX = (double)0.0F;
         }

         if (var18 != var5) {
            this.motionZ = (double)0.0F;
         }

         if (var16 != var3) {
            var29.onLanded(this.worldObj, this);
         }

         if (this.canTriggerWalking() && !var21 && this.ridingEntity == null) {
            double var102 = this.posX - var8;
            double var104 = this.posY - var10;
            double var109 = this.posZ - var12;
            if (var29 != Blocks.ladder) {
               var104 = (double)0.0F;
            }

            if (var29 != null && this.onGround) {
               var29.onEntityCollidedWithBlock(this.worldObj, var100, this);
            }

            this.distanceWalkedModified = (float)((double)this.distanceWalkedModified + (double)MathHelper.sqrt_double(var102 * var102 + var109 * var109) * 0.6);
            this.distanceWalkedOnStepModified = (float)((double)this.distanceWalkedOnStepModified + (double)MathHelper.sqrt_double(var102 * var102 + var104 * var104 + var109 * var109) * 0.6);
            if (this.distanceWalkedOnStepModified > (float)this.nextStepDistance && var29.getMaterial() != Material.air) {
               this.nextStepDistance = (int)this.distanceWalkedOnStepModified + 1;
               if (this.isInWater()) {
                  float var110 = MathHelper.sqrt_double(this.motionX * this.motionX * (double)0.2F + this.motionY * this.motionY + this.motionZ * this.motionZ * (double)0.2F) * 0.35F;
                  if (var110 > 1.0F) {
                     var110 = 1.0F;
                  }

                  this.playSound(this.getSwimSound(), var110, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
               }

               this.playStepSound(var100, var29);
            }
         }

         try {
            this.doBlockCollisions();
         } catch (Throwable var84) {
            CrashReport var31 = CrashReport.makeCrashReport(var84, "Checking entity block collision");
            CrashReportCategory var105 = var31.makeCategory("Entity being checked for collision");
            this.addEntityCrashInfo(var105);
            throw new ReportedException(var31);
         }

         if (ProtocolVersionUtil.isAtLeast1_16()) {
            this.setVelocity(this.getVelocityVector().O((double)this.getBlockSpeedFactor(), (double)1.0F, (double)this.getBlockSpeedFactor()).xCoord, this.getVelocityVector().O((double)this.getBlockSpeedFactor(), (double)1.0F, (double)this.getBlockSpeedFactor()).yCoord, this.getVelocityVector().O((double)this.getBlockSpeedFactor(), (double)1.0F, (double)this.getBlockSpeedFactor()).zCoord);
         }

         boolean var103 = this.isWet();
         if (this.worldObj.isFlammableWithin(this.getEntityBoundingBox().D(0.001, 0.001, 0.001))) {
            this.dealFireDamage(1);
            if (!var103) {
               ++this.fire;
               if (this.fire == 0) {
                  this.setFire(8);
               }
            }
         } else if (this.fire <= 0) {
            this.fire = -this.fireResistance;
         }

         if (var103 && this.fire > 0) {
            this.playSound("random.fizz", 0.7F, 1.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
            this.fire = -this.fireResistance;
         }

         this.worldObj.theProfiler.endSection();
      }

   }

   public void resetPositionToBB() {
      this.posX = (this.getEntityBoundingBox().minX + this.getEntityBoundingBox().maxX) / (double)2.0F;
      this.posY = this.getEntityBoundingBox().minY;
      this.posZ = (this.getEntityBoundingBox().minZ + this.getEntityBoundingBox().maxZ) / (double)2.0F;
   }

   public String getSwimSound() {
      return "game.neutral.swim";
   }

   public void doBlockCollisions() {
      BlockPos var2 = new BlockPos(this.getEntityBoundingBox().minX + 0.001, this.getEntityBoundingBox().minY + 0.001, this.getEntityBoundingBox().minZ + 0.001);
      BlockPos var3 = new BlockPos(this.getEntityBoundingBox().maxX - 0.001, this.getEntityBoundingBox().maxY - 0.001, this.getEntityBoundingBox().maxZ - 0.001);
      if (this.worldObj.isAreaLoaded(var2, var3)) {
         for(int var4 = var2.getX(); var4 <= var3.getX(); ++var4) {
            for(int var5 = var2.getY(); var5 <= var3.getY(); ++var5) {
               for(int var6 = var2.getZ(); var6 <= var3.getZ(); ++var6) {
                  BlockPos var7 = new BlockPos(var4, var5, var6);
                  IBlockState var8 = this.worldObj.getBlockState(var7);

                  try {
                     var8.getBlock().onEntityCollidedWithBlock(this.worldObj, var7, var8, this);
                  } catch (Throwable var12) {
                     CrashReport var10 = CrashReport.makeCrashReport(var12, "Colliding entity with block");
                     CrashReportCategory var11 = var10.makeCategory("Block being collided with");
                     CrashReportCategory.addBlockInfo(var11, var7, var8);
                     throw new ReportedException(var10);
                  }
               }
            }
         }
      }

   }

   public void playStepSound(BlockPos var1, Block var2) {
      Block$SoundType var4 = var2.stepSound;
      if (this.worldObj.getBlockState(var1.up()).getBlock() == Blocks.snow_layer) {
         var4 = Blocks.snow_layer.stepSound;
         this.playSound(var4.getStepSound(), var4.v() * 0.15F, var4.M());
      } else if (!var2.getMaterial().isLiquid()) {
         this.playSound(var4.getStepSound(), var4.v() * 0.15F, var4.M());
      }

   }

   public void playSound(String var1, float var2, float var3) {
      if (!this.isSilent()) {
         this.worldObj.playSoundAtEntity(this, var1, var2, var3);
      }

   }

   public boolean isSilent() {
      return this.dataWatcher.getWatchableObjectByte(4) == 1;
   }

   public void setSilent(boolean var1) {
      this.dataWatcher.updateObject(4, (byte)(var1 ? 1 : 0));
   }

   public boolean canTriggerWalking() {
      return true;
   }

   public void updateFallState(double var1, boolean var3, Block var4, BlockPos var5) {
      if (var3) {
         if (this.fallDistance > 0.0F) {
            if (var4 != null) {
               var4.onFallenUpon(this.worldObj, var5, this, this.fallDistance);
            } else {
               this.fall(this.fallDistance, 1.0F);
            }

            this.fallDistance = 0.0F;
         }
      } else if (var1 < (double)0.0F) {
         this.fallDistance = (float)((double)this.fallDistance - var1);
      }

   }

   public AxisAlignedBB getCollisionBoundingBox() {
      return null;
   }

   public void dealFireDamage(int var1) {
      if (!this.isImmuneToFire) {
         this.attackEntityFrom(DamageSource.inFire, (float)var1);
      }

   }

   public final boolean isImmuneToFire() {
      return this.isImmuneToFire;
   }

   public void fall(float var1, float var2) {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.fall(var1, var2);
      }

   }

   public boolean isWet() {
      return this.inWater || this.worldObj.isRainingAt(new BlockPos(this.posX, this.posY, this.posZ)) || this.worldObj.isRainingAt(new BlockPos(this.posX, this.posY + (double)this.height, this.posZ));
   }

   public boolean isInWater() {
      return this.inWater;
   }

   public boolean handleWaterMovement() {
      if (this.worldObj.handleMaterialAcceleration(this.getEntityBoundingBox().p((double)0.0F, ProtocolVersionUtil.isOlderThan1_13() ? (double)-0.4F : (double)0.0F, (double)0.0F).D(0.001, 0.001, 0.001), Material.water, this)) {
         if (!this.inWater && !this.firstUpdate) {
            this.resetHeight();
         }

         this.fallDistance = 0.0F;
         this.inWater = true;
         this.fire = 0;
      } else {
         this.inWater = false;
      }

      return this.inWater;
   }

   public void resetHeight() {
      float var2 = MathHelper.sqrt_double(this.motionX * this.motionX * (double)0.2F + this.motionY * this.motionY + this.motionZ * this.motionZ * (double)0.2F) * 0.2F;
      if (var2 > 1.0F) {
         var2 = 1.0F;
      }

      this.playSound(this.getSplashSound(), var2, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
      float var3 = (float)MathHelper.floorDouble(this.getEntityBoundingBox().minY);

      for(int var4 = 0; (float)var4 < 1.0F + this.width * 20.0F; ++var4) {
         float var5 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
         float var6 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
         this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (double)var5, (double)(var3 + 1.0F), this.posZ + (double)var6, this.motionX, this.motionY - (double)(this.rand.nextFloat() * 0.2F), this.motionZ, new int[0]);
      }

      for(int var7 = 0; (float)var7 < 1.0F + this.width * 20.0F; ++var7) {
         float var8 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
         float var9 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
         this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, this.posX + (double)var8, (double)(var3 + 1.0F), this.posZ + (double)var9, this.motionX, this.motionY, this.motionZ, new int[0]);
      }

   }

   public void spawnRunningParticles() {
      if (this.isSprinting() && !this.isInWater()) {
         this.createRunningParticles();
      }

   }

   public void createRunningParticles() {
      int var1 = MathHelper.floorDouble(this.posX);
      int var2 = MathHelper.floorDouble(this.posY - (double)0.2F);
      int var3 = MathHelper.floorDouble(this.posZ);
      BlockPos var4 = new BlockPos(var1, var2, var3);
      IBlockState var5 = this.worldObj.getBlockState(var4);
      Block var6 = var5.getBlock();
      if (var6.getRenderType() != -1) {
         this.worldObj.spawnParticle(EnumParticleTypes.BLOCK_CRACK, this.posX + ((double)this.rand.nextFloat() - (double)0.5F) * (double)this.width, this.getEntityBoundingBox().minY + 0.1, this.posZ + ((double)this.rand.nextFloat() - (double)0.5F) * (double)this.width, -this.motionX * (double)4.0F, (double)1.5F, -this.motionZ * (double)4.0F, new int[]{Block.getStateId(var5)});
      }

   }

   public String getSplashSound() {
      return "game.neutral.swim.splash";
   }

   public boolean isInsideOfMaterial(Material var1) {
      double var2 = this.posY + (double)this.getEyeHeight();
      BlockPos var4 = new BlockPos(this.posX, var2, this.posZ);
      IBlockState var5 = this.worldObj.getBlockState(var4);
      Block var6 = var5.getBlock();
      if (var6.getMaterial() == var1) {
         float var7 = BlockLiquid.getLiquidHeightPercent(var5.getBlock().getMetaFromState(var5)) - 0.11111111F;
         float var8 = (float)(var4.getY() + 1) - var7;
         boolean var9 = var2 < (double)var8;
         return !var9 && this instanceof EntityPlayer ? false : var9;
      } else {
         return false;
      }
   }

   public boolean isInLava() {
      return ProtocolVersionUtil.isOlderThan1_13() ? this.worldObj.isAABBInMaterial(this.getEntityBoundingBox().p((double)-0.1F, (double)-0.4F, (double)-0.1F), Material.lava) : !this.firstUpdate && ViaVersionFix.getVal() > (double)0.0F;
   }

   public void moveFlying(float var1, float var2, float var3) {
      boolean var5 = this == Minecraft.getMinecraft().thePlayer;
      float var6 = this.rotationYaw;
      boolean var7 = ProtocolVersionUtil.isAtLeast1_14();
      if (var7 && !this.onGround && ProtocolVersionUtil.isAtLeast1_14() && !this.isInWater() && !this.isInLava() && Minecraft.getMinecraft().thePlayer != null) {
         var3 = Minecraft.getMinecraft().thePlayer.capabilities.isFlying ? (this.isSprinting() ? 0.1F : 0.05F) : (this.isSprinting() ? 0.025999999F : 0.02F);
      }

      if (var5 && Minecraft.getMinecraft().thePlayer != null) {
         StrafeEvent var8 = (StrafeEvent)EventBus.getEventForClass(StrafeEvent.class);
         var8.dispatch(var1, var2, var3, this.rotationYaw);
         var2 = var8.getAmount_2();
         var1 = var8.getAmount();
         var3 = var8.getAmount_3();
         var6 = var8.getAmount_4();
      }

      if (var7) {
         float var15 = var1 * var1 + var2 * var2;
         if (var15 >= 1.0E-7F) {
            if (var15 > 1.0F) {
               float var9 = (float)Math.sqrt((double)var15);
               if (var9 < 1.0E-4F) {
                  var1 = 0.0F;
                  var2 = 0.0F;
               } else {
                  var1 /= var9;
                  var2 /= var9;
               }
            }

            float var19 = var1 * var3;
            float var10 = var2 * var3;
            float var11 = MathHelper.sin(var6 * ((float)Math.PI / 180F));
            float var12 = MathHelper.cos(var6 * ((float)Math.PI / 180F));
            this.motionX += (double)(var19 * var12 - var10 * var11);
            this.motionZ += (double)(var10 * var12 + var19 * var11);
         }
      } else {
         float var16 = var1 * var1 + var2 * var2;
         if (var16 >= 1.0E-4F) {
            var16 = MathHelper.sqrt_float(var16);
            if (var16 < 1.0F) {
               var16 = 1.0F;
            }

            var16 = var3 / var16;
            var1 *= var16;
            var2 *= var16;
            float var20 = MathHelper.sin(var6 * (float)Math.PI / 180.0F);
            float var21 = MathHelper.cos(var6 * (float)Math.PI / 180.0F);
            this.motionX += (double)(var1 * var21 - var2 * var20);
            this.motionZ += (double)(var2 * var21 + var1 * var20);
         }
      }

   }

   public int getBrightnessForRender(float var1) {
      BlockPos var2 = new BlockPos(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
      return this.worldObj.isBlockLoaded(var2) ? this.worldObj.getCombinedLight(var2, 0) : 0;
   }

   public float getBrightness(float var1) {
      BlockPos var2 = new BlockPos(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
      return this.worldObj.isBlockLoaded(var2) ? this.worldObj.getLightBrightness(var2) : 0.0F;
   }

   public void setWorld(World var1) {
      this.worldObj = var1;
   }

   public void setPositionAndRotation(double var1, double var3, double var5, float var7, float var8) {
      this.prevPosX = this.posX = var1;
      this.prevPosY = this.posY = var3;
      this.prevPosZ = this.posZ = var5;
      this.prevRotationYaw = this.rotationYaw = var7;
      this.prevRotationPitch = this.rotationPitch = var8;
      double var9 = (double)(this.prevRotationYaw - var7);
      if (var9 < (double)-180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      if (var9 >= (double)180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      this.setPosition(this.posX, this.posY, this.posZ);
      this.setRotation(var7, var8);
   }

   public void moveToBlockPosAndAngles(BlockPos var1, float var2, float var3) {
      this.setLocationAndAngles((double)var1.getX() + (double)0.5F, (double)var1.getY(), (double)var1.getZ() + (double)0.5F, var2, var3);
   }

   public void setLocationAndAngles(double var1, double var3, double var5, float var7, float var8) {
      this.lastTickPosX = this.prevPosX = this.posX = var1;
      this.lastTickPosY = this.prevPosY = this.posY = var3;
      this.lastTickPosZ = this.prevPosZ = this.posZ = var5;
      this.rotationYaw = var7;
      this.rotationPitch = var8;
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   public float getDistanceToEntity(Entity var1) {
      float var2 = (float)(this.posX - var1.posX);
      float var3 = (float)(this.posY - var1.posY);
      float var4 = (float)(this.posZ - var1.posZ);
      return MathHelper.sqrt_float(var2 * var2 + var3 * var3 + var4 * var4);
   }

   public float getHorizontalDistanceToEntity(Entity var1) {
      float var2 = (float)(this.posX - var1.posX);
      float var3 = (float)(this.posZ - var1.posZ);
      return MathHelper.sqrt_float(var2 * var2 + var3 * var3);
   }

   public double getDistanceSq(double var1, double var3, double var5) {
      double var7 = this.posX - var1;
      double var9 = this.posY - var3;
      double var11 = this.posZ - var5;
      return var7 * var7 + var9 * var9 + var11 * var11;
   }

   public double getDistanceSq(BlockPos var1) {
      return var1.X(this.posX, this.posY, this.posZ);
   }

   public double getDistanceSqToCenter(BlockPos var1) {
      return var1.distanceSqToCenter(this.posX, this.posY, this.posZ);
   }

   public double getDistance(double var1, double var3, double var5) {
      double var7 = this.posX - var1;
      double var9 = this.posY - var3;
      double var11 = this.posZ - var5;
      return (double)MathHelper.sqrt_double(var7 * var7 + var9 * var9 + var11 * var11);
   }

   public double getDistanceSqToEntity(Entity var1) {
      double var2 = this.posX - var1.posX;
      double var4 = this.posY - var1.posY;
      double var6 = this.posZ - var1.posZ;
      return var2 * var2 + var4 * var4 + var6 * var6;
   }

   public void onCollideWithPlayer(EntityPlayer var1) {
   }

   public void applyEntityCollision(Entity var1) {
      if (var1.riddenByEntity != this && var1.ridingEntity != this && !var1.noClip && !this.noClip) {
         double var2 = var1.posX - this.posX;
         double var4 = var1.posZ - this.posZ;
         double var6 = MathHelper.abs_max(var2, var4);
         if (var6 >= (double)0.01F) {
            var6 = (double)MathHelper.sqrt_double(var6);
            var2 /= var6;
            var4 /= var6;
            double var8 = (double)1.0F / var6;
            if (var8 > (double)1.0F) {
               var8 = (double)1.0F;
            }

            var2 *= var8;
            var4 *= var8;
            var2 *= (double)0.05F;
            var4 *= (double)0.05F;
            var2 *= (double)(1.0F - this.entityCollisionReduction);
            var4 *= (double)(1.0F - this.entityCollisionReduction);
            if (this.riddenByEntity == null) {
               this.addVelocity(-var2, (double)0.0F, -var4);
            }

            if (var1.riddenByEntity == null) {
               var1.addVelocity(var2, (double)0.0F, var4);
            }
         }
      }

   }

   public void addVelocity(double var1, double var3, double var5) {
      this.motionX += var1;
      this.motionY += var3;
      this.motionZ += var5;
      this.isAirBorne = true;
   }

   public void setBeenAttacked() {
      this.velocityChanged = true;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else {
         this.setBeenAttacked();
         return false;
      }
   }

   public Vec3 getLook(float var1) {
      if (this == MinecraftHolder.mc.thePlayer) {
         AimEvent var5 = new AimEvent();
         var5.fire(this.rotationYaw, this.rotationPitch, this.prevRotationYaw, this.prevRotationPitch);
         if (var1 == 1.0F) {
            return this.getVectorForRotation(var5.getAmount_2(), var5.getAmount());
         } else {
            float var6 = this.prevRotationPitch + (var5.getAmount_2() - var5.getAmount_4()) * var1;
            float var4 = this.prevRotationYaw + (var5.getAmount() - var5.getAmount_3()) * var1;
            return this.getVectorForRotation(var6, var4);
         }
      } else if (var1 == 1.0F) {
         return this.getVectorForRotation(this.rotationPitch, this.rotationYaw);
      } else {
         float var2 = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * var1;
         float var3 = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * var1;
         return this.getVectorForRotation(var2, var3);
      }
   }

   public final Vec3 getVectorForRotation(float var1, float var2) {
      float var3 = MathHelper.cos(-var2 * ((float)Math.PI / 180F) - (float)Math.PI);
      float var4 = MathHelper.sin(-var2 * ((float)Math.PI / 180F) - (float)Math.PI);
      float var5 = -MathHelper.cos(-var1 * ((float)Math.PI / 180F));
      float var6 = MathHelper.sin(-var1 * ((float)Math.PI / 180F));
      return new Vec3((double)(var4 * var5), (double)var6, (double)(var3 * var5));
   }

   public Vec3 getPositionEyes(float var1) {
      if (var1 == 1.0F) {
         return new Vec3(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
      } else {
         double var2 = this.prevPosX + (this.posX - this.prevPosX) * (double)var1;
         double var4 = this.prevPosY + (this.posY - this.prevPosY) * (double)var1 + (double)this.getEyeHeight();
         double var6 = this.prevPosZ + (this.posZ - this.prevPosZ) * (double)var1;
         return new Vec3(var2, var4, var6);
      }
   }

   public MovingObjectPosition rayTrace(double var1, float var3) {
      Vec3 var4 = this.getPositionEyes(var3);
      Vec3 var5 = this.getLook(var3);
      Vec3 var6 = var4.addVector(var5.xCoord * var1, var5.yCoord * var1, var5.zCoord * var1);
      return this.worldObj.rayTraceBlocks(var4, var6, false, false, true);
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean canBePushed() {
      return false;
   }

   public void addToPlayerScore(Entity var1, int var2) {
   }

   public boolean isInRangeToRender3d(double var1, double var3, double var5) {
      double var7 = this.posX - var1;
      double var9 = this.posY - var3;
      double var11 = this.posZ - var5;
      double var13 = var7 * var7 + var9 * var9 + var11 * var11;
      return this.isInRangeToRenderDist(var13);
   }

   public boolean isInRangeToRenderDist(double var1) {
      double var3 = this.getEntityBoundingBox().getAverageEdgeLength();
      if (Double.isNaN(var3)) {
         var3 = (double)1.0F;
      }

      var3 = var3 * (double)64.0F * this.renderDistanceWeight;
      return var1 < var3 * var3;
   }

   public boolean writeMountToNBT(NBTTagCompound var1) {
      String var2 = this.getEntityString();
      if (!this.isDead && var2 != null) {
         var1.setString("id", var2);
         this.writeToNBT(var1);
         return true;
      } else {
         return false;
      }
   }

   public boolean writeToNBTOptional(NBTTagCompound var1) {
      String var2 = this.getEntityString();
      if (!this.isDead && var2 != null && this.riddenByEntity == null) {
         var1.setString("id", var2);
         this.writeToNBT(var1);
         return true;
      } else {
         return false;
      }
   }

   public void writeToNBT(NBTTagCompound var1) {
      try {
         var1.setTag("Pos", this.newDoubleNBTList(new double[]{this.posX, this.posY, this.posZ}));
         var1.setTag("Motion", this.newDoubleNBTList(new double[]{this.motionX, this.motionY, this.motionZ}));
         var1.setTag("Rotation", this.newFloatNBTList(new float[]{this.rotationYaw, this.rotationPitch}));
         var1.setFloat("FallDistance", this.fallDistance);
         var1.setShort("Fire", (short)this.fire);
         var1.setShort("Air", (short)this.getAir());
         var1.setBoolean("OnGround", this.onGround);
         var1.setInteger("Dimension", this.dimension);
         var1.setBoolean("Invulnerable", this.invulnerable);
         var1.setInteger("PortalCooldown", this.timeUntilPortal);
         var1.setLong("UUIDMost", this.getUniqueID().getMostSignificantBits());
         var1.setLong("UUIDLeast", this.getUniqueID().getLeastSignificantBits());
         if (this.getCustomNameTag() != null && this.getCustomNameTag().length() > 0) {
            var1.setString("CustomName", this.getCustomNameTag());
            var1.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
         }

         this.cmdResultStats.writeStatsToNBT(var1);
         if (this.isSilent()) {
            var1.setBoolean("Silent", this.isSilent());
         }

         this.writeEntityToNBT(var1);
         if (this.ridingEntity != null) {
            NBTTagCompound var2 = new NBTTagCompound();
            if (this.ridingEntity.writeMountToNBT(var2)) {
               var1.setTag("Riding", var2);
            }
         }

      } catch (Throwable var5) {
         CrashReport var3 = CrashReport.makeCrashReport(var5, "Saving entity NBT");
         CrashReportCategory var4 = var3.makeCategory("Entity being saved");
         this.addEntityCrashInfo(var4);
         throw new ReportedException(var3);
      }
   }

   public void readFromNBT(NBTTagCompound var1) {
      try {
         NBTTagList var3 = var1.getTagList("Pos", 6);
         NBTTagList var7 = var1.getTagList("Motion", 6);
         NBTTagList var8 = var1.getTagList("Rotation", 5);
         this.motionX = var7.getDoubleAt(0);
         this.motionY = var7.getDoubleAt(1);
         this.motionZ = var7.getDoubleAt(2);
         if (Math.abs(this.motionX) > (double)10.0F) {
            this.motionX = (double)0.0F;
         }

         if (Math.abs(this.motionY) > (double)10.0F) {
            this.motionY = (double)0.0F;
         }

         if (Math.abs(this.motionZ) > (double)10.0F) {
            this.motionZ = (double)0.0F;
         }

         this.prevPosX = this.lastTickPosX = this.posX = var3.getDoubleAt(0);
         this.prevPosY = this.lastTickPosY = this.posY = var3.getDoubleAt(1);
         this.prevPosZ = this.lastTickPosZ = this.posZ = var3.getDoubleAt(2);
         this.prevRotationYaw = this.rotationYaw = var8.getFloatAt(0);
         this.prevRotationPitch = this.rotationPitch = var8.getFloatAt(1);
         this.setRotationYawHead(this.rotationYaw);
         this.setRenderYawOffset(this.rotationYaw);
         this.fallDistance = var1.getFloat("FallDistance");
         this.fire = var1.getShort("Fire");
         this.setAir(var1.getShort("Air"));
         this.onGround = var1.getBoolean("OnGround");
         this.dimension = var1.getInteger("Dimension");
         this.invulnerable = var1.getBoolean("Invulnerable");
         this.timeUntilPortal = var1.getInteger("PortalCooldown");
         if (var1.hasKey("UUIDMost", 4) && var1.hasKey("UUIDLeast", 4)) {
            this.entityUniqueID = new UUID(var1.getLong("UUIDMost"), var1.getLong("UUIDLeast"));
         } else if (var1.hasKey("UUID", 8)) {
            this.entityUniqueID = UUID.fromString(var1.getString("UUID"));
         }

         this.setPosition(this.posX, this.posY, this.posZ);
         this.setRotation(this.rotationYaw, this.rotationPitch);
         if (var1.hasKey("CustomName", 8) && var1.getString("CustomName").length() > 0) {
            this.setCustomNameTag(var1.getString("CustomName"));
         }

         this.setCustomNameVisible(var1.getBoolean("CustomNameVisible"));
         this.cmdResultStats.readStatsFromNBT(var1);
         this.setSilent(var1.getBoolean("Silent"));
         this.readEntityFromNBT(var1);
         if (this.shouldSetPosAfterLoading()) {
            this.setPosition(this.posX, this.posY, this.posZ);
         }

      } catch (Throwable var6) {
         CrashReport var4 = CrashReport.makeCrashReport(var6, "Loading entity NBT");
         CrashReportCategory var5 = var4.makeCategory("Entity being loaded");
         this.addEntityCrashInfo(var5);
         throw new ReportedException(var4);
      }
   }

   public boolean shouldSetPosAfterLoading() {
      return true;
   }

   public final String getEntityString() {
      return EntityList.getEntityString(this);
   }

   public abstract void readEntityFromNBT(NBTTagCompound var1);

   public abstract void writeEntityToNBT(NBTTagCompound var1);

   public void onChunkLoad() {
   }

   public NBTTagList newDoubleNBTList(double[] var1) {
      NBTTagList var3 = new NBTTagList();

      for(double var7 : var1) {
         var3.appendTag(new NBTTagDouble(var7));
      }

      return var3;
   }

   public NBTTagList newFloatNBTList(float[] var1) {
      NBTTagList var3 = new NBTTagList();

      for(float var7 : var1) {
         var3.appendTag(new NBTTagFloat(var7));
      }

      return var3;
   }

   public EntityItem dropItem(Item var1, int var2) {
      return this.dropItemWithOffset(var1, var2, 0.0F);
   }

   public EntityItem dropItemWithOffset(Item var1, int var2, float var3) {
      return this.entityDropItem(new ItemStack(var1, var2, 0), var3);
   }

   public EntityItem entityDropItem(ItemStack var1, float var2) {
      if (var1.stackSize != 0 && var1.getItem() != null) {
         EntityItem var3 = new EntityItem(this.worldObj, this.posX, this.posY + (double)var2, this.posZ, var1);
         var3.setDefaultPickupDelay();
         this.worldObj.spawnEntityInWorld(var3);
         return var3;
      } else {
         return null;
      }
   }

   public boolean isEntityAlive() {
      return !this.isDead;
   }

   public boolean isEntityInsideOpaqueBlock() {
      if (!this.noClip && !Client.getModuleManager().isClass(Freecam.class) && !Client.getModuleManager().isClass(AntiObby.class)) {
         BlockPos$MutableBlockPos var2 = new BlockPos$MutableBlockPos(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);

         for(int var3 = 0; var3 < 8; ++var3) {
            int var4 = MathHelper.floorDouble(this.posY + (double)(((float)((var3 >> 0) % 2) - 0.5F) * 0.1F) + (double)this.getEyeHeight());
            int var5 = MathHelper.floorDouble(this.posX + (double)(((float)((var3 >> 1) % 2) - 0.5F) * this.width * 0.8F));
            int var6 = MathHelper.floorDouble(this.posZ + (double)(((float)((var3 >> 2) % 2) - 0.5F) * this.width * 0.8F));
            if (var2.getX() != var5 || var2.getY() != var4 || var2.getZ() != var6) {
               var2.set(var5, var4, var6);
               if (this.worldObj.getBlockState(var2).getBlock().isVisuallyOpaque()) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean interactFirst(EntityPlayer var1) {
      return false;
   }

   public AxisAlignedBB getCollisionBox(Entity var1) {
      return null;
   }

   public void updateRidden() {
      if (this.ridingEntity.isDead) {
         this.ridingEntity = null;
      } else {
         this.motionX = (double)0.0F;
         this.motionY = (double)0.0F;
         this.motionZ = (double)0.0F;
         this.onUpdate();
         if (this.ridingEntity != null) {
            this.ridingEntity.updateRiderPosition();
            this.entityRiderYawDelta += (double)(this.ridingEntity.rotationYaw - this.ridingEntity.prevRotationYaw);

            for(this.entityRiderPitchDelta += (double)(this.ridingEntity.rotationPitch - this.ridingEntity.prevRotationPitch); this.entityRiderYawDelta >= (double)180.0F; this.entityRiderYawDelta -= (double)360.0F) {
            }

            while(this.entityRiderYawDelta < (double)-180.0F) {
               this.entityRiderYawDelta += (double)360.0F;
            }

            while(this.entityRiderPitchDelta >= (double)180.0F) {
               this.entityRiderPitchDelta -= (double)360.0F;
            }

            while(this.entityRiderPitchDelta < (double)-180.0F) {
               this.entityRiderPitchDelta += (double)360.0F;
            }

            double var2 = this.entityRiderYawDelta * (double)0.5F;
            double var4 = this.entityRiderPitchDelta * (double)0.5F;
            float var6 = 10.0F;
            if (var2 > (double)var6) {
               var2 = (double)var6;
            }

            if (var2 < (double)(-var6)) {
               var2 = (double)(-var6);
            }

            if (var4 > (double)var6) {
               var4 = (double)var6;
            }

            if (var4 < (double)(-var6)) {
               var4 = (double)(-var6);
            }

            this.entityRiderYawDelta -= var2;
            this.entityRiderPitchDelta -= var4;
         }
      }

   }

   public void updateRiderPosition() {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.setPosition(this.posX, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ);
      }

   }

   public double getYOffset() {
      return (double)0.0F;
   }

   public double getMountedYOffset() {
      return (double)this.height * (double)0.75F;
   }

   public void mountEntity(Entity var1) {
      this.entityRiderPitchDelta = (double)0.0F;
      this.entityRiderYawDelta = (double)0.0F;
      if (var1 == null) {
         if (this.ridingEntity != null) {
            this.setLocationAndAngles(this.ridingEntity.posX, this.ridingEntity.getEntityBoundingBox().minY + (double)this.ridingEntity.height, this.ridingEntity.posZ, this.rotationYaw, this.rotationPitch);
            this.ridingEntity.riddenByEntity = null;
         }

         this.ridingEntity = null;
      } else {
         if (this.ridingEntity != null) {
            this.ridingEntity.riddenByEntity = null;
         }

         if (var1 != null) {
            for(Entity var3 = var1.ridingEntity; var3 != null; var3 = var3.ridingEntity) {
               if (var3 == this) {
                  return;
               }
            }
         }

         this.ridingEntity = var1;
         var1.riddenByEntity = this;
      }

   }

   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      this.setPosition(var1, var3, var5);
      this.setRotation(var7, var8);
      List var12 = this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox().D((double)0.03125F, (double)0.0F, (double)0.03125F));
      if (!var12.isEmpty()) {
         double var13 = (double)0.0F;

         for(AxisAlignedBB var16 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var12)) {
            if (var16.maxY > var13) {
               var13 = var16.maxY;
            }
         }

         var3 += var13 - this.getEntityBoundingBox().minY;
         this.setPosition(var1, var3, var5);
      }

   }

   public float getCollisionBorderSize() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() <= 47 ? 0.1F : 0.0F;
   }

   public Vec3 getLookVec() {
      return null;
   }

   public void setPortal(BlockPos var1) {
      if (this.timeUntilPortal > 0) {
         this.timeUntilPortal = this.getPortalCooldown();
      } else {
         if (!this.worldObj.isRemote && !var1.equals(this.lastPortalPos)) {
            this.lastPortalPos = var1;
            BlockPattern$PatternHelper var3 = Blocks.portal.e(this.worldObj, var1);
            double var4 = var3.e().getAxis() == EnumFacing$Axis.X ? (double)var3.getPos().getZ() : (double)var3.getPos().getX();
            double var6 = var3.e().getAxis() == EnumFacing$Axis.X ? this.posZ : this.posX;
            var6 = Math.abs(MathHelper.inverseLerp(var6 - (double)(var3.e().rotateY().getAxisDirection() == EnumFacing$AxisDirection.NEGATIVE ? 1 : 0), var4, var4 - (double)var3.i()));
            double var8 = MathHelper.inverseLerp(this.posY - (double)1.0F, (double)var3.getPos().getY(), (double)(var3.getPos().getY() - var3.Q()));
            this.lastPortalVec = new Vec3(var6, var8, (double)0.0F);
            this.teleportDirection = var3.e();
         }

         this.inPortal = true;
      }

   }

   public int getPortalCooldown() {
      return 300;
   }

   public Vec3 getVelocityVector() {
      return new Vec3(this.motionX, this.motionY, this.motionZ);
   }

   public void setVelocity(double var1, double var3, double var5) {
      if (this instanceof EntityPlayerSP) {
         VelocityEvent var8 = new VelocityEvent();
         var8.dispatch(var1, var3, var5);
         if (var8.isCancelled()) {
            return;
         }

         this.motionX = var8.getVal();
         this.motionY = var8.getVal_2();
         this.motionZ = var8.getVal_3();
      } else {
         this.motionX = var1;
         this.motionY = var3;
         this.motionZ = var5;
      }

   }

   public void handleStatusUpdate(byte var1) {
   }

   public void performHurtAnimation() {
   }

   public ItemStack[] getInventory() {
      return null;
   }

   public void setCurrentItemOrArmor(int var1, ItemStack var2) {
   }

   public boolean isBurning() {
      boolean var1 = this.worldObj != null && this.worldObj.isRemote;
      return !this.isImmuneToFire && (this.fire > 0 || var1 && this.getFlag(0));
   }

   public boolean isRiding() {
      return this.ridingEntity != null;
   }

   public boolean isSneaking() {
      return this.getFlag(1);
   }

   public void setSneaking(boolean var1) {
      this.setFlag(1, var1);
   }

   public boolean isSprinting() {
      return this.getFlag(3);
   }

   public void setSprinting(boolean var1) {
      this.setFlag(3, var1);
   }

   public boolean isInvisible() {
      return this.getFlag(5);
   }

   public boolean isInvisibleToPlayer(EntityPlayer var1) {
      return var1.isSpectator() ? false : this.isInvisible();
   }

   public void setInvisible(boolean var1) {
      this.setFlag(5, var1);
   }

   public boolean isEating() {
      return this.getFlag(4);
   }

   public void setEating(boolean var1) {
      this.setFlag(4, var1);
   }

   public boolean getFlag(int var1) {
      return (this.dataWatcher.getWatchableObjectByte(0) & 1 << var1) != 0;
   }

   public void setFlag(int var1, boolean var2) {
      byte var4 = this.dataWatcher.getWatchableObjectByte(0);
      if (var2) {
         this.dataWatcher.updateObject(0, (byte)(var4 | 1 << var1));
      } else {
         this.dataWatcher.updateObject(0, (byte)(var4 & ~(1 << var1)));
      }

   }

   public int getAir() {
      return this.dataWatcher.getWatchableObjectShort(1);
   }

   public void setAir(int var1) {
      this.dataWatcher.updateObject(1, (short)var1);
   }

   public void onStruckByLightning(EntityLightningBolt var1) {
      this.attackEntityFrom(DamageSource.lightningBolt, 5.0F);
      ++this.fire;
      if (this.fire == 0) {
         this.setFire(8);
      }

   }

   public void onKillEntity(EntityLivingBase var1) {
   }

   public boolean pushOutOfBlocks(double var1, double var3, double var5) {
      BlockPos var7 = new BlockPos(var1, var3, var5);
      double var8 = var1 - (double)var7.getX();
      double var10 = var3 - (double)var7.getY();
      double var12 = var5 - (double)var7.getZ();
      List var14 = this.worldObj.getCollisionBoxes(this.getEntityBoundingBox());
      if (var14.isEmpty() && !this.worldObj.isBlockFullCube(var7)) {
         return false;
      } else {
         byte var15 = 3;
         double var16 = (double)9999.0F;
         if (!this.worldObj.isBlockFullCube(var7.west()) && var8 < var16) {
            var16 = var8;
            var15 = 0;
         }

         if (!this.worldObj.isBlockFullCube(var7.east()) && (double)1.0F - var8 < var16) {
            var16 = (double)1.0F - var8;
            var15 = 1;
         }

         if (!this.worldObj.isBlockFullCube(var7.up()) && (double)1.0F - var10 < var16) {
            var16 = (double)1.0F - var10;
            var15 = 3;
         }

         if (!this.worldObj.isBlockFullCube(var7.north()) && var12 < var16) {
            var16 = var12;
            var15 = 4;
         }

         if (!this.worldObj.isBlockFullCube(var7.south()) && (double)1.0F - var12 < var16) {
            var16 = (double)1.0F - var12;
            var15 = 5;
         }

         float var18 = this.rand.nextFloat() * 0.2F + 0.1F;
         if (var15 == 0) {
            this.motionX = (double)(-var18);
         }

         if (var15 == 1) {
            this.motionX = (double)var18;
         }

         if (var15 == 3) {
            this.motionY = (double)var18;
         }

         if (var15 == 4) {
            this.motionZ = (double)(-var18);
         }

         if (var15 == 5) {
            this.motionZ = (double)var18;
         }

         return true;
      }
   }

   public void setInWeb() {
      this.isInWeb = true;
      this.fallDistance = 0.0F;
   }

   public String getName() {
      if (this.hasCustomName()) {
         return this.getCustomNameTag();
      } else {
         String var1 = EntityList.getEntityString(this);
         if (var1 == null) {
            var1 = "generic";
         }

         return StatCollector.translateToLocal("entity." + var1 + ".name");
      }
   }

   public Entity[] getParts() {
      return null;
   }

   public boolean isEntityEqual(Entity var1) {
      return this == var1;
   }

   public float getRotationYawHead() {
      return 0.0F;
   }

   public void setRotationYawHead(float var1) {
   }

   public void setRenderYawOffset(float var1) {
   }

   public boolean canAttackWithItem() {
      return true;
   }

   public boolean hitByEntity(Entity var1) {
      return false;
   }

   public String toString() {
      return String.format("%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]", this.getClass().getSimpleName(), this.getName(), this.entityId, this.worldObj == null ? "~NULL~" : this.worldObj.getWorldInfo().getWorldName(), this.posX, this.posY, this.posZ);
   }

   public boolean isEntityInvulnerable(DamageSource var1) {
      return this.invulnerable && var1 != DamageSource.outOfWorld && !var1.isCreativePlayer();
   }

   public void copyLocationAndAnglesFrom(Entity var1) {
      this.setLocationAndAngles(var1.posX, var1.posY, var1.posZ, var1.rotationYaw, var1.rotationPitch);
   }

   public void copyDataFromOld(Entity var1) {
      NBTTagCompound var2 = new NBTTagCompound();
      var1.writeToNBT(var2);
      this.readFromNBT(var2);
      this.timeUntilPortal = var1.timeUntilPortal;
      this.lastPortalPos = var1.lastPortalPos;
      this.lastPortalVec = var1.lastPortalVec;
      this.teleportDirection = var1.teleportDirection;
   }

   public void travelToDimension(int var1) {
      if (!this.worldObj.isRemote && !this.isDead) {
         this.worldObj.theProfiler.startSection("changeDimension");
         MinecraftServer var2 = MinecraftServer.getServer();
         int var3 = this.dimension;
         WorldServer var4 = var2.worldServerForDimension(var3);
         WorldServer var5 = var2.worldServerForDimension(var1);
         this.dimension = var1;
         if (var3 == 1 && var1 == 1) {
            var5 = var2.worldServerForDimension(0);
            this.dimension = 0;
         }

         this.worldObj.removeEntity(this);
         this.isDead = false;
         this.worldObj.theProfiler.startSection("reposition");
         var2.getConfigurationManager().T(this, var3, var4, var5);
         this.worldObj.theProfiler.endStartSection("reloading");
         Entity var6 = EntityList.createEntityByName(EntityList.getEntityString(this), var5);
         if (var6 != null) {
            var6.copyDataFromOld(this);
            if (var3 == 1 && var1 == 1) {
               BlockPos var7 = this.worldObj.getTopSolidOrLiquidBlock(var5.getSpawnPoint());
               var6.moveToBlockPosAndAngles(var7, var6.rotationYaw, var6.rotationPitch);
            }

            var5.spawnEntityInWorld(var6);
         }

         this.isDead = true;
         this.worldObj.theProfiler.endSection();
         var4.resetUpdateEntityTick();
         var5.resetUpdateEntityTick();
         this.worldObj.theProfiler.endSection();
      }

   }

   public float getExplosionResistance(Explosion var1, World var2, BlockPos var3, IBlockState var4) {
      return var4.getBlock().getExplosionResistance(this);
   }

   public boolean verifyExplosion(Explosion var1, World var2, BlockPos var3, IBlockState var4, float var5) {
      return true;
   }

   public int getMaxFallHeight() {
      return 3;
   }

   public Vec3 getLastPortalVec() {
      return this.lastPortalVec;
   }

   public EnumFacing getTeleportDirection() {
      return this.teleportDirection;
   }

   public boolean doesEntityNotTriggerPressurePlate() {
      return false;
   }

   public void addEntityCrashInfo(CrashReportCategory var1) {
      var1.addCrashSectionCallable("Entity Type", new Entity$1(this));
      var1.addCrashSection("Entity ID", this.entityId);
      var1.addCrashSectionCallable("Entity Name", new Entity$2(this));
      var1.addCrashSection("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.posX, this.posY, this.posZ));
      var1.addCrashSection("Entity's Block location", CrashReportCategory.getCoordinateInfo((double)MathHelper.floorDouble(this.posX), (double)MathHelper.floorDouble(this.posY), (double)MathHelper.floorDouble(this.posZ)));
      var1.addCrashSection("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.motionX, this.motionY, this.motionZ));
      var1.addCrashSectionCallable("Entity's Rider", new Entity$3(this));
      var1.addCrashSectionCallable("Entity's Vehicle", new Entity$4(this));
   }

   public boolean canRenderOnFire() {
      return this.isBurning();
   }

   public UUID getUniqueID() {
      return this.entityUniqueID;
   }

   public boolean isPushedByWater() {
      return true;
   }

   public IChatComponent getDisplayName() {
      ChatComponentText var1 = new ChatComponentText(this.getName());
      var1.getChatStyle().setChatHoverEvent(this.getHoverEvent());
      var1.getChatStyle().setInsertion(this.getUniqueID().toString());
      return var1;
   }

   public void setCustomNameTag(String var1) {
      this.dataWatcher.updateObject(2, var1);
   }

   public String getCustomNameTag() {
      return this.dataWatcher.getWatchableObjectString(2);
   }

   public boolean hasCustomName() {
      return this.dataWatcher.getWatchableObjectString(2).length() > 0;
   }

   public void setCustomNameVisible(boolean var1) {
      this.dataWatcher.updateObject(3, (byte)(var1 ? 1 : 0));
   }

   public boolean getAlwaysRenderNameTag() {
      return this.dataWatcher.getWatchableObjectByte(3) == 1;
   }

   public void setPositionAndUpdate(double var1, double var3, double var5) {
      this.setLocationAndAngles(var1, var3, var5, this.rotationYaw, this.rotationPitch);
   }

   public boolean getAlwaysRenderNameTagForRender() {
      return this.getAlwaysRenderNameTag();
   }

   public void onDataWatcherUpdate(int var1) {
   }

   public EnumFacing getHorizontalFacing() {
      return EnumFacing.getHorizontal(MathHelper.floorDouble((double)(this.rotationYaw * 4.0F / 360.0F) + (double)0.5F) & 3);
   }

   public HoverEvent getHoverEvent() {
      NBTTagCompound var1 = new NBTTagCompound();
      String var2 = EntityList.getEntityString(this);
      var1.setString("id", this.getUniqueID().toString());
      if (var2 != null) {
         var1.setString("type", var2);
      }

      var1.setString("name", this.getName());
      return new HoverEvent(HoverEvent$Action.SHOW_ENTITY, new ChatComponentText(var1.toString()));
   }

   public boolean isSpectatedByPlayer(EntityPlayerMP var1) {
      return true;
   }

   public AxisAlignedBB getEntityBoundingBox() {
      return this.boundingBox;
   }

   public void setEntityBoundingBox(AxisAlignedBB var1) {
      this.boundingBox = var1;
   }

   public float getEyeHeight() {
      return this.height * 0.85F;
   }

   public boolean isOutsideBorder() {
      return this.isOutsideBorder;
   }

   public void setOutsideBorder(boolean var1) {
      this.isOutsideBorder = var1;
   }

   public boolean replaceItemInInventory(int var1, ItemStack var2) {
      return false;
   }

   public void addChatMessage(IChatComponent var1) {
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return true;
   }

   public BlockPos getPosition() {
      return new BlockPos(this.posX, this.posY + (double)0.5F, this.posZ);
   }

   public Vec3 getPositionVector() {
      return new Vec3(this.posX, this.posY, this.posZ);
   }

   public World getEntityWorld() {
      return this.worldObj;
   }

   public Entity getCommandSenderEntity() {
      return this;
   }

   public boolean sendCommandFeedback() {
      return false;
   }

   public void setCommandStat(CommandResultStats$Type var1, int var2) {
      this.cmdResultStats.setCommandStatScore(this, var1, var2);
   }

   public CommandResultStats getCommandStats() {
      return this.cmdResultStats;
   }

   public void setCommandStats(Entity var1) {
      this.cmdResultStats.addAllStats(var1.getCommandStats());
   }

   public NBTTagCompound getNBTTagCompound() {
      return null;
   }

   public void clientUpdateEntityNBT(NBTTagCompound var1) {
   }

   public boolean interactAt(EntityPlayer var1, Vec3 var2) {
      return false;
   }

   public boolean isImmuneToExplosions() {
      return false;
   }

   public void applyEnchantments(EntityLivingBase var1, Entity var2) {
      if (var2 instanceof EntityLivingBase) {
         EnchantmentHelper.applyThornEnchantments((EntityLivingBase)var2, var1);
      }

      EnchantmentHelper.applyArthropodEnchantments(var1, var2);
   }

   public static boolean isNonLocalPlayer(Entity var0) {
      return var0 instanceof EntityPlayer && !(var0 instanceof EntityPlayerSP);
   }
}
