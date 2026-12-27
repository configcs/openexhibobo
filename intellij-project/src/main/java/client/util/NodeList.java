package client.util;

import client.minecraft.ListNode;
import java.util.Iterator;

public class NodeList {
   public ListNode listNode;
   public ListNode listNode_2;
   public int count;

   public void processListNode(ListNode var1) {
      this.processListNode_4(var1);
      if (this.isEmpty()) {
         this.listNode = var1;
         this.listNode_2 = var1;
      }

      ListNode var3 = this.listNode;
      var1.setListNode_2(var3);
      var3.setListNode(var1);
      this.listNode = var1;
      var1.setNodeList(this);
      ++this.count;
   }

   public void processListNode_2(ListNode var1) {
      this.processListNode_4(var1);
      if (this.isEmpty()) {
         this.listNode = var1;
         this.listNode_2 = var1;
      }

      ListNode var3 = this.listNode_2;
      var1.setListNode(var3);
      var3.setListNode_2(var1);
      this.listNode_2 = var1;
      var1.setNodeList(this);
      ++this.count;
   }

   public void insertAfter(ListNode var1, ListNode var2) {
      if (var1 == null) {
         this.processListNode(var2);
      }

      if (var1 == this.listNode_2) {
         this.processListNode_2(var2);
      }

      this.processListNode_3(var1);
      this.processListNode_4(var2);
      ListNode var4 = var1.getListNode_2();
      var1.setListNode_2(var2);
      var2.setListNode(var1);
      var4.setListNode(var2);
      var2.setListNode_2(var4);
      var2.setNodeList(this);
      ++this.count;
   }

   public ListNode getListNodeForListNode(ListNode var1) {
      this.processListNode_3(var1);
      ListNode var3 = var1.getListNode();
      ListNode var4 = var1.getListNode_2();
      if (var3 != null) {
         var3.setListNode_2(var4);
      }

      this.listNode = var4;
      if (var4 != null) {
         var4.setListNode(var3);
      }

      this.listNode_2 = var3;
      var1.setListNode((ListNode)null);
      var1.setListNode_2((ListNode)null);
      var1.setNodeList((NodeList)null);
      --this.count;
      return var1;
   }

   public void moveAfter(ListNode var1, ListNode var2) {
      this.getListNodeForListNode(var2);
      this.insertAfter(var1, var2);
   }

   public boolean isListNode(ListNode var1, ListNode var2, ListNode var3) {
      this.processListNode_3(var2);
      if (var3 != null) {
         this.processListNode_3(var3);
      }

      ListNode var5 = var2;
      if (var2 != null && var2 != var3) {
         if (var2 == var1) {
            return true;
         }

         var5 = var2.getListNode_2();
      }

      if (var5 != var3) {
         throw new IllegalArgumentException("Sublist is not linked, from: " + String.valueOf(var2) + ", to: " + String.valueOf(var3));
      } else {
         return false;
      }
   }

   public void processListNode_3(ListNode var1) {
      if (var1.nodeList != this) {
         String var10002 = String.valueOf(var1);
         String var10003 = String.valueOf(var1.nodeList);
         String var2 = String.valueOf(this);
         String var3 = var10003;
         String var4 = var10002;
         throw new IllegalArgumentException("Node has different parent, node: " + var4 + ", parent: " + var3 + ", this: " + var2);
      }
   }

   public void processListNode_4(ListNode var1) {
      if (var1.nodeList != null) {
         String var10002 = String.valueOf(var1);
         String var10003 = String.valueOf(var1.nodeList);
         String var2 = String.valueOf(this);
         String var3 = var10003;
         String var4 = var10002;
         throw new IllegalArgumentException("Node has different parent, node: " + var4 + ", parent: " + var3 + ", this: " + var2);
      }
   }

   public boolean isListNode(ListNode var1) {
      return var1.nodeList == this;
   }

   public Iterator getIterator() {
      LinkedNodeIterator var1 = new LinkedNodeIterator(this);
      return var1;
   }

   public ListNode getListNode() {
      return this.listNode;
   }

   public ListNode getListNode_2() {
      return this.listNode_2;
   }

   public int size() {
      return this.count;
   }

   public boolean isEmpty() {
      return this.count <= 0;
   }

   public String toString() {
      StringBuffer var2 = new StringBuffer();
      Iterator var3 = this.getIterator();
      if (var3.hasNext()) {
         ListNode var4 = (ListNode)var3.next();
         if (var2.length() > 0) {
            var2.append(", ");
         }

         var2.append(var4.getValue());
      }

      int var10000 = this.count;
      return var10000 + " [" + String.valueOf(var2) + "]";
   }
}
