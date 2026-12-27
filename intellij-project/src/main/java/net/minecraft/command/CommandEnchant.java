package net.minecraft.command;

import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandEnchant extends CommandBase {
   public String getCommandName() {
      return "enchant";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.enchant.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 2) {
         throw new WrongUsageException("commands.enchant.usage", new Object[0]);
      } else {
         EntityPlayerMP var4 = getPlayer(var1, var2[0]);
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, 0);

         int var5;
         try {
            var5 = parseInt(var2[1], 0);
         } catch (NumberInvalidException var13) {
            Enchantment var7 = Enchantment.getEnchantmentByLocation(var2[1]);
            if (var7 == null) {
               throw var13;
            }

            var5 = var7.effectId;
         }

         int var6 = 1;
         ItemStack var14 = ((EntityPlayer)var4).getCurrentEquippedItem();
         if (var14 == null) {
            throw new CommandException("commands.enchant.noItem", new Object[0]);
         } else {
            Enchantment var8 = Enchantment.getEnchantmentById(var5);
            if (var8 == null) {
               throw new NumberInvalidException("commands.enchant.notFound", new Object[]{var5});
            } else if (!var8.canApply(var14)) {
               throw new CommandException("commands.enchant.cantEnchant", new Object[0]);
            } else {
               if (var2.length >= 3) {
                  var6 = parseInt(var2[2], var8.P(), var8.getMaxLevel());
               }

               if (var14.hasTagCompound()) {
                  NBTTagList var9 = var14.getEnchantmentTagList();
                  if (var9 != null) {
                     int var10 = 0;
                     if (var10 < var9.tagCount()) {
                        short var11 = var9.getCompoundTagAt(var10).getShort("id");
                        if (Enchantment.getEnchantmentById(var11) != null) {
                           Enchantment var12 = Enchantment.getEnchantmentById(var11);
                           if (!var12.canApplyTogether(var8)) {
                              throw new CommandException("commands.enchant.cantCombine", new Object[]{var8.getTranslatedName(var6), var12.getTranslatedName(var9.getCompoundTagAt(var10).getShort("lvl"))});
                           }
                        }

                        ++var10;
                     }
                  }
               }

               var14.addEnchantment(var8, var6);
               notifyOperators(var1, this, "commands.enchant.success", new Object[0]);
               var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, 1);
            }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, this.getListOfPlayers()) : (var2.length == 2 ? getListOfStringsMatchingLastWord(var2, Enchantment.J()) : null);
   }

   public String[] getListOfPlayers() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 0;
   }
}
