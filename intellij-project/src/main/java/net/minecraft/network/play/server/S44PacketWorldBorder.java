package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.border.WorldBorder;

public class S44PacketWorldBorder implements Packet {
   public S44PacketWorldBorder$Action action;
   public int size;
   public double l;
   public double N;
   public double F;
   public double r;
   public long timeUntilTarget;
   public int warningTime;
   public int warningDistance;

   public S44PacketWorldBorder() {
   }

   public S44PacketWorldBorder(WorldBorder var1, S44PacketWorldBorder$Action var2) {
      this.action = var2;
      this.l = var1.getCenterX();
      this.N = var1.getCenterZ();
      this.r = var1.getDiameter();
      this.F = var1.getTargetSize();
      this.timeUntilTarget = var1.getTimeUntilTarget();
      this.size = var1.getSize();
      this.warningDistance = var1.e();
      this.warningTime = var1.C();
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.action = (S44PacketWorldBorder$Action)var1.readEnumValue(S44PacketWorldBorder$Action.class);
      switch (this.action.ordinal()) {
         case 0:
            this.F = var1.readDouble();
         case 1:
            this.r = var1.readDouble();
            this.F = var1.readDouble();
            this.timeUntilTarget = var1.readVarLong();
         case 2:
            this.l = var1.readDouble();
            this.N = var1.readDouble();
         case 5:
            this.warningDistance = var1.readVarIntFromBuffer();
         case 4:
            this.warningTime = var1.readVarIntFromBuffer();
         case 3:
            this.l = var1.readDouble();
            this.N = var1.readDouble();
            this.r = var1.readDouble();
            this.F = var1.readDouble();
            this.timeUntilTarget = var1.readVarLong();
            this.size = var1.readVarIntFromBuffer();
            this.warningDistance = var1.readVarIntFromBuffer();
            this.warningTime = var1.readVarIntFromBuffer();
         default:
      }
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeEnumValue(this.action);
      switch (this.action.ordinal()) {
         case 0:
            var1.writeDouble(this.F);
         case 1:
            var1.writeDouble(this.r);
            var1.writeDouble(this.F);
            var1.writeVarLong(this.timeUntilTarget);
         case 2:
            var1.writeDouble(this.l);
            var1.writeDouble(this.N);
         case 5:
            var1.writeVarIntToBuffer(this.warningDistance);
         case 4:
            var1.writeVarIntToBuffer(this.warningTime);
         case 3:
            var1.writeDouble(this.l);
            var1.writeDouble(this.N);
            var1.writeDouble(this.r);
            var1.writeDouble(this.F);
            var1.writeVarLong(this.timeUntilTarget);
            var1.writeVarIntToBuffer(this.size);
            var1.writeVarIntToBuffer(this.warningDistance);
            var1.writeVarIntToBuffer(this.warningTime);
         default:
      }
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleWorldBorder(this);
   }

   public void Q(WorldBorder var1) {
      switch (this.action.ordinal()) {
         case 0:
            var1.setTransition(this.F);
         case 1:
            var1.setTransition(this.r, this.F, this.timeUntilTarget);
         case 2:
            var1.setCenter(this.l, this.N);
         case 5:
            var1.G(this.warningDistance);
         case 4:
            var1.H(this.warningTime);
         case 3:
            var1.setCenter(this.l, this.N);
            if (this.timeUntilTarget > 0L) {
               var1.setTransition(this.r, this.F, this.timeUntilTarget);
            }

            var1.setTransition(this.F);
            var1.setSize(this.size);
            var1.G(this.warningDistance);
            var1.H(this.warningTime);
         default:
      }
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
