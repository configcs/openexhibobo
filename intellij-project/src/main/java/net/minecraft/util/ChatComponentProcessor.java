package net.minecraft.util;

import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.command.EntityNotFoundException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.Entity;

public class ChatComponentProcessor {
   public static IChatComponent processComponent(ICommandSender var0, IChatComponent var1, Entity var2) throws CommandException {
      Object var4 = null;
      if (var1 instanceof ChatComponentScore var5) {
         String var6 = var5.getName();
         if (PlayerSelector.hasArguments(var6)) {
            List var7 = PlayerSelector.matchEntities(var0, var6, Entity.class);
            if (var7.size() != 1) {
               throw new EntityNotFoundException();
            }

            var6 = ((Entity)var7.get(0)).getName();
         }

         var4 = var2 != null && var6.equals("*") ? new ChatComponentScore(var2.getName(), var5.getObjective()) : new ChatComponentScore(var6, var5.getObjective());
         ((ChatComponentScore)var4).setValue(var5.getUnformattedTextForChat());
      } else if (var1 instanceof ChatComponentSelector) {
         String var9 = ((ChatComponentSelector)var1).S();
         var4 = PlayerSelector.matchEntitiesToChatComponent(var0, var9);
         if (var4 == null) {
            var4 = new ChatComponentText("");
         }
      } else if (var1 instanceof ChatComponentText) {
         var4 = new ChatComponentText(((ChatComponentText)var1).e());
      } else {
         if (!(var1 instanceof ChatComponentTranslation)) {
            return var1;
         }

         Object[] var10 = ((ChatComponentTranslation)var1).getFormatArgs();

         for(int var12 = 0; var12 < var10.length; ++var12) {
            Object var14 = var10[var12];
            if (var14 instanceof IChatComponent) {
               var10[var12] = processComponent(var0, (IChatComponent)var14, var2);
            }
         }

         var4 = new ChatComponentTranslation(((ChatComponentTranslation)var1).getKey(), var10);
      }

      ChatStyle var11 = var1.getChatStyle();
      if (var11 != null) {
         ((IChatComponent)var4).setChatStyle(var11.createShallowCopy());
      }

      for(IChatComponent var15 : client.util.DecompilerRuntime.<IChatComponent>asIterable(var1.getSiblings())) {
         ((IChatComponent)var4).appendSibling(processComponent(var0, var15, var2));
      }

      return (IChatComponent)var4;
   }
}
