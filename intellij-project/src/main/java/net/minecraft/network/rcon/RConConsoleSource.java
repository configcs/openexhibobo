package net.minecraft.network.rcon;

import net.minecraft.command.CommandResultStats$Type;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class RConConsoleSource implements ICommandSender {
   public static final RConConsoleSource instance = new RConConsoleSource();
   public StringBuffer buffer = new StringBuffer();
   public static final String a = "Rcon";

   public String getName() {
      return "Rcon";
   }

   public IChatComponent getDisplayName() {
      return new ChatComponentText(this.getName());
   }

   public void addChatMessage(IChatComponent var1) {
      this.buffer.append(var1.getUnformattedText());
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return true;
   }

   public BlockPos getPosition() {
      return new BlockPos(0, 0, 0);
   }

   public Vec3 getPositionVector() {
      return new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
   }

   public World getEntityWorld() {
      return MinecraftServer.getServer().getEntityWorld();
   }

   public Entity getCommandSenderEntity() {
      return null;
   }

   public boolean sendCommandFeedback() {
      return true;
   }

   public void setCommandStat(CommandResultStats$Type var1, int var2) {
   }
}
