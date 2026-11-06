package thread_local;

import org.rustlang.core.Tuple_Ptrthread_local_thread_id_ThreadGuard;
import org.rustlang.runtime.FnPtr_Pointer_to_void;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_e5a;

public final class Closure_1d613c4c37d881a7 implements FnPtr_Pointer_to_void, RustCopy {
   public Pointer arg0;
   // $VF: synthetic field
   public long arg0$rcj$elementOffset;
   // $VF: synthetic field
   public long arg0$rcj$byteOffset;

   public Closure_1d613c4c37d881a7(Pointer var1) {
      this.arg0 = var1;
   }

   // $VF: synthetic method
   public Closure_1d613c4c37d881a7(Pointer var1, long var2, long var4) {
      this.arg0 = var1;
      this.arg0$rcj$elementOffset = var2;
      this.arg0$rcj$byteOffset = var4;
   }

   @Override
   public final Object rustCopy() {
      return new Closure_1d613c4c37d881a7(Pointer.materializeRelative(this.arg0, this.arg0$rcj$elementOffset, this.arg0$rcj$byteOffset));
   }

   @Override
   public void call(Pointer var1) {
      Tuple_Ptrthread_local_thread_id_ThreadGuard var2 = new Tuple_Ptrthread_local_thread_id_ThreadGuard(var1);
      Mono_e5a.Closure_1d613c4c37d881a7(this, var2);
   }

   public static void call(Closure_1d613c4c37d881a7 var0, Pointer var1) {
      var0.call(var1);
   }
}
