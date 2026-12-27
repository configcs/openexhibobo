package client.misc;

import java.lang.reflect.Array;
import java.util.ArrayDeque;
import net.minecraft.block.state.IBlockState;
import net.minecraft.src.Config;

public class AllocationBenchmark {
   public static final ArrayDeque arrayDeque = new ArrayDeque();
   public static final int MAX_POOL_SIZE = 10;

   public static synchronized int[] computeValueArray(int var0) {
      int[] var1 = (int[])arrayDeque.pollLast();
      if (var1 == null || var1.length < var0) {
         var1 = new int[var0];
      }

      return var1;
   }

   public static synchronized void releaseArray(int[] var0) {
      if (arrayDeque.size() < 10) {
         arrayDeque.add(var0);
      }

   }

   public static void main(String[] var0) throws Exception {
      short var2 = 4096;
      int var3 = 500000;
      benchmarkNew(var2, var3);
      benchmarkClone(var2, var3);
      benchmarkNewObj(var2, var3);
      benchmarkCloneObj(var2, var3);
      benchmarkNewObjDynamic(IBlockState.class, var2, var3);
      long var4 = benchmarkNew(var2, var3);
      long var6 = benchmarkClone(var2, var3);
      long var8 = benchmarkNewObj(var2, var3);
      long var10 = benchmarkCloneObj(var2, var3);
      long var12 = benchmarkNewObjDynamic(IBlockState.class, var2, var3);
      Config.info("New: " + var4);
      Config.info("Clone: " + var6);
      Config.info("NewObj: " + var8);
      Config.info("CloneObj: " + var10);
      Config.info("NewObjDyn: " + var12);
   }

   public static long benchmarkClone(int var0, int var1) {
      long var3 = System.currentTimeMillis();
      int[] var5 = new int[var0];
      int var6 = 0;
      if (var6 < var1) {
         int[] var7 = (int[])var5.clone();
         ++var6;
      }

      long var9 = System.currentTimeMillis();
      return var9 - var3;
   }

   public static long benchmarkNew(int var0, int var1) {
      long var3 = System.currentTimeMillis();
      int var5 = 0;
      if (var5 < var1) {
         int[] var6 = (int[])Array.newInstance(Integer.TYPE, var0);
         ++var5;
      }

      long var8 = System.currentTimeMillis();
      return var8 - var3;
   }

   public static long benchmarkCloneObj(int var0, int var1) {
      long var3 = System.currentTimeMillis();
      IBlockState[] var5 = new IBlockState[var0];
      int var6 = 0;
      if (var6 < var1) {
         IBlockState[] var7 = (IBlockState[])var5.clone();
         ++var6;
      }

      long var9 = System.currentTimeMillis();
      return var9 - var3;
   }

   public static long benchmarkNewObj(int var0, int var1) {
      long var3 = System.currentTimeMillis();
      int var5 = 0;
      if (var5 < var1) {
         IBlockState[] var6 = new IBlockState[var0];
         ++var5;
      }

      long var8 = System.currentTimeMillis();
      return var8 - var3;
   }

   public static long benchmarkNewObjDynamic(Class var0, int var1, int var2) {
      long var4 = System.currentTimeMillis();
      int var6 = 0;
      if (var6 < var2) {
         Object[] var7 = (Object[])Array.newInstance(var0, var1);         ++var6;
      }

      long var9 = System.currentTimeMillis();
      return var9 - var4;
   }
}
