package net.minecraft.stats;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityList$EntityEggInfo;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ResourceLocation;

public class StatList {
   public static Map oneShotStats = Maps.newHashMap();
   public static List allStats = Lists.newArrayList();
   public static List generalStats = Lists.newArrayList();
   public static List itemStats = Lists.newArrayList();
   public static List objectMineStats = Lists.newArrayList();
   public static StatBase leaveGameStat = (new StatBasic("stat.leaveGame", new ChatComponentTranslation("stat.leaveGame", new Object[0]))).initIndependentStat().registerStat();
   public static StatBase m;
   public static StatBase timeSinceDeathStat;
   public static StatBase j;
   public static StatBase OI;
   public static StatBase u;
   public static StatBase b;
   public static StatBase distanceFallenStat;
   public static StatBase C;
   public static StatBase r;
   public static StatBase o;
   public static StatBase y;
   public static StatBase K;
   public static StatBase d;
   public static StatBase M;
   public static StatBase jumpStat;
   public static StatBase dropStat;
   public static StatBase damageDealtStat;
   public static StatBase damageTakenStat;
   public static StatBase deathsStat;
   public static StatBase v;
   public static StatBase animalsBredStat;
   public static StatBase S;
   public static StatBase Z;
   public static StatBase Y;
   public static StatBase G;
   public static StatBase timesTalkedToVillagerStat;
   public static StatBase timesTradedWithVillagerStat;
   public static StatBase On;
   public static StatBase L;
   public static StatBase B;
   public static StatBase w;
   public static StatBase P;
   public static StatBase N;
   public static StatBase s;
   public static StatBase V;
   public static StatBase R;
   public static StatBase Od;
   public static StatBase l;
   public static StatBase q;
   public static StatBase f;
   public static StatBase OM;
   public static StatBase t;
   public static StatBase E;
   public static StatBase U;
   public static StatBase F;
   public static StatBase i;
   public static StatBase D;
   public static final StatBase[] mineBlockStatArray;
   public static final StatBase[] objectCraftStats;
   public static final StatBase[] objectUseStats;
   public static final StatBase[] objectBreakStats;

   public static void init() {
      initMiningStats();
      initStats();
      initItemDepleteStats();
      initCraftableStats();
      AchievementList.init();
      EntityList.d();
   }

   public static void initCraftableStats() {
      HashSet var1 = Sets.newHashSet();

      for(IRecipe var3 : client.util.DecompilerRuntime.<IRecipe>asIterable(CraftingManager.getInstance().getRecipeList())) {
         if (var3.getRecipeOutput() != null) {
            var1.add(var3.getRecipeOutput().getItem());
         }
      }

      for(ItemStack var8 : client.util.DecompilerRuntime.<ItemStack>asIterable(FurnaceRecipes.instance().getSmeltingList().values())) {
         var1.add(var8.getItem());
      }

      for(Item var9 : client.util.DecompilerRuntime.<Item>asIterable(var1)) {
         if (var9 != null) {
            int var4 = Item.getIdFromItem(var9);
            String var5 = Z(var9);
            if (var5 != null) {
               objectCraftStats[var4] = (new StatCrafting("stat.craftItem.", var5, new ChatComponentTranslation("stat.craftItem", new Object[]{(new ItemStack(var9)).getChatComponent()}), var9)).registerStat();
            }
         }
      }

      x(objectCraftStats);
   }

   public static void initMiningStats() {
      for(Block var2 : client.util.DecompilerRuntime.<Block>asIterable(Block.blockRegistry)) {
         Item var3 = Item.getItemFromBlock(var2);
         if (var3 != null) {
            int var4 = Block.getIdFromBlock(var2);
            String var5 = Z(var3);
            if (var5 != null && var2.getEnableStats()) {
               mineBlockStatArray[var4] = (new StatCrafting("stat.mineBlock.", var5, new ChatComponentTranslation("stat.mineBlock", new Object[]{(new ItemStack(var2)).getChatComponent()}), var3)).registerStat();
               objectMineStats.add((StatCrafting)mineBlockStatArray[var4]);
            }
         }
      }

      x(mineBlockStatArray);
   }

   public static void initStats() {
      Iterator var1 = Item.itemRegistry.iterator();
      if (var1.hasNext()) {
         Item var2 = (Item)var1.next();
         if (var2 != null) {
            int var3 = Item.getIdFromItem(var2);
            String var4 = Z(var2);
            if (var4 != null) {
               objectUseStats[var3] = (new StatCrafting("stat.useItem.", var4, new ChatComponentTranslation("stat.useItem", new Object[]{(new ItemStack(var2)).getChatComponent()}), var2)).registerStat();
               if (!(var2 instanceof ItemBlock)) {
                  itemStats.add((StatCrafting)objectUseStats[var3]);
               }
            }
         }
      }

      x(objectUseStats);
   }

   public static void initItemDepleteStats() {
      for(Item var2 : client.util.DecompilerRuntime.<Item>asIterable(Item.itemRegistry)) {
         if (var2 != null) {
            int var3 = Item.getIdFromItem(var2);
            String var4 = Z(var2);
            if (var4 != null && var2.isDamageable()) {
               objectBreakStats[var3] = (new StatCrafting("stat.breakItem.", var4, new ChatComponentTranslation("stat.breakItem", new Object[]{(new ItemStack(var2)).getChatComponent()}), var2)).registerStat();
            }
         }
      }

      x(objectBreakStats);
   }

   public static String Z(Item var0) {
      ResourceLocation var1 = (ResourceLocation)Item.itemRegistry.getNameForObject(var0);
      return var1 != null ? var1.toString().replace(':', '.') : null;
   }

   public static void x(StatBase[] var0) {
      w(var0, Blocks.water, Blocks.flowing_water);
      w(var0, Blocks.lava, Blocks.flowing_lava);
      w(var0, Blocks.lit_pumpkin, Blocks.pumpkin);
      w(var0, Blocks.lit_furnace, Blocks.furnace);
      w(var0, Blocks.lit_redstone_ore, Blocks.redstone_ore);
      w(var0, Blocks.powered_repeater, Blocks.unpowered_repeater);
      w(var0, Blocks.powered_comparator, Blocks.unpowered_comparator);
      w(var0, Blocks.redstone_torch, Blocks.unlit_redstone_torch);
      w(var0, Blocks.lit_redstone_lamp, Blocks.redstone_lamp);
      w(var0, Blocks.double_stone_slab, Blocks.stone_slab);
      w(var0, Blocks.double_wooden_slab, Blocks.wooden_slab);
      w(var0, Blocks.double_stone_slab2, Blocks.stone_slab2);
      w(var0, Blocks.grass, Blocks.dirt);
      w(var0, Blocks.farmland, Blocks.dirt);
   }

   public static void w(StatBase[] var0, Block var1, Block var2) {
      int var4 = Block.getIdFromBlock(var1);
      int var5 = Block.getIdFromBlock(var2);
      if (var0[var4] != null && var0[var5] == null) {
         var0[var5] = var0[var4];
      } else {
         allStats.remove(var0[var4]);
         objectMineStats.remove(var0[var4]);
         generalStats.remove(var0[var4]);
         var0[var4] = var0[var5];
      }

   }

   public static StatBase getStatKillEntity(EntityList$EntityEggInfo var0) {
      String var1 = EntityList.getStringFromID(var0.spawnedID);
      return var1 == null ? null : (new StatBase("stat.killEntity." + var1, new ChatComponentTranslation("stat.entityKill", new Object[]{new ChatComponentTranslation("entity." + var1 + ".name", new Object[0])}))).registerStat();
   }

   public static StatBase getStatEntityKilledBy(EntityList$EntityEggInfo var0) {
      String var1 = EntityList.getStringFromID(var0.spawnedID);
      return var1 == null ? null : (new StatBase("stat.entityKilledBy." + var1, new ChatComponentTranslation("stat.entityKilledBy", new Object[]{new ChatComponentTranslation("entity." + var1 + ".name", new Object[0])}))).registerStat();
   }

   public static StatBase getOneShotStat(String var0) {
      return (StatBase)oneShotStats.get(var0);
   }

   static {
      m = (new StatBasic("stat.playOneMinute", new ChatComponentTranslation("stat.playOneMinute", new Object[0]), StatBase.t)).initIndependentStat().registerStat();
      timeSinceDeathStat = (new StatBasic("stat.timeSinceDeath", new ChatComponentTranslation("stat.timeSinceDeath", new Object[0]), StatBase.t)).initIndependentStat().registerStat();
      j = (new StatBasic("stat.walkOneCm", new ChatComponentTranslation("stat.walkOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      OI = (new StatBasic("stat.crouchOneCm", new ChatComponentTranslation("stat.crouchOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      u = (new StatBasic("stat.sprintOneCm", new ChatComponentTranslation("stat.sprintOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      b = (new StatBasic("stat.swimOneCm", new ChatComponentTranslation("stat.swimOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      distanceFallenStat = (new StatBasic("stat.fallOneCm", new ChatComponentTranslation("stat.fallOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      C = (new StatBasic("stat.climbOneCm", new ChatComponentTranslation("stat.climbOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      r = (new StatBasic("stat.flyOneCm", new ChatComponentTranslation("stat.flyOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      o = (new StatBasic("stat.diveOneCm", new ChatComponentTranslation("stat.diveOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      y = (new StatBasic("stat.minecartOneCm", new ChatComponentTranslation("stat.minecartOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      K = (new StatBasic("stat.boatOneCm", new ChatComponentTranslation("stat.boatOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      d = (new StatBasic("stat.pigOneCm", new ChatComponentTranslation("stat.pigOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      M = (new StatBasic("stat.horseOneCm", new ChatComponentTranslation("stat.horseOneCm", new Object[0]), StatBase.u)).initIndependentStat().registerStat();
      jumpStat = (new StatBasic("stat.jump", new ChatComponentTranslation("stat.jump", new Object[0]))).initIndependentStat().registerStat();
      dropStat = (new StatBasic("stat.drop", new ChatComponentTranslation("stat.drop", new Object[0]))).initIndependentStat().registerStat();
      damageDealtStat = (new StatBasic("stat.damageDealt", new ChatComponentTranslation("stat.damageDealt", new Object[0]), StatBase.n)).registerStat();
      damageTakenStat = (new StatBasic("stat.damageTaken", new ChatComponentTranslation("stat.damageTaken", new Object[0]), StatBase.n)).registerStat();
      deathsStat = (new StatBasic("stat.deaths", new ChatComponentTranslation("stat.deaths", new Object[0]))).registerStat();
      v = (new StatBasic("stat.mobKills", new ChatComponentTranslation("stat.mobKills", new Object[0]))).registerStat();
      animalsBredStat = (new StatBasic("stat.animalsBred", new ChatComponentTranslation("stat.animalsBred", new Object[0]))).registerStat();
      S = (new StatBasic("stat.playerKills", new ChatComponentTranslation("stat.playerKills", new Object[0]))).registerStat();
      Z = (new StatBasic("stat.fishCaught", new ChatComponentTranslation("stat.fishCaught", new Object[0]))).registerStat();
      Y = (new StatBasic("stat.junkFished", new ChatComponentTranslation("stat.junkFished", new Object[0]))).registerStat();
      G = (new StatBasic("stat.treasureFished", new ChatComponentTranslation("stat.treasureFished", new Object[0]))).registerStat();
      timesTalkedToVillagerStat = (new StatBasic("stat.talkedToVillager", new ChatComponentTranslation("stat.talkedToVillager", new Object[0]))).registerStat();
      timesTradedWithVillagerStat = (new StatBasic("stat.tradedWithVillager", new ChatComponentTranslation("stat.tradedWithVillager", new Object[0]))).registerStat();
      On = (new StatBasic("stat.cakeSlicesEaten", new ChatComponentTranslation("stat.cakeSlicesEaten", new Object[0]))).registerStat();
      L = (new StatBasic("stat.cauldronFilled", new ChatComponentTranslation("stat.cauldronFilled", new Object[0]))).registerStat();
      B = (new StatBasic("stat.cauldronUsed", new ChatComponentTranslation("stat.cauldronUsed", new Object[0]))).registerStat();
      w = (new StatBasic("stat.armorCleaned", new ChatComponentTranslation("stat.armorCleaned", new Object[0]))).registerStat();
      P = (new StatBasic("stat.bannerCleaned", new ChatComponentTranslation("stat.bannerCleaned", new Object[0]))).registerStat();
      N = (new StatBasic("stat.brewingstandInteraction", new ChatComponentTranslation("stat.brewingstandInteraction", new Object[0]))).registerStat();
      s = (new StatBasic("stat.beaconInteraction", new ChatComponentTranslation("stat.beaconInteraction", new Object[0]))).registerStat();
      V = (new StatBasic("stat.dropperInspected", new ChatComponentTranslation("stat.dropperInspected", new Object[0]))).registerStat();
      R = (new StatBasic("stat.hopperInspected", new ChatComponentTranslation("stat.hopperInspected", new Object[0]))).registerStat();
      Od = (new StatBasic("stat.dispenserInspected", new ChatComponentTranslation("stat.dispenserInspected", new Object[0]))).registerStat();
      l = (new StatBasic("stat.noteblockPlayed", new ChatComponentTranslation("stat.noteblockPlayed", new Object[0]))).registerStat();
      q = (new StatBasic("stat.noteblockTuned", new ChatComponentTranslation("stat.noteblockTuned", new Object[0]))).registerStat();
      f = (new StatBasic("stat.flowerPotted", new ChatComponentTranslation("stat.flowerPotted", new Object[0]))).registerStat();
      OM = (new StatBasic("stat.trappedChestTriggered", new ChatComponentTranslation("stat.trappedChestTriggered", new Object[0]))).registerStat();
      t = (new StatBasic("stat.enderchestOpened", new ChatComponentTranslation("stat.enderchestOpened", new Object[0]))).registerStat();
      E = (new StatBasic("stat.itemEnchanted", new ChatComponentTranslation("stat.itemEnchanted", new Object[0]))).registerStat();
      U = (new StatBasic("stat.recordPlayed", new ChatComponentTranslation("stat.recordPlayed", new Object[0]))).registerStat();
      F = (new StatBasic("stat.furnaceInteraction", new ChatComponentTranslation("stat.furnaceInteraction", new Object[0]))).registerStat();
      i = (new StatBasic("stat.craftingTableInteraction", new ChatComponentTranslation("stat.workbenchInteraction", new Object[0]))).registerStat();
      D = (new StatBasic("stat.chestOpened", new ChatComponentTranslation("stat.chestOpened", new Object[0]))).registerStat();
      mineBlockStatArray = new StatBase[4096];
      objectCraftStats = new StatBase[32000];
      objectUseStats = new StatBase[32000];
      objectBreakStats = new StatBase[32000];
   }
}
