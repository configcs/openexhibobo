package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.util.MathHelper;

public class Stitcher {
   public final int mipmapLevelStitcher;
   public final Set setStitchHolders = Sets.newHashSetWithExpectedSize(256);
   public final List stitchSlots = Lists.newArrayListWithCapacity(256);
   public int currentWidth;
   public int currentHeight;
   public final int K;
   public final int V;
   public final boolean forcePowerOf2;
   public final int maxTileDimension;
   public static final String a = "Unable to fit: %s, size: %dx%d, atlas: %dx%d, atlasMax: %dx%d - Maybe try a lower resolution resourcepack?";

   public Stitcher(int var1, int var2, boolean var3, int var4, int var5) {
      this.mipmapLevelStitcher = var5;
      this.K = var1;
      this.V = var2;
      this.forcePowerOf2 = var3;
      this.maxTileDimension = var4;
   }

   public int getCurrentWidth() {
      return this.currentWidth;
   }

   public int getCurrentHeight() {
      return this.currentHeight;
   }

   public void addSprite(TextureAtlasSprite var1) {
      Stitcher$Holder var2 = new Stitcher$Holder(var1, this.mipmapLevelStitcher);
      if (this.maxTileDimension > 0) {
         var2.setNewDimension(this.maxTileDimension);
      }

      this.setStitchHolders.add(var2);
   }

   public void doStitch() {
      Stitcher$Holder[] var2 = (Stitcher$Holder[])this.setStitchHolders.toArray(new Stitcher$Holder[this.setStitchHolders.size()]);
      Arrays.sort(var2);

      for(Stitcher$Holder var6 : var2) {
         if (!this.allocateSlot(var6)) {
            String var7 = String.format("Unable to fit: %s, size: %dx%d, atlas: %dx%d, atlasMax: %dx%d - Maybe try a lower resolution resourcepack?", var6.getAtlasSprite().getIconName(), var6.getAtlasSprite().getIconWidth(), var6.getAtlasSprite().getIconHeight(), this.currentWidth, this.currentHeight, this.K, this.V);
            throw new StitcherException(var6, var7);
         }
      }

      if (this.forcePowerOf2) {
         this.currentWidth = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
         this.currentHeight = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
      }

   }

   public List getStichSlots() {
      boolean var10000 = TextureManager.y();
      ArrayList var2 = Lists.newArrayList();
      boolean var1 = var10000;

      for(Stitcher$Slot var4 : client.util.DecompilerRuntime.<Stitcher$Slot>asIterable(this.stitchSlots)) {
         var4.getAllStitchSlots(var2);
         if (!var1) {
            break;
         }
      }

      ArrayList var8 = Lists.newArrayList();

      for(Stitcher$Slot var5 : client.util.DecompilerRuntime.<Stitcher$Slot>asIterable(var2)) {
         Stitcher$Holder var6 = var5.getStitchHolder();
         TextureAtlasSprite var7 = var6.getAtlasSprite();
         var7.initSprite(this.currentWidth, this.currentHeight, var5.F(), var5.c(), var6.isRotated());
         var8.add(var7);
         if (!var1) {
            break;
         }
      }

      return var8;
   }

   public static int getMipmapDimension(int var0, int var1) {
      return (var0 >> var1) + ((var0 & (1 << var1) - 1) == 0 ? 0 : 1) << var1;
   }

   public boolean allocateSlot(Stitcher$Holder var1) {
      boolean var10000 = TextureManager.y();
      int var3 = 0;
      boolean var2 = var10000;

      while(true) {
         if (var3 < this.stitchSlots.size()) {
            if (((Stitcher$Slot)this.stitchSlots.get(var3)).addSlot(var1)) {
               return true;
            }

            var1.rotate();
            if (((Stitcher$Slot)this.stitchSlots.get(var3)).addSlot(var1)) {
               return true;
            }

            var1.rotate();
            ++var3;
            if (var2) {
               continue;
            }
         }

         return this.expandAndAllocateSlot(var1);
      }
   }

   public boolean expandAndAllocateSlot(Stitcher$Holder var1) {
      boolean var5;
      label160: {
         boolean var10000 = TextureManager.y();
         int var3 = Math.min(var1.N(), var1.d());
         boolean var2 = var10000;
         boolean var4 = this.currentWidth == 0 && this.currentHeight == 0;
         if (this.forcePowerOf2) {
            int var6 = MathHelper.roundUpToPowerOfTwo(this.currentWidth);
            int var7 = MathHelper.roundUpToPowerOfTwo(this.currentHeight);
            int var8 = MathHelper.roundUpToPowerOfTwo(this.currentWidth + var3);
            int var9 = MathHelper.roundUpToPowerOfTwo(this.currentHeight + var3);
            boolean var10 = var8 <= this.K;
            boolean var11 = var9 <= this.V;
            if (!var10 && !var11) {
               return false;
            }

            label156: {
               boolean var12 = var6 != var8;
               boolean var13 = var7 != var9;
               if (var12 ^ var13) {
                  var5 = !var12;
                  if (var2) {
                     break label156;
                  }
               }

               var5 = var10 && var6 <= var7;
            }

            if (var2) {
               break label160;
            }
         }

         boolean var14 = this.currentWidth + var3 <= this.K;
         boolean var16 = this.currentHeight + var3 <= this.V;
         if (!var14 && !var16) {
            return false;
         }

         var5 = var14 && (var4 || this.currentWidth <= this.currentHeight);
      }

      int var15 = Math.max(var1.N(), var1.d());
      if (MathHelper.roundUpToPowerOfTwo((!var5 ? this.currentHeight : this.currentWidth) + var15) > (!var5 ? this.V : this.K)) {
         return false;
      } else {
         Stitcher$Slot var17;
         if (var5) {
            if (var1.N() > var1.d()) {
               var1.rotate();
            }

            if (this.currentHeight == 0) {
               this.currentHeight = var1.d();
            }

            var17 = new Stitcher$Slot(this.currentWidth, 0, var1.N(), this.currentHeight);
            this.currentWidth += var1.N();
         } else {
            var17 = new Stitcher$Slot(0, this.currentHeight, this.currentWidth, var1.d());
            this.currentHeight += var1.d();
         }

         var17.addSlot(var1);
         this.stitchSlots.add(var17);
         return true;
      }
   }
}
