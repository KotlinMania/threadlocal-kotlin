package thread_local;

import org.rustlang.core.fmt.Debug;
import org.rustlang.core.iter.traits.collect.IntoIterator;
import org.rustlang.core.ops.drop.Drop;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.result.Result_Refi32_RefStr;
import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.core.result.Result_Unit_core_fmt_Error;
import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32;
import org.rustlang.core.sync.atomic.Atomic_usize;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.RustDrop;
import thread_local.mono.Mono_0d7;
import thread_local.mono.Mono_0dc;
import thread_local.mono.Mono_1f1;
import thread_local.mono.Mono_311;
import thread_local.mono.Mono_358;
import thread_local.mono.Mono_3fa;
import thread_local.mono.Mono_408;
import thread_local.mono.Mono_41e;
import thread_local.mono.Mono_5aa;
import thread_local.mono.Mono_5ef;
import thread_local.mono.Mono_650;
import thread_local.mono.Mono_795;
import thread_local.mono.Mono_97a;
import thread_local.mono.Mono_9b8;
import thread_local.mono.Mono_a23;
import thread_local.mono.Mono_aef;
import thread_local.mono.Mono_c9a;
import thread_local.mono.Mono_d5c;
import thread_local.mono.Mono_d8d;
import thread_local.mono.Mono_da5;
import thread_local.mono.Mono_de1;
import thread_local.mono.Mono_ded;
import thread_local.mono.Mono_dee;
import thread_local.mono.Mono_e39;
import thread_local.mono.Mono_e6b;
import thread_local.mono.Mono_ec5;
import thread_local.thread_id.Thread;
import threadlocal_jvm_probe.Closure_0528cb93781be652;
import threadlocal_jvm_probe.Closure_0f8c1a2c99f24853;
import threadlocal_jvm_probe.Closure_6d2b31d95fe29559;
import threadlocal_jvm_probe.Closure_a93d91db702c4b91;
import threadlocal_jvm_probe.Closure_d77686d0d7cb6b69;
import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3;
import threadlocal_jvm_probe.Closure_fac561dba6447bf5;

public final class ThreadLocal_i32 implements RustDrop, Debug, Drop, IntoIterator, RustCopy {
   public Atomic_MutPtrthread_local_Entry_i32[] buckets;
   public Atomic_usize values;

   public ThreadLocal_i32(Atomic_MutPtrthread_local_Entry_i32[] var1, Atomic_usize var2) {
      this.buckets = var1;
      this.values = var2;
   }

   @Override
   public final Object rustCopy() {
      return new ThreadLocal_i32(
         (Atomic_MutPtrthread_local_Entry_i32[])Pointer.copyManagedValue(this.buckets), (Atomic_usize)Pointer.copyManagedValue(this.values)
      );
   }

   public Result_Refi32_Unit get_or_try$8923577d3206467c(Closure_442c63082686f80c var1) {
      return Mono_1f1.get_or_try$1f1debabe7d5a5cb$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_Unit get_or_try$8923577d3206467c(ThreadLocal_i32 var0, Closure_442c63082686f80c var1) {
      return var0.get_or_try$8923577d3206467c(var1);
   }

   public Pointer get_or$5ecb4d85cd350902(Closure_a93d91db702c4b91 var1) {
      return Mono_0dc.get_or$0dcd205b05ae8334$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Pointer get_or$5ecb4d85cd350902(ThreadLocal_i32 var0, Closure_a93d91db702c4b91 var1) {
      return var0.get_or$5ecb4d85cd350902(var1);
   }

   @Override
   public void rustDrop() {
      String var1 = "thread_local/ThreadLocal_i32";
      String var2 = "drop";
      String var3 = "(Lthread_local/ThreadLocal_i32;)V";
      String var4 = "_rust_drop_fields";
      Pointer.dropAdtWithCleanup(this, var1, var2, var3, var4);
   }

   public static void rustDrop(ThreadLocal_i32 var0) {
      var0.rustDrop();
   }

   public Result_Refi32_Unit get_or_try$06066371e6cb58a3(Closure_b3ae6de6e859fd10 var1) {
      return Mono_c9a.get_or_try$c9a58c29864aa788$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_Unit get_or_try$06066371e6cb58a3(ThreadLocal_i32 var0, Closure_b3ae6de6e859fd10 var1) {
      return var0.get_or_try$06066371e6cb58a3(var1);
   }

   public Result_Refi32_Unit get_or_try$a90f371fe1e7fe37(Closure_a7ee33d39c48864b var1) {
      return Mono_ded.get_or_try$ded45a1603b24ff0$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_Unit get_or_try$a90f371fe1e7fe37(ThreadLocal_i32 var0, Closure_a7ee33d39c48864b var1) {
      return var0.get_or_try$a90f371fe1e7fe37(var1);
   }

   public Result_Refi32_RefStr get_or_try$57feeec52f63f817(Closure_d77686d0d7cb6b69 var1) {
      return Mono_aef.get_or_try$aefaf6f76488cac5$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_RefStr get_or_try$57feeec52f63f817(ThreadLocal_i32 var0, Closure_d77686d0d7cb6b69 var1) {
      return var0.get_or_try$57feeec52f63f817(var1);
   }

   public Iter_i32 iter() {
      return Mono_3fa.iter$3fa1352d063bdd82$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static Iter_i32 iter(ThreadLocal_i32 var0) {
      return var0.iter();
   }

   public Pointer get_or$aa155c6e54964ae1(Closure_f2877ad9a9eebfa3 var1) {
      return Mono_358.get_or$358333352c4ac464$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Pointer get_or$aa155c6e54964ae1(ThreadLocal_i32 var0, Closure_f2877ad9a9eebfa3 var1) {
      return var0.get_or$aa155c6e54964ae1(var1);
   }

   public IterMut_i32 iter_mut() {
      return Mono_97a.iter_mut$97a3aed9ea8876ca$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static IterMut_i32 iter_mut(ThreadLocal_i32 var0) {
      return var0.iter_mut();
   }

   public Pointer get_or_default() {
      return Mono_311.get_or_default$311576e6b87bd0f5$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static Pointer get_or_default(ThreadLocal_i32 var0) {
      return var0.get_or_default();
   }

   public Pointer get_or$391bc0b4bc257e58(Closure_6d2b31d95fe29559 var1) {
      return Mono_650.get_or$650c4793ff7887ca$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Pointer get_or$391bc0b4bc257e58(ThreadLocal_i32 var0, Closure_6d2b31d95fe29559 var1) {
      return var0.get_or$391bc0b4bc257e58(var1);
   }

   public Option_Refi32 get() {
      return Mono_d5c.get$d5c2989ec7628894$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static Option_Refi32 get(ThreadLocal_i32 var0) {
      return var0.get();
   }

   public Result_Refi32_Unit get_or_try$4803849a43feff83(Closure_725caa66ec67483c var1) {
      return Mono_ec5.get_or_try$ec55b9aab7b8653e$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_Unit get_or_try$4803849a43feff83(ThreadLocal_i32 var0, Closure_725caa66ec67483c var1) {
      return var0.get_or_try$4803849a43feff83(var1);
   }

   public Pointer get_or$7d279f07c855d3fc(Closure_0f8c1a2c99f24853 var1) {
      return Mono_5aa.get_or$5aa1bceb17247e59$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Pointer get_or$7d279f07c855d3fc(ThreadLocal_i32 var0, Closure_0f8c1a2c99f24853 var1) {
      return var0.get_or$7d279f07c855d3fc(var1);
   }

   public Pointer insert(Thread var1, int var2) {
      return Mono_d8d.insert$d8d61639eb4ad4ba$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1, var2
      );
   }

   public static Pointer insert(ThreadLocal_i32 var0, Thread var1, int var2) {
      return var0.insert(var1, var2);
   }

   @Override
   public void drop() {
      Mono_9b8.drop$9b84d6cd92dcc863$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static void drop(ThreadLocal_i32 var0) {
      var0.drop();
   }

   public static ThreadLocal_i32 with_capacity(long var0) {
      return Mono_de1.with_capacity$de1b5fda7a6c5347(var0);
   }

   public IntoIter_i32 into_iter() {
      return Mono_da5.into_iter$da59ff0fd065c41b(this);
   }

   public static IntoIter_i32 into_iter(ThreadLocal_i32 var0) {
      return var0.into_iter();
   }

   public Result_Refi32_RefStr get_or_try$e5a0b365bf34d85b(Closure_fac561dba6447bf5 var1) {
      return Mono_e6b.get_or_try$e6b3bae3956ed04e$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_RefStr get_or_try$e5a0b365bf34d85b(ThreadLocal_i32 var0, Closure_fac561dba6447bf5 var1) {
      return var0.get_or_try$e5a0b365bf34d85b(var1);
   }

   public void _rust_drop_fields() {
   }

   public static void _rust_drop_fields(ThreadLocal_i32 var0) {
      var0._rust_drop_fields();
   }

   public Option_Refi32 get_inner(Thread var1) {
      return Mono_dee.get_inner$deee656b5ea6e8b5$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Option_Refi32 get_inner(ThreadLocal_i32 var0, Thread var1) {
      return var0.get_inner(var1);
   }

   public Pointer get_or$a5661e064ce5e94b(Closure_0528cb93781be652 var1) {
      return Mono_408.get_or$408fe4b147b90125$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Pointer get_or$a5661e064ce5e94b(ThreadLocal_i32 var0, Closure_0528cb93781be652 var1) {
      return var0.get_or$a5661e064ce5e94b(var1);
   }

   @Override
   public Result_Unit_core_fmt_Error fmt(Pointer var1) {
      return Mono_795.fmt$795c5838b61c123c$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1, 0L, 0L
      );
   }

   public static Result_Unit_core_fmt_Error fmt(ThreadLocal_i32 var0, Pointer var1) {
      return var0.fmt(var1);
   }

   public Result_Refi32_Unit get_or_try$c55d3524db75f1e6(Closure_ba0f57d9a9284cf5 var1) {
      return Mono_e39.get_or_try$e399e93e55200ed6$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_Unit get_or_try$c55d3524db75f1e6(ThreadLocal_i32 var0, Closure_ba0f57d9a9284cf5 var1) {
      return var0.get_or_try$c55d3524db75f1e6(var1);
   }

   public void clear() {
      Mono_0d7.clear$0d795785de6b9a3b$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static void clear(ThreadLocal_i32 var0) {
      var0.clear();
   }

   public Result_Refi32_Unit get_or_try$784e9f2d6cadaca2(Closure_1396aaac4f34b104 var1) {
      return Mono_41e.get_or_try$41e00b207ad7e726$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
      );
   }

   public static Result_Refi32_Unit get_or_try$784e9f2d6cadaca2(ThreadLocal_i32 var0, Closure_1396aaac4f34b104 var1) {
      return var0.get_or_try$784e9f2d6cadaca2(var1);
   }

   public final boolean eq(ThreadLocal_i32 var1) {
      return this.buckets == var1.buckets && this.values.eq(var1.values);
   }

   public static ThreadLocal_i32 _rj_m_6e6577() {
      return Mono_a23.new$a23c7d19b8e6075f();
   }

   public Pointer get_or$7b2c0eef0d3e25c2() {
      return Mono_5ef.get_or$5ef977f5c7fc3cbb$relative(
         Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
      );
   }

   public static Pointer get_or$7b2c0eef0d3e25c2(ThreadLocal_i32 var0) {
      return var0.get_or$7b2c0eef0d3e25c2();
   }
}
