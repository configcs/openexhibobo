package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiOptionsRowList extends GuiListExtended {
   public final List U = Lists.newArrayList();

   public GuiOptionsRowList(Minecraft var1, int var2, int var3, int var4, int var5, int var6, GameSettings$Options[] var7) {
      super(var1, var2, var3, var4, var5, var6);
      this.f = false;

      for(int var9 = 0; var9 < var7.length; var9 += 2) {
         GameSettings$Options var10 = var7[var9];
         GameSettings$Options var11 = var9 < var7.length - 1 ? var7[var9 + 1] : null;
         GuiButton var12 = this.s(var1, var2 / 2 - 155, 0, var10);
         GuiButton var13 = this.s(var1, var2 / 2 - 155 + 160, 0, var11);
         this.U.add(new GuiOptionsRowList$Row(var12, var13));
      }

   }

   public GuiButton s(Minecraft var1, int var2, int var3, GameSettings$Options var4) {
      if (var4 == null) {
         return null;
      } else {
         int var5 = var4.returnEnumOrdinal();
         return (GuiButton)(var4.H() ? new GuiOptionSlider(var5, var2, var3, var4) : new GuiOptionButton(var5, var2, var3, var4, var1.gameSettings.getKeyBinding(var4)));
      }
   }

   public GuiOptionsRowList$Row getListEntry(int var1) {
      return (GuiOptionsRowList$Row)this.U.get(var1);
   }

   public int getSize() {
      return this.U.size();
   }

   public int getListWidth() {
      return 400;
   }

   public int getScrollBarX() {
      return super.getScrollBarX() + 32;
   }

   public GuiListExtended$IGuiListEntry getListEntry2(int var1) {
      return this.getListEntry(var1);
   }
}
