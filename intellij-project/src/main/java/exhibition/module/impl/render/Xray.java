package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.BlockList;
import client.util.Setting;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;

public class Xray extends Module {
   public String opacityKey = "OPACITY";
   public String caveKey = "CAVE";
   public String blockListKey = "BLOCKLIST";
   public int opacity;
   List defaultBlockIds;
   public BlockList blockList;
   public static final long DEFAULT_OPACITY = -7567869415073513312L;

   public Xray(ModuleInfo var1) {
      super(var1);
      this.opacity = (int)DEFAULT_OPACITY;
      this.defaultBlockIds = Lists.newArrayList(new Integer[]{10, 11, 8, 9, 14, 15, 16, 21, 41, 42, 46, 48, 52, 56, 57, 61, 62, 73, 74, 84, 89, 103, 116, 117, 118, 120, 129, 133, 137, 145, 152, 153, 154});
      this.settingMap.put(this.opacityKey, new Setting(this.opacityKey, 160, "Opacity for blocks you want to ignore.", (double)5.0F, (double)0.0F, (double)255.0F));
      this.settingMap.put(this.caveKey, new Setting(this.caveKey, false, "Only show blocks touching air."));
      ArrayList var2 = new ArrayList();
      this.defaultBlockIds.forEach((java.lang.Object p0) -> Xray.lambda$new$0((java.util.List)null, ((java.lang.Integer) p0)));
      this.blockList = new BlockList(var2);
      this.settingMap.put(this.blockListKey, new Setting(this.blockListKey, this.blockList, "Blocks to only show when xraying."));
   }

   public void onEnable() {
      this.opacity = ((Number)((Setting)this.settingMap.get(this.opacityKey)).getValue()).intValue();
      mc.renderGlobal.loadRenderers();
   }

   public void onDisable() {
      mc.renderGlobal.loadRenderers();
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
   }

   public boolean matches(int var1) {
      return this.blockList.isBlock(Block.getBlockById(var1));
   }

   public int getOpacity() {
      return this.opacity;
   }

   public static void lambda$new$0(List var0, Integer var1) {
      var0.add(Block.getBlockById(var1));
   }
}
