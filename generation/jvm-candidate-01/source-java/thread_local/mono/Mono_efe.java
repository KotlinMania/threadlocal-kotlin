package thread_local.mono;

import org.rustlang.alloc.boxed.BoxRaw_thread_local_Entry_i32Slice;
import org.rustlang.alloc.boxed.Box_thread_local_Entry_i32Slice_alloc_alloc_Global;
import org.rustlang.alloc.mono.Mono_067;
import org.rustlang.core.ptr.non_null.NonNull_thread_local_Entry_i32Slice;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;

public class Mono_efe {
   public static void deallocate_bucket$efe7474d7c64195b$relative(Pointer var0, long var1, long var3, long var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      String var7 = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a";
      Pointer var27 = Pointer.retype(var0, 8L, var7);
      var0 = var27;
      SliceView var20 = (SliceView)var0.sliceBackingArray();
      Pointer var28 = var27;
      int var8 = var28.sliceElementOffset();
      var20 = new SliceView(var20, var8, var5);
      var20 = var20;
      var20 = var20;
      Box_thread_local_Entry_i32Slice_alloc_alloc_Global var24 = Mono_067.from_raw$06704f407417a14d(var20);
      Box_thread_local_Entry_i32Slice_alloc_alloc_Global var29 = var24;
      BoxRaw_thread_local_Entry_i32Slice var30 = var29._rj_f_30;
      NonNull_thread_local_Entry_i32Slice var31 = var30.pointer;
      SliceView var32 = var31.pointer;
      Box_thread_local_Entry_i32Slice_alloc_alloc_Global var25 = var24;
      String var9 = "org/rustlang/core/mono/Mono_252";
      String var10 = "drop_glue$25298cdab25cf941";
      String var11 = "(Lorg/rustlang/runtime/SliceView;)V";
      String var12 = "org/rustlang/alloc/boxed/Box_thread_local_Entry_i32Slice_alloc_alloc_Global";
      String var13 = "drop";
      String var14 = "(Lorg/rustlang/alloc/boxed/Box_thread_local_Entry_i32Slice_alloc_alloc_Global;)V";
      SliceView var33 = var32;
      Box_thread_local_Entry_i32Slice_alloc_alloc_Global var26 = var25;
      Pointer.dropBoxWithCleanup(var33, var26, var9, var10, var11, var12, var13, var14);
   }

   public static void deallocate_bucket$efe7474d7c64195b(Pointer var0, long var1) {
      deallocate_bucket$efe7474d7c64195b$relative(var0, 0L, 0L, var1);
   }
}
