package net.minecraft.client.network;

import client.event.Event;
import client.event.EventBus;
import client.event.SpawnPlayerEvent;
import client.event.UnusedEmptyEvent;
import client.gui.ClientMainMenu;
import client.minecraft.ViaLoadingBase;
import client.util.ChatRankFormatter;
import client.util.ProtocolVersionUtil;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.Futures;
import com.mojang.authlib.GameProfile;
import com.viaversion.viarewind.protocol.v1_9to1_8.Protocol1_9To1_8;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_9;
import exhibition.management.OnlineUsersManager;
import exhibition.util.HypixelUtil;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.GuardianSound;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.GuiScreenDemo;
import net.minecraft.client.gui.GuiScreenRealmsProxy;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData$ServerResourceMode;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityPickupFX;
import net.minecraft.client.player.inventory.ContainerLocalMenu;
import net.minecraft.client.player.inventory.LocalBlockIntercommunication;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.stream.MetadataAchievement;
import net.minecraft.client.stream.MetadataCombat;
import net.minecraft.client.stream.MetadataPlayerDeath;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.NpcMerchant;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecart$EnumMinecartType;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.client.C19PacketResourcePackStatus$Action;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook$EnumFlags;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.network.play.server.S20PacketEntityProperties$Snapshot;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S22PacketMultiBlockChange$BlockUpdateData;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S24PacketBlockAction;
import net.minecraft.network.play.server.S25PacketBlockBreakAnim;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S28PacketEffect;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S31PacketWindowProperty;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S33PacketUpdateSign;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.network.play.server.S36PacketSignEditorOpen;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem$Action;
import net.minecraft.network.play.server.S38PacketPlayerListItem$AddPlayerData;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3CPacketUpdateScore$Action;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.network.play.server.S42PacketCombatEvent;
import net.minecraft.network.play.server.S42PacketCombatEvent$Event;
import net.minecraft.network.play.server.S43PacketCamera;
import net.minecraft.network.play.server.S44PacketWorldBorder;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle$Type;
import net.minecraft.network.play.server.S46PacketSetCompressionLevel;
import net.minecraft.network.play.server.S47PacketPlayerListHeaderFooter;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import net.minecraft.network.play.server.S49PacketUpdateEntityNBT;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team$EnumVisible;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.Explosion;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerPlayClient implements INetHandlerPlayClient {
   public static final Logger logger = LogManager.getLogger();
   public final NetworkManager netManager;
   public final GameProfile profile;
   public final GuiScreen guiScreenServer;
   public Minecraft gameController;
   public WorldClient clientWorldController;
   public boolean doneLoadingTerrain;
   public final Map playerInfoMap = Maps.newHashMap();
   public int currentServerMaxPlayers = 20;
   public boolean V = false;
   public final Random avRandomizer = new Random();
   public static final Random l = new Random();
   public PotionEffect s = null;

   public NetHandlerPlayClient(Minecraft var1, GuiScreen var2, NetworkManager var3, GameProfile var4) {
      this.gameController = var1;
      this.guiScreenServer = var2;
      this.netManager = var3;
      this.profile = var4;
   }

   public void cleanup() {
      this.clientWorldController = null;
   }

   @Override
   public void handleJoinGame(S01PacketJoinGame var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.playerController = new PlayerControllerMP(this.gameController, this);
      this.clientWorldController = new WorldClient(
         this,
         new WorldSettings(0L, var1.getGameType(), false, var1.isHardcoreMode(), var1.getWorldType()),
         var1.getDimension(),
         var1.getDifficulty(),
         this.gameController.mcProfiler
      );
      this.gameController.gameSettings.difficulty = var1.getDifficulty();
      this.gameController.loadWorld(this.clientWorldController);
      this.gameController.thePlayer.dimension = var1.getDimension();
      this.gameController.displayGuiScreen(new GuiDownloadTerrain(this));
      this.gameController.thePlayer.setEntityId(var1.getEntityId());
      this.currentServerMaxPlayers = var1.getMaxPlayers();
      this.gameController.thePlayer.setReducedDebug(var1.isReducedDebugInfo());
      this.gameController.playerController.setGameType(var1.getGameType());
      this.gameController.gameSettings.sendSettingsToServer();
      this.netManager.P(new C17PacketCustomPayload("MC|Brand", new PacketBuffer(Unpooled.buffer()).writeString(ClientBrandRetriever.getClientModName())));

      try {
         OnlineUsersManager.getInstance().syncAsync();
      } catch (Exception var3) {
         System.err.println("[OnlineUsersManager] Failed to sync on join:");
         var3.printStackTrace();
      }
   }

   @Override
   public void handleSpawnObject(S0EPacketSpawnObject var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      double var3 = var1.K() / 32.0;
      double var5 = var1.E() / 32.0;
      double var7 = var1.h() / 32.0;
      Entity var9 = null;
      if (var1.v() == 10) {
         var9 = EntityMinecart.getMinecart(this.clientWorldController, var3, var5, var7, EntityMinecart$EnumMinecartType.byNetworkID(var1.J()));
      } else if (var1.v() == 90) {
         Entity var10 = this.clientWorldController.getEntityByID(var1.J());
         if (var10 instanceof EntityPlayer) {
            var9 = new EntityFishHook(this.clientWorldController, var3, var5, var7, (EntityPlayer)var10);
         }

         var1.N(0);
      } else if (var1.v() == 60) {
         var9 = new EntityArrow(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 61) {
         var9 = new EntitySnowball(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 71) {
         var9 = new EntityItemFrame(
            this.clientWorldController,
            new BlockPos(MathHelper.floorDouble(var3), MathHelper.floorDouble(var5), MathHelper.floorDouble(var7)),
            EnumFacing.getHorizontal(var1.J())
         );
         var1.N(0);
      } else if (var1.v() == 77) {
         var9 = new EntityLeashKnot(
            this.clientWorldController, new BlockPos(MathHelper.floorDouble(var3), MathHelper.floorDouble(var5), MathHelper.floorDouble(var7))
         );
         var1.N(0);
      } else if (var1.v() == 65) {
         var9 = new EntityEnderPearl(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 72) {
         var9 = new EntityEnderEye(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 76) {
         var9 = new EntityFireworkRocket(this.clientWorldController, var3, var5, var7, (ItemStack)null);
      } else if (var1.v() == 63) {
         var9 = new EntityLargeFireball(this.clientWorldController, var3, var5, var7, var1.b() / 8000.0, var1.n() / 8000.0, var1.T() / 8000.0);
         var1.N(0);
      } else if (var1.v() == 64) {
         var9 = new EntitySmallFireball(this.clientWorldController, var3, var5, var7, var1.b() / 8000.0, var1.n() / 8000.0, var1.T() / 8000.0);
         var1.N(0);
      } else if (var1.v() == 66) {
         var9 = new EntityWitherSkull(this.clientWorldController, var3, var5, var7, var1.b() / 8000.0, var1.n() / 8000.0, var1.T() / 8000.0);
         var1.N(0);
      } else if (var1.v() == 62) {
         var9 = new EntityEgg(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 73) {
         var9 = new EntityPotion(this.clientWorldController, var3, var5, var7, var1.J());
         var1.N(0);
      } else if (var1.v() == 75) {
         var9 = new EntityExpBottle(this.clientWorldController, var3, var5, var7);
         var1.N(0);
      } else if (var1.v() == 1) {
         var9 = new EntityBoat(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 50) {
         var9 = new EntityTNTPrimed(this.clientWorldController, var3, var5, var7, (EntityLivingBase)null);
      } else if (var1.v() == 78) {
         var9 = new EntityArmorStand(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 51) {
         var9 = new EntityEnderCrystal(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 2) {
         var9 = new EntityItem(this.clientWorldController, var3, var5, var7);
      } else if (var1.v() == 70) {
         var9 = new EntityFallingBlock(this.clientWorldController, var3, var5, var7, Block.getStateById(var1.J() & 65535));
         var1.N(0);
      }

      if (var9 != null) {
         var9.serverPosX = var1.K();
         var9.serverPosY = var1.E();
         var9.serverPosZ = var1.h();
         var9.rotationPitch = var1.D() * 360 / 256.0F;
         var9.rotationYaw = var1.H() * 360 / 256.0F;
         Entity[] var13 = var9.getParts();
         if (var13 != null) {
            int var11 = var1.a() - var9.getEntityId();

            for (int var12 = 0; var12 < var13.length; var12++) {
               var13[var12].setEntityId(var13[var12].getEntityId() + var11);
            }
         }

         var9.setEntityId(var1.a());
         this.clientWorldController.addEntityToWorld(var1.a(), var9);
         if (var1.J() > 0) {
            if (var1.v() == 60) {
               Entity var14 = this.clientWorldController.getEntityByID(var1.J());
               if (var14 instanceof EntityLivingBase && var9 instanceof EntityArrow) {
                  ((EntityArrow)var9).shootingEntity = var14;
               }
            }

            var9.setVelocity(var1.b() / 8000.0, var1.n() / 8000.0, var1.T() / 8000.0);
         }
      }
   }

   @Override
   public void handleSpawnExperienceOrb(S11PacketSpawnExperienceOrb var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityXPOrb var2 = new EntityXPOrb(this.clientWorldController, var1.getX() / 32.0, var1.getY() / 32.0, var1.getZ() / 32.0, var1.getXPValue());
      var2.serverPosX = var1.getX();
      var2.serverPosY = var1.getY();
      var2.serverPosZ = var1.getZ();
      var2.rotationYaw = 0.0F;
      var2.rotationPitch = 0.0F;
      var2.setEntityId(var1.getEntityID());
      this.clientWorldController.addEntityToWorld(var1.getEntityID(), var2);
   }

   @Override
   public void handleSpawnGlobalEntity(S2CPacketSpawnGlobalEntity var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      double var2 = var1.f() / 32.0;
      double var4 = var1.a() / 32.0;
      double var6 = var1.x() / 32.0;
      EntityLightningBolt var8 = null;
      if (var1.P() == 1) {
         var8 = new EntityLightningBolt(this.clientWorldController, var2, var4, var6);
      }

      if (var8 != null) {
         var8.serverPosX = var1.f();
         var8.serverPosY = var1.a();
         var8.serverPosZ = var1.x();
         var8.rotationYaw = 0.0F;
         var8.rotationPitch = 0.0F;
         var8.setEntityId(var1.b());
         this.clientWorldController.addWeatherEffect(var8);
      }
   }

   @Override
   public void handleSpawnPainting(S10PacketSpawnPainting var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPainting var2 = new EntityPainting(this.clientWorldController, var1.getPosition(), var1.getFacing(), var1.getTitle());
      this.clientWorldController.addEntityToWorld(var1.getEntityID(), var2);
   }

   @Override
   public void handleEntityVelocity(S12PacketEntityVelocity var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = this.clientWorldController.getEntityByID(var1.getEntityID());
      if (var2 != null) {
         var2.setVelocity(var1.getMotionX() / 8000.0, var1.getMotionY() / 8000.0, var1.getMotionZ() / 8000.0);
      }
   }

   @Override
   public void handleEntityMetadata(S1CPacketEntityMetadata var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = this.clientWorldController.getEntityByID(var1.getEntityId());
      if (var2 != null && var1.G() != null) {
         var2.getDataWatcher().updateWatchedObjectsFromList(var1.G());
      }
   }

   @Override
   public void handleSpawnPlayer(S0CPacketSpawnPlayer var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      double var3;
      double var5;
      double var7;
      if (ProtocolVersionUtil.isAtLeast1_20_2()) {
         var3 = var1.getX();
         var5 = var1.getY();
         var7 = var1.getZ();
      } else {
         var3 = var1.getX() / 32.0;
         var5 = var1.getY() / 32.0;
         var7 = var1.getZ() / 32.0;
      }

      float var9 = var1.getYaw() * 360 / 256.0F;
      float var10 = var1.getPitch() * 360 / 256.0F;
      EntityOtherPlayerMP var11 = new EntityOtherPlayerMP(this.gameController.theWorld, this.getPlayerInfo(var1.getPlayer()).getGameProfile());
      if (ProtocolVersionUtil.isAtLeast1_20_2()) {
         var11.serverPosX = var1.getX();
         var11.serverPosY = var1.getY();
         var11.serverPosZ = var1.getZ();
      } else {
         var11.prevPosX = var11.lastTickPosX = var11.serverPosX = var1.getX();
         var11.prevPosY = var11.lastTickPosY = var11.serverPosY = var1.getY();
         var11.prevPosZ = var11.lastTickPosZ = var11.serverPosZ = var1.getZ();
      }

      int var12 = var1.getCurrentItemID();
      if (var12 == 0) {
         var11.inventory.mainInventory[var11.inventory.currentItem] = null;
      } else {
         var11.inventory.mainInventory[var11.inventory.currentItem] = new ItemStack(Item.getItemById(var12), 1, 0);
      }

      var11.setPositionAndRotation(var3, var5, var7, var9, var10);
      this.clientWorldController.addEntityToWorld(var1.getEntityID(), var11);
      List var13 = var1.O();
      if (var13 != null) {
         var11.getDataWatcher().updateWatchedObjectsFromList(var13);
      }

      SpawnPlayerEvent var14 = (SpawnPlayerEvent)EventBus.getEventForClass(SpawnPlayerEvent.class);
      var14.processEntityPlayer(var11);
   }

   @Override
   public void handleEntityTeleport(S18PacketEntityTeleport var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = this.clientWorldController.getEntityByID(var1.getEntityId());
      if (var3 != null) {
         var3.serverPosX = var1.getX();
         var3.serverPosY = var1.getY();
         var3.serverPosZ = var1.getZ();
         double var4 = var3.serverPosX / 32.0;
         double var6 = var3.serverPosY / 32.0;
         double var8 = var3.serverPosZ / 32.0;
         float var10 = var1.getYaw() * 360 / 256.0F;
         float var11 = var1.getPitch() * 360 / 256.0F;
         if (Math.abs(var3.posX - var4) < 0.03125 && Math.abs(var3.posY - var6) < 0.015625 && Math.abs(var3.posZ - var8) < 0.03125) {
            var3.setPositionAndRotation2(var3.posX, var3.posY, var3.posZ, var10, var11, 3, true);
         } else {
            var3.setPositionAndRotation2(var4, var6, var8, var10, var11, 3, true);
         }

         var3.onGround = var1.getOnGround();
      }
   }

   @Override
   public void handleHeldItemChange(S09PacketHeldItemChange var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (var1.getHeldItemHotbarIndex() >= 0 && var1.getHeldItemHotbarIndex() < InventoryPlayer.getHotbarSize()) {
         this.gameController.thePlayer.inventory.currentItem = var1.getHeldItemHotbarIndex();
      }
   }

   @Override
   public void handleEntityMovement(S14PacketEntity var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = var1.getEntity(this.clientWorldController);
      if (var2 != null) {
         var2.serverPosX = var2.serverPosX + var1.t();
         var2.serverPosY = var2.serverPosY + var1.o();
         var2.serverPosZ = var2.serverPosZ + var1.L();
         double var3 = var2.serverPosX / 32.0;
         double var5 = var2.serverPosY / 32.0;
         double var7 = var2.serverPosZ / 32.0;
         float var9 = var1.D() ? var1.F() * 360 / 256.0F : var2.rotationYaw;
         float var10 = var1.D() ? var1.c() * 360 / 256.0F : var2.rotationPitch;
         var2.setPositionAndRotation2(var3, var5, var7, var9, var10, 3, false);
         var2.onGround = var1.M();
      }
   }

   @Override
   public void handleEntityHeadLook(S19PacketEntityHeadLook var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = var1.getEntity(this.clientWorldController);
      if (var2 != null) {
         float var3 = var1.getYaw() * 360 / 256.0F;
         var2.setRotationYawHead(var3);
      }
   }

   @Override
   public void handleDestroyEntities(S13PacketDestroyEntities var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);

      for (int var3 = 0; var3 < var1.getEntityIDs().length; var3++) {
         this.clientWorldController.removeEntityFromWorld(var1.getEntityIDs()[var3]);
      }
   }

   @Override
   public void handlePlayerPosLook(S08PacketPlayerPosLook var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var3 = this.gameController.thePlayer;
      double var4 = var1.getX();
      double var6 = var1.getY();
      double var8 = var1.getZ();
      float var10 = var1.getYaw();
      float var11 = var1.getPitch();
      if (var1.F().contains(S08PacketPlayerPosLook$EnumFlags.X)) {
         var4 += var3.posX;
      } else {
         var3.motionX = 0.0;
      }

      if (var1.F().contains(S08PacketPlayerPosLook$EnumFlags.Y)) {
         var6 += var3.posY;
      } else {
         var3.motionY = 0.0;
      }

      if (var1.F().contains(S08PacketPlayerPosLook$EnumFlags.Z)) {
         var8 += var3.posZ;
      } else {
         var3.motionZ = 0.0;
      }

      if (var1.F().contains(S08PacketPlayerPosLook$EnumFlags.X_ROT)) {
         var11 += var3.rotationPitch;
      }

      if (var1.F().contains(S08PacketPlayerPosLook$EnumFlags.Y_ROT)) {
         var10 += var3.rotationYaw;
      }

      var3.setPositionAndRotation(var4, var6, var8, var10, var11);
      if (ProtocolVersionUtil.isAtLeast1_9()) {
         Set var12 = Via.getManager().getConnectionManager().getConnections();
         if (!var12.isEmpty()) {
            PacketWrapper var13 = PacketWrapper.create(ServerboundPackets1_9.ACCEPT_TELEPORTATION, (UserConnection)var12.iterator().next());
            var13.write(Types.VAR_INT, var1.b);
            var13.sendToServer(Protocol1_9To1_8.class);
         } else {
            logger.warn("No ViaVersion connections available when handling player position look packet");
         }
      }

      this.netManager
         .P(new C03PacketPlayer$C06PacketPlayerPosLook(var3.posX, var3.getEntityBoundingBox().minY, var3.posZ, var3.rotationYaw, var3.rotationPitch, false));
      if (!this.doneLoadingTerrain) {
         this.gameController.thePlayer.prevPosX = this.gameController.thePlayer.posX;
         this.gameController.thePlayer.prevPosY = this.gameController.thePlayer.posY;
         this.gameController.thePlayer.prevPosZ = this.gameController.thePlayer.posZ;
         this.doneLoadingTerrain = true;
         this.gameController.displayGuiScreen((GuiScreen)null);
      }
   }

   @Override
   public void handleMultiBlockChange(S22PacketMultiBlockChange var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);

      for (S22PacketMultiBlockChange$BlockUpdateData var6 : var1.getChangedBlocks()) {
         if (ProtocolVersionUtil.isAtLeast1_19() && this.clientWorldController.Y().isPredictionEnabled()) {
            this.clientWorldController.z(var6.getPos(), var6.getBlockState(), 3);
         } else {
            this.clientWorldController.invalidateRegionAndSetBlock(var6.getPos(), var6.getBlockState());
         }
      }
   }

   @Override
   public void handleChunkData(S21PacketChunkData var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (var1.j()) {
         if (var1.getExtractedSize() == 0) {
            this.clientWorldController.doPreChunk(var1.getChunkX(), var1.getChunkZ(), false);
            return;
         }

         this.clientWorldController.doPreChunk(var1.getChunkX(), var1.getChunkZ(), true);
      }

      this.clientWorldController
         .invalidateBlockReceiveRegion(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
      Chunk var2 = this.clientWorldController.getChunkFromChunkCoords(var1.getChunkX(), var1.getChunkZ());
      var2.fillChunk(var1.getExtractedDataBytes(), var1.getExtractedSize(), var1.j());
      this.clientWorldController
         .markBlockRangeForRenderUpdate(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
      if (!var1.j() || !(this.clientWorldController.provider instanceof WorldProviderSurface)) {
         var2.resetRelightChecks();
      }
   }

   @Override
   public void handleBlockChange(S23PacketBlockChange var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (ProtocolVersionUtil.isAtLeast1_19() && this.clientWorldController.Y().isPredictionEnabled()) {
         this.clientWorldController.z(var1.getBlockPosition(), var1.getBlockState(), 3);
      } else {
         this.clientWorldController.invalidateRegionAndSetBlock(var1.getBlockPosition(), var1.getBlockState());
      }
   }

   @Override
   public void handleDisconnect(S40PacketDisconnect var1) {
      this.netManager.closeChannel(var1.getReason());
   }

   @Override
   public void onDisconnect(IChatComponent var1) {
      this.gameController.loadWorld((WorldClient)null);
      if (this.guiScreenServer != null) {
         if (this.guiScreenServer instanceof GuiScreenRealmsProxy) {
            this.gameController
               .displayGuiScreen(new DisconnectedRealmsScreen(((GuiScreenRealmsProxy)this.guiScreenServer).e(), "disconnect.lost", var1).getProxy());
         } else {
            this.gameController.displayGuiScreen(new GuiDisconnected(this.guiScreenServer, "disconnect.lost", var1));
         }
      } else {
         this.gameController.displayGuiScreen(new GuiDisconnected(new GuiMultiplayer(new ClientMainMenu()), "disconnect.lost", var1));
      }
   }

   public void addToSendQueue(Packet var1) {
      this.netManager.P(var1);
   }

   @Override
   public void handleCollectItem(S0DPacketCollectItem var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = this.clientWorldController.getEntityByID(var1.getCollectedItemEntityID());
      EntityLivingBase var4 = (EntityLivingBase)this.clientWorldController.getEntityByID(var1.getEntityID());
      if (var4 == null) {
         var4 = this.gameController.thePlayer;
      }

      if (var3 != null) {
         if (var3 instanceof EntityXPOrb) {
            this.clientWorldController
               .playSoundAtEntity(var3, "random.orb", 0.2F, ((this.avRandomizer.nextFloat() - this.avRandomizer.nextFloat()) * 0.7F + 1.0F) * 2.0F);
         } else {
            this.clientWorldController
               .playSoundAtEntity(var3, "random.pop", 0.2F, ((this.avRandomizer.nextFloat() - this.avRandomizer.nextFloat()) * 0.7F + 1.0F) * 2.0F);
         }

         this.gameController.effectRenderer.addEffect(new EntityPickupFX(this.clientWorldController, var3, var4, 0.5F));
         this.clientWorldController.removeEntityFromWorld(var1.getCollectedItemEntityID());
      }
   }

   @Override
   public void handleChat(S02PacketChat var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (var1.getType() == 2) {
         this.gameController.ingameGUI.setRecordPlaying(var1.getChatComponent(), false);
      } else {
         IChatComponent var3 = ChatRankFormatter.getIChatComponentForIChatComponent(var1.getChatComponent());
         this.gameController.ingameGUI.getChatGUI().printChatMessage(var3);
      }
   }

   @Override
   public void handleAnimation(S0BPacketAnimation var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = this.clientWorldController.getEntityByID(var1.getEntityID());
      if (var3 != null) {
         if (var1.getAnimationType() == 0) {
            EntityLivingBase var4 = (EntityLivingBase)var3;
            var4.swingItem();
         } else if (var1.getAnimationType() == 1) {
            var3.performHurtAnimation();
         } else if (var1.getAnimationType() == 2) {
            EntityPlayer var5 = (EntityPlayer)var3;
            var5.wakeUpPlayer(false, false, false);
         } else if (var1.getAnimationType() == 4) {
            this.gameController.effectRenderer.o(var3, EnumParticleTypes.CRIT);
         } else if (var1.getAnimationType() == 5) {
            this.gameController.effectRenderer.o(var3, EnumParticleTypes.CRIT_MAGIC);
         }
      }
   }

   @Override
   public void handleUseBed(S0APacketUseBed var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      var1.getPlayer(this.clientWorldController).trySleep(var1.getBedPosition());
   }

   @Override
   public void handleSpawnMob(S0FPacketSpawnMob var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      double var3 = var1.getX() / 32.0;
      double var5 = var1.getY() / 32.0;
      double var7 = var1.getZ() / 32.0;
      float var9 = var1.getYaw() * 360 / 256.0F;
      float var10 = var1.getPitch() * 360 / 256.0F;
      EntityLivingBase var11 = (EntityLivingBase)EntityList.createEntityByID(var1.getEntityType(), this.gameController.theWorld);
      var11.serverPosX = var1.getX();
      var11.serverPosY = var1.getY();
      var11.serverPosZ = var1.getZ();
      var11.renderYawOffset = var11.rotationYawHead = var1.getHeadPitch() * 360 / 256.0F;
      Entity[] var12 = var11.getParts();
      if (var12 != null) {
         int var13 = var1.getEntityID() - var11.getEntityId();

         for (int var14 = 0; var14 < var12.length; var14++) {
            var12[var14].setEntityId(var12[var14].getEntityId() + var13);
         }
      }

      var11.setEntityId(var1.getEntityID());
      var11.setPositionAndRotation(var3, var5, var7, var9, var10);
      var11.motionX = var1.getVelocityX() / 8000.0F;
      var11.motionY = var1.getVelocityY() / 8000.0F;
      var11.motionZ = var1.getVelocityZ() / 8000.0F;
      this.clientWorldController.addEntityToWorld(var1.getEntityID(), var11);
      List var15 = var1.r();
      if (var15 != null) {
         var11.getDataWatcher().updateWatchedObjectsFromList(var15);
      }
   }

   @Override
   public void handleTimeUpdate(S03PacketTimeUpdate var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.theWorld.setTotalWorldTime(var1.getTotalWorldTime());
      this.gameController.theWorld.setWorldTime(var1.getWorldTime());
   }

   @Override
   public void handleSpawnPosition(S05PacketSpawnPosition var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.thePlayer.setSpawnPoint(var1.getSpawnPos(), true);
      this.gameController.theWorld.getWorldInfo().setSpawn(var1.getSpawnPos());
   }

   @Override
   public void handleEntityAttach(S1BPacketEntityAttach var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = this.clientWorldController.getEntityByID(var1.getEntityId());
      Entity var4 = this.clientWorldController.getEntityByID(var1.getVehicleEntityId());
      if (var1.getLeash() == 0) {
         boolean var5 = false;
         if (var1.getEntityId() == this.gameController.thePlayer.getEntityId()) {
            var3 = this.gameController.thePlayer;
            if (var4 instanceof EntityBoat) {
               ((EntityBoat)var4).setIsBoatEmpty(false);
            }

            var5 = var3.ridingEntity == null && var4 != null;
         } else if (var4 instanceof EntityBoat) {
            ((EntityBoat)var4).setIsBoatEmpty(true);
         }

         if (var3 == null) {
            return;
         }

         var3.mountEntity(var4);
         if (var5) {
            GameSettings var6 = this.gameController.gameSettings;
            this.gameController
               .ingameGUI
               .setRecordPlaying(I18n.format("mount.onboard", new Object[]{GameSettings.getKeyDisplayString(var6.keyBindSneak.getKeyCode())}), false);
         }
      } else if (var1.getLeash() == 1 && var3 instanceof EntityLiving) {
         if (var4 != null) {
            ((EntityLiving)var3).setLeashedToEntity(var4, false);
         } else {
            ((EntityLiving)var3).clearLeashed(false, false);
         }
      }
   }

   @Override
   public void handleEntityStatus(S19PacketEntityStatus var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = var1.getEntity(this.clientWorldController);
      if (var3 != null) {
         if (var1.getOpCode() == 21) {
            this.gameController.getSoundHandler().playSound(new GuardianSound((EntityGuardian)var3));
         } else {
            var3.handleStatusUpdate(var1.getOpCode());
         }
      }
   }

   @Override
   public void handleUpdateHealth(S06PacketUpdateHealth var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.thePlayer.setPlayerSPHealth(var1.getHealth());
      this.gameController.thePlayer.getFoodStats().setFoodLevel(var1.getFoodLevel());
      this.gameController.thePlayer.getFoodStats().setFoodSaturationLevel(var1.getSaturationLevel());
      if (var1.getHealth() <= 0.0F && this.clientWorldController != null) {
         this.clientWorldController.Y().reset();
      }
   }

   @Override
   public void handleSetExperience(S1FPacketSetExperience var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.thePlayer.setXPStats(var1.y(), var1.getTotalExperience(), var1.getLevel());
   }

   @Override
   public void handleRespawn(S07PacketRespawn var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (this.clientWorldController != null) {
         this.clientWorldController.Y().reset();
      }

      if (var1.getDimensionID() != this.gameController.thePlayer.dimension) {
         this.doneLoadingTerrain = false;
         Scoreboard var2 = this.clientWorldController.getScoreboard();
         this.clientWorldController = new WorldClient(
            this,
            new WorldSettings(0L, var1.getGameType(), false, this.gameController.theWorld.getWorldInfo().isHardcoreModeEnabled(), var1.getWorldType()),
            var1.getDimensionID(),
            var1.getDifficulty(),
            this.gameController.mcProfiler
         );
         this.clientWorldController.setWorldScoreboard(var2);
         this.gameController.loadWorld(this.clientWorldController);
         this.gameController.thePlayer.dimension = var1.getDimensionID();
         this.gameController.displayGuiScreen(new GuiDownloadTerrain(this));
      }

      this.gameController.setDimensionAndSpawnPlayer(var1.getDimensionID());
      this.gameController.playerController.setGameType(var1.getGameType());
      Event var3 = EventBus.getEventForClass(UnusedEmptyEvent.class);
      var3.fire();
   }

   @Override
   public void handleExplosion(S27PacketExplosion var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Explosion var2 = new Explosion(
         this.gameController.theWorld, (Entity)null, var1.getX(), var1.getY(), var1.getZ(), var1.getStrength(), var1.getAffectedBlockPositions()
      );
      var2.doExplosionB(true);
      this.gameController.thePlayer.motionX = this.gameController.thePlayer.motionX + var1.w();
      this.gameController.thePlayer.motionY = this.gameController.thePlayer.motionY + var1.I();
      this.gameController.thePlayer.motionZ = this.gameController.thePlayer.motionZ + var1.t();
   }

   @Override
   public void handleOpenWindow(S2DPacketOpenWindow var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var3 = this.gameController.thePlayer;
      if ("minecraft:container".equals(var1.getGuiId())) {
         var3.displayGUIChest(new InventoryBasic(var1.getWindowTitle(), var1.getSlotCount()));
         var3.openContainer.windowId = var1.getWindowId();
      } else if ("minecraft:villager".equals(var1.getGuiId())) {
         var3.displayVillagerTradeGui(new NpcMerchant(var3, var1.getWindowTitle()));
         var3.openContainer.windowId = var1.getWindowId();
      } else if ("EntityHorse".equals(var1.getGuiId())) {
         Entity var4 = this.clientWorldController.getEntityByID(var1.getEntityId());
         if (var4 instanceof EntityHorse) {
            var3.displayGUIHorse((EntityHorse)var4, new AnimalChest(var1.getWindowTitle(), var1.getSlotCount()));
            var3.openContainer.windowId = var1.getWindowId();
         }
      } else if (!var1.hasSlots()) {
         var3.displayGui(new LocalBlockIntercommunication(var1.getGuiId(), var1.getWindowTitle()));
         var3.openContainer.windowId = var1.getWindowId();
      } else {
         ContainerLocalMenu var5 = new ContainerLocalMenu(var1.getGuiId(), var1.getWindowTitle(), var1.getSlotCount());
         var3.displayGUIChest(var5);
         var3.openContainer.windowId = var1.getWindowId();
      }
   }

   @Override
   public void handleSetSlot(S2FPacketSetSlot var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var3 = this.gameController.thePlayer;
      if (var1.q() != 0 || var1.Y() != 45) {
         if (var1.q() == 0) {
            ItemStack var4 = var3.inventoryContainer.getSlot(var1.Y()).getStack();
            if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() >= 757 && var4 == null && var1.S() != null) {
               this.gameController.thePlayer.playSound("random.pop", 0.2F, ((l.nextFloat() - l.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }
         }

         if (var1.q() == -1) {
            var3.inventory.setItemStack(var1.S());
         } else {
            boolean var6 = false;
            if (this.gameController.currentScreen instanceof GuiContainerCreative var5) {
               var6 = var5.getSelectedTabIndex() != CreativeTabs.tabInventory.getTabIndex();
            }

            if (var1.q() == 0 && var1.Y() >= 36 && var1.Y() < 45) {
               ItemStack var7 = var3.inventoryContainer.getSlot(var1.Y()).getStack();
               if (var1.S() != null && (var7 == null || var7.stackSize < var1.S().stackSize)) {
                  var1.S().animationsToGo = 5;
               }

               var3.inventoryContainer.putStackInSlot(var1.Y(), var1.S());
            } else if (var1.q() == var3.openContainer.windowId && (var1.q() != 0 || !var6)) {
               var3.openContainer.putStackInSlot(var1.Y(), var1.S());
            }
         }
      }
   }

   @Override
   public void handleConfirmTransaction(S32PacketConfirmTransaction var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (ProtocolVersionUtil.isAtLeast1_17()) {
         this.addToSendQueue(new C0FPacketConfirmTransaction(var1.getWindowId(), var1.getActionNumber(), true));
      } else {
         Container var2 = null;
         EntityPlayerSP var3 = this.gameController.thePlayer;
         if (var1.getWindowId() == 0) {
            var2 = var3.inventoryContainer;
         } else if (var1.getWindowId() == var3.openContainer.windowId) {
            var2 = var3.openContainer;
         }

         if (var2 != null && !var1.V()) {
            this.addToSendQueue(new C0FPacketConfirmTransaction(var1.getWindowId(), var1.getActionNumber(), true));
         }
      }
   }

   @Override
   public void handleWindowItems(S30PacketWindowItems var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var3 = this.gameController.thePlayer;
      if (var1.U() == 0) {
         var3.inventoryContainer.putStacksInSlots(var1.getItemStacks());
      } else if (var1.U() == var3.openContainer.windowId) {
         var3.openContainer.putStacksInSlots(var1.getItemStacks());
      }
   }

   @Override
   public void handleSignEditorOpen(S36PacketSignEditorOpen var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      TileEntity var2 = this.clientWorldController.getTileEntity(var1.getSignPosition());
      if (!(var2 instanceof TileEntitySign)) {
         var2 = new TileEntitySign();
         var2.setWorldObj(this.clientWorldController);
         var2.setPos(var1.getSignPosition());
      }

      this.gameController.thePlayer.openEditSign((TileEntitySign)var2);
   }

   @Override
   public void handleUpdateSign(S33PacketUpdateSign var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      boolean var2 = false;
      if (this.gameController.theWorld.isBlockLoaded(var1.getPos()) && this.gameController.theWorld.getTileEntity(var1.getPos()) instanceof TileEntitySign var4
         )
       {
         if (var4.getIsEditable()) {
            System.arraycopy(var1.getLines(), 0, var4.signText, 0, 4);
            var4.markDirty();
         }

         var2 = true;
      }

      if (!var2 && this.gameController.thePlayer != null) {
         EntityPlayerSP var10000 = this.gameController.thePlayer;
         int var10003 = var1.getPos().getX();
         int var5 = var1.getPos().getZ();
         int var6 = var1.getPos().getY();
         int var7 = var10003;
         var10000.addChatMessage(new ChatComponentText("Unable to locate sign at " + var7 + ", " + var6 + ", " + var5));
      }
   }

   @Override
   public void handleUpdateTileEntity(S35PacketUpdateTileEntity var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (this.gameController.theWorld.isBlockLoaded(var1.getPos())) {
         TileEntity var2 = this.gameController.theWorld.getTileEntity(var1.getPos());
         int var3 = var1.getTileEntityType();
         if (var3 == 1 && var2 instanceof TileEntityMobSpawner
            || var3 == 2 && var2 instanceof TileEntityCommandBlock
            || var3 == 3 && var2 instanceof TileEntityBeacon
            || var3 == 4 && var2 instanceof TileEntitySkull
            || var3 == 5 && var2 instanceof TileEntityFlowerPot
            || var3 == 6 && var2 instanceof TileEntityBanner) {
            var2.readFromNBT(var1.getNbtCompound());
         }
      }
   }

   @Override
   public void handleWindowProperty(S31PacketWindowProperty var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var2 = this.gameController.thePlayer;
      if (var2.openContainer != null && var2.openContainer.windowId == var1.getWindowId()) {
         var2.openContainer.updateProgressBar(var1.getVarIndex(), var1.getVarValue());
      }
   }

   @Override
   public void handleEntityEquipment(S04PacketEntityEquipment var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = this.clientWorldController.getEntityByID(var1.getEntityID());
      if (var2 != null) {
         var2.setCurrentItemOrArmor(var1.getEquipmentSlot(), var1.getItemStack());
      }
   }

   @Override
   public void handleCloseWindow(S2EPacketCloseWindow var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.thePlayer.closeScreenAndDropStack();
   }

   @Override
   public void handleBlockAction(S24PacketBlockAction var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.theWorld.addBlockEvent(var1.getBlockPosition(), var1.getBlockType(), var1.getData1(), var1.getData2());
   }

   @Override
   public void handleBlockBreakAnim(S25PacketBlockBreakAnim var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.theWorld.sendBlockBreakProgress(var1.getBreakerId(), var1.getPosition(), var1.getProgress());
   }

   @Override
   public void handleMapChunkBulk(S26PacketMapChunkBulk var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);

      for (int var3 = 0; var3 < var1.getChunkCount(); var3++) {
         int var4 = var1.getChunkX(var3);
         int var5 = var1.getChunkZ(var3);
         this.clientWorldController.doPreChunk(var4, var5, true);
         this.clientWorldController.invalidateBlockReceiveRegion(var4 << 4, 0, var5 << 4, (var4 << 4) + 15, 256, (var5 << 4) + 15);
         Chunk var6 = this.clientWorldController.getChunkFromChunkCoords(var4, var5);
         var6.fillChunk(var1.getChunkBytes(var3), var1.getChunkSize(var3), true);
         this.clientWorldController.markBlockRangeForRenderUpdate(var4 << 4, 0, var5 << 4, (var4 << 4) + 15, 256, (var5 << 4) + 15);
         if (!(this.clientWorldController.provider instanceof WorldProviderSurface)) {
            var6.resetRelightChecks();
         }
      }
   }

   @Override
   public void handleChangeGameState(S2BPacketChangeGameState var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var3 = this.gameController.thePlayer;
      int var4 = var1.getGameState();
      float var5 = var1.E();
      int var6 = MathHelper.floorFloat(var5 + 0.5F);
      if (var4 >= 0 && var4 < S2BPacketChangeGameState.MESSAGE_NAMES.length && S2BPacketChangeGameState.MESSAGE_NAMES[var4] != null) {
         var3.addChatComponentMessage(new ChatComponentTranslation(S2BPacketChangeGameState.MESSAGE_NAMES[var4], new Object[0]));
      }

      if (var4 == 1) {
         this.clientWorldController.getWorldInfo().setRaining(true);
         this.clientWorldController.setRainStrength(0.0F);
      } else if (var4 == 2) {
         this.clientWorldController.getWorldInfo().setRaining(false);
         this.clientWorldController.setRainStrength(1.0F);
      } else if (var4 == 3) {
         this.gameController.playerController.setGameType(WorldSettings$GameType.getByID(var6));
      } else if (var4 == 4) {
         this.gameController.displayGuiScreen(new GuiWinGame());
      } else if (var4 == 5) {
         GameSettings var7 = this.gameController.gameSettings;
         if (var5 == 0.0F) {
            this.gameController.displayGuiScreen(new GuiScreenDemo());
         } else if (var5 == 101.0F) {
            this.gameController
               .ingameGUI
               .getChatGUI()
               .printChatMessage(
                  new ChatComponentTranslation(
                     "demo.help.movement",
                     new Object[]{
                        GameSettings.getKeyDisplayString(var7.keyBindForward.getKeyCode()),
                        GameSettings.getKeyDisplayString(var7.keyBindLeft.getKeyCode()),
                        GameSettings.getKeyDisplayString(var7.keyBindBack.getKeyCode()),
                        GameSettings.getKeyDisplayString(var7.keyBindRight.getKeyCode())
                     }
                  )
               );
         } else if (var5 == 102.0F) {
            this.gameController
               .ingameGUI
               .getChatGUI()
               .printChatMessage(new ChatComponentTranslation("demo.help.jump", new Object[]{GameSettings.getKeyDisplayString(var7.keyBindJump.getKeyCode())}));
         } else if (var5 == 103.0F) {
            this.gameController
               .ingameGUI
               .getChatGUI()
               .printChatMessage(
                  new ChatComponentTranslation("demo.help.inventory", new Object[]{GameSettings.getKeyDisplayString(var7.keyBindInventory.getKeyCode())})
               );
         }
      } else if (var4 == 6) {
         this.clientWorldController.playSound(var3.posX, var3.posY + var3.getEyeHeight(), var3.posZ, "random.successful_hit", 0.18F, 0.45F, false);
      } else if (var4 == 7) {
         this.clientWorldController.setRainStrength(var5);
      } else if (var4 == 8) {
         this.clientWorldController.setThunderStrength(var5);
      } else if (var4 == 10) {
         this.clientWorldController.spawnParticle(EnumParticleTypes.MOB_APPEARANCE, var3.posX, var3.posY, var3.posZ, 0.0, 0.0, 0.0, new int[0]);
         this.clientWorldController.playSound(var3.posX, var3.posY, var3.posZ, "mob.guardian.curse", 1.0F, 1.0F, false);
      }
   }

   @Override
   public void handleMaps(S34PacketMaps var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      MapData var2 = ItemMap.loadMapData(var1.getMapId(), this.gameController.theWorld);
      var1.setMapdataTo(var2);
      this.gameController.entityRenderer.getMapItemRenderer().updateMapTexture(var2);
   }

   @Override
   public void handleEffect(S28PacketEffect var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (var1.isSoundServerwide()) {
         this.gameController.theWorld.playBroadcastSound(var1.getSoundType(), var1.getSoundPos(), var1.getSoundData());
      } else {
         this.gameController.theWorld.playAuxSFX(var1.getSoundType(), var1.getSoundPos(), var1.getSoundData());
      }
   }

   @Override
   public void handleStatistics(S37PacketStatistics var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      boolean var3 = false;

      for (Entry var5 : client.util.DecompilerRuntime.<Entry>asIterable(var1.J().entrySet())) {
         StatBase var6 = (StatBase)var5.getKey();
         int var7 = (Integer)var5.getValue();
         if (var6.isAchievement() && var7 > 0) {
            if (this.V && this.gameController.thePlayer.getStatFileWriter().readStat(var6) == 0) {
               Achievement var8 = (Achievement)var6;
               this.gameController.guiAchievement.displayAchievement(var8);
               this.gameController.getTwitchStream().sendActionMetadata(new MetadataAchievement(var8), 0L);
               if (var6 == AchievementList.openInventory) {
                  this.gameController.gameSettings.showInventoryAchievementHint = false;
                  this.gameController.gameSettings.saveOptions();
               }
            }

            var3 = true;
         }

         this.gameController.thePlayer.getStatFileWriter().unlockAchievement(this.gameController.thePlayer, var6, var7);
      }

      if (!this.V && !var3 && this.gameController.gameSettings.showInventoryAchievementHint) {
         this.gameController.guiAchievement.displayUnformattedAchievement(AchievementList.openInventory);
      }

      this.V = true;
      if (this.gameController.currentScreen instanceof IProgressMeter) {
         ((IProgressMeter)this.gameController.currentScreen).doneLoading();
      }
   }

   @Override
   public void handleEntityEffect(S1DPacketEntityEffect var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = this.clientWorldController.getEntityByID(var1.getEntityId());
      if (var2 instanceof EntityLivingBase) {
         PotionEffect var3 = new PotionEffect(var1.getEffectId(), var1.getDuration(), var1.getAmplifier(), false, var1.I());
         var3.setPotionDurationMax(var1.v());
         ((EntityLivingBase)var2).addPotionEffect(var3);
      }
   }

   @Override
   public void handleCombatEvent(S42PacketCombatEvent var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = this.clientWorldController.getEntityByID(var1.P);
      EntityLivingBase var4 = var3 instanceof EntityLivingBase ? (EntityLivingBase)var3 : null;
      if (var1.eventType == S42PacketCombatEvent$Event.END_COMBAT) {
         long var5 = 1000 * var1.H / 20;
         MetadataCombat var7 = new MetadataCombat(this.gameController.thePlayer, var4);
         this.gameController.getTwitchStream().sendMetadataSpan(var7, 0L - var5, 0L);
      } else if (var1.eventType == S42PacketCombatEvent$Event.ENTITY_DIED) {
         Entity var8 = this.clientWorldController.getEntityByID(var1.Y);
         if (var8 instanceof EntityPlayer) {
            MetadataPlayerDeath var6 = new MetadataPlayerDeath((EntityPlayer)var8, var4);
            var6.H(var1.deathMessage);
            this.gameController.getTwitchStream().sendActionMetadata(var6, 0L);
         }
      }
   }

   @Override
   public void handleServerDifficulty(S41PacketServerDifficulty var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.theWorld.getWorldInfo().setDifficulty(var1.getDifficulty());
      this.gameController.theWorld.getWorldInfo().setDifficultyLocked(var1.isDifficultyLocked());
   }

   @Override
   public void handleCamera(S43PacketCamera var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = var1.getEntity(this.clientWorldController);
      if (var2 != null) {
         this.gameController.setRenderViewEntity(var2);
      }
   }

   @Override
   public void handleWorldBorder(S44PacketWorldBorder var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      var1.Q(this.clientWorldController.getWorldBorder());
   }

   @Override
   public void handleTitle(S45PacketTitle var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      S45PacketTitle$Type var2 = var1.getType();
      String var3 = null;
      String var4 = null;
      String var5 = var1.getMessage() != null ? var1.getMessage().getFormattedText() : "";
      switch (NetHandlerPlayClient$4.$SwitchMap$net$minecraft$network$play$server$S45PacketTitle$Type[var2.ordinal()]) {
         case 1:
            var3 = var5;
            break;
         case 2:
            var4 = var5;
            break;
         case 3:
            this.gameController.ingameGUI.displayTitle("", "", -1, -1, -1);
            this.gameController.ingameGUI.setDefaultTitlesTimes();
            return;
      }

      this.gameController.ingameGUI.displayTitle(var3, var4, var1.getFadeInTime(), var1.getDisplayTime(), var1.getFadeOutTime());
   }

   @Override
   public void handleSetCompressionLevel(S46PacketSetCompressionLevel var1) {
      if (!this.netManager.isLocalChannel()) {
         this.netManager.setCompressionTreshold(var1.getThreshold());
      }
   }

   @Override
   public void handlePlayerListHeaderFooter(S47PacketPlayerListHeaderFooter var1) {
      this.gameController.ingameGUI.getTabList().setHeader(var1.getHeader().getFormattedText().length() == 0 ? null : var1.getHeader());
      this.gameController.ingameGUI.getTabList().setFooter(var1.getFooter().getFormattedText().length() == 0 ? null : var1.getFooter());
   }

   @Override
   public void handleRemoveEntityEffect(S1EPacketRemoveEntityEffect var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = this.clientWorldController.getEntityByID(var1.getEntityId());
      if (var2 instanceof EntityLivingBase) {
         ((EntityLivingBase)var2).removePotionEffectClient(var1.getEffectId());
      }
   }

   @Override
   public void handlePlayerListItem(S38PacketPlayerListItem var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);

      for (S38PacketPlayerListItem$AddPlayerData var4 : client.util.DecompilerRuntime.<S38PacketPlayerListItem$AddPlayerData>asIterable(var1.getEntries())) {
         if (var1.getAction() == S38PacketPlayerListItem$Action.REMOVE_PLAYER) {
            this.playerInfoMap.remove(var4.getProfile().getId());
         } else {
            NetworkPlayerInfo var5 = (NetworkPlayerInfo)this.playerInfoMap.get(var4.getProfile().getId());
            if (var1.getAction() == S38PacketPlayerListItem$Action.ADD_PLAYER) {
               var5 = new NetworkPlayerInfo(var4);
               this.playerInfoMap.put(var5.getGameProfile().getId(), var5);
            }

            if (var5 != null) {
               switch (NetHandlerPlayClient$4.$SwitchMap$net$minecraft$network$play$server$S38PacketPlayerListItem$Action[var1.getAction().ordinal()]) {
                  case 1:
                     var5.setGameType(var4.getGameMode());
                     var5.u(var4.getPing());
                     break;
                  case 2:
                     var5.setGameType(var4.getGameMode());
                     break;
                  case 3:
                     var5.u(var4.getPing());
                     break;
                  case 4:
                     var5.setDisplayName(var4.getDisplayName());
               }
            }
         }
      }
   }

   @Override
   public void handleKeepAlive(S00PacketKeepAlive var1) {
      this.addToSendQueue(new C00PacketKeepAlive(var1.E()));
   }

   @Override
   public void handlePlayerAbilities(S39PacketPlayerAbilities var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      EntityPlayerSP var2 = this.gameController.thePlayer;
      var2.capabilities.isFlying = var1.s();
      var2.capabilities.isCreativeMode = var1.e();
      var2.capabilities.disableDamage = var1.X();
      var2.capabilities.allowFlying = var1.j();
      var2.capabilities.setFlySpeed(var1.o());
      var2.capabilities.setPlayerWalkSpeed(var1.Z());
   }

   @Override
   public void handleTabComplete(S3APacketTabComplete var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      String[] var2 = var1.o();
      if (this.gameController.currentScreen instanceof GuiChat var3) {
         var3.onAutocompleteResponse(var2);
      }
   }

   @Override
   public void handleSoundEffect(S29PacketSoundEffect var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      this.gameController.theWorld.playSound(var1.getX(), var1.getY(), var1.getZ(), var1.getSoundName(), var1.getVolume(), var1.getPitch(), false);
   }

   @Override
   public void handleResourcePack(S48PacketResourcePackSend var1) {
      String var3 = var1.getURL();
      String var4 = var1.getHash();
      if (var3.startsWith("level://")) {
         String var5 = var3.substring("level://".length());
         File var6 = new File(this.gameController.mcDataDir, "saves");
         File var7 = new File(var6, var5);
         if (var7.isFile()) {
            this.netManager.P(new C19PacketResourcePackStatus(var4, C19PacketResourcePackStatus$Action.ACCEPTED));
            Futures.addCallback(this.gameController.getResourcePackRepository().setResourcePackInstance(var7), new NetHandlerPlayClient$1(this, var4));
         } else {
            this.netManager.P(new C19PacketResourcePackStatus(var4, C19PacketResourcePackStatus$Action.FAILED_DOWNLOAD));
         }
      } else if (this.gameController.getCurrentServerData() != null
         && this.gameController.getCurrentServerData().getResourceMode() == ServerData$ServerResourceMode.ENABLED) {
         this.netManager.P(new C19PacketResourcePackStatus(var4, C19PacketResourcePackStatus$Action.ACCEPTED));
         Futures.addCallback(this.gameController.getResourcePackRepository().downloadResourcePack(var3, var4), new NetHandlerPlayClient$2(this, var4));
      } else if (this.gameController.getCurrentServerData() != null
         && this.gameController.getCurrentServerData().getResourceMode() != ServerData$ServerResourceMode.PROMPT) {
         this.netManager.P(new C19PacketResourcePackStatus(var4, C19PacketResourcePackStatus$Action.DECLINED));
      } else {
         this.gameController.addScheduledTask(new NetHandlerPlayClient$3(this, var4, var3));
      }
   }

   @Override
   public void handleEntityNBT(S49PacketUpdateEntityNBT var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var2 = var1.getEntity(this.clientWorldController);
      if (var2 != null) {
         var2.clientUpdateEntityNBT(var1.getTagCompound());
      }
   }

   @Override
   public void handleCustomPayload(S3FPacketCustomPayload var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if ("MC|TrList".equals(var1.getChannelName())) {
         PacketBuffer var3 = var1.getBufferData();

         try {
            int var4 = var3.readInt();
            GuiScreen var5 = this.gameController.currentScreen;
            if (var5 != null && var5 instanceof GuiMerchant && var4 == this.gameController.thePlayer.openContainer.windowId) {
               IMerchant var6 = ((GuiMerchant)var5).getMerchant();
               MerchantRecipeList var7 = MerchantRecipeList.readFromBuf(var3);
               var6.setRecipes(var7);
            }
         } catch (IOException var11) {
            logger.error("Couldn't load trade info", var11);
         } finally {
            var3.release();
         }
      } else if ("MC|Brand".equals(var1.getChannelName())) {
         this.gameController.thePlayer.setClientBrand(var1.getBufferData().readStringFromBuffer(32767));
      } else if ("MC|BOpen".equals(var1.getChannelName())) {
         ItemStack var13 = this.gameController.thePlayer.getCurrentEquippedItem();
         if (var13 != null && var13.getItem() == Items.written_book) {
            this.gameController.displayGuiScreen(new GuiScreenBook(this.gameController.thePlayer, var13, false));
         }
      }
   }

   @Override
   public void handleScoreboardObjective(S3BPacketScoreboardObjective var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Scoreboard var3 = this.clientWorldController.getScoreboard();
      HypixelUtil.scoreboardLines = null;

      try {
         HypixelUtil.isScoreboardLineContaining("____");
      } catch (Exception var5) {
      }

      if (var1.S() == 0) {
         ScoreObjective var4 = var3.addScoreObjective(var1.H(), IScoreObjectiveCriteria.DUMMY);
         var4.setDisplayName(var1.G());
         var4.setRenderType(var1.b());
      } else {
         ScoreObjective var6 = var3.getObjective(var1.H());
         if (var1.S() == 1) {
            var3.removeObjective(var6);
         } else if (var1.S() == 2) {
            var6.setDisplayName(var1.G());
            var6.setRenderType(var1.b());
         }
      }
   }

   @Override
   public void handleUpdateScore(S3CPacketUpdateScore var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Scoreboard var3 = this.clientWorldController.getScoreboard();
      ScoreObjective var4 = var3.getObjective(var1.getObjectiveName());
      HypixelUtil.scoreboardLines = null;

      try {
         HypixelUtil.isScoreboardLineContaining("____");
      } catch (Exception var6) {
      }

      if (var1.getScoreAction() == S3CPacketUpdateScore$Action.CHANGE) {
         Score var5 = var3.getValueFromObjective(var1.getPlayerName(), var4);
         var5.setScorePoints(var1.getScoreValue());
      } else if (var1.getScoreAction() == S3CPacketUpdateScore$Action.REMOVE) {
         if (StringUtils.isNullOrEmpty(var1.getObjectiveName())) {
            var3.removeObjectiveFromEntity(var1.getPlayerName(), (ScoreObjective)null);
         } else if (var4 != null) {
            var3.removeObjectiveFromEntity(var1.getPlayerName(), var4);
         }
      }
   }

   @Override
   public void handleDisplayScoreboard(S3DPacketDisplayScoreboard var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Scoreboard var3 = this.clientWorldController.getScoreboard();
      HypixelUtil.scoreboardLines = null;

      try {
         HypixelUtil.isScoreboardLineContaining("____");
      } catch (Exception var5) {
      }

      if (var1.r().length() == 0) {
         var3.setObjectiveInDisplaySlot(var1.q(), (ScoreObjective)null);
      } else {
         ScoreObjective var4 = var3.getObjective(var1.r());
         var3.setObjectiveInDisplaySlot(var1.q(), var4);
      }
   }

   @Override
   public void handleTeams(S3EPacketTeams var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Scoreboard var3 = this.clientWorldController.getScoreboard();
      HypixelUtil.scoreboardLines = null;

      try {
         HypixelUtil.isScoreboardLineContaining("____");
      } catch (Exception var7) {
      }

      ScorePlayerTeam var4;
      if (var1.getAction() == 0) {
         var4 = var3.createTeam(var1.getName());
      } else {
         var4 = var3.getTeam(var1.getName());
      }

      if (var1.getAction() == 0 || var1.getAction() == 2) {
         var4.setTeamName(var1.getDisplayName());
         var4.setNamePrefix(var1.getPrefix());
         var4.setNameSuffix(var1.getSuffix());
         var4.setChatFormat(EnumChatFormatting.r(var1.getColor()));
         var4.T(var1.getFriendlyFlags());
         Team$EnumVisible var5 = Team$EnumVisible.t(var1.getNameTagVisibility());
         if (var5 != null) {
            var4.k(var5);
         }
      }

      if (var1.getAction() == 0 || var1.getAction() == 3) {
         for (String var6 : client.util.DecompilerRuntime.<String>asIterable(var1.getPlayers())) {
            var3.addPlayerToTeam(var6, var1.getName());
         }
      }

      if (var1.getAction() == 4) {
         for (String var10 : client.util.DecompilerRuntime.<String>asIterable(var1.getPlayers())) {
            var3.removePlayerFromTeam(var10, var4);
         }
      }

      if (var1.getAction() == 1) {
         var3.removeTeam(var4);
      }
   }

   @Override
   public void handleParticles(S2APacketParticles var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      if (var1.getParticleCount() == 0) {
         double var3 = var1.getParticleSpeed() * var1.getXOffset();
         double var5 = var1.getParticleSpeed() * var1.getYOffset();
         double var7 = var1.getParticleSpeed() * var1.getZOffset();

         try {
            this.clientWorldController
               .spawnParticle(
                  var1.getParticleType(),
                  var1.isLongDistance(),
                  var1.getXCoordinate(),
                  var1.getYCoordinate(),
                  var1.getZCoordinate(),
                  var3,
                  var5,
                  var7,
                  var1.getParticleArgs()
               );
         } catch (Throwable var18) {
            logger.warn("Could not spawn particle effect " + var1.getParticleType());
         }
      } else {
         for (int var19 = 0; var19 < var1.getParticleCount(); var19++) {
            double var4 = this.avRandomizer.nextGaussian() * var1.getXOffset();
            double var6 = this.avRandomizer.nextGaussian() * var1.getYOffset();
            double var8 = this.avRandomizer.nextGaussian() * var1.getZOffset();
            double var10 = this.avRandomizer.nextGaussian() * var1.getParticleSpeed();
            double var12 = this.avRandomizer.nextGaussian() * var1.getParticleSpeed();
            double var14 = this.avRandomizer.nextGaussian() * var1.getParticleSpeed();

            try {
               this.clientWorldController
                  .spawnParticle(
                     var1.getParticleType(),
                     var1.isLongDistance(),
                     var1.getXCoordinate() + var4,
                     var1.getYCoordinate() + var6,
                     var1.getZCoordinate() + var8,
                     var10,
                     var12,
                     var14,
                     var1.getParticleArgs()
                  );
            } catch (Throwable var17) {
               logger.warn("Could not spawn particle effect " + var1.getParticleType());
               return;
            }
         }
      }
   }

   @Override
   public void handleEntityProperties(S20PacketEntityProperties var1) {
      PacketThreadUtil.checkThreadAndEnqueue(var1, this, this.gameController);
      Entity var3 = this.clientWorldController.getEntityByID(var1.getEntityId());
      if (var3 != null) {
         if (!(var3 instanceof EntityLivingBase)) {
            throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var3 + ")");
         }

         BaseAttributeMap var4 = ((EntityLivingBase)var3).getAttributeMap();

         for (S20PacketEntityProperties$Snapshot var6 : client.util.DecompilerRuntime.<S20PacketEntityProperties$Snapshot>asIterable(var1.w())) {
            IAttributeInstance var7 = var4.getAttributeInstanceByName(var6.C());
            if (var7 == null) {
               var7 = var4.registerAttribute(new RangedAttribute((IAttribute)null, var6.C(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
            }

            var7.setBaseValue(var6.R());
            var7.removeAllModifiers();

            for (AttributeModifier var9 : client.util.DecompilerRuntime.<AttributeModifier>asIterable(var6.c())) {
               var7.applyModifier(var9);
            }
         }

         if (var1.w().size() == 0 && var3 instanceof EntityPlayerSP && ProtocolVersionUtil.isAtLeast1_16_4()) {
            EntityPlayerSP var10 = Minecraft.getMinecraft().thePlayer;
            if (var10.isPotionActive(Potion.moveSpeed)) {
               PotionEffect var11 = var10.getActivePotionEffect(Potion.moveSpeed);
               Potion.potionTypes[var11.getPotionID()].applyAttributesModifiersToEntity(var10, var10.getAttributeMap(), var11.getAmplifier());
               this.s = var11;
            } else if (this.s != null) {
               Potion.potionTypes[this.s.getPotionID()].removeAttributesModifiersFromEntity(var10, var10.getAttributeMap(), this.s.getAmplifier());
               this.s = null;
            }
         }
      }
   }

   public NetworkManager getNetworkManager() {
      return this.netManager;
   }

   public Collection getPlayerInfoMap() {
      return this.playerInfoMap.values();
   }

   public NetworkPlayerInfo getPlayerInfo(UUID var1) {
      return (NetworkPlayerInfo)this.playerInfoMap.get(var1);
   }

   public NetworkPlayerInfo getPlayerInfo(String var1) {
      for (NetworkPlayerInfo var4 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(this.playerInfoMap.values())) {
         if (var4.getGameProfile().getName().equals(var1)) {
            return var4;
         }
      }

      return null;
   }

   public GameProfile getGameProfile() {
      return this.profile;
   }
}
