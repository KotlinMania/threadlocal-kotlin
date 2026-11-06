package thread_local.mono;

import org.rustlang.alloc.boxed.Box_thread_local_Entry_i32Slice_alloc_alloc_Global;
import org.rustlang.alloc.mono.Mono_a0b;
import org.rustlang.core.iter.adapters.map.Map_core_ops_range_Range_usize_Closure_6c7f5cac53b0af1e;
import org.rustlang.core.mono.Mono_d5e;
import org.rustlang.core.mono.Mono_f46;
import org.rustlang.core.ops.range.Range_usize;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;
import thread_local.Closure_6c7f5cac53b0af1e;

public class Mono_ca0 {
   public static Pointer allocate_bucket$ca00b263774e031f(long var0) {
      Range_usize var2 = new Range_usize(0L, var0);
      Closure_6c7f5cac53b0af1e var3 = new Closure_6c7f5cac53b0af1e();
      Map_core_ops_range_Range_usize_Closure_6c7f5cac53b0af1e var8 = Mono_d5e.map$d5e7f6135ae44939(var2, var3);
      Map_core_ops_range_Range_usize_Closure_6c7f5cac53b0af1e var9 = var8;
      Box_thread_local_Entry_i32Slice_alloc_alloc_Global var10 = Mono_f46.collect$f46851974933e5df(var9);
      Box_thread_local_Entry_i32Slice_alloc_alloc_Global var11 = var10;
      SliceView var12 = Mono_a0b.into_raw$a0b15016f9c32355(var11);
      SliceView var13 = var12;
      String var6 = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a";
      SliceView var14 = var13;
      Pointer var15 = Pointer.fromSlice(var14, 8L, var6);
      Pointer var16 = var15;
      String var7 = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a";
      return var16.retype(8L, var7);
   }
}
