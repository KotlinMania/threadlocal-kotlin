package thread_local;

import org.rustlang.core.result.Result_i32_Unit;
import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_be5;

public final class Closure_b3ae6de6e859fd10 implements FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
   @Override
   public final Object rustCopy() {
      return new Closure_b3ae6de6e859fd10();
   }

   @Override
   public Result_i32_Unit call() {
      return Mono_be5.Closure_b3ae6de6e859fd10(this);
   }

   public static Result_i32_Unit call(Closure_b3ae6de6e859fd10 var0) {
      return var0.call();
   }
}
