package thread_local;

import org.rustlang.core.result.Result_i32_Unit;
import org.rustlang.runtime.FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import thread_local.mono.Mono_8d7;
import threadlocal_jvm_probe.Closure_a93d91db702c4b91;

public final class Closure_1396aaac4f34b104 implements FnPtr_no_args_to_org_rustlang_core_result_Result_i32_Unit, RustCopy {
   public Closure_a93d91db702c4b91 arg0;

   public Closure_1396aaac4f34b104(Closure_a93d91db702c4b91 var1) {
      this.arg0 = var1;
   }

   @Override
   public final Object rustCopy() {
      return new Closure_1396aaac4f34b104((Closure_a93d91db702c4b91)Pointer.copyManagedValue(this.arg0));
   }

   @Override
   public Result_i32_Unit call() {
      return Mono_8d7.Closure_1396aaac4f34b104(this);
   }

   public static Result_i32_Unit call(Closure_1396aaac4f34b104 var0) {
      return var0.call();
   }
}
