package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.ResourceLocation;

public class SoundEventAccessorComposite implements ISoundEventAccessor {
   public final List soundPool = Lists.newArrayList();
   public final Random rnd = new Random();
   public final ResourceLocation soundLocation;
   public final SoundCategory category;
   public double eventPitch;
   public double eventVolume;

   public SoundEventAccessorComposite(ResourceLocation var1, double var2, double var4, SoundCategory var6) {
      this.soundLocation = var1;
      this.eventVolume = var4;
      this.eventPitch = var2;
      this.category = var6;
   }

   public int getWeight() {
      int var2 = 0;

      for(ISoundEventAccessor var4 : client.util.DecompilerRuntime.<ISoundEventAccessor>asIterable(this.soundPool)) {
         var2 += var4.getWeight();
      }

      return var2;
   }

   public SoundPoolEntry cloneEntry() {
      int var2 = this.getWeight();
      if (!this.soundPool.isEmpty() && var2 != 0) {
         int var3 = this.rnd.nextInt(var2);

         for(ISoundEventAccessor var5 : client.util.DecompilerRuntime.<ISoundEventAccessor>asIterable(this.soundPool)) {
            var3 -= var5.getWeight();
            if (var3 < 0) {
               SoundPoolEntry var6 = (SoundPoolEntry)var5.cloneEntry();
               var6.setPitch(var6.getPitch() * this.eventPitch);
               var6.setVolume(var6.getVolume() * this.eventVolume);
               return var6;
            }
         }

         return SoundHandler.missing_sound;
      } else {
         return SoundHandler.missing_sound;
      }
   }

   public void addSoundToEventPool(ISoundEventAccessor var1) {
      this.soundPool.add(var1);
   }

   public ResourceLocation getSoundEventLocation() {
      return this.soundLocation;
   }

   public SoundCategory getSoundCategory() {
      return this.category;
   }

   public Object cloneEntry2() {
      return this.cloneEntry();
   }
}
