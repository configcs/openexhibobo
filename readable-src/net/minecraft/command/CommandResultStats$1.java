package net.minecraft.command;

import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class CommandResultStats$1 implements ICommandSender {
   final ICommandSender G;

   CommandResultStats$1(CommandResultStats var1, ICommandSender var2) {
      this.G = var2;
   }

   public String getName() {
      return this.G.getName();
   }

   public IChatComponent getDisplayName() {
      return this.G.getDisplayName();
   }

   public void addChatMessage(IChatComponent var1) {
      this.G.addChatMessage(var1);
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return true;
   }

   public BlockPos getPosition() {
      return this.G.getPosition();
   }

   public Vec3 getPositionVector() {
      return this.G.getPositionVector();
   }

   public World getEntityWorld() {
      return this.G.getEntityWorld();
   }

   public Entity getCommandSenderEntity() {
      return this.G.getCommandSenderEntity();
   }

   public boolean sendCommandFeedback() {
      return this.G.sendCommandFeedback();
   }

   public void setCommandStat(CommandResultStats$Type var1, int var2) {
      this.G.setCommandStat(var1, var2);
   }
}
