package thread_local;

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.core.option.Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.runtime.FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_to_Pointer;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_0d7;

public final class ClosureFnPtrImpl_3f7db6a8a3
   implements FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread_to_Pointer,
   RustCopy {
   @Override
   public final Object rustCopy() {
      return new ClosureFnPtrImpl_3f7db6a8a3();
   }

   @Override
   public Pointer call(Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var1) {
      return Mono_0d7.Closure_b275bb3698bd9482(
         new Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread(var1)
      );
   }

   public static Pointer call(
      ClosureFnPtrImpl_3f7db6a8a3 var0, Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var1
   ) {
      return var0.call(var1);
   }
}
