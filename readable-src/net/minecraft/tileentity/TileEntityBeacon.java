package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.ITickable;

public class TileEntityBeacon extends TileEntityLockable implements ITickable, IInventory {
   public static final Potion[][] effectsList;
   public final List beamSegments = Lists.newArrayList();
   public long beamRenderCounter;
   public float G;
   public boolean isComplete;
   public int levels = -1;
   public int primaryEffect;
   public int secondaryEffect;
   public ItemStack payment;
   public String customName;
   public static final long b = 80L;

   public void update() {
      if (this.worldObj.j() % b == 0L) {
         this.updateBeacon();
      }

   }

   public void updateBeacon() {
      this.updateSegmentColors();
      this.addEffectsToPlayers();
   }

   public void addEffectsToPlayers() {
      if (this.isComplete && this.levels > 0 && !this.worldObj.isRemote && this.primaryEffect > 0) {
         double var2 = (double)(this.levels * 10 + 10);
         byte var4 = 0;
         if (this.levels >= 4 && this.primaryEffect == this.secondaryEffect) {
            var4 = 1;
         }

         int var5 = this.pos.getX();
         int var6 = this.pos.getY();
         int var7 = this.pos.getZ();
         AxisAlignedBB var8 = (new AxisAlignedBB((double)var5, (double)var6, (double)var7, (double)(var5 + 1), (double)(var6 + 1), (double)(var7 + 1))).p(var2, var2, var2).addCoord((double)0.0F, (double)this.worldObj.K(), (double)0.0F);
         List var9 = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, var8);

         for(EntityPlayer var11 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(var9)) {
            var11.addPotionEffect(new PotionEffect(this.primaryEffect, 180, var4, true, true));
         }

         if (this.levels >= 4 && this.primaryEffect != this.secondaryEffect && this.secondaryEffect > 0) {
            for(EntityPlayer var13 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(var9)) {
               var13.addPotionEffect(new PotionEffect(this.secondaryEffect, 180, 0, true, true));
            }
         }
      }

   }

   public void updateSegmentColors() {
      int var2 = this.levels;
      int var3 = this.pos.getX();
      int var4 = this.pos.getY();
      int var5 = this.pos.getZ();
      this.levels = 0;
      this.beamSegments.clear();
      this.isComplete = true;
      TileEntityBeacon$BeamSegment var6 = new TileEntityBeacon$BeamSegment(EntitySheep.getDyeRgb(EnumDyeColor.WHITE));
      this.beamSegments.add(var6);
      boolean var7 = true;
      BlockPos$MutableBlockPos var8 = new BlockPos$MutableBlockPos();
      int var9 = var4 + 1;
      if (var9 < 256) {
         IBlockState var10 = this.worldObj.getBlockState(var8.set(var3, var9, var5));
         if (var10.getBlock() == Blocks.stained_glass) {
            float[] var11 = EntitySheep.getDyeRgb((EnumDyeColor)var10.getValue(BlockStainedGlass.COLOR));
         }

         if (var10.getBlock() != Blocks.stained_glass_pane) {
            if (var10.getBlock().getLightOpacity() >= 15 && var10.getBlock() != Blocks.bedrock) {
               this.isComplete = false;
               this.beamSegments.clear();
            }

            var6.incrementHeight();
         }

         float[] var23 = EntitySheep.getDyeRgb((EnumDyeColor)var10.getValue(BlockStainedGlassPane.COLOR));
         if (!var7) {
            var23 = new float[]{(var6.getColors()[0] + var23[0]) / 2.0F, (var6.getColors()[1] + var23[1]) / 2.0F, (var6.getColors()[2] + var23[2]) / 2.0F};
         }

         if (Arrays.equals(var23, var6.getColors())) {
            var6.incrementHeight();
         }

         var6 = new TileEntityBeacon$BeamSegment(var23);
         this.beamSegments.add(var6);
         var7 = false;
         ++var9;
      }

      if (this.isComplete) {
         var9 = 1;
         if (var9 <= 4) {
            int var21 = var4 - var9;
            if (var21 < 0) {
            }

            boolean var24 = true;
            int var12 = var3 - var9;
            if (var12 <= var3 + var9 && var24) {
               int var13 = var5 - var9;
               if (var13 <= var5 + var9) {
                  Block var14 = this.worldObj.getBlockState(new BlockPos(var12, var21, var13)).getBlock();
                  if (var14 != Blocks.emerald_block && var14 != Blocks.gold_block && var14 != Blocks.diamond_block && var14 != Blocks.iron_block) {
                     var24 = false;
                  }

                  ++var13;
               }

               ++var12;
            }

            if (!var24) {
            }

            this.levels = var9++;
         }

         if (this.levels == 0) {
            this.isComplete = false;
         }
      }

      if (!this.worldObj.isRemote && this.levels == 4 && var2 < this.levels) {
         Iterator var20 = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, (new AxisAlignedBB((double)var3, (double)var4, (double)var5, (double)var3, (double)(var4 - 4), (double)var5)).p((double)10.0F, (double)5.0F, (double)10.0F)).iterator();
         if (var20.hasNext()) {
            EntityPlayer var22 = (EntityPlayer)var20.next();
            var22.triggerAchievement(AchievementList.fullBeacon);
         }
      }

   }

   public List getBeamSegments() {
      return this.beamSegments;
   }

   public float shouldBeamRender() {
      if (!this.isComplete) {
         return 0.0F;
      } else {
         int var1 = (int)(this.worldObj.j() - this.beamRenderCounter);
         this.beamRenderCounter = this.worldObj.j();
         if (var1 > 1) {
            this.G -= (float)var1 / 40.0F;
            if (this.G < 0.0F) {
               this.G = 0.0F;
            }
         }

         this.G += 0.025F;
         if (this.G > 1.0F) {
            this.G = 1.0F;
         }

         return this.G;
      }
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound var1 = new NBTTagCompound();
      this.writeToNBT(var1);
      return new S35PacketUpdateTileEntity(this.pos, 3, var1);
   }

   public double getMaxRenderDistanceSquared() {
      return (double)65536.0F;
   }

   public int x(int var1) {
      if (var1 >= 0 && var1 < Potion.potionTypes.length && Potion.potionTypes[var1] != null) {
         Potion var2 = Potion.potionTypes[var1];
         return var2 != Potion.moveSpeed && var2 != Potion.digSpeed && var2 != Potion.resistance && var2 != Potion.jump && var2 != Potion.damageBoost && var2 != Potion.regeneration ? 0 : var1;
      } else {
         return 0;
      }
   }

   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      this.primaryEffect = this.x(var1.getInteger("Primary"));
      this.secondaryEffect = this.x(var1.getInteger("Secondary"));
      this.levels = var1.getInteger("Levels");
   }

   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      var1.setInteger("Primary", this.primaryEffect);
      var1.setInteger("Secondary", this.secondaryEffect);
      var1.setInteger("Levels", this.levels);
   }

   public int getSizeInventory() {
      return 1;
   }

   public ItemStack getStackInSlot(int var1) {
      return var1 == 0 ? this.payment : null;
   }

   public ItemStack decrStackSize(int var1, int var2) {
      if (var1 == 0 && this.payment != null) {
         if (var2 >= this.payment.stackSize) {
            ItemStack var3 = this.payment;
            this.payment = null;
            return var3;
         } else {
            ItemStack var10000 = this.payment;
            var10000.stackSize -= var2;
            return new ItemStack(this.payment.getItem(), var2, this.payment.getMetadata());
         }
      } else {
         return null;
      }
   }

   public ItemStack removeStackFromSlot(int var1) {
      if (var1 == 0 && this.payment != null) {
         ItemStack var2 = this.payment;
         this.payment = null;
         return var2;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int var1, ItemStack var2) {
      if (var1 == 0) {
         this.payment = var2;
      }

   }

   public String getName() {
      return this.hasCustomName() ? this.customName : "container.beacon";
   }

   public boolean hasCustomName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setName(String var1) {
      this.customName = var1;
   }

   public int getInventoryStackLimit() {
      return 1;
   }

   public boolean isUseableByPlayer(EntityPlayer var1) {
      return this.worldObj.getTileEntity(this.pos) != this ? false : var1.getDistanceSq((double)this.pos.getX() + (double)0.5F, (double)this.pos.getY() + (double)0.5F, (double)this.pos.getZ() + (double)0.5F) <= (double)64.0F;
   }

   public void E(EntityPlayer var1) {
   }

   public void closeInventory(EntityPlayer var1) {
   }

   public boolean isItemValidForSlot(int var1, ItemStack var2) {
      return var2.getItem() == Items.emerald || var2.getItem() == Items.diamond || var2.getItem() == Items.gold_ingot || var2.getItem() == Items.iron_ingot;
   }

   public String getGuiID() {
      return "minecraft:beacon";
   }

   public Container createContainer(InventoryPlayer var1, EntityPlayer var2) {
      return new ContainerBeacon(var1, this);
   }

   public int getField(int var1) {
      switch (var1) {
         case 0 -> {
            return this.levels;
         }
         case 1 -> {
            return this.primaryEffect;
         }
         case 2 -> {
            return this.secondaryEffect;
         }
         default -> {
            return 0;
         }
      }
   }

   public void setField(int var1, int var2) {
      switch (var1) {
         case 0:
            this.levels = var2;
         case 1:
            this.primaryEffect = this.x(var2);
         case 2:
            this.secondaryEffect = this.x(var2);
         default:
      }
   }

   public int getFieldCount() {
      return 3;
   }

   public void clear() {
      this.payment = null;
   }

   public boolean receiveClientEvent(int var1, int var2) {
      if (var1 == 1) {
         this.updateBeacon();
         return true;
      } else {
         return super.receiveClientEvent(var1, var2);
      }
   }

   static {
      effectsList = new Potion[][]{{Potion.moveSpeed, Potion.digSpeed}, {Potion.resistance, Potion.jump}, {Potion.damageBoost}, {Potion.regeneration}};
   }
}
