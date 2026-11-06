package thread_local;

import org.rustlang.core.result.Result_i32_Unit;
import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_a02;
import threadlocal_jvm_probe.Closure_0f8c1a2c99f24853;

public final class Closure_442c63082686f80c implements FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
   public Closure_0f8c1a2c99f24853 arg0;

   public Closure_442c63082686f80c(Closure_0f8c1a2c99f24853 var1) {
      this.arg0 = var1;
   }

   @Override
   public final Object rustCopy() {
      return new Closure_442c63082686f80c((Closure_0f8c1a2c99f24853)Pointer.copyManagedValue(this.arg0));
   }

   @Override
   public Result_i32_Unit call() {
      return Mono_a02.Closure_442c63082686f80c(this);
   }

   public static Result_i32_Unit call(Closure_442c63082686f80c var0) {
      return var0.call();
   }
}
