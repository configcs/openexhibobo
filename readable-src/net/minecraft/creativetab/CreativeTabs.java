package net.minecraft.creativetab;

import java.util.List;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public abstract class CreativeTabs {
   public static final CreativeTabs[] creativeTabArray = new CreativeTabs[12];
   public static final CreativeTabs tabBlock = new CreativeTabs$1(0, "buildingBlocks");
   public static final CreativeTabs tabDecorations = new CreativeTabs$2(1, "decorations");
   public static final CreativeTabs tabRedstone = new CreativeTabs$3(2, "redstone");
   public static final CreativeTabs tabTransport = new CreativeTabs$4(3, "transportation");
   public static final CreativeTabs tabMisc;
   public static final CreativeTabs tabAllSearch;
   public static final CreativeTabs tabFood;
   public static final CreativeTabs tabTools;
   public static final CreativeTabs tabCombat;
   public static final CreativeTabs tabBrewing;
   public static final CreativeTabs tabMaterials;
   public static final CreativeTabs tabInventory;
   public final int tabIndex;
   public final String Y;
   public String theTexture = "items.png";
   public boolean b = true;
   public boolean r = true;
   public EnumEnchantmentType[] enchantmentTypes;
   public ItemStack iconItemStack;

   public CreativeTabs(int var1, String var2) {
      this.tabIndex = var1;
      this.Y = var2;
      creativeTabArray[var1] = this;
   }

   public int getTabIndex() {
      return this.tabIndex;
   }

   public String z() {
      return this.Y;
   }

   public String getTranslatedTabLabel() {
      return "itemGroup." + this.z();
   }

   public ItemStack getIconItemStack() {
      if (this.iconItemStack == null) {
         this.iconItemStack = new ItemStack(this.getTabIconItem(), 1, this.getIconItemDamage());
      }

      return this.iconItemStack;
   }

   public abstract Item getTabIconItem();

   public int getIconItemDamage() {
      return 0;
   }

   public String getBackgroundImageName() {
      return this.theTexture;
   }

   public CreativeTabs setBackgroundImageName(String var1) {
      this.theTexture = var1;
      return this;
   }

   public boolean G() {
      return this.r;
   }

   public CreativeTabs n() {
      this.r = false;
      return this;
   }

   public boolean Y() {
      return this.b;
   }

   public CreativeTabs G2() {
      this.b = false;
      return this;
   }

   public int getTabColumn() {
      return this.tabIndex % 6;
   }

   public boolean B() {
      return this.tabIndex < 6;
   }

   public EnumEnchantmentType[] getRelevantEnchantmentTypes() {
      return this.enchantmentTypes;
   }

   public CreativeTabs setRelevantEnchantmentTypes(EnumEnchantmentType[] var1) {
      this.enchantmentTypes = var1;
      return this;
   }

   public boolean hasRelevantEnchantmentType(EnumEnchantmentType var1) {
      if (this.enchantmentTypes == null) {
         return false;
      } else {
         for(EnumEnchantmentType var6 : this.enchantmentTypes) {
            if (var6 == var1) {
               return true;
            }
         }

         return false;
      }
   }

   public void displayAllReleventItems(List var1) {
      for(Item var4 : client.util.DecompilerRuntime.<Item>asIterable(Item.itemRegistry)) {
         if (var4 != null && var4.getCreativeTab() == this) {
            var4.getSubItems(var4, this, var1);
         }
      }

      if (this.getRelevantEnchantmentTypes() != null) {
         this.addEnchantmentBooksToList(var1, this.getRelevantEnchantmentTypes());
      }

   }

   public void addEnchantmentBooksToList(List var1, EnumEnchantmentType[] var2) {
      for(Enchantment var7 : Enchantment.enchantmentsBookList) {
         if (var7 != null && var7.type != null) {
            boolean var8 = false;

            for(int var9 = 0; var9 < var2.length && !var8; ++var9) {
               if (var7.type == var2[var9]) {
                  var8 = true;
               }
            }

            if (var8) {
               var1.add(Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(var7, var7.getMaxLevel())));
            }
         }
      }

   }

   static {
      tabMisc = (new CreativeTabs$5(4, "misc")).setRelevantEnchantmentTypes(new EnumEnchantmentType[]{EnumEnchantmentType.ALL});
      tabAllSearch = (new CreativeTabs$6(5, "search")).setBackgroundImageName("item_search.png");
      tabFood = new CreativeTabs$7(6, "food");
      tabTools = (new CreativeTabs$8(7, "tools")).setRelevantEnchantmentTypes(new EnumEnchantmentType[]{EnumEnchantmentType.DIGGER, EnumEnchantmentType.FISHING_ROD, EnumEnchantmentType.BREAKABLE});
      tabCombat = (new CreativeTabs$9(8, "combat")).setRelevantEnchantmentTypes(new EnumEnchantmentType[]{EnumEnchantmentType.ARMOR, EnumEnchantmentType.ARMOR_FEET, EnumEnchantmentType.ARMOR_HEAD, EnumEnchantmentType.ARMOR_LEGS, EnumEnchantmentType.ARMOR_TORSO, EnumEnchantmentType.BOW, EnumEnchantmentType.WEAPON});
      tabBrewing = new CreativeTabs$10(9, "brewing");
      tabMaterials = new CreativeTabs$11(10, "materials");
      tabInventory = (new CreativeTabs$12(11, "inventory")).setBackgroundImageName("inventory.png").G2().n();
   }
}
