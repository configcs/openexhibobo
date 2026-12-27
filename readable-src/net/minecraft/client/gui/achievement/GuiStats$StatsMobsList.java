package net.minecraft.client.gui.achievement;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityList$EntityEggInfo;

public class GuiStats$StatsMobsList extends GuiSlot {
   public final List o;
   final GuiStats this$0;

   public GuiStats$StatsMobsList(final GuiStats var1, Minecraft var2) {
      super(var2, var1.width, var1.height, 32, var1.height - 64, GuiStats.l(var1).FONT_HEIGHT * 4);
      this.this$0 = var1;
      this.o = Lists.newArrayList();
      this.setShowSelectionBox(false);

      for(EntityList$EntityEggInfo var5 : client.util.DecompilerRuntime.<EntityList$EntityEggInfo>asIterable(EntityList.entityEggs.values())) {
         if (var1.c.readStat(var5.h) > 0 || var1.c.readStat(var5.H) > 0) {
            this.o.add(var5);
         }
      }

   }

   public int getSize() {
      return this.o.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
   }

   public boolean isSelected(int var1) {
      return false;
   }

   public int getContentHeight() {
      return this.getSize() * GuiStats.O(this.this$0).FONT_HEIGHT * 4;
   }

   public void drawBackground() {
      this.this$0.drawDefaultBackground();
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      EntityList$EntityEggInfo var7 = (EntityList$EntityEggInfo)this.o.get(var1);
      String var8 = I18n.format("entity." + EntityList.getStringFromID(var7.spawnedID) + ".name", new Object[0]);
      int var9 = this.this$0.c.readStat(var7.h);
      int var10 = this.this$0.c.readStat(var7.H);
      String var11 = I18n.format("stat.entityKills", new Object[]{var9, var8});
      String var12 = I18n.format("stat.entityKilledBy", new Object[]{var8, var10});
      if (var9 == 0) {
         var11 = I18n.format("stat.entityKills.none", new Object[]{var8});
      }

      if (var10 == 0) {
         var12 = I18n.format("stat.entityKilledBy.none", new Object[]{var8});
      }

      this.this$0.Q(GuiStats.R(this.this$0), var8, var2 + 2 - 10, var3 + 1, 16777215);
      this.this$0.Q(GuiStats.A(this.this$0), var11, var2 + 2, var3 + 1 + GuiStats.z(this.this$0).FONT_HEIGHT, var9 == 0 ? 6316128 : 9474192);
      this.this$0.Q(GuiStats.D(this.this$0), var12, var2 + 2, var3 + 1 + GuiStats.L(this.this$0).FONT_HEIGHT * 2, var10 == 0 ? 6316128 : 9474192);
   }
}
