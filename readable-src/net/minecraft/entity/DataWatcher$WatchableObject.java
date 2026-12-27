package net.minecraft.entity;

public class DataWatcher$WatchableObject {
   public final int D;
   public final int E;
   public Object watchedObject;
   public boolean watched;

   public DataWatcher$WatchableObject(int var1, int var2, Object var3) {
      this.E = var2;
      this.watchedObject = var3;
      this.D = var1;
      this.watched = true;
   }

   public int j() {
      return this.E;
   }

   public void setObject(Object var1) {
      this.watchedObject = var1;
   }

   public Object getObject() {
      return this.watchedObject;
   }

   public int M() {
      return this.D;
   }

   public boolean isWatched() {
      return this.watched;
   }

   public void setWatched(boolean var1) {
      this.watched = var1;
   }
}
