package net.minecraft.client.gui.spectator.categories;

import com.google.common.base.Objects;
import java.util.List;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuView;
import net.minecraft.client.gui.spectator.SpectatorMenu;

public class SpectatorDetails {
   public final ISpectatorMenuView v;
   public final List i;
   public final int m;

   public SpectatorDetails(ISpectatorMenuView var1, List var2, int var3) {
      this.v = var1;
      this.i = var2;
      this.m = var3;
   }

   public ISpectatorMenuObject L(int var1) {
      return var1 >= 0 && var1 < this.i.size() ? (ISpectatorMenuObject)Objects.firstNonNull((ISpectatorMenuObject)this.i.get(var1), SpectatorMenu.H) : SpectatorMenu.H;
   }

   public int u() {
      return this.m;
   }
}
