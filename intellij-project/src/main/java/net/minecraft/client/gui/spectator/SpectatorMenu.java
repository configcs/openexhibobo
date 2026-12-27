package net.minecraft.client.gui.spectator;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.spectator.categories.SpectatorDetails;

public class SpectatorMenu {
   public static final ISpectatorMenuObject U = new SpectatorMenu$EndSpectatorObject();
   public static final ISpectatorMenuObject o = new SpectatorMenu$MoveMenuObject(-1, true);
   public static final ISpectatorMenuObject I = new SpectatorMenu$MoveMenuObject(1, true);
   public static final ISpectatorMenuObject M = new SpectatorMenu$MoveMenuObject(1, false);
   public static final ISpectatorMenuObject H = new SpectatorMenu$1();
   public final ISpectatorMenuRecipient D;
   public final List q = Lists.newArrayList();
   public ISpectatorMenuView e = new BaseSpectatorGroup();
   public int B = -1;
   public int G;

   public SpectatorMenu(ISpectatorMenuRecipient var1) {
      this.D = var1;
   }

   public ISpectatorMenuObject e(int var1) {
      int var2 = var1 + this.G * 6;
      return this.G > 0 && var1 == 0 ? o : (var1 == 7 ? (var2 < this.e.s().size() ? I : M) : (var1 == 8 ? U : (var2 >= 0 && var2 < this.e.s().size() ? (ISpectatorMenuObject)Objects.firstNonNull((ISpectatorMenuObject)this.e.s().get(var2), H) : H)));
   }

   public List k() {
      ArrayList var2 = Lists.newArrayList();

      for(int var3 = 0; var3 <= 8; ++var3) {
         var2.add(this.e(var3));
      }

      return var2;
   }

   public ISpectatorMenuObject U() {
      return this.e(this.B);
   }

   public ISpectatorMenuView s() {
      return this.e;
   }

   public void V(int var1) {
      ISpectatorMenuObject var3 = this.e(var1);
      if (var3 != H) {
         if (this.B == var1 && var3.r()) {
            var3.r(this);
         } else {
            this.B = var1;
         }
      }

   }

   public void Y() {
      this.D.Q(this);
   }

   public int getSelectedSlot() {
      return this.B;
   }

   public void z(ISpectatorMenuView var1) {
      this.q.add(this.c());
      this.e = var1;
      this.B = -1;
      this.G = 0;
   }

   public SpectatorDetails c() {
      return new SpectatorDetails(this.e, this.k(), this.B);
   }
}
