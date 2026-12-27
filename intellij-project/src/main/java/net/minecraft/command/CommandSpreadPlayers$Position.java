package net.minecraft.command;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CommandSpreadPlayers$Position {
   double Q;
   double l;

   CommandSpreadPlayers$Position() {
   }

   CommandSpreadPlayers$Position(double var1, double var3) {
      this.Q = var1;
      this.l = var3;
   }

   double B(CommandSpreadPlayers$Position var1) {
      double var2 = this.Q - var1.Q;
      double var4 = this.l - var1.l;
      return Math.sqrt(var2 * var2 + var4 * var4);
   }

   void n() {
      double var1 = (double)this.y();
      this.Q /= var1;
      this.l /= var1;
   }

   float y() {
      return MathHelper.sqrt_double(this.Q * this.Q + this.l * this.l);
   }

   public void h(CommandSpreadPlayers$Position var1) {
      this.Q -= var1.Q;
      this.l -= var1.l;
   }

   public boolean G(double var1, double var3, double var5, double var7) {
      boolean var10 = false;
      if (this.Q < var1) {
         this.Q = var1;
         var10 = true;
      }

      if (this.Q > var5) {
         this.Q = var5;
         var10 = true;
      }

      if (this.l < var3) {
         this.l = var3;
         var10 = true;
      }

      if (this.l > var7) {
         this.l = var7;
         var10 = true;
      }

      return var10;
   }

   public int G(World var1) {
      BlockPos var2 = new BlockPos(this.Q, (double)256.0F, this.l);

      while(var2.getY() > 0) {
         var2 = var2.down();
         if (var1.getBlockState(var2).getBlock().getMaterial() != Material.air) {
            return var2.getY() + 1;
         }
      }

      return 257;
   }

   public boolean r(World var1) {
      BlockPos var3 = new BlockPos(this.Q, (double)256.0F, this.l);
      if (var3.getY() > 0) {
         var3 = var3.down();
         Material var4 = var1.getBlockState(var3).getBlock().getMaterial();
         if (var4 != Material.air) {
            return !var4.isLiquid() && var4 != Material.fire;
         }
      }

      return false;
   }

   public void A(Random var1, double var2, double var4, double var6, double var8) {
      this.Q = MathHelper.getRandomDoubleInRange(var1, var2, var6);
      this.l = MathHelper.getRandomDoubleInRange(var1, var4, var8);
   }
}
