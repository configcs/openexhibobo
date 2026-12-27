package client.minecraft;

import client.util.NodeList;

public class ListNode {
   public final Object value;
   public ListNode listNode;
   public ListNode listNode_2;
   public NodeList nodeList;

   public ListNode(Object var1) {
      this.value = var1;
   }

   public Object getValue() {
      return this.value;
   }

   public ListNode getListNode() {
      return this.listNode;
   }

   public ListNode getListNode_2() {
      return this.listNode_2;
   }

   public void setListNode(ListNode var1) {
      this.listNode = var1;
   }

   public void setListNode_2(ListNode var1) {
      this.listNode_2 = var1;
   }

   public void setNodeList(NodeList var1) {
      this.nodeList = var1;
   }

   public String toString() {
      return "" + String.valueOf(this.value);
   }
}
