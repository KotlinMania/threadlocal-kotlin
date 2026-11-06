package thread_local.mono;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.runtime.Pointer;

public class Mono_011 {
   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$01110f0f45978904$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedIntoIter_i32", "inner", 0L, 544L, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9"
      );
      return Mono_177.size_hint$177f3976fa4daa09(var0);
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$01110f0f45978904(Pointer var0) {
      return size_hint$01110f0f45978904$relative(var0, 0L, 0L);
   }
}
