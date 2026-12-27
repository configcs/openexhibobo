package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S20PacketEntityProperties implements Packet {
   public int entityId;
   public final List w = Lists.newArrayList();
   public static final String a = "Unknown synced attribute modifier";

   public S20PacketEntityProperties() {
   }

   public S20PacketEntityProperties(int var1, Collection var2) {
      this.entityId = var1;
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         IAttributeInstance var5 = (IAttributeInstance)var4.next();
         this.w.add(new S20PacketEntityProperties$Snapshot(this, var5.getAttribute().getAttributeUnlocalizedName(), var5.getBaseValue(), var5.J()));
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.entityId = var1.readVarIntFromBuffer();
      int var3 = var1.readInt();
      int var4 = 0;
      if (var4 < var3) {
         String var5 = var1.readStringFromBuffer(64);
         double var6 = var1.readDouble();
         ArrayList var8 = Lists.newArrayList();
         int var9 = var1.readVarIntFromBuffer();
         int var10 = 0;
         if (var10 < var9) {
            UUID var11 = var1.readUuid();
            var8.add(new AttributeModifier(var11, "Unknown synced attribute modifier", var1.readDouble(), var1.readByte()));
            ++var10;
         }

         this.w.add(new S20PacketEntityProperties$Snapshot(this, var5, var6, var8));
         ++var4;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.entityId);
      var1.writeInt(this.w.size());
      Iterator var3 = this.w.iterator();
      if (var3.hasNext()) {
         S20PacketEntityProperties$Snapshot var4 = (S20PacketEntityProperties$Snapshot)var3.next();
         var1.writeString(var4.C());
         var1.writeDouble(var4.R());
         var1.writeVarIntToBuffer(var4.c().size());
         Iterator var5 = var4.c().iterator();
         if (var5.hasNext()) {
            AttributeModifier var6 = (AttributeModifier)var5.next();
            var1.writeUuid(var6.getID());
            var1.writeDouble(var6.getAmount());
            var1.writeByte(var6.getOperation());
         }
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleEntityProperties(this);
   }

   public int getEntityId() {
      return this.entityId;
   }

   public List w() {
      return this.w;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
