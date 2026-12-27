package client.event;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class EventBus {
   public static final HashMap hashMap = new HashMap();
   public static final HashMap hashMap_2 = new HashMap();

   public static void processEventListener(EventListener var0) {
      for(Class var4 : client.util.DecompilerRuntime.<Class>asIterable(getListForEventListener(var0))) {
         if (isClass(var4)) {
            EventListenerList var5 = (EventListenerList)hashMap.get(var4);
            var5.processEventListener(var0);
         } else {
            EventListenerList var6 = new EventListenerList();
            var6.processEventListener(var0);
            hashMap.put(var4, var6);
         }
      }

   }

   public static void processEventListener_2(EventListener var0) {
      for(Class var4 : client.util.DecompilerRuntime.<Class>asIterable(getListForEventListener(var0))) {
         if (isClass(var4)) {
            EventListenerList var5 = (EventListenerList)hashMap.get(var4);
            var5.processEventListener_2(var0);
         }
      }

   }

   public static Event getEventForEvent(Event var0) {
      EventListenerList var1 = (EventListenerList)hashMap.get(var0.getClass());
      if (var1 != null) {
         var1.dispatchEvent(var0);
      }

      return var0;
   }

   public static Event getEventForClass(Class var0) {
      return (Event)hashMap_2.get(var0);
   }

   public static List getListForEventListener(EventListener var0) {
      ArrayList var2 = new ArrayList();

      for(Method var6 : var0.getClass().getDeclaredMethods()) {
         if (var6.isAnnotationPresent(EventSubscribe.class)) {
            EventSubscribe var7 = (EventSubscribe)var6.getAnnotation(EventSubscribe.class);

            for(Class var11 : var7.x()) {
               var2.add(var11);
            }
         }
      }

      return var2;
   }

   public static boolean isClass(Class var0) {
      return hashMap.containsKey(var0);
   }

   static {
      hashMap_2.put(BlockCollisionEvent.class, new BlockCollisionEvent());
      hashMap_2.put(MovementEvent.class, new MovementEvent());
      hashMap_2.put(BlockDamageEvent.class, new BlockDamageEvent());
      hashMap_2.put(PreLivingUpdateEvent.class, new PreLivingUpdateEvent());
      hashMap_2.put(PlayerTickEvent.class, new PlayerTickEvent());
      hashMap_2.put(EmptyEvent.class, new EmptyEvent());
      hashMap_2.put(MouseButtonEvent.class, new MouseButtonEvent());
      hashMap_2.put(Render3DEvent.class, new Render3DEvent());
      hashMap_2.put(BlockAnimationEvent.class, new BlockAnimationEvent());
      hashMap_2.put(RenderGuiEvent.class, new RenderGuiEvent());
      hashMap_2.put(ScreenOpenEvent.class, new ScreenOpenEvent());
      hashMap_2.put(AttackEvent.class, new AttackEvent());
      hashMap_2.put(PacketEvent.class, new PacketEvent());
      hashMap_2.put(VelocityEvent.class, new VelocityEvent());
      hashMap_2.put(PlayerMotionEvent.class, new PlayerMotionEvent());
      hashMap_2.put(ChatEvent.class, new ChatEvent());
      hashMap_2.put(BlockBoundsEvent.class, new BlockBoundsEvent());
      hashMap_2.put(EntityRenderEvent.class, new EntityRenderEvent());
      hashMap_2.put(MoveEvent.class, new MoveEvent());
      hashMap_2.put(KeyPressEvent.class, new KeyPressEvent());
      hashMap_2.put(RenderEntityEvent.class, new RenderEntityEvent());
      hashMap_2.put(SpawnEntityEvent.class, new SpawnEntityEvent());
      hashMap_2.put(SpawnPlayerEvent.class, new SpawnPlayerEvent());
      hashMap_2.put(RenderGuiOverlayEvent.class, new RenderGuiOverlayEvent());
      hashMap_2.put(Render2DLastEvent.class, new Render2DLastEvent());
      hashMap_2.put(StrafeEvent.class, new StrafeEvent());
      hashMap_2.put(GameTickEvent.class, new GameTickEvent());
      hashMap_2.put(PostTickEvent.class, new PostTickEvent());
      hashMap_2.put(BlockPlaceEvent.class, new BlockPlaceEvent());
      hashMap_2.put(ItemUseEvent.class, new ItemUseEvent());
      hashMap_2.put(RotationEvent.class, new RotationEvent());
      hashMap_2.put(MovementInputEvent.class, new MovementInputEvent());
      hashMap_2.put(UpdateEvent.class, new UpdateEvent());
      hashMap_2.put(BooleanValueEvent.class, new BooleanValueEvent());
      hashMap_2.put(RenderWorldEvent.class, new RenderWorldEvent());
      hashMap_2.put(MouseEvent.class, new MouseEvent());
      hashMap_2.put(BooleanEvent.class, new BooleanEvent());
      hashMap_2.put(ReachEvent.class, new ReachEvent());
      hashMap_2.put(DoubleValueEvent.class, new DoubleValueEvent());
      hashMap_2.put(MotionUpdateEvent.class, new MotionUpdateEvent());
      hashMap_2.put(AimEvent.class, new AimEvent());
      hashMap_2.put(SlotClickEvent.class, new SlotClickEvent());
   }
}
