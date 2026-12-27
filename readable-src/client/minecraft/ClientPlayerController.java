package client.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ClientPlayerController extends PlayerControllerMP {
   public boolean acting = false;
   public BlockPos blockPos = null;
   public Entity entity = null;

   public ClientPlayerController(Minecraft var1, NetHandlerPlayClient var2) {
      super(var1, var2);
   }

   public boolean clickBlock(BlockPos var1, EnumFacing var2) {
      this.acting = true;
      this.blockPos = var1;
      boolean var3 = super.clickBlock(var1, var2);
      this.acting = false;
      return var3;
   }

   public boolean onPlayerDamageBlock(BlockPos var1, EnumFacing var2) {
      this.acting = true;
      this.blockPos = var1;
      boolean var3 = super.onPlayerDamageBlock(var1, var2);
      this.acting = false;
      return var3;
   }

   public boolean sendUseItemWithEvent(EntityPlayer var1, World var2, ItemStack var3) {
      this.acting = true;
      boolean var4 = super.sendUseItemWithEvent(var1, var2, var3);
      this.acting = false;
      return var4;
   }

   public boolean processRightClickBlock(EntityPlayerSP var1, WorldClient var2, ItemStack var3, BlockPos var4, EnumFacing var5, Vec3 var6, EnumHand var7) {
      this.acting = true;
      this.blockPos = var4;
      boolean var9 = super.processRightClickBlock(var1, var2, var3, var4, var5, var6, var7);
      this.acting = false;
      return var9;
   }

   public boolean interactWithEntitySendPacket(EntityPlayer var1, Entity var2) {
      this.entity = var2;
      return super.interactWithEntitySendPacket(var1, var2);
   }

   public boolean isPlayerRightClickingOnEntity(EntityPlayer var1, Entity var2, MovingObjectPosition var3) {
      this.entity = var2;
      return super.isPlayerRightClickingOnEntity(var1, var2, var3);
   }

   public boolean isActing() {
      return this.acting;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
