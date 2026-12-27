package net.minecraft.client.gui.achievement;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

public abstract class GuiStats$Stats extends GuiSlot {
   public int Y;
   public List statsHolder;
   public Comparator statSorter;
   public int P;
   public int g;
   final GuiStats this$0;

   public GuiStats$Stats(final GuiStats var1, Minecraft var2) {
      super(var2, var1.width, var1.height, 32, var1.height - 64, 20);
      this.this$0 = var1;
      this.Y = -1;
      this.P = -1;
      this.setShowSelectionBox(false);
      this.setHasListHeader(true, 20);
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
   }

   public boolean isSelected(int var1) {
      return false;
   }

   public void drawBackground() {
      this.this$0.drawDefaultBackground();
   }

   public void drawListHeader(int var1, int var2, Tessellator var3) {
      if (!Mouse.isButtonDown(0)) {
         this.Y = -1;
      }

      if (this.Y == 0) {
         this.this$0.drawSprite(var1 + 115 - 18, var2 + 1, 0, 0);
      } else {
         this.this$0.drawSprite(var1 + 115 - 18, var2 + 1, 0, 18);
      }

      if (this.Y == 1) {
         this.this$0.drawSprite(var1 + 165 - 18, var2 + 1, 0, 0);
      } else {
         this.this$0.drawSprite(var1 + 165 - 18, var2 + 1, 0, 18);
      }

      if (this.Y == 2) {
         this.this$0.drawSprite(var1 + 215 - 18, var2 + 1, 0, 0);
      } else {
         this.this$0.drawSprite(var1 + 215 - 18, var2 + 1, 0, 18);
      }

      if (this.P != -1) {
         short var5 = 79;
         byte var6 = 18;
         if (this.P == 1) {
            var5 = 129;
         } else if (this.P == 2) {
            var5 = 179;
         }

         if (this.g == 1) {
            var6 = 36;
         }

         this.this$0.drawSprite(var1 + var5, var2 + 1, var6, 0);
      }

   }

   public void W(int var1, int var2) {
      this.Y = -1;
      if (var1 >= 79 && var1 < 115) {
         this.Y = 0;
      }

      if (var1 >= 129 && var1 < 165) {
         this.Y = 1;
      }

      if (var1 >= 179 && var1 < 215) {
         this.Y = 2;
      }

      if (this.Y >= 0) {
         this.x(this.Y);
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
      }

   }

   public final int getSize() {
      return this.statsHolder.size();
   }

   public final StatCrafting F(int var1) {
      return (StatCrafting)this.statsHolder.get(var1);
   }

   public abstract String r(int var1);

   public void T(StatBase var1, int var2, int var3, boolean var4) {
      if (var1 != null) {
         String var6 = var1.format(this.this$0.c.readStat(var1));
         this.this$0.Q(GuiStats.I(this.this$0), var6, var2 - GuiStats.f(this.this$0).getStringWidthCached(var6), var3 + 5, var4 ? 16777215 : 9474192);
      } else {
         String var7 = "-";
         this.this$0.Q(GuiStats.q(this.this$0), var7, var2 - GuiStats.C(this.this$0).getStringWidthCached(var7), var3 + 5, var4 ? 16777215 : 9474192);
      }

   }

   public void u(int var1, int var2) {
      if (var2 >= this.top && var2 <= this.bottom) {
         int var4 = this.getSlotIndexFromScreenCoords(var1, var2);
         int var5 = this.width / 2 - 92 - 16;
         if (var4 >= 0) {
            if (var1 < var5 + 40 || var1 > var5 + 40 + 20) {
               return;
            }

            StatCrafting var12 = this.F(var4);
            this.O(var12, var1, var2);
         } else {
            String var6 = "";
            if (var1 >= var5 + 115 - 18 && var1 <= var5 + 115) {
               var6 = this.r(0);
            } else if (var1 >= var5 + 165 - 18 && var1 <= var5 + 165) {
               var6 = this.r(1);
            } else {
               if (var1 < var5 + 215 - 18 || var1 > var5 + 215) {
                  return;
               }

               var6 = this.r(2);
            }

            var6 = ("" + I18n.format(var6, new Object[0])).trim();
            if (var6.length() > 0) {
               int var7 = var1 + 12;
               int var8 = var2 - 12;
               int var9 = GuiStats.j(this.this$0).getStringWidthCached(var6);
               GuiStats.x(this.this$0, var7 - 3, var8 - 3, var7 + var9 + 3, var8 + 8 + 3, -1073741824, -1073741824);
               GuiStats.n(this.this$0).drawStringWithShadow(var6, (double)((float)var7), (double)((float)var8), -1);
            }
         }
      }

   }

   public void O(StatCrafting var1, int var2, int var3) {
      if (var1 != null) {
         Item var4 = var1.b();
         ItemStack var5 = new ItemStack(var4);
         String var6 = var5.getUnlocalizedName();
         String var10000 = var6 + ".name";
         String var7 = ("" + I18n.format(var10000, new Object[0])).trim();
         if (var7.length() > 0) {
            int var8 = var2 + 12;
            int var9 = var3 - 12;
            int var10 = GuiStats.B(this.this$0).getStringWidthCached(var7);
            GuiStats.L(this.this$0, var8 - 3, var9 - 3, var8 + var10 + 3, var9 + 8 + 3, -1073741824, -1073741824);
            GuiStats.g(this.this$0).drawStringWithShadow(var7, (double)((float)var8), (double)((float)var9), -1);
         }
      }

   }

   public void x(int var1) {
      if (var1 != this.P) {
         this.P = var1;
         this.g = -1;
      } else if (this.g == -1) {
         this.g = 1;
      } else {
         this.P = -1;
         this.g = 0;
      }

      Collections.sort(this.statsHolder, this.statSorter);
   }
}
