package net.minecraft.stats;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonSerializableSet;

public class AchievementList {
   public static int minDisplayColumn;
   public static int minDisplayRow;
   public static int maxDisplayColumn;
   public static int maxDisplayRow;
   public static List achievementList = Lists.newArrayList();
   public static Achievement openInventory;
   public static Achievement mineWood;
   public static Achievement X;
   public static Achievement y;
   public static Achievement h;
   public static Achievement z;
   public static Achievement U;
   public static Achievement R;
   public static Achievement H;
   public static Achievement q;
   public static Achievement F;
   public static Achievement onARail;
   public static Achievement c;
   public static Achievement killEnemy;
   public static Achievement p;
   public static Achievement flyPig;
   public static Achievement snipeSkeleton;
   public static Achievement O;
   public static Achievement diamondsToYou;
   public static Achievement g;
   public static Achievement ghast;
   public static Achievement w;
   public static Achievement potion;
   public static Achievement K;
   public static Achievement P;
   public static Achievement v;
   public static Achievement overkill;
   public static Achievement I;
   public static Achievement breedCow;
   public static Achievement spawnWither;
   public static Achievement killWither;
   public static Achievement fullBeacon;
   public static Achievement exploreAllBiomes;
   public static Achievement j;

   public static void init() {
   }

   static {
      openInventory = (new Achievement("achievement.openInventory", "openInventory", 0, 0, Items.book, (Achievement)null)).xAlt().registerStat();
      mineWood = (new Achievement("achievement.mineWood", "mineWood", 2, 1, Blocks.log, openInventory)).registerStat();
      X = (new Achievement("achievement.buildWorkBench", "buildWorkBench", 4, -1, Blocks.crafting_table, mineWood)).registerStat();
      y = (new Achievement("achievement.buildPickaxe", "buildPickaxe", 4, 2, Items.wooden_pickaxe, X)).registerStat();
      h = (new Achievement("achievement.buildFurnace", "buildFurnace", 3, 4, Blocks.furnace, y)).registerStat();
      z = (new Achievement("achievement.acquireIron", "acquireIron", 1, 4, Items.iron_ingot, h)).registerStat();
      U = (new Achievement("achievement.buildHoe", "buildHoe", 2, -3, Items.wooden_hoe, X)).registerStat();
      R = (new Achievement("achievement.makeBread", "makeBread", -1, -3, Items.bread, U)).registerStat();
      H = (new Achievement("achievement.bakeCake", "bakeCake", 0, -5, Items.cake, U)).registerStat();
      q = (new Achievement("achievement.buildBetterPickaxe", "buildBetterPickaxe", 6, 2, Items.stone_pickaxe, y)).registerStat();
      F = (new Achievement("achievement.cookFish", "cookFish", 2, 6, Items.cooked_fish, h)).registerStat();
      onARail = (new Achievement("achievement.onARail", "onARail", 2, 3, Blocks.rail, z)).setSpecial().registerStat();
      c = (new Achievement("achievement.buildSword", "buildSword", 6, -1, Items.wooden_sword, X)).registerStat();
      killEnemy = (new Achievement("achievement.killEnemy", "killEnemy", 8, -1, Items.bone, c)).registerStat();
      p = (new Achievement("achievement.killCow", "killCow", 7, -3, Items.leather, c)).registerStat();
      flyPig = (new Achievement("achievement.flyPig", "flyPig", 9, -3, Items.saddle, p)).setSpecial().registerStat();
      snipeSkeleton = (new Achievement("achievement.snipeSkeleton", "snipeSkeleton", 7, 0, Items.bow, killEnemy)).setSpecial().registerStat();
      O = (new Achievement("achievement.diamonds", "diamonds", -1, 5, Blocks.diamond_ore, z)).registerStat();
      diamondsToYou = (new Achievement("achievement.diamondsToYou", "diamondsToYou", -1, 2, Items.diamond, O)).registerStat();
      g = (new Achievement("achievement.portal", "portal", -1, 7, Blocks.obsidian, O)).registerStat();
      ghast = (new Achievement("achievement.ghast", "ghast", -4, 8, Items.ghast_tear, g)).setSpecial().registerStat();
      w = (new Achievement("achievement.blazeRod", "blazeRod", 0, 9, Items.blaze_rod, g)).registerStat();
      potion = (new Achievement("achievement.potion", "potion", 2, 8, Items.potionitem, w)).registerStat();
      K = (new Achievement("achievement.theEnd", "theEnd", 3, 10, Items.ender_eye, w)).setSpecial().registerStat();
      P = (new Achievement("achievement.theEnd2", "theEnd2", 4, 13, Blocks.dragon_egg, K)).setSpecial().registerStat();
      v = (new Achievement("achievement.enchantments", "enchantments", -4, 4, Blocks.enchanting_table, O)).registerStat();
      overkill = (new Achievement("achievement.overkill", "overkill", -4, 1, Items.diamond_sword, v)).setSpecial().registerStat();
      I = (new Achievement("achievement.bookcase", "bookcase", -3, 6, Blocks.bookshelf, v)).registerStat();
      breedCow = (new Achievement("achievement.breedCow", "breedCow", 7, -5, Items.wheat, p)).registerStat();
      spawnWither = (new Achievement("achievement.spawnWither", "spawnWither", 7, 12, new ItemStack(Items.skull, 1, 1), P)).registerStat();
      killWither = (new Achievement("achievement.killWither", "killWither", 7, 10, Items.nether_star, spawnWither)).registerStat();
      fullBeacon = (new Achievement("achievement.fullBeacon", "fullBeacon", 7, 8, Blocks.beacon, killWither)).setSpecial().registerStat();
      exploreAllBiomes = (new Achievement("achievement.exploreAllBiomes", "exploreAllBiomes", 4, 8, Items.diamond_boots, K)).r(JsonSerializableSet.class).setSpecial().registerStat();
      j = (new Achievement("achievement.overpowered", "overpowered", 6, 4, new ItemStack(Items.golden_apple, 1, 1), q)).setSpecial().registerStat();
   }
}
