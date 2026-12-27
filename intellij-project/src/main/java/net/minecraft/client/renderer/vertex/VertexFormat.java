package net.minecraft.client.renderer.vertex;

import com.google.common.collect.Lists;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VertexFormat {
   public static final Logger LOGGER = LogManager.getLogger();
   public final List elements = Lists.newArrayList();
   public final List offsets = Lists.newArrayList();
   public int nextOffset = 0;
   public int colorElementOffset = -1;
   public List uvOffsetsById = Lists.newArrayList();
   public int normalElementOffset = -1;

   public VertexFormat(VertexFormat var1) {
      this();
      int var3 = 0;
      if (var3 < var1.getElementCount()) {
         this.addElement(var1.getElement(var3));
         var3++;
      }

      this.nextOffset = var1.getNextOffset();
   }

   public VertexFormat() {
   }

   public void clear() {
      this.elements.clear();
      this.offsets.clear();
      this.colorElementOffset = -1;
      this.uvOffsetsById.clear();
      this.normalElementOffset = -1;
      this.nextOffset = 0;
   }

   public VertexFormat addElement(VertexFormatElement var1) {
      if (var1.isPositionElement() && this.hasPosition()) {
         LOGGER.warn("VertexFormat error: Trying to add a position VertexFormatElement when one already exists, ignoring.");
         return this;
      }

      this.elements.add(var1);
      this.offsets.add(this.nextOffset);
      switch (VertexFormat$1.J[var1.getUsage().ordinal()]) {
         case 1:
            this.normalElementOffset = this.nextOffset;
            break;
         case 2:
            this.colorElementOffset = this.nextOffset;
            break;
         case 3:
            this.uvOffsetsById.add(var1.t(), this.nextOffset);
      }

      this.nextOffset = this.nextOffset + var1.getSize();
      return this;
   }

   public boolean hasNormal() {
      return this.normalElementOffset >= 0;
   }

   public int getNormalOffset() {
      return this.normalElementOffset;
   }

   public boolean hasColor() {
      return this.colorElementOffset >= 0;
   }

   public int getColorOffset() {
      return this.colorElementOffset;
   }

   public boolean hasUvOffset(int var1) {
      return this.uvOffsetsById.size() - 1 >= var1;
   }

   public int getUvOffsetById(int var1) {
      return (Integer)this.uvOffsetsById.get(var1);
   }

   @Override
   public String toString() {
      String var2 = "format: " + this.elements.size() + " elements: ";
      int var3 = 0;
      if (var3 < this.elements.size()) {
         var2 = var2 + ((VertexFormatElement)this.elements.get(var3)).toString();
         if (var3 != this.elements.size() - 1) {
            var2 = var2 + " ";
         }

         var3++;
      }

      return var2;
   }

   public boolean hasPosition() {
      int var1 = 0;

      for (int var2 = this.elements.size(); var1 < var2; var1++) {
         VertexFormatElement var3 = (VertexFormatElement)this.elements.get(var1);
         if (var3.isPositionElement()) {
            return true;
         }
      }

      return false;
   }

   public int getIntegerSize() {
      return this.getNextOffset() / 4;
   }

   public int getNextOffset() {
      return this.nextOffset;
   }

   public List getElements() {
      return this.elements;
   }

   public int getElementCount() {
      return this.elements.size();
   }

   public VertexFormatElement getElement(int var1) {
      return (VertexFormatElement)this.elements.get(var1);
   }

   public int getOffset(int var1) {
      return (Integer)this.offsets.get(var1);
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         VertexFormat var2 = (VertexFormat)var1;
         return this.nextOffset != var2.nextOffset ? false : (!this.elements.equals(var2.elements) ? false : this.offsets.equals(var2.offsets));
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int var2 = this.elements.hashCode();
      var2 = 31 * var2 + this.offsets.hashCode();
      return 31 * var2 + this.nextOffset;
   }
}
