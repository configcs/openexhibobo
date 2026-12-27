package net.minecraft.client.gui.achievement;

import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatList;

public class GuiStats$StatsBlock extends GuiStats$Stats {
   final GuiStats this$0;

   public GuiStats$StatsBlock(final GuiStats var1, Minecraft var2) {
      super(var1, var2);
      this.this$0 = var1;
      this.statsHolder = Lists.newArrayList();

      for(StatCrafting var5 : client.util.DecompilerRuntime.<StatCrafting>asIterable(StatList.objectMineStats)) {
         boolean var6 = false;
         int var7 = Item.getIdFromItem(var5.b());
         if (var1.c.readStat(var5) > 0) {
            var6 = true;
         } else if (StatList.objectUseStats[var7] != null && var1.c.readStat(StatList.objectUseStats[var7]) > 0) {
            var6 = true;
         } else if (StatList.objectCraftStats[var7] != null && var1.c.readStat(StatList.objectCraftStats[var7]) > 0) {
            var6 = true;
         }

         if (var6) {
            this.statsHolder.add(var5);
         }
      }

      this.statSorter = new GuiStats$StatsBlock$1(this, var1);
   }

   public void drawListHeader(int var1, int var2, Tessellator var3) {
      super.drawListHeader(var1, var2, var3);
      if (this.Y == 0) {
         this.this$0.drawSprite(var1 + 115 - 18 + 1, var2 + 1 + 1, 18, 18);
      }

      this.this$0.drawSprite(var1 + 115 - 18, var2 + 1, 18, 18);
      if (this.Y == 1) {
         this.this$0.drawSprite(var1 + 165 - 18 + 1, var2 + 1 + 1, 36, 18);
      }

      this.this$0.drawSprite(var1 + 165 - 18, var2 + 1, 36, 18);
      if (this.Y == 2) {
         this.this$0.drawSprite(var1 + 215 - 18 + 1, var2 + 1 + 1, 54, 18);
      }

      this.this$0.drawSprite(var1 + 215 - 18, var2 + 1, 54, 18);
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      StatCrafting var7 = this.F(var1);
      Item var8 = var7.b();
      this.this$0.drawStatsScreen(var2 + 40, var3, var8);
      int var9 = Item.getIdFromItem(var8);
      this.T(StatList.objectCraftStats[var9], var2 + 115, var3, var1 % 2 == 0);
      this.T(StatList.objectUseStats[var9], var2 + 165, var3, var1 % 2 == 0);
      this.T(var7, var2 + 215, var3, var1 % 2 == 0);
   }

   public String r(int var1) {
      return var1 == 0 ? "stat.crafted" : (var1 == 1 ? "stat.used" : "stat.mined");
   }
}
