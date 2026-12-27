package net.minecraft.network;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.channel.epoll.EpollEventLoopGroup;
import net.minecraft.util.LazyLoadBase;

public class NetworkManager$2 extends LazyLoadBase {
   public static final String a = "Netty Epoll Client IO #%d";

   public EpollEventLoopGroup load() {
      return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).build());
   }

   public Object load2() {
      return this.load();
   }
}
