package thread_local.mono;

import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_31e;
import org.rustlang.core.mono.Mono_a24;
import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_RefStr_i32;
import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_RefStr_i32.Break;
import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_RefStr_i32.Continue;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.option.Option_Refi32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.result.Result_Refi32_RefStr;
import org.rustlang.core.result.Result_Void_RefStr;
import org.rustlang.core.result.Result_Refi32_RefStr.Ok;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;
import thread_local._rj_c_7468726561645f6964;
import thread_local.thread_id.Thread;
import threadlocal_jvm_probe.Closure_fac561dba6447bf5;
import threadlocal_jvm_probe.mono.Mono_ab4;

public class Mono_e6b {
   // $VF: synthetic method
   private static Location _constant_factory_8809e10308edcd72_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
            )
         ),
         212,
         32,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_3132236d16e2a41b_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::9262c06295d33c17",
         _constant_factory_8809e10308edcd72_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_3132236d16e2a41b_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_e6b#3132236d16e2a41b", "_constant_factory_3132236d16e2a41b_1");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Result_Refi32_RefStr get_or_try$e6b3bae3956ed04e$relative(Pointer var0, long var1, long var3, Closure_fac561dba6447bf5 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      boolean var6 = true;

      label2232: {
         try {
            var488 = _rj_c_7468726561645f6964.get();
         } catch (Throwable var482) {
            break label2232;
         }

         var6 = true;

         Thread var7;
         try {
            var7 = var488;
         } finally {
            break label2232;
         }

         var7 = var7;
         var6 = true;

         try {
            var7 = (Thread)Pointer.copyManagedValue(var7);
         } finally {
            break label2232;
         }

         var6 = true;

         try {
            var7 = var7;
         } finally {
            break label2232;
         }

         var6 = true;

         Pointer var8;
         try {
            var8 = var0;
         } finally {
            break label2232;
         }

         var6 = true;

         try {
            var7 = var7;
         } finally {
            break label2232;
         }

         var6 = true;

         try {
            var508 = Mono_dee.get_inner$deee656b5ea6e8b5(var8, var7);
         } finally {
            break label2232;
         }

         label2233: {
            Option_Refi32 var524 = var508;
            long var9 = Option_Refi32._unionDiscriminant(var524);
            boolean var11;
            Result_Refi32_RefStr var525;
            if (var9 != 1L) {
               if (var9 != 0L) {
                  break label2233;
               }

               new Closure_fac561dba6447bf5();
               var6 = false;

               try {
                  new Closure_fac561dba6447bf5();
               } finally {
                  break label2232;
               }

               var6 = false;

               try {
                  var509 = Mono_ab4.Closure_fac561dba6447bf5();
               } finally {
                  break label2232;
               }

               var6 = false;

               try {
                  var510 = var509;
               } finally {
                  break label2232;
               }

               var6 = false;

               try {
                  var511 = Mono_31e.branch$31eaf426b34fd52f(var510);
               } finally {
                  break label2232;
               }

               Continue var12 = var511;
               var9 = ControlFlow_core_result_Result_Void_RefStr_i32._unionDiscriminant(var12);
               if (var9 == 0L) {
                  var12 = var511;
                  var12 = (Continue)var12;
                  int var13 = var12.value;
                  var6 = false;

                  try {
                     var492 = var488;
                  } finally {
                     break label2232;
                  }

                  Thread var493 = var492;
                  var6 = false;

                  try {
                     var494 = Pointer.copyManagedValue(var493);
                  } finally {
                     break label2232;
                  }

                  var6 = false;

                  try {
                     var495 = (Thread)var494;
                  } finally {
                     break label2232;
                  }

                  var6 = false;

                  try {
                     var0 = var0;
                  } finally {
                     break label2232;
                  }

                  var6 = false;

                  try {
                     var496 = var495;
                  } finally {
                     break label2232;
                  }

                  var6 = false;

                  try {
                     var499 = Mono_d8d.insert$d8d61639eb4ad4ba(var0, var496, var13);
                  } finally {
                     break label2232;
                  }

                  Pointer var500 = var499;
                  Ok var501 = new Ok(var500);
                  Result_Refi32_RefStr var502 = var501;
                  Result_Refi32_RefStr var503 = var502;
                  Result_Refi32_RefStr var485 = var503;
                  return var485;
               }

               if (var9 != 1L) {
                  break label2233;
               }

               ControlFlow_core_result_Result_Void_RefStr_i32 var512 = var511;
               Break var513 = (Break)var512;
               Result_Void_RefStr var514 = var513.value;
               Result_Void_RefStr var515 = var514;
               var6 = false;

               try {
                  var516 = Pointer.copyManagedValue(var515);
               } finally {
                  break label2232;
               }

               var6 = false;

               try {
                  var517 = (Result_Void_RefStr)var516;
               } finally {
                  break label2232;
               }

               var6 = false;

               try {
                  var489 = _constant_shared_3132236d16e2a41b_2();
               } finally {
                  break label2232;
               }

               var6 = false;

               try {
                  var490 = Mono_a24.from_residual$a24d1973db180fa0(var517, var489);
               } finally {
                  break label2232;
               }

               Result_Refi32_RefStr var491 = var490;
               var525 = var491;
               var11 = false;
            } else {
               Option_Refi32 var518 = var508;
               Some var519 = (Some)var518;
               Pointer var520 = Pointer.materializeRelative(var519.value, var519.value$rcj$elementOffset, var519.value$rcj$byteOffset);
               Ok var521 = new Ok(var520);
               Result_Refi32_RefStr var522 = var521;
               Result_Refi32_RefStr var523 = var522;
               var525 = var523;
               var11 = true;
            }

            Result_Refi32_RefStr var529;
            if (var11) {
               var529 = var525;
            } else {
               var529 = var525;
            }

            return var529;
         }

         String var486 = "Unreachable code reached";
         RuntimeException var487 = new RuntimeException(var486);
         throw var487;
      }

      Throwable var497;
      if (var6) {
         var497 = var482;
      } else {
         var497 = var482;
      }

      Throwable var498 = var497;
      throw var498;
   }

   public static Result_Refi32_RefStr get_or_try$e6b3bae3956ed04e(Pointer var0, Closure_fac561dba6447bf5 var1) {
      return get_or_try$e6b3bae3956ed04e$relative(var0, 0L, 0L, var1);
   }
}
