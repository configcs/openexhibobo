package net.minecraft.client.multiplayer;

import client.event.AttackEvent;
import client.event.BlockDamageEvent;
import client.event.EventBus;
import client.event.ItemUseEvent;
import client.event.SlotClickEvent;
import client.minecraft.ServerStateCache;
import client.module.combat.KillAura;
import client.module.misc.AntiDesync;
import client.util.ProtocolVersionUtil;
import exhibition.Client;
import exhibition.module.impl.render.Freecam;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings$GameType;
import org.apache.commons.lang3.mutable.MutableObject;

public class PlayerControllerMP {
   public final Minecraft mc;
   public final NetHandlerPlayClient netClientHandler;
   public BlockPos currentBlock = new BlockPos(-1, -1, -1);
   public ItemStack currentItemHittingBlock;
   public float curBlockDamageMP;
   public float b;
   public int blockHitDelay;
   public boolean isHittingBlock;
   public WorldSettings$GameType currentGameType;
   public int currentPlayerItem;

   public PlayerControllerMP(Minecraft var1, NetHandlerPlayClient var2) {
      this.currentGameType = WorldSettings$GameType.SURVIVAL;
      this.mc = var1;
      this.netClientHandler = var2;
   }

   public static void clickBlockCreative(Minecraft var0, PlayerControllerMP var1, BlockPos var2, EnumFacing var3) {
      if (!var0.theWorld.extinguishFire(var0.thePlayer, var2, var3)) {
         var1.onPlayerDestroyBlock(var2, var3);
      }

   }

   public void sendSequencedPacket(client.network.PacketFactory var1) {
      if (ProtocolVersionUtil.isOlderThan1_19()) {
         Packet var7 = var1.computePacket(-999);
         this.netClientHandler.addToSendQueue(var7);
      } else {
         try (ServerStateCache var2 = this.mc.theWorld.Y().getServerStateCache()) {
            int var3 = var2.getSequence();
            Packet var4 = var1.computePacket(var3);
            this.netClientHandler.addToSendQueue(var4);
         }

      }
   }

   public void setPlayerCapabilities(EntityPlayer var1) {
      this.currentGameType.configurePlayerCapabilities(var1.capabilities);
   }

   public boolean isSpectator() {
      return this.currentGameType == WorldSettings$GameType.SPECTATOR;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.currentGameType = var1;
      this.currentGameType.configurePlayerCapabilities(this.mc.thePlayer.capabilities);
   }

   public void flipPlayer(EntityPlayer var1) {
      var1.rotationYaw = -180.0F;
   }

   public boolean shouldDrawHUD() {
      return this.currentGameType.R();
   }

   public boolean onPlayerDestroyBlock(BlockPos var1, EnumFacing var2) {
      if (this.currentGameType.q()) {
         if (this.currentGameType == WorldSettings$GameType.SPECTATOR) {
            return false;
         }

         if (!this.mc.thePlayer.isAllowEdit()) {
            Block var3 = this.mc.theWorld.getBlockState(var1).getBlock();
            ItemStack var4 = this.mc.thePlayer.getCurrentEquippedItem();
            if (var4 == null) {
               return false;
            }

            if (!var4.canDestroy(var3)) {
               return false;
            }
         }
      }

      if (this.currentGameType.isCreative() && this.mc.thePlayer.getHeldItem() != null && this.mc.thePlayer.getHeldItem().getItem() instanceof ItemSword) {
         return false;
      } else {
         WorldClient var8 = this.mc.theWorld;
         IBlockState var9 = ((World)var8).getBlockState(var1);
         Block var5 = var9.getBlock();
         if (var5.getMaterial() == Material.air) {
            return false;
         } else {
            ((World)var8).playAuxSFX(2001, var1, Block.getStateId(var9));
            boolean var6 = ((World)var8).setBlockToAir(var1);
            if (var6) {
               var5.onBlockDestroyedByPlayer(var8, var1, var9);
            }

            this.currentBlock = new BlockPos(this.currentBlock.getX(), -1, this.currentBlock.getZ());
            if (!this.currentGameType.isCreative()) {
               ItemStack var7 = this.mc.thePlayer.getCurrentEquippedItem();
               if (var7 != null) {
                  var7.onBlockDestroyed(var8, var5, var1, this.mc.thePlayer);
                  if (var7.stackSize == 0) {
                     this.mc.thePlayer.destroyCurrentEquippedItem();
                  }
               }
            }

            return var6;
         }
      }
   }

   public boolean clickBlock(BlockPos var1, EnumFacing var2) {
      if (this.currentGameType.q()) {
         if (this.currentGameType == WorldSettings$GameType.SPECTATOR) {
            return false;
         }

         if (!this.mc.thePlayer.isAllowEdit()) {
            Block var4 = this.mc.theWorld.getBlockState(var1).getBlock();
            ItemStack var5 = this.mc.thePlayer.getCurrentEquippedItem();
            if (var5 == null) {
               return false;
            }

            if (!var5.canDestroy(var4)) {
               return false;
            }
         }
      }

      if (!this.mc.theWorld.getWorldBorder().contains(var1)) {
         return false;
      } else {
         if (this.currentGameType.isCreative()) {
            this.sendSequencedPacket((int p0) -> this.lambda$clickBlock$0((net.minecraft.util.BlockPos)null, (net.minecraft.util.EnumFacing)null, p0));
            this.blockHitDelay = 5;
         }

         if (!this.isHittingBlock || !this.isHittingPosition(var1)) {
            if (this.isHittingBlock) {
               this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.ABORT_DESTROY_BLOCK, this.currentBlock, var2));
            }

            this.sendSequencedPacket((int p0) -> this.lambda$clickBlock$1((net.minecraft.util.BlockPos)null, (net.minecraft.util.EnumFacing)null, p0));
         }

         return true;
      }
   }

   public void resetBlockRemoving() {
      if (this.isHittingBlock) {
         this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.ABORT_DESTROY_BLOCK, this.currentBlock, EnumFacing.DOWN));
         this.isHittingBlock = false;
         this.curBlockDamageMP = 0.0F;
         this.mc.theWorld.sendBlockBreakProgress(this.mc.thePlayer.getEntityId(), this.currentBlock, -1);
      }

   }

   public boolean onPlayerDamageBlock(BlockPos var1, EnumFacing var2) {
      BlockDamageEvent var3 = (BlockDamageEvent)EventBus.getEventForClass(BlockDamageEvent.class);
      var3.fire(var1, var2, this.curBlockDamageMP);
      if (var3.isCancelled()) {
         return false;
      } else {
         this.curBlockDamageMP = var3.getAmount();
         this.syncCurrentPlayItem();
         if (this.blockHitDelay > 0) {
            --this.blockHitDelay;
            return true;
         } else if ((this.currentGameType.isCreative() || ((Freecam)Client.getModuleManager().getObjectForClass(Freecam.class)).isEnabled()) && this.mc.theWorld.getWorldBorder().contains(var1)) {
            this.blockHitDelay = 5;
            this.sendSequencedPacket((int p0) -> this.lambda$onPlayerDamageBlock$2((net.minecraft.util.BlockPos)null, (net.minecraft.util.EnumFacing)null, p0));
            return true;
         } else if (this.isHittingPosition(var1)) {
            Block var4 = this.mc.theWorld.getBlockState(var1).getBlock();
            if (var4.getMaterial() == Material.air) {
               this.isHittingBlock = false;
               return false;
            } else {
               this.curBlockDamageMP += var4.G(this.mc.thePlayer, this.mc.thePlayer.worldObj, var1);
               if (this.b % 4.0F == 0.0F) {
                  this.mc.getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation(var4.stepSound.getStepSound()), (var4.stepSound.v() + 1.0F) / 8.0F, var4.stepSound.M() * 0.5F, (float)var1.getX() + 0.5F, (float)var1.getY() + 0.5F, (float)var1.getZ() + 0.5F));
               }

               ++this.b;
               if (this.curBlockDamageMP >= 1.0F) {
                  this.isHittingBlock = false;
                  this.sendSequencedPacket((int p0) -> this.lambda$onPlayerDamageBlock$3((net.minecraft.util.BlockPos)null, (net.minecraft.util.EnumFacing)null, p0));
               }

               this.mc.theWorld.sendBlockBreakProgress(this.mc.thePlayer.getEntityId(), this.currentBlock, (int)(this.curBlockDamageMP * 10.0F) - 1);
               return true;
            }
         } else {
            return this.clickBlock(var1, var2);
         }
      }
   }

   public float getBlockReachDistance() {
      return this.currentGameType.isCreative() ? 5.0F : 4.5F;
   }

   public void updateController() {
      this.syncCurrentPlayItem();
      if (this.netClientHandler.getNetworkManager().isChannelOpen()) {
         this.netClientHandler.getNetworkManager().processReceivedPackets();
      }

      this.netClientHandler.getNetworkManager().checkDisconnected();
   }

   public boolean isHittingPosition(BlockPos var1) {
      ItemStack var2 = this.mc.thePlayer.getHeldItem();
      boolean var3 = this.currentItemHittingBlock == null && var2 == null;
      if (this.currentItemHittingBlock != null && var2 != null) {
         var3 = var2.getItem() == this.currentItemHittingBlock.getItem() && ItemStack.areItemStackTagsEqual(var2, this.currentItemHittingBlock) && (var2.isItemStackDamageable() || var2.getMetadata() == this.currentItemHittingBlock.getMetadata());
      }

      return var1.equals(this.currentBlock) && var3;
   }

   public void syncCurrentPlayItem() {
      int var1 = this.mc.thePlayer.inventory.currentItem;
      if (var1 != this.currentPlayerItem) {
         this.currentPlayerItem = var1;
         this.netClientHandler.addToSendQueue(new C09PacketHeldItemChange(this.currentPlayerItem));
      }

   }

   public boolean processRightClickBlockMainHand(EntityPlayerSP var1, WorldClient var2, ItemStack var3, BlockPos var4, EnumFacing var5, Vec3 var6) {
      return this.processRightClickBlock(var1, var2, var3, var4, var5, var6, EnumHand.MAIN_HAND);
   }

   public boolean processRightClickBlock(EntityPlayerSP var1, WorldClient var2, ItemStack var3, BlockPos var4, EnumFacing var5, Vec3 var6, EnumHand var7) {
      this.syncCurrentPlayItem();
      float var8 = (float)(var6.xCoord - (double)var4.getX());
      float var9 = (float)(var6.yCoord - (double)var4.getY());
      float var10 = (float)(var6.zCoord - (double)var4.getZ());
      if (!this.mc.theWorld.getWorldBorder().contains(var4)) {
         return false;
      } else {
         MutableObject var11 = new MutableObject();
         this.sendSequencedPacket((int p0) -> this.lambda$onPlayerRightClick$4((org.apache.commons.lang3.mutable.MutableObject)null, (net.minecraft.client.entity.EntityPlayerSP)null, (net.minecraft.client.multiplayer.WorldClient)null, (net.minecraft.item.ItemStack)null, (net.minecraft.util.BlockPos)null, (net.minecraft.util.EnumFacing)null, (net.minecraft.util.Vec3)null, (net.minecraft.util.EnumHand)null, 0, 0, 0, p0));
         return (Boolean)var11.getValue();
      }
   }

   public boolean onPlayerRightClick(EntityPlayerSP var1, WorldClient var2, ItemStack var3, BlockPos var4, EnumFacing var5, Vec3 var6) {
      float var7 = (float)(var6.xCoord - (double)var4.getX());
      float var8 = (float)(var6.yCoord - (double)var4.getY());
      float var9 = (float)(var6.zCoord - (double)var4.getZ());
      boolean var10 = false;
      if (this.currentGameType != WorldSettings$GameType.SPECTATOR) {
         IBlockState var11 = var2.getBlockState(var4);
         if ((!var1.isSneaking() || var1.getHeldItem() == null) && var11.getBlock().onBlockActivated(var2, var4, var11, var1, var5, var7, var8, var9)) {
            var10 = true;
         }

         if (!var10 && var3 != null) {
            Item var13 = var3.getItem();
            if (var13 instanceof ItemBlock) {
               ItemBlock var12 = (ItemBlock)var13;
               if (!var12.canPlaceBlockOnSide(var2, var4, var5, var1, var3)) {
                  return false;
               }
            }
         }
      }

      if (!var10 && this.currentGameType != WorldSettings$GameType.SPECTATOR) {
         if (var3 == null) {
            return false;
         } else if (this.currentGameType.isCreative()) {
            int var14 = var3.getMetadata();
            int var15 = var3.stackSize;
            boolean var16 = var3.onItemUse(var1, var2, var4, var5, var7, var8, var9);
            var3.setItemDamage(var14);
            var3.stackSize = var15;
            return var16;
         } else {
            return var3.onItemUse(var1, var2, var4, var5, var7, var8, var9);
         }
      } else {
         return true;
      }
   }

   public boolean sendUseItemWithEvent(EntityPlayer var1, World var2, ItemStack var3) {
      if (this.currentGameType == WorldSettings$GameType.SPECTATOR) {
         return false;
      } else {
         ItemUseEvent var4 = (ItemUseEvent)EventBus.getEventForClass(ItemUseEvent.class);
         var4.processItemStack(var3);
         if (var4.isCancelled()) {
            return false;
         } else {
            var3 = var4.getItemStack();
            this.syncCurrentPlayItem();
            MutableObject var5 = new MutableObject();
            this.sendSequencedPacket((int p0) -> this.lambda$sendUseItem$5((org.apache.commons.lang3.mutable.MutableObject)null, (net.minecraft.entity.player.EntityPlayer)null, (net.minecraft.world.World)null, (net.minecraft.item.ItemStack)null, p0));
            return (Boolean)var5.getValue();
         }
      }
   }

   public boolean sendUseItem(EntityPlayer var1, World var2, ItemStack var3) {
      int var4 = var3.stackSize;
      ItemStack var5 = var3.useItemRightClick(var2, var1);
      if (var5 == var3 && var5.stackSize == var4) {
         return false;
      } else {
         var1.inventory.mainInventory[var1.inventory.currentItem] = var5;
         if (var5.stackSize == 0) {
            var1.inventory.mainInventory[var1.inventory.currentItem] = null;
         }

         return true;
      }
   }

   public EntityPlayerSP createPlayer(World var1, StatFileWriter var2) {
      return new EntityPlayerSP(this.mc, var1, this.netClientHandler, var2);
   }

   public void attackEntity(EntityPlayer var1, Entity var2) {
      this.syncCurrentPlayItem();
      AttackEvent var3 = (AttackEvent)EventBus.getEventForClass(AttackEvent.class);
      var3.fire(var2, true);
      if (!var3.isCancelled()) {
         if (!(var2 instanceof EntityItem) && !(var2 instanceof EntityXPOrb) && !(var2 instanceof EntityArrow) && var2 != var1) {
            this.netClientHandler.addToSendQueue(new C02PacketUseEntity(var2, C02PacketUseEntity$Action.ATTACK));
            if (this.currentGameType != WorldSettings$GameType.SPECTATOR) {
               var1.attackTargetEntityWithCurrentItem(var2);
            }

            var3.fire(var2, false);
         }
      }
   }

   public void attackEntityWithEvent(Entity var1) {
      AttackEvent var2 = (AttackEvent)EventBus.getEventForClass(AttackEvent.class);
      var2.fire(var1, true);
      if (!var2.isCancelled()) {
         this.attackEntity(this.mc.thePlayer, var1);
         var2.fire(var1, false);
      }
   }

   public boolean interactWithEntitySendPacket(EntityPlayer var1, Entity var2) {
      this.syncCurrentPlayItem();
      this.netClientHandler.addToSendQueue(new C02PacketUseEntity(var2, C02PacketUseEntity$Action.INTERACT));
      return this.currentGameType != WorldSettings$GameType.SPECTATOR && var1.interactWith(var2);
   }

   public boolean isPlayerRightClickingOnEntity(EntityPlayer var1, Entity var2, MovingObjectPosition var3) {
      this.syncCurrentPlayItem();
      Vec3 var4 = new Vec3(var3.hitVec.xCoord - var2.posX, var3.hitVec.yCoord - var2.posY, var3.hitVec.zCoord - var2.posZ);
      this.netClientHandler.addToSendQueue(new C02PacketUseEntity(var2, var4));
      return this.currentGameType != WorldSettings$GameType.SPECTATOR && var2.interactAt(var1, var4);
   }

   public ItemStack windowClick(int var1, int var2, int var3, int var4, EntityPlayer var5) {
      SlotClickEvent var7 = (SlotClickEvent)EventBus.getEventForClass(SlotClickEvent.class);
      var7.dispatch(var1, var2, var3, var4);
      if (var7.isCancelled()) {
         return null;
      } else {
         short var8 = var5.openContainer.getNextTransactionID(var5.inventory);
         ItemStack var9 = var5.openContainer.slotClick(var2, var3, var4, var5);
         ItemStack var10 = ProtocolVersionUtil.isAtLeast1_12() ? var5.inventory.getItemStack() : var9;
         if (ProtocolVersionUtil.isAtLeast1_19() && ProtocolVersionUtil.isOlderThan1_20_2() & (var4 < 5 && var4 > 0 || !(this.mc.currentScreen instanceof GuiCrafting) && !(this.mc.currentScreen instanceof GuiInventory) && !(this.mc.currentScreen instanceof GuiChest) && !(this.mc.currentScreen instanceof GuiFurnace))) {
            this.netClientHandler.addToSendQueue(new C0EPacketClickWindow(var1, var2, var3, var4, var10, var8, true));
         } else {
            this.netClientHandler.addToSendQueue(new C0EPacketClickWindow(var1, var2, var3, var4, var10, var8));
         }

         return var9;
      }
   }

   public void sendEnchantPacket(int var1, int var2) {
      this.netClientHandler.addToSendQueue(new C11PacketEnchantItem(var1, var2));
   }

   public void sendSlotPacket(ItemStack var1, int var2) {
      if (this.currentGameType.isCreative()) {
         this.netClientHandler.addToSendQueue(new C10PacketCreativeInventoryAction(var2, var1));
      }

   }

   public void sendPacketDropItem(ItemStack var1) {
      if (this.currentGameType.isCreative() && var1 != null) {
         this.netClientHandler.addToSendQueue(new C10PacketCreativeInventoryAction(-1, var1));
      }

   }

   public void onStoppedUsingItem(EntityPlayer var1) {
      KillAura var2 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
      if (!var2.autoBlockActive) {
         this.syncCurrentPlayItem();
         this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
         var1.stopUsingItem();
      }
   }

   public boolean isSurvivalOrAdventure() {
      return this.currentGameType.R();
   }

   public boolean isNotCreative() {
      return !this.currentGameType.isCreative();
   }

   public boolean isCreativeMode() {
      return this.currentGameType.isCreative();
   }

   public boolean isInCreativeMode() {
      return this.currentGameType.isCreative();
   }

   public boolean isRidingHorse() {
      return this.mc.thePlayer.isRiding() && this.mc.thePlayer.ridingEntity instanceof EntityHorse;
   }

   public boolean isSpectatorMode() {
      return this.currentGameType == WorldSettings$GameType.SPECTATOR;
   }

   public WorldSettings$GameType getCurrentGameType() {
      return this.currentGameType;
   }

   public boolean getIsHittingBlock() {
      return this.isHittingBlock;
   }

   public boolean isHittingBlockNow() {
      return this.isHittingBlock;
   }

   public Packet lambda$sendUseItem$5(MutableObject var1, EntityPlayer var2, World var3, ItemStack var4, int var5) {
      var1.setValue(this.sendUseItem(var2, var3, var4));
      return new C08PacketPlayerBlockPlacement(var2.inventory.getCurrentItem(), var5);
   }

   public Packet lambda$onPlayerRightClick$4(MutableObject var1, EntityPlayerSP var2, WorldClient var3, ItemStack var4, BlockPos var5, EnumFacing var6, Vec3 var7, EnumHand var8, float var9, float var10, float var11, int var12) {
      var1.setValue(this.onPlayerRightClick(var2, var3, var4, var5, var6, var7));
      return new C08PacketPlayerBlockPlacement(var5, var6.getIndex(), var2.inventory.getCurrentItem(), var8, var2.rotationYaw, var2.rotationPitch, var12, true, var9, var10, var11);
   }

   public Packet lambda$onPlayerDamageBlock$3(BlockPos var1, EnumFacing var2, int var3) {
      this.onPlayerDestroyBlock(var1, var2);
      this.curBlockDamageMP = 0.0F;
      this.b = 0.0F;
      this.blockHitDelay = 5;
      return new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.STOP_DESTROY_BLOCK, var1, var2, var3);
   }

   public Packet lambda$onPlayerDamageBlock$2(BlockPos var1, EnumFacing var2, int var3) {
      clickBlockCreative(this.mc, this, var1, var2);
      return new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.START_DESTROY_BLOCK, var1, var2, var3);
   }

   public Packet lambda$clickBlock$1(BlockPos var1, EnumFacing var2, int var3) {
      Block var5 = this.mc.theWorld.getBlockState(var1).getBlock();
      boolean var6 = var5.getMaterial() != Material.air;
      if (var6 && this.curBlockDamageMP == 0.0F) {
         var5.onBlockClicked(this.mc.theWorld, var1, this.mc.thePlayer);
      }

      if (var6 && var5.G(this.mc.thePlayer, this.mc.thePlayer.worldObj, var1) >= 1.0F) {
         if (!Client.getModuleManager().isClass(AntiDesync.class) && !Client.getModuleManager().isClass(Freecam.class)) {
            this.onPlayerDestroyBlock(var1, var2);
         }
      } else {
         this.isHittingBlock = true;
         this.currentBlock = var1;
         this.currentItemHittingBlock = this.mc.thePlayer.getHeldItem();
         this.curBlockDamageMP = 0.0F;
         this.b = 0.0F;
         this.mc.theWorld.sendBlockBreakProgress(this.mc.thePlayer.getEntityId(), this.currentBlock, (int)(this.curBlockDamageMP * 10.0F) - 1);
      }

      return new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.START_DESTROY_BLOCK, var1, var2, var3);
   }

   public Packet lambda$clickBlock$0(BlockPos var1, EnumFacing var2, int var3) {
      clickBlockCreative(this.mc, this, var1, var2);
      return new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.START_DESTROY_BLOCK, var1, var2, var3);
   }
}
