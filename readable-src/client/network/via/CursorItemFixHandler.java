package client.network.via;

import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.storage.PlayerLastCursorItem;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandlers;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.exception.InformativeException;

public class CursorItemFixHandler extends PacketHandlers {
   final Protocol1_17To1_16_4 protocol117To1164;

   public CursorItemFixHandler(Protocol1_17To1_16_4 var1) {
      this.protocol117To1164 = var1;
   }

   public void register() {
      this.map(Types.BYTE);
      this.handler((com.viaversion.viaversion.api.protocol.packet.PacketWrapper p0) -> CursorItemFixHandler.lambda$register$0((com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4)null, p0));
   }

   public static void lambda$register$0(Protocol1_17To1_16_4 var0, PacketWrapper var1) throws InformativeException {
      short var3 = (Short)var1.passthrough(Types.SHORT);
      byte var4 = (Byte)var1.passthrough(Types.BYTE);
      var1.read(Types.SHORT);
      int var5 = (Integer)var1.passthrough(Types.VAR_INT);
      Item var6 = var0.getItemRewriter().handleItemToServer(var1.user(), (Item)var1.read(Types.ITEM1_13_2));
      var1.write(Types.VAR_INT, 0);
      PlayerLastCursorItem var7 = (PlayerLastCursorItem)var1.user().get(PlayerLastCursorItem.class);
      if (var7 == null) {
         var1.write(Types.ITEM1_13_2, var6);
      } else {
         if (var5 == 0 && var4 == 0 && var6 != null) {
            var7.setLastCursorItem(var6);
         } else if (var5 == 0 && var4 == 1 && var6 != null) {
            if (var7.isSet()) {
               var7.setLastCursorItem(var6);
            } else {
               var7.setLastCursorItem(var6, (var6.amount() + 1) / 2);
            }
         } else if (var5 != 5 || (var3 != -999 || var4 != 0 && var4 != 4) && var4 != 1 && var4 != 5) {
            var7.setLastCursorItem((Item)null);
         }

         Item var8 = var7.getLastCursorItem();
         if (var8 == null) {
            var1.write(Types.ITEM1_13_2, var6);
         } else {
            var1.write(Types.ITEM1_13_2, var8);
         }

      }
   }
}
