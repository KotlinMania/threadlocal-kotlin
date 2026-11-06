package thread_local;

import org.rustlang.core.cell.UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32;
import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align1_u8;
import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32;
import org.rustlang.core.sync.atomic.Atomic_bool;
import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align1_u8;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;

public final class PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a implements RustCopy {
   @Override
   public final Object rustCopy() {
      return new PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a();
   }

   public static Entry_i32 decode(byte[] var0) {
      return decodeAt(var0, 0);
   }

   public static byte[] encode(Entry_i32 var0) {
      byte[] var1 = new byte[8];
      Object[] var2 = Pointer.emptyUnionObjectStorage();
      long var3 = var0.present.v.value._rj_f_30 & 0xFF & 0xFF;
      MemoryBytes.write(var1, 4, 1, var3);
      MaybeUninit_i32 var6 = var0.value.value;
      byte[] var5 = var6._bytes;
      Object[] var7 = var6._objects;
      Pointer.copyUnionStorage(var5, var7, 0, var1, var2, 0, 4);
      return var1;
   }

   public static Entry_i32 decodeAt(byte[] var0, int var1) {
      Object[] var2 = Pointer.emptyUnionObjectStorage();
      int var3 = var1 + 4;
      var3 = (byte)MemoryBytes.read(var0, var3, 1) & 255;
      Align1_u8 var4 = new Align1_u8((byte)var3);
      UnsafeCell_core_sync_atomic_private_Align1_u8 var8 = new UnsafeCell_core_sync_atomic_private_Align1_u8(var4);
      Atomic_bool var9 = new Atomic_bool(var8);
      byte[] var5 = new byte[4];
      Object[] var6 = Pointer.emptyUnionObjectStorage();
      Pointer.copyUnionStorage(var0, var2, var1, var5, var6, 0, 4);
      MaybeUninit_i32 var10 = new MaybeUninit_i32(var5, var6);
      UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 var11 = new UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32(var10);
      return new Entry_i32(var9, var11);
   }

   public static void bind$relative(Pointer var0, long var1, long var3, Entry_i32 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Atomic_bool var6 = var5.present;
      Pointer var7 = var0;
      String var8 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
      var6 = var6;
      var7.bindNestedMemoryView(var6, 4L, 1L, var8);
      UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 var11 = var5.value;
      var0 = var0;
      String var14 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
      UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 var12 = var11;
      var0.bindNestedMemoryView(var12, 0L, 4L, var14);
   }

   public static void bind(Pointer var0, Entry_i32 var1) {
      bind$relative(var0, 0L, 0L, var1);
   }
}
