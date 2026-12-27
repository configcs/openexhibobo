package net.minecraft.tileentity;

import io.netty.buffer.ByteBuf;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityCommandBlock$1 extends CommandBlockLogic {
   final TileEntityCommandBlock e;

   TileEntityCommandBlock$1(TileEntityCommandBlock var1) {
      this.e = var1;
   }

   public BlockPos getPosition() {
      return this.e.pos;
   }

   public Vec3 getPositionVector() {
      return new Vec3((double)this.e.pos.getX() + (double)0.5F, (double)this.e.pos.getY() + (double)0.5F, (double)this.e.pos.getZ() + (double)0.5F);
   }

   public World getEntityWorld() {
      return this.e.getWorld();
   }

   public void setCommand(String var1) {
      super.setCommand(var1);
      this.e.markDirty();
   }

   public void updateCommand() {
      this.e.getWorld().markBlockForUpdate(this.e.pos);
   }

   public int W() {
      return 0;
   }

   public void U(ByteBuf var1) {
      var1.writeInt(this.e.pos.getX());
      var1.writeInt(this.e.pos.getY());
      var1.writeInt(this.e.pos.getZ());
   }

   public Entity getCommandSenderEntity() {
      return null;
   }
}
