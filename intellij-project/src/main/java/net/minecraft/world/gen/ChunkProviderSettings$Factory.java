package net.minecraft.world.gen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class ChunkProviderSettings$Factory {
   static final Gson JSON_ADAPTER = (new GsonBuilder()).registerTypeAdapter(ChunkProviderSettings$Factory.class, new ChunkProviderSettings$Serializer()).create();
   public float ty = 684.412F;
   public float r = 684.412F;
   public float tT = 512.0F;
   public float l = 512.0F;
   public float W = 200.0F;
   public float tu = 200.0F;
   public float tk = 0.5F;
   public float T = 80.0F;
   public float H = 160.0F;
   public float V = 80.0F;
   public float n = 8.5F;
   public float t0 = 12.0F;
   public float y = 1.0F;
   public float t6 = 0.0F;
   public float F = 1.0F;
   public float E = 0.0F;
   public int c = 63;
   public boolean tV = true;
   public boolean P = true;
   public int G = 8;
   public boolean te = true;
   public boolean tS = true;
   public boolean w = true;
   public boolean L = true;
   public boolean tl = true;
   public boolean tW = true;
   public boolean tL = true;
   public int t8 = 4;
   public boolean m = true;
   public int U = 80;
   public boolean q = false;
   public int p = -1;
   public int Q = 4;
   public int Y = 4;
   public int k = 33;
   public int O = 10;
   public int Z = 0;
   public int g = 256;
   public int A = 33;
   public int d = 8;
   public int tU = 0;
   public int z = 256;
   public int X = 33;
   public int tF = 10;
   public int t2 = 0;
   public int D = 80;
   public int S = 33;
   public int tX = 10;
   public int s = 0;
   public int t1 = 80;
   public int h = 33;
   public int tR = 10;
   public int C = 0;
   public int R = 80;
   public int e = 17;
   public int K = 20;
   public int th = 0;
   public int B = 128;
   public int v = 9;
   public int a = 20;
   public int o = 0;
   public int i = 64;
   public int b = 9;
   public int t5 = 2;
   public int tv = 0;
   public int u = 32;
   public int x = 8;
   public int tQ = 8;
   public int td = 0;
   public int M = 16;
   public int I = 8;
   public int J = 1;
   public int N = 0;
   public int tJ = 16;
   public int t = 7;
   public int j = 1;
   public int tx = 16;
   public int f = 16;

   public static ChunkProviderSettings$Factory jsonToFactory(String var0) {
      if (var0.length() == 0) {
         return new ChunkProviderSettings$Factory();
      } else {
         try {
            return (ChunkProviderSettings$Factory)JSON_ADAPTER.fromJson(var0, ChunkProviderSettings$Factory.class);
         } catch (Exception var2) {
            return new ChunkProviderSettings$Factory();
         }
      }
   }

   public String toString() {
      return JSON_ADAPTER.toJson(this);
   }

   public ChunkProviderSettings$Factory() {
      this.I();
   }

   public void I() {
      this.ty = 684.412F;
      this.r = 684.412F;
      this.tT = 512.0F;
      this.l = 512.0F;
      this.W = 200.0F;
      this.tu = 200.0F;
      this.tk = 0.5F;
      this.T = 80.0F;
      this.H = 160.0F;
      this.V = 80.0F;
      this.n = 8.5F;
      this.t0 = 12.0F;
      this.y = 1.0F;
      this.t6 = 0.0F;
      this.F = 1.0F;
      this.E = 0.0F;
      this.c = 63;
      this.tV = true;
      this.P = true;
      this.G = 8;
      this.te = true;
      this.tS = true;
      this.w = true;
      this.L = true;
      this.tl = true;
      this.tW = true;
      this.tL = true;
      this.t8 = 4;
      this.m = true;
      this.U = 80;
      this.q = false;
      this.p = -1;
      this.Q = 4;
      this.Y = 4;
      this.k = 33;
      this.O = 10;
      this.Z = 0;
      this.g = 256;
      this.A = 33;
      this.d = 8;
      this.tU = 0;
      this.z = 256;
      this.X = 33;
      this.tF = 10;
      this.t2 = 0;
      this.D = 80;
      this.S = 33;
      this.tX = 10;
      this.s = 0;
      this.t1 = 80;
      this.h = 33;
      this.tR = 10;
      this.C = 0;
      this.R = 80;
      this.e = 17;
      this.K = 20;
      this.th = 0;
      this.B = 128;
      this.v = 9;
      this.a = 20;
      this.o = 0;
      this.i = 64;
      this.b = 9;
      this.t5 = 2;
      this.tv = 0;
      this.u = 32;
      this.x = 8;
      this.tQ = 8;
      this.td = 0;
      this.M = 16;
      this.I = 8;
      this.J = 1;
      this.N = 0;
      this.tJ = 16;
      this.t = 7;
      this.j = 1;
      this.tx = 16;
      this.f = 16;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         ChunkProviderSettings$Factory var2 = (ChunkProviderSettings$Factory)var1;
         return this.tR != var2.tR ? false : (this.R != var2.R ? false : (this.C != var2.C ? false : (this.h != var2.h ? false : (Float.compare(var2.n, this.n) != 0 ? false : (Float.compare(var2.t6, this.t6) != 0 ? false : (Float.compare(var2.y, this.y) != 0 ? false : (Float.compare(var2.E, this.E) != 0 ? false : (Float.compare(var2.F, this.F) != 0 ? false : (this.Q != var2.Q ? false : (this.K != var2.K ? false : (this.B != var2.B ? false : (this.th != var2.th ? false : (this.e != var2.e ? false : (Float.compare(var2.ty, this.ty) != 0 ? false : (Float.compare(var2.tk, this.tk) != 0 ? false : (Float.compare(var2.W, this.W) != 0 ? false : (Float.compare(var2.tu, this.tu) != 0 ? false : (this.J != var2.J ? false : (this.tJ != var2.tJ ? false : (this.N != var2.N ? false : (this.I != var2.I ? false : (this.tX != var2.tX ? false : (this.t1 != var2.t1 ? false : (this.s != var2.s ? false : (this.S != var2.S ? false : (this.O != var2.O ? false : (this.g != var2.g ? false : (this.Z != var2.Z ? false : (this.k != var2.k ? false : (this.G != var2.G ? false : (this.p != var2.p ? false : (this.t5 != var2.t5 ? false : (this.u != var2.u ? false : (this.tv != var2.tv ? false : (this.b != var2.b ? false : (this.tF != var2.tF ? false : (this.D != var2.D ? false : (this.t2 != var2.t2 ? false : (this.X != var2.X ? false : (this.d != var2.d ? false : (this.z != var2.z ? false : (this.tU != var2.tU ? false : (this.A != var2.A ? false : (Float.compare(var2.r, this.r) != 0 ? false : (this.a != var2.a ? false : (this.i != var2.i ? false : (this.o != var2.o ? false : (this.v != var2.v ? false : (this.tx != var2.tx ? false : (this.j != var2.j ? false : (this.t != var2.t ? false : (this.f != var2.f ? false : (this.U != var2.U ? false : (Float.compare(var2.l, this.l) != 0 ? false : (Float.compare(var2.T, this.T) != 0 ? false : (Float.compare(var2.H, this.H) != 0 ? false : (Float.compare(var2.V, this.V) != 0 ? false : (this.tQ != var2.tQ ? false : (this.M != var2.M ? false : (this.td != var2.td ? false : (this.x != var2.x ? false : (this.Y != var2.Y ? false : (this.c != var2.c ? false : (Float.compare(var2.t0, this.t0) != 0 ? false : (Float.compare(var2.tT, this.tT) != 0 ? false : (this.tV != var2.tV ? false : (this.P != var2.P ? false : (this.m != var2.m ? false : (this.q != var2.q ? false : (this.w != var2.w ? false : (this.tW != var2.tW ? false : (this.te != var2.te ? false : (this.L != var2.L ? false : (this.tl != var2.tl ? false : (this.tS != var2.tS ? false : (this.tL != var2.tL ? false : this.t8 == var2.t8))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))))));
      } else {
         return false;
      }
   }

   public int hashCode() {
      int var2 = this.ty != 0.0F ? Float.floatToIntBits(this.ty) : 0;
      var2 = 31 * var2 + (this.r != 0.0F ? Float.floatToIntBits(this.r) : 0);
      var2 = 31 * var2 + (this.tT != 0.0F ? Float.floatToIntBits(this.tT) : 0);
      var2 = 31 * var2 + (this.l != 0.0F ? Float.floatToIntBits(this.l) : 0);
      var2 = 31 * var2 + (this.W != 0.0F ? Float.floatToIntBits(this.W) : 0);
      var2 = 31 * var2 + (this.tu != 0.0F ? Float.floatToIntBits(this.tu) : 0);
      var2 = 31 * var2 + (this.tk != 0.0F ? Float.floatToIntBits(this.tk) : 0);
      var2 = 31 * var2 + (this.T != 0.0F ? Float.floatToIntBits(this.T) : 0);
      var2 = 31 * var2 + (this.H != 0.0F ? Float.floatToIntBits(this.H) : 0);
      var2 = 31 * var2 + (this.V != 0.0F ? Float.floatToIntBits(this.V) : 0);
      var2 = 31 * var2 + (this.n != 0.0F ? Float.floatToIntBits(this.n) : 0);
      var2 = 31 * var2 + (this.t0 != 0.0F ? Float.floatToIntBits(this.t0) : 0);
      var2 = 31 * var2 + (this.y != 0.0F ? Float.floatToIntBits(this.y) : 0);
      var2 = 31 * var2 + (this.t6 != 0.0F ? Float.floatToIntBits(this.t6) : 0);
      var2 = 31 * var2 + (this.F != 0.0F ? Float.floatToIntBits(this.F) : 0);
      var2 = 31 * var2 + (this.E != 0.0F ? Float.floatToIntBits(this.E) : 0);
      var2 = 31 * var2 + this.c;
      var2 = 31 * var2 + (this.tV ? 1 : 0);
      var2 = 31 * var2 + (this.P ? 1 : 0);
      var2 = 31 * var2 + this.G;
      var2 = 31 * var2 + (this.te ? 1 : 0);
      var2 = 31 * var2 + (this.tS ? 1 : 0);
      var2 = 31 * var2 + (this.w ? 1 : 0);
      var2 = 31 * var2 + (this.L ? 1 : 0);
      var2 = 31 * var2 + (this.tl ? 1 : 0);
      var2 = 31 * var2 + (this.tW ? 1 : 0);
      var2 = 31 * var2 + (this.tL ? 1 : 0);
      var2 = 31 * var2 + this.t8;
      var2 = 31 * var2 + (this.m ? 1 : 0);
      var2 = 31 * var2 + this.U;
      var2 = 31 * var2 + (this.q ? 1 : 0);
      var2 = 31 * var2 + this.p;
      var2 = 31 * var2 + this.Q;
      var2 = 31 * var2 + this.Y;
      var2 = 31 * var2 + this.k;
      var2 = 31 * var2 + this.O;
      var2 = 31 * var2 + this.Z;
      var2 = 31 * var2 + this.g;
      var2 = 31 * var2 + this.A;
      var2 = 31 * var2 + this.d;
      var2 = 31 * var2 + this.tU;
      var2 = 31 * var2 + this.z;
      var2 = 31 * var2 + this.X;
      var2 = 31 * var2 + this.tF;
      var2 = 31 * var2 + this.t2;
      var2 = 31 * var2 + this.D;
      var2 = 31 * var2 + this.S;
      var2 = 31 * var2 + this.tX;
      var2 = 31 * var2 + this.s;
      var2 = 31 * var2 + this.t1;
      var2 = 31 * var2 + this.h;
      var2 = 31 * var2 + this.tR;
      var2 = 31 * var2 + this.C;
      var2 = 31 * var2 + this.R;
      var2 = 31 * var2 + this.e;
      var2 = 31 * var2 + this.K;
      var2 = 31 * var2 + this.th;
      var2 = 31 * var2 + this.B;
      var2 = 31 * var2 + this.v;
      var2 = 31 * var2 + this.a;
      var2 = 31 * var2 + this.o;
      var2 = 31 * var2 + this.i;
      var2 = 31 * var2 + this.b;
      var2 = 31 * var2 + this.t5;
      var2 = 31 * var2 + this.tv;
      var2 = 31 * var2 + this.u;
      var2 = 31 * var2 + this.x;
      var2 = 31 * var2 + this.tQ;
      var2 = 31 * var2 + this.td;
      var2 = 31 * var2 + this.M;
      var2 = 31 * var2 + this.I;
      var2 = 31 * var2 + this.J;
      var2 = 31 * var2 + this.N;
      var2 = 31 * var2 + this.tJ;
      var2 = 31 * var2 + this.t;
      var2 = 31 * var2 + this.j;
      var2 = 31 * var2 + this.tx;
      var2 = 31 * var2 + this.f;
      return var2;
   }

   public ChunkProviderSettings g() {
      return new ChunkProviderSettings(this);
   }
}
