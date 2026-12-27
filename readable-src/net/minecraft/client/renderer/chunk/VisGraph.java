package net.minecraft.client.renderer.chunk;

import client.module.Module;
import exhibition.Client;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.movement.Phase;
import exhibition.module.impl.render.Freecam;
import exhibition.module.impl.render.Xray;
import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IntegerCache;

public class VisGraph {
   public static final int w = (int)Math.pow(16.0, 0.0);
   public static final int a = (int)Math.pow(16.0, 1.0);
   public static final int r = (int)Math.pow(16.0, 2.0);
   public final BitSet B = new BitSet(4096);
   public static final int[] t = new int[1352];
   public int E;
   public static final long b = -6249576551285780480L;

   public VisGraph() {
      this.E = (int)b;
   }

   public void z(BlockPos var1) {
      if (!Client.getModuleManager().isClass(Xray.class)
         && !((Phase)Client.getModuleManager().getObjectForClass(Phase.class)).isEnabled()
         && !((Freecam)Client.getModuleManager().getObjectForClass(Freecam.class)).isEnabled()) {
         Module var2 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
         if (var2 != null && var2.isEnabled()) {
            Aimbot var3 = (Aimbot)var2;
            if (var3.isAutoWallEnabled() && var3.isShowWallsEnabled()) {
               return;
            }
         }

         this.B.set(getIndex(var1), true);
         this.E--;
      }
   }

   public static int getIndex(BlockPos var0) {
      return getIndex(var0.getX() & 15, var0.getY() & 15, var0.getZ() & 15);
   }

   public static int getIndex(int var0, int var1, int var2) {
      return var0 << 0 | var1 << 8 | var2 << 4;
   }

   public SetVisibility computeVisibility() {
      SetVisibility var2 = new SetVisibility();
      if (Client.getModuleManager().isClass(Xray.class)) {
         var2.setAllVisible(true);
         return var2;
      }

      Module var3 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
      if (var3 != null && var3.isEnabled()) {
         Aimbot var4 = (Aimbot)var3;
         if (var4.isAutoWallEnabled() && var4.isShowWallsEnabled()) {
            var2.setAllVisible(true);
            return var2;
         }
      }

      if (4096 - this.E < 256) {
         var2.setAllVisible(true);
      } else if (this.E == 0) {
         var2.setAllVisible(false);
      } else {
         for (int var7 : t) {
            if (!this.B.get(var7)) {
               var2.setManyVisible(this.B(var7));
            }
         }
      }

      return var2;
   }

   public Set G(BlockPos var1) {
      return this.B(getIndex(var1));
   }

   public Set B(int var1) {
      EnumSet var3 = EnumSet.noneOf(EnumFacing.class);
      ArrayDeque var4 = new ArrayDeque(384);
      var4.add(IntegerCache.getInteger(var1));
      this.B.set(var1, true);
      if (!var4.isEmpty()) {
         int var5 = (Integer)var4.poll();
         this.n(var5, var3);
         EnumFacing[] var6 = EnumFacing.VALUES;
         int var7 = var6.length;
         int var8 = 0;
         if (var8 < var7) {
            EnumFacing var9 = var6[var8];
            int var10 = this.C(var5, var9);
            if (var10 >= 0 && !this.B.get(var10)) {
               this.B.set(var10, true);
               var4.add(IntegerCache.getInteger(var10));
            }

            var8++;
         }
      }

      return var3;
   }

   public void n(int var1, Set var2) {
      int var4 = var1 >> 0 & 15;
      if (var4 == 0) {
         var2.add(EnumFacing.WEST);
      }

      if (var4 == 15) {
         var2.add(EnumFacing.EAST);
      }

      int var5 = var1 >> 8 & 15;
      if (var5 == 0) {
         var2.add(EnumFacing.DOWN);
      }

      if (var5 == 15) {
         var2.add(EnumFacing.UP);
      }

      int var6 = var1 >> 4 & 15;
      if (var6 == 0) {
         var2.add(EnumFacing.NORTH);
      }

      if (var6 == 15) {
         var2.add(EnumFacing.SOUTH);
      }
   }

   public int C(int var1, EnumFacing var2) {
      switch (VisGraph$1.R[var2.ordinal()]) {
         case 1:
            if ((var1 >> 8 & 15) == 0) {
               return -1;
            }

            return var1 - r;
         case 2:
            if ((var1 >> 8 & 15) == 15) {
               return -1;
            }

            return var1 + r;
         case 3:
            if ((var1 >> 4 & 15) == 0) {
               return -1;
            }

            return var1 - a;
         case 4:
            if ((var1 >> 4 & 15) == 15) {
               return -1;
            }

            return var1 + a;
         case 5:
            if ((var1 >> 0 & 15) == 0) {
               return -1;
            }

            return var1 - w;
         case 6:
            if ((var1 >> 0 & 15) == 15) {
               return -1;
            }

            return var1 + w;
         default:
            return -1;
      }
   }

   static {
      boolean var2 = false;
      byte var3 = 15;
      int var4 = 0;

      for (int var5 = 0; var5 < 16; var5++) {
         for (int var6 = 0; var6 < 16; var6++) {
            for (int var7 = 0; var7 < 16; var7++) {
               if (var5 == 0 || var5 == 15 || var6 == 0 || var6 == 15 || var7 == 0 || var7 == 15) {
                  t[var4++] = getIndex(var5, var6, var7);
               }
            }
         }
      }
   }
}
