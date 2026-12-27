package net.minecraft.network;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.channel.epoll.EpollEventLoopGroup;
import net.minecraft.util.LazyLoadBase;

public class NetworkSystem$2 extends LazyLoadBase {
   public static final String a = "Netty Epoll Server IO #%d";

   public EpollEventLoopGroup load() {
      return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Server IO #%d").setDaemon(true).build());
   }

   public Object load2() {
      return this.load();
   }
}
