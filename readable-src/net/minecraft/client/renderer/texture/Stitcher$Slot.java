package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import java.util.List;

public class Stitcher$Slot {
   public final int F;
   public final int K;
   public final int J;
   public final int o;
   public List subSlots;
   public Stitcher$Holder holder;

   public Stitcher$Slot(int var1, int var2, int var3, int var4) {
      this.F = var1;
      this.K = var2;
      this.J = var3;
      this.o = var4;
   }

   public Stitcher$Holder getStitchHolder() {
      return this.holder;
   }

   public int F() {
      return this.F;
   }

   public int c() {
      return this.K;
   }

   public boolean addSlot(Stitcher$Holder var1) {
      boolean var2 = TextureManager.y();
      if (this.holder != null) {
         return false;
      } else {
         int var3 = var1.N();
         int var4 = var1.d();
         if (var3 <= this.J && var4 <= this.o) {
            if (var3 == this.J && var4 == this.o) {
               this.holder = var1;
               return true;
            } else {
               if (this.subSlots == null) {
                  label65: {
                     this.subSlots = Lists.newArrayListWithCapacity(1);
                     this.subSlots.add(new Stitcher$Slot(this.F, this.K, var3, var4));
                     int var5 = this.J - var3;
                     int var6 = this.o - var4;
                     if (var6 > 0 && var5 > 0) {
                        label51: {
                           int var7 = Math.max(this.o, var5);
                           int var8 = Math.max(this.J, var6);
                           if (var7 >= var8) {
                              this.subSlots.add(new Stitcher$Slot(this.F, this.K + var4, var3, var6));
                              this.subSlots.add(new Stitcher$Slot(this.F + var3, this.K, var5, this.o));
                              if (var2) {
                                 break label51;
                              }
                           }

                           this.subSlots.add(new Stitcher$Slot(this.F + var3, this.K, var5, var4));
                           this.subSlots.add(new Stitcher$Slot(this.F, this.K + var4, this.J, var6));
                        }

                        if (var2) {
                           break label65;
                        }
                     }

                     if (var5 == 0) {
                        this.subSlots.add(new Stitcher$Slot(this.F, this.K + var4, var3, var6));
                        if (var2) {
                           break label65;
                        }
                     }

                     if (var6 == 0) {
                        this.subSlots.add(new Stitcher$Slot(this.F + var3, this.K, var5, var4));
                     }
                  }
               }

               for(Stitcher$Slot var10 : client.util.DecompilerRuntime.<Stitcher$Slot>asIterable(this.subSlots)) {
                  if (var10.addSlot(var1)) {
                     return true;
                  }

                  if (!var2) {
                     break;
                  }
               }

               return false;
            }
         } else {
            return false;
         }
      }
   }

   public void getAllStitchSlots(List var1) {
      boolean var2 = TextureManager.y();
      if (this.holder != null) {
         var1.add(this);
         if (var2) {
            return;
         }
      }

      if (this.subSlots != null) {
         for(Stitcher$Slot var4 : client.util.DecompilerRuntime.<Stitcher$Slot>asIterable(this.subSlots)) {
            var4.getAllStitchSlots(var1);
            if (!var2) {
               break;
            }
         }
      }

   }

   public String toString() {
      int var10000 = this.F;
      int var10001 = this.K;
      int var10002 = this.J;
      int var10003 = this.o;
      String var10004 = String.valueOf(this.holder);
      String var1 = String.valueOf(this.subSlots);
      String var2 = var10004;
      int var3 = var10003;
      int var4 = var10002;
      int var5 = var10001;
      int var6 = var10000;
      return "Slot{originX=" + var6 + ", originY=" + var5 + ", width=" + var4 + ", height=" + var3 + ", texture=" + var2 + ", subSlots=" + var1 + "}";
   }
}
