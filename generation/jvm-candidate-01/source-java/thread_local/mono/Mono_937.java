package thread_local.mono;

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard;
import org.rustlang.core.option.Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard;
import org.rustlang.runtime.Pointer;
import org.rustlang.std.mono.Mono_545;
import thread_local.Closure_de005189e784e5f8;
import thread_local.thread_id.THREAD_GUARD.__RUST_STD_INTERNAL_VAL$2ef89bd74ab9a601$Static;

public class Mono_937 {
   public static Pointer Closure_91aff550a94c4b8c(Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard var0) {
      Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard var5 = var0.field0;
      Pointer var1 = __RUST_STD_INTERNAL_VAL$2ef89bd74ab9a601$Static.__RUST_STD_INTERNAL_VAL;
      Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard var6 = var5;
      Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard var7 = (Option_MutRefcore_option_Option_thread_local_thread_id_ThreadGuard)Pointer.copyManagedValue(
         var6
      );
      var7 = var7;
      Closure_de005189e784e5f8 var2 = new Closure_de005189e784e5f8();
      return Mono_545.get$5456aac2b7d5ba19(var1, var7, var2);
   }
}
