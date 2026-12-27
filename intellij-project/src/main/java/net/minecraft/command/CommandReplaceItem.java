package net.minecraft.command;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandReplaceItem extends CommandBase {
   public static final Map SHORTCUTS = Maps.newHashMap();

   public String getCommandName() {
      return "replaceitem";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.replaceitem.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 1) {
         throw new WrongUsageException("commands.replaceitem.usage", new Object[0]);
      } else {
         if (var2[0].equals("entity")) {
            boolean var4 = false;
         }

         if (!var2[0].equals("block")) {
            throw new WrongUsageException("commands.replaceitem.usage", new Object[0]);
         } else {
            boolean var17 = true;
            if (var17) {
               if (var2.length < 6) {
                  throw new WrongUsageException("commands.replaceitem.block.usage", new Object[0]);
               }

               boolean var5 = true;
            }

            if (var2.length < 4) {
               throw new WrongUsageException("commands.replaceitem.entity.usage", new Object[0]);
            } else {
               int var18 = 2;
               int var6 = this.getSlotForShortcut(var2[var18++]);

               Item var7;
               try {
                  var7 = getItemByText(var1, var2[var18]);
               } catch (NumberInvalidException var16) {
                  if (Block.getBlockFromName(var2[var18]) != Blocks.air) {
                     throw var16;
                  }

                  var7 = null;
               }

               ++var18;
               int var8 = var2.length > var18 ? parseInt(var2[var18++], 1, 64) : 1;
               int var9 = var2.length > var18 ? parseInt(var2[var18++]) : 0;
               ItemStack var10 = new ItemStack(var7, var8, var9);
               if (var2.length > var18) {
                  String var11 = getChatComponentFromNthArg(var1, var2, var18).getUnformattedText();

                  try {
                     var10.setTagCompound(JsonToNBT.getTagFromJson(var11));
                  } catch (NBTException var15) {
                     throw new CommandException("commands.replaceitem.tagError", new Object[]{var15.getMessage()});
                  }
               }

               if (var10.getItem() == null) {
                  var10 = null;
               }

               if (var17) {
                  var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, 0);
                  BlockPos var21 = parseBlockPos(var1, var2, 1, false);
                  World var12 = var1.getEntityWorld();
                  TileEntity var13 = var12.getTileEntity(var21);
                  if (var13 == null || !(var13 instanceof IInventory)) {
                     throw new CommandException("commands.replaceitem.noContainer", new Object[]{var21.getX(), var21.getY(), var21.getZ()});
                  }

                  IInventory var14 = (IInventory)var13;
                  if (var6 >= 0 && var6 < var14.getSizeInventory()) {
                     var14.setInventorySlotContents(var6, var10);
                  }
               }

               Entity var22 = getEntity(var1, var2[1]);
               var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, 0);
               if (var22 instanceof EntityPlayer) {
                  ((EntityPlayer)var22).inventoryContainer.detectAndSendChanges();
               }

               if (!var22.replaceItemInInventory(var6, var10)) {
                  throw new CommandException("commands.replaceitem.failed", new Object[]{var6, var8, var10 == null ? "Air" : var10.getChatComponent()});
               } else {
                  if (var22 instanceof EntityPlayer) {
                     ((EntityPlayer)var22).inventoryContainer.detectAndSendChanges();
                  }

                  var1.setCommandStat(CommandResultStats$Type.AFFECTED_ITEMS, var8);
                  notifyOperators(var1, this, "commands.replaceitem.success", new Object[]{var6, var8, var10 == null ? "Air" : var10.getChatComponent()});
               }
            }
         }
      }
   }

   public int getSlotForShortcut(String var1) throws CommandException {
      if (!SHORTCUTS.containsKey(var1)) {
         throw new CommandException("commands.generic.parameter.invalid", new Object[]{var1});
      } else {
         return (Integer)SHORTCUTS.get(var1);
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, new String[]{"entity", "block"}) : (var2.length == 2 && var2[0].equals("entity") ? getListOfStringsMatchingLastWord(var2, this.getUsernames()) : (var2.length >= 2 && var2.length <= 4 && var2[0].equals("block") ? l(var2, 1, var3) : ((var2.length != 3 || !var2[0].equals("entity")) && (var2.length != 5 || !var2[0].equals("block")) ? (var2.length == 4 && var2[0].equals("entity") || var2.length == 6 && var2[0].equals("block") ? getListOfStringsMatchingLastWord(var2, Item.itemRegistry.getKeys()) : null) : getListOfStringsMatchingLastWord(var2, SHORTCUTS.keySet()))));
   }

   public String[] getUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var1.length > 0 && var1[0].equals("entity") && var2 == 1;
   }

   static {
      for(int var6 = 0; var6 < 54; ++var6) {
         SHORTCUTS.put("slot.container." + var6, var6);
      }

      for(int var7 = 0; var7 < 9; ++var7) {
         SHORTCUTS.put("slot.hotbar." + var7, var7);
      }

      for(int var8 = 0; var8 < 27; ++var8) {
         SHORTCUTS.put("slot.inventory." + var8, 9 + var8);
      }

      for(int var9 = 0; var9 < 27; ++var9) {
         SHORTCUTS.put("slot.enderchest." + var9, 200 + var9);
      }

      for(int var10 = 0; var10 < 8; ++var10) {
         SHORTCUTS.put("slot.villager." + var10, 300 + var10);
      }

      for(int var11 = 0; var11 < 15; ++var11) {
         SHORTCUTS.put("slot.horse." + var11, 500 + var11);
      }

      SHORTCUTS.put("slot.weapon", 99);
      SHORTCUTS.put("slot.armor.head", 103);
      SHORTCUTS.put("slot.armor.chest", 102);
      SHORTCUTS.put("slot.armor.legs", 101);
      SHORTCUTS.put("slot.armor.feet", 100);
      SHORTCUTS.put("slot.horse.saddle", 400);
      SHORTCUTS.put("slot.horse.armor", 401);
      SHORTCUTS.put("slot.horse.chest", 499);
   }
}
