package thread_local.thread_id;

import org.rustlang.core.option.Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6 implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6();
   }

   public static ThreadIdManager decode(byte[] var0) {
      Object[] var1 = new Object[32];
      long var2 = MemoryBytes.read(var0, 24, 8);
      Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var4 = Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global._readUnionStorage(
         var0, var1, 0
      );
      return new ThreadIdManager(var2, var4);
   }

   public static byte[] encode(ThreadIdManager var0) {
      byte[] var1 = new byte[32];
      Object[] var2 = new Object[32];
      long var3 = var0.free_from;
      MemoryBytes.write(var1, 24, 8, var3);
      var0.free_list._writeUnionStorage$a8fc439a35592a90(var1, var2, 0);
      return var1;
   }

   public static void bind$relative(Pointer var0, long var1, long var3, ThreadIdManager var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var9 = var5.free_list;
      var0 = var0;
      String var6 = "org/rustlang/core/option/PointerCodec_core_option_Option_of_alloc_collections_binary_heap_BinaryHeap_of_core_cmp_Reverse_of_usize_and_alloc_alloc_Global_24bytes_e0fdb60a23";
      Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var10 = var9;
      var0.bindNestedMemoryView(var10, 0L, 24L, var6);
   }

   public static void bind(Pointer var0, ThreadIdManager var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
