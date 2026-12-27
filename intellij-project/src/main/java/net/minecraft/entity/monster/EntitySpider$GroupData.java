package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.potion.Potion;

public class EntitySpider$GroupData implements IEntityLivingData {
   public int potionEffectId;

   public void g(Random var1) {
      int var3 = var1.nextInt(5);
      if (var3 <= 1) {
         this.potionEffectId = Potion.moveSpeed.id;
      } else if (var3 <= 2) {
         this.potionEffectId = Potion.damageBoost.id;
      } else if (var3 <= 3) {
         this.potionEffectId = Potion.regeneration.id;
      } else if (var3 <= 4) {
         this.potionEffectId = Potion.invisibility.id;
      }

   }
}
