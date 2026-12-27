package net.minecraft.command.server;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.CommandResultStats$Type;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent$Serializer;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;

public abstract class CommandBlockLogic implements ICommandSender {
   public static final SimpleDateFormat timestampFormat = new SimpleDateFormat("HH:mm:ss");
   public int successCount;
   public boolean trackOutput = true;
   public IChatComponent lastOutput = null;
   public String commandStored = "";
   public String customName = "@";
   public final CommandResultStats resultStats = new CommandResultStats();

   public int getSuccessCount() {
      return this.successCount;
   }

   public IChatComponent getLastOutput() {
      return this.lastOutput;
   }

   public void writeDataToNBT(NBTTagCompound var1) {
      var1.setString("Command", this.commandStored);
      var1.setInteger("SuccessCount", this.successCount);
      var1.setString("CustomName", this.customName);
      var1.setBoolean("TrackOutput", this.trackOutput);
      if (this.lastOutput != null && this.trackOutput) {
         var1.setString("LastOutput", IChatComponent$Serializer.componentToJson(this.lastOutput));
      }

      this.resultStats.writeStatsToNBT(var1);
   }

   public void readDataFromNBT(NBTTagCompound var1) {
      this.commandStored = var1.getString("Command");
      this.successCount = var1.getInteger("SuccessCount");
      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

      if (var1.hasKey("TrackOutput", 1)) {
         this.trackOutput = var1.getBoolean("TrackOutput");
      }

      if (var1.hasKey("LastOutput", 8) && this.trackOutput) {
         this.lastOutput = IChatComponent$Serializer.jsonToComponent(var1.getString("LastOutput"));
      }

      this.resultStats.readStatsFromNBT(var1);
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return var1 <= 2;
   }

   public void setCommand(String var1) {
      this.commandStored = var1;
      this.successCount = 0;
   }

   public String getCommand() {
      return this.commandStored;
   }

   public void trigger(World var1) {
      if (var1.isRemote) {
         this.successCount = 0;
      }

      MinecraftServer var3 = MinecraftServer.getServer();
      if (var3 != null && var3.isAnvilFileSet() && var3.isCommandBlockEnabled()) {
         ICommandManager var4 = var3.getCommandManager();

         try {
            this.lastOutput = null;
            this.successCount = var4.executeCommand(this, this.commandStored);
         } catch (Throwable var8) {
            CrashReport var6 = CrashReport.makeCrashReport(var8, "Executing command block");
            CrashReportCategory var7 = var6.makeCategory("Command to be executed");
            var7.addCrashSectionCallable("Command", new CommandBlockLogic$1(this));
            var7.addCrashSectionCallable("Name", new CommandBlockLogic$2(this));
            throw new ReportedException(var6);
         }
      } else {
         this.successCount = 0;
      }

   }

   public String getName() {
      return this.customName;
   }

   public IChatComponent getDisplayName() {
      return new ChatComponentText(this.getName());
   }

   public void setName(String var1) {
      this.customName = var1;
   }

   public void addChatMessage(IChatComponent var1) {
      if (this.trackOutput && this.getEntityWorld() != null && !this.getEntityWorld().isRemote) {
         this.lastOutput = (new ChatComponentText("[" + timestampFormat.format(new Date()) + "] ")).appendSibling(var1);
         this.updateCommand();
      }

   }

   public boolean sendCommandFeedback() {
      MinecraftServer var1 = MinecraftServer.getServer();
      return var1 == null || !var1.isAnvilFileSet() || var1.worldServers[0].getGameRules().getBoolean("commandBlockOutput");
   }

   public void setCommandStat(CommandResultStats$Type var1, int var2) {
      this.resultStats.setCommandStatScore(this, var1, var2);
   }

   public abstract void updateCommand();

   public abstract int W();

   public abstract void U(ByteBuf var1);

   public void setLastOutput(IChatComponent var1) {
      this.lastOutput = var1;
   }

   public void setTrackOutput(boolean var1) {
      this.trackOutput = var1;
   }

   public boolean shouldTrackOutput() {
      return this.trackOutput;
   }

   public boolean tryOpenEditCommandBlock(EntityPlayer var1) {
      if (!var1.capabilities.isCreativeMode) {
         return false;
      } else {
         if (var1.getEntityWorld().isRemote) {
            var1.openEditCommandBlock(this);
         }

         return true;
      }
   }

   public CommandResultStats getCommandResultStats() {
      return this.resultStats;
   }
}
