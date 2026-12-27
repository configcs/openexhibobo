package net.minecraft.network;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.channel.nio.NioEventLoopGroup;
import net.minecraft.util.LazyLoadBase;

public class NetworkSystem$1 extends LazyLoadBase {
   public static final String a = "Netty Server IO #%d";

   public NioEventLoopGroup load() {
      return new NioEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Server IO #%d").setDaemon(true).build());
   }

   public Object load2() {
      return this.load();
   }
}
