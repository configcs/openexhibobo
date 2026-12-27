package net.minecraft.client.audio;

public class SoundList$SoundEntry {
   public String name;
   public float h = 1.0F;
   public float j = 1.0F;
   public int weight = 1;
   public SoundList$SoundEntry$Type type;
   public boolean streaming;

   public SoundList$SoundEntry() {
      this.type = SoundList$SoundEntry$Type.FILE;
      this.streaming = false;
   }

   public String getSoundEntryName() {
      return this.name;
   }

   public void setSoundEntryName(String var1) {
      this.name = var1;
   }

   public float Q() {
      return this.h;
   }

   public void N(float var1) {
      this.h = var1;
   }

   public float X() {
      return this.j;
   }

   public void C(float var1) {
      this.j = var1;
   }

   public int getSoundEntryWeight() {
      return this.weight;
   }

   public void setSoundEntryWeight(int var1) {
      this.weight = var1;
   }

   public SoundList$SoundEntry$Type getSoundEntryType() {
      return this.type;
   }

   public void setSoundEntryType(SoundList$SoundEntry$Type var1) {
      this.type = var1;
   }

   public boolean isStreaming() {
      return this.streaming;
   }

   public void setStreaming(boolean var1) {
      this.streaming = var1;
   }
}
