package net.minecraft.client.gui;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;

public class GuiPageButtonList$EditBoxEntry extends GuiPageButtonList$GuiListEntry {
   public final Predicate b;

   public GuiPageButtonList$EditBoxEntry(int var1, String var2, boolean var3, Predicate var4) {
      super(var1, var2, var3);
      this.b = (Predicate)Objects.firstNonNull(var4, Predicates.alwaysTrue());
   }

   public Predicate o() {
      return this.b;
   }
}
