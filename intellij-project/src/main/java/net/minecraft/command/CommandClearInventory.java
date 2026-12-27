package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;

public class CommandClearInventory extends CommandBase {
   public String getCommandName() {
      return "clear";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.clear.usage";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      EntityPlayerMP var4 = var2.length == 0 ? getCommandSenderAsPlayer(var1) : getPlayer(var1, var2[0]);
      Item var5 = var2.length >= 2 ? getItemByText(var1, var2[1]) : null;
      int var6 = var2.length >= 3 ? parseInt(var2[2], -1) : -1;
      int var7 = var2.length >= 4 ? parseInt(var2[3], -1) : -1;
      NBTTagCompound var8 = null;
      if (var2.length >= 5) {
         try {
            var8 = JsonToNBT.getTagFromJson(buildString(var2, 4));
         } catch (NBTException var10) {
            throw new CommandException("commands.clear.tagError", new Object[]{var10.getMessage()});
         }
      }

      if (var2.length >= 2 && var5 == null) {
         throw new CommandException("commands.clear.failure", new Object[]{var4.getName()});
      } else {
         int var9 = var4.inventory.clearMatchingItems(var5, var6, var7, var8);
         var4.inventoryContainer.detectAndSendChanges();
         if (!var4.capabilities.isCreativeMode) {
            var4.updateHeldItem();
         }

         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, var9);
         if (var9 == 0) {
            throw new CommandException("commands.clear.failure", new Object[]{var4.getName()});
         } else {
            if (var7 == 0) {
               var1.addChatMessage(new ChatComponentTranslation("commands.clear.testing", new Object[]{var4.getName(), var9}));
            }

            notifyOperators(var1, this, "commands.clear.success", new Object[]{var4.getName(), var9});
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, this.I()) : (var2.length == 2 ? getListOfStringsMatchingLastWord(var2, Item.itemRegistry.getKeys()) : null);
   }

   public String[] I() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 0;
   }
}
