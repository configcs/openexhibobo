package net.minecraft.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandHandler implements ICommandManager {
   public static final Logger logger = LogManager.getLogger();
   public final Map commandMap = Maps.newHashMap();
   public final Set commandSet = Sets.newHashSet();

   public int executeCommand(ICommandSender var1, String var2) {
      var2 = var2.trim();
      if (var2.startsWith("/")) {
         var2 = var2.substring(1);
      }

      String[] var4 = var2.split(" ");
      String var5 = var4[0];
      var4 = dropFirstString(var4);
      ICommand var6 = (ICommand)this.commandMap.get(var5);
      int var7 = this.getUsernameIndex(var6, var4);
      int var8 = 0;
      if (var6 == null) {
         ChatComponentTranslation var9 = new ChatComponentTranslation("commands.generic.notFound", new Object[0]);
         var9.getChatStyle().setColor(EnumChatFormatting.RED);
         var1.addChatMessage(var9);
      }

      label28: {
         if (var6.canCommandSenderUseCommand(var1)) {
            if (var7 > -1) {
               List var15 = PlayerSelector.matchEntities(var1, var4[var7], Entity.class);
               String var10 = var4[var7];
               var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, var15.size());
               Iterator var11 = var15.iterator();
               if (var11.hasNext()) {
                  Entity var12 = (Entity)var11.next();
                  var4[var7] = var12.getUniqueID().toString();
                  if (this.tryExecute(var1, var4, var6, var2)) {
                     ++var8;
                  }
               }

               var4[var7] = var10;
            }

            var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, 1);
            if (!this.tryExecute(var1, var4, var6, var2)) {
               break label28;
            }

            ++var8;
         }

         ChatComponentTranslation var16 = new ChatComponentTranslation("commands.generic.permission", new Object[0]);
         var16.getChatStyle().setColor(EnumChatFormatting.RED);
         var1.addChatMessage(var16);
      }

      var1.setCommandStat(CommandResultStats$Type.SUCCESS_COUNT, var8);
      return var8;
   }

   public boolean tryExecute(ICommandSender var1, String[] var2, ICommand var3, String var4) {
      try {
         var3.processCommand(var1, var2);
         return true;
      } catch (WrongUsageException var7) {
         ChatComponentTranslation var11 = new ChatComponentTranslation("commands.generic.usage", new Object[]{new ChatComponentTranslation(var7.getMessage(), var7.getErrorObjects())});
         var11.getChatStyle().setColor(EnumChatFormatting.RED);
         var1.addChatMessage(var11);
      } catch (CommandException var8) {
         ChatComponentTranslation var10 = new ChatComponentTranslation(var8.getMessage(), var8.getErrorObjects());
         var10.getChatStyle().setColor(EnumChatFormatting.RED);
         var1.addChatMessage(var10);
      } catch (Throwable var9) {
         ChatComponentTranslation var6 = new ChatComponentTranslation("commands.generic.exception", new Object[0]);
         var6.getChatStyle().setColor(EnumChatFormatting.RED);
         var1.addChatMessage(var6);
         logger.warn("Couldn't process command: '" + var4 + "'");
      }

      return false;
   }

   public ICommand registerCommand(ICommand var1) {
      this.commandMap.put(var1.getCommandName(), var1);
      this.commandSet.add(var1);
      Iterator var3 = var1.getCommandAliases().iterator();
      if (var3.hasNext()) {
         String var4 = (String)var3.next();
         ICommand var5 = (ICommand)this.commandMap.get(var4);
         if (var5 == null || !var5.getCommandName().equals(var4)) {
            this.commandMap.put(var4, var1);
         }
      }

      return var1;
   }

   public static String[] dropFirstString(String[] var0) {
      String[] var1 = new String[var0.length - 1];
      System.arraycopy(var0, 1, var1, 0, var0.length - 1);
      return var1;
   }

   public List getTabCompletionOptions(ICommandSender var1, String var2, BlockPos var3) {
      String[] var5 = var2.split(" ", -1);
      String var6 = var5[0];
      if (var5.length == 1) {
         ArrayList var10 = Lists.newArrayList();
         Iterator var8 = this.commandMap.entrySet().iterator();
         if (var8.hasNext()) {
            Map.Entry var9 = (Map.Entry)var8.next();
            if (CommandBase.doesStringStartWith(var6, (String)var9.getKey()) && ((ICommand)var9.getValue()).canCommandSenderUseCommand(var1)) {
               var10.add((String)var9.getKey());
            }
         }

         return var10;
      } else {
         if (var5.length > 1) {
            ICommand var7 = (ICommand)this.commandMap.get(var6);
            if (var7 != null && var7.canCommandSenderUseCommand(var1)) {
               return var7.addTabCompletionOptions(var1, dropFirstString(var5), var3);
            }
         }

         return null;
      }
   }

   public List getPossibleCommands(ICommandSender var1) {
      ArrayList var3 = Lists.newArrayList();
      Iterator var4 = this.commandSet.iterator();
      if (var4.hasNext()) {
         ICommand var5 = (ICommand)var4.next();
         if (var5.canCommandSenderUseCommand(var1)) {
            var3.add(var5);
         }
      }

      return var3;
   }

   public Map getCommands() {
      return this.commandMap;
   }

   public int getUsernameIndex(ICommand var1, String[] var2) {
      if (var1 == null) {
         return -1;
      } else {
         int var4 = 0;
         if (var4 < var2.length) {
            if (var1.isUsernameIndex(var2, var4) && PlayerSelector.matchesMultiplePlayers(var2[var4])) {
               return var4;
            }

            ++var4;
         }

         return -1;
      }
   }
}
