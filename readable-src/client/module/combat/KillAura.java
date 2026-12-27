package client.module.combat;

import client.event.BlockPlaceEvent;
import client.event.BooleanValueEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.event.MovementEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PostTickEvent;
import client.event.Render3DEvent;
import client.event.RenderWorldEvent;
import client.event.RotationEvent;
import client.event.TickEvent;
import client.event.UpdateEvent;
import client.management.FriendManager;
import client.management.NcpCheckManager;
import client.management.SettingGroup;
import client.minecraft.ViaLoadingBase;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.movement.NoSlowDown;
import client.module.movement.Scaffold;
import client.module.player.BedFucker;
import client.network.PacketCondition;
import client.network.PacketDirection;
import client.network.PacketQueueGate;
import client.network.PacketUtil;
import client.util.CollisionUtil;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.CombatUtil;
import client.util.EntitySnapshot;
import client.util.ItemUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.PositionRotation;
import client.util.RandomUtil;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import client.util.VelocitySampleBuffer;
import com.viaversion.viarewind.protocol.v1_9to1_8.storage.CooldownStorage;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.module.impl.combat.AntiVelocity;
import exhibition.module.impl.combat.AutoPot;
import exhibition.module.impl.combat.Criticals;
import exhibition.module.impl.movement.Fly;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Speed;
import exhibition.module.impl.render.TargetESP;
import exhibition.util.HypixelUtil;
import exhibition.util.TeamUtils;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item$ToolMaterial;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldSettings$GameType;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector2f;

public class KillAura extends Module {
   public final Setting teams = new Setting("TEAMS", true, "Attack Teammate or not.");
   public final Setting players = new Setting("PLAYERS", true, "Attack Player.");
   public final Setting bosses = new Setting("BOSSES", false, "Attack Wither or Ender dragon.");
   public final Setting animals = new Setting("ANIMALS", false, "Attack animals.");
   public final Setting mobs = new Setting("MOBS", false, "Attack mobs.");
   public final Setting golems = new Setting("GOLEMS", false, "Attack iron golems.");
   public final Setting silverfish = new Setting("SILVERFISH", false, "Attack silverfish.");
   public final Setting bot = new Setting("BOT", true, "Check is bot or not.");
   public SettingGroup settingGroup;
   public final Setting throughWalls = new Setting("THROUGH-WALLS", true, "Attack through walls.");
   public static final Setting weaponOnly = new Setting("WEAPON-ONLY", true, "Attack only when holding sword.");
   public final Setting fov = new Setting("FOV", 360, "Fov Check", 1.0, 1.0, 360.0);
   public Setting attackRange = new Setting("ATTACK-RANGE", 3.1, "Attack Entity Range.", 0.05, 3.0, 10.0);
   public final Setting swingRange = new Setting("SWING-RANGE", 4.5, "Swing Range.", 0.1, 3.0, 10.0);
   public Setting blockRange = new Setting("BLOCK-RANGE", 6.0, "Auto Block Range.", 0.1, 3.0, 10.0);
   public final Setting delay = new Setting("DELAY", 150, "Switch Delay.", 10.0, 0.0, 1000.0);
   public final Setting aps = new Setting("APS", 7, "Attack Per second.", 0.5, 1.0, 20.0);
   public final Setting pticks = new Setting("PTICKS", 1, "The amount of ticks to predict. 1 tick = 50ms", 1.0, 1.0, 10.0);
   public final Setting pscale = new Setting("PSCALE", 1.0, "The scale of how much prediction is applied.", 0.05, 0.0, 2.0);
   public final Setting prediction = new Setting("PREDICTION", true, "Predicts where the player will be on server side.");
   public final ModeSetting modeSetting = new ModeSetting(
      "Sort", "Distance", new String[]{"Distance", "Health", "Hurt Time", "FOV", "Bounty", "Angle", "Armor", "Health Vamp", "Bounty Vamp"}
   );
   public final ModeSetting targetMode = new ModeSetting("Mode", "Switch", new String[]{"Single", "Switch"});
   public final ModeSetting modeSetting_2 = new ModeSetting(
      "Auto Block", "Fake", new String[]{"None", "Vanilla", "Hypixel", "Watchdog", "Grim", "Fake", "ONCP", "Dev4"}
   );
   public final ModeSetting modeSetting_3 = new ModeSetting("Rotations", "Hypixel", new String[]{"None", "Normal", "Hypixel", "Grim", "NCP"});
   public static final ModeSetting modeSetting_4 = new ModeSetting("Keep Sprint", "None", new String[]{"None", "Normal", "0.6", "Hypixel"});
   public final ModeSetting attackMethod = new ModeSetting("Attack Method", "1.8", new String[]{"1.8", "1.9+"});
   public final Setting indicator = new Setting("INDICATOR", false, "Renders an indicator on target.");
   public final Setting reachCircle = new Setting("REACH-CIRCLE", false, "Renders a circle for your attack distance.");
   public final Setting manualblock = new Setting("MANUALBLOCK", false, "Only block when holding right mouse button.");
   public final Setting blockslow = new Setting("BLOCKSLOW", true, "No slow down when autoblocking");
   public final Timer timer = new Timer();
   public int targetIndex = 0;
   public boolean attackExecuted = false;
   public List targetList = new CopyOnWriteArrayList();
   public boolean autoBlockActive;
   public static EntitySnapshot entitySnapshot;
   public boolean blockState = false;
   public boolean blockInUse = false;
   public boolean unusedFlagA = false;
   public PacketQueueGate packetQueueGate;
   public long attackCooldownMs = 0L;
   public int autoBlockPhase = 0;
   public boolean silentSlotActive;
   public static boolean jumpRequested;
   public static boolean pendingJump;
   public static boolean critJumpActive;
   public static int critJumpTicks = -2;
   public static int critJumpPhase = 0;
   public boolean critReady;
   public static int critCooldownTicks = 0;
   public static boolean allowCriticals = true;
   public static boolean unusedFlagB = false;
   public final Random random = new Random();
   public boolean aimingAtTarget = false;
   public static boolean postMotionUpdate;
   public Vector2f vector2f = new Vector2f(0.0F, 0.0F);
   public int reblockCooldown = 0;
   public final Timer timer_2 = new Timer();
   public final HashMap hashMap = new HashMap();
   public int unusedTickCounter;
   public int groundTicks;
   public int ticksSinceVelocity;
   public final double[] valArray = new double[]{0.0, 0.0, 0.0};

   public KillAura(ModuleInfo var1) {
      super(var1);
      Setting[] var3 = new Setting[]{this.teams, this.players, this.bosses, this.animals, this.mobs, this.golems, this.silverfish, this.bot};
      this.settingMap
         .put("TARGETS", new Setting("TARGETS", this.settingGroup = new SettingGroup("Targets", var3), "What target should aura targets and attack."));
      this.registerSettings(
         new Setting[]{
            this.throughWalls,
            this.fov,
            this.attackRange,
            this.swingRange,
            this.blockRange,
            this.aps,
            this.delay,
            this.indicator,
            this.reachCircle,
            this.prediction,
            this.pticks,
            this.pscale,
            weaponOnly,
            this.manualblock,
            this.blockslow
         }
      );
      this.isSetting(new Setting("SORT", this.modeSetting, "Attack Entity Priority."));
      this.isSetting(new Setting("MODE", this.targetMode, "How to choose between entities."));
      this.isSetting(new Setting("AUTOBLOCK", this.modeSetting_2, "Auto block methods."));
      this.isSetting(new Setting("ROTATIONS", this.modeSetting_3, "Rotations methods."));
      this.isSetting(new Setting("KEEPSPRINTS", modeSetting_4, "Keep Sprint methods."));
      this.isSetting(new Setting("ATTACKMETHOD", this.attackMethod, "Attack methods."));
   }

   @Override
   public Category getCategory() {
      return Category.category_3;
   }

   @EventSubscribe(
      x = {
            BlockPlaceEvent.class,
            UpdateEvent.class,
            RenderWorldEvent.class,
            GameTickEvent.class,
            TickEvent.class,
            Render3DEvent.class,
            PlayerMotionEvent.class,
            PacketEvent.class,
            MotionUpdateEvent.class,
            MovementEvent.class,
            BooleanValueEvent.class,
            RotationEvent.class,
            PostTickEvent.class
      }
   )
   @Override
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         this.setText(this.targetMode.getText_2());
         if (var1 instanceof GameTickEvent var3) {
            if (var3.isPreTick()) {
               if (entitySnapshot == null
                  || this.isEntityLivingBase_3(entitySnapshot.getEntityLivingBase())
                  || this.isAxisAlignedBB(entitySnapshot.getBoundingBox())
                  || this.isAxisAlignedBB_2(entitySnapshot.getBoundingBox())
                  || this.timer.matches_3(((Number)this.delay.getValue()).longValue())) {
                  this.timer.reset();
                  ArrayList var4 = new ArrayList();

                  for (Entity var6 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.loadedEntityList)) {
                     if (var6 instanceof EntityLivingBase
                        && this.isEntityLivingBase_3((EntityLivingBase)var6)
                        && this.isEntityLivingBase_6((EntityLivingBase)var6)) {
                        var4.add((EntityLivingBase)var6);
                     }
                  }

                  if (var4.isEmpty()) {
                     entitySnapshot = null;
                  } else {
                     if (var4.stream().anyMatch((java.lang.Object p0) -> this.isEntityLivingBase_5(((net.minecraft.entity.EntityLivingBase) p0)))) {
                        var4.removeIf((java.lang.Object p0) -> this.lambda$onEvent$0(((net.minecraft.entity.EntityLivingBase) p0)));
                     }

                     if (var4.stream().anyMatch((java.lang.Object p0) -> this.isEntityLivingBase(((net.minecraft.entity.EntityLivingBase) p0)))) {
                        var4.removeIf((java.lang.Object p0) -> this.lambda$onEvent$1(((net.minecraft.entity.EntityLivingBase) p0)));
                     }

                     if (var4.stream().anyMatch((java.lang.Object p0) -> this.isEntityLivingBase_8(((net.minecraft.entity.EntityLivingBase) p0)))) {
                        var4.removeIf((java.lang.Object p0) -> this.lambda$onEvent$2(((net.minecraft.entity.EntityLivingBase) p0)));
                     }

                     var4.sort((java.lang.Object p0, java.lang.Object p1) -> this.lambda$onEvent$3(((net.minecraft.entity.EntityLivingBase) p0), ((net.minecraft.entity.EntityLivingBase) p1)));
                     if (this.targetMode.getText_2().equalsIgnoreCase("Switch") && this.attackExecuted) {
                        this.attackExecuted = false;
                        this.targetIndex++;
                     }

                     if (this.targetMode.getText_2().equalsIgnoreCase("Single") || this.targetIndex >= var4.size()) {
                        this.targetIndex = 0;
                     }

                     entitySnapshot = new EntitySnapshot((EntityLivingBase)var4.get(this.targetIndex));

                     for (EntityLivingBase var52 : client.util.DecompilerRuntime.<EntityLivingBase>asIterable(var4)) {
                        double var7 = var52.posX - var52.lastTickPosX;
                        double var9 = var52.posZ - var52.lastTickPosZ;
                        if (this.hashMap.containsKey(var52)) {
                           ((VelocitySampleBuffer)this.hashMap.get(var52)).addSample(var7, var9, mc.thePlayer.ticksExisted);
                        } else {
                           this.hashMap.put(var52, new VelocitySampleBuffer(var7, var9));
                        }
                     }
                  }
               }

               if (entitySnapshot != null) {
                  entitySnapshot = new EntitySnapshot(entitySnapshot.getEntityLivingBase());
               }
            } else if (!this.isLagBlockEnabled() && this.isUsingBlockItem() && !mc.thePlayer.isBlocking()) {
               mc.thePlayer.setItemInUse(mc.thePlayer.getHeldItem(), mc.thePlayer.getHeldItem().getMaxItemUseDuration());
            }
         }

         if (var1 instanceof MotionUpdateEvent var36) {
            postMotionUpdate = !var36.isPre();
            if (var36.isPre()) {
               this.ticksSinceVelocity++;
               if (mc.thePlayer.onGround) {
                  this.groundTicks++;
               } else {
                  this.groundTicks = 0;
               }

               if (this.unusedTickCounter > 0) {
                  this.unusedTickCounter--;
               }

               if (this.attackCooldownMs > 0L) {
                  this.attackCooldownMs -= 50L;
               }

               if (critJumpTicks > 0) {
                  critJumpTicks--;
               }

               if (critCooldownTicks > 0) {
                  critCooldownTicks--;
               }

               if (pendingJump && mc.thePlayer.isCollidedVertically && mc.thePlayer.onGround) {
                  if (jumpRequested) {
                     mc.thePlayer.jump();
                  }

                  pendingJump = false;
               }

               if (jumpRequested) {
                  jumpRequested = false;
               }

               if (!mc.thePlayer.onGround && !mc.thePlayer.isCollidedVertically) {
                  critJumpTicks = 1;
               }

               if (critJumpTicks < 0) {
                  critJumpActive = false;
               }

               boolean var41 = entitySnapshot != null && canAttack();
               boolean var49 = var41 && this.canAutoBlock() && !this.isLagBlockEnabled();
               if (!var49) {
                  if (this.modeSetting_2.getText_2().equalsIgnoreCase("Watchdog")) {
                     if (this.autoBlockActive && mc.thePlayer.isUsingItem()) {
                        this.switchToAlternateSlot();
                        this.restoreHeldSlot();
                        this.stopBlocking();
                     }
                  } else {
                     this.restoreHeldSlot();
                     if (this.autoBlockActive && mc.thePlayer.isUsingItem()) {
                        this.stopBlocking();
                     }
                  }

                  AntiVelocity var53 = (AntiVelocity)Client.getModuleManager().getObjectForClass(AntiVelocity.class);
                  if (AntiVelocity.ticksSinceKnockback < AntiVelocity.kbDelayTicks
                     && var53.modeSetting.getText_2().equalsIgnoreCase("Hypixel")
                     && this.autoBlockActive
                     && mc.thePlayer.isUsingItem()
                     && (Boolean)var53.blorp.getValue()) {
                     this.startLag();
                  } else {
                     this.stopLag();
                  }

                  this.autoBlockActive = false;
                  this.blockState = false;
                  this.autoBlockPhase = 0;
                  this.hashMap.clear();
               }

               if (var41) {
                  boolean var54 = false;
                  boolean var59 = false;
                  if (var49) {
                     switch (this.modeSetting_2.getText_2()) {
                        case "None":
                           if (CombatUtil.isUseKeyPressed()) {
                              this.autoBlockActive = true;
                              if (!this.isUsingBlockItem() && !Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock) {
                                 var54 = true;
                              }
                           } else {
                              this.autoBlockActive = false;
                              if (this.isUsingBlockItem() && !Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock) {
                                 this.stopBlocking();
                              }
                           }

                           this.stopLag();
                           this.blockState = false;
                           break;
                        case "Vanilla":
                           if (this.hasValidTarget()) {
                              if (!Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock) {
                                 this.matches(Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1], true);
                              }

                              this.stopLag();
                              this.autoBlockActive = true;
                              this.blockState = false;
                           } else {
                              this.stopLag();
                              this.autoBlockActive = false;
                              this.blockState = false;
                           }
                           break;
                        case "Hypixel":
                           if (this.hasValidTarget()) {
                              if (!Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock) {
                                 switch (this.autoBlockPhase) {
                                    case 0:
                                       this.aimingAtTarget = this.matches(
                                          Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1], true
                                       );
                                       var41 = false;
                                       this.autoBlockPhase = 1;
                                       break;
                                    case 1:
                                       if (this.aimingAtTarget) {
                                          this.interactWithTarget(Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1]);
                                       } else {
                                          this.startBlocking();
                                       }

                                       var59 = true;
                                       var41 = false;
                                       this.autoBlockPhase = 2;
                                       break;
                                    case 2:
                                       this.stopBlocking();
                                       var41 = false;
                                       if (this.attackCooldownMs <= 50L) {
                                          this.autoBlockPhase = 0;
                                       }
                                       break;
                                    default:
                                       this.autoBlockPhase = 0;
                                 }
                              }

                              this.autoBlockActive = true;
                              this.blockState = true;
                           } else {
                              this.stopLag();
                              if (this.autoBlockActive && mc.thePlayer.isUsingItem()) {
                                 this.stopBlocking();
                              }

                              this.autoBlockActive = false;
                              this.blockState = false;
                           }
                           break;
                        case "Watchdog":
                           if (this.hasValidTarget()) {
                              switch (this.autoBlockPhase) {
                                 case 0:
                                    if (!this.isUsingBlockItem()) {
                                       var54 = true;
                                    }

                                    var59 = true;
                                    this.autoBlockPhase = 1;
                                    break;
                                 case 1:
                                    this.switchToAlternateSlot();
                                    this.restoreHeldSlot();
                                    var41 = false;
                                    this.autoBlockPhase = 2;
                                    break;
                                 case 2:
                                    var41 = false;
                                    if (this.attackCooldownMs <= 50L) {
                                       this.autoBlockPhase = 0;
                                    }
                                    break;
                                 default:
                                    this.autoBlockPhase = 0;
                              }

                              this.autoBlockActive = true;
                              this.blockState = true;
                           } else {
                              this.stopLag();
                              if (this.autoBlockActive && mc.thePlayer.isUsingItem()) {
                                 this.switchToAlternateSlot();
                                 this.restoreHeldSlot();
                                 this.stopBlocking();
                              }

                              this.autoBlockActive = false;
                              this.blockState = false;
                           }
                           break;
                        case "Fake":
                           this.stopLag();
                           this.autoBlockActive = false;
                           this.blockState = this.hasValidTarget();
                           if (CombatUtil.isUseKeyPressed()
                              && !this.isUsingBlockItem()
                              && !Client.packetActionTracker.diggingBlock
                              && !Client.packetActionTracker.placedBlock) {
                              var54 = true;
                           }
                           break;
                        case "ONCP":
                           if (!this.hasValidTarget()) {
                              this.autoBlockActive = false;
                              this.stopLag();
                              this.blockState = false;
                           } else {
                              if (!Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock) {
                                 this.matches(Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1], false);
                                 if (this.isUsingBlockItem() && this.autoBlockActive) {
                                    this.stopBlocking();
                                    this.autoBlockActive = false;
                                 }

                                 boolean var10 = Client.getModuleManager().isClass(NoSlowDown.class);
                                 if (mc.thePlayer.isBlocking() && this.autoBlockActive && var10 && CombatUtil.isMoving() && mc.thePlayer.ticksExisted % 2 == 0) {
                                    this.stopBlocking();
                                    this.autoBlockActive = false;
                                 } else if (!this.autoBlockActive && ItemUtil.isHoldingSword()) {
                                    this.startBlocking();
                                    this.autoBlockActive = true;
                                 }
                              }

                              this.stopLag();
                              this.blockState = false;
                           }
                     }
                  }

                  boolean var63 = false;
                  if (this.isAxisAlignedBB_2(entitySnapshot.getBoundingBox())) {
                     float[] var68 = this.getAmountArrayForEntityLivingBase(entitySnapshot.getEntityLivingBase());
                     float[] var70 = new float[0];
                     switch (this.modeSetting_3.getText_2()) {
                        case "Normal":
                           var70 = new float[]{var68[0], var68[1]};
                           break;
                        case "Hypixel":
                           var70 = RotationUtil.computeAmountArray(
                              entitySnapshot.getBoundingBox(),
                              Client.silentRotationHandler.amountArray[0],
                              Client.silentRotationHandler.amountArray[1],
                              90.0F,
                              10.0F
                           );
                           break;
                        case "Grim":
                           float var13 = RotationUtil.wrapRelativeTo(Client.silentRotationHandler.amountArray[0], var68[0]);
                           var70 = new float[]{var13, var68[1]};
                           break;
                        case "NCP":
                           float var14 = var68[0];
                           float var15 = var68[1];
                           double var16 = RotationUtil.getDoubleForEntity(entitySnapshot.getEntityLivingBase());
                           boolean var18 = var16 <= 3.0;
                           float var19 = 0.0F;
                           if (var18) {
                              double var20 = entitySnapshot.getEntityLivingBase().posX - mc.thePlayer.posX;
                              double var22 = entitySnapshot.getEntityLivingBase().posY - mc.thePlayer.posY - 0.5;
                              double var24 = entitySnapshot.getEntityLivingBase().posZ - mc.thePlayer.posZ;
                              double var26 = Math.abs(entitySnapshot.getEntityLivingBase().posY - mc.thePlayer.posY);
                              double var28 = MathHelper.sqrt_double(var20 * var20 + var24 * var24);
                              if (var16 <= (HypixelUtil.isScoreboardTitleContaining("DUEL") ? 1.12 : 0.75) && var26 <= 1.5) {
                                 var14 = this.vector2f.x;
                                 var15 = MathHelper.clamp_float(88.9F + (float)(0.5 * Math.random()), -89.5F, 89.5F);
                              } else {
                                 float var30 = (float)(-(Math.atan2(var22 - 1.25, var28) * 180.0 / Math.PI));
                                 var15 = MathHelper.clamp_float(var30 / 1.1F, -89.5F, 89.5F);
                                 Vec3 var31 = this.computeVec3(this.vector2f.x, var15);
                                 double var32 = CollisionUtil.calculateDistance(
                                    new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ),
                                    mc.thePlayer.getEyeHeight(),
                                    var31,
                                    entitySnapshot.getVal(),
                                    entitySnapshot.getVal_2() + entitySnapshot.getEntityLivingBase().height / 2.0,
                                    entitySnapshot.getVal_3(),
                                    entitySnapshot.getEntityLivingBase().width,
                                    entitySnapshot.getEntityLivingBase().height,
                                    HypixelUtil.isScoreboardTitleContaining("DUEL")
                                       ? 1.2
                                       : (HypixelUtil.isScoreboardTitleContaining("HYPIXEL PIT") ? 0.85 : 1.0)
                                 );
                                 float var34 = (float)MathUtil.roundToMultiple(this.vector2f.x + var14 / 1.1F, 20.0);
                                 boolean var35 = NcpCheckManager.INSTANCE
                                    .isPositionRotation(
                                       new PositionRotation(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, var34, 0.0F),
                                       entitySnapshot.getEntityLivingBase()
                                    );
                                 if (this.timer_2.matches_2(1000L) && var32 >= 0.11 && !var35 || this.timer_2.matches_2(200L) && !var35 && var32 >= 0.2) {
                                    var19 += var14;
                                    this.timer_2.reset();
                                    this.vector2f.x = (float)MathUtil.roundToMultiple(this.vector2f.x += var19, 20.0) + MathUtil.randomInt(1, -1);
                                 }

                                 var14 = this.vector2f.x;
                              }
                           }

                           var14 = RotationUtil.wrapRelativeTo(Client.silentRotationHandler.amountArray[0], var14);
                           var70 = new float[]{var14, var15};
                           break;
                        case "None":
                           var70 = new float[]{mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
                     }

                     var70 = RotationUtil.computeAmountArray(var70, Client.silentRotationHandler.amountArray);
                     var70[1] = MathHelper.clamp_float(var70[1], -90.0F, 90.0F);
                     Client.silentRotationHandler.setRotation(var70);
                     this.vector2f.x = Client.silentRotationHandler.amountArray[0];
                     this.vector2f.y = Client.silentRotationHandler.amountArray[1];
                     if (var41) {
                        var63 = this.matches(
                           Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1], !(Boolean)this.prediction.getValue()
                        );
                     }
                  }

                  if (var54) {
                     if (var63) {
                        this.interactWithTarget(Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1]);
                     } else {
                        this.startBlocking();
                     }
                  }

                  if (var59) {
                     this.restartLag();
                  }
               }
            }
         }

         if (var1 instanceof MovementEvent) {
            MovementEvent var40 = (MovementEvent)var1.getEvent();
            boolean var47 = Client.getModuleManager().isClass(Criticals.class)
               && critCooldownTicks <= 0
               && !Client.getModuleManager().isClass(Speed.class)
               && !Client.getModuleManager().isClass(Fly.class)
               && !Client.getModuleManager().isClass(LongJump.class);
            if (var40.isPreMove() && var47 && critJumpTicks > 0) {
               critCooldownTicks = 2;
               critJumpActive = true;
               var1.setCancelled(true);
               var40.setModified(false);
            }

            if (!var40.isPreMove()) {
               critJumpActive = false;
               critCooldownTicks = 2;
               critJumpTicks = 0;
            }
         } else {
            if (var1 instanceof PlayerMotionEvent) {
               PlayerMotionEvent var37 = (PlayerMotionEvent)var1.getEvent();
               boolean var42 = entitySnapshot != null && canAttack();
               boolean var50 = var42 && this.canAutoBlock() && !this.isLagBlockEnabled();
               if (var42 && var50) {
                  switch (this.modeSetting_2.getText_2()) {
                     case "ONCP":
                        if (this.hasValidTarget()) {
                           if (!Client.packetActionTracker.diggingBlock
                              && !Client.packetActionTracker.placedBlock
                              && !this.autoBlockActive
                              && ItemUtil.isHoldingSword()
                              && mc.thePlayer.isBlocking()) {
                              this.startBlocking();
                              this.autoBlockActive = true;
                           }

                           this.stopLag();
                           this.blockState = false;
                        } else {
                           this.autoBlockActive = false;
                           this.stopLag();
                           this.blockState = false;
                        }
                  }
               }

               if (var37.isPre()) {
                  if (this.vector2f.x == 0.0F && this.vector2f.y == 0.0F) {
                     this.vector2f.x = mc.thePlayer.rotationYaw;
                     this.vector2f.y = mc.thePlayer.rotationPitch;
                  }

                  if (entitySnapshot != null && Client.getModuleManager().isClass(Criticals.class)) {
                     boolean var56 = entitySnapshot.getEntityLivingBase().hurtTime <= 1 || entitySnapshot.getEntityLivingBase().q6 <= 1;
                     boolean var61 = entitySnapshot.getEntityLivingBase().q6 <= 0
                        || entitySnapshot.getEntityLivingBase().hurtResistantTime <= 10 && entitySnapshot.getEntityLivingBase().hurtResistantTime >= 7
                        || entitySnapshot.getEntityLivingBase().hurtTime > 7;
                     if (var56 && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically && this.hasGroundBelow()) {
                        Criticals var64 = (Criticals)((Criticals)Client.getModuleManager().getObjectForClass(Criticals.class)).getModule();
                        if (var64.isPacketOldMode()) {
                           if (var61 && critJumpPhase == 0) {
                              critJumpTicks = 1;
                              jumpRequested = true;
                              this.critReady = false;
                              var37.computePlayerMotionEvent(var37.getVal() + 0.123259982345);
                              var37.computePlayerMotionEvent_3(true);
                              var37.computePlayerMotionEvent_2(true);
                              critJumpPhase = 1;
                           } else if (critJumpPhase != 1 && critJumpPhase != 4 && critJumpPhase != 8) {
                              if ((critJumpPhase == 2 || critJumpPhase == 5 || critJumpPhase == 9) && var37.getVal() == mc.thePlayer.posY && var37.isOnGround()
                                 )
                               {
                                 this.critReady = false;
                                 var37.computePlayerMotionEvent_2(true);
                                 critJumpPhase = 0;
                              }
                           } else if (var37.getVal() == mc.thePlayer.posY && var37.isOnGround()) {
                              jumpRequested = true;
                              this.critReady = true;
                              var37.computePlayerMotionEvent(var37.getVal() + 0.007009293587589542);
                              var37.computePlayerMotionEvent_3(false);
                              var37.computePlayerMotionEvent_2(true);
                              critJumpPhase = 2;
                           }

                           if (critJumpPhase == 6) {
                              critJumpPhase++;
                           }

                           if (critJumpPhase == 10) {
                              critJumpPhase = 0;
                           }
                        } else if (var64.isGroundMode()) {
                           if (var61 && critJumpPhase == 0) {
                              critJumpTicks = 5;
                              jumpRequested = true;
                              var37.computePlayerMotionEvent(var37.getVal() + 0.125);
                              var37.computePlayerMotionEvent_3(false);
                              var37.computePlayerMotionEvent_2(true);
                           } else if (critJumpPhase >= 1) {
                              if (critJumpPhase > 2 || CombatUtil.isMoving()) {
                                 this.critReady = true;
                              }

                              var37.computePlayerMotionEvent(var37.getVal() + 0.125);
                              switch (critJumpPhase) {
                                 case 1:
                                    jumpRequested = true;
                                    var37.computePlayerMotionEvent(var37.getVal() + 0.046599998474120774);
                                    break;
                                 case 2:
                                    jumpRequested = true;
                                    var37.computePlayerMotionEvent(var37.getVal() + 0.046599998474120774 - 0.07501);
                                    break;
                                 case 3:
                                    var37.computePlayerMotionEvent(var37.getVal() + -0.10342000152587921);
                              }

                              var37.computePlayerMotionEvent_3(false);
                              var37.computePlayerMotionEvent_2(true);
                           }

                           critJumpPhase++;
                           if (critJumpPhase >= 4) {
                              critJumpPhase = -1;
                           }
                        } else if (var64.isGroundOldMode()) {
                           if (var61 && critJumpPhase == 0) {
                              critJumpTicks = 2;
                              jumpRequested = true;
                              var37.computePlayerMotionEvent(var37.getVal() + 0.07234F + 2.3E-6F * Math.random());
                              var37.computePlayerMotionEvent_3(false);
                              var37.computePlayerMotionEvent_2(true);
                              this.critReady = false;
                              critJumpPhase = 1;
                           } else if (critJumpPhase == 1) {
                              this.critReady = true;
                              var37.computePlayerMotionEvent(var37.getVal() + 0.0076092939542 - 2.475776E-10F * Math.random());
                              var37.computePlayerMotionEvent_3(false);
                              var37.computePlayerMotionEvent_2(true);
                              critJumpPhase = 0;
                           } else {
                              critJumpPhase = 0;
                           }
                        } else if (var64.isPacketMode()) {
                           boolean var69 = entitySnapshot != null && this.isEntityLivingBase(entitySnapshot.getEntityLivingBase()) && canAttack();
                           if (var69 && var61 && this.hasGroundBelow() && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
                              critJumpTicks = 2;
                              jumpRequested = true;
                              var37.computePlayerMotionEvent(var37.getVal() + 0.125);
                              var37.computePlayerMotionEvent_3(false);
                              var37.computePlayerMotionEvent_2(true);
                              this.critReady = true;
                           }
                        }
                     } else {
                        critJumpPhase = 0;
                     }
                  } else {
                     critJumpPhase = 0;
                     this.critReady = true;
                  }
               } else {
                  if (entitySnapshot != null && canAttack()) {
                     this.critReady = false;
                     if (!this.isLagBlockEnabled() && this.reblockCooldown <= 0 && mc.thePlayer.isBlocking() && !this.autoBlockActive) {
                        this.autoBlockActive = true;
                        this.startBlocking();
                     }
                  }

                  this.reblockCooldown--;
               }
            }

            if (var1 instanceof PacketEvent && !var1.isCancelled()) {
               PacketEvent var38 = (PacketEvent)var1;
               if (var38.getPacket() instanceof S08PacketPlayerPosLook) {
                  Criticals var43 = (Criticals)((Criticals)Client.getModuleManager().getObjectForClass(Criticals.class)).getModule();
                  critCooldownTicks = var43.isPacketMode() ? 20 : 6;
                  critJumpPhase = 0;
                  this.stopLag();
               }

               if (var38.isInbound() && var38.getPacket() instanceof S12PacketEntityVelocity) {
                  S12PacketEntityVelocity var44 = (S12PacketEntityVelocity)var38.getPacket();
                  if (mc.thePlayer != null && var44.getEntityID() == mc.thePlayer.getEntityId()) {
                     this.ticksSinceVelocity = 0;
                  }
               }

               if (var38.getPacket() instanceof C07PacketPlayerDigging) {
                  C07PacketPlayerDigging var45 = (C07PacketPlayerDigging)var38.getPacket();
                  if (var45.getStatus() == C07PacketPlayerDigging$Action.RELEASE_USE_ITEM) {
                     this.blockInUse = false;
                  }
               }

               if (var38.getPacket() instanceof C09PacketHeldItemChange) {
                  this.blockInUse = false;
                  if (this.autoBlockActive) {
                     mc.thePlayer.stopUsingItem();
                  }
               }
            }

            if (var1 instanceof Render3DEvent) {
               Render3DEvent var39 = (Render3DEvent)var1.getEvent();
               float var46 = var39.partialTicks;
               ColorRGBA var51 = ColorPalette.colorRGBA_7;
               if ((Boolean)this.indicator.getValue() && entitySnapshot != null) {
                  Render3DEvent var57 = (Render3DEvent)var1.getEvent();
                  GL11.glPushMatrix();
                  RenderUtil.begin3D();
                  mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
                  if (entitySnapshot != null) {
                     GlStateManager.pushMatrix();
                     double[] var62 = new double[]{0.0, 0.0, 0.0};
                     if ((Boolean)this.prediction.getValue()) {
                        var62 = this.computeValArray(
                           entitySnapshot.getEntityLivingBase(), ((Number)this.pticks.getValue()).intValue(), ((Number)this.pscale.getValue()).doubleValue()
                        );
                     }

                     double var65 = entitySnapshot.getEntityLivingBase().prevPosX
                        + (entitySnapshot.getEntityLivingBase().posX - entitySnapshot.getEntityLivingBase().prevPosX) * var57.partialTicks
                        - RenderManager.P
                        + var62[0];
                     double var72 = entitySnapshot.getEntityLivingBase().prevPosY
                        + (entitySnapshot.getEntityLivingBase().posY - entitySnapshot.getEntityLivingBase().prevPosY) * var57.partialTicks
                        - RenderManager.g
                        + var62[1];
                     double var74 = entitySnapshot.getEntityLivingBase().prevPosZ
                        + (entitySnapshot.getEntityLivingBase().posZ - entitySnapshot.getEntityLivingBase().prevPosZ) * var57.partialTicks
                        - RenderManager.m
                        + var62[2];
                     GlStateManager.translate(var65, var72, var74);
                     GlStateManager.rotate(
                        -(
                           entitySnapshot.getEntityLivingBase().prevRotationYawHead
                              + (entitySnapshot.getEntityLivingBase().rotationYawHead - entitySnapshot.getEntityLivingBase().prevRotationYawHead)
                                 * var57.partialTicks
                        ),
                        0.0F,
                        1.0F,
                        0.0F
                     );
                     float var78 = entitySnapshot.getEntityLivingBase().getCollisionBorderSize();
                     AxisAlignedBB var79 = entitySnapshot.getEntityLivingBase().getEntityBoundingBox().p(var78, var78, var78);
                     AxisAlignedBB var81 = new AxisAlignedBB(
                        var79.minX - entitySnapshot.getEntityLivingBase().posX,
                        var79.minY - entitySnapshot.getEntityLivingBase().posY,
                        var79.minZ - entitySnapshot.getEntityLivingBase().posZ,
                        var79.maxX - entitySnapshot.getEntityLivingBase().posX,
                        var79.maxY - entitySnapshot.getEntityLivingBase().posY,
                        var79.maxZ - entitySnapshot.getEntityLivingBase().posZ
                     );
                     RenderUtil.applyColor(
                        entitySnapshot.getEntityLivingBase().hurtTime > 0 ? ColorUtil.withAlpha(1186128252, 75) : ColorUtil.toArgb(255, 41, 41, 75)
                     );
                     RenderUtil.drawFilledBox(var81);
                     RenderUtil.applyColor(
                        entitySnapshot.getEntityLivingBase().hurtTime > 0 ? ColorUtil.withAlpha(-5054084, 200) : ColorUtil.toArgb(255, 41, 41, 200)
                     );
                     GL11.glLineWidth(1.0F);
                     RenderUtil.drawBoundingBoxOutline(var81);
                     GL11.glPopMatrix();
                  }

                  RenderUtil.end3D();
                  GL11.glPopMatrix();
               }

               if ((Boolean)this.reachCircle.getValue()) {
                  double var58 = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * var46 - RenderManager.P;
                  double var66 = mc.thePlayer.prevPosY + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * var46 - RenderManager.g;
                  double var73 = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * var46 - RenderManager.m;
                  float var75 = 3.0F;
                  double var76 = ((Number)this.attackRange.getValue()).doubleValue();
                  GlStateManager.pushMatrix();
                  GL11.glLineWidth(3.0F);

                  for (float var80 = 0.0F; var80 < 360.0F; var80 += var75) {
                     double var82 = Math.toRadians(var80);
                     double var83 = Math.toRadians(var80 + var75);
                     double var85 = var58 + var76 * Math.cos(var82);
                     double var86 = var73 + var76 * Math.sin(var82);
                     double var87 = var58 + var76 * Math.cos(var83);
                     double var88 = var73 + var76 * Math.sin(var83);
                     RenderUtil.drawLine3D(var85, var66, var86, var87, var66, var88, var51.toArgb());
                  }

                  GlStateManager.popMatrix();
               }
            }

            if ((var1 instanceof BlockPlaceEvent || var1 instanceof UpdateEvent || var1 instanceof RenderWorldEvent)
               && entitySnapshot != null
               && canAttack()
               && (!(var1 instanceof BlockPlaceEvent) || !this.isLagBlockEnabled())) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.stopLag();
      if (this.autoBlockActive
         && mc.thePlayer.isUsingItem()
         && (this.modeSetting_2.getText_2().equalsIgnoreCase("Hypixel") || this.modeSetting_2.getText_2().equalsIgnoreCase("Watchdog"))) {
         int var1 = mc.playerController.currentPlayerItem;
         int var2 = this.findFreeHotbarSlot(var1);
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(var2));
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(var1));
      }

      this.autoBlockActive = false;
      this.blockState = false;
      this.autoBlockPhase = 0;
      entitySnapshot = null;
      jumpRequested = false;
      pendingJump = false;
      critJumpActive = false;
      critJumpTicks = -2;
      critJumpPhase = 0;
      this.critReady = false;
      critCooldownTicks = 0;
      allowCriticals = true;
      this.reblockCooldown = -1;
      this.silentSlotActive = false;
      this.hashMap.clear();
      this.unusedTickCounter = 0;
      this.groundTicks = 0;
      this.ticksSinceVelocity = 0;
      this.aimingAtTarget = false;
   }

   @Override
   public void onEnable() {
      entitySnapshot = null;
      this.targetIndex = 0;
      this.attackExecuted = false;
      this.attackCooldownMs = 0L;
      this.autoBlockPhase = 0;
      this.unusedTickCounter = 0;
      this.groundTicks = 0;
      this.ticksSinceVelocity = 0;
      jumpRequested = false;
      pendingJump = false;
      critJumpActive = false;
      critJumpTicks = -2;
      critJumpPhase = 0;
      this.critReady = false;
      critCooldownTicks = 0;
      allowCriticals = true;
      this.reblockCooldown = 0;
      this.silentSlotActive = false;
      if (mc.thePlayer != null) {
         this.vector2f.x = mc.thePlayer.rotationYaw;
         this.vector2f.y = mc.thePlayer.rotationPitch;
      }

      this.hashMap.clear();
   }

   public static boolean isKeepSprintHypixelActive() {
      if (!postMotionUpdate) {
         return false;
      }

      if (!modeSetting_4.getText_2().equalsIgnoreCase("Hypixel")) {
         return false;
      }

      AntiVelocity var0 = (AntiVelocity)Client.getModuleManager().getObjectForClass(AntiVelocity.class);
      return AntiVelocity.ticksSinceKnockback < AntiVelocity.kbDelayTicks && var0.modeSetting.getText_2().equalsIgnoreCase("Hypixel");
   }

   public Vec3 computeVec3(float var1, float var2) {
      double var3 = -Math.sin(Math.toRadians(var2));
      double var5 = Math.cos(Math.toRadians(var2));
      double var7 = -var5 * Math.sin(Math.toRadians(var1));
      double var9 = var5 * Math.cos(Math.toRadians(var1));
      return new Vec3(var7, var3, var9);
   }

   public float wrapAngleRelative(float var1, float var2) {
      return var2 + (((var1 - var2 + 180.0F) % 360.0F + 360.0F) % 360.0F - 180.0F);
   }

   public int findSwordSlot(int var1) {
      for (int var3 = 0; var3 < 9; var3++) {
         if (var3 != var1) {
            ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
            if (var4 != null && var4.getItem() instanceof ItemSword) {
               return var3;
            }
         }
      }

      return -1;
   }

   public int findFreeHotbarSlot(int var1) {
      for (int var3 = 0; var3 < 9; var3++) {
         if (var3 != var1 && mc.thePlayer.inventory.getStackInSlot(var3) == null) {
            return var3;
         }
      }

      for (int var5 = 0; var5 < 9; var5++) {
         if (var5 != var1) {
            ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var5);
            if (var4 != null && !var4.hasDisplayName()) {
               return var5;
            }
         }
      }

      return Math.floorMod(var1 - 1, 9);
   }

   public boolean canAutoBlock() {
      if ((Boolean)this.manualblock.getValue() && !Mouse.isButtonDown(100 + mc.gameSettings.keyBindUseItem.getKeyCode())) {
         return false;
      }

      AntiVelocity var1 = (AntiVelocity)Client.getModuleManager().getObjectForClass(AntiVelocity.class);
      if (AntiVelocity.ticksSinceKnockback < AntiVelocity.kbDelayTicks && var1.modeSetting.getText_2().equalsIgnoreCase("Hypixel")) {
         this.blockState = true;
         if ((Boolean)var1.blorp.getValue()) {
            this.startLag();
         }

         return false;
      } else {
         return ItemUtil.isHoldingSword();
      }
   }

   public boolean hasValidTarget() {
      return mc.theWorld.loadedEntityList.stream().anyMatch((java.lang.Object p0) -> this.lambda$hasValidTarget$4(((net.minecraft.entity.Entity) p0)));
   }

   public static boolean canAttack() {
      if (mc.thePlayer == null || mc.theWorld == null) {
         return false;
      }

      if (mc.playerController.getIsHittingBlock()) {
         return false;
      }

      if ((Boolean)weaponOnly.getValue() && !isHoldingWeapon()) {
         return false;
      }

      if ((ItemUtil.isHoldingConsumable() || ItemUtil.isHoldingBow()) && CombatUtil.isUseKeyPressed()) {
         return false;
      }

      if (isOtherModuleActive()) {
         return false;
      }

      if (mc.objectMouseOver == null) {
         return false;
      }

      if (mc.objectMouseOver.typeOfHit.equals(MovingObjectPosition$MovingObjectType.BLOCK) && CombatUtil.isAttackKeyPressed()) {
         return false;
      }

      if (!critJumpActive && critJumpTicks > 0) {
      }

      return !Client.getModuleManager().isClass(Criticals.class) || critCooldownTicks <= 0;
   }

   public static boolean isOtherModuleActive() {
      if (((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule().isEnabled()) {
         return true;
      } else if (Client.getModuleManager().isClass(AutoBlockIn.class)) {
         return true;
      } else if (!AutoPot.splashing && AutoPot.jumpTicks <= 0) {
         BedFucker var0 = (BedFucker)((BedFucker)Client.getModuleManager().getObjectForClass(BedFucker.class)).getModule();
         return var0.isEnabled() && (var0.isTargeting() || var0.isBreaking());
      } else {
         return true;
      }
   }

   public boolean isLagBlockEnabled() {
      return Client.getModuleManager().isClass(LagBlock.class);
   }

   public void interactWithTarget(float var1, float var2) {
      if (entitySnapshot != null) {
         if ((Boolean)this.prediction.getValue()) {
            float[] var3 = this.computeAmountArray_2(entitySnapshot.getEntityLivingBase(), mc.thePlayer);
            var1 = var3[0];
            var2 = var3[1];
         }

         MovingObjectPosition var4 = RotationUtil.computeMovingObjectPosition(entitySnapshot.getBoundingBox(), var1, var2, 8.0);
         if (var4 != null && mc.thePlayer.getHeldItem() != null) {
            mc.playerController.syncCurrentPlayItem();
            PacketUtil.processPacket_2(
               new C02PacketUseEntity(
                  entitySnapshot.getEntityLivingBase(),
                  new Vec3(
                     var4.hitVec.xCoord - entitySnapshot.getVal(),
                     var4.hitVec.yCoord - entitySnapshot.getVal_2(),
                     var4.hitVec.zCoord - entitySnapshot.getVal_3()
                  )
               )
            );
            PacketUtil.processPacket_2(new C02PacketUseEntity(entitySnapshot.getEntityLivingBase(), C02PacketUseEntity$Action.INTERACT));
            PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
            mc.thePlayer.setItemInUse(mc.thePlayer.getHeldItem(), mc.thePlayer.getHeldItem().getMaxItemUseDuration());
            this.blockInUse = true;
         }
      }
   }

   public void interactTargetOnly(float var1, float var2) {
      if (entitySnapshot != null) {
         if ((Boolean)this.prediction.getValue()) {
            float[] var3 = this.computeAmountArray_2(entitySnapshot.getEntityLivingBase(), mc.thePlayer);
            var1 = var3[0];
            var2 = var3[1];
         }

         MovingObjectPosition var4 = RotationUtil.computeMovingObjectPosition(entitySnapshot.getBoundingBox(), var1, var2, 8.0);
         if (var4 != null) {
            mc.playerController.syncCurrentPlayItem();
            PacketUtil.processPacket_2(
               new C02PacketUseEntity(
                  entitySnapshot.getEntityLivingBase(),
                  new Vec3(
                     var4.hitVec.xCoord - entitySnapshot.getVal(),
                     var4.hitVec.yCoord - entitySnapshot.getVal_2(),
                     var4.hitVec.zCoord - entitySnapshot.getVal_3()
                  )
               )
            );
            PacketUtil.processPacket_2(new C02PacketUseEntity(entitySnapshot.getEntityLivingBase(), C02PacketUseEntity$Action.INTERACT));
         }
      }
   }

   public void startBlocking() {
      mc.playerController.syncCurrentPlayItem();
      this.processItemStack(mc.thePlayer.getHeldItem());
   }

   public void processItemStack(ItemStack var1) {
      PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(var1));
      mc.thePlayer.setItemInUse(var1, var1.getMaxItemUseDuration());
      this.blockInUse = true;
   }

   public long computeAttackDelayMs() {
      return !this.modeSetting_2.getText_2().equalsIgnoreCase("ONCP")
            && !this.modeSetting_2.getText_2().equalsIgnoreCase("Vanilla")
            && !this.modeSetting_2.getText_2().equalsIgnoreCase("Spoof")
            && !this.modeSetting_2.getText_2().equalsIgnoreCase("Swap")
            && !this.modeSetting_2.getText_2().equalsIgnoreCase("Fake")
         ? (long)(1000.0F / ((Number)this.aps.getValue()).floatValue())
         : 1000L
            / RandomUtil.randomLong(
               ((Number)this.aps.getValue()).longValue(), (long)MathUtil.clamp(((Number)this.aps.getValue()).floatValue() + 3.0F, 0.0F, 20.0F)
            );
   }

   public boolean isTargetInReach() {
      if (entitySnapshot != null && mc.thePlayer != null) {
         double var1 = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
         return RotationUtil.getDoubleForEntity(entitySnapshot.getEntityLivingBase()) <= 3.0 + var1;
      } else {
         return false;
      }
   }

   public boolean matches(float var1, float var2, boolean var3) {
      AntiVelocity var5 = (AntiVelocity)Client.getModuleManager().getObjectForClass(AntiVelocity.class);
      if (!Client.packetActionTracker.diggingBlock
         && !Client.packetActionTracker.placedBlock
         && (AntiVelocity.ticksSinceKnockback >= AntiVelocity.kbDelayTicks || !var5.modeSetting.getText_2().equalsIgnoreCase("Hypixel"))) {
         if (!this.isLagBlockEnabled() && this.isUsingBlockItem() && this.modeSetting_2.getText_2().equalsIgnoreCase("Vanilla")) {
            return false;
         }

         if (this.attackCooldownMs > 0L) {
            return false;
         }

         this.attackCooldownMs = this.attackCooldownMs + this.computeAttackDelayMs();
         boolean var6 = false;
         boolean var7 = false;
         if (Client.getModuleManager().isClass(Criticals.class) && critCooldownTicks <= 0) {
            boolean var8 = mc.thePlayer.fallDistance > 0.0625F && !mc.thePlayer.onGround || this.critReady;
            boolean var9 = entitySnapshot.getEntityLivingBase().q6 <= 0
               || entitySnapshot.getEntityLivingBase().hurtResistantTime <= 10 && entitySnapshot.getEntityLivingBase().hurtResistantTime >= 7
               || entitySnapshot.getEntityLivingBase().hurtTime > 7;
            var6 = var8;
            var7 = var9 && this.critReady;
         }

         if (var7) {
            Criticals var12 = (Criticals)((Criticals)Client.getModuleManager().getObjectForClass(Criticals.class)).getModule();
            if (var12.isPacketMode() && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically && this.critReady) {
               PacketUtil.processPacket(
                  new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.046599998474120774, mc.thePlayer.posZ, false)
               );
            }
         }

         if (Client.getModuleManager().isClass(Criticals.class) && !var6 && critCooldownTicks > 0) {
            return false;
         }

         if (ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            mc.thePlayer.swingItem();
         }

         mc.thePlayer.zAlt();
         if ((Boolean)this.prediction.getValue()) {
            float[] var13 = this.computeAmountArray_2(entitySnapshot.getEntityLivingBase(), mc.thePlayer);
            var1 = var13[0];
            var2 = var13[1];
         }

         if (RotationUtil.computeMovingObjectPosition(entitySnapshot.getBoundingBox(), var1, var2, ((Number)this.attackRange.getValue()).floatValue()) == null
            && var3) {
            return false;
         }

         boolean var14;
         label108: {
            var14 = true;
            if (this.attackMethod.getText_2().equalsIgnoreCase("1.9+")) {
               try {
                  UserConnection var16 = (UserConnection)Via.getManager().getConnectionManager().getConnections().iterator().next();
                  if (var16 != null) {
                     CooldownStorage var10 = (CooldownStorage)var16.get(CooldownStorage.class);
                     if (var10 != null) {
                        var14 = var10.getCooldown() >= 1.0;
                     }
                  }
                  break label108;
               } catch (Exception var11) {
                  var14 = true;
               }
            }

            var14 = true;
         }

         if (var14) {
            PacketUtil.processPacket_2(new C02PacketUseEntity(entitySnapshot.getEntityLivingBase(), C02PacketUseEntity$Action.ATTACK));
            if (mc.playerController.getCurrentGameType() != WorldSettings$GameType.SPECTATOR) {
               CombatUtil.processEntity(entitySnapshot.getEntityLivingBase());
            }

            if (!ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
               PacketUtil.processPacket_2(new C0APacketAnimation());
            }
         }

         if (var7) {
            this.critReady = false;
            if (entitySnapshot.getEntityLivingBase().q6 <= 0) {
               critJumpPhase = 0;
            }

            Criticals var17 = (Criticals)((Criticals)Client.getModuleManager().getObjectForClass(Criticals.class)).getModule();
            if (var17.isPacketMode() && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
               PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
            }
         }

         this.attackExecuted = true;
         return true;
      } else {
         return false;
      }
   }

   public boolean matches(float var1, float var2, boolean var3, boolean var4) {
      AntiVelocity var6 = (AntiVelocity)Client.getModuleManager().getObjectForClass(AntiVelocity.class);
      if ((
            Client.packetActionTracker.diggingBlock
               || Client.packetActionTracker.placedBlock
               || AntiVelocity.ticksSinceKnockback < AntiVelocity.kbDelayTicks && var6.modeSetting.getText_2().equalsIgnoreCase("Hypixel")
         )
         && !var4) {
         return false;
      }

      if (!this.isLagBlockEnabled() && !var4 && this.isUsingBlockItem() && this.modeSetting_2.getText_2().equalsIgnoreCase("Vanilla")) {
         return false;
      }

      if (this.attackCooldownMs > 0L) {
         return false;
      }

      this.attackCooldownMs = this.attackCooldownMs + this.computeAttackDelayMs();
      boolean var7 = false;
      boolean var8 = false;
      if (Client.getModuleManager().isClass(Criticals.class) && critCooldownTicks <= 0) {
         boolean var9 = mc.thePlayer.fallDistance > 0.0625F && !mc.thePlayer.onGround || this.critReady;
         boolean var10 = entitySnapshot.getEntityLivingBase().q6 <= 0
            || entitySnapshot.getEntityLivingBase().hurtResistantTime <= 10 && entitySnapshot.getEntityLivingBase().hurtResistantTime >= 7
            || entitySnapshot.getEntityLivingBase().hurtTime > 7;
         var7 = var9;
         var8 = var10 && this.critReady;
      }

      if (var8) {
         Criticals var13 = (Criticals)((Criticals)Client.getModuleManager().getObjectForClass(Criticals.class)).getModule();
         if (var13.isPacketMode() && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically && this.critReady) {
            PacketUtil.processPacket(
               new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.046599998474120774, mc.thePlayer.posZ, false)
            );
         }
      }

      if (Client.getModuleManager().isClass(Criticals.class) && !var7 && critCooldownTicks > 0) {
         return false;
      }

      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
         mc.thePlayer.swingItem();
      }

      mc.thePlayer.zAlt();
      if ((Boolean)this.prediction.getValue()) {
         float[] var14 = this.computeAmountArray_2(entitySnapshot.getEntityLivingBase(), mc.thePlayer);
         var1 = var14[0];
         var2 = var14[1];
      }

      if (RotationUtil.computeMovingObjectPosition(entitySnapshot.getBoundingBox(), var1, var2, ((Number)this.attackRange.getValue()).floatValue()) == null
         && var3) {
         return false;
      }

      boolean var15;
      label112: {
         mc.playerController.syncCurrentPlayItem();
         var15 = true;
         if (this.attackMethod.getText_2().equalsIgnoreCase("1.9+")) {
            try {
               UserConnection var17 = (UserConnection)Via.getManager().getConnectionManager().getConnections().iterator().next();
               if (var17 != null) {
                  CooldownStorage var11 = (CooldownStorage)var17.get(CooldownStorage.class);
                  if (var11 != null) {
                     var15 = var11.getCooldown() >= 1.0;
                  }
               }
               break label112;
            } catch (Exception var12) {
               var15 = true;
            }
         }

         var15 = true;
      }

      if (var15) {
         PacketUtil.processPacket_2(new C02PacketUseEntity(entitySnapshot.getEntityLivingBase(), C02PacketUseEntity$Action.ATTACK));
         if (mc.playerController.getCurrentGameType() != WorldSettings$GameType.SPECTATOR) {
            CombatUtil.processEntity(entitySnapshot.getEntityLivingBase());
         }

         if (!ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            PacketUtil.processPacket_2(new C0APacketAnimation());
         }
      }

      if (var8) {
         this.critReady = false;
         if (entitySnapshot.getEntityLivingBase().q6 <= 0) {
            critJumpPhase = 0;
         }

         Criticals var18 = (Criticals)((Criticals)Client.getModuleManager().getObjectForClass(Criticals.class)).getModule();
         if (var18.isPacketMode() && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
            PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
         }
      }

      this.attackExecuted = true;
      return true;
   }

   public void stopBlocking() {
      PacketUtil.processPacket_2(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
      mc.thePlayer.stopUsingItem();
      this.blockInUse = false;
   }

   public void startLag() {
      if (!this.isLagActive()) {
         this.packetQueueGate = new PacketQueueGate(PacketDirection.ONLY_OUTBOUND, new PacketCondition(this));
         Client.packetLag.processPacketQueueGate(this.packetQueueGate);
      }
   }

   public void stopLag() {
      if (this.packetQueueGate != null) {
         this.packetQueueGate.getIPacketCondition().force();
         this.packetQueueGate = null;
      }
   }

   public void restartLag() {
      this.stopLag();
      this.startLag();
   }

   public boolean isLagActive() {
      return this.packetQueueGate != null && !this.packetQueueGate.getIPacketCondition().isConditionMet();
   }

   public boolean isScaffoldInactive() {
      Scaffold var1 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
      return !var1.isEnabled();
   }

   public boolean isAutoBlocking() {
      return this.isUsingBlockItem() && this.autoBlockActive
         ? !mc.thePlayer.isInWater()
            && !mc.thePlayer.isInLava()
            && (
               this.modeSetting_2.getText_2().equalsIgnoreCase("Hypixel")
                  || this.modeSetting_2.getText_2().equalsIgnoreCase("Watchdog")
                  || this.modeSetting_2.getText_2().equalsIgnoreCase("Blink")
                  || this.modeSetting_2.getText_2().equalsIgnoreCase("Interact")
                  || this.modeSetting_2.getText_2().equalsIgnoreCase("Swap")
                  || this.modeSetting_2.getText_2().equalsIgnoreCase("Legit")
            )
         : false;
   }

   public boolean isBlockingActive() {
      return this.blockState && ItemUtil.isHoldingSword();
   }

   public static EntityLivingBase getEntityLivingBase_2() {
      KillAura var0 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
      return var0.isEnabled() && entitySnapshot != null ? entitySnapshot.getEntityLivingBase() : null;
   }

   public boolean isUsingBlockItem() {
      return (mc.thePlayer.isUsingItem() || this.blockInUse) && ItemUtil.isHoldingSword();
   }

   public String getAutoBlockModeName() {
      return this.modeSetting_2.getText_2();
   }

   public float[] getAmountArrayForEntityLivingBase(EntityLivingBase var1) {
      if (var1 == null) {
         return new float[]{mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
      }

      if (!(Boolean)this.throughWalls.getValue()) {
         AxisAlignedBB var2 = this.getAxisAlignedBBForEntityLivingBase(var1);
         Vec3 var3 = RotationUtil.computeVec3(var2, ((Number)this.swingRange.getValue()).doubleValue());
         if (var3 != null) {
            return RotationUtil.getAmountArrayForVec3(var3);
         }
      }

      if ((Boolean)this.prediction.getValue()) {
         double[] var4 = this.computeValArray(var1, ((Number)this.pticks.getValue()).intValue(), ((Number)this.pscale.getValue()).doubleValue());
         return RotationUtil.getAmountArrayForVec3(new Vec3(var1.posX + var4[0], var1.posY + var4[1] + var1.getEyeHeight() * 0.85, var1.posZ + var4[2]));
      } else {
         return RotationUtil.getAmountArrayForVec3(new Vec3(var1.posX, var1.posY + var1.getEyeHeight() * 0.85, var1.posZ));
      }
   }

   public AxisAlignedBB getAxisAlignedBBForEntityLivingBase(EntityLivingBase var1) {
      double var2 = var1.getCollisionBorderSize();
      AxisAlignedBB var4 = var1.getEntityBoundingBox().p(var2, var2, var2);
      if ((Boolean)this.prediction.getValue()) {
         double[] var5 = this.computeValArray(var1, ((Number)this.pticks.getValue()).intValue(), ((Number)this.pscale.getValue()).doubleValue());
         var4 = var4.offset(var5[0], var5[1], var5[2]);
      }

      return var4;
   }

   public boolean isEntityLivingBase_2(EntityLivingBase var1) {
      return RotationUtil.computeVec3(this.getAxisAlignedBBForEntityLivingBase(var1), this.getMaxRange()) != null;
   }

   public boolean isEntityLivingBase_3(EntityLivingBase var1) {
      if (!mc.theWorld.loadedEntityList.contains(var1)) {
         return false;
      }

      if (var1 == mc.thePlayer || var1 == mc.thePlayer.ridingEntity) {
         return false;
      }

      if (var1 == mc.getRenderViewEntity() || var1 == mc.getRenderViewEntity().ridingEntity) {
         return false;
      }

      if (var1.deathTime > 0) {
         return false;
      }

      if (RotationUtil.getFloatForEntity(var1) > ((Number)this.fov.getValue()).floatValue()) {
         return false;
      }

      if (!(Boolean)this.throughWalls.getValue() && !this.isEntityLivingBase_2(var1)) {
         return false;
      }

      if (var1 instanceof EntityOtherPlayerMP) {
         if (!(Boolean)this.players.getValue()) {
            return false;
         } else {
            return FriendManager.isEntityPlayer((EntityPlayer)var1)
               ? false
               : (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityPlayer_2((EntityPlayer)var1))
                  && (!(Boolean)this.bot.getValue() || !AntiBot.isEntity(var1));
         }
      } else {
         if (var1 instanceof EntityDragon || var1 instanceof EntityWither) {
            return (Boolean)this.bosses.getValue();
         }

         if (!(var1 instanceof EntityMob) && !(var1 instanceof EntitySlime)) {
            if (var1 instanceof EntityAnimal || var1 instanceof EntityBat || var1 instanceof EntitySquid || var1 instanceof EntityVillager) {
               return (Boolean)this.animals.getValue();
            } else {
               return !(var1 instanceof EntityIronGolem)
                  ? false
                  : (Boolean)this.golems.getValue() && (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityLivingBase_2(var1));
            }
         } else {
            return !(var1 instanceof EntitySilverfish)
               ? (Boolean)this.mobs.getValue()
               : (Boolean)this.silverfish.getValue() && (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityLivingBase_2(var1));
         }
      }
   }

   public boolean isAxisAlignedBB(AxisAlignedBB var1) {
      return RotationUtil.getDoubleForAxisAlignedBB(var1) <= ((Number)this.attackRange.getValue()).floatValue();
   }

   public boolean isAxisAlignedBB_2(AxisAlignedBB var1) {
      return RotationUtil.getDoubleForAxisAlignedBB(var1) <= ((Number)this.swingRange.getValue()).doubleValue();
   }

   public boolean isEntityLivingBase_4(EntityLivingBase var1) {
      return RotationUtil.getDoubleForEntity(var1) <= ((Number)this.blockRange.getValue()).doubleValue();
   }

   public boolean isEntityLivingBase_5(EntityLivingBase var1) {
      return RotationUtil.getDoubleForEntity(var1) <= ((Number)this.swingRange.getValue()).doubleValue();
   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      return RotationUtil.getDoubleForEntity(var1) <= ((Number)this.attackRange.getValue()).doubleValue();
   }

   public boolean isEntityLivingBase_6(EntityLivingBase var1) {
      return this.isEntityLivingBase_4(var1) || this.isEntityLivingBase_5(var1) || this.isEntityLivingBase(var1);
   }

   public boolean isEntityLivingBase_7(EntityLivingBase var1) {
      double var2 = Math.max(
         ((Number)this.blockRange.getValue()).doubleValue(),
         Math.max(((Number)this.swingRange.getValue()).doubleValue(), ((Number)this.attackRange.getValue()).doubleValue())
      );
      return RotationUtil.getDoubleForEntity(var1) <= var2;
   }

   public double getMaxRange() {
      return Math.max(
         ((Number)this.blockRange.getValue()).doubleValue(),
         Math.max(((Number)this.swingRange.getValue()).doubleValue(), ((Number)this.attackRange.getValue()).doubleValue())
      );
   }

   public boolean isEntityLivingBase_8(EntityLivingBase var1) {
      return var1 instanceof EntityPlayer && CombatUtil.isEntityPlayer((EntityPlayer)var1);
   }

   public boolean matches(double var1, double var3, double var5) {
      boolean var7 = MathUtil.round(var3 - (int)var3, 1) == 0.5;

      try {
         Block var8 = mc.theWorld.getBlockState(new BlockPos(var1, var3 - (var7 ? 0.0 : 0.1), var5)).getBlock();
         boolean var9 = var7 ? var8.getMaterial() == Material.air : var8 instanceof BlockSlab && !var8.a() || var8.getMaterial() == Material.air;
         return !var9;
      } catch (Exception var10) {
         return true;
      }
   }

   public boolean hasGroundBelow() {
      boolean var3 = false;
      double var4 = mc.thePlayer.posX - mc.thePlayer.lastTickPosX;
      double var6 = mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ;
      double[][] var8 = new double[][]{{-0.351, -0.351}, {-0.351, 0.351}, {0.351, 0.351}, {0.351, -0.351}};

      for (double[] var12 : var8) {
         double var13 = var12[0];
         double var15 = var12[1];
         double var17 = var13 + mc.thePlayer.posX + var4;
         double var19 = -0.45 + mc.thePlayer.posY;
         double var21 = var15 + mc.thePlayer.posZ + var6;
         if (this.matches(var17, var19, var21)) {
            var3 = true;
            break;
         }
      }

      return true;
   }

   public boolean hasCritTarget() {
      return this.getEntityLivingBase() != null && Client.getModuleManager().isClass(Criticals.class) && critJumpTicks < 0;
   }

   public EntityLivingBase getEntityLivingBase() {
      return entitySnapshot != null ? entitySnapshot.getEntityLivingBase() : null;
   }

   public static float[] computeAmountArray(Entity var0, EntityPlayerSP var1) {
      double var2 = var0.posX - var1.posX;
      double var4 = var0.posY + var0.height - (var1.posY + var1.height);
      double var6 = var0.posZ - var1.posZ;
      float var8 = (float)(Math.atan2(var6, var2) * 180.0 / Math.PI) - 90.0F;
      float var9 = (float)(Math.atan2(var4, var1.getDistanceToEntity(var0)) * 180.0 / Math.PI);
      float var10 = var1.rotationYaw + MathHelper.wrapAngleTo180_float(var8 - var1.rotationYaw);
      float var11 = var1.rotationPitch + MathHelper.wrapAngleTo180_float(var9 - var1.rotationPitch);
      return new float[]{var10, -var11};
   }

   public float[] computeAmountArray_2(Entity var1, EntityPlayerSP var2) {
      if (var1 instanceof EntityLivingBase) {
         return this.getAmountArrayForEntityLivingBase((EntityLivingBase)var1);
      }

      double var3 = var1.posX - var2.posX;
      double var5 = var1.posY + var1.height - (var2.posY + var2.height);
      double var7 = var1.posZ - var2.posZ;
      float var9 = (float)(Math.atan2(var7, var3) * 180.0 / Math.PI) - 90.0F;
      float var10 = (float)(Math.atan2(var5, var2.getDistanceToEntity(var1)) * 180.0 / Math.PI);
      float var11 = var2.rotationYaw + MathHelper.wrapAngleTo180_float(var9 - var2.rotationYaw);
      float var12 = var2.rotationPitch + MathHelper.wrapAngleTo180_float(var10 - var2.rotationPitch);
      return new float[]{var11, -var12};
   }

   public void switchToAlternateSlot() {
      int var1 = this.getAlternateSlot();
      PacketUtil.processPacket_2(new C09PacketHeldItemChange(var1));
      this.silentSlotActive = true;
   }

   public void restoreHeldSlot() {
      if (this.silentSlotActive) {
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
         this.silentSlotActive = false;
      }
   }

   public int getAlternateSlot() {
      int var1 = mc.thePlayer.inventory.currentItem;
      return var1 < 8 ? var1 + 1 : var1 - 1;
   }

   public double[] computeValArray(EntityLivingBase var1, int var2, double var3) {
      if ((Boolean)this.prediction.getValue() && this.hashMap.containsKey(var1)) {
         VelocitySampleBuffer var6 = (VelocitySampleBuffer)this.hashMap.get(var1);
         double[] var7 = var6.getValArray();
         double var8 = var1.posY - var1.lastTickPosY;
         if (MathUtil.round(var8, 1) != 0.0 || !var1.onGround) {
            var8 -= 0.08;
            var8 *= 0.98F;
         }

         if (var8 >= 0.5) {
            var8 = 0.0;
         }

         double var10 = var8;
         double var12 = 0.0;
         double var14 = 0.0;
         double var16 = 0.0;
         double var18 = 0.0;
         int var20 = 0;
         if (var20 < var2) {
            double var21 = var7[0] * var20;
            double var23 = var7[1] * var20;
            double var25 = var10;
            AxisAlignedBB var27 = var1.getEntityBoundingBox();
            AxisAlignedBB var28 = new AxisAlignedBB(var27.minX, var27.minY, var27.minZ, var27.maxX, var27.maxY, var27.maxZ).offset(var21, var12, var23);
            List var29 = mc.theWorld.getCollidingBoundingBoxes(var1, var28.addCoord(0.0, var25, 0.0));
            Iterator var30 = var29.iterator();
            if (var30.hasNext()) {
               AxisAlignedBB var31 = (AxisAlignedBB)var30.next();
               var25 = var31.X(var28, var25);
            }

            var12 += var25;
            var14 = var21;
            var16 = var25;
            var18 = var23;
            var25 -= 0.08;
            var25 *= 0.98F;
            var20++;
         }

         return new double[]{var14 * var3, var16 * var3, var18 * var3};
      } else {
         return this.valArray;
      }
   }

   public double getDoubleForEntityLivingBase(EntityLivingBase var1) {
      double var2 = var1.getHealth();
      int var4 = this.modeSetting_3.getText_2().equalsIgnoreCase("Myau") ? 90 : 180;
      if (var1 instanceof EntityPlayer && TargetESP.isEntityPlayer((EntityPlayer)var1) && var1.hurtTime < 6) {
         var2 -= 20.0;
      }

      if (mc.thePlayer.getHealth() / mc.thePlayer.getMaxHealth() <= 0.975) {
         var2 += Math.max(var1.q6, 0);
         if (var1.hurtTime >= 6) {
            var2 += 10.0;
         }

         if (var4 > 0) {
            float var5 = MathHelper.clamp_float(RotationUtil.getYawDeltaTo(var1.posX, var1.posZ, this.vector2f.x), -180.0F, 180.0F);
            float var7 = Math.abs(var5);
            boolean var8 = var1.q6 <= 0
               && NcpCheckManager.INSTANCE
                  .isPositionRotation(new PositionRotation(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, this.vector2f.x + var5, 0.0F), var1);
            if (var8) {
               var2 += 5.0;
            }

            float var6 = var7;
            var6 = (float)MathUtil.roundToMultiple(var6, 20.0);
            if (var6 >= 60.0F) {
               var2 += var6 / 20.0F;
            }
         }
      }

      return var2;
   }

   public double getDoubleForEntityLivingBase_2(EntityLivingBase var1) {
      double var2 = var1.getHealth();
      int var4 = this.modeSetting_3.getText_2().equalsIgnoreCase("Myau") ? 90 : 180;
      if (mc.thePlayer.getHealth() <= 19.5) {
         var2 += Math.max(var1.q6, 0);
         if (var1.hurtTime >= 6) {
            var2 += 10.0;
         }

         if (var4 > 0) {
            float var5 = MathHelper.clamp_float(RotationUtil.getYawDeltaTo(var1.posX, var1.posZ, this.vector2f.x), -180.0F, 180.0F);
            float var7 = Math.abs(var5);
            boolean var8 = var1.q6 <= 0
               && NcpCheckManager.INSTANCE
                  .isPositionRotation(new PositionRotation(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, this.vector2f.x + var5, 0.0F), var1);
            if (var8) {
               var2 += 5.0;
            }

            float var6 = var7;
            var6 = (float)MathUtil.roundToMultiple(var6, 20.0);
            if (var6 >= 60.0F) {
               var2 += var6 / 20.0F;
            }
         }
      }

      return var2;
   }

   public static boolean isHoldingWeapon() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      if (var0 == null) {
         return false;
      }

      if (var0.hasTagCompound()) {
         NBTTagCompound var1 = var0.getTagCompound();
         if (var1.hasKey("ExtraAttributes")) {
            NBTTagCompound var2 = var1.getCompoundTag("ExtraAttributes");
            if (var2.hasKey("UHCid")) {
               long var3 = var2.getLong("UHCid");
               if (var3 == 50006L || var3 == 50009L) {
                  return true;
               }
            }
         }

         if (var1.hasKey("HideFlags") && var0.getItem() instanceof ItemSpade && ((ItemSpade)var0.getItem()).getToolMaterial() == Item$ToolMaterial.EMERALD) {
            return true;
         }
      }

      if (var0.getItem() instanceof ItemEnchantedBook) {
         return false;
      } else {
         return EnchantmentHelper.getEnchantments(var0).containsKey(19) ? true : var0.getItem() instanceof ItemSword;
      }
   }

   public boolean lambda$hasValidTarget$4(Entity var1) {
      return var1 instanceof EntityLivingBase && this.isEntityLivingBase_3((EntityLivingBase)var1) && this.isEntityLivingBase_4((EntityLivingBase)var1);
   }

   public int lambda$onEvent$3(EntityLivingBase var1, EntityLivingBase var2) {
      int var4 = 0;
      String var5 = this.modeSetting.getText_2();
      byte var6 = -1;
      switch (var5.hashCode()) {
         case -2137395588:
            if (!var5.equals("Health")) {
               break;
            }

            var6 = 0;
         case -2087977922:
            if (!var5.equals("Hurt Time")) {
               break;
            }

            var6 = 1;
         case 69805:
            if (!var5.equals("FOV")) {
               break;
            }

            var6 = 2;
         case 1995629771:
            if (!var5.equals("Bounty")) {
               break;
            }

            var6 = 3;
         case 63408307:
            if (!var5.equals("Angle")) {
               break;
            }

            var6 = 4;
         case 63533343:
            if (!var5.equals("Armor")) {
               break;
            }

            var6 = 5;
         case -303087406:
            if (!var5.equals("Health Vamp")) {
               break;
            }

            var6 = 6;
         case 2106516451:
            if (var5.equals("Bounty Vamp")) {
               var6 = 7;
            }
      }

      label78: {
         label100: {
            switch (var6) {
               case 0:
                  var4 = Float.compare(TeamUtils.getFloatForEntityLivingBase(var1), TeamUtils.getFloatForEntityLivingBase(var2));
               case 1:
                  var4 = Integer.compare(var1.hurtResistantTime, var2.hurtResistantTime);
               case 2:
                  var4 = Float.compare(RotationUtil.getFloatForEntity(var1), RotationUtil.getFloatForEntity(var2));
               case 3:
                  var4 = Double.compare(
                     var1.getHealth() + (var1 instanceof EntityPlayer && TargetESP.isEntityPlayer((EntityPlayer)var1) ? -100.0 : 0.0),
                     var2.getHealth() + (var2 instanceof EntityPlayer && TargetESP.isEntityPlayer((EntityPlayer)var2) ? -100.0 : 0.0)
                  );
               case 4:
                  var4 = Double.compare(RotationUtil.getDoubleForEntity(var1), RotationUtil.getDoubleForEntity(var2));
                  if (var4 != 0) {
                     return var4 != 0 ? var4 : Double.compare(RotationUtil.getDoubleForEntity(var1), RotationUtil.getDoubleForEntity(var2));
                  }

                  var4 = Double.compare(
                     MathUtil.round(RotationUtil.getAmountArrayForEntityLivingBase(var1)[0], 15),
                     MathUtil.round(RotationUtil.getAmountArrayForEntityLivingBase(var2)[0], 15)
                  );
               case 5:
                  break;
               case 6:
                  break label100;
               case 7:
                  break label78;
               default:
                  return var4 != 0 ? var4 : Double.compare(RotationUtil.getDoubleForEntity(var1), RotationUtil.getDoubleForEntity(var2));
            }

            var4 = Integer.compare(
               var1 instanceof EntityPlayer ? ((EntityPlayer)var1).inventory.getTotalArmorValue() : (int)var1.getHealth(),
               var2 instanceof EntityPlayer ? ((EntityPlayer)var2).inventory.getTotalArmorValue() : (int)var2.getHealth()
            );
         }

         var4 = Double.compare(this.getDoubleForEntityLivingBase_2(var1), this.getDoubleForEntityLivingBase_2(var2));
      }

      var4 = Double.compare(this.getDoubleForEntityLivingBase(var1), this.getDoubleForEntityLivingBase(var2));
      return var4 != 0 ? var4 : Double.compare(RotationUtil.getDoubleForEntity(var1), RotationUtil.getDoubleForEntity(var2));
   }

   public boolean lambda$onEvent$2(EntityLivingBase var1) {
      return !this.isEntityLivingBase_8(var1);
   }

   public boolean lambda$onEvent$1(EntityLivingBase var1) {
      return !this.isEntityLivingBase(var1);
   }

   public boolean lambda$onEvent$0(EntityLivingBase var1) {
      return !this.isEntityLivingBase_5(var1);
   }
}
