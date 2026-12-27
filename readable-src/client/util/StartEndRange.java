package client.util;

import client.minecraft.ListNode;

public class StartEndRange {
   public int start = -1;
   public int length = 0;
   public final ListNode listNode = new ListNode(this);

   public int getStart() {
      return this.start;
   }

   public int getLength() {
      return this.length;
   }

   public int getEnd() {
      return this.start + this.length;
   }

   public void setStart(int var1) {
      this.start = var1;
   }

   public void setLength(int var1) {
      this.length = var1;
   }

   public ListNode getListNode() {
      return this.listNode;
   }

   public StartEndRange getStartEndRange_2() {
      ListNode var1 = this.listNode.getListNode();
      return var1 == null ? null : (StartEndRange)var1.getValue();
   }

   public StartEndRange getStartEndRange() {
      ListNode var1 = this.listNode.getListNode_2();
      return var1 == null ? null : (StartEndRange)var1.getValue();
   }

   public String toString() {
      return this.start + "/" + this.length + "/" + (this.start + this.length);
   }
}
