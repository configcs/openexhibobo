package net.minecraft.entity.player;

import client.event.EmptyEvent;
import client.event.Event;
import client.event.EventBus;
import client.event.PlayerTickEvent;
import client.management.FriendManager;
import client.module.combat.KillAura;
import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import exhibition.Client;
import exhibition.module.impl.movement.Fly;
import exhibition.module.impl.render.TargetESP;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityList$EntityEggInfo;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.LockCode;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings$GameType;

public abstract class EntityPlayer extends EntityLivingBase {
   public InventoryPlayer inventory = new InventoryPlayer(this);
   public int suspicionScore;
   public boolean antiCheatFlagged;
   public int antiCheatCounter;
   public int lastBlinkTick = -1;
   public int e7;
   public int lastCleanerDetectTick = -1;
   public int antiCheatState = 0;
   public double e3;
   public float lastMoveYaw;
   public float takeoffYaw;
   public int lastJumpTick;
   public int speedViolationScore;
   public int e4 = -1;
   public int violationCooldown;
   public boolean antiCheatPending = false;
   public int antiCheatTick = 0;
   public int ticksOnGround;
   public InventoryEnderChest theInventoryEnderChest = new InventoryEnderChest();
   public Container inventoryContainer;
   public Container openContainer;
   public FoodStats foodStats = new FoodStats();
   public int flyToggleTimer;
   public float prevCameraYaw;
   public float cameraYaw;
   public int xpCooldown;
   public double prevChasingPosX;
   public double prevChasingPosY;
   public double prevChasingPosZ;
   public double chasingPosX;
   public double chasingPosY;
   public double chasingPosZ;
   public boolean sleeping;
   public BlockPos playerLocation;
   public int sleepTimer;
   public float renderOffsetX;
   public float renderOffsetY;
   public float renderOffsetZ;
   public BlockPos spawnChunk;
   public boolean spawnForced;
   public BlockPos startMinecartRidingCoordinate;
   public PlayerCapabilities capabilities = new PlayerCapabilities();
   public int experienceLevel;
   public int experienceTotal;
   public float experience;
   public int xpSeed;
   public ItemStack itemInUse;
   public int itemInUseCount;
   public float speedOnGround = 0.1F;
   public float speedInAir = 0.02F;
   public int lastXPSound;
   public final GameProfile gameProfile;
   public boolean hasReducedDebug = false;
   public EntityFishHook fishEntity;

   public EntityPlayer(World var1, GameProfile var2) {
      super(var1);
      this.entityUniqueID = getUUID(var2);
      this.gameProfile = var2;
      this.inventoryContainer = new ContainerPlayer(this.inventory, !var1.isRemote, this);
      this.openContainer = this.inventoryContainer;
      BlockPos var4 = var1.getSpawnPoint();
      this.setLocationAndAngles(var4.getX() + 0.5, var4.getY() + 1, var4.getZ() + 0.5, 0.0F, 0.0F);
      this.qd = 180.0F;
      this.fireResistance = 20;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.1F);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, 0.0F);
      this.dataWatcher.addObject(18, 0);
      this.dataWatcher.addObject(10, (byte)0);
   }

   public ItemStack getItemInUse() {
      return this.itemInUse;
   }

   public int getItemInUseCount() {
      return this.itemInUseCount;
   }

   public boolean isUsingItem() {
      return this.itemInUse != null;
   }

   public int getItemInUseDuration() {
      return this.isUsingItem() ? this.itemInUse.getMaxItemUseDuration() - this.itemInUseCount : 0;
   }

   public void stopUsingItem() {
      if (this.itemInUse != null) {
         this.itemInUse.onPlayerStoppedUsing(this.worldObj, this, this.itemInUseCount);
      }

      this.clearItemInUse();
   }

   public void clearItemInUse() {
      this.itemInUse = null;
      this.itemInUseCount = 0;
      if (!this.worldObj.isRemote) {
         this.setEating(false);
      }
   }

   public boolean isBlocking() {
      return this.isUsingItem() && this.itemInUse.getItem().getItemUseAction(this.itemInUse) == EnumAction.BLOCK;
   }

   @Override
   public void onUpdate() {
      if (this == Minecraft.getMinecraft().thePlayer || this instanceof EntityPlayerSP) {
         Event var2 = EventBus.getEventForClass(PlayerTickEvent.class);
         var2.fire();
         if (var2.isCancelled()) {
            return;
         }
      }

      this.noClip = this.isSpectator();
      if (this.isSpectator()) {
         this.onGround = false;
      }

      if (this.itemInUse != null) {
         ItemStack var15 = this.inventory.getCurrentItem();
         if (var15 == this.itemInUse) {
            if (this.itemInUseCount <= 25 && this.itemInUseCount % 4 == 0) {
               this.updateItemUse(var15, 5);
            }

            if (--this.itemInUseCount == 0 && !this.worldObj.isRemote) {
               this.onItemUseFinish();
            }
         } else {
            this.clearItemInUse();
         }
      }

      if (this.xpCooldown > 0) {
         this.xpCooldown--;
      }

      if (this.isPlayerSleeping()) {
         this.sleepTimer++;
         if (this.sleepTimer > 100) {
            this.sleepTimer = 100;
         }

         if (!this.worldObj.isRemote) {
            if (!this.isInBed()) {
               this.wakeUpPlayer(true, true, false);
            } else if (this.worldObj.b()) {
               this.wakeUpPlayer(false, true, true);
            }
         }
      } else if (this.sleepTimer > 0) {
         this.sleepTimer++;
         if (this.sleepTimer >= 110) {
            this.sleepTimer = 0;
         }
      }

      super.onUpdate();
      if (!this.worldObj.isRemote && this.openContainer != null && !this.openContainer.canInteractWith(this)) {
         this.closeScreen();
         this.openContainer = this.inventoryContainer;
      }

      if (this.isBurning() && this.capabilities.disableDamage) {
         this.extinguish();
      }

      this.prevChasingPosX = this.chasingPosX;
      this.prevChasingPosY = this.chasingPosY;
      this.prevChasingPosZ = this.chasingPosZ;
      double var16 = this.posX - this.chasingPosX;
      double var4 = this.posY - this.chasingPosY;
      double var6 = this.posZ - this.chasingPosZ;
      double var8 = 10.0;
      if (var16 > var8) {
         this.prevChasingPosX = this.chasingPosX = this.posX;
      }

      if (var6 > var8) {
         this.prevChasingPosZ = this.chasingPosZ = this.posZ;
      }

      if (var4 > var8) {
         this.prevChasingPosY = this.chasingPosY = this.posY;
      }

      if (var16 < -var8) {
         this.prevChasingPosX = this.chasingPosX = this.posX;
      }

      if (var6 < -var8) {
         this.prevChasingPosZ = this.chasingPosZ = this.posZ;
      }

      if (var4 < -var8) {
         this.prevChasingPosY = this.chasingPosY = this.posY;
      }

      this.chasingPosX += var16 * 0.25;
      this.chasingPosZ += var6 * 0.25;
      this.chasingPosY += var4 * 0.25;
      if (this.ridingEntity == null) {
         this.startMinecartRidingCoordinate = null;
      }

      if (!this.worldObj.isRemote) {
         this.foodStats.onUpdate(this);
         this.triggerAchievement(StatList.m);
         if (this.isEntityAlive()) {
            this.triggerAchievement(StatList.timeSinceDeathStat);
         }
      }

      int var10 = 29999999;
      double var11 = MathHelper.clampDouble(this.posX, -2.9999999E7, 2.9999999E7);
      double var13 = MathHelper.clampDouble(this.posZ, -2.9999999E7, 2.9999999E7);
      if (var11 != this.posX || var13 != this.posZ) {
         this.setPosition(var11, this.posY, var13);
      }
   }

   @Override
   public int getMaxInPortalTime() {
      return this.capabilities.disableDamage ? 0 : 80;
   }

   @Override
   public String getSwimSound() {
      return "game.player.swim";
   }

   @Override
   public String getSplashSound() {
      return "game.player.swim.splash";
   }

   @Override
   public int getPortalCooldown() {
      return 10;
   }

   @Override
   public void playSound(String var1, float var2, float var3) {
      this.worldObj.playSoundToNearExcept(this, var1, var2, var3);
   }

   public void updateItemUse(ItemStack var1, int var2) {
      if (var1.getItemUseAction() == EnumAction.DRINK) {
         this.playSound("random.drink", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
      }

      if (var1.getItemUseAction() == EnumAction.EAT) {
         for (int var4 = 0; var4 < var2; var4++) {
            Vec3 var5 = new Vec3((this.rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
            var5 = var5.d(-this.rotationPitch * (float) Math.PI / 180.0F);
            var5 = var5.W(-this.rotationYaw * (float) Math.PI / 180.0F);
            double var6 = -this.rand.nextFloat() * 0.6 - 0.3;
            Vec3 var8 = new Vec3((this.rand.nextFloat() - 0.5) * 0.3, var6, 0.6);
            var8 = var8.d(-this.rotationPitch * (float) Math.PI / 180.0F);
            var8 = var8.W(-this.rotationYaw * (float) Math.PI / 180.0F);
            var8 = var8.addVector(this.posX, this.posY + this.getEyeHeight(), this.posZ);
            if (var1.getHasSubtypes()) {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.ITEM_CRACK,
                     var8.xCoord,
                     var8.yCoord,
                     var8.zCoord,
                     var5.xCoord,
                     var5.yCoord + 0.05,
                     var5.zCoord,
                     new int[]{Item.getIdFromItem(var1.getItem()), var1.getMetadata()}
                  );
            } else {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.ITEM_CRACK,
                     var8.xCoord,
                     var8.yCoord,
                     var8.zCoord,
                     var5.xCoord,
                     var5.yCoord + 0.05,
                     var5.zCoord,
                     new int[]{Item.getIdFromItem(var1.getItem())}
                  );
            }
         }

         this.playSound("random.eat", 0.5F + 0.5F * this.rand.nextInt(2), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
      }
   }

   public void onItemUseFinish() {
      if (this.itemInUse != null) {
         this.updateItemUse(this.itemInUse, 16);
         int var1 = this.itemInUse.stackSize;
         ItemStack var2 = this.itemInUse.onItemUseFinish(this.worldObj, this);
         if (var2 != this.itemInUse || var2 != null && var2.stackSize != var1) {
            this.inventory.mainInventory[this.inventory.currentItem] = var2;
            if (var2.stackSize == 0) {
               this.inventory.mainInventory[this.inventory.currentItem] = null;
            }
         }

         this.clearItemInUse();
      }
   }

   @Override
   public void handleStatusUpdate(byte var1) {
      if (var1 == 9) {
         this.onItemUseFinish();
      } else if (var1 == 23) {
         this.hasReducedDebug = false;
      } else if (var1 == 22) {
         this.hasReducedDebug = true;
      } else {
         super.handleStatusUpdate(var1);
      }
   }

   @Override
   public boolean isMovementBlocked() {
      return this.getHealth() <= 0.0F || this.isPlayerSleeping();
   }

   public void closeScreen() {
      this.openContainer = this.inventoryContainer;
   }

   @Override
   public void updateRidden() {
      if (!this.worldObj.isRemote && this.isSneaking()) {
         this.mountEntity((Entity)null);
         this.setSneaking(false);
      } else {
         double var2 = this.posX;
         double var4 = this.posY;
         double var6 = this.posZ;
         float var8 = this.rotationYaw;
         float var9 = this.rotationPitch;
         super.updateRidden();
         this.prevCameraYaw = this.cameraYaw;
         this.cameraYaw = 0.0F;
         this.addMountedMovementStat(this.posX - var2, this.posY - var4, this.posZ - var6);
         if (this.ridingEntity instanceof EntityPig) {
            this.rotationPitch = var9;
            this.rotationYaw = var8;
            this.renderYawOffset = ((EntityPig)this.ridingEntity).renderYawOffset;
         }
      }
   }

   @Override
   public void preparePlayerToSpawn() {
      this.setSize(0.6F, 1.8F);
      super.preparePlayerToSpawn();
      this.setHealth(this.getMaxHealth());
      this.deathTime = 0;
   }

   @Override
   public void updateEntityActionState() {
      super.updateEntityActionState();
      this.updateArmSwingProgress();
      this.rotationYawHead = this.rotationYaw;
   }

   @Override
   public void onLivingUpdate() {
      if (this.flyToggleTimer > 0) {
         this.flyToggleTimer--;
      }

      if (this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL && this.worldObj.getGameRules().getBoolean("naturalRegeneration")) {
         if (this.getHealth() < this.getMaxHealth() && this.ticksExisted % 20 == 0) {
            this.heal(1.0F);
         }

         if (this.foodStats.needFood() && this.ticksExisted % 10 == 0) {
            this.foodStats.setFoodLevel(this.foodStats.getFoodLevel() + 1);
         }
      }

      this.inventory.decrementAnimations();
      this.prevCameraYaw = this.cameraYaw;
      super.onLivingUpdate();
      IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      if (!this.worldObj.isRemote) {
         var2.setBaseValue(this.capabilities.getWalkSpeed());
      }

      this.jumpMovementFactor = this.speedInAir;
      if (this.isSprinting()) {
         this.jumpMovementFactor = (float)(this.jumpMovementFactor + this.speedInAir * 0.3);
      }

      this.setAIMoveSpeed((float)var2.getAttributeValue());
      float var3 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      float var4 = (float)(Math.atan(-this.motionY * 0.2F) * 15.0);
      if (var3 > 0.1F) {
         var3 = 0.1F;
      }

      boolean var5 = Client.getModuleManager().isClass(Fly.class);
      if (!this.onGround && !var5 || this.getHealth() <= 0.0F) {
         var3 = 0.0F;
      }

      if (this.onGround || var5 || this.getHealth() <= 0.0F) {
         var4 = 0.0F;
      }

      this.cameraYaw = this.cameraYaw + (var3 - this.cameraYaw) * 0.4F;
      this.qk = this.qk + (var4 - this.qk) * 0.8F;
      if (this.getHealth() > 0.0F && !this.isSpectator()) {
         AxisAlignedBB var6 = null;
         if (this.ridingEntity != null && !this.ridingEntity.isDead) {
            var6 = this.getEntityBoundingBox().union(this.ridingEntity.getEntityBoundingBox()).p(1.0, 0.0, 1.0);
         } else {
            var6 = this.getEntityBoundingBox().p(1.0, 0.5, 1.0);
         }

         List var7 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, var6);

         for (int var8 = 0; var8 < var7.size(); var8++) {
            Entity var9 = (Entity)var7.get(var8);
            if (!var9.isDead) {
               this.collideWithPlayer(var9);
            }
         }
      }
   }

   public void collideWithPlayer(Entity var1) {
      var1.onCollideWithPlayer(this);
   }

   public int getScore() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public void setScore(int var1) {
      this.dataWatcher.updateObject(18, var1);
   }

   public void addScore(int var1) {
      int var2 = this.getScore();
      this.dataWatcher.updateObject(18, var2 + var1);
   }

   @Override
   public void onDeath(DamageSource var1) {
      Event var3 = EventBus.getEventForClass(EmptyEvent.class);
      var3.fire();
      if (!(this instanceof EntityPlayerSP) || !var3.isCancelled()) {
         super.onDeath(var1);
         this.setSize(0.2F, 0.2F);
         this.setPosition(this.posX, this.posY, this.posZ);
         this.motionY = 0.1F;
         if (this.getName().equals("Notch")) {
            this.dropItem(new ItemStack(Items.apple, 1), true, false);
         }

         if (!this.worldObj.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAllItems();
         }

         if (var1 != null) {
            this.motionX = -MathHelper.cos((this.attackedAtYaw + this.rotationYaw) * (float) Math.PI / 180.0F) * 0.1F;
            this.motionZ = -MathHelper.sin((this.attackedAtYaw + this.rotationYaw) * (float) Math.PI / 180.0F) * 0.1F;
         } else {
            this.motionX = this.motionZ = 0.0;
         }

         this.triggerAchievement(StatList.deathsStat);
         this.resetStat(StatList.timeSinceDeathStat);
      }
   }

   @Override
   public String getHurtSound() {
      return "game.player.hurt";
   }

   @Override
   public String getDeathSound() {
      return "game.player.die";
   }

   @Override
   public void addToPlayerScore(Entity var1, int var2) {
      this.addScore(var2);
      Collection var4 = this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.totalKillCount);
      if (var1 instanceof EntityPlayer) {
         this.triggerAchievement(StatList.S);
         var4.addAll(this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.playerKillCount));
         var4.addAll(this.getTeamColorObjectives(var1));
      } else {
         this.triggerAchievement(StatList.v);
      }

      for (ScoreObjective var6 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(var4)) {
         Score var7 = this.getWorldScoreboard().getValueFromObjective(this.getName(), var6);
         var7.B();
      }
   }

   public Collection getTeamColorObjectives(Entity var1) {
      ScorePlayerTeam var3 = this.getWorldScoreboard().getPlayersTeam(this.getName());
      if (var3 != null) {
         int var4 = var3.getChatFormat().getColorIndex();
         if (var4 >= 0 && var4 < IScoreObjectiveCriteria.o.length) {
            for (ScoreObjective var6 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.o[var4]))) {
               Score var7 = this.getWorldScoreboard().getValueFromObjective(var1.getName(), var6);
               var7.B();
            }
         }
      }

      ScorePlayerTeam var8 = this.getWorldScoreboard().getPlayersTeam(var1.getName());
      if (var8 != null) {
         int var9 = var8.getChatFormat().getColorIndex();
         if (var9 >= 0 && var9 < IScoreObjectiveCriteria.r.length) {
            return this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.r[var9]);
         }
      }

      return Lists.newArrayList();
   }

   public EntityItem dropOneItem(boolean var1) {
      return this.dropItem(
         this.inventory
            .decrStackSize(this.inventory.currentItem, var1 && this.inventory.getCurrentItem() != null ? this.inventory.getCurrentItem().stackSize : 1),
         false,
         true
      );
   }

   public EntityItem dropPlayerItemWithRandomChoice(ItemStack var1, boolean var2) {
      return this.dropItem(var1, false, false);
   }

   public EntityItem dropItem(ItemStack var1, boolean var2, boolean var3) {
      if (var1 == null) {
         return null;
      }

      if (var1.stackSize == 0) {
         return null;
      }

      double var5 = this.posY - 0.3F + this.getEyeHeight();
      EntityItem var7 = new EntityItem(this.worldObj, this.posX, var5, this.posZ, var1);
      var7.setPickupDelay(40);
      if (var3) {
         var7.setThrower(this.getName());
      }

      if (var2) {
         float var8 = this.rand.nextFloat() * 0.5F;
         float var9 = this.rand.nextFloat() * (float) Math.PI * 2.0F;
         var7.motionX = -MathHelper.sin(var9) * var8;
         var7.motionZ = MathHelper.cos(var9) * var8;
         var7.motionY = 0.2F;
      } else {
         float var10 = 0.3F;
         var7.motionX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * var10;
         var7.motionZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI) * var10;
         var7.motionY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI) * var10 + 0.1F;
         float var12 = this.rand.nextFloat() * (float) Math.PI * 2.0F;
         var10 = 0.02F * this.rand.nextFloat();
         var7.motionX = var7.motionX + Math.cos(var12) * var10;
         var7.motionY = var7.motionY + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
         var7.motionZ = var7.motionZ + Math.sin(var12) * var10;
      }

      this.joinEntityItemWithWorld(var7);
      if (var3) {
         this.triggerAchievement(StatList.dropStat);
      }

      return var7;
   }

   public void joinEntityItemWithWorld(EntityItem var1) {
      this.worldObj.spawnEntityInWorld(var1);
   }

   public float getToolDigEfficiency(Block var1) {
      float var3 = this.inventory.getStrVsBlock(var1);
      if (var3 > 1.0F) {
         int var4 = EnchantmentHelper.a(this);
         ItemStack var5 = this.inventory.getCurrentItem();
         if (var4 > 0 && var5 != null) {
            var3 += var4 * var4 + 1;
         }
      }

      if (this.isPotionActive(Potion.digSpeed)) {
         var3 *= 1.0F + (this.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2F;
      }

      if (this.isPotionActive(Potion.digSlowdown)) {
         float var6 = 1.0F;

         var3 *= switch (this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
      }

      if (this.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(this)) {
         var3 /= 5.0F;
      }

      if (!this.onGround) {
         var3 /= 5.0F;
      }

      return var3;
   }

   public boolean canHarvestBlock(Block var1) {
      return this.inventory.canHeldItemHarvest(var1);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.entityUniqueID = getUUID(this.gameProfile);
      NBTTagList var2 = var1.getTagList("Inventory", 10);
      this.inventory.readFromNBT(var2);
      this.inventory.currentItem = var1.getInteger("SelectedItemSlot");
      this.sleeping = var1.getBoolean("Sleeping");
      this.sleepTimer = var1.getShort("SleepTimer");
      this.experience = var1.getFloat("XpP");
      this.experienceLevel = var1.getInteger("XpLevel");
      this.experienceTotal = var1.getInteger("XpTotal");
      this.xpSeed = var1.getInteger("XpSeed");
      if (this.xpSeed == 0) {
         this.xpSeed = this.rand.nextInt();
      }

      this.setScore(var1.getInteger("Score"));
      if (this.sleeping) {
         this.playerLocation = new BlockPos(this);
         this.wakeUpPlayer(true, true, false);
      }

      if (var1.hasKey("SpawnX", 99) && var1.hasKey("SpawnY", 99) && var1.hasKey("SpawnZ", 99)) {
         this.spawnChunk = new BlockPos(var1.getInteger("SpawnX"), var1.getInteger("SpawnY"), var1.getInteger("SpawnZ"));
         this.spawnForced = var1.getBoolean("SpawnForced");
      }

      this.foodStats.readNBT(var1);
      this.capabilities.readCapabilitiesFromNBT(var1);
      if (var1.hasKey("EnderItems", 9)) {
         NBTTagList var3 = var1.getTagList("EnderItems", 10);
         this.theInventoryEnderChest.loadInventoryFromNBT(var3);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setTag("Inventory", this.inventory.writeToNBT(new NBTTagList()));
      var1.setInteger("SelectedItemSlot", this.inventory.currentItem);
      var1.setBoolean("Sleeping", this.sleeping);
      var1.setShort("SleepTimer", (short)this.sleepTimer);
      var1.setFloat("XpP", this.experience);
      var1.setInteger("XpLevel", this.experienceLevel);
      var1.setInteger("XpTotal", this.experienceTotal);
      var1.setInteger("XpSeed", this.xpSeed);
      var1.setInteger("Score", this.getScore());
      if (this.spawnChunk != null) {
         var1.setInteger("SpawnX", this.spawnChunk.getX());
         var1.setInteger("SpawnY", this.spawnChunk.getY());
         var1.setInteger("SpawnZ", this.spawnChunk.getZ());
         var1.setBoolean("SpawnForced", this.spawnForced);
      }

      this.foodStats.writeNBT(var1);
      this.capabilities.writeCapabilitiesToNBT(var1);
      var1.setTag("EnderItems", this.theInventoryEnderChest.saveInventoryToNBT());
      ItemStack var2 = this.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() != null) {
         var1.setTag("SelectedItem", var2.writeToNBT(new NBTTagCompound()));
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      }

      if (this.capabilities.disableDamage && !var1.R()) {
         return false;
      }

      this.qX = 0;
      if (this.getHealth() <= 0.0F) {
         return false;
      }

      if (this.isPlayerSleeping() && !this.worldObj.isRemote) {
         this.wakeUpPlayer(true, true, false);
      }

      if (var1.isDifficultyScaled()) {
         if (this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL) {
            var2 = 0.0F;
         }

         if (this.worldObj.getDifficulty() == EnumDifficulty.EASY) {
            var2 = var2 / 2.0F + 1.0F;
         }

         if (this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
            var2 = var2 * 3.0F / 2.0F;
         }
      }

      if (var2 == 0.0F) {
         return false;
      }

      Entity var3 = var1.getEntity();
      if (var3 instanceof EntityArrow && ((EntityArrow)var3).shootingEntity != null) {
         var3 = ((EntityArrow)var3).shootingEntity;
      }

      return super.attackEntityFrom(var1, var2);
   }

   public boolean canAttackPlayer(EntityPlayer var1) {
      Team var2 = this.getTeam();
      Team var3 = var1.getTeam();
      return var2 == null ? true : (!var2.isSameTeam(var3) ? true : var2.q());
   }

   @Override
   public void damageArmor(float var1) {
      this.inventory.damageArmor(var1);
   }

   @Override
   public int getTotalArmorValue() {
      return this.inventory.getTotalArmorValue();
   }

   public float getArmorVisibility() {
      int var2 = 0;

      for (ItemStack var6 : this.inventory.armorInventory) {
         if (var6 != null) {
            var2++;
         }
      }

      return (float)var2 / this.inventory.armorInventory.length;
   }

   @Override
   public void damageEntity(DamageSource var1, float var2) {
      if (!this.isEntityInvulnerable(var1)) {
         if (!var1.T() && this.isBlocking() && var2 > 0.0F) {
            var2 = (1.0F + var2) * 0.5F;
         }

         var2 = this.applyArmorCalculations(var1, var2);
         var2 = this.applyPotionDamageCalculations(var1, var2);
         float var3 = var2;
         var2 = Math.max(var2 - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (var3 - var2));
         if (var2 != 0.0F) {
            this.addExhaustion(var1.getHungerDamage());
            float var4 = this.getHealth();
            this.setHealth(this.getHealth() - var2);
            this.getCombatTracker().trackDamage(var1, var4, var2);
            if (var2 < 3.4028235E37F) {
               this.addStat(StatList.damageTakenStat, Math.round(var2 * 10.0F));
            }
         }
      }
   }

   public void openEditSign(TileEntitySign var1) {
   }

   public void openEditCommandBlock(CommandBlockLogic var1) {
   }

   public void displayVillagerTradeGui(IMerchant var1) {
   }

   public void displayGUIChest(IInventory var1) {
   }

   public void displayGUIHorse(EntityHorse var1, IInventory var2) {
   }

   public void displayGui(IInteractionObject var1) {
   }

   public void displayGUIBook(ItemStack var1) {
   }

   public boolean interactWith(Entity var1) {
      if (this.isSpectator()) {
         if (var1 instanceof IInventory) {
            this.displayGUIChest((IInventory)var1);
         }

         return false;
      } else {
         ItemStack var3 = this.getCurrentEquippedItem();
         ItemStack var4 = var3 != null ? var3.copy() : null;
         if (!var1.interactFirst(this)) {
            if (var3 != null && var1 instanceof EntityLivingBase) {
               if (this.capabilities.isCreativeMode) {
                  var3 = var4;
               }

               if (var3.interactWithEntity(this, (EntityLivingBase)var1)) {
                  if (var3.stackSize <= 0 && !this.capabilities.isCreativeMode) {
                     this.destroyCurrentEquippedItem();
                  }

                  return true;
               }
            }

            return false;
         } else {
            if (var3 != null && var3 == this.getCurrentEquippedItem()) {
               if (var3.stackSize <= 0 && !this.capabilities.isCreativeMode) {
                  this.destroyCurrentEquippedItem();
               } else if (var3.stackSize < var4.stackSize && this.capabilities.isCreativeMode) {
                  var3.stackSize = var4.stackSize;
               }
            }

            return true;
         }
      }
   }

   public ItemStack getCurrentEquippedItem() {
      return this.inventory.getCurrentItem();
   }

   public void destroyCurrentEquippedItem() {
      this.inventory.setInventorySlotContents(this.inventory.currentItem, (ItemStack)null);
   }

   @Override
   public double getYOffset() {
      return -0.35;
   }

   public double adjustAttackVelocity(double var1) {
      KillAura var3 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
      return var3.isEnabled() && KillAura.isKeepSprintHypixelActive() ? var1 + (1.0 - var1) * 0.0 : var1;
   }

   public void attackTargetEntityWithCurrentItem(Entity var1) {
      if (var1.canAttackWithItem() && !var1.hitByEntity(this)) {
         float var3 = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
         int var4 = 0;
         float var5 = 0.0F;
         if (var1 instanceof EntityLivingBase) {
            var5 = EnchantmentHelper.getModifierForCreature(this.getHeldItem(), ((EntityLivingBase)var1).getCreatureAttribute());
         } else {
            var5 = EnchantmentHelper.getModifierForCreature(this.getHeldItem(), EnumCreatureAttribute.UNDEFINED);
         }

         var4 += EnchantmentHelper.K(this);
         if (this.isSprinting()) {
            var4++;
         }

         if (var3 > 0.0F || var5 > 0.0F) {
            boolean var6 = this.fallDistance > 0.0F
               && !this.onGround
               && !this.isOnLadder()
               && !this.isInWater()
               && !this.isPotionActive(Potion.blindness)
               && this.ridingEntity == null
               && var1 instanceof EntityLivingBase;
            if (var6 && var3 > 0.0F) {
               var3 *= 1.5F;
            }

            var3 += var5;
            boolean var7 = false;
            int var8 = EnchantmentHelper.h(this);
            if (var1 instanceof EntityLivingBase && var8 > 0 && !var1.isBurning()) {
               var7 = true;
               var1.setFire(1);
            }

            double var9 = var1.motionX;
            double var11 = var1.motionY;
            double var13 = var1.motionZ;
            boolean var15 = var1.attackEntityFrom(DamageSource.causePlayerDamage(this), var3);
            if (var15) {
               if (var4 > 0) {
                  var1.addVelocity(
                     -MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * var4 * 0.5F,
                     0.1,
                     MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * var4 * 0.5F
                  );
                  this.motionX = this.motionX * this.adjustAttackVelocity(0.6);
                  this.motionZ = this.motionZ * this.adjustAttackVelocity(0.6);
                  this.setSprinting(false);
               }

               if (var1 instanceof EntityPlayerMP && var1.velocityChanged) {
                  ((EntityPlayerMP)var1).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(var1));
                  var1.velocityChanged = false;
                  var1.motionX = var9;
                  var1.motionY = var11;
                  var1.motionZ = var13;
               }

               if (var6) {
                  this.onCriticalHit(var1);
               }

               if (var5 > 0.0F) {
                  this.onEnchantmentCritical(var1);
               }

               if (var3 >= 18.0F) {
                  this.triggerAchievement(AchievementList.overkill);
               }

               this.setLastAttacker(var1);
               if (var1 instanceof EntityLivingBase) {
                  EnchantmentHelper.applyThornEnchantments((EntityLivingBase)var1, this);
               }

               EnchantmentHelper.applyArthropodEnchantments(this, var1);
               ItemStack var16 = this.getCurrentEquippedItem();
               Entity var17 = var1;
               if (var1 instanceof EntityDragonPart) {
                  IEntityMultiPart var18 = ((EntityDragonPart)var1).entityDragonObj;
                  if (var18 instanceof EntityLivingBase) {
                     var17 = (EntityLivingBase)var18;
                  }
               }

               if (var16 != null && var17 instanceof EntityLivingBase) {
                  var16.hitEntity((EntityLivingBase)var17, this);
                  if (var16.stackSize <= 0) {
                     this.destroyCurrentEquippedItem();
                  }
               }

               if (var1 instanceof EntityLivingBase) {
                  this.addStat(StatList.damageDealtStat, Math.round(var3 * 10.0F));
                  if (var8 > 0) {
                     var1.setFire(var8 * 4);
                  }
               }

               this.addExhaustion(0.3F);
            } else if (var7) {
               var1.extinguish();
            }
         }
      }
   }

   public void onCriticalHit(Entity var1) {
   }

   public void onEnchantmentCritical(Entity var1) {
   }

   public void respawnPlayer() {
   }

   @Override
   public void setDead() {
      super.setDead();
      this.inventoryContainer.onContainerClosed(this);
      if (this.openContainer != null) {
         this.openContainer.onContainerClosed(this);
      }
   }

   @Override
   public boolean isEntityInsideOpaqueBlock() {
      return !this.sleeping && super.isEntityInsideOpaqueBlock();
   }

   public boolean isUser() {
      return false;
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public EntityPlayer$EnumStatus trySleep(BlockPos var1) {
      if (!this.worldObj.isRemote) {
         if (this.isPlayerSleeping() || !this.isEntityAlive()) {
            return EntityPlayer$EnumStatus.OTHER_PROBLEM;
         }

         if (!this.worldObj.provider.a()) {
            return EntityPlayer$EnumStatus.NOT_POSSIBLE_HERE;
         }

         if (this.worldObj.b()) {
            return EntityPlayer$EnumStatus.NOT_POSSIBLE_NOW;
         }

         if (Math.abs(this.posX - var1.getX()) > 3.0 || Math.abs(this.posY - var1.getY()) > 2.0 || Math.abs(this.posZ - var1.getZ()) > 3.0) {
            return EntityPlayer$EnumStatus.TOO_FAR_AWAY;
         }

         double var3 = 8.0;
         double var5 = 5.0;
         List var7 = this.worldObj
            .getEntitiesWithinAABB(
               EntityMob.class,
               new AxisAlignedBB(var1.getX() - var3, var1.getY() - var5, var1.getZ() - var3, var1.getX() + var3, var1.getY() + var5, var1.getZ() + var3)
            );
         if (!var7.isEmpty()) {
            return EntityPlayer$EnumStatus.NOT_SAFE;
         }
      }

      if (this.isRiding()) {
         this.mountEntity((Entity)null);
      }

      this.setSize(0.2F, 0.2F);
      if (this.worldObj.isBlockLoaded(var1)) {
         EnumFacing var8 = (EnumFacing)this.worldObj.getBlockState(var1).getValue(BlockDirectional.FACING);
         float var4 = 0.5F;
         float var9 = 0.5F;
         switch (EntityPlayer$1.$SwitchMap$net$minecraft$util$EnumFacing[var8.ordinal()]) {
            case 1:
               var9 = 0.9F;
               break;
            case 2:
               var9 = 0.1F;
               break;
            case 3:
               var4 = 0.1F;
               break;
            case 4:
               var4 = 0.9F;
         }

         this.setRenderOffsetForSleeping(var8);
         this.setPosition(var1.getX() + var4, var1.getY() + 0.6875F, var1.getZ() + var9);
      } else {
         this.setPosition(var1.getX() + 0.5F, var1.getY() + 0.6875F, var1.getZ() + 0.5F);
      }

      this.sleeping = true;
      this.sleepTimer = 0;
      this.playerLocation = var1;
      this.motionX = this.motionZ = this.motionY = 0.0;
      if (!this.worldObj.isRemote) {
         this.worldObj.updateAllPlayersSleepingFlag();
      }

      return EntityPlayer$EnumStatus.OK;
   }

   public void setRenderOffsetForSleeping(EnumFacing var1) {
      this.renderOffsetX = 0.0F;
      this.renderOffsetZ = 0.0F;
      switch (EntityPlayer$1.$SwitchMap$net$minecraft$util$EnumFacing[var1.ordinal()]) {
         case 1:
            this.renderOffsetZ = -1.8F;
            break;
         case 2:
            this.renderOffsetZ = 1.8F;
            break;
         case 3:
            this.renderOffsetX = 1.8F;
            break;
         case 4:
            this.renderOffsetX = -1.8F;
      }
   }

   public void wakeUpPlayer(boolean var1, boolean var2, boolean var3) {
      this.setSize(0.6F, 1.8F);
      IBlockState var4 = this.worldObj.getBlockState(this.playerLocation);
      if (this.playerLocation != null && var4.getBlock() == Blocks.bed) {
         this.worldObj.setBlockState(this.playerLocation, var4.withProperty(BlockBed.OCCUPIED, false), 4);
         BlockPos var5 = BlockBed.getSafeExitLocation(this.worldObj, this.playerLocation, 0);
         if (var5 == null) {
            var5 = this.playerLocation.up();
         }

         this.setPosition(var5.getX() + 0.5F, var5.getY() + 0.1F, var5.getZ() + 0.5F);
      }

      this.sleeping = false;
      if (!this.worldObj.isRemote && var2) {
         this.worldObj.updateAllPlayersSleepingFlag();
      }

      this.sleepTimer = var1 ? 0 : 100;
      if (var3) {
         this.setSpawnPoint(this.playerLocation, false);
      }
   }

   public boolean isInBed() {
      return this.worldObj.getBlockState(this.playerLocation).getBlock() == Blocks.bed;
   }

   public static BlockPos getBedSpawnLocation(World var0, BlockPos var1, boolean var2) {
      Block var3 = var0.getBlockState(var1).getBlock();
      if (var3 != Blocks.bed) {
         if (!var2) {
            return null;
         }

         boolean var4 = var3.canSpawnInBlock();
         boolean var5 = var0.getBlockState(var1.up()).getBlock().canSpawnInBlock();
         return var4 && var5 ? var1 : null;
      } else {
         return BlockBed.getSafeExitLocation(var0, var1, 0);
      }
   }

   public float getBedOrientationInDegrees() {
      if (this.playerLocation != null) {
         EnumFacing var1 = (EnumFacing)this.worldObj.getBlockState(this.playerLocation).getValue(BlockDirectional.FACING);
         switch (EntityPlayer$1.$SwitchMap$net$minecraft$util$EnumFacing[var1.ordinal()]) {
            case 1:
               return 90.0F;
            case 2:
               return 270.0F;
            case 3:
               return 0.0F;
            case 4:
               return 180.0F;
         }
      }

      return 0.0F;
   }

   @Override
   public boolean isPlayerSleeping() {
      return this.sleeping;
   }

   public boolean isPlayerFullyAsleep() {
      return this.sleeping && this.sleepTimer >= 100;
   }

   public int getSleepTimer() {
      return this.sleepTimer;
   }

   public void addChatComponentMessage(IChatComponent var1) {
   }

   public BlockPos getBedLocation() {
      return this.spawnChunk;
   }

   public boolean isSpawnForced() {
      return this.spawnForced;
   }

   public void setSpawnPoint(BlockPos var1, boolean var2) {
      if (var1 != null) {
         this.spawnChunk = var1;
         this.spawnForced = var2;
      } else {
         this.spawnChunk = null;
         this.spawnForced = false;
      }
   }

   public void triggerAchievement(StatBase var1) {
      this.addStat(var1, 1);
   }

   public void addStat(StatBase var1, int var2) {
   }

   public void resetStat(StatBase var1) {
   }

   @Override
   public void jump() {
      super.jump();
      this.triggerAchievement(StatList.jumpStat);
      float var2 = 0.8F;
      float var3 = 0.2F;
      if (this.isSprinting()) {
         this.addExhaustion(var2);
      } else {
         this.addExhaustion(var3);
      }
   }

   @Override
   public void moveEntityWithHeading(float var1, float var2) {
      double var4 = this.posX;
      double var6 = this.posY;
      double var8 = this.posZ;
      if (this.capabilities.isFlying && this.ridingEntity == null) {
         double var10 = this.motionY;
         float var12 = this.jumpMovementFactor;
         this.jumpMovementFactor = this.capabilities.getFlySpeed() * (this.isSprinting() ? 2 : 1);
         super.moveEntityWithHeading(var1, var2);
         this.motionY = var10 * 0.6;
         this.jumpMovementFactor = var12;
      } else {
         super.moveEntityWithHeading(var1, var2);
      }

      this.addMovementStat(this.posX - var4, this.posY - var6, this.posZ - var8);
   }

   @Override
   public float getAIMoveSpeed() {
      return (float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
   }

   public void addMovementStat(double var1, double var3, double var5) {
      if (this.ridingEntity == null) {
         if (this.isInsideOfMaterial(Material.water)) {
            int var8 = Math.round(MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
            if (var8 > 0) {
               this.addStat(StatList.o, var8);
               this.addExhaustion(0.015F * var8 * 0.01F);
            }
         } else if (this.isInWater()) {
            int var9 = Math.round(MathHelper.sqrt_double(var1 * var1 + var5 * var5) * 100.0F);
            if (var9 > 0) {
               this.addStat(StatList.b, var9);
               this.addExhaustion(0.015F * var9 * 0.01F);
            }
         } else if (this.isOnLadder()) {
            if (var3 > 0.0) {
               this.addStat(StatList.C, (int)Math.round(var3 * 100.0));
            }
         } else if (this.onGround) {
            int var10 = Math.round(MathHelper.sqrt_double(var1 * var1 + var5 * var5) * 100.0F);
            if (var10 > 0) {
               this.addStat(StatList.j, var10);
               if (this.isSprinting()) {
                  this.addStat(StatList.u, var10);
                  this.addExhaustion(0.099999994F * var10 * 0.01F);
               } else {
                  if (this.isSneaking()) {
                     this.addStat(StatList.OI, var10);
                  }

                  this.addExhaustion(0.01F * var10 * 0.01F);
               }
            }
         } else {
            int var11 = Math.round(MathHelper.sqrt_double(var1 * var1 + var5 * var5) * 100.0F);
            if (var11 > 25) {
               this.addStat(StatList.r, var11);
            }
         }
      }
   }

   public void addMountedMovementStat(double var1, double var3, double var5) {
      if (this.ridingEntity != null) {
         int var8 = Math.round(MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
         if (var8 > 0) {
            if (this.ridingEntity instanceof EntityMinecart) {
               this.addStat(StatList.y, var8);
               if (this.startMinecartRidingCoordinate == null) {
                  this.startMinecartRidingCoordinate = new BlockPos(this);
               } else if (this.startMinecartRidingCoordinate
                     .X(MathHelper.floorDouble(this.posX), MathHelper.floorDouble(this.posY), MathHelper.floorDouble(this.posZ))
                  >= 1000000.0) {
                  this.triggerAchievement(AchievementList.onARail);
               }
            } else if (this.ridingEntity instanceof EntityBoat) {
               this.addStat(StatList.K, var8);
            } else if (this.ridingEntity instanceof EntityPig) {
               this.addStat(StatList.d, var8);
            } else if (this.ridingEntity instanceof EntityHorse) {
               this.addStat(StatList.M, var8);
            }
         }
      }
   }

   @Override
   public void fall(float var1, float var2) {
      if (!this.capabilities.allowFlying) {
         if (var1 >= 2.0F) {
            this.addStat(StatList.distanceFallenStat, (int)Math.round(var1 * 100.0));
         }

         super.fall(var1, var2);
      }
   }

   @Override
   public void resetHeight() {
      if (!this.isSpectator()) {
         super.resetHeight();
      }
   }

   @Override
   public String getFallSoundString(int var1) {
      return var1 > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
   }

   @Override
   public void onKillEntity(EntityLivingBase var1) {
      if (var1 instanceof IMob) {
         this.triggerAchievement(AchievementList.killEnemy);
      }

      EntityList$EntityEggInfo var2 = (EntityList$EntityEggInfo)EntityList.entityEggs.get(EntityList.getEntityID(var1));
      if (var2 != null) {
         this.triggerAchievement(var2.h);
      }
   }

   @Override
   public void setInWeb() {
      if (!this.capabilities.isFlying) {
         super.setInWeb();
      }
   }

   @Override
   public ItemStack getCurrentArmor(int var1) {
      return this.inventory.armorItemInSlot(var1);
   }

   public void addExperience(int var1) {
      this.addScore(var1);
      int var3 = Integer.MAX_VALUE - this.experienceTotal;
      if (var1 > var3) {
         var1 = var3;
      }

      this.experience = this.experience + (float)var1 / this.xpBarCap();

      for (this.experienceTotal += var1; this.experience >= 1.0F; this.experience = this.experience / this.xpBarCap()) {
         this.experience = (this.experience - 1.0F) * this.xpBarCap();
         this.addExperienceLevel(1);
      }
   }

   public int getXPSeed() {
      return this.xpSeed;
   }

   public void removeExperienceLevel(int var1) {
      this.experienceLevel -= var1;
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experience = 0.0F;
         this.experienceTotal = 0;
      }

      this.xpSeed = this.rand.nextInt();
   }

   public void addExperienceLevel(int var1) {
      this.experienceLevel += var1;
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experience = 0.0F;
         this.experienceTotal = 0;
      }

      if (var1 > 0 && this.experienceLevel % 5 == 0 && this.lastXPSound < this.ticksExisted - 100.0F) {
         float var2 = this.experienceLevel > 30 ? 1.0F : this.experienceLevel / 30.0F;
         this.worldObj.playSoundAtEntity(this, "random.levelup", var2 * 0.75F, 1.0F);
         this.lastXPSound = this.ticksExisted;
      }
   }

   public int xpBarCap() {
      return this.experienceLevel >= 30
         ? 112 + (this.experienceLevel - 30) * 9
         : (this.experienceLevel >= 15 ? 37 + (this.experienceLevel - 15) * 5 : 7 + this.experienceLevel * 2);
   }

   public void addExhaustion(float var1) {
      if (!this.capabilities.disableDamage && !this.worldObj.isRemote) {
         this.foodStats.addExhaustion(var1);
      }
   }

   public FoodStats getFoodStats() {
      return this.foodStats;
   }

   public boolean canEat(boolean var1) {
      return (var1 || this.foodStats.needFood()) && !this.capabilities.disableDamage;
   }

   public boolean shouldHeal() {
      return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
   }

   public void setItemInUse(ItemStack var1, int var2) {
      if (var1 != this.itemInUse) {
         this.itemInUse = var1;
         this.itemInUseCount = var2;
         if (!this.worldObj.isRemote) {
            this.setEating(true);
         }
      }
   }

   public boolean isAllowEdit() {
      return this.capabilities.allowEdit;
   }

   public boolean canPlayerEdit(BlockPos var1, EnumFacing var2, ItemStack var3) {
      if (this.capabilities.allowEdit) {
         return true;
      }

      if (var3 == null) {
         return false;
      }

      BlockPos var4 = var1.offset(var2.getOpposite());
      Block var5 = this.worldObj.getBlockState(var4).getBlock();
      return var3.canPlaceOn(var5) || var3.canEditBlocks();
   }

   @Override
   public int getExperiencePoints(EntityPlayer var1) {
      if (this.worldObj.getGameRules().getBoolean("keepInventory")) {
         return 0;
      }

      int var2 = this.experienceLevel * 7;
      return var2 > 100 ? 100 : var2;
   }

   @Override
   public boolean isPlayer() {
      return true;
   }

   @Override
   public boolean getAlwaysRenderNameTagForRender() {
      return true;
   }

   public void clonePlayer(EntityPlayer var1, boolean var2) {
      if (var2) {
         this.inventory.copyInventory(var1.inventory);
         this.setHealth(var1.getHealth());
         this.foodStats = var1.foodStats;
         this.experienceLevel = var1.experienceLevel;
         this.experienceTotal = var1.experienceTotal;
         this.experience = var1.experience;
         this.setScore(var1.getScore());
         this.lastPortalPos = var1.lastPortalPos;
         this.lastPortalVec = var1.lastPortalVec;
         this.teleportDirection = var1.teleportDirection;
      } else if (this.worldObj.getGameRules().getBoolean("keepInventory")) {
         this.inventory.copyInventory(var1.inventory);
         this.experienceLevel = var1.experienceLevel;
         this.experienceTotal = var1.experienceTotal;
         this.experience = var1.experience;
         this.setScore(var1.getScore());
      }

      this.xpSeed = var1.xpSeed;
      this.theInventoryEnderChest = var1.theInventoryEnderChest;
      this.getDataWatcher().updateObject(10, var1.getDataWatcher().getWatchableObjectByte(10));
   }

   @Override
   public boolean canTriggerWalking() {
      return !this.capabilities.isFlying;
   }

   public void sendPlayerAbilities() {
   }

   public void setGameType(WorldSettings$GameType var1) {
   }

   @Override
   public String getName() {
      return this.gameProfile.getName();
   }

   public InventoryEnderChest getInventoryEnderChest() {
      return this.theInventoryEnderChest;
   }

   @Override
   public ItemStack getEquipmentInSlot(int var1) {
      return var1 == 0 ? this.inventory.getCurrentItem() : this.inventory.armorInventory[var1 - 1];
   }

   @Override
   public ItemStack getHeldItem() {
      return this.inventory.getCurrentItem();
   }

   @Override
   public void setCurrentItemOrArmor(int var1, ItemStack var2) {
      this.inventory.armorInventory[var1] = var2;
   }

   @Override
   public boolean isInvisibleToPlayer(EntityPlayer var1) {
      if (!this.isInvisible()) {
         return false;
      }

      if (var1.isSpectator()) {
         return false;
      }

      Team var2 = this.getTeam();
      return var2 == null || var1 == null || var1.getTeam() != var2 || !var2.N();
   }

   public abstract boolean isSpectator();

   @Override
   public ItemStack[] getInventory() {
      return this.inventory.armorInventory;
   }

   @Override
   public boolean isPushedByWater() {
      return !this.capabilities.isFlying;
   }

   public Scoreboard getWorldScoreboard() {
      return this.worldObj.getScoreboard();
   }

   @Override
   public Team getTeam() {
      return this.getWorldScoreboard().getPlayersTeam(this.getName());
   }

   @Override
   public IChatComponent getDisplayName() {
      ChatComponentText var1 = new ChatComponentText(ScorePlayerTeam.formatPlayerName(this.getTeam(), this.getName()));
      var1.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent$Action.SUGGEST_COMMAND, "/msg " + this.getName() + " "));
      var1.getChatStyle().setChatHoverEvent(this.getHoverEvent());
      var1.getChatStyle().setInsertion(this.getName());
      return var1;
   }

   @Override
   public float getEyeHeight() {
      float var1 = 1.62F;
      if (this.isPlayerSleeping()) {
         var1 = 0.2F;
      }

      if (this.isSneaking()) {
         var1 -= 0.08F;
      }

      return var1;
   }

   @Override
   public void setAbsorptionAmount(float var1) {
      if (var1 < 0.0F) {
         var1 = 0.0F;
      }

      this.getDataWatcher().updateObject(17, var1);
   }

   @Override
   public float getAbsorptionAmount() {
      return this.getDataWatcher().getWatchableObjectFloat(17);
   }

   public static UUID getUUID(GameProfile var0) {
      UUID var1 = var0.getId();
      if (var1 == null) {
         var1 = getOfflineUUID(var0.getName());
      }

      return var1;
   }

   public static UUID getOfflineUUID(String var0) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0).getBytes(Charsets.UTF_8));
   }

   public boolean canOpen(LockCode var1) {
      if (var1.isEmpty()) {
         return true;
      }

      ItemStack var2 = this.getCurrentEquippedItem();
      return var2 != null && var2.hasDisplayName() ? var2.getDisplayName().equals(var1.getLock()) : false;
   }

   public boolean isWearing(EnumPlayerModelParts var1) {
      return (this.getDataWatcher().getWatchableObjectByte(10) & var1.x()) == var1.x();
   }

   @Override
   public boolean sendCommandFeedback() {
      return MinecraftServer.getServer().worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
   }

   @Override
   public boolean replaceItemInInventory(int var1, ItemStack var2) {
      if (var1 >= 0 && var1 < this.inventory.mainInventory.length) {
         this.inventory.setInventorySlotContents(var1, var2);
         return true;
      }

      int var3 = var1 - 100;
      if (var3 >= 0 && var3 < this.inventory.armorInventory.length) {
         int var5 = var3 + 1;
         if (var2 != null && var2.getItem() != null) {
            if (var2.getItem() instanceof ItemArmor) {
               if (EntityLiving.getArmorPosition(var2) != var5) {
                  return false;
               }
            } else if (var5 != 4 || var2.getItem() != Items.skull && !(var2.getItem() instanceof ItemBlock)) {
               return false;
            }
         }

         this.inventory.setInventorySlotContents(var3 + this.inventory.mainInventory.length, var2);
         return true;
      } else {
         int var4 = var1 - 200;
         if (var4 >= 0 && var4 < this.theInventoryEnderChest.getSizeInventory()) {
            this.theInventoryEnderChest.setInventorySlotContents(var4, var2);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean hasReducedDebug() {
      return this.hasReducedDebug;
   }

   public void setReducedDebug(boolean var1) {
      this.hasReducedDebug = var1;
   }

   public float computeMovementYawRadians(float var1) {
      float var3 = var1;
      if (this.moveForward < 0.0F) {
         var3 += 180.0F;
      }

      float var4 = 1.0F;
      if (this.moveForward < 0.0F) {
         var4 = -0.5F;
      } else if (this.moveForward > 0.0F) {
         var4 = 0.5F;
      } else {
         var4 = 1.0F;
      }

      if (this.moveStrafing > 0.0F) {
         var3 -= 90.0F * var4;
      }

      if (this.moveStrafing < 0.0F) {
         var3 += 90.0F * var4;
      }

      return var3 * (float) (Math.PI / 180.0);
   }

   public boolean isTargetOrFriend() {
      return TargetESP.isEntityPlayer(this) || FriendManager.isFriend(this.getName());
   }
}
