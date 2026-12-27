package net.minecraft.realms;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumType;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;

public class RealmsDefaultVertexFormat {
   public static final RealmsVertexFormat j = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat V = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat a = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat y = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat C = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat n = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat s = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat B = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat U = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat g = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat v = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormat d = new RealmsVertexFormat(new VertexFormat());
   public static final RealmsVertexFormatElement t;
   public static final RealmsVertexFormatElement J;
   public static final RealmsVertexFormatElement T;
   public static final RealmsVertexFormatElement L;
   public static final RealmsVertexFormatElement X;
   public static final RealmsVertexFormatElement l;

   static {
      t = new RealmsVertexFormatElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3));
      J = new RealmsVertexFormatElement(new VertexFormatElement(0, VertexFormatElement$EnumType.UBYTE, VertexFormatElement$EnumUsage.COLOR, 4));
      T = new RealmsVertexFormatElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.UV, 2));
      L = new RealmsVertexFormatElement(new VertexFormatElement(1, VertexFormatElement$EnumType.SHORT, VertexFormatElement$EnumUsage.UV, 2));
      X = new RealmsVertexFormatElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.NORMAL, 3));
      l = new RealmsVertexFormatElement(new VertexFormatElement(0, VertexFormatElement$EnumType.BYTE, VertexFormatElement$EnumUsage.PADDING, 1));
      j.addElement(t);
      j.addElement(J);
      j.addElement(T);
      j.addElement(L);
      V.addElement(t);
      V.addElement(J);
      V.addElement(T);
      V.addElement(X);
      V.addElement(l);
      a.addElement(t);
      a.addElement(T);
      a.addElement(X);
      a.addElement(l);
      y.addElement(t);
      y.addElement(T);
      y.addElement(J);
      y.addElement(L);
      C.addElement(t);
      n.addElement(t);
      n.addElement(J);
      s.addElement(t);
      s.addElement(T);
      B.addElement(t);
      B.addElement(X);
      B.addElement(l);
      U.addElement(t);
      U.addElement(T);
      U.addElement(J);
      g.addElement(t);
      g.addElement(T);
      g.addElement(X);
      g.addElement(l);
      v.addElement(t);
      v.addElement(T);
      v.addElement(L);
      v.addElement(J);
      d.addElement(t);
      d.addElement(T);
      d.addElement(J);
      d.addElement(X);
      d.addElement(l);
   }
}
