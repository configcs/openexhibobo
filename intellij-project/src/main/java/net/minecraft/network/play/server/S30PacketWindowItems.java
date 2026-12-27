package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S30PacketWindowItems implements Packet {
   public int windowId;
   public ItemStack[] itemStacks;

   public S30PacketWindowItems() {
   }

   public S30PacketWindowItems(int var1, List var2) {
      this.windowId = var1;
      this.itemStacks = new ItemStack[var2.size()];
      int var4 = 0;
      if (var4 < this.itemStacks.length) {
         ItemStack var5 = (ItemStack)var2.get(var4);
         this.itemStacks[var4] = var5 == null ? null : var5.copy();
         ++var4;
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.windowId = var1.readUnsignedByte();
      short var3 = var1.readShort();
      this.itemStacks = new ItemStack[var3];
      int var4 = 0;
      if (var4 < var3) {
         this.itemStacks[var4] = var1.readItemStackFromBuffer();
         ++var4;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeByte(this.windowId);
      var1.writeShort(this.itemStacks.length);
      ItemStack[] var3 = this.itemStacks;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         ItemStack var6 = var3[var5];
         var1.writeItemStackToBuffer(var6);
         ++var5;
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleWindowItems(this);
   }

   public int U() {
      return this.windowId;
   }

   public ItemStack[] getItemStacks() {
      return this.itemStacks;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
