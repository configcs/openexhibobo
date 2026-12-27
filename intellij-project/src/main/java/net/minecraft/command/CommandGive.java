package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandGive extends CommandBase {
   public String getCommandName() {
      return "give";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.give.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 2) {
         throw new WrongUsageException("commands.give.usage", new Object[0]);
      } else {
         EntityPlayerMP var4 = getPlayer(var1, var2[0]);
         Item var5 = getItemByText(var1, var2[1]);
         int var6 = var2.length >= 3 ? parseInt(var2[2], 1, 64) : 1;
         int var7 = var2.length >= 4 ? parseInt(var2[3]) : 0;
         ItemStack var8 = new ItemStack(var5, var6, var7);
         if (var2.length >= 5) {
            String var9 = getChatComponentFromNthArg(var1, var2, 4).getUnformattedText();

            try {
               var8.setTagCompound(JsonToNBT.getTagFromJson(var9));
            } catch (NBTException var11) {
               throw new CommandException("commands.give.tagError", new Object[]{var11.getMessage()});
            }
         }

         boolean var12 = var4.inventory.addItemStackToInventory(var8);
         if (var12) {
            var4.worldObj.playSoundAtEntity(var4, "random.pop", 0.2F, ((((EntityPlayer)var4).getRNG().nextFloat() - ((EntityPlayer)var4).getRNG().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            var4.inventoryContainer.detectAndSendChanges();
         }

         if (var12 && var8.stackSize <= 0) {
            var8.stackSize = 1;
            var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, var6);
            EntityItem var10 = ((EntityPlayer)var4).dropPlayerItemWithRandomChoice(var8, false);
            if (var10 != null) {
               var10.H();
            }
         }

         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, var6 - var8.stackSize);
         EntityItem var13 = ((EntityPlayer)var4).dropPlayerItemWithRandomChoice(var8, false);
         if (var13 != null) {
            var13.setNoPickupDelay();
            var13.setOwner(((EntityPlayer)var4).getName());
         }

         notifyOperators(var1, this, "commands.give.success", new Object[]{var8.getChatComponent(), var6, ((EntityPlayer)var4).getName()});
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, this.getPlayers()) : (var2.length == 2 ? getListOfStringsMatchingLastWord(var2, Item.itemRegistry.getKeys()) : null);
   }

   public String[] getPlayers() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 0;
   }
}
