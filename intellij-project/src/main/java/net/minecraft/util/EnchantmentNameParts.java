package net.minecraft.util;

import java.util.Random;

public class EnchantmentNameParts {
   public static final EnchantmentNameParts instance = new EnchantmentNameParts();
   public Random rand = new Random();
   public String[] namePartsArray = "the elder scrolls klaatu berata niktu xyzzy bless curse light darkness fire air earth water hot dry cold wet ignite snuff embiggen twist shorten stretch fiddle destroy imbue galvanize enchant free limited range of towards inside sphere cube self other ball mental physical grow shrink demon elemental spirit animal creature beast humanoid undead fresh stale ".split(" ");
   public static final String a = "the elder scrolls klaatu berata niktu xyzzy bless curse light darkness fire air earth water hot dry cold wet ignite snuff embiggen twist shorten stretch fiddle destroy imbue galvanize enchant free limited range of towards inside sphere cube self other ball mental physical grow shrink demon elemental spirit animal creature beast humanoid undead fresh stale ";

   public static EnchantmentNameParts getInstance() {
      return instance;
   }

   public String generateNewRandomName() {
      int var2 = this.rand.nextInt(2) + 3;
      String var3 = "";

      for(int var4 = 0; var4 < var2; ++var4) {
         if (var4 > 0) {
            var3 = var3 + " ";
         }

         var3 = var3 + this.namePartsArray[this.rand.nextInt(this.namePartsArray.length)];
      }

      return var3;
   }

   public void reseedRandomGenerator(long var1) {
      this.rand.setSeed(var1);
   }
}
