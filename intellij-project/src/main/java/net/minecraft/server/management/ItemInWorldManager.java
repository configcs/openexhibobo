package net.minecraft.server.management;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem$Action;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings$GameType;

public class ItemInWorldManager {
   public World theWorld;
   public EntityPlayerMP thisPlayerMP;
   public WorldSettings$GameType gameType;
   public boolean isDestroyingBlock;
   public int initialDamage;
   public BlockPos A;
   public int curblockDamage;
   public boolean receivedFinishDiggingPacket;
   public BlockPos v;
   public int initialBlockDamage;
   public int durabilityRemainingOnBlock;

   public ItemInWorldManager(World var1) {
      this.gameType = WorldSettings$GameType.NOT_SET;
      this.A = BlockPos.ORIGIN;
      this.v = BlockPos.ORIGIN;
      this.durabilityRemainingOnBlock = -1;
      this.theWorld = var1;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.gameType = var1;
      var1.configurePlayerCapabilities(this.thisPlayerMP.capabilities);
      this.thisPlayerMP.sendPlayerAbilities();
      this.thisPlayerMP.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem$Action.UPDATE_GAME_MODE, new EntityPlayerMP[]{this.thisPlayerMP}));
   }

   public WorldSettings$GameType getGameType() {
      return this.gameType;
   }

   public boolean w() {
      return this.gameType.R();
   }

   public boolean isCreative() {
      return this.gameType.isCreative();
   }

   public void initializeGameType(WorldSettings$GameType var1) {
      if (this.gameType == WorldSettings$GameType.NOT_SET) {
         this.gameType = var1;
      }

      this.setGameType(this.gameType);
   }

   public void updateBlockRemoving() {
      ++this.curblockDamage;
      if (this.receivedFinishDiggingPacket) {
         int var2 = this.curblockDamage - this.initialBlockDamage;
         Block var3 = this.theWorld.getBlockState(this.v).getBlock();
         if (var3.getMaterial() == Material.air) {
            this.receivedFinishDiggingPacket = false;
         } else {
            float var4 = var3.G(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.v) * (float)(var2 + 1);
            int var5 = (int)(var4 * 10.0F);
            if (var5 != this.durabilityRemainingOnBlock) {
               this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.v, var5);
               this.durabilityRemainingOnBlock = var5;
            }

            if (var4 >= 1.0F) {
               this.receivedFinishDiggingPacket = false;
               this.tryHarvestBlock(this.v);
            }
         }
      } else if (this.isDestroyingBlock) {
         Block var6 = this.theWorld.getBlockState(this.A).getBlock();
         if (var6.getMaterial() == Material.air) {
            this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.A, -1);
            this.durabilityRemainingOnBlock = -1;
            this.isDestroyingBlock = false;
         } else {
            int var7 = this.curblockDamage - this.initialDamage;
            float var8 = var6.G(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.v) * (float)(var7 + 1);
            int var9 = (int)(var8 * 10.0F);
            if (var9 != this.durabilityRemainingOnBlock) {
               this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.A, var9);
               this.durabilityRemainingOnBlock = var9;
            }
         }
      }

   }

   public void onBlockClicked(BlockPos var1, EnumFacing var2) {
      if (this.isCreative()) {
         if (!this.theWorld.extinguishFire((EntityPlayer)null, var1, var2)) {
            this.tryHarvestBlock(var1);
         }
      } else {
         Block var4 = this.theWorld.getBlockState(var1).getBlock();
         if (this.gameType.q()) {
            if (this.gameType == WorldSettings$GameType.SPECTATOR) {
               return;
            }

            if (!this.thisPlayerMP.isAllowEdit()) {
               ItemStack var5 = this.thisPlayerMP.getCurrentEquippedItem();
               if (var5 == null) {
                  return;
               }

               if (!var5.canDestroy(var4)) {
                  return;
               }
            }
         }

         this.theWorld.extinguishFire((EntityPlayer)null, var1, var2);
         this.initialDamage = this.curblockDamage;
         float var7 = 1.0F;
         if (var4.getMaterial() != Material.air) {
            var4.onBlockClicked(this.theWorld, var1, this.thisPlayerMP);
            var7 = var4.G(this.thisPlayerMP, this.thisPlayerMP.worldObj, var1);
         }

         if (var4.getMaterial() != Material.air && var7 >= 1.0F) {
            this.tryHarvestBlock(var1);
         } else {
            this.isDestroyingBlock = true;
            this.A = var1;
            int var6 = (int)(var7 * 10.0F);
            this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), var1, var6);
            this.durabilityRemainingOnBlock = var6;
         }
      }

   }

   public void blockRemoving(BlockPos var1) {
      if (var1.equals(this.A)) {
         int var3 = this.curblockDamage - this.initialDamage;
         Block var4 = this.theWorld.getBlockState(var1).getBlock();
         if (var4.getMaterial() != Material.air) {
            float var5 = var4.G(this.thisPlayerMP, this.thisPlayerMP.worldObj, var1) * (float)(var3 + 1);
            if (var5 >= 0.7F) {
               this.isDestroyingBlock = false;
               this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), var1, -1);
               this.tryHarvestBlock(var1);
            } else if (!this.receivedFinishDiggingPacket) {
               this.isDestroyingBlock = false;
               this.receivedFinishDiggingPacket = true;
               this.v = var1;
               this.initialBlockDamage = this.initialDamage;
            }
         }
      }

   }

   public void cancelDestroyingBlock() {
      this.isDestroyingBlock = false;
      this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.A, -1);
   }

   public boolean V(BlockPos var1) {
      IBlockState var2 = this.theWorld.getBlockState(var1);
      var2.getBlock().onBlockHarvested(this.theWorld, var1, var2, this.thisPlayerMP);
      boolean var3 = this.theWorld.setBlockToAir(var1);
      if (var3) {
         var2.getBlock().onBlockDestroyedByPlayer(this.theWorld, var1, var2);
      }

      return var3;
   }

   public boolean tryHarvestBlock(BlockPos var1) {
      if (this.gameType.isCreative() && this.thisPlayerMP.getHeldItem() != null && this.thisPlayerMP.getHeldItem().getItem() instanceof ItemSword) {
         return false;
      } else {
         IBlockState var3 = this.theWorld.getBlockState(var1);
         TileEntity var4 = this.theWorld.getTileEntity(var1);
         if (this.gameType.q()) {
            if (this.gameType == WorldSettings$GameType.SPECTATOR) {
               return false;
            }

            if (!this.thisPlayerMP.isAllowEdit()) {
               ItemStack var5 = this.thisPlayerMP.getCurrentEquippedItem();
               if (var5 == null) {
                  return false;
               }

               if (!var5.canDestroy(var3.getBlock())) {
                  return false;
               }
            }
         }

         this.theWorld.playAuxSFXAtEntity(this.thisPlayerMP, 2001, var1, Block.getStateId(var3));
         boolean var8 = this.V(var1);
         if (this.isCreative()) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S23PacketBlockChange(this.theWorld, var1));
         } else {
            ItemStack var6 = this.thisPlayerMP.getCurrentEquippedItem();
            boolean var7 = this.thisPlayerMP.canHarvestBlock(var3.getBlock());
            if (var6 != null) {
               var6.onBlockDestroyed(this.theWorld, var3.getBlock(), var1, this.thisPlayerMP);
               if (var6.stackSize == 0) {
                  this.thisPlayerMP.destroyCurrentEquippedItem();
               }
            }

            if (var8 && var7) {
               var3.getBlock().harvestBlock(this.theWorld, this.thisPlayerMP, var1, var3, var4);
            }
         }

         return var8;
      }
   }

   public boolean tryUseItem(EntityPlayer var1, World var2, ItemStack var3) {
      if (this.gameType == WorldSettings$GameType.SPECTATOR) {
         return false;
      } else {
         int var4 = var3.stackSize;
         int var5 = var3.getMetadata();
         ItemStack var6 = var3.useItemRightClick(var2, var1);
         if (var6 != var3 || var6 != null && (var6.stackSize != var4 || var6.getMaxItemUseDuration() > 0 || var6.getMetadata() != var5)) {
            var1.inventory.mainInventory[var1.inventory.currentItem] = var6;
            if (this.isCreative()) {
               var6.stackSize = var4;
               if (var6.isItemStackDamageable()) {
                  var6.setItemDamage(var5);
               }
            }

            if (var6.stackSize == 0) {
               var1.inventory.mainInventory[var1.inventory.currentItem] = null;
            }

            if (!var1.isUsingItem()) {
               ((EntityPlayerMP)var1).sendContainerToPlayer(var1.inventoryContainer);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public boolean activateBlockOrUseItem(EntityPlayer var1, World var2, ItemStack var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      if (this.gameType == WorldSettings$GameType.SPECTATOR) {
         TileEntity var14 = var2.getTileEntity(var4);
         if (var14 instanceof ILockableContainer) {
            Block var15 = var2.getBlockState(var4).getBlock();
            ILockableContainer var16 = (ILockableContainer)var14;
            if (var16 instanceof TileEntityChest && var15 instanceof BlockChest) {
               var16 = ((BlockChest)var15).getLockableContainer(var2, var4);
            }

            if (var16 != null) {
               var1.displayGUIChest(var16);
               return true;
            }
         } else if (var14 instanceof IInventory) {
            var1.displayGUIChest((IInventory)var14);
            return true;
         }

         return false;
      } else {
         if (!var1.isSneaking() || var1.getHeldItem() == null) {
            IBlockState var10 = var2.getBlockState(var4);
            if (var10.getBlock().onBlockActivated(var2, var4, var10, var1, var5, var6, var7, var8)) {
               return true;
            }
         }

         if (var3 == null) {
            return false;
         } else if (this.isCreative()) {
            int var13 = var3.getMetadata();
            int var11 = var3.stackSize;
            boolean var12 = var3.onItemUse(var1, var2, var4, var5, var6, var7, var8);
            var3.setItemDamage(var13);
            var3.stackSize = var11;
            return var12;
         } else {
            return var3.onItemUse(var1, var2, var4, var5, var6, var7, var8);
         }
      }
   }

   public void setWorld(WorldServer var1) {
      this.theWorld = var1;
   }
}
