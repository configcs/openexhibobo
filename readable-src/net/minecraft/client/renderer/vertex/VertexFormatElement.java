package net.minecraft.client.renderer.vertex;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VertexFormatElement {
   public static final Logger LOGGER = LogManager.getLogger();
   public final VertexFormatElement$EnumType type;
   public final VertexFormatElement$EnumUsage usage;
   public int d;
   public int elementCount;
   public static final String a = "Multiple vertex elements of the same type other than UVs are not supported. Forcing type to UV.";

   public VertexFormatElement(int var1, VertexFormatElement$EnumType var2, VertexFormatElement$EnumUsage var3, int var4) {
      if (!this.M(var1, var3)) {
         LOGGER.warn("Multiple vertex elements of the same type other than UVs are not supported. Forcing type to UV.");
         this.usage = VertexFormatElement$EnumUsage.UV;
      } else {
         this.usage = var3;
      }

      this.type = var2;
      this.d = var1;
      this.elementCount = var4;
   }

   public final boolean M(int var1, VertexFormatElement$EnumUsage var2) {
      return var1 == 0 || var2 == VertexFormatElement$EnumUsage.UV;
   }

   public final VertexFormatElement$EnumType getType() {
      return this.type;
   }

   public final VertexFormatElement$EnumUsage getUsage() {
      return this.usage;
   }

   public final int getElementCount() {
      return this.elementCount;
   }

   public final int t() {
      return this.d;
   }

   public String toString() {
      int var10000 = this.elementCount;
      return var10000 + "," + this.usage.getDisplayName() + "," + this.type.getDisplayName();
   }

   public final int getSize() {
      return this.type.z() * this.elementCount;
   }

   public final boolean isPositionElement() {
      return this.usage == VertexFormatElement$EnumUsage.POSITION;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         VertexFormatElement var2 = (VertexFormatElement)var1;
         return this.elementCount != var2.elementCount ? false : (this.d != var2.d ? false : (this.type != var2.type ? false : this.usage == var2.usage));
      } else {
         return false;
      }
   }

   public int hashCode() {
      int var2 = this.type.hashCode();
      var2 = 31 * var2 + this.usage.hashCode();
      var2 = 31 * var2 + this.d;
      var2 = 31 * var2 + this.elementCount;
      return var2;
   }
}
