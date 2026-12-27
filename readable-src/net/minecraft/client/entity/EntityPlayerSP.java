package net.minecraft.client.entity;

import client.event.BooleanValueEvent;
import client.event.ChatEvent;
import client.event.EventBus;
import client.event.MotionUpdateEvent;
import client.event.MoveEvent;
import client.event.PlayerMotionEvent;
import client.event.PreLivingUpdateEvent;
import client.event.TickEvent;
import client.minecraft.PlayerEyeHeightHelper;
import client.minecraft.ViaLoadingBase;
import client.module.combat.Bypass;
import client.module.combat.KillAura;
import client.module.movement.NoSlowDown;
import client.module.movement.SprintReset;
import client.module.player.ViaVersionFix;
import client.network.PlayerCommandAction;
import client.network.ServerBoundPlayerCommandPacket;
import client.util.PlayerUtil;
import client.util.ProtocolVersionUtil;
import com.viaversion.viabackwards.protocol.v1_21_2to1_21.Protocol1_21_2To1_21;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_21to1_21_2.packet.ServerboundPackets1_21_2;
import exhibition.Client;
import exhibition.module.impl.other.Timer;
import java.util.concurrent.FutureTask;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecartRiding;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiHopper;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.ThreadQuickExitException;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0BPacketEntityAction$Action;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.potion.Potion;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MovementInput;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.World;

public class EntityPlayerSP extends AbstractClientPlayer {
   public final NetHandlerPlayClient sendQueue;
   public final StatFileWriter statWriter;
   public int T6 = 0;
   public int TV = 0;
   public double Tk;
   public double TH;
   public double To;
   public float T7;
   public float Tg;
   public boolean T0;
   public boolean TS;
   public int Tx;
   public boolean hasValidHealth;
   public String clientBrand;
   public MovementInput movementInput;
   public Minecraft mc;
   public int TM;
   public int sprintingTicksLeft;
   public float renderArmYaw;
   public float renderArmPitch;
   public float prevRenderArmYaw;
   public float prevRenderArmPitch;
   public int TA;
   public float horseJumpPower;
   public float timeInPortal;
   public float prevTimeInPortal;
   public boolean Tq;
   public PlayerInputFlags TI;
   public double Tw;
   public boolean TN;

   public EntityPlayerSP(Minecraft var1, World var2, NetHandlerPlayClient var3, StatFileWriter var4) {
      super(var2, var3.getGameProfile());
      this.sendQueue = var3;
      this.statWriter = var4;
      this.mc = var1;
      this.TI = new PlayerInputFlags(false, false, false, false, false, false, false);
      this.dimension = 0;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      return false;
   }

   public void heal(float var1) {
   }

   public void moveEntity(double var1, double var3, double var5) {
      MoveEvent var7 = (MoveEvent)EventBus.getEventForClass(MoveEvent.class);
      var7.fire(var1, var3, var5);
      super.moveEntity(var7.getVal(), var7.getVal_2(), var7.getVal_3());
   }

   public void mountEntity(Entity var1) {
      super.mountEntity(var1);
      if (var1 instanceof EntityMinecart) {
         this.mc.getSoundHandler().playSound(new MovingSoundMinecartRiding(this, (EntityMinecart)var1));
      }

   }

   public void onUpdate() {
      if (Timer.isTimerFrozen()) {
         this.E();
      } else {
         if (this.worldObj.isBlockLoaded(new BlockPos(this.posX, (double)0.0F, this.posZ))) {
            MotionUpdateEvent var2 = (MotionUpdateEvent)EventBus.getEventForClass(MotionUpdateEvent.class);
            var2.fire(true);
            super.onUpdate();
            if (this.mc.thePlayer != null) {
               PlayerInputFlags var3 = new PlayerInputFlags(this.mc.thePlayer.movementInput.moveForward > 0.0F, this.mc.thePlayer.movementInput.moveForward < 0.0F, this.mc.thePlayer.movementInput.moveStrafe > 0.0F, this.mc.thePlayer.movementInput.moveStrafe < 0.0F, this.mc.thePlayer.movementInput.jump, this.mc.thePlayer.movementInput.sneak, this.mc.gameSettings.keyBindSprint.isKeyDown());
               if (!this.TI.equals(var3) && ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_21_2)) {
                  UserConnection var4 = (UserConnection)Via.getManager().getConnectionManager().getConnections().iterator().next();
                  PacketWrapper var5 = PacketWrapper.create(ServerboundPackets1_21_2.PLAYER_INPUT, var4);
                  var5.write(Types.BYTE, var3.C());
                  var5.sendToServer(Protocol1_21_2To1_21.class);
                  this.TI = var3;
               }
            }

            if (this.isRiding()) {
               PlayerMotionEvent var6 = (PlayerMotionEvent)EventBus.getEventForClass(PlayerMotionEvent.class);
               var6.fire(this.getEntityBoundingBox().minY, this.rotationYaw, this.rotationPitch, this.onGround);
               if (var6.isCancelled()) {
                  var6.fire();
                  return;
               }

               float var8 = var6.getAmount();
               float var9 = var6.getAmount_2();
               this.sendQueue.addToSendQueue(new C03PacketPlayer$C05PacketPlayerLook(var8, var9, var6.isOnGround()));
               this.sendQueue.addToSendQueue(new C0CPacketInput(this.moveStrafing, this.moveForward, this.movementInput.jump, this.movementInput.sneak));
               var6.fire();
            }

            this.onUpdateWalkingPlayer();
            TickEvent var7 = new TickEvent();
            var7.fire();
            var2.fire(false);
         }

      }
   }

   public void onUpdateWalkingPlayer() {
      PlayerEyeHeightHelper.updateEyeHeight();
      PlayerMotionEvent var2 = (PlayerMotionEvent)EventBus.getEventForClass(PlayerMotionEvent.class);
      var2.fire(this.getEntityBoundingBox().minY, this.rotationYaw, this.rotationPitch, this.onGround);
      if (var2.isCancelled()) {
         var2.fire();
      } else {
         if (ProtocolVersionUtil.isAtLeast1_21_2()) {
            boolean var3 = this.isSneaking();
            if (var3 != this.T0) {
               if (ProtocolVersionUtil.isAtLeast1_19()) {
                  this.sendQueue.addToSendQueue(new ServerBoundPlayerCommandPacket(this.mc.thePlayer.getEntityId(), var3 ? PlayerCommandAction.PRESS_SHIFT_KEY : PlayerCommandAction.RELEASE_SHIFT_KEY));
               } else if (var3) {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.START_SNEAKING));
               } else {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.STOP_SNEAKING));
               }

               this.T0 = var3;
            }

            boolean var4 = this.isSprinting();
            if (var4 != this.TS) {
               if (ProtocolVersionUtil.isAtLeast1_19()) {
                  this.sendQueue.addToSendQueue(new ServerBoundPlayerCommandPacket(this.getEntityId(), var4 ? PlayerCommandAction.START_SPRINTING : PlayerCommandAction.STOP_SPRINTING));
               } else if (var4) {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.START_SPRINTING));
               } else {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.STOP_SPRINTING));
               }

               this.TS = var4;
            }
         } else {
            boolean var20 = this.isSprinting();
            if (var20 != this.TS) {
               if (ProtocolVersionUtil.isAtLeast1_19()) {
                  this.sendQueue.addToSendQueue(new ServerBoundPlayerCommandPacket(this.getEntityId(), var20 ? PlayerCommandAction.START_SPRINTING : PlayerCommandAction.STOP_SPRINTING));
               } else if (var20) {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.START_SPRINTING));
               } else {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.STOP_SPRINTING));
               }

               this.TS = var20;
            }

            boolean var22 = this.isSneaking();
            if (var22 != this.T0) {
               if (ProtocolVersionUtil.isAtLeast1_19()) {
                  this.sendQueue.addToSendQueue(new ServerBoundPlayerCommandPacket(this.mc.thePlayer.getEntityId(), var22 ? PlayerCommandAction.PRESS_SHIFT_KEY : PlayerCommandAction.RELEASE_SHIFT_KEY));
               } else if (var22) {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.START_SNEAKING));
               } else {
                  this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.STOP_SNEAKING));
               }

               this.T0 = var22;
            }
         }

         if (this.isCurrentViewEntity()) {
            float var21 = var2.getAmount();
            float var23 = var2.getAmount_2();
            double var5 = this.posX - this.Tk;
            double var7 = var2.getVal() - this.TH;
            double var9 = this.posZ - this.To;
            double var11 = (double)(var21 - this.T7);
            double var13 = (double)(var23 - this.Tg);
            if (ProtocolVersionUtil.isNewerThan1_8()) {
               ++this.Tx;
            }

            double var16 = var5 * var5 + var7 * var7 + var9 * var9;
            boolean var15;
            if (ProtocolVersionUtil.isAtLeast1_18()) {
               var15 = var16 > 4.0E-8 || this.Tx >= 20;
            } else {
               var15 = var16 > 9.0E-4 || this.Tx >= 20;
            }

            boolean var18 = var11 != (double)0.0F || var13 != (double)0.0F;
            boolean var19 = ProtocolVersionUtil.isProtocolAbove47();
            if (this.ridingEntity != null && !var2.isForcePosition()) {
               this.sendQueue.addToSendQueue(new C03PacketPlayer$C06PacketPlayerPosLook(this.motionX, (double)-999.0F, this.motionZ, this.rotationYaw, this.rotationPitch, this.onGround));
               var15 = false;
            } else if (var15 && var18) {
               this.sendQueue.addToSendQueue(new C03PacketPlayer$C06PacketPlayerPosLook(this.posX, var2.getVal(), this.posZ, var21, var23, var2.isOnGround()));
            } else if (var15) {
               this.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(this.posX, var2.getVal(), this.posZ, var2.isOnGround()));
            } else if (var18) {
               this.sendQueue.addToSendQueue(new C03PacketPlayer$C05PacketPlayerLook(var21, var23, var2.isOnGround()));
            } else if (var19) {
               this.sendQueue.addToSendQueue(new C03PacketPlayer(var2.isOnGround()));
            } else {
               this.sendQueue.addToSendQueue(new C03PacketPlayer(var2.isOnGround()));
            }

            if (!ProtocolVersionUtil.isNewerThan1_8()) {
               ++this.Tx;
            }

            this.W();
            if (var2.getC03PacketPlayer() != null) {
               this.sendQueue.addToSendQueue(var2.getC03PacketPlayer());
            }

            if (var15 || var2.isForcePosition() || var2.isForceUpdate()) {
               this.Tk = this.posX;
               this.TH = var2.getVal();
               this.To = this.posZ;
               this.Tx = 0;
            }

            if (var18) {
               this.T7 = var21;
               this.Tg = var23;
            }
         }

         var2.fire();
      }
   }

   public EntityItem dropOneItem(boolean var1) {
      ItemStack var3 = this.inventory.getCurrentItem();
      if (var3 != null) {
         if (this.inventory.mainInventory[this.inventory.currentItem] != null) {
            if (this.inventory.mainInventory[this.inventory.currentItem].stackSize == 0) {
               this.inventory.mainInventory[this.inventory.currentItem] = null;
            }

            ItemStack var10000 = this.inventory.mainInventory[this.inventory.currentItem];
            var10000.stackSize -= var1 ? var3.stackSize : 1;
            if (this.inventory.mainInventory[this.inventory.currentItem].stackSize <= 0) {
               this.inventory.mainInventory[this.inventory.currentItem] = null;
            }
         }

         C07PacketPlayerDigging$Action var4 = var1 ? C07PacketPlayerDigging$Action.DROP_ALL_ITEMS : C07PacketPlayerDigging$Action.DROP_ITEM;
         this.sendQueue.addToSendQueue(new C07PacketPlayerDigging(var4, BlockPos.ORIGIN, EnumFacing.DOWN));
         if (ProtocolVersionUtil.isAtLeast1_16()) {
            this.mc.thePlayer.swingItem();
         }
      }

      return null;
   }

   public void joinEntityItemWithWorld(EntityItem var1) {
   }

   public void sendChatMessage(String var1) {
      ChatEvent var2 = (ChatEvent)EventBus.getEventForClass(ChatEvent.class);
      var2.fire(var1);
      if (!var2.isCancelled()) {
         this.sendQueue.addToSendQueue(new C01PacketChatMessage(var1));
      }
   }

   public void swingItem() {
      super.swingItem();
      this.sendQueue.addToSendQueue(new C0APacketAnimation());
   }

   public void zAlt() {
      super.swingItem();
   }

   public void respawnPlayer() {
      this.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus$EnumState.PERFORM_RESPAWN));
   }

   public void damageEntity(DamageSource var1, float var2) {
      if (!this.isEntityInvulnerable(var1)) {
         this.setHealth(this.getHealth() - var2);
      }

   }

   public void closeScreen() {
      this.sendQueue.addToSendQueue(new C0DPacketCloseWindow(this.openContainer.windowId));
      this.closeScreenAndDropStack();
   }

   public void closeScreenAndDropStack() {
      this.inventory.setItemStack((ItemStack)null);
      super.closeScreen();
      this.mc.displayGuiScreen((GuiScreen)null);
   }

   public void setPlayerSPHealth(float var1) {
      if (this.hasValidHealth) {
         float var3 = this.getHealth() - var1;
         if (var3 <= 0.0F) {
            this.setHealth(var1);
            if (var3 < 0.0F) {
               this.hurtResistantTime = this.maxHurtResistantTime / 2;
            }
         } else {
            if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() >= 757) {
               this.handleStatusUpdate((byte)2);
            }

            this.lastDamage = var3;
            this.setHealth(this.getHealth());
            this.hurtResistantTime = this.maxHurtResistantTime;
            this.damageEntity(DamageSource.generic, var3);
            this.hurtTime = this.maxHurtTime = 10;
         }
      } else {
         this.setHealth(var1);
         this.hasValidHealth = true;
      }

   }

   public void addStat(StatBase var1, int var2) {
      if (var1 != null && var1.isIndependent) {
         super.addStat(var1, var2);
      }

   }

   public int R(Item var1) {
      for(int var3 = 0; var3 < 9; ++var3) {
         ItemStack var4 = this.inventory.getStackInSlot(var3);
         if (var4 != null && var4.getItem() == var1) {
            return var3;
         }
      }

      return -1;
   }

   public void sendPlayerAbilities() {
      this.sendQueue.addToSendQueue(new C13PacketPlayerAbilities(this.capabilities));
   }

   public boolean isUser() {
      return true;
   }

   public void sendHorseJump() {
      this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.RIDING_JUMP, (int)(this.getHorseJumpPower() * 100.0F)));
   }

   public void K() {
      this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, C0BPacketEntityAction$Action.OPEN_INVENTORY));
   }

   public void setClientBrand(String var1) {
      this.clientBrand = var1;
   }

   public String getClientBrand() {
      return this.clientBrand;
   }

   public StatFileWriter getStatFileWriter() {
      return this.statWriter;
   }

   public void addChatComponentMessage(IChatComponent var1) {
      this.mc.ingameGUI.getChatGUI().printChatMessage(var1);
   }

   public boolean pushOutOfBlocks(double var1, double var3, double var5) {
      if (!PlayerEyeHeightHelper.shouldPushOutOfBlocks()) {
         return false;
      } else if (this.noClip) {
         return false;
      } else {
         BlockPos var7 = new BlockPos(var1, var3, var5);
         double var8 = var1 - (double)var7.getX();
         double var10 = var5 - (double)var7.getZ();
         if (!this.isOpenBlockSpace(var7)) {
            byte var12 = -1;
            double var13 = (double)9999.0F;
            if (this.isOpenBlockSpace(var7.west()) && var8 < var13) {
               var13 = var8;
               var12 = 0;
            }

            if (this.isOpenBlockSpace(var7.east()) && (double)1.0F - var8 < var13) {
               var13 = (double)1.0F - var8;
               var12 = 1;
            }

            if (this.isOpenBlockSpace(var7.north()) && var10 < var13) {
               var13 = var10;
               var12 = 4;
            }

            if (this.isOpenBlockSpace(var7.south()) && (double)1.0F - var10 < var13) {
               var13 = (double)1.0F - var10;
               var12 = 5;
            }

            float var15 = 0.1F;
            if (var12 == 0) {
               this.motionX = (double)(-var15);
            }

            if (var12 == 1) {
               this.motionX = (double)var15;
            }

            if (var12 == 4) {
               this.motionZ = (double)(-var15);
            }

            if (var12 == 5) {
               this.motionZ = (double)var15;
            }
         }

         return false;
      }
   }

   public boolean isOpenBlockSpace(BlockPos var1) {
      return !this.worldObj.getBlockState(var1).getBlock().isNormalCube() && !this.worldObj.getBlockState(var1.up()).getBlock().isNormalCube();
   }

   public void setSprinting(boolean var1) {
      super.setSprinting(var1);
      this.sprintingTicksLeft = var1 ? 600 : 0;
   }

   public void setXPStats(float var1, int var2, int var3) {
      this.experience = var1;
      this.experienceTotal = var2;
      this.experienceLevel = var3;
   }

   public void addChatMessage(IChatComponent var1) {
      this.mc.ingameGUI.getChatGUI().printChatMessage(var1);
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return var1 <= 0;
   }

   public BlockPos getPosition() {
      return new BlockPos(this.posX + (double)0.5F, this.posY + (double)0.5F, this.posZ + (double)0.5F);
   }

   public void playSound(String var1, float var2, float var3) {
      this.worldObj.playSound(this.posX, this.posY, this.posZ, var1, var2, var3, false);
   }

   public boolean isServerWorld() {
      return true;
   }

   public boolean isRidingHorse() {
      return this.ridingEntity != null && this.ridingEntity instanceof EntityHorse && ((EntityHorse)this.ridingEntity).isHorseSaddled();
   }

   public float getHorseJumpPower() {
      return this.horseJumpPower;
   }

   public void openEditSign(TileEntitySign var1) {
      this.mc.displayGuiScreen(new GuiEditSign(var1));
   }

   public void openEditCommandBlock(CommandBlockLogic var1) {
      this.mc.displayGuiScreen(new GuiCommandBlock(var1));
   }

   public void displayGUIBook(ItemStack var1) {
      Item var2 = var1.getItem();
      if (var2 == Items.writable_book) {
         this.mc.displayGuiScreen(new GuiScreenBook(this, var1, true));
      }

   }

   public void displayGUIChest(IInventory var1) {
      String var3 = var1 instanceof IInteractionObject ? ((IInteractionObject)var1).getGuiID() : "minecraft:container";
      if ("minecraft:chest".equals(var3)) {
         this.mc.displayGuiScreen(new GuiChest(this.inventory, var1));
      }

      if ("minecraft:hopper".equals(var3)) {
         this.mc.displayGuiScreen(new GuiHopper(this.inventory, var1));
      }

      if ("minecraft:furnace".equals(var3)) {
         this.mc.displayGuiScreen(new GuiFurnace(this.inventory, var1));
      }

      if ("minecraft:brewing_stand".equals(var3)) {
         this.mc.displayGuiScreen(new GuiBrewingStand(this.inventory, var1));
      }

      if ("minecraft:beacon".equals(var3)) {
         this.mc.displayGuiScreen(new GuiBeacon(this.inventory, var1));
      }

      if (!"minecraft:dispenser".equals(var3) && !"minecraft:dropper".equals(var3)) {
         this.mc.displayGuiScreen(new GuiChest(this.inventory, var1));
      }

      this.mc.displayGuiScreen(new GuiDispenser(this.inventory, var1));
   }

   public void displayGUIHorse(EntityHorse var1, IInventory var2) {
      this.mc.displayGuiScreen(new GuiScreenHorseInventory(this.inventory, var2, var1));
   }

   public void displayGui(IInteractionObject var1) {
      String var3 = var1.getGuiID();
      if ("minecraft:crafting_table".equals(var3)) {
         this.mc.displayGuiScreen(new GuiCrafting(this.inventory, this.worldObj));
      } else if ("minecraft:enchanting_table".equals(var3)) {
         this.mc.displayGuiScreen(new GuiEnchantment(this.inventory, this.worldObj, var1));
      } else if ("minecraft:anvil".equals(var3)) {
         this.mc.displayGuiScreen(new GuiRepair(this.inventory, this.worldObj));
      }

   }

   public void displayVillagerTradeGui(IMerchant var1) {
      this.mc.displayGuiScreen(new GuiMerchant(this.inventory, var1, this.worldObj));
   }

   public void onCriticalHit(Entity var1) {
      this.mc.effectRenderer.o(var1, EnumParticleTypes.CRIT);
   }

   public void onEnchantmentCritical(Entity var1) {
      this.mc.effectRenderer.o(var1, EnumParticleTypes.CRIT_MAGIC);
   }

   public boolean isSneaking() {
      boolean var1 = this.movementInput != null ? this.movementInput.sneak : false;
      return var1 && !this.sleeping;
   }

   public void updateEntityActionState() {
      super.updateEntityActionState();
      if (this.isCurrentViewEntity()) {
         this.moveStrafing = this.movementInput.moveStrafe;
         this.moveForward = this.movementInput.moveForward;
         this.isJumping = this.movementInput.jump;
         this.prevRenderArmYaw = this.renderArmYaw;
         this.prevRenderArmPitch = this.renderArmPitch;
         this.renderArmPitch = (float)((double)this.renderArmPitch + (double)(this.rotationPitch - this.renderArmPitch) * (double)0.5F);
         this.renderArmYaw = (float)((double)this.renderArmYaw + (double)(this.rotationYaw - this.renderArmYaw) * (double)0.5F);
      }

   }

   public boolean isCurrentViewEntity() {
      return this.mc.getRenderViewEntity() == this;
   }

   public boolean ma() {
      NoSlowDown var1 = (NoSlowDown)((NoSlowDown)Client.getModuleManager().getObjectForClass(NoSlowDown.class)).getModule();
      KillAura var2 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
      if (var1.isEnabled() && KillAura.getEntityLivingBase_2() != null && var2.canAutoBlock() && (Boolean)var2.blockslow.getValue()) {
         return false;
      } else {
         return var1.isEnabled() && var1.isSlowdownActive() ? false : this.isUsingItem();
      }
   }

   public void onLivingUpdate() {
      PlayerEyeHeightHelper.updatePlayerHeight();
      boolean var2 = this.movementInput.moveForward > 0.05F;
      boolean var3 = this.movementInput.jump;
      BooleanValueEvent var4 = (BooleanValueEvent)EventBus.getEventForClass(BooleanValueEvent.class);
      var4.fire(true);
      if (this.sprintingTicksLeft > 0) {
         --this.sprintingTicksLeft;
         if (this.sprintingTicksLeft == 0) {
            this.setSprinting(false);
         }
      }

      if (this.TM > 0) {
         --this.TM;
      }

      this.prevTimeInPortal = this.timeInPortal;
      if (this.inPortal) {
         if (this.mc.currentScreen != null && !this.mc.currentScreen.doesGuiPauseGame()) {
            this.mc.displayGuiScreen((GuiScreen)null);
         }

         if (this.timeInPortal == 0.0F) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("portal.trigger"), this.rand.nextFloat() * 0.4F + 0.8F));
         }

         this.timeInPortal += 0.0125F;
         if (this.timeInPortal >= 1.0F) {
            this.timeInPortal = 1.0F;
         }

         this.inPortal = false;
      } else if (this.isPotionActive(Potion.confusion) && this.getActivePotionEffect(Potion.confusion).getDuration() > 60) {
         this.timeInPortal += 0.006666667F;
         if (this.timeInPortal > 1.0F) {
            this.timeInPortal = 1.0F;
         }
      } else {
         if (this.timeInPortal > 0.0F) {
            this.timeInPortal -= 0.05F;
         }

         if (this.timeInPortal < 0.0F) {
            this.timeInPortal = 0.0F;
         }
      }

      if (this.timeUntilPortal > 0) {
         --this.timeUntilPortal;
      }

      boolean var5 = this.movementInput.jump;
      boolean var6 = this.movementInput.sneak;
      float var7 = 0.8F;
      boolean var8 = this.movementInput.moveForward >= var7;
      this.movementInput.updatePlayerMoveState();
      boolean var9 = this.getHeldItem() != null && this.isUsingItem() && !this.isRiding();
      if (this.ma() && !this.isRiding()) {
         MovementInput var10000 = this.movementInput;
         var10000.moveStrafe *= 0.2F;
         var10000 = this.movementInput;
         var10000.moveForward *= 0.2F;
         this.TM = 0;
      }

      PreLivingUpdateEvent var10 = (PreLivingUpdateEvent)EventBus.getEventForClass(PreLivingUpdateEvent.class);
      if (!var10.isCancelled()) {
         this.pushOutOfBlocks(this.posX - (double)this.width * 0.35, this.getEntityBoundingBox().minY + (double)0.5F, this.posZ + (double)this.width * 0.35);
         this.pushOutOfBlocks(this.posX - (double)this.width * 0.35, this.getEntityBoundingBox().minY + (double)0.5F, this.posZ - (double)this.width * 0.35);
         this.pushOutOfBlocks(this.posX + (double)this.width * 0.35, this.getEntityBoundingBox().minY + (double)0.5F, this.posZ - (double)this.width * 0.35);
         this.pushOutOfBlocks(this.posX + (double)this.width * 0.35, this.getEntityBoundingBox().minY + (double)0.5F, this.posZ + (double)this.width * 0.35);
      }

      float var11 = 0.8F;
      boolean var12 = (float)this.getFoodStats().getFoodLevel() > 6.0F || this.capabilities.allowFlying;
      boolean var13 = this.movementInput.moveForward >= var11;
      boolean var14 = var12 && var13 && !this.isCollidedHorizontally && !this.isSneaking() && !this.isPotionActive(Potion.confusion);
      boolean var15 = this.isSprinting() || this.mc.gameSettings.keyBindSprint.isKeyDown();
      if (!var15 && !var2 && var14 && !this.isSprinting() && this.onGround && !this.movementInput.jump && !var9) {
         if (this.TM <= 0 && !this.mc.gameSettings.keyBindSprint.isKeyDown()) {
            this.TM = 7;
         } else {
            var15 = true;
         }
      }

      if (var14 && !var9 && var15) {
         if (!ProtocolVersionUtil.isAtLeast1_14() || !this.Tq) {
            this.setSprinting(true);
         }
      } else {
         this.setSprinting(false);
      }

      if (ProtocolVersionUtil.isAtLeast1_13() && this.isSprinting()) {
         boolean var16 = this.movementInput.moveForward <= 1.0E-5F;
         boolean var17 = var16 || this.isCollidedHorizontally && !ViaVersionFix.isCollisionAligned() || this.inWater && !ViaVersionFix.isSwimming();
         if (PlayerUtil.isSprintingInWater() && ViaVersionFix.isSwimming()) {
            if (!this.onGround && !this.movementInput.sneak && var16 || !this.inWater) {
               this.setSprinting(false);
            }
         } else if (var17 || Client.getModuleManager().isClass(SprintReset.class) && SprintReset.shouldResetSprint) {
            this.setSprinting(false);
            SprintReset.shouldResetSprint = false;
         }
      }

      if (this.capabilities.allowFlying) {
         if (this.mc.playerController.isSpectatorMode()) {
            if (!this.capabilities.isFlying) {
               this.capabilities.isFlying = true;
               this.sendPlayerAbilities();
            }
         } else if (!var3 && this.movementInput.jump) {
            if (this.flyToggleTimer == 0) {
               this.flyToggleTimer = 7;
            } else {
               this.capabilities.isFlying = !this.capabilities.isFlying;
               this.sendPlayerAbilities();
               this.flyToggleTimer = 0;
            }
         }
      }

      if (this.isInWater() && this.movementInput.sneak && ProtocolVersionUtil.isAtLeast1_13()) {
         PlayerEyeHeightHelper.applyWaterSneakGravity();
      }

      if (ProtocolVersionUtil.isAtLeast1_14()) {
         this.jumpMovementFactor = 0.02F;
         if (this.isSprinting()) {
            this.jumpMovementFactor = (float)((double)this.jumpMovementFactor + 0.005999999865889549);
         }
      }

      if (this.capabilities.isFlying && this.isCurrentViewEntity()) {
         if (this.movementInput.sneak) {
            this.motionY -= (double)(this.capabilities.getFlySpeed() * 3.0F);
         }

         if (this.movementInput.jump) {
            this.motionY += (double)(this.capabilities.getFlySpeed() * 3.0F);
         }
      }

      if (this.isRidingHorse()) {
         if (this.TA < 0) {
            ++this.TA;
            if (this.TA == 0) {
               this.horseJumpPower = 0.0F;
            }
         }

         if (var3 && !this.movementInput.jump) {
            this.TA = -10;
            this.sendHorseJump();
         } else if (!var3 && this.movementInput.jump) {
            this.TA = 0;
            this.horseJumpPower = 0.0F;
         } else if (var3) {
            ++this.TA;
            if (this.TA < 10) {
               this.horseJumpPower = (float)this.TA * 0.1F;
            } else {
               this.horseJumpPower = 0.8F + 2.0F / (float)(this.TA - 9) * 0.1F;
            }
         }
      } else {
         this.horseJumpPower = 0.0F;
      }

      boolean var18 = !this.capabilities.isFlying && (!PlayerUtil.isSprintingInWater() || !ViaVersionFix.isSwimming()) && ViaVersionFix.hasClearance15() && (this.movementInput.sneak || !this.sleeping) && !ViaVersionFix.hasClearance18();
      ViaVersionFix.setCrouching(var18);
      super.onLivingUpdate();
      if (this.onGround && this.capabilities.isFlying && !this.mc.playerController.isSpectatorMode()) {
         this.capabilities.isFlying = false;
         this.sendPlayerAbilities();
      }

      var4.fire(false);
   }

   public void W_void() {
      if (((Bypass)Client.getModuleManager().getObjectForClass(Bypass.class)).getModule() != null) {
         Bypass var2 = (Bypass)((Bypass)Client.getModuleManager().getObjectForClass(Bypass.class)).getModule();
         if (var2.isGrimPostActive()) {
            this.mc.wp = true;

            while(!this.mc.scheduledTasks.isEmpty() && Bypass.shouldProcessScheduledTasks()) {
               try {
                  Util.runTask((FutureTask)this.mc.scheduledTasks.poll(), Minecraft.logger);
               } catch (ThreadQuickExitException var4) {
               }
            }
         }

      }
   }

   public Slot l(int var1) {
      return this.inventoryContainer.getSlot(var1);
   }

   public void E() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYawHead = this.rotationYawHead;
      this.prevRenderYawOffset = this.renderYawOffset;
      this.prevCameraYaw = this.cameraYaw;
      this.qz = this.qk;
      this.prevDistanceWalkedModified = this.distanceWalkedModified;
      this.q9 = this.limbSwingAmount;
      this.prevSwingProgress = this.swingProgress;
      this.prevChasingPosX = this.chasingPosX;
      this.prevChasingPosY = this.chasingPosY;
      this.prevChasingPosZ = this.chasingPosZ;
      this.prevTimeInPortal = this.timeInPortal;
   }

   public boolean mn() {
      float var1 = 0.8F;
      boolean var2 = (float)this.getFoodStats().getFoodLevel() > 6.0F || this.capabilities.allowFlying;
      boolean var3 = this.movementInput.moveForward >= var1;
      boolean var4 = var2 && var3 && !this.isCollidedHorizontally && !this.isSneaking() && !this.isPotionActive(Potion.confusion);
      boolean var5 = this.isSprinting() || this.mc.gameSettings.keyBindSprint.isKeyDown();
      boolean var6 = this.getHeldItem() != null && this.isUsingItem() && !this.isRiding();
      boolean var7 = !var5 && this.movementInput.moveForward <= 0.05F && var4 && !this.isSprinting() && this.onGround && !this.movementInput.jump && !var6 && (this.TM > 0 || this.mc.gameSettings.keyBindSprint.isKeyDown());
      boolean var8 = var4 && !var6 && var5;
      return var7 || var8;
   }

   @Generated
   public boolean mw() {
      return this.TN;
   }

   @Generated
   public void p(boolean var1) {
      this.TN = var1;
   }
}
