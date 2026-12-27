package net.minecraft.client.renderer.block.model;

import org.lwjgl.util.vector.Vector3f;

public class ItemTransformVec3f {
   public static final ItemTransformVec3f DEFAULT = new ItemTransformVec3f(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));
   public final Vector3f L;
   public final Vector3f g;
   public final Vector3f scale;

   public ItemTransformVec3f(Vector3f var1, Vector3f var2, Vector3f var3) {
      this.L = new Vector3f(var1);
      this.g = new Vector3f(var2);
      this.scale = new Vector3f(var3);
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (this.getClass() != var1.getClass()) {
         return false;
      } else {
         ItemTransformVec3f var2 = (ItemTransformVec3f)var1;
         return !this.L.equals(var2.L) ? false : (!this.scale.equals(var2.scale) ? false : this.g.equals(var2.g));
      }
   }

   public int hashCode() {
      int var1 = this.L.hashCode();
      var1 = 31 * var1 + this.g.hashCode();
      var1 = 31 * var1 + this.scale.hashCode();
      return var1;
   }
}
