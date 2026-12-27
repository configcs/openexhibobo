package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public class SoundHandler$2 implements ISoundEventAccessor {
   final ResourceLocation a;
   final String L;
   final SoundList$SoundEntry p;
   final SoundHandler H;

   SoundHandler$2(SoundHandler var1, String var2, SoundList$SoundEntry var3) {
      this.H = var1;
      this.L = var2;
      this.p = var3;
      this.a = new ResourceLocation(this.L, this.p.getSoundEntryName());
   }

   @Override
   public int getWeight() {
      SoundEventAccessorComposite var1 = (SoundEventAccessorComposite)this.H.sndRegistry.getObject(this.a);
      return var1 == null ? 0 : var1.getWeight();
   }

   public SoundPoolEntry cloneEntry() {
      SoundEventAccessorComposite var1 = (SoundEventAccessorComposite)this.H.sndRegistry.getObject(this.a);
      return var1 == null ? SoundHandler.missing_sound : var1.cloneEntry();
   }

   public Object cloneEntry2() {
      return this.cloneEntry();
   }
}
