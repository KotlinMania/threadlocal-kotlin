package thread_local.mono;

import org.rustlang.alloc.mono.Mono_b4a;
import org.rustlang.core.Tuple_Ptrorg_rustlang_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global;
import org.rustlang.core.option.Option_core_cmp_Reverse_usize;
import org.rustlang.runtime.Pointer;

public class Mono_dda {
   public static Option_core_cmp_Reverse_usize Closure_f293328e47475626(
      Tuple_Ptrorg_rustlang_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var0
   ) {
      Pointer var3 = Pointer.materializeRelative(var0.field0, var0.field0$rcj$elementOffset, var0.field0$rcj$byteOffset);
      return Mono_b4a.pop$b4a9c6949fde99cc(var3);
   }
}
