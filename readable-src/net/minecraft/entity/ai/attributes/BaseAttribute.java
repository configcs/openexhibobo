package net.minecraft.entity.ai.attributes;

public abstract class BaseAttribute implements IAttribute {
   public final IAttribute t;
   public final String unlocalizedName;
   public final double defaultValue;
   public boolean shouldWatch;
   public static final String a = "Name cannot be null!";

   public BaseAttribute(IAttribute var1, String var2, double var3) {
      this.t = var1;
      this.unlocalizedName = var2;
      this.defaultValue = var3;
      if (var2 == null) {
         throw new IllegalArgumentException("Name cannot be null!");
      }
   }

   public String getAttributeUnlocalizedName() {
      return this.unlocalizedName;
   }

   public double getDefaultValue() {
      return this.defaultValue;
   }

   public boolean getShouldWatch() {
      return this.shouldWatch;
   }

   public BaseAttribute setShouldWatch(boolean var1) {
      this.shouldWatch = var1;
      return this;
   }

   public IAttribute J() {
      return this.t;
   }

   public int hashCode() {
      return this.unlocalizedName.hashCode();
   }

   public boolean equals(Object var1) {
      return var1 instanceof IAttribute && this.unlocalizedName.equals(((IAttribute)var1).getAttributeUnlocalizedName());
   }
}
