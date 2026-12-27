package client.util;

import client.minecraft.ListNode;
import java.util.Iterator;

public class LinkedNodeIterator implements Iterator {
   ListNode listNode;
   final NodeList nodeList;
   public static final String REMOVE = "remove";

   LinkedNodeIterator(NodeList var1) {
      this.nodeList = var1;
      this.listNode = this.nodeList.getListNode();
   }

   public boolean hasNext() {
      return this.listNode != null;
   }

   public ListNode getListNode() {
      ListNode var1 = this.listNode;
      if (this.listNode != null) {
         this.listNode = this.listNode.listNode_2;
      }

      return var1;
   }

   public void remove() {
      throw new UnsupportedOperationException("remove");
   }

   public Object next() {
      return this.getListNode();
   }
}
