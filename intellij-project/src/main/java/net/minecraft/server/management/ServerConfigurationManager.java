package net.minecraft.server.management;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem$Action;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.network.play.server.S44PacketWorldBorder;
import net.minecraft.network.play.server.S44PacketWorldBorder$Action;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.demo.DemoWorldManager;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ServerConfigurationManager {
   public static final File FILE_PLAYERBANS = new File("banned-players.json");
   public static final File FILE_IPBANS = new File("banned-ips.json");
   public static final File FILE_OPS = new File("ops.json");
   public static final File FILE_WHITELIST = new File("whitelist.json");
   public static final Logger logger = LogManager.getLogger();
   public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
   public final MinecraftServer mcServer;
   public final List playerEntityList = Lists.newArrayList();
   public final Map uuidToPlayerMap = Maps.newHashMap();
   public final UserListBans bannedPlayers;
   public final BanList bannedIPs;
   public final UserListOps ops;
   public final UserListWhitelist whiteListedPlayers;
   public final Map playerStatFiles;
   public IPlayerFileData playerNBTManagerObj;
   public boolean whiteListEnforced;
   public int maxPlayers;
   public int viewDistance;
   public WorldSettings$GameType gameType;
   public boolean commandsAllowedForAll;
   public int playerPingIndex;

   public ServerConfigurationManager(MinecraftServer var1) {
      this.bannedPlayers = new UserListBans(FILE_PLAYERBANS);
      this.bannedIPs = new BanList(FILE_IPBANS);
      this.ops = new UserListOps(FILE_OPS);
      this.whiteListedPlayers = new UserListWhitelist(FILE_WHITELIST);
      this.playerStatFiles = Maps.newHashMap();
      this.mcServer = var1;
      this.bannedPlayers.setLanServer(false);
      this.bannedIPs.setLanServer(false);
      this.maxPlayers = 8;
   }

   public void d(NetworkManager var1, EntityPlayerMP var2) {
      GameProfile var4 = var2.getGameProfile();
      PlayerProfileCache var5 = this.mcServer.getPlayerProfileCache();
      GameProfile var6 = var5.getProfileByUUID(var4.getId());
      String var7 = var6 == null ? var4.getName() : var6.getName();
      var5.addEntry(var4);
      NBTTagCompound var8 = this.readPlayerDataFromFile(var2);
      var2.setWorld(this.mcServer.worldServerForDimension(var2.dimension));
      var2.theItemInWorldManager.setWorld((WorldServer)var2.worldObj);
      String var9 = "local";
      if (var1.getRemoteAddress() != null) {
         var9 = var1.getRemoteAddress().toString();
      }

      Logger var10000 = logger;
      String var10001 = var2.getName();
      int var10003 = var2.getEntityId();
      double var17 = var2.posZ;
      double var19 = var2.posY;
      double var21 = var2.posX;
      int var23 = var10003;
      var10000.info(var10001 + "[" + var9 + "] logged in with entity id " + var23 + " at (" + var21 + ", " + var19 + ", " + var17 + ")");
      WorldServer var10 = this.mcServer.worldServerForDimension(var2.dimension);
      WorldInfo var11 = var10.getWorldInfo();
      BlockPos var12 = var10.getSpawnPoint();
      this.setPlayerGameTypeBasedOnOther(var2, (EntityPlayerMP)null, var10);
      NetHandlerPlayServer var13 = new NetHandlerPlayServer(this.mcServer, var1, var2);
      var13.sendPacket(new S01PacketJoinGame(var2.getEntityId(), var2.theItemInWorldManager.getGameType(), var11.isHardcoreModeEnabled(), var10.provider.getDimensionId(), var10.getDifficulty(), this.getMaxPlayers(), var11.getTerrainType(), var10.getGameRules().getBoolean("reducedDebugInfo")));
      var13.sendPacket(new S3FPacketCustomPayload("MC|Brand", (new PacketBuffer(Unpooled.buffer())).writeString(this.getServerInstance().getServerModName())));
      var13.sendPacket(new S41PacketServerDifficulty(var11.getDifficulty(), var11.isDifficultyLocked()));
      var13.sendPacket(new S05PacketSpawnPosition(var12));
      var13.sendPacket(new S39PacketPlayerAbilities(var2.capabilities));
      var13.sendPacket(new S09PacketHeldItemChange(var2.inventory.currentItem));
      var2.getStatFile().w();
      var2.getStatFile().sendAchievements(var2);
      this.sendScoreboard((ServerScoreboard)var10.getScoreboard(), var2);
      this.mcServer.refreshStatusNextTick();
      ChatComponentTranslation var14;
      if (!var2.getName().equalsIgnoreCase(var7)) {
         var14 = new ChatComponentTranslation("multiplayer.player.joined.renamed", new Object[]{var2.getDisplayName(), var7});
      } else {
         var14 = new ChatComponentTranslation("multiplayer.player.joined", new Object[]{var2.getDisplayName()});
      }

      var14.getChatStyle().setColor(EnumChatFormatting.YELLOW);
      this.sendChatMsg(var14);
      this.playerLoggedIn(var2);
      var13.setPlayerLocation(var2.posX, var2.posY, var2.posZ, var2.rotationYaw, var2.rotationPitch);
      this.updateTimeAndWeatherForPlayer(var2, var10);
      if (this.mcServer.getResourcePackUrl().length() > 0) {
         var2.loadResourcePack(this.mcServer.getResourcePackUrl(), this.mcServer.getResourcePackHash());
      }

      for(PotionEffect var16 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var2.getActivePotionEffects())) {
         var13.sendPacket(new S1DPacketEntityEffect(var2.getEntityId(), var16));
      }

      var2.addSelfToInternalCraftingInventory();
      if (var8 != null && var8.hasKey("Riding", 10)) {
         Entity var25 = EntityList.createEntityFromNBT(var8.getCompoundTag("Riding"), var10);
         if (var25 != null) {
            var25.forceSpawn = true;
            var10.spawnEntityInWorld(var25);
            var2.mountEntity(var25);
            var25.forceSpawn = false;
         }
      }

   }

   public void sendScoreboard(ServerScoreboard var1, EntityPlayerMP var2) {
      HashSet var4 = Sets.newHashSet();

      for(ScorePlayerTeam var6 : client.util.DecompilerRuntime.<ScorePlayerTeam>asIterable(var1.getTeams())) {
         var2.playerNetServerHandler.sendPacket(new S3EPacketTeams(var6, 0));
      }

      for(int var9 = 0; var9 < 19; ++var9) {
         ScoreObjective var10 = var1.getObjectiveInDisplaySlot(var9);
         if (var10 != null && !var4.contains(var10)) {
            for(Packet var8 : client.util.DecompilerRuntime.<Packet>asIterable(var1.c(var10))) {
               var2.playerNetServerHandler.sendPacket(var8);
            }

            var4.add(var10);
         }
      }

   }

   public void setPlayerManager(WorldServer[] var1) {
      this.playerNBTManagerObj = var1[0].getSaveHandler().getPlayerNBTManager();
      var1[0].getWorldBorder().addListener(new ServerConfigurationManager$1(this));
   }

   public void preparePlayer(EntityPlayerMP var1, WorldServer var2) {
      WorldServer var3 = var1.getServerForPlayer();
      if (var2 != null) {
         var2.getPlayerManager().removePlayer(var1);
      }

      var3.getPlayerManager().addPlayer(var1);
      var3.theChunkProviderServer.originalLoadChunk((int)var1.posX >> 4, (int)var1.posZ >> 4);
   }

   public int getEntityViewDistance() {
      return PlayerManager.getFurthestViewableBlock(this.getViewDistance());
   }

   public NBTTagCompound readPlayerDataFromFile(EntityPlayerMP var1) {
      NBTTagCompound var3 = this.mcServer.worldServers[0].getWorldInfo().getPlayerNBTTagCompound();
      NBTTagCompound var4;
      if (var1.getName().equals(this.mcServer.getServerOwner()) && var3 != null) {
         var1.readFromNBT(var3);
         var4 = var3;
         logger.debug("loading single player");
      } else {
         var4 = this.playerNBTManagerObj.readPlayerData(var1);
      }

      return var4;
   }

   public void writePlayerData(EntityPlayerMP var1) {
      this.playerNBTManagerObj.writePlayerData(var1);
      StatisticsFile var2 = (StatisticsFile)this.playerStatFiles.get(var1.getUniqueID());
      if (var2 != null) {
         var2.saveStatFile();
      }

   }

   public void playerLoggedIn(EntityPlayerMP var1) {
      this.playerEntityList.add(var1);
      this.uuidToPlayerMap.put(var1.getUniqueID(), var1);
      this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem$Action.ADD_PLAYER, new EntityPlayerMP[]{var1}));
      WorldServer var3 = this.mcServer.worldServerForDimension(var1.dimension);
      var3.spawnEntityInWorld(var1);
      this.preparePlayer(var1, (WorldServer)null);

      for(int var4 = 0; var4 < this.playerEntityList.size(); ++var4) {
         EntityPlayerMP var5 = (EntityPlayerMP)this.playerEntityList.get(var4);
         var1.playerNetServerHandler.sendPacket(new S38PacketPlayerListItem(S38PacketPlayerListItem$Action.ADD_PLAYER, new EntityPlayerMP[]{var5}));
      }

   }

   public void serverUpdateMountedMovingPlayer(EntityPlayerMP var1) {
      var1.getServerForPlayer().getPlayerManager().updateMountedMovingPlayer(var1);
   }

   public void playerLoggedOut(EntityPlayerMP var1) {
      var1.triggerAchievement(StatList.leaveGameStat);
      this.writePlayerData(var1);
      WorldServer var2 = var1.getServerForPlayer();
      if (var1.ridingEntity != null) {
         var2.removePlayerEntityDangerously(var1.ridingEntity);
         logger.debug("removing player mount");
      }

      var2.removeEntity(var1);
      var2.getPlayerManager().removePlayer(var1);
      this.playerEntityList.remove(var1);
      UUID var3 = var1.getUniqueID();
      EntityPlayerMP var4 = (EntityPlayerMP)this.uuidToPlayerMap.get(var3);
      if (var4 == var1) {
         this.uuidToPlayerMap.remove(var3);
         this.playerStatFiles.remove(var3);
      }

      this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem$Action.REMOVE_PLAYER, new EntityPlayerMP[]{var1}));
   }

   public String allowUserToConnect(SocketAddress var1, GameProfile var2) {
      if (this.bannedPlayers.isBanned(var2)) {
         UserListBansEntry var5 = (UserListBansEntry)this.bannedPlayers.getEntry(var2);
         String var6 = "You are banned from this server!\nReason: " + var5.getBanReason();
         if (var5.getBanEndDate() != null) {
            var6 = var6 + "\nYour ban will be removed on " + dateFormat.format(var5.getBanEndDate());
         }

         return var6;
      } else if (!this.canJoin(var2)) {
         return "You are not white-listed on this server!";
      } else if (this.bannedIPs.isBanned(var1)) {
         IPBanEntry var3 = this.bannedIPs.getBanEntry(var1);
         String var4 = "Your IP address is banned from this server!\nReason: " + var3.getBanReason();
         if (var3.getBanEndDate() != null) {
            var4 = var4 + "\nYour ban will be removed on " + dateFormat.format(var3.getBanEndDate());
         }

         return var4;
      } else {
         return this.playerEntityList.size() >= this.maxPlayers && !this.bypassesPlayerLimit(var2) ? "The server is full!" : null;
      }
   }

   public EntityPlayerMP createPlayerForUser(GameProfile var1) {
      UUID var3 = EntityPlayer.getUUID(var1);
      ArrayList var4 = Lists.newArrayList();

      for(int var5 = 0; var5 < this.playerEntityList.size(); ++var5) {
         EntityPlayerMP var6 = (EntityPlayerMP)this.playerEntityList.get(var5);
         if (var6.getUniqueID().equals(var3)) {
            var4.add(var6);
         }
      }

      EntityPlayerMP var8 = (EntityPlayerMP)this.uuidToPlayerMap.get(var1.getId());
      if (var8 != null && !var4.contains(var8)) {
         var4.add(var8);
      }

      for(EntityPlayerMP var7 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(var4)) {
         var7.playerNetServerHandler.kickPlayerFromServer("You logged in from another location");
      }

      Object var10;
      if (this.mcServer.isDemo()) {
         var10 = new DemoWorldManager(this.mcServer.worldServerForDimension(0));
      } else {
         var10 = new ItemInWorldManager(this.mcServer.worldServerForDimension(0));
      }

      return new EntityPlayerMP(this.mcServer, this.mcServer.worldServerForDimension(0), var1, (ItemInWorldManager)var10);
   }

   public EntityPlayerMP recreatePlayerEntity(EntityPlayerMP var1, int var2, boolean var3) {
      var1.getServerForPlayer().getEntityTracker().removePlayerFromTrackers(var1);
      var1.getServerForPlayer().getEntityTracker().untrackEntity(var1);
      var1.getServerForPlayer().getPlayerManager().removePlayer(var1);
      this.playerEntityList.remove(var1);
      this.mcServer.worldServerForDimension(var1.dimension).removePlayerEntityDangerously(var1);
      BlockPos var5 = var1.getBedLocation();
      boolean var6 = var1.isSpawnForced();
      var1.dimension = var2;
      Object var7;
      if (this.mcServer.isDemo()) {
         var7 = new DemoWorldManager(this.mcServer.worldServerForDimension(var1.dimension));
      } else {
         var7 = new ItemInWorldManager(this.mcServer.worldServerForDimension(var1.dimension));
      }

      EntityPlayerMP var8 = new EntityPlayerMP(this.mcServer, this.mcServer.worldServerForDimension(var1.dimension), var1.getGameProfile(), (ItemInWorldManager)var7);
      var8.playerNetServerHandler = var1.playerNetServerHandler;
      var8.clonePlayer(var1, var3);
      var8.setEntityId(var1.getEntityId());
      var8.setCommandStats(var1);
      WorldServer var9 = this.mcServer.worldServerForDimension(var1.dimension);
      this.setPlayerGameTypeBasedOnOther(var8, var1, var9);
      if (var5 != null) {
         BlockPos var10 = EntityPlayer.getBedSpawnLocation(this.mcServer.worldServerForDimension(var1.dimension), var5, var6);
         if (var10 != null) {
            var8.setLocationAndAngles((double)((float)var10.getX() + 0.5F), (double)((float)var10.getY() + 0.1F), (double)((float)var10.getZ() + 0.5F), 0.0F, 0.0F);
            var8.setSpawnPoint(var5, var6);
         } else {
            var8.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(0, 0.0F));
         }
      }

      var9.theChunkProviderServer.originalLoadChunk((int)var8.posX >> 4, (int)var8.posZ >> 4);

      while(!var9.getCollidingBoundingBoxes(var8, var8.getEntityBoundingBox()).isEmpty() && var8.posY < (double)256.0F) {
         var8.setPosition(var8.posX, var8.posY + (double)1.0F, var8.posZ);
      }

      var8.playerNetServerHandler.sendPacket(new S07PacketRespawn(var8.dimension, var8.worldObj.getDifficulty(), var8.worldObj.getWorldInfo().getTerrainType(), var8.theItemInWorldManager.getGameType()));
      BlockPos var11 = var9.getSpawnPoint();
      var8.playerNetServerHandler.setPlayerLocation(var8.posX, var8.posY, var8.posZ, var8.rotationYaw, var8.rotationPitch);
      var8.playerNetServerHandler.sendPacket(new S05PacketSpawnPosition(var11));
      var8.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(var8.experience, var8.experienceTotal, var8.experienceLevel));
      this.updateTimeAndWeatherForPlayer(var8, var9);
      var9.getPlayerManager().addPlayer(var8);
      var9.spawnEntityInWorld(var8);
      this.playerEntityList.add(var8);
      this.uuidToPlayerMap.put(var8.getUniqueID(), var8);
      var8.addSelfToInternalCraftingInventory();
      var8.setHealth(var8.getHealth());
      return var8;
   }

   public void U(EntityPlayerMP var1, int var2) {
      int var4 = var1.dimension;
      WorldServer var5 = this.mcServer.worldServerForDimension(var1.dimension);
      var1.dimension = var2;
      WorldServer var6 = this.mcServer.worldServerForDimension(var1.dimension);
      var1.playerNetServerHandler.sendPacket(new S07PacketRespawn(var1.dimension, var1.worldObj.getDifficulty(), var1.worldObj.getWorldInfo().getTerrainType(), var1.theItemInWorldManager.getGameType()));
      var5.removePlayerEntityDangerously(var1);
      var1.isDead = false;
      this.T(var1, var4, var5, var6);
      this.preparePlayer(var1, var5);
      var1.playerNetServerHandler.setPlayerLocation(var1.posX, var1.posY, var1.posZ, var1.rotationYaw, var1.rotationPitch);
      var1.theItemInWorldManager.setWorld(var6);
      this.updateTimeAndWeatherForPlayer(var1, var6);
      this.syncPlayerInventory(var1);

      for(PotionEffect var8 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var1.getActivePotionEffects())) {
         var1.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(var1.getEntityId(), var8));
      }

   }

   public void T(Entity var1, int var2, WorldServer var3, WorldServer var4) {
      double var6 = var1.posX;
      double var8 = var1.posZ;
      double var10 = (double)8.0F;
      float var12 = var1.rotationYaw;
      var3.theProfiler.startSection("moving");
      if (var1.dimension == -1) {
         var6 = MathHelper.clampDouble(var6 / var10, var4.getWorldBorder().v() + (double)16.0F, var4.getWorldBorder().T() - (double)16.0F);
         var8 = MathHelper.clampDouble(var8 / var10, var4.getWorldBorder().y() + (double)16.0F, var4.getWorldBorder().U() - (double)16.0F);
         var1.setLocationAndAngles(var6, var1.posY, var8, var1.rotationYaw, var1.rotationPitch);
         if (var1.isEntityAlive()) {
            var3.updateEntityWithOptionalForce(var1, false);
         }
      } else if (var1.dimension == 0) {
         var6 = MathHelper.clampDouble(var6 * var10, var4.getWorldBorder().v() + (double)16.0F, var4.getWorldBorder().T() - (double)16.0F);
         var8 = MathHelper.clampDouble(var8 * var10, var4.getWorldBorder().y() + (double)16.0F, var4.getWorldBorder().U() - (double)16.0F);
         var1.setLocationAndAngles(var6, var1.posY, var8, var1.rotationYaw, var1.rotationPitch);
         if (var1.isEntityAlive()) {
            var3.updateEntityWithOptionalForce(var1, false);
         }
      } else {
         BlockPos var13;
         if (var2 == 1) {
            var13 = var4.getSpawnPoint();
         } else {
            var13 = var4.getSpawnCoordinate();
         }

         var6 = (double)var13.getX();
         var1.posY = (double)var13.getY();
         var8 = (double)var13.getZ();
         var1.setLocationAndAngles(var6, var1.posY, var8, 90.0F, 0.0F);
         if (var1.isEntityAlive()) {
            var3.updateEntityWithOptionalForce(var1, false);
         }
      }

      var3.theProfiler.endSection();
      if (var2 != 1) {
         var3.theProfiler.startSection("placing");
         var6 = (double)MathHelper.clamp_int((int)var6, -29999872, 29999872);
         var8 = (double)MathHelper.clamp_int((int)var8, -29999872, 29999872);
         if (var1.isEntityAlive()) {
            var1.setLocationAndAngles(var6, var1.posY, var8, var1.rotationYaw, var1.rotationPitch);
            var4.getDefaultTeleporter().placeInPortal(var1, var12);
            var4.spawnEntityInWorld(var1);
            var4.updateEntityWithOptionalForce(var1, false);
         }

         var3.theProfiler.endSection();
      }

      var1.setWorld(var4);
   }

   public void onTick() {
      if (++this.playerPingIndex > 600) {
         this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem$Action.UPDATE_LATENCY, this.playerEntityList));
         this.playerPingIndex = 0;
      }

   }

   public void sendPacketToAllPlayers(Packet var1) {
      for(int var3 = 0; var3 < this.playerEntityList.size(); ++var3) {
         ((EntityPlayerMP)this.playerEntityList.get(var3)).playerNetServerHandler.sendPacket(var1);
      }

   }

   public void sendPacketToAllPlayersInDimension(Packet var1, int var2) {
      for(int var4 = 0; var4 < this.playerEntityList.size(); ++var4) {
         EntityPlayerMP var5 = (EntityPlayerMP)this.playerEntityList.get(var4);
         if (var5.dimension == var2) {
            var5.playerNetServerHandler.sendPacket(var1);
         }
      }

   }

   public void sendMessageToAllTeamMembers(EntityPlayer var1, IChatComponent var2) {
      Team var4 = var1.getTeam();
      if (var4 != null) {
         for(String var6 : client.util.DecompilerRuntime.<String>asIterable(var4.getMembershipCollection())) {
            EntityPlayerMP var7 = this.getPlayerByUsername(var6);
            if (var7 != null && var7 != var1) {
               var7.addChatMessage(var2);
            }
         }
      }

   }

   public void sendMessageToTeamOrEvryPlayer(EntityPlayer var1, IChatComponent var2) {
      Team var4 = var1.getTeam();
      if (var4 == null) {
         this.sendChatMsg(var2);
      } else {
         for(int var5 = 0; var5 < this.playerEntityList.size(); ++var5) {
            EntityPlayerMP var6 = (EntityPlayerMP)this.playerEntityList.get(var5);
            if (var6.getTeam() != var4) {
               var6.addChatMessage(var2);
            }
         }
      }

   }

   public String U(boolean var1) {
      String var3 = "";
      ArrayList var4 = Lists.newArrayList(this.playerEntityList);

      for(int var5 = 0; var5 < var4.size(); ++var5) {
         if (var5 > 0) {
            var3 = var3 + ", ";
         }

         var3 = var3 + ((EntityPlayerMP)var4.get(var5)).getName();
         if (var1) {
            var3 = var3 + " (" + ((EntityPlayerMP)var4.get(var5)).getUniqueID().toString() + ")";
         }
      }

      return var3;
   }

   public String[] getAllUsernames() {
      String[] var2 = new String[this.playerEntityList.size()];

      for(int var3 = 0; var3 < this.playerEntityList.size(); ++var3) {
         var2[var3] = ((EntityPlayerMP)this.playerEntityList.get(var3)).getName();
      }

      return var2;
   }

   public GameProfile[] getAllProfiles() {
      GameProfile[] var2 = new GameProfile[this.playerEntityList.size()];

      for(int var3 = 0; var3 < this.playerEntityList.size(); ++var3) {
         var2[var3] = ((EntityPlayerMP)this.playerEntityList.get(var3)).getGameProfile();
      }

      return var2;
   }

   public UserListBans getBannedPlayers() {
      return this.bannedPlayers;
   }

   public BanList getBannedIPs() {
      return this.bannedIPs;
   }

   public void addOp(GameProfile var1) {
      this.ops.addEntry(new UserListOpsEntry(var1, this.mcServer.getOpPermissionLevel(), this.ops.bypassesPlayerLimit(var1)));
   }

   public void removeOp(GameProfile var1) {
      this.ops.removeEntry(var1);
   }

   public boolean canJoin(GameProfile var1) {
      return !this.whiteListEnforced || this.ops.hasEntry(var1) || this.whiteListedPlayers.hasEntry(var1);
   }

   public boolean canSendCommands(GameProfile var1) {
      return this.ops.hasEntry(var1) || this.mcServer.isSinglePlayer() && this.mcServer.worldServers[0].getWorldInfo().areCommandsAllowed() && this.mcServer.getServerOwner().equalsIgnoreCase(var1.getName()) || this.commandsAllowedForAll;
   }

   public EntityPlayerMP getPlayerByUsername(String var1) {
      for(EntityPlayerMP var4 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(this.playerEntityList)) {
         if (var4.getName().equalsIgnoreCase(var1)) {
            return var4;
         }
      }

      return null;
   }

   public void sendToAllNear(double var1, double var3, double var5, double var7, int var9, Packet var10) {
      this.sendToAllNearExcept((EntityPlayer)null, var1, var3, var5, var7, var9, var10);
   }

   public void sendToAllNearExcept(EntityPlayer var1, double var2, double var4, double var6, double var8, int var10, Packet var11) {
      for(int var13 = 0; var13 < this.playerEntityList.size(); ++var13) {
         EntityPlayerMP var14 = (EntityPlayerMP)this.playerEntityList.get(var13);
         if (var14 != var1 && var14.dimension == var10) {
            double var15 = var2 - var14.posX;
            double var17 = var4 - var14.posY;
            double var19 = var6 - var14.posZ;
            if (var15 * var15 + var17 * var17 + var19 * var19 < var8 * var8) {
               var14.playerNetServerHandler.sendPacket(var11);
            }
         }
      }

   }

   public void saveAllPlayerData() {
      for(int var2 = 0; var2 < this.playerEntityList.size(); ++var2) {
         this.writePlayerData((EntityPlayerMP)this.playerEntityList.get(var2));
      }

   }

   public void addWhitelistedPlayer(GameProfile var1) {
      this.whiteListedPlayers.addEntry(new UserListWhitelistEntry(var1));
   }

   public void removePlayerFromWhitelist(GameProfile var1) {
      this.whiteListedPlayers.removeEntry(var1);
   }

   public UserListWhitelist getWhitelistedPlayers() {
      return this.whiteListedPlayers;
   }

   public String[] getWhitelistedPlayerNames() {
      return this.whiteListedPlayers.getKeys();
   }

   public UserListOps getOppedPlayers() {
      return this.ops;
   }

   public String[] getOppedPlayerNames() {
      return this.ops.getKeys();
   }

   public void loadWhiteList() {
   }

   public void updateTimeAndWeatherForPlayer(EntityPlayerMP var1, WorldServer var2) {
      WorldBorder var3 = this.mcServer.worldServers[0].getWorldBorder();
      var1.playerNetServerHandler.sendPacket(new S44PacketWorldBorder(var3, S44PacketWorldBorder$Action.INITIALIZE));
      var1.playerNetServerHandler.sendPacket(new S03PacketTimeUpdate(var2.j(), var2.z(), var2.getGameRules().getBoolean("doDaylightCycle")));
      if (var2.isRaining()) {
         var1.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(1, 0.0F));
         var1.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(7, var2.getRainStrength(1.0F)));
         var1.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(8, var2.getThunderStrength(1.0F)));
      }

   }

   public void syncPlayerInventory(EntityPlayerMP var1) {
      var1.sendContainerToPlayer(var1.inventoryContainer);
      var1.setPlayerHealthUpdated();
      var1.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(var1.inventory.currentItem));
   }

   public int getCurrentPlayerCount() {
      return this.playerEntityList.size();
   }

   public int getMaxPlayers() {
      return this.maxPlayers;
   }

   public String[] getAvailablePlayerDat() {
      return this.mcServer.worldServers[0].getSaveHandler().getPlayerNBTManager().getAvailablePlayerDat();
   }

   public void setWhiteListEnabled(boolean var1) {
      this.whiteListEnforced = var1;
   }

   public List getPlayersMatchingAddress(String var1) {
      ArrayList var3 = Lists.newArrayList();

      for(EntityPlayerMP var5 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(this.playerEntityList)) {
         if (var5.getPlayerIP().equals(var1)) {
            var3.add(var5);
         }
      }

      return var3;
   }

   public int getViewDistance() {
      return this.viewDistance;
   }

   public MinecraftServer getServerInstance() {
      return this.mcServer;
   }

   public NBTTagCompound getHostPlayerData() {
      return null;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.gameType = var1;
   }

   public void setPlayerGameTypeBasedOnOther(EntityPlayerMP var1, EntityPlayerMP var2, World var3) {
      if (var2 != null) {
         var1.theItemInWorldManager.setGameType(var2.theItemInWorldManager.getGameType());
      } else if (this.gameType != null) {
         var1.theItemInWorldManager.setGameType(this.gameType);
      }

      var1.theItemInWorldManager.initializeGameType(var3.getWorldInfo().getGameType());
   }

   public void setCommandsAllowedForAll(boolean var1) {
      this.commandsAllowedForAll = var1;
   }

   public void removeAllPlayers() {
      for(int var2 = 0; var2 < this.playerEntityList.size(); ++var2) {
         ((EntityPlayerMP)this.playerEntityList.get(var2)).playerNetServerHandler.kickPlayerFromServer("Server closed");
      }

   }

   public void sendChatMsgImpl(IChatComponent var1, boolean var2) {
      this.mcServer.addChatMessage(var1);
      byte var3 = (byte)(var2 ? 1 : 0);
      this.sendPacketToAllPlayers(new S02PacketChat(var1, var3));
   }

   public void sendChatMsg(IChatComponent var1) {
      this.sendChatMsgImpl(var1, true);
   }

   public StatisticsFile getPlayerStatsFile(EntityPlayer var1) {
      UUID var2 = var1.getUniqueID();
      StatisticsFile var3 = var2 == null ? null : (StatisticsFile)this.playerStatFiles.get(var2);
      if (var3 == null) {
         File var4 = new File(this.mcServer.worldServerForDimension(0).getSaveHandler().getWorldDirectory(), "stats");
         String var10003 = var2.toString();
         File var5 = new File(var4, var10003 + ".json");
         if (!var5.exists()) {
            var10003 = var1.getName();
            File var6 = new File(var4, var10003 + ".json");
            if (var6.exists() && var6.isFile()) {
               var6.renameTo(var5);
            }
         }

         var3 = new StatisticsFile(this.mcServer, var5);
         var3.readStatFile();
         this.playerStatFiles.put(var2, var3);
      }

      return var3;
   }

   public void setViewDistance(int var1) {
      this.viewDistance = var1;
      if (this.mcServer.worldServers != null) {
         for(WorldServer var6 : this.mcServer.worldServers) {
            if (var6 != null) {
               var6.getPlayerManager().setPlayerViewRadius(var1);
            }
         }
      }

   }

   public List getPlayerList() {
      return this.playerEntityList;
   }

   public EntityPlayerMP getPlayerByUUID(UUID var1) {
      return (EntityPlayerMP)this.uuidToPlayerMap.get(var1);
   }

   public boolean bypassesPlayerLimit(GameProfile var1) {
      return false;
   }
}
