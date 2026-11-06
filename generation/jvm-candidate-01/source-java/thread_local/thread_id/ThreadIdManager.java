package thread_local.thread_id;

import org.rustlang.core.option.Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local._rj_c_7468726561645f6964;

public final class ThreadIdManager implements RustDrop, RustCopy {
   public long free_from;
   public Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global free_list;

   public ThreadIdManager(long var1, Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global var3) {
      this.free_from = var1;
      this.free_list = var3;
   }

   @Override
   public final Object rustCopy() {
      return new ThreadIdManager(
         this.free_from, (Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global)Pointer.copyManagedValue(this.free_list)
      );
   }

   public void free(long var1) {
      _rj_c_7468726561645f6964.free$d24d8729bf389442$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/thread_id/PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6", 8),
         0L,
         0L,
         var1
      );
   }

   public static void free(ThreadIdManager var0, long var1) {
      var0.free(var1);
   }

   @Override
   public void rustDrop() {
      this.free_list._rust_drop_fields$a8fc439a35592a90();
   }

   public static void rustDrop(ThreadIdManager var0) {
      var0.rustDrop();
   }

   public long alloc() {
      return _rj_c_7468726561645f6964.alloc$7c3b8a123abc820d$relative(
         Pointer.receiverCellAligned(this, 32, "thread_local/thread_id/PointerCodec_thread_local_thread_id_ThreadIdManager_32bytes_228d364aa6", 8), 0L, 0L
      );
   }

   public static long alloc(ThreadIdManager var0) {
      return var0.alloc();
   }

   public final boolean eq(ThreadIdManager var1) {
      return this.free_from == var1.free_from
         && Option_alloc_collections_binary_heap_BinaryHeap_core_cmp_Reverse_usize_alloc_alloc_Global.eq(this.free_list, var1.free_list);
   }
}
