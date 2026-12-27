package net.minecraft.command;

import com.google.common.base.Functions;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

public abstract class CommandBase implements ICommand {
   public static IAdminCommand theAdmin;

   public int getRequiredPermissionLevel() {
      return 4;
   }

   public List getCommandAliases() {
      return Collections.emptyList();
   }

   public boolean canCommandSenderUseCommand(ICommandSender var1) {
      return var1.canCommandSenderUseCommand(this.getRequiredPermissionLevel(), this.getCommandName());
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return null;
   }

   public static int parseInt(String var0) throws NumberInvalidException {
      try {
         return Integer.parseInt(var0);
      } catch (NumberFormatException var2) {
         throw new NumberInvalidException("commands.generic.num.invalid", new Object[]{var0});
      }
   }

   public static int parseInt(String var0, int var1) throws NumberInvalidException {
      return parseInt(var0, var1, Integer.MAX_VALUE);
   }

   public static int parseInt(String var0, int var1, int var2) throws NumberInvalidException {
      int var3 = parseInt(var0);
      if (var3 < var1) {
         throw new NumberInvalidException("commands.generic.num.tooSmall", new Object[]{var3, var1});
      } else if (var3 > var2) {
         throw new NumberInvalidException("commands.generic.num.tooBig", new Object[]{var3, var2});
      } else {
         return var3;
      }
   }

   public static long parseLong(String var0) throws NumberInvalidException {
      try {
         return Long.parseLong(var0);
      } catch (NumberFormatException var2) {
         throw new NumberInvalidException("commands.generic.num.invalid", new Object[]{var0});
      }
   }

   public static long parseLong(String var0, long var1, long var3) throws NumberInvalidException {
      long var5 = parseLong(var0);
      if (var5 < var1) {
         throw new NumberInvalidException("commands.generic.num.tooSmall", new Object[]{var5, var1});
      } else if (var5 > var3) {
         throw new NumberInvalidException("commands.generic.num.tooBig", new Object[]{var5, var3});
      } else {
         return var5;
      }
   }

   public static BlockPos parseBlockPos(ICommandSender var0, String[] var1, int var2, boolean var3) throws NumberInvalidException {
      BlockPos var4 = var0.getPosition();
      return new BlockPos(parseDouble((double)var4.getX(), var1[var2], -30000000, 30000000, var3), parseDouble((double)var4.getY(), var1[var2 + 1], 0, 256, false), parseDouble((double)var4.getZ(), var1[var2 + 2], -30000000, 30000000, var3));
   }

   public static double parseDouble(String var0) throws NumberInvalidException {
      try {
         double var1 = Double.parseDouble(var0);
         if (!Doubles.isFinite(var1)) {
            throw new NumberInvalidException("commands.generic.num.invalid", new Object[]{var0});
         } else {
            return var1;
         }
      } catch (NumberFormatException var3) {
         throw new NumberInvalidException("commands.generic.num.invalid", new Object[]{var0});
      }
   }

   public static double parseDouble(String var0, double var1) throws NumberInvalidException {
      return parseDouble(var0, var1, Double.MAX_VALUE);
   }

   public static double parseDouble(String var0, double var1, double var3) throws NumberInvalidException {
      double var5 = parseDouble(var0);
      if (var5 < var1) {
         throw new NumberInvalidException("commands.generic.double.tooSmall", new Object[]{var5, var1});
      } else if (var5 > var3) {
         throw new NumberInvalidException("commands.generic.double.tooBig", new Object[]{var5, var3});
      } else {
         return var5;
      }
   }

   public static boolean parseBoolean(String var0) throws CommandException {
      if (!var0.equals("true") && !var0.equals("1")) {
         if (!var0.equals("false") && !var0.equals("0")) {
            throw new CommandException("commands.generic.boolean.invalid", new Object[]{var0});
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public static EntityPlayerMP getCommandSenderAsPlayer(ICommandSender var0) throws PlayerNotFoundException {
      if (var0 instanceof EntityPlayerMP) {
         return (EntityPlayerMP)var0;
      } else {
         throw new PlayerNotFoundException("You must specify which player you wish to perform this action on.", new Object[0]);
      }
   }

   public static EntityPlayerMP getPlayer(ICommandSender var0, String var1) throws PlayerNotFoundException {
      EntityPlayerMP var2 = PlayerSelector.matchOnePlayer(var0, var1);
      if (var2 == null) {
         try {
            var2 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUUID(UUID.fromString(var1));
         } catch (IllegalArgumentException var4) {
         }
      }

      if (var2 == null) {
         var2 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(var1);
      }

      if (var2 == null) {
         throw new PlayerNotFoundException();
      } else {
         return var2;
      }
   }

   public static Entity getEntity(ICommandSender var0, String var1) throws EntityNotFoundException {
      return getEntity(var0, var1, Entity.class);
   }

   public static Entity getEntity(ICommandSender var0, String var1, Class var2) throws EntityNotFoundException {
      Object var3 = PlayerSelector.matchOneEntity(var0, var1, var2);
      MinecraftServer var4 = MinecraftServer.getServer();
      if (var3 == null) {
         var3 = var4.getConfigurationManager().getPlayerByUsername(var1);
      }

      if (var3 == null) {
         try {
            UUID var5 = UUID.fromString(var1);
            var3 = var4.getEntityFromUuid(var5);
            if (var3 == null) {
               var3 = var4.getConfigurationManager().getPlayerByUUID(var5);
            }
         } catch (IllegalArgumentException var6) {
            throw new EntityNotFoundException("commands.generic.entity.invalidUuid", new Object[0]);
         }
      }

      if (var3 != null && var2.isAssignableFrom(var3.getClass())) {
         return (Entity)var3;
      } else {
         throw new EntityNotFoundException();
      }
   }

   public static List Q(ICommandSender var0, String var1) throws EntityNotFoundException {
      return (List)(PlayerSelector.hasArguments(var1) ? PlayerSelector.matchEntities(var0, var1, Entity.class) : Lists.newArrayList(new Entity[]{getEntity(var0, var1)}));
   }

   public static String getPlayerName(ICommandSender var0, String var1) throws PlayerNotFoundException {
      try {
         return getPlayer(var0, var1).getName();
      } catch (PlayerNotFoundException var3) {
         if (PlayerSelector.hasArguments(var1)) {
            throw var3;
         } else {
            return var1;
         }
      }
   }

   public static String getEntityName(ICommandSender var0, String var1) throws EntityNotFoundException {
      try {
         return getPlayer(var0, var1).getName();
      } catch (PlayerNotFoundException var5) {
         try {
            return getEntity(var0, var1).getUniqueID().toString();
         } catch (EntityNotFoundException var4) {
            if (PlayerSelector.hasArguments(var1)) {
               throw var4;
            } else {
               return var1;
            }
         }
      }
   }

   public static IChatComponent getChatComponentFromNthArg(ICommandSender var0, String[] var1, int var2) throws CommandException, PlayerNotFoundException {
      return getChatComponentFromNthArg(var0, var1, var2, false);
   }

   public static IChatComponent getChatComponentFromNthArg(ICommandSender var0, String[] var1, int var2, boolean var3) throws PlayerNotFoundException {
      ChatComponentText var5 = new ChatComponentText("");
      if (var2 < var1.length) {
         if (var2 > var2) {
            var5.appendText(" ");
         }

         Object var7 = new ChatComponentText(var1[var2]);
         if (var3) {
            IChatComponent var8 = PlayerSelector.matchEntitiesToChatComponent(var0, var1[var2]);
            if (var8 == null) {
               if (PlayerSelector.hasArguments(var1[var2])) {
                  throw new PlayerNotFoundException();
               }
            } else {
               var7 = var8;
            }
         }

         var5.appendSibling((IChatComponent)var7);
         int var6 = var2 + 1;
      }

      return var5;
   }

   public static String buildString(String[] var0, int var1) {
      StringBuilder var3 = new StringBuilder();
      if (var1 < var0.length) {
         if (var1 > var1) {
            var3.append(" ");
         }

         String var5 = var0[var1];
         var3.append(var5);
         int var4 = var1 + 1;
      }

      return var3.toString();
   }

   public static CommandBase$CoordinateArg parseCoordinate(double var0, String var2, boolean var3) throws NumberInvalidException {
      return parseCoordinate(var0, var2, -30000000, 30000000, var3);
   }

   public static CommandBase$CoordinateArg parseCoordinate(double var0, String var2, int var3, int var4, boolean var5) throws NumberInvalidException {
      boolean var6 = var2.startsWith("~");
      if (var6 && Double.isNaN(var0)) {
         throw new NumberInvalidException("commands.generic.num.invalid", new Object[]{var0});
      } else {
         double var7 = (double)0.0F;
         if (!var6 || var2.length() > 1) {
            boolean var9 = var2.contains(".");
            if (var6) {
               var2 = var2.substring(1);
            }

            var7 += parseDouble(var2);
            if (!var9 && !var6 && var5) {
               var7 += (double)0.5F;
            }
         }

         if (var3 != 0 || var4 != 0) {
            if (var7 < (double)var3) {
               throw new NumberInvalidException("commands.generic.double.tooSmall", new Object[]{var7, var3});
            }

            if (var7 > (double)var4) {
               throw new NumberInvalidException("commands.generic.double.tooBig", new Object[]{var7, var4});
            }
         }

         return new CommandBase$CoordinateArg(var7 + (var6 ? var0 : (double)0.0F), var7, var6);
      }
   }

   public static double parseDouble(double var0, String var2, boolean var3) throws NumberInvalidException {
      return parseDouble(var0, var2, -30000000, 30000000, var3);
   }

   public static double parseDouble(double var0, String var2, int var3, int var4, boolean var5) throws NumberInvalidException {
      boolean var6 = var2.startsWith("~");
      if (var6 && Double.isNaN(var0)) {
         throw new NumberInvalidException("commands.generic.num.invalid", new Object[]{var0});
      } else {
         double var7 = var6 ? var0 : (double)0.0F;
         if (!var6 || var2.length() > 1) {
            boolean var9 = var2.contains(".");
            if (var6) {
               var2 = var2.substring(1);
            }

            var7 += parseDouble(var2);
            if (!var9 && !var6 && var5) {
               var7 += (double)0.5F;
            }
         }

         if (var3 != 0 || var4 != 0) {
            if (var7 < (double)var3) {
               throw new NumberInvalidException("commands.generic.double.tooSmall", new Object[]{var7, var3});
            }

            if (var7 > (double)var4) {
               throw new NumberInvalidException("commands.generic.double.tooBig", new Object[]{var7, var4});
            }
         }

         return var7;
      }
   }

   public static Item getItemByText(ICommandSender var0, String var1) throws NumberInvalidException {
      ResourceLocation var2 = new ResourceLocation(var1);
      Item var3 = (Item)Item.itemRegistry.getObject(var2);
      if (var3 == null) {
         throw new NumberInvalidException("commands.give.item.notFound", new Object[]{var2});
      } else {
         return var3;
      }
   }

   public static Block getBlockByText(ICommandSender var0, String var1) throws NumberInvalidException {
      ResourceLocation var2 = new ResourceLocation(var1);
      if (!Block.blockRegistry.containsKey(var2)) {
         throw new NumberInvalidException("commands.give.block.notFound", new Object[]{var2});
      } else {
         Block var3 = (Block)Block.blockRegistry.getObject(var2);
         if (var3 == null) {
            throw new NumberInvalidException("commands.give.block.notFound", new Object[]{var2});
         } else {
            return var3;
         }
      }
   }

   public static String joinNiceString(Object[] var0) {
      StringBuilder var2 = new StringBuilder();
      int var3 = 0;
      if (var3 < var0.length) {
         String var4 = var0[var3].toString();
         if (var3 > 0) {
            if (var3 == var0.length - 1) {
               var2.append(" and ");
            }

            var2.append(", ");
         }

         var2.append(var4);
         ++var3;
      }

      return var2.toString();
   }

   public static IChatComponent join(List var0) {
      ChatComponentText var2 = new ChatComponentText("");
      int var3 = 0;
      if (var3 < var0.size()) {
         if (var3 > 0) {
            if (var3 == var0.size() - 1) {
               var2.appendText(" and ");
            }

            if (var3 > 0) {
               var2.appendText(", ");
            }
         }

         var2.appendSibling((IChatComponent)var0.get(var3));
         ++var3;
      }

      return var2;
   }

   public static String joinNiceStringFromCollection(Collection var0) {
      return joinNiceString(var0.toArray(new String[var0.size()]));
   }

   public static List l(String[] var0, int var1, BlockPos var2) {
      if (var2 == null) {
         return null;
      } else {
         int var4 = var0.length - 1;
         if (var4 == var1) {
            String var5 = Integer.toString(var2.getX());
         }

         if (var4 == var1 + 1) {
            String var6 = Integer.toString(var2.getY());
         }

         if (var4 != var1 + 2) {
            return null;
         } else {
            String var7 = Integer.toString(var2.getZ());
            return Lists.newArrayList(new String[]{var7});
         }
      }
   }

   public static List J(String[] var0, int var1, BlockPos var2) {
      if (var2 == null) {
         return null;
      } else {
         int var4 = var0.length - 1;
         if (var4 == var1) {
            String var5 = Integer.toString(var2.getX());
         }

         if (var4 != var1 + 1) {
            return null;
         } else {
            String var6 = Integer.toString(var2.getZ());
            return Lists.newArrayList(new String[]{var6});
         }
      }
   }

   public static boolean doesStringStartWith(String var0, String var1) {
      return var1.regionMatches(true, 0, var0, 0, var0.length());
   }

   public static List getListOfStringsMatchingLastWord(String[] var0, String[] var1) {
      return getListOfStringsMatchingLastWord(var0, (Collection)Arrays.asList(var1));
   }

   public static List getListOfStringsMatchingLastWord(String[] var0, Collection var1) {
      String var3 = var0[var0.length - 1];
      ArrayList var4 = Lists.newArrayList();
      if (!var1.isEmpty()) {
         Iterator var5 = Iterables.transform(var1, Functions.toStringFunction()).iterator();
         if (var5.hasNext()) {
            String var6 = (String)var5.next();
            if (doesStringStartWith(var3, var6)) {
               var4.add(var6);
            }
         }

         if (var4.isEmpty()) {
            var5 = var1.iterator();
            if (var5.hasNext()) {
               Object var8 = var5.next();
               if (var8 instanceof ResourceLocation && doesStringStartWith(var3, ((ResourceLocation)var8).getResourcePath())) {
                  var4.add(String.valueOf(var8));
               }
            }
         }
      }

      return var4;
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return false;
   }

   public static void notifyOperators(ICommandSender var0, ICommand var1, String var2, Object[] var3) {
      notifyOperators(var0, var1, 0, var2, var3);
   }

   public static void notifyOperators(ICommandSender var0, ICommand var1, int var2, String var3, Object[] var4) {
      if (theAdmin != null) {
         theAdmin.notifyOperators(var0, var1, var2, var3, var4);
      }

   }

   public static void setAdminCommander(IAdminCommand var0) {
      theAdmin = var0;
   }

   public int compareTo(ICommand var1) {
      return this.getCommandName().compareTo(var1.getCommandName());
   }

   public int compareTo(Object var1) {
      return this.compareTo((ICommand)var1);
   }
}
