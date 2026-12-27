package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public abstract class PositionedSound implements ISound {
   public final ResourceLocation positionedSoundLocation;
   public float W = 1.0F;
   public float o = 1.0F;
   public float G;
   public float a;
   public float s;
   public boolean repeat = false;
   public int repeatDelay = 0;
   public ISound$AttenuationType attenuationType;

   public PositionedSound(ResourceLocation var1) {
      this.attenuationType = ISound$AttenuationType.LINEAR;
      this.positionedSoundLocation = var1;
   }

   public ResourceLocation getSoundLocation() {
      return this.positionedSoundLocation;
   }

   public boolean canRepeat() {
      return this.repeat;
   }

   public int getRepeatDelay() {
      return this.repeatDelay;
   }

   public float G() {
      return this.W;
   }

   public float y() {
      return this.o;
   }

   public float H() {
      return this.G;
   }

   public float a() {
      return this.a;
   }

   public float m() {
      return this.s;
   }

   public ISound$AttenuationType getAttenuationType() {
      return this.attenuationType;
   }
}
