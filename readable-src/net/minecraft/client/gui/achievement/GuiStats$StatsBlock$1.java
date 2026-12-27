package net.minecraft.client.gui.achievement;

import java.util.Comparator;
import net.minecraft.item.Item;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatList;

public class GuiStats$StatsBlock$1 implements Comparator {
   final GuiStats val$this$0;
   final GuiStats$StatsBlock this$1;

   GuiStats$StatsBlock$1(GuiStats$StatsBlock var1, GuiStats var2) {
      this.this$1 = var1;
      this.val$this$0 = var2;
   }

   public int compare(StatCrafting var1, StatCrafting var2) {
      int var3 = Item.getIdFromItem(var1.b());
      int var4 = Item.getIdFromItem(var2.b());
      StatBase var5 = null;
      StatBase var6 = null;
      if (this.this$1.P == 2) {
         var5 = StatList.mineBlockStatArray[var3];
         var6 = StatList.mineBlockStatArray[var4];
      } else if (this.this$1.P == 0) {
         var5 = StatList.objectCraftStats[var3];
         var6 = StatList.objectCraftStats[var4];
      } else if (this.this$1.P == 1) {
         var5 = StatList.objectUseStats[var3];
         var6 = StatList.objectUseStats[var4];
      }

      if (var5 != null || var6 != null) {
         if (var5 == null) {
            return 1;
         }

         if (var6 == null) {
            return -1;
         }

         int var7 = this.this$1.this$0.c.readStat(var5);
         int var8 = this.this$1.this$0.c.readStat(var6);
         if (var7 != var8) {
            return (var7 - var8) * this.this$1.g;
         }
      }

      return var3 - var4;
   }

   public int compare(Object var1, Object var2) {
      return this.compare((StatCrafting)var1, (StatCrafting)var2);
   }
}
