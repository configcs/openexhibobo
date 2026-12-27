package net.minecraft.network;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.channel.local.LocalEventLoopGroup;
import net.minecraft.util.LazyLoadBase;

public class NetworkManager$3 extends LazyLoadBase {
   public static final String a = "Netty Local Client IO #%d";

   public LocalEventLoopGroup load() {
      return new LocalEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Local Client IO #%d").setDaemon(true).build());
   }

   public Object load2() {
      return this.load();
   }
}
