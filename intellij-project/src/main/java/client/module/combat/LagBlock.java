package client.module.combat;

import client.event.BlockAnimationEvent;
import client.event.BlockPlaceEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.ItemUseEvent;
import client.event.MouseButtonEvent;
import client.event.PacketEvent;
import client.event.PostTickEvent;
import client.management.FriendManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketCondition;
import client.network.PacketDirection;
import client.network.PacketQueueGate;
import client.util.ItemUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.TeamUtils;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

public class LagBlock extends Module {
   public final Setting range = new Setting("RANGE", (double)4.0F, "Target range (blocks).", 0.1, (double)2.0F, (double)6.0F);
   public final Setting maxHurtTime = new Setting("MAX-HURT-TIME", 200, "Damaged mode: block when hurtTime matches (ms).", (double)10.0F, (double)50.0F, (double)500.0F);
   public final Setting maxHold = new Setting("MAX-HOLD", 150, "Max time to hold block before lag window (ms).", (double)10.0F, (double)50.0F, (double)500.0F);
   public final Setting requireLmb = new Setting("REQUIRE-LMB", true, "Require left mouse (or aura) while blocking.");
   public final Setting requireRmb = new Setting("REQUIRE-RMB", false, "Require right mouse held.");
   public final Setting damaged = new Setting("DAMAGED", false, "Only block around hurtTime window.");
   public final Setting ignoreFriends = new Setting("IGNORE-FRIENDS", true, "Do not target friends.");
   public final Setting lagChance = new Setting("LAG-CHANCE", 100, "Chance to start outbound lag after hold (%).", (double)5.0F, (double)0.0F, (double)100.0F);
   public final Setting lagMax = new Setting("LAG-MAX", 200, "Max outbound lag duration (ms).", (double)10.0F, (double)50.0F, (double)500.0F);
   public final Setting noDelayAtk = new Setting("NO-DELAY-ATK", true, "Release lag on attack packet.");
   public final Setting blockAgain = new Setting("BLOCK-AGAIN", true, "Start blocking again right after lag ends.");
   public final Setting blockAnim = new Setting("BLOCK-ANIM", true, "Force blocking pose while active.");
   public boolean blocking;
   public boolean restartBlock;
   public int blockStartTick = -1;
   public EntityLivingBase entityLivingBase;
   public int lastHurtTime;
   public boolean lagActive;
   public int lagStartTick = -1;
   public PacketQueueGate packetQueueGate;
   public int tickCounter;

   public LagBlock(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.range, this.maxHurtTime, this.maxHold, this.lagChance, this.lagMax, this.noDelayAtk, this.blockAgain, this.blockAnim, this.requireLmb, this.requireRmb, this.damaged, this.ignoreFriends});
   }

   public Category getCategory() {
      return Category.category;
   }

   public void onEnable() {
      this.tickCounter = 0;
      this.resetState(false);
   }

   public void onDisable() {
      this.resetState(true);
   }

   public static int toTicks(double var0) {
      return var0 <= (double)0.0F ? 0 : (int)Math.ceil(var0 / (double)50.0F);
   }

   @EventSubscribe(
      x = {BlockPlaceEvent.class, PacketEvent.class, MouseButtonEvent.class, ItemUseEvent.class, BlockAnimationEvent.class, PostTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof MouseButtonEvent) {
            MouseButtonEvent var16 = (MouseButtonEvent)var1.getEvent();
            if (ItemUtil.isHoldingSword() && !this.isPacketActionBusy()) {
               if (var16.getButton() == 1 && this.hasBlockTarget()) {
                  var16.setCancelled(true);
               }

            }
         } else if (!(var1 instanceof BlockPlaceEvent) && !(var1 instanceof ItemUseEvent)) {
            if (var1 instanceof BlockAnimationEvent) {
               BlockAnimationEvent var15 = (BlockAnimationEvent)var1.getEvent();
               if (var15.isActive()) {
                  if (mc.currentScreen != null && (this.blocking || this.lagActive)) {
                     this.resetState(true);
                  }

               }
            } else if (var1 instanceof PacketEvent) {
               PacketEvent var14 = (PacketEvent)var1.getEvent();
               if (var14.isOutbound()) {
                  if (this.isPacketActionBusy()) {
                     this.stopLag();
                  } else if (this.lagActive && (Boolean)this.noDelayAtk.getValue()) {
                     Packet var17 = var14.getPacket();
                     if (var17 instanceof C02PacketUseEntity) {
                        C02PacketUseEntity var18 = (C02PacketUseEntity)var17;
                        if (var18.getAction() == C02PacketUseEntity$Action.ATTACK) {
                           this.stopLag();
                           if ((Boolean)this.blockAgain.getValue() && ItemUtil.isHoldingSword()) {
                              this.startBlocking(this.tickCounter);
                           }
                        }
                     }

                  }
               }
            } else {
               if (var1 instanceof PostTickEvent) {
                  this.clearKillAuraBlockMode();
                  if (mc.thePlayer.isDead || mc.currentScreen != null || this.isPacketActionBusy()) {
                     this.resetState(true);
                     return;
                  }

                  int var2 = mc.thePlayer.hurtTime;
                  boolean var3 = var2 > this.lastHurtTime;
                  this.lastHurtTime = var2;
                  if (!ItemUtil.isHoldingSword()) {
                     this.resetState(false);
                     return;
                  }

                  ++this.tickCounter;
                  int var4 = this.tickCounter;
                  this.entityLivingBase = this.computeEntityPlayer(((Number)this.range.getValue()).doubleValue() * ((Number)this.range.getValue()).doubleValue(), (Boolean)this.ignoreFriends.getValue());
                  KillAura var5 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
                  boolean var6 = var5 != null && var5.isEnabled() && var5.getEntityLivingBase() != null;
                  boolean var7 = Mouse.isButtonDown(1);
                  boolean var8 = Mouse.isButtonDown(0) || var6;
                  if (!var7) {
                     this.resetState(true);
                     return;
                  }

                  if (!var8) {
                     if (this.entityLivingBase != null) {
                        if (this.lagActive) {
                           this.stopLag();
                        }

                        if (!this.blocking) {
                           this.startBlocking(var4);
                           this.restartBlock = true;
                        }

                        return;
                     }

                     if (this.blocking || this.lagActive || this.restartBlock) {
                        this.resetState(false);
                     }

                     return;
                  }

                  if (this.restartBlock) {
                     this.stopBlocking(true);
                     this.restartBlock = false;
                  }

                  boolean var9 = this.entityLivingBase != null;
                  boolean var10 = var9 && this.matches(var8, var7);
                  if (this.lagActive) {
                     int var11 = toTicks(((Number)this.lagMax.getValue()).doubleValue());
                     boolean var12 = var11 > 0 && this.lagStartTick >= 0 && var4 - this.lagStartTick >= var11;
                     if (var12 || !var10) {
                        this.stopLag();
                        if (var12 && (Boolean)this.blockAgain.getValue() && var10) {
                           this.startBlocking(var4);
                        }
                     }
                  }

                  if (!var10) {
                     if (this.lagActive) {
                        this.stopLag();
                     }

                     this.stopBlocking(true);
                     return;
                  }

                  if (!this.blocking && !this.lagActive) {
                     boolean var19 = !(Boolean)this.damaged.getValue() || this.isWithinHurtWindow();
                     if (var19) {
                        this.startBlocking(var4);
                     }
                  }

                  if (this.blocking) {
                     int var20 = toTicks(((Number)this.maxHold.getValue()).doubleValue());
                     boolean var21 = var20 > 0 && this.blockStartTick >= 0 && var4 - this.blockStartTick >= var20;
                     boolean var13 = var21;
                     if ((Boolean)this.damaged.getValue() && var3) {
                        var13 = true;
                     }

                     if (var13) {
                        if (this.rollLagChance()) {
                           this.startLag(var4);
                        }

                        this.stopBlocking(true);
                     }
                  }
               }

            }
         } else {
            if (this.shouldCancelItemUse()) {
               var1.setCancelled(true);
            }

         }
      }
   }

   public boolean isPacketActionBusy() {
      return Client.packetActionTracker != null && (Client.packetActionTracker.diggingBlock || Client.packetActionTracker.placedBlock);
   }

   public void clearKillAuraBlockMode() {
      KillAura var1 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
      if (!var1.modeSetting_2.getText_2().equalsIgnoreCase("None")) {
         var1.modeSetting_2.setValue("None");
      }

   }

   public boolean matches(boolean var1, boolean var2) {
      if ((Boolean)this.requireLmb.getValue() && !var1) {
         return false;
      } else {
         return !(Boolean)this.requireRmb.getValue() || var2;
      }
   }

   public boolean isWithinHurtWindow() {
      int var1 = mc.thePlayer.hurtTime;
      int var2 = (int)Math.round(((Number)this.maxHurtTime.getValue()).doubleValue() / (double)50.0F);
      var2 = Math.max(1, Math.min(10, var2));
      return var1 == var2;
   }

   public boolean shouldCancelItemUse() {
      return this.isEnabled() && this.lagActive && this.entityLivingBase != null && mc.thePlayer != null && mc.theWorld != null && ItemUtil.isHoldingSword() && mc.currentScreen == null;
   }

   public boolean hasBlockTarget() {
      if (this.entityLivingBase != null) {
         return true;
      } else if (mc.thePlayer != null && mc.theWorld != null) {
         return this.computeEntityPlayer(((Number)this.range.getValue()).doubleValue() * ((Number)this.range.getValue()).doubleValue(), (Boolean)this.ignoreFriends.getValue()) != null;
      } else {
         return false;
      }
   }

   public void startBlocking(int var1) {
      if (ItemUtil.isHoldingSword()) {
         int var2 = mc.gameSettings.keyBindUseItem.getKeyCode();
         KeyBinding.setKeyBindState(var2, true);
         KeyBinding.onTick(var2);
         this.blocking = true;
         this.blockStartTick = var1;
      }
   }

   public void stopBlocking(boolean var1) {
      if (this.blocking || var1) {
         int var2 = mc.gameSettings.keyBindUseItem.getKeyCode();
         KeyBinding.setKeyBindState(var2, false);
         this.blocking = false;
         this.blockStartTick = -1;
      }
   }

   public boolean rollLagChance() {
      double var1 = ((Number)this.lagChance.getValue()).doubleValue();
      if (var1 <= (double)0.0F) {
         return false;
      } else if (var1 >= (double)100.0F) {
         return true;
      } else {
         return Math.random() * (double)100.0F < var1;
      }
   }

   public void startLag(int var1) {
      if (!this.lagActive) {
         int var2 = this.blockStartTick >= 0 ? this.blockStartTick : var1;
         int var3 = toTicks(((Number)this.lagMax.getValue()).doubleValue());
         if (var3 <= 0 || var1 - var2 < var3) {
            this.packetQueueGate = new PacketQueueGate(PacketDirection.ONLY_OUTBOUND, new PacketCondition(this));
            Client.packetLag.processPacketQueueGate(this.packetQueueGate);
            this.lagActive = true;
            this.lagStartTick = var2;
         }
      }
   }

   public void stopLag() {
      if (this.lagActive) {
         if (this.packetQueueGate != null) {
            this.packetQueueGate.getIPacketCondition().force();
            this.packetQueueGate = null;
         }

         this.lagActive = false;
         this.lagStartTick = -1;
      }
   }

   public boolean isBlockingActive() {
      return this.isEnabled() && (this.blocking || this.lagActive);
   }

   public boolean shouldShowBlockAnimation() {
      return (Boolean)this.blockAnim.getValue() && ItemUtil.isHoldingSword() && (this.blocking || this.lagActive);
   }

   public void resetState(boolean var1) {
      boolean var2 = this.blocking || this.lagActive;
      EntityLivingBase var3 = this.entityLivingBase;
      this.stopLag();
      this.stopBlocking(var1);
      this.restartBlock = false;
      if ((Boolean)this.blockAnim.getValue() && var2 && mc.thePlayer != null) {
         mc.thePlayer.clearItemInUse();
      }

      if (var1 && var3 != null && Mouse.isButtonDown(1) && mc.currentScreen == null) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
      }

      this.entityLivingBase = null;
      this.lastHurtTime = 0;
   }

   public EntityPlayer computeEntityPlayer(double var1, boolean var3) {
      EntityPlayer var4 = this.computeEntityPlayer_3(var1, var3);
      return var4 != null ? var4 : this.computeEntityPlayer_2(var1, var3);
   }

   public EntityPlayer computeEntityPlayer_2(double var1, boolean var3) {
      EntityPlayer var5 = null;
      double var6 = Double.MAX_VALUE;

      for(EntityPlayer var9 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.playerEntities)) {
         if (var9 != mc.thePlayer && !var9.isDead) {
            if (var9.deathTime != 0) {
            }

            if (!AntiBot.isEntity(var9)) {
               if (FriendManager.isEntityPlayer(var9)) {
               }

               if (var3 && TeamUtils.isEntityPlayer_2(var9)) {
               }

               if (this.getDoubleForEntity(var9) > var1) {
               }

               double var10 = this.getDoubleForEntity(var9);
               if (var10 <= var6) {
                  var5 = var9;
               }
               break;
            }
         }
      }

      return var5;
   }

   public double getDoubleForEntity(Entity var1) {
      if (var1 != null && mc.thePlayer != null) {
         Vec3 var2 = mc.thePlayer.getPositionEyes(1.0F);
         float var3 = var1.getCollisionBorderSize();
         AxisAlignedBB var4 = var1.getEntityBoundingBox().p((double)var3, (double)var3, (double)var3);
         Vec3 var5 = this.computeVec3(var4, var2);
         double var6 = var2.xCoord - var5.xCoord;
         double var8 = var2.yCoord - var5.yCoord;
         double var10 = var2.zCoord - var5.zCoord;
         return var6 * var6 + var8 * var8 + var10 * var10;
      } else {
         return Double.MAX_VALUE;
      }
   }

   public Vec3 computeVec3(AxisAlignedBB var1, Vec3 var2) {
      double var3 = Math.max(var1.minX, Math.min(var1.maxX, var2.xCoord));
      double var5 = Math.max(var1.minY, Math.min(var1.maxY, var2.yCoord));
      double var7 = Math.max(var1.minZ, Math.min(var1.maxZ, var2.zCoord));
      return new Vec3(var3, var5, var7);
   }

   public EntityPlayer computeEntityPlayer_3(double var1, boolean var3) {
      if (mc != null && mc.objectMouseOver != null) {
         if (!(mc.objectMouseOver.entityHit instanceof EntityPlayer)) {
            return null;
         } else {
            EntityPlayer var4 = (EntityPlayer)mc.objectMouseOver.entityHit;
            if (var4 != mc.thePlayer && !var4.isDead && var4.deathTime == 0) {
               if (!AntiBot.isEntity(var4) && !FriendManager.isEntityPlayer(var4)) {
                  if (var3 && TeamUtils.isEntityPlayer_2(var4)) {
                     return null;
                  } else {
                     return this.getDoubleForEntity(var4) > var1 ? null : var4;
                  }
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }
}
