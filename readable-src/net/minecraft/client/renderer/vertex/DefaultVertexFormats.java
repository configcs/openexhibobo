package net.minecraft.client.renderer.vertex;

import client.minecraft.ReflectorClass;
import client.util.ReflectorField;
import client.util.VertexFormatFactory;
import java.lang.reflect.Field;
import net.minecraft.src.Config;

public class DefaultVertexFormats {
   public static VertexFormat BLOCK = new VertexFormat();
   public static VertexFormat ITEM = new VertexFormat();
   public static final VertexFormat w;
   public static final VertexFormat P;
   public static ReflectorClass g;
   public static ReflectorField B;
   public static final VertexFormat W;
   public static final VertexFormat OLDMODEL_POSITION_TEX_NORMAL;
   public static final VertexFormat PARTICLE_POSITION_TEX_COLOR_LMAP;
   public static final VertexFormat POSITION;
   public static final VertexFormat POSITION_COLOR;
   public static final VertexFormat POSITION_TEX;
   public static final VertexFormat POSITION_NORMAL;
   public static final VertexFormat POSITION_TEX_COLOR;
   public static final VertexFormat POSITION_TEX_NORMAL;
   public static final VertexFormat T;
   public static final VertexFormat POSITION_TEX_COLOR_NORMAL;
   public static final VertexFormatElement POSITION_3F;
   public static final VertexFormatElement COLOR_4UB;
   public static final VertexFormatElement TEX_2F;
   public static final VertexFormatElement TEX_2S;
   public static final VertexFormatElement NORMAL_3B;
   public static final VertexFormatElement PADDING_1B;

   public static void k() {
      if (Config.isShaders()) {
         BLOCK = VertexFormatFactory.getVertexFormat();
         ITEM = VertexFormatFactory.getVertexFormat_2();
         if (!B.exists()) {
            return;
         }

         VertexFormatFactory.processVertexFormat((VertexFormat)B.getStaticValue());
      }

      BLOCK = w;
      ITEM = P;
      if (B.exists()) {
         VertexFormatFactory.copyElements(W, (VertexFormat)B.getStaticValue());
      }

   }

   public static Object r(ReflectorField var0) {
      try {
         Field var1 = var0.getField();
         if (var1 == null) {
            return null;
         } else {
            Object var2 = var1.get((Object)null);
            return var2;
         }
      } catch (Throwable var3) {
         var3.printStackTrace();
         return null;
      }
   }

   static {
      w = BLOCK;
      P = ITEM;
      g = new ReflectorClass("net.minecraftforge.client.model.Attributes");
      B = new ReflectorField(g, "DEFAULT_BAKED_FORMAT");
      W = VertexFormatFactory.getVertexFormatForVertexFormat((VertexFormat)r(B));
      OLDMODEL_POSITION_TEX_NORMAL = new VertexFormat();
      PARTICLE_POSITION_TEX_COLOR_LMAP = new VertexFormat();
      POSITION = new VertexFormat();
      POSITION_COLOR = new VertexFormat();
      POSITION_TEX = new VertexFormat();
      POSITION_NORMAL = new VertexFormat();
      POSITION_TEX_COLOR = new VertexFormat();
      POSITION_TEX_NORMAL = new VertexFormat();
      T = new VertexFormat();
      POSITION_TEX_COLOR_NORMAL = new VertexFormat();
      POSITION_3F = new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3);
      COLOR_4UB = new VertexFormatElement(0, VertexFormatElement$EnumType.UBYTE, VertexFormatElement$EnumUsage.COLOR, 4);
      TEX_2F = new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.UV, 2);
      TEX_2S = new VertexFormatElement(1, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.UV, 2);
      NORMAL_3B = new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.NORMAL, 3);
      PADDING_1B = new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.PADDING, 1);
      BLOCK.addElement(POSITION_3F);
      BLOCK.addElement(COLOR_4UB);
      BLOCK.addElement(TEX_2F);
      BLOCK.addElement(TEX_2S);
      ITEM.addElement(POSITION_3F);
      ITEM.addElement(COLOR_4UB);
      ITEM.addElement(TEX_2F);
      ITEM.addElement(NORMAL_3B);
      ITEM.addElement(PADDING_1B);
      OLDMODEL_POSITION_TEX_NORMAL.addElement(POSITION_3F);
      OLDMODEL_POSITION_TEX_NORMAL.addElement(TEX_2F);
      OLDMODEL_POSITION_TEX_NORMAL.addElement(NORMAL_3B);
      OLDMODEL_POSITION_TEX_NORMAL.addElement(PADDING_1B);
      PARTICLE_POSITION_TEX_COLOR_LMAP.addElement(POSITION_3F);
      PARTICLE_POSITION_TEX_COLOR_LMAP.addElement(TEX_2F);
      PARTICLE_POSITION_TEX_COLOR_LMAP.addElement(COLOR_4UB);
      PARTICLE_POSITION_TEX_COLOR_LMAP.addElement(TEX_2S);
      POSITION.addElement(POSITION_3F);
      POSITION_COLOR.addElement(POSITION_3F);
      POSITION_COLOR.addElement(COLOR_4UB);
      POSITION_TEX.addElement(POSITION_3F);
      POSITION_TEX.addElement(TEX_2F);
      POSITION_NORMAL.addElement(POSITION_3F);
      POSITION_NORMAL.addElement(NORMAL_3B);
      POSITION_NORMAL.addElement(PADDING_1B);
      POSITION_TEX_COLOR.addElement(POSITION_3F);
      POSITION_TEX_COLOR.addElement(TEX_2F);
      POSITION_TEX_COLOR.addElement(COLOR_4UB);
      POSITION_TEX_NORMAL.addElement(POSITION_3F);
      POSITION_TEX_NORMAL.addElement(TEX_2F);
      POSITION_TEX_NORMAL.addElement(NORMAL_3B);
      POSITION_TEX_NORMAL.addElement(PADDING_1B);
      T.addElement(POSITION_3F);
      T.addElement(TEX_2F);
      T.addElement(TEX_2S);
      T.addElement(COLOR_4UB);
      POSITION_TEX_COLOR_NORMAL.addElement(POSITION_3F);
      POSITION_TEX_COLOR_NORMAL.addElement(TEX_2F);
      POSITION_TEX_COLOR_NORMAL.addElement(COLOR_4UB);
      POSITION_TEX_COLOR_NORMAL.addElement(NORMAL_3B);
      POSITION_TEX_COLOR_NORMAL.addElement(PADDING_1B);
   }
}
