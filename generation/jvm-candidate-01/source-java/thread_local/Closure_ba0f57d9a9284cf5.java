package thread_local;

import org.rustlang.core.result.Result_i32_Unit;
import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_2c0;
import threadlocal_jvm_probe.Closure_0528cb93781be652;

public final class Closure_ba0f57d9a9284cf5 implements FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
   public Closure_0528cb93781be652 arg0;

   public Closure_ba0f57d9a9284cf5(Closure_0528cb93781be652 var1) {
      this.arg0 = var1;
   }

   @Override
   public final Object rustCopy() {
      return new Closure_ba0f57d9a9284cf5((Closure_0528cb93781be652)Pointer.copyManagedValue(this.arg0));
   }

   @Override
   public Result_i32_Unit call() {
      return Mono_2c0.Closure_ba0f57d9a9284cf5(this);
   }

   public static Result_i32_Unit call(Closure_ba0f57d9a9284cf5 var0) {
      return var0.call();
   }
}
