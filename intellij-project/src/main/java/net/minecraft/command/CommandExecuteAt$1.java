package net.minecraft.command;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class CommandExecuteAt$1 implements ICommandSender {
   final Entity t;
   final ICommandSender d;
   final BlockPos p;
   final double j;
   final double q;
   final double Y;
   public static final String a = "commandBlockOutput";

   CommandExecuteAt$1(CommandExecuteAt var1, Entity var2, ICommandSender var3, BlockPos var4, double var5, double var7, double var9) {
      this.t = var2;
      this.d = var3;
      this.p = var4;
      this.j = var5;
      this.q = var7;
      this.Y = var9;
   }

   public String getName() {
      return this.t.getName();
   }

   public IChatComponent getDisplayName() {
      return this.t.getDisplayName();
   }

   public void addChatMessage(IChatComponent var1) {
      this.d.addChatMessage(var1);
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return this.d.canCommandSenderUseCommand(var1, var2);
   }

   public BlockPos getPosition() {
      return this.p;
   }

   public Vec3 getPositionVector() {
      return new Vec3(this.j, this.q, this.Y);
   }

   public World getEntityWorld() {
      return this.t.worldObj;
   }

   public Entity getCommandSenderEntity() {
      return this.t;
   }

   public boolean sendCommandFeedback() {
      MinecraftServer var1 = MinecraftServer.getServer();
      return var1 == null || var1.worldServers[0].getGameRules().getBoolean("commandBlockOutput");
   }

   public void setCommandStat(CommandResultStats$Type var1, int var2) {
      this.t.setCommandStat(var1, var2);
   }
}
