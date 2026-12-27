package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.IntHashMap;

public class GuiPageButtonList extends GuiListExtended {
   public final List O = Lists.newArrayList();
   public final IntHashMap u = new IntHashMap();
   public final List c = Lists.newArrayList();
   public final GuiPageButtonList$GuiListEntry[][] i;
   public int o;
   public GuiPageButtonList$GuiResponder a;
   public Gui q;

   public GuiPageButtonList(Minecraft var1, int var2, int var3, int var4, int var5, int var6, GuiPageButtonList$GuiResponder var7, GuiPageButtonList$GuiListEntry[][] var8) {
      super(var1, var2, var3, var4, var5, var6);
      this.a = var7;
      this.i = var8;
      this.f = false;
      this.K();
      this.N();
   }

   public void K() {
      for(GuiPageButtonList$GuiListEntry[] var5 : this.i) {
         for(int var6 = 0; var6 < var5.length; var6 += 2) {
            GuiPageButtonList$GuiListEntry var7 = var5[var6];
            GuiPageButtonList$GuiListEntry var8 = var6 < var5.length - 1 ? var5[var6 + 1] : null;
            Gui var9 = this.T(var7, 0, var8 == null);
            Gui var10 = this.T(var8, 160, var7 == null);
            GuiPageButtonList$GuiEntry var11 = new GuiPageButtonList$GuiEntry(var9, var10);
            this.O.add(var11);
            if (var7 != null && var9 != null) {
               this.u.addKey(var7.X(), var9);
               if (var9 instanceof GuiTextField) {
                  this.c.add((GuiTextField)var9);
               }
            }

            if (var8 != null && var10 != null) {
               this.u.addKey(var8.X(), var10);
               if (var10 instanceof GuiTextField) {
                  this.c.add((GuiTextField)var10);
               }
            }
         }
      }

   }

   public void N() {
      this.O.clear();

      for(int var2 = 0; var2 < this.i[this.o].length; var2 += 2) {
         GuiPageButtonList$GuiListEntry var3 = this.i[this.o][var2];
         GuiPageButtonList$GuiListEntry var4 = var2 < this.i[this.o].length - 1 ? this.i[this.o][var2 + 1] : null;
         Gui var5 = (Gui)this.u.lookup(var3.X());
         Gui var6 = var4 != null ? (Gui)this.u.lookup(var4.X()) : null;
         GuiPageButtonList$GuiEntry var7 = new GuiPageButtonList$GuiEntry(var5, var6);
         this.O.add(var7);
      }

   }

   public void Q(int var1) {
      if (var1 != this.o) {
         int var2 = this.o;
         this.o = var1;
         this.N();
         this.a(var2, var1);
         this.amountScrolled = 0.0F;
      }

   }

   public int q() {
      return this.o;
   }

   public int u() {
      return this.i.length;
   }

   public Gui q2() {
      return this.q;
   }

   public void S() {
      if (this.o > 0) {
         this.Q(this.o - 1);
      }

   }

   public void V() {
      if (this.o < this.i.length - 1) {
         this.Q(this.o + 1);
      }

   }

   public Gui k(int var1) {
      return (Gui)this.u.lookup(var1);
   }

   public void a(int var1, int var2) {
      for(GuiPageButtonList$GuiListEntry var7 : this.i[var1]) {
         if (var7 != null) {
            this.Y((Gui)this.u.lookup(var7.X()), false);
         }
      }

      for(GuiPageButtonList$GuiListEntry var11 : this.i[var2]) {
         if (var11 != null) {
            this.Y((Gui)this.u.lookup(var11.X()), true);
         }
      }

   }

   public void Y(Gui var1, boolean var2) {
      if (var1 instanceof GuiButton) {
         ((GuiButton)var1).visible = var2;
      } else if (var1 instanceof GuiTextField) {
         ((GuiTextField)var1).t(var2);
      } else if (var1 instanceof GuiLabel) {
         ((GuiLabel)var1).visible = var2;
      }

   }

   public Gui T(GuiPageButtonList$GuiListEntry var1, int var2, boolean var3) {
      return (Gui)(var1 instanceof GuiPageButtonList$GuiSlideEntry ? this.O(this.width / 2 - 155 + var2, 0, (GuiPageButtonList$GuiSlideEntry)var1) : (var1 instanceof GuiPageButtonList$GuiButtonEntry ? this.u(this.width / 2 - 155 + var2, 0, (GuiPageButtonList$GuiButtonEntry)var1) : (var1 instanceof GuiPageButtonList$EditBoxEntry ? this.m(this.width / 2 - 155 + var2, 0, (GuiPageButtonList$EditBoxEntry)var1) : (var1 instanceof GuiPageButtonList$GuiLabelEntry ? this.E(this.width / 2 - 155 + var2, 0, (GuiPageButtonList$GuiLabelEntry)var1, var3) : null))));
   }

   public void w(boolean var1) {
      for(GuiPageButtonList$GuiEntry var4 : client.util.DecompilerRuntime.<GuiPageButtonList$GuiEntry>asIterable(this.O)) {
         if (var4.F instanceof GuiButton) {
            ((GuiButton)var4.F).enabled = var1;
         }

         if (var4.E instanceof GuiButton) {
            ((GuiButton)var4.E).enabled = var1;
         }
      }

   }

   public boolean mouseClicked(int var1, int var2, int var3) {
      boolean var4 = super.mouseClicked(var1, var2, var3);
      int var5 = this.getSlotIndexFromScreenCoords(var1, var2);
      if (var5 >= 0) {
         GuiPageButtonList$GuiEntry var6 = this.getListEntry(var5);
         if (this.q != var6.f && this.q != null && this.q instanceof GuiTextField) {
            ((GuiTextField)this.q).setFocused(false);
         }

         this.q = var6.f;
      }

      return var4;
   }

   public GuiSlider O(int var1, int var2, GuiPageButtonList$GuiSlideEntry var3) {
      GuiSlider var4 = new GuiSlider(this.a, var3.X(), var1, var2, var3.D(), var3.q(), var3.L(), var3.Y(), var3.O());
      var4.visible = var3.T();
      return var4;
   }

   public GuiListButton u(int var1, int var2, GuiPageButtonList$GuiButtonEntry var3) {
      GuiListButton var4 = new GuiListButton(this.a, var3.X(), var1, var2, var3.D(), var3.R());
      var4.visible = var3.T();
      return var4;
   }

   public GuiTextField m(int var1, int var2, GuiPageButtonList$EditBoxEntry var3) {
      GuiTextField var4 = new GuiTextField(var3.X(), this.mc.fontRendererObj, var1, var2, 150, 20);
      var4.setText(var3.D());
      var4.e(this.a);
      var4.t(var3.T());
      var4.setValidator(var3.o());
      return var4;
   }

   public GuiLabel E(int var1, int var2, GuiPageButtonList$GuiLabelEntry var3, boolean var4) {
      GuiLabel var6;
      if (var4) {
         var6 = new GuiLabel(this.mc.fontRendererObj, var3.X(), var1, var2, this.width - var1 * 2, 20, -1);
      } else {
         var6 = new GuiLabel(this.mc.fontRendererObj, var3.X(), var1, var2, 150, 20, -1);
      }

      var6.visible = var3.T();
      var6.C(var3.D());
      var6.setCentered();
      return var6;
   }

   public void u(char var1, int var2) {
      if (this.q instanceof GuiTextField) {
         GuiTextField var4 = (GuiTextField)this.q;
         if (!GuiScreen.isKeyComboCtrlV(var2)) {
            if (var2 == 15) {
               var4.setFocused(false);
               int var5 = this.c.indexOf(this.q);
               if (GuiScreen.isShiftKeyDown()) {
                  if (var5 == 0) {
                     var5 = this.c.size() - 1;
                  } else {
                     --var5;
                  }
               } else if (var5 == this.c.size() - 1) {
                  var5 = 0;
               } else {
                  ++var5;
               }

               this.q = (Gui)this.c.get(var5);
               var4 = (GuiTextField)this.q;
               var4.setFocused(true);
               int var6 = var4.K + this.slotHeight;
               int var7 = var4.K;
               if (var6 > this.bottom) {
                  this.amountScrolled += (float)(var6 - this.bottom);
               } else if (var7 < this.top) {
                  this.amountScrolled = (float)var7;
               }
            } else {
               var4.textboxKeyTyped(var1, var2);
            }
         } else {
            String var15 = GuiScreen.getClipboardString();
            String[] var16 = var15.split(";");
            int var17 = this.c.indexOf(this.q);
            int var8 = var17;

            for(String var12 : var16) {
               ((GuiTextField)this.c.get(var8)).setText(var12);
               if (var8 == this.c.size() - 1) {
                  var8 = 0;
               } else {
                  ++var8;
               }

               if (var8 == var17) {
                  break;
               }
            }
         }
      }

   }

   public GuiPageButtonList$GuiEntry getListEntry(int var1) {
      return (GuiPageButtonList$GuiEntry)this.O.get(var1);
   }

   public int getSize() {
      return this.O.size();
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
