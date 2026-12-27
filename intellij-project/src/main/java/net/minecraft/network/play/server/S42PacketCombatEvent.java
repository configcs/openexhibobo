package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.CombatTracker;

public class S42PacketCombatEvent implements Packet {
   public S42PacketCombatEvent$Event eventType;
   public int Y;
   public int P;
   public int H;
   public String deathMessage;

   public S42PacketCombatEvent() {
   }

   public S42PacketCombatEvent(CombatTracker var1, S42PacketCombatEvent$Event var2) {
      this.eventType = var2;
      EntityLivingBase var4 = var1.k();
      switch (var2.ordinal()) {
         case 1:
            this.H = var1.f();
            this.P = var4 == null ? -1 : var4.getEntityId();
         case 2:
            this.Y = var1.getFighter().getEntityId();
            this.P = var4 == null ? -1 : var4.getEntityId();
            this.deathMessage = var1.getDeathMessage().getUnformattedText();
         default:
      }
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.eventType = (S42PacketCombatEvent$Event)var1.readEnumValue(S42PacketCombatEvent$Event.class);
      if (this.eventType == S42PacketCombatEvent$Event.END_COMBAT) {
         this.H = var1.readVarIntFromBuffer();
         this.P = var1.readInt();
      }

      if (this.eventType == S42PacketCombatEvent$Event.ENTITY_DIED) {
         this.Y = var1.readVarIntFromBuffer();
         this.P = var1.readInt();
         this.deathMessage = var1.readStringFromBuffer(32767);
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeEnumValue(this.eventType);
      if (this.eventType == S42PacketCombatEvent$Event.END_COMBAT) {
         var1.writeVarIntToBuffer(this.H);
         var1.writeInt(this.P);
      }

      if (this.eventType == S42PacketCombatEvent$Event.ENTITY_DIED) {
         var1.writeVarIntToBuffer(this.Y);
         var1.writeInt(this.P);
         var1.writeString(this.deathMessage);
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleCombatEvent(this);
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
