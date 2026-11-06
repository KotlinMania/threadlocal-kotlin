package thread_local;

import org.rustlang.core.result.Result_i32_Unit;
import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_793;
import threadlocal_jvm_probe.Closure_6d2b31d95fe29559;

public final class Closure_a7ee33d39c48864b implements FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
   public Closure_6d2b31d95fe29559 arg0;

   public Closure_a7ee33d39c48864b(Closure_6d2b31d95fe29559 var1) {
      this.arg0 = var1;
   }

   @Override
   public final Object rustCopy() {
      return new Closure_a7ee33d39c48864b((Closure_6d2b31d95fe29559)Pointer.copyManagedValue(this.arg0));
   }

   @Override
   public Result_i32_Unit call() {
      return Mono_793.Closure_a7ee33d39c48864b(this);
   }

   public static Result_i32_Unit call(Closure_a7ee33d39c48864b var0) {
      return var0.call();
   }
}
