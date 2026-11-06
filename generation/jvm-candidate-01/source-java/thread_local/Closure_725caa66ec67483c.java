package thread_local;

import org.rustlang.core.result.Result_i32_Unit;
import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_9be;
import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3;

public final class Closure_725caa66ec67483c implements FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
   public Closure_f2877ad9a9eebfa3 arg0;

   public Closure_725caa66ec67483c(Closure_f2877ad9a9eebfa3 var1) {
      this.arg0 = var1;
   }

   @Override
   public final Object rustCopy() {
      return new Closure_725caa66ec67483c((Closure_f2877ad9a9eebfa3)Pointer.copyManagedValue(this.arg0));
   }

   @Override
   public Result_i32_Unit call() {
      return Mono_9be.Closure_725caa66ec67483c(this);
   }

   public static Result_i32_Unit call(Closure_725caa66ec67483c var0) {
      return var0.call();
   }
}
