package net.minecraft.client.audio;

public class SoundEventAccessor implements ISoundEventAccessor {
   public final SoundPoolEntry entry;
   public final int weight;

   SoundEventAccessor(SoundPoolEntry var1, int var2) {
      this.entry = var1;
      this.weight = var2;
   }

   public int getWeight() {
      return this.weight;
   }

   public SoundPoolEntry cloneEntry() {
      return new SoundPoolEntry(this.entry);
   }

   public Object cloneEntry2() {
      return this.cloneEntry();
   }
}
