package net.minecraft.client.resources.data;

import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AnimationMetadataSection implements IMetadataSection {
   public final List animationFrames;
   public final int l;
   public final int p;
   public final int frameTime;
   public final boolean interpolate;

   public AnimationMetadataSection(List var1, int var2, int var3, int var4, boolean var5) {
      this.animationFrames = var1;
      this.l = var2;
      this.p = var3;
      this.frameTime = var4;
      this.interpolate = var5;
   }

   public int S() {
      return this.p;
   }

   public int H() {
      return this.l;
   }

   public int getFrameCount() {
      return this.animationFrames.size();
   }

   public int getFrameTime() {
      return this.frameTime;
   }

   public boolean isInterpolate() {
      return this.interpolate;
   }

   public AnimationFrame getAnimationFrame(int var1) {
      return (AnimationFrame)this.animationFrames.get(var1);
   }

   public int getFrameTimeSingle(int var1) {
      AnimationFrame var2 = this.getAnimationFrame(var1);
      return var2.hasNoTime() ? this.frameTime : var2.getFrameTime();
   }

   public boolean frameHasTime(int var1) {
      return !((AnimationFrame)this.animationFrames.get(var1)).hasNoTime();
   }

   public int getFrameIndex(int var1) {
      return ((AnimationFrame)this.animationFrames.get(var1)).j();
   }

   public Set getFrameIndexSet() {
      HashSet var2 = Sets.newHashSet();

      for(AnimationFrame var4 : client.util.DecompilerRuntime.<AnimationFrame>asIterable(this.animationFrames)) {
         var2.add(var4.j());
      }

      return var2;
   }
}
