package thread_local;

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard;
import org.rustlang.core.option.Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard;
import org.rustlang.runtime.FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_937;

public final class ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer
   implements FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer,
   RustCopy {
   @Override
   public final Object rustCopy() {
      return new ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer();
   }

   @Override
   public Pointer call(Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard var1) {
      return Mono_937.Closure_91aff550a94c4b8c(new Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard(var1));
   }

   public static Pointer call(
      ClosureFnPtrImpl_Closure_91aff550a94c4b8c_FnPtr_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard_to_Pointer var0,
      Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard var1
   ) {
      return var0.call(var1);
   }
}
