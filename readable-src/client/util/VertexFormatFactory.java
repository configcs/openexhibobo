package client.util;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumType;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;

public class VertexFormatFactory {
   public static final int VALUE;
   public static final int VALUE_2;
   public static final int VALUE_3;
   public static final int VALUE_4;
   public static final VertexFormat vertexFormat;

   public static VertexFormat getVertexFormat() {
      VertexFormat var0 = new VertexFormat();
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.UBYTE, VertexFormatElement$EnumUsage.COLOR, 4));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.UV, 2));
      var0.addElement(new VertexFormatElement(1, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.UV, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.NORMAL, 3));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.PADDING, 1));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.PADDING, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      return var0;
   }

   public static VertexFormat getVertexFormat_2() {
      VertexFormat var0 = new VertexFormat();
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.UBYTE, VertexFormatElement$EnumUsage.COLOR, 4));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.UV, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.NORMAL, 3));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.PADDING, 1));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.PADDING, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      return var0;
   }

   public static VertexFormat getVertexFormat_3() {
      VertexFormat var0 = new VertexFormat();
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.UBYTE, VertexFormatElement$EnumUsage.PADDING, 4));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.UV, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.NORMAL, 3));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.PADDING, 1));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.PADDING, 2));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      return var0;
   }

   public static void processVertexFormat(VertexFormat var0) {
      if (var0 != null) {
         var0.clear();
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.UBYTE, VertexFormatElement$EnumUsage.COLOR, 4));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.UV, 2));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 2));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.NORMAL, 3));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.PADDING, 1));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.PADDING, 2));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
         var0.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.PADDING, 4));
      }

   }

   public static VertexFormat getVertexFormatForVertexFormat(VertexFormat var0) {
      if (var0 == null) {
         return null;
      } else {
         VertexFormat var1 = new VertexFormat();
         copyElements(var0, var1);
         return var1;
      }
   }

   public static void copyElements(VertexFormat var0, VertexFormat var1) {
      if (var0 != null && var1 != null) {
         var1.clear();

         for(int var2 = 0; var2 < var0.getElementCount(); ++var2) {
            var1.addElement(var0.getElement(var2));
         }
      }

   }

   static {
      long[] var0 = new long[]{3306849824048939020L, -6860641013279490038L, 2074552659477528584L, -3998059264844234738L};
      VALUE_2 = (int)var0[2];
      VALUE_4 = (int)var0[0];
      VALUE = (int)var0[3];
      VALUE_3 = (int)var0[1];
      vertexFormat = getVertexFormat_3();
   }
}
