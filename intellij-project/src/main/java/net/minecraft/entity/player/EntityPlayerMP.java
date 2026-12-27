package net.minecraft.entity.player;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityList$EntityEggInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S31PacketWindowProperty;
import net.minecraft.network.play.server.S36PacketSignEditorOpen;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S42PacketCombatEvent;
import net.minecraft.network.play.server.S42PacketCombatEvent$Event;
import net.minecraft.network.play.server.S43PacketCamera;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Team$EnumVisible;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.server.management.UserListOpsEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonSerializableSet;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityPlayerMP extends EntityPlayer implements ICrafting {
   public static final Logger logger = LogManager.getLogger();
   public String translator = "en_US";
   public NetHandlerPlayServer playerNetServerHandler;
   public final MinecraftServer mcServer;
   public final ItemInWorldManager theItemInWorldManager;
   public double managedPosX;
   public double managedPosZ;
   public final List loadedChunks = Lists.newLinkedList();
   public final List destroyedItemsNetCache = Lists.newLinkedList();
   public final StatisticsFile statsFile;
   public float combinedHealth = Float.MIN_VALUE;
   public float lastHealth = -1.0E8F;
   public int lastFoodLevel = -99999999;
   public boolean wasHungry = true;
   public int lastExperience = -99999999;
   public int respawnInvulnerabilityTicks = 60;
   public EntityPlayer$EnumChatVisibility chatVisibility;
   public boolean chatColours = true;
   public long playerLastActiveTime = System.currentTimeMillis();
   public Entity spectatingEntity = null;
   public int currentWindowId;
   public boolean isChangingQuantityOnly;
   public int ping;
   public boolean playerConqueredTheEnd;

   public EntityPlayerMP(MinecraftServer var1, WorldServer var2, GameProfile var3, ItemInWorldManager var4) {
      super(var2, var3);
      var4.thisPlayerMP = this;
      this.theItemInWorldManager = var4;
      BlockPos var6 = var2.getSpawnPoint();
      if (!var2.provider.T() && var2.getWorldInfo().getGameType() != WorldSettings$GameType.ADVENTURE) {
         int var7 = Math.max(5, var1.getSpawnProtectionSize() - 6);
         int var8 = MathHelper.floorDouble(var2.getWorldBorder().getClosestDistance((double)var6.getX(), (double)var6.getZ()));
         if (var8 < var7) {
            var7 = var8;
         }

         if (var8 <= 1) {
            var7 = 1;
         }

         var6 = var2.getTopSolidOrLiquidBlock(var6.add(this.rand.nextInt(var7 * 2) - var7, 0, this.rand.nextInt(var7 * 2) - var7));
      }

      this.mcServer = var1;
      this.statsFile = var1.getConfigurationManager().getPlayerStatsFile(this);
      this.stepHeight = 0.0F;
      this.moveToBlockPosAndAngles(var6, 0.0F, 0.0F);

      while(!var2.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && this.posY < (double)255.0F) {
         this.setPosition(this.posX, this.posY + (double)1.0F, this.posZ);
      }

   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      if (var1.hasKey("playerGameType", 99)) {
         if (MinecraftServer.getServer().getForceGamemode()) {
            this.theItemInWorldManager.setGameType(MinecraftServer.getServer().getGameType());
         } else {
            this.theItemInWorldManager.setGameType(WorldSettings$GameType.getByID(var1.getInteger("playerGameType")));
         }
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setInteger("playerGameType", this.theItemInWorldManager.getGameType().getID());
   }

   public void addExperienceLevel(int var1) {
      super.addExperienceLevel(var1);
      this.lastExperience = -1;
   }

   public void removeExperienceLevel(int var1) {
      super.removeExperienceLevel(var1);
      this.lastExperience = -1;
   }

   public void addSelfToInternalCraftingInventory() {
      this.openContainer.onCraftGuiOpened(this);
   }

   public void X() {
      super.X();
      this.playerNetServerHandler.sendPacket(new S42PacketCombatEvent(this.getCombatTracker(), S42PacketCombatEvent$Event.ENTER_COMBAT));
   }

   public void x() {
      super.x();
      this.playerNetServerHandler.sendPacket(new S42PacketCombatEvent(this.getCombatTracker(), S42PacketCombatEvent$Event.END_COMBAT));
   }

   public void onUpdate() {
      this.theItemInWorldManager.updateBlockRemoving();
      --this.respawnInvulnerabilityTicks;
      if (this.hurtResistantTime > 0) {
         --this.hurtResistantTime;
      }

      this.openContainer.detectAndSendChanges();
      if (!this.worldObj.isRemote && !this.openContainer.canInteractWith(this)) {
         this.closeScreen();
         this.openContainer = this.inventoryContainer;
      }

      while(!this.destroyedItemsNetCache.isEmpty()) {
         int var2 = Math.min(this.destroyedItemsNetCache.size(), Integer.MAX_VALUE);
         int[] var3 = new int[var2];
         Iterator var4 = this.destroyedItemsNetCache.iterator();
         int var5 = 0;

         while(var4.hasNext() && var5 < var2) {
            var3[var5++] = (Integer)var4.next();
            var4.remove();
         }

         this.playerNetServerHandler.sendPacket(new S13PacketDestroyEntities(var3));
      }

      if (!this.loadedChunks.isEmpty()) {
         ArrayList var7 = Lists.newArrayList();
         Iterator var9 = this.loadedChunks.iterator();
         ArrayList var10 = Lists.newArrayList();

         while(var9.hasNext() && var7.size() < 10) {
            ChunkCoordIntPair var11 = (ChunkCoordIntPair)var9.next();
            if (var11 != null) {
               if (this.worldObj.isBlockLoaded(new BlockPos(var11.chunkXPos << 4, 0, var11.chunkZPos << 4))) {
                  Chunk var6 = this.worldObj.getChunkFromChunkCoords(var11.chunkXPos, var11.chunkZPos);
                  if (var6.isPopulated()) {
                     var7.add(var6);
                     var10.addAll(((WorldServer)this.worldObj).getTileEntitiesIn(var11.chunkXPos * 16, 0, var11.chunkZPos * 16, var11.chunkXPos * 16 + 16, 256, var11.chunkZPos * 16 + 16));
                     var9.remove();
                  }
               }
            } else {
               var9.remove();
            }
         }

         if (!var7.isEmpty()) {
            if (var7.size() == 1) {
               this.playerNetServerHandler.sendPacket(new S21PacketChunkData((Chunk)var7.get(0), true, 65535));
            } else {
               this.playerNetServerHandler.sendPacket(new S26PacketMapChunkBulk(var7));
            }

            for(TileEntity var14 : client.util.DecompilerRuntime.<TileEntity>asIterable(var10)) {
               this.sendTileEntityUpdate(var14);
            }

            for(Chunk var15 : client.util.DecompilerRuntime.<Chunk>asIterable(var7)) {
               this.getServerForPlayer().getEntityTracker().R(this, var15);
            }
         }
      }

      Entity var8 = this.getSpectatingEntity();
      if (var8 != this) {
         if (!var8.isEntityAlive()) {
            this.setSpectatingEntity(this);
         } else {
            this.setPositionAndRotation(var8.posX, var8.posY, var8.posZ, var8.rotationYaw, var8.rotationPitch);
            this.mcServer.getConfigurationManager().serverUpdateMountedMovingPlayer(this);
            if (this.isSneaking()) {
               this.setSpectatingEntity(this);
            }
         }
      }

   }

   public void onUpdateEntity() {
      try {
         super.onUpdate();

         for(int var2 = 0; var2 < this.inventory.getSizeInventory(); ++var2) {
            ItemStack var7 = this.inventory.getStackInSlot(var2);
            if (var7 != null && var7.getItem().isMap()) {
               Packet var9 = ((ItemMapBase)var7.getItem()).createMapDataPacket(var7, this.worldObj, this);
               if (var9 != null) {
                  this.playerNetServerHandler.sendPacket(var9);
               }
            }
         }

         if (this.getHealth() != this.lastHealth || this.lastFoodLevel != this.foodStats.getFoodLevel() || this.foodStats.getSaturationLevel() == 0.0F != this.wasHungry) {
            this.playerNetServerHandler.sendPacket(new S06PacketUpdateHealth(this.getHealth(), this.foodStats.getFoodLevel(), this.foodStats.getSaturationLevel()));
            this.lastHealth = this.getHealth();
            this.lastFoodLevel = this.foodStats.getFoodLevel();
            this.wasHungry = this.foodStats.getSaturationLevel() == 0.0F;
         }

         if (this.getHealth() + this.getAbsorptionAmount() != this.combinedHealth) {
            this.combinedHealth = this.getHealth() + this.getAbsorptionAmount();

            for(ScoreObjective var8 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.health))) {
               this.getWorldScoreboard().getValueFromObjective(this.getName(), var8).h(Arrays.asList(this));
            }
         }

         if (this.experienceTotal != this.lastExperience) {
            this.lastExperience = this.experienceTotal;
            this.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(this.experience, this.experienceTotal, this.experienceLevel));
         }

         if (this.ticksExisted % 20 * 5 == 0 && !this.getStatFile().hasAchievementUnlocked(AchievementList.exploreAllBiomes)) {
            this.updateBiomesExplored();
         }

      } catch (Throwable var5) {
         CrashReport var3 = CrashReport.makeCrashReport(var5, "Ticking player");
         CrashReportCategory var4 = var3.makeCategory("Player being ticked");
         this.addEntityCrashInfo(var4);
         throw new ReportedException(var3);
      }
   }

   public void updateBiomesExplored() {
      BiomeGenBase var2 = this.worldObj.getBiomeGenForCoords(new BlockPos(MathHelper.floorDouble(this.posX), 0, MathHelper.floorDouble(this.posZ)));
      String var3 = var2.biomeName;
      JsonSerializableSet var4 = (JsonSerializableSet)this.getStatFile().I(AchievementList.exploreAllBiomes);
      if (var4 == null) {
         var4 = (JsonSerializableSet)this.getStatFile().F(AchievementList.exploreAllBiomes, new JsonSerializableSet());
      }

      var4.add(var3);
      if (this.getStatFile().canUnlockAchievement(AchievementList.exploreAllBiomes) && var4.size() >= BiomeGenBase.explorationBiomesList.size()) {
         HashSet var5 = Sets.newHashSet(BiomeGenBase.explorationBiomesList);

         for(String var7 : client.util.DecompilerRuntime.<String>asIterable(var4)) {
            Iterator var8 = var5.iterator();

            while(var8.hasNext()) {
               BiomeGenBase var9 = (BiomeGenBase)var8.next();
               if (var9.biomeName.equals(var7)) {
                  var8.remove();
               }
            }

            if (var5.isEmpty()) {
               break;
            }
         }

         if (var5.isEmpty()) {
            this.triggerAchievement(AchievementList.exploreAllBiomes);
         }
      }

   }

   public void onDeath(DamageSource var1) {
      if (this.worldObj.getGameRules().getBoolean("showDeathMessages")) {
         Team var3 = this.getTeam();
         if (var3 != null && var3.r() != Team$EnumVisible.ALWAYS) {
            if (var3.r() == Team$EnumVisible.HIDE_FOR_OTHER_TEAMS) {
               this.mcServer.getConfigurationManager().sendMessageToAllTeamMembers(this, this.getCombatTracker().getDeathMessage());
            } else if (var3.r() == Team$EnumVisible.HIDE_FOR_OWN_TEAM) {
               this.mcServer.getConfigurationManager().sendMessageToTeamOrEvryPlayer(this, this.getCombatTracker().getDeathMessage());
            }
         } else {
            this.mcServer.getConfigurationManager().sendChatMsg(this.getCombatTracker().getDeathMessage());
         }
      }

      if (!this.worldObj.getGameRules().getBoolean("keepInventory")) {
         this.inventory.dropAllItems();
      }

      for(ScoreObjective var4 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(this.worldObj.getScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.deathCount))) {
         Score var5 = this.getWorldScoreboard().getValueFromObjective(this.getName(), var4);
         var5.B();
      }

      EntityLivingBase var7 = this.getAttackingEntity();
      if (var7 != null) {
         EntityList$EntityEggInfo var8 = (EntityList$EntityEggInfo)EntityList.entityEggs.get(EntityList.getEntityID(var7));
         if (var8 != null) {
            this.triggerAchievement(var8.H);
         }

         var7.addToPlayerScore(this, this.q1);
      }

      this.triggerAchievement(StatList.deathsStat);
      this.resetStat(StatList.timeSinceDeathStat);
      this.getCombatTracker().reset();
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else {
         boolean var3 = this.mcServer.isDedicatedServer() && this.canPlayersAttack() && "fall".equals(var1.damageType);
         if (!var3 && this.respawnInvulnerabilityTicks > 0 && var1 != DamageSource.outOfWorld) {
            return false;
         } else {
            if (var1 instanceof EntityDamageSource) {
               Entity var4 = var1.getEntity();
               if (var4 instanceof EntityPlayer && !this.canAttackPlayer((EntityPlayer)var4)) {
                  return false;
               }

               if (var4 instanceof EntityArrow) {
                  EntityArrow var5 = (EntityArrow)var4;
                  if (var5.shootingEntity instanceof EntityPlayer && !this.canAttackPlayer((EntityPlayer)var5.shootingEntity)) {
                     return false;
                  }
               }
            }

            return super.attackEntityFrom(var1, var2);
         }
      }
   }

   public boolean canAttackPlayer(EntityPlayer var1) {
      return !this.canPlayersAttack() ? false : super.canAttackPlayer(var1);
   }

   public boolean canPlayersAttack() {
      return this.mcServer.isPVPEnabled();
   }

   public void travelToDimension(int var1) {
      if (this.dimension == 1 && var1 == 1) {
         this.triggerAchievement(AchievementList.P);
         this.worldObj.removeEntity(this);
         this.playerConqueredTheEnd = true;
         this.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(4, 0.0F));
      } else {
         if (this.dimension == 0 && var1 == 1) {
            this.triggerAchievement(AchievementList.K);
            BlockPos var3 = this.mcServer.worldServerForDimension(var1).getSpawnCoordinate();
            if (var3 != null) {
               this.playerNetServerHandler.setPlayerLocation((double)var3.getX(), (double)var3.getY(), (double)var3.getZ(), 0.0F, 0.0F);
            }

            var1 = 1;
         } else {
            this.triggerAchievement(AchievementList.g);
         }

         this.mcServer.getConfigurationManager().U(this, var1);
         this.lastExperience = -1;
         this.lastHealth = -1.0F;
         this.lastFoodLevel = -1;
      }

   }

   public boolean isSpectatedByPlayer(EntityPlayerMP var1) {
      return var1.isSpectator() ? this.getSpectatingEntity() == this : (this.isSpectator() ? false : super.isSpectatedByPlayer(var1));
   }

   public void sendTileEntityUpdate(TileEntity var1) {
      if (var1 != null) {
         Packet var2 = var1.getDescriptionPacket();
         if (var2 != null) {
            this.playerNetServerHandler.sendPacket(var2);
         }
      }

   }

   public void onItemPickup(Entity var1, int var2) {
      super.onItemPickup(var1, var2);
      this.openContainer.detectAndSendChanges();
   }

   public EntityPlayer$EnumStatus trySleep(BlockPos var1) {
      EntityPlayer$EnumStatus var2 = super.trySleep(var1);
      if (var2 == EntityPlayer$EnumStatus.OK) {
         S0APacketUseBed var3 = new S0APacketUseBed(this, var1);
         this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntity(this, var3);
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.playerNetServerHandler.sendPacket(var3);
      }

      return var2;
   }

   public void wakeUpPlayer(boolean var1, boolean var2, boolean var3) {
      if (this.isPlayerSleeping()) {
         this.getServerForPlayer().getEntityTracker().d(this, new S0BPacketAnimation(this, 2));
      }

      super.wakeUpPlayer(var1, var2, var3);
      if (this.playerNetServerHandler != null) {
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
      }

   }

   public void mountEntity(Entity var1) {
      Entity var2 = this.ridingEntity;
      super.mountEntity(var1);
      if (var1 != var2) {
         this.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this, this.ridingEntity));
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
      }

   }

   public void updateFallState(double var1, boolean var3, Block var4, BlockPos var5) {
   }

   public void handleFalling(double var1, boolean var3) {
      int var4 = MathHelper.floorDouble(this.posX);
      int var5 = MathHelper.floorDouble(this.posY - (double)0.2F);
      int var6 = MathHelper.floorDouble(this.posZ);
      BlockPos var7 = new BlockPos(var4, var5, var6);
      Block var8 = this.worldObj.getBlockState(var7).getBlock();
      if (var8.getMaterial() == Material.air) {
         Block var9 = this.worldObj.getBlockState(var7.down()).getBlock();
         if (var9 instanceof BlockFence || var9 instanceof BlockWall || var9 instanceof BlockFenceGate) {
            var7 = var7.down();
            var8 = this.worldObj.getBlockState(var7).getBlock();
         }
      }

      super.updateFallState(var1, var3, var8, var7);
   }

   public void openEditSign(TileEntitySign var1) {
      var1.setPlayer(this);
      this.playerNetServerHandler.sendPacket(new S36PacketSignEditorOpen(var1.getPos()));
   }

   public void getNextWindowId() {
      this.currentWindowId = this.currentWindowId % 100 + 1;
   }

   public void displayGui(IInteractionObject var1) {
      this.getNextWindowId();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, var1.getGuiID(), var1.getDisplayName()));
      this.openContainer = var1.createContainer(this.inventory, this);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   public void displayGUIChest(IInventory var1) {
      if (this.openContainer != this.inventoryContainer) {
         this.closeScreen();
      }

      if (var1 instanceof ILockableContainer var3) {
         if (var3.isLocked() && !this.canOpen(var3.getLockCode()) && !this.isSpectator()) {
            this.playerNetServerHandler.sendPacket(new S02PacketChat(new ChatComponentTranslation("container.isLocked", new Object[]{var1.getDisplayName()}), (byte)2));
            this.playerNetServerHandler.sendPacket(new S29PacketSoundEffect("random.door_close", this.posX, this.posY, this.posZ, 1.0F, 1.0F));
            return;
         }
      }

      this.getNextWindowId();
      if (var1 instanceof IInteractionObject) {
         this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, ((IInteractionObject)var1).getGuiID(), var1.getDisplayName(), var1.getSizeInventory()));
         this.openContainer = ((IInteractionObject)var1).createContainer(this.inventory, this);
      } else {
         this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, "minecraft:container", var1.getDisplayName(), var1.getSizeInventory()));
         this.openContainer = new ContainerChest(this.inventory, var1, this);
      }

      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   public void displayVillagerTradeGui(IMerchant var1) {
      this.getNextWindowId();
      this.openContainer = new ContainerMerchant(this.inventory, var1, this.worldObj);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
      InventoryMerchant var2 = ((ContainerMerchant)this.openContainer).getMerchantInventory();
      IChatComponent var3 = var1.getDisplayName();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, "minecraft:villager", var3, var2.getSizeInventory()));
      MerchantRecipeList var4 = var1.getRecipes(this);
      if (var4 != null) {
         PacketBuffer var5 = new PacketBuffer(Unpooled.buffer());
         var5.writeInt(this.currentWindowId);
         var4.writeToBuf(var5);
         this.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|TrList", var5));
      }

   }

   public void displayGUIHorse(EntityHorse var1, IInventory var2) {
      if (this.openContainer != this.inventoryContainer) {
         this.closeScreen();
      }

      this.getNextWindowId();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, "EntityHorse", var2.getDisplayName(), var2.getSizeInventory(), var1.getEntityId()));
      this.openContainer = new ContainerHorseInventory(this.inventory, var2, var1, this);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   public void displayGUIBook(ItemStack var1) {
      Item var2 = var1.getItem();
      if (var2 == Items.written_book) {
         this.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|BOpen", new PacketBuffer(Unpooled.buffer())));
      }

   }

   public void sendSlotContents(Container var1, int var2, ItemStack var3) {
      if (!(var1.getSlot(var2) instanceof SlotCrafting) && !this.isChangingQuantityOnly) {
         this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(var1.windowId, var2, var3));
      }

   }

   public void sendContainerToPlayer(Container var1) {
      this.updateCraftingInventory(var1, var1.getInventory());
   }

   public void updateCraftingInventory(Container var1, List var2) {
      this.playerNetServerHandler.sendPacket(new S30PacketWindowItems(var1.windowId, var2));
      this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(-1, -1, this.inventory.getItemStack()));
   }

   public void sendProgressBarUpdate(Container var1, int var2, int var3) {
      this.playerNetServerHandler.sendPacket(new S31PacketWindowProperty(var1.windowId, var2, var3));
   }

   public void sendAllWindowProperties(Container var1, IInventory var2) {
      for(int var4 = 0; var4 < var2.getFieldCount(); ++var4) {
         this.playerNetServerHandler.sendPacket(new S31PacketWindowProperty(var1.windowId, var4, var2.getField(var4)));
      }

   }

   public void closeScreen() {
      this.playerNetServerHandler.sendPacket(new S2EPacketCloseWindow(this.openContainer.windowId));
      this.closeContainer();
   }

   public void updateHeldItem() {
      if (!this.isChangingQuantityOnly) {
         this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(-1, -1, this.inventory.getItemStack()));
      }

   }

   public void closeContainer() {
      this.openContainer.onContainerClosed(this);
      this.openContainer = this.inventoryContainer;
   }

   public void setEntityActionState(float var1, float var2, boolean var3, boolean var4) {
      if (this.ridingEntity != null) {
         if (var1 >= -1.0F && var1 <= 1.0F) {
            this.moveStrafing = var1;
         }

         if (var2 >= -1.0F && var2 <= 1.0F) {
            this.moveForward = var2;
         }

         this.isJumping = var3;
         this.setSneaking(var4);
      }

   }

   public void addStat(StatBase var1, int var2) {
      if (var1 != null) {
         this.statsFile.increaseStat(this, var1, var2);

         for(ScoreObjective var5 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(this.getWorldScoreboard().getObjectivesFromCriteria(var1.getCriteria()))) {
            this.getWorldScoreboard().getValueFromObjective(this.getName(), var5).Z(var2);
         }

         if (this.statsFile.M()) {
            this.statsFile.s(this);
         }
      }

   }

   public void resetStat(StatBase var1) {
      if (var1 != null) {
         this.statsFile.unlockAchievement(this, var1, 0);

         for(ScoreObjective var4 : client.util.DecompilerRuntime.<ScoreObjective>asIterable(this.getWorldScoreboard().getObjectivesFromCriteria(var1.getCriteria()))) {
            this.getWorldScoreboard().getValueFromObjective(this.getName(), var4).setScorePoints(0);
         }

         if (this.statsFile.M()) {
            this.statsFile.s(this);
         }
      }

   }

   public void mountEntityAndWakeUp() {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.mountEntity(this);
      }

      if (this.sleeping) {
         this.wakeUpPlayer(true, false, false);
      }

   }

   public void setPlayerHealthUpdated() {
      this.lastHealth = -1.0E8F;
   }

   public void addChatComponentMessage(IChatComponent var1) {
      this.playerNetServerHandler.sendPacket(new S02PacketChat(var1));
   }

   public void onItemUseFinish() {
      this.playerNetServerHandler.sendPacket(new S19PacketEntityStatus(this, (byte)9));
      super.onItemUseFinish();
   }

   public void setItemInUse(ItemStack var1, int var2) {
      super.setItemInUse(var1, var2);
      if (var1 != null && var1.getItem() != null && var1.getItem().getItemUseAction(var1) == EnumAction.EAT) {
         this.getServerForPlayer().getEntityTracker().d(this, new S0BPacketAnimation(this, 3));
      }

   }

   public void clonePlayer(EntityPlayer var1, boolean var2) {
      super.clonePlayer(var1, var2);
      this.lastExperience = -1;
      this.lastHealth = -1.0F;
      this.lastFoodLevel = -1;
      this.destroyedItemsNetCache.addAll(((EntityPlayerMP)var1).destroyedItemsNetCache);
   }

   public void onNewPotionEffect(PotionEffect var1) {
      super.onNewPotionEffect(var1);
      this.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.getEntityId(), var1));
   }

   public void onChangedPotionEffect(PotionEffect var1, boolean var2) {
      super.onChangedPotionEffect(var1, var2);
      this.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.getEntityId(), var1));
   }

   public void onFinishedPotionEffect(PotionEffect var1) {
      super.onFinishedPotionEffect(var1);
      this.playerNetServerHandler.sendPacket(new S1EPacketRemoveEntityEffect(this.getEntityId(), var1));
   }

   public void setPositionAndUpdate(double var1, double var3, double var5) {
      this.playerNetServerHandler.setPlayerLocation(var1, var3, var5, this.rotationYaw, this.rotationPitch);
   }

   public void onCriticalHit(Entity var1) {
      this.getServerForPlayer().getEntityTracker().d(this, new S0BPacketAnimation(var1, 4));
   }

   public void onEnchantmentCritical(Entity var1) {
      this.getServerForPlayer().getEntityTracker().d(this, new S0BPacketAnimation(var1, 5));
   }

   public void sendPlayerAbilities() {
      if (this.playerNetServerHandler != null) {
         this.playerNetServerHandler.sendPacket(new S39PacketPlayerAbilities(this.capabilities));
         this.updatePotionMetadata();
      }

   }

   public WorldServer getServerForPlayer() {
      return (WorldServer)this.worldObj;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.theItemInWorldManager.setGameType(var1);
      this.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(3, (float)var1.getID()));
      if (var1 == WorldSettings$GameType.SPECTATOR) {
         this.mountEntity((Entity)null);
      } else {
         this.setSpectatingEntity(this);
      }

      this.sendPlayerAbilities();
      this.markPotionsDirty();
   }

   public boolean isSpectator() {
      return this.theItemInWorldManager.getGameType() == WorldSettings$GameType.SPECTATOR;
   }

   public void addChatMessage(IChatComponent var1) {
      this.playerNetServerHandler.sendPacket(new S02PacketChat(var1));
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      if ("seed".equals(var2) && !this.mcServer.isDedicatedServer()) {
         return true;
      } else if (!"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2) && !"trigger".equals(var2)) {
         if (this.mcServer.getConfigurationManager().canSendCommands(this.getGameProfile())) {
            UserListOpsEntry var3 = (UserListOpsEntry)this.mcServer.getConfigurationManager().getOppedPlayers().getEntry(this.getGameProfile());
            return var3 != null ? var3.getPermissionLevel() >= var1 : this.mcServer.getOpPermissionLevel() >= var1;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public String getPlayerIP() {
      String var1 = this.playerNetServerHandler.netManager.getRemoteAddress().toString();
      var1 = var1.substring(var1.indexOf("/") + 1);
      var1 = var1.substring(0, var1.indexOf(":"));
      return var1;
   }

   public void handleClientSettings(C15PacketClientSettings var1) {
      this.translator = var1.getLang();
      this.chatVisibility = var1.getChatVisibility();
      this.chatColours = var1.isColorsEnabled();
      this.getDataWatcher().updateObject(10, (byte)var1.getModelPartFlags());
   }

   public EntityPlayer$EnumChatVisibility getChatVisibility() {
      return this.chatVisibility;
   }

   public void loadResourcePack(String var1, String var2) {
      this.playerNetServerHandler.sendPacket(new S48PacketResourcePackSend(var1, var2));
   }

   public BlockPos getPosition() {
      return new BlockPos(this.posX, this.posY + (double)0.5F, this.posZ);
   }

   public void markPlayerActive() {
      this.playerLastActiveTime = MinecraftServer.getCurrentTimeMillis();
   }

   public StatisticsFile getStatFile() {
      return this.statsFile;
   }

   public void removeEntity(Entity var1) {
      if (var1 instanceof EntityPlayer) {
         this.playerNetServerHandler.sendPacket(new S13PacketDestroyEntities(new int[]{var1.getEntityId()}));
      } else {
         this.destroyedItemsNetCache.add(var1.getEntityId());
      }

   }

   public void updatePotionMetadata() {
      if (this.isSpectator()) {
         this.resetPotionEffectMetadata();
         this.setInvisible(true);
      } else {
         super.updatePotionMetadata();
      }

      this.getServerForPlayer().getEntityTracker().w(this);
   }

   public Entity getSpectatingEntity() {
      return (Entity)(this.spectatingEntity == null ? this : this.spectatingEntity);
   }

   public void setSpectatingEntity(Entity var1) {
      Entity var2 = this.getSpectatingEntity();
      this.spectatingEntity = (Entity)(var1 == null ? this : var1);
      if (var2 != this.spectatingEntity) {
         this.playerNetServerHandler.sendPacket(new S43PacketCamera(this.spectatingEntity));
         this.setPositionAndUpdate(this.spectatingEntity.posX, this.spectatingEntity.posY, this.spectatingEntity.posZ);
      }

   }

   public void attackTargetEntityWithCurrentItem(Entity var1) {
      if (this.theItemInWorldManager.getGameType() == WorldSettings$GameType.SPECTATOR) {
         this.setSpectatingEntity(var1);
      } else {
         super.attackTargetEntityWithCurrentItem(var1);
      }

   }

   public long getLastActiveTime() {
      return this.playerLastActiveTime;
   }

   public IChatComponent getTabListDisplayName() {
      return null;
   }
}
