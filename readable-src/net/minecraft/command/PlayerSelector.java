package net.minecraft.command;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings$GameType;

public class PlayerSelector {
   public static final Pattern tokenPattern = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
   public static final Pattern intListPattern = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
   public static final Pattern keyValueListPattern = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
   public static final Set WORLD_BINDING_ARGS = Sets.newHashSet(new String[]{"x", "y", "z", "dx", "dy", "dz", "rm", "r"});

   public static EntityPlayerMP matchOnePlayer(ICommandSender var0, String var1) {
      return (EntityPlayerMP)matchOneEntity(var0, var1, EntityPlayerMP.class);
   }

   public static Entity matchOneEntity(ICommandSender var0, String var1, Class var2) {
      List var3 = matchEntities(var0, var1, var2);
      return var3.size() == 1 ? (Entity)var3.get(0) : null;
   }

   public static IChatComponent matchEntitiesToChatComponent(ICommandSender var0, String var1) {
      List var3 = matchEntities(var0, var1, Entity.class);
      if (var3.isEmpty()) {
         return null;
      } else {
         ArrayList var4 = Lists.newArrayList();
         Iterator var5 = var3.iterator();
         if (var5.hasNext()) {
            Entity var6 = (Entity)var5.next();
            var4.add(var6.getDisplayName());
         }

         return CommandBase.join(var4);
      }
   }

   public static List matchEntities(ICommandSender var0, String var1, Class var2) {
      Matcher var4 = tokenPattern.matcher(var1);
      if (var4.matches() && var0.canCommandSenderUseCommand(1, "@")) {
         Map var5 = getArgumentMap(var4.group(2));
         if (!isEntityTypeValid(var0, var5)) {
            return Collections.emptyList();
         } else {
            String var6 = var4.group(1);
            BlockPos var7 = R(var5, var0.getPosition());
            List var8 = getWorlds(var0, var5);
            ArrayList var9 = Lists.newArrayList();
            Iterator var10 = var8.iterator();
            if (var10.hasNext()) {
               World var11 = (World)var10.next();
               if (var11 != null) {
                  ArrayList var12 = Lists.newArrayList();
                  var12.addAll(i(var5, var6));
                  var12.addAll(getXpLevelPredicates(var5));
                  var12.addAll(getGamemodePredicates(var5));
                  var12.addAll(getTeamPredicates(var5));
                  var12.addAll(getScorePredicates(var5));
                  var12.addAll(getNamePredicates(var5));
                  var12.addAll(w(var5, var7));
                  var12.addAll(getRotationsPredicates(var5));
                  var9.addAll(filterResults(var5, var2, var12, var6, var11, var7));
               }
            }

            return X(var9, var5, var0, var2, var6, var7);
         }
      } else {
         return Collections.emptyList();
      }
   }

   public static List getWorlds(ICommandSender var0, Map var1) {
      ArrayList var3 = Lists.newArrayList();
      if (L(var1)) {
         var3.add(var0.getEntityWorld());
      }

      Collections.addAll(var3, MinecraftServer.getServer().worldServers);
      return var3;
   }

   public static boolean isEntityTypeValid(ICommandSender var0, Map var1) {
      String var2 = A(var1, "type");
      var2 = var2 != null && var2.startsWith("!") ? var2.substring(1) : var2;
      if (var2 != null && !EntityList.isStringValidEntityName(var2)) {
         ChatComponentTranslation var3 = new ChatComponentTranslation("commands.generic.entity.invalidType", new Object[]{var2});
         var3.getChatStyle().setColor(EnumChatFormatting.RED);
         var0.addChatMessage(var3);
         return false;
      } else {
         return true;
      }
   }

   public static List i(Map var0, String var1) {
      ArrayList var3 = Lists.newArrayList();
      String var4 = A(var0, "type");
      boolean var5 = var4 != null && var4.startsWith("!");
      if (var5) {
         var4 = var4.substring(1);
      }

      boolean var6 = !var1.equals("e");
      boolean var7 = var1.equals("r") && var4 != null;
      if ((var4 == null || !var1.equals("e")) && !var7) {
         if (!var6) {
            return var3;
         }

         var3.add(new PlayerSelector$1());
      }

      var3.add(new PlayerSelector$2(var4, var5));
      return var3;
   }

   public static List getXpLevelPredicates(Map var0) {
      ArrayList var1 = Lists.newArrayList();
      int var2 = parseIntWithDefault(var0, "lm", -1);
      int var3 = parseIntWithDefault(var0, "l", -1);
      if (var2 > -1 || var3 > -1) {
         var1.add(new PlayerSelector$3(var2, var3));
      }

      return var1;
   }

   public static List getGamemodePredicates(Map var0) {
      ArrayList var1 = Lists.newArrayList();
      int var2 = parseIntWithDefault(var0, "m", WorldSettings$GameType.NOT_SET.getID());
      if (var2 != WorldSettings$GameType.NOT_SET.getID()) {
         var1.add(new PlayerSelector$4(var2));
      }

      return var1;
   }

   public static List getTeamPredicates(Map var0) {
      ArrayList var1 = Lists.newArrayList();
      String var2 = A(var0, "team");
      boolean var3 = var2 != null && var2.startsWith("!");
      if (var3) {
         var2 = var2.substring(1);
      }

      if (var2 != null) {
         var1.add(new PlayerSelector$5(var2, var3));
      }

      return var1;
   }

   public static List getScorePredicates(Map var0) {
      ArrayList var1 = Lists.newArrayList();
      Map var2 = b(var0);
      if (var2 != null && var2.size() > 0) {
         var1.add(new PlayerSelector$6(var2));
      }

      return var1;
   }

   public static List getNamePredicates(Map var0) {
      ArrayList var1 = Lists.newArrayList();
      String var2 = A(var0, "name");
      boolean var3 = var2 != null && var2.startsWith("!");
      if (var3) {
         var2 = var2.substring(1);
      }

      if (var2 != null) {
         var1.add(new PlayerSelector$7(var2, var3));
      }

      return var1;
   }

   public static List w(Map var0, BlockPos var1) {
      ArrayList var2 = Lists.newArrayList();
      int var3 = parseIntWithDefault(var0, "rm", -1);
      int var4 = parseIntWithDefault(var0, "r", -1);
      if (var1 != null && (var3 >= 0 || var4 >= 0)) {
         int var5 = var3 * var3;
         int var6 = var4 * var4;
         var2.add(new PlayerSelector$8(var1, var3, var5, var4, var6));
      }

      return var2;
   }

   public static List getRotationsPredicates(Map var0) {
      ArrayList var1 = Lists.newArrayList();
      if (var0.containsKey("rym") || var0.containsKey("ry")) {
         int var2 = M(parseIntWithDefault(var0, "rym", 0));
         int var3 = M(parseIntWithDefault(var0, "ry", 359));
         var1.add(new PlayerSelector$9(var2, var3));
      }

      if (var0.containsKey("rxm") || var0.containsKey("rx")) {
         int var4 = M(parseIntWithDefault(var0, "rxm", 0));
         int var5 = M(parseIntWithDefault(var0, "rx", 359));
         var1.add(new PlayerSelector$10(var4, var5));
      }

      return var1;
   }

   public static List filterResults(Map var0, Class var1, List var2, String var3, World var4, BlockPos var5) {
      ArrayList var7 = Lists.newArrayList();
      String var8 = A(var0, "type");
      var8 = var8 != null && var8.startsWith("!") ? var8.substring(1) : var8;
      boolean var9 = !var3.equals("e");
      boolean var10 = var3.equals("r") && var8 != null;
      int var11 = parseIntWithDefault(var0, "dx", 0);
      int var12 = parseIntWithDefault(var0, "dy", 0);
      int var13 = parseIntWithDefault(var0, "dz", 0);
      int var14 = parseIntWithDefault(var0, "r", -1);
      Predicate var15 = Predicates.and(var2);
      Predicate var16 = Predicates.and(EntitySelectors.selectAnything, var15);
      if (var5 != null) {
         int var17 = var4.playerEntities.size();
         int var18 = var4.loadedEntityList.size();
         boolean var19 = var17 < var18 / 16;
         if (!var0.containsKey("dx") && !var0.containsKey("dy") && !var0.containsKey("dz")) {
            if (var14 >= 0) {
               AxisAlignedBB var20 = new AxisAlignedBB((double)(var5.getX() - var14), (double)(var5.getY() - var14), (double)(var5.getZ() - var14), (double)(var5.getX() + var14 + 1), (double)(var5.getY() + var14 + 1), (double)(var5.getZ() + var14 + 1));
               if (var9 && var19 && !var10) {
                  var7.addAll(var4.getPlayers(var1, var16));
               }

               var7.addAll(var4.getEntitiesWithinAABB(var1, var20, var16));
            }

            if (var3.equals("a")) {
               var7.addAll(var4.getPlayers(var1, var15));
            }

            if (!var3.equals("p") && (!var3.equals("r") || var10)) {
               var7.addAll(var4.getEntities(var1, var16));
            }

            var7.addAll(var4.getPlayers(var1, var16));
         }

         AxisAlignedBB var23 = q(var5, var11, var12, var13);
         if (var9 && var19 && !var10) {
            PlayerSelector$11 var21 = new PlayerSelector$11(var23);
            var7.addAll(var4.getPlayers(var1, Predicates.and(var16, var21)));
         }

         var7.addAll(var4.getEntitiesWithinAABB(var1, var23, var16));
      }

      if (var3.equals("a")) {
         var7.addAll(var4.getPlayers(var1, var15));
      }

      if (!var3.equals("p") && (!var3.equals("r") || var10)) {
         var7.addAll(var4.getEntities(var1, var16));
      }

      var7.addAll(var4.getPlayers(var1, var16));
      return var7;
   }

   public static List X(List var0, Map var1, ICommandSender var2, Class var3, String var4, BlockPos var5) {
      int var7;
      label43: {
         var7 = parseIntWithDefault(var1, "c", !var4.equals("a") && !var4.equals("e") ? 1 : 0);
         if (!var4.equals("p") && !var4.equals("a") && !var4.equals("e")) {
            if (!var4.equals("r")) {
               break label43;
            }

            Collections.shuffle((List)var0);
         }

         if (var5 != null) {
            Collections.sort((List)var0, new PlayerSelector$12(var5));
         }
      }

      Entity var8 = var2.getCommandSenderEntity();
      if (var8 != null && var3.isAssignableFrom(var8.getClass()) && var7 == 1 && ((List)var0).contains(var8) && !"r".equals(var4)) {
         var0 = Lists.newArrayList(new Entity[]{var8});
      }

      if (var7 != 0) {
         if (var7 < 0) {
            Collections.reverse((List)var0);
         }

         var0 = ((List)var0).subList(0, Math.min(Math.abs(var7), ((List)var0).size()));
      }

      return (List)var0;
   }

   public static AxisAlignedBB q(BlockPos var0, int var1, int var2, int var3) {
      boolean var4 = var1 < 0;
      boolean var5 = var2 < 0;
      boolean var6 = var3 < 0;
      int var7 = var0.getX() + (var4 ? var1 : 0);
      int var8 = var0.getY() + (var5 ? var2 : 0);
      int var9 = var0.getZ() + (var6 ? var3 : 0);
      int var10 = var0.getX() + (var4 ? 0 : var1) + 1;
      int var11 = var0.getY() + (var5 ? 0 : var2) + 1;
      int var12 = var0.getZ() + (var6 ? 0 : var3) + 1;
      return new AxisAlignedBB((double)var7, (double)var8, (double)var9, (double)var10, (double)var11, (double)var12);
   }

   public static int M(int var0) {
      var0 %= 360;
      if (var0 >= 160) {
         var0 -= 360;
      }

      if (var0 < 0) {
         var0 += 360;
      }

      return var0;
   }

   public static BlockPos R(Map var0, BlockPos var1) {
      return new BlockPos(parseIntWithDefault(var0, "x", var1.getX()), parseIntWithDefault(var0, "y", var1.getY()), parseIntWithDefault(var0, "z", var1.getZ()));
   }

   public static boolean L(Map var0) {
      Iterator var2 = WORLD_BINDING_ARGS.iterator();
      if (var2.hasNext()) {
         String var3 = (String)var2.next();
         if (var0.containsKey(var3)) {
            return true;
         }
      }

      return false;
   }

   public static int parseIntWithDefault(Map var0, String var1, int var2) {
      return var0.containsKey(var1) ? MathHelper.parseIntWithDefault((String)var0.get(var1), var2) : var2;
   }

   public static String A(Map var0, String var1) {
      return (String)var0.get(var1);
   }

   public static Map b(Map var0) {
      HashMap var2 = Maps.newHashMap();
      Iterator var3 = var0.keySet().iterator();
      if (var3.hasNext()) {
         String var4 = (String)var3.next();
         if (var4.startsWith("score_") && var4.length() > "score_".length()) {
            var2.put(var4.substring("score_".length()), MathHelper.parseIntWithDefault((String)var0.get(var4), 1));
         }
      }

      return var2;
   }

   public static boolean matchesMultiplePlayers(String var0) {
      Matcher var1 = tokenPattern.matcher(var0);
      if (!var1.matches()) {
         return false;
      } else {
         Map var2 = getArgumentMap(var1.group(2));
         String var3 = var1.group(1);
         int var4 = !"a".equals(var3) && !"e".equals(var3) ? 1 : 0;
         return parseIntWithDefault(var2, "c", var4) != 1;
      }
   }

   public static boolean hasArguments(String var0) {
      return tokenPattern.matcher(var0).matches();
   }

   public static Map getArgumentMap(String var0) {
      HashMap var2 = Maps.newHashMap();
      if (var0 == null) {
         return var2;
      } else {
         int var3 = 0;
         int var4 = -1;
         Matcher var5 = intListPattern.matcher(var0);
         if (var5.find()) {
            String var6 = null;
            switch (var3++) {
               case 0 -> var6 = "x";
               case 1 -> var6 = "y";
               case 2 -> var6 = "z";
               case 3 -> var6 = "r";
            }

            if (var6 != null && var5.group(1).length() > 0) {
               var2.put(var6, var5.group(1));
            }

            var4 = var5.end();
         }

         if (var4 < var0.length()) {
            var5 = keyValueListPattern.matcher(var4 == -1 ? var0 : var0.substring(var4));
            if (var5.find()) {
               var2.put(var5.group(1), var5.group(2));
            }
         }

         return var2;
      }
   }
}
