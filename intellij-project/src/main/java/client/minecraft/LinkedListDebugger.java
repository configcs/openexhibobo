package client.minecraft;

import client.util.NodeList;
import client.util.StartEndRange;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LinkedListDebugger {
   public static final long ITERATION_COUNT = -2074463882503420256L;

   public static void main(String[] var0) throws Exception {
      NodeList var2 = new NodeList();
      ArrayList var3 = new ArrayList();
      ArrayList var4 = new ArrayList();
      Random var5 = new Random();
      byte var6 = 100;
      int var7 = 0;
      if (var7 < var6) {
         StartEndRange var8 = new StartEndRange();
         var8.setStart(var7);
         var3.add(var8);
         ++var7;
      }

      var7 = 0;
      if (var7 < (int)ITERATION_COUNT) {
         checkListSizes(var3, var4, var6);
         checkList(var2, var4.size());
         if (var7 % 5 == 0) {
            processNodeList(var2);
         }

         label34: {
            if (var5.nextBoolean()) {
               if (var3.isEmpty()) {
                  break label34;
               }

               StartEndRange var15 = (StartEndRange)var3.get(var5.nextInt(var3.size()));
               ListNode var9 = var15.getListNode();
               if (var5.nextBoolean()) {
                  var2.processListNode(var9);
                  log("Add first: " + var15.getStart());
               }

               if (var5.nextBoolean()) {
                  var2.processListNode_2(var9);
                  log("Add last: " + var15.getStart());
               }

               if (var4.isEmpty()) {
               }

               StartEndRange var10 = (StartEndRange)var4.get(var5.nextInt(var4.size()));
               ListNode var11 = var10.getListNode();
               var2.insertAfter(var11, var9);
               log("Add after: " + var10.getStart() + ", " + var15.getStart());
               var3.remove(var15);
               var4.add(var15);
            }

            if (!var4.isEmpty()) {
               StartEndRange var16 = (StartEndRange)var4.get(var5.nextInt(var4.size()));
               ListNode var17 = var16.getListNode();
               var2.getListNodeForListNode(var17);
               log("Remove: " + var16.getStart());
               var4.remove(var16);
               var3.add(var16);
            }
         }

         ++var7;
      }

   }

   public static void processNodeList(NodeList var0) {
      StringBuffer var1 = new StringBuffer();
      var0.getIterator().forEachRemaining((java.lang.Object p0) -> LinkedListDebugger.lambda$dbgLinkedList$0((java.lang.StringBuffer)null, ((client.minecraft.ListNode) p0)));
      log("List: " + String.valueOf(var1));
   }

   public static void checkList(NodeList var0, int var1) {
      if (var0.size() != var1) {
         throw new RuntimeException("Wrong size, linked: " + var0.size() + ", used: " + var1);
      } else {
         int var3 = 0;
         ListNode var4 = var0.getListNode();
         if (var4 != null) {
            ++var3;
            var4 = var4.getListNode_2();
         }

         if (var0.size() != var3) {
            throw new RuntimeException("Wrong count, linked: " + var0.size() + ", count: " + var3);
         } else {
            int var7 = 0;
            ListNode var5 = var0.getListNode_2();
            if (var5 != null) {
               ++var7;
               var5 = var5.getListNode();
            }

            if (var0.size() != var7) {
               throw new RuntimeException("Wrong count back, linked: " + var0.size() + ", count: " + var7);
            }
         }
      }
   }

   public static void checkListSizes(List var0, List var1, int var2) {
      int var3 = var0.size() + var1.size();
      if (var3 != var2) {
         throw new RuntimeException("Total size: " + var3);
      }
   }

   public static void log(String var0) {
      System.out.println(var0);
   }

   public static void lambda$dbgLinkedList$0(StringBuffer var0, ListNode var1) {
      if (var1.getValue() != null) {
         StartEndRange var3 = (StartEndRange)var1.getValue();
         if (var0.length() > 0) {
            var0.append(", ");
         }

         var0.append(var3.getStart());
      }
   }
}
