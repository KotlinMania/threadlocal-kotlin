package thread_local.mono;

import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.mono.Mono_7ed;
import org.rustlang.core.mono.Mono_e18;
import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_Unit_i32;
import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_Unit_i32.Break;
import org.rustlang.core.ops.control_flow.ControlFlow_core_result_Result_Void_Unit_i32.Continue;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.option.Option_Refi32.Some;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.core.result.Result_Void_Unit;
import org.rustlang.core.result.Result_Refi32_Unit.Ok;
import org.rustlang.core.result.Result_Void_Unit.Err;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;
import thread_local.Closure_725caa66ec67483c;
import thread_local._rj_c_7468726561645f6964;
import thread_local.thread_id.Thread;
import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3;

public class Mono_ec5 {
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
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_ec5#3132236d16e2a41b", "_constant_factory_3132236d16e2a41b_1");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Result_Refi32_Unit get_or_try$ec55b9aab7b8653e$relative(Pointer var0, long var1, long var3, Closure_725caa66ec67483c var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      boolean var6 = true;

      label2757: {
         try {
            var626 = _rj_c_7468726561645f6964.get();
         } catch (Throwable var620) {
            break label2757;
         }

         var6 = true;

         Thread var7;
         try {
            var7 = var626;
         } finally {
            break label2757;
         }

         var7 = var7;
         var6 = true;

         try {
            var7 = (Thread)Pointer.copyManagedValue(var7);
         } finally {
            break label2757;
         }

         var6 = true;

         try {
            var7 = var7;
         } finally {
            break label2757;
         }

         var6 = true;

         Pointer var8;
         try {
            var8 = var0;
         } finally {
            break label2757;
         }

         var6 = true;

         try {
            var7 = var7;
         } finally {
            break label2757;
         }

         var6 = true;

         try {
            var642 = Mono_dee.get_inner$deee656b5ea6e8b5(var8, var7);
         } finally {
            break label2757;
         }

         label2758: {
            Option_Refi32 var667 = var642;
            long var9 = Option_Refi32._unionDiscriminant(var667);
            boolean var11;
            Result_Refi32_Unit var668;
            if (var9 != 1L) {
               if (var9 != 0L) {
                  break label2758;
               }

               Closure_f2877ad9a9eebfa3 var643 = new Closure_f2877ad9a9eebfa3();
               new Closure_725caa66ec67483c(var643);
               var6 = false;

               try {
                  var644 = new Closure_f2877ad9a9eebfa3();
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var645 = new Closure_725caa66ec67483c(var644);
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var646 = Mono_9be.Closure_725caa66ec67483c(var645);
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var647 = var646;
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var648 = Mono_7ed.branch$7ed1277c2905b80c(var647);
               } finally {
                  break label2757;
               }

               Continue var12 = var648;
               var9 = ControlFlow_core_result_Result_Void_Unit_i32._unionDiscriminant(var12);
               if (var9 == 0L) {
                  var12 = var648;
                  var12 = (Continue)var12;
                  int var13 = var12.value;
                  var6 = false;

                  try {
                     var628 = var626;
                  } finally {
                     break label2757;
                  }

                  Thread var629 = var628;
                  var6 = false;

                  try {
                     var630 = Pointer.copyManagedValue(var629);
                  } finally {
                     break label2757;
                  }

                  var6 = false;

                  try {
                     var631 = (Thread)var630;
                  } finally {
                     break label2757;
                  }

                  var6 = false;

                  try {
                     var0 = var0;
                  } finally {
                     break label2757;
                  }

                  var6 = false;

                  try {
                     var632 = var631;
                  } finally {
                     break label2757;
                  }

                  var6 = false;

                  try {
                     var633 = Mono_d8d.insert$d8d61639eb4ad4ba(var0, var632, var13);
                  } finally {
                     break label2757;
                  }

                  Pointer var634 = var633;
                  Ok var635 = new Ok(var634);
                  Result_Refi32_Unit var636 = var635;
                  Result_Refi32_Unit var637 = var636;
                  Result_Refi32_Unit var623 = var637;
                  return var623;
               }

               if (var9 != 1L) {
                  break label2758;
               }

               ControlFlow_core_result_Result_Void_Unit_i32 var649 = var648;
               Break var650 = (Break)var649;
               Result_Void_Unit var651 = var650.value;
               var6 = false;

               try {
                  var652 = new Err();
               } finally {
                  break label2757;
               }

               Err var653 = var652;
               var6 = false;

               try {
                  var654 = Pointer.copyManagedValue(var653);
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var655 = (Err)var654;
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var627 = _constant_shared_3132236d16e2a41b_2();
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var656 = var655;
               } finally {
                  break label2757;
               }

               var6 = false;

               try {
                  var657 = Mono_e18.from_residual$e18aeed064bc5725(var656, var627);
               } finally {
                  break label2757;
               }

               Result_Refi32_Unit var658 = var657;
               var668 = var658;
               var11 = false;
            } else {
               Option_Refi32 var661 = var642;
               Some var662 = (Some)var661;
               Pointer var663 = Pointer.materializeRelative(var662.value, var662.value$rcj$elementOffset, var662.value$rcj$byteOffset);
               Ok var664 = new Ok(var663);
               Result_Refi32_Unit var665 = var664;
               Result_Refi32_Unit var666 = var665;
               var668 = var666;
               var11 = true;
            }

            Result_Refi32_Unit var672;
            if (var11) {
               var672 = var668;
            } else {
               var672 = var668;
            }

            return var672;
         }

         String var624 = "Unreachable code reached";
         RuntimeException var625 = new RuntimeException(var624);
         throw var625;
      }

      Throwable var659;
      if (var6) {
         var659 = var620;
      } else {
         var659 = var620;
      }

      var659 = var659;
      throw var659;
   }

   public static Result_Refi32_Unit get_or_try$ec55b9aab7b8653e(Pointer var0, Closure_725caa66ec67483c var1) {
      return get_or_try$ec55b9aab7b8653e$relative(var0, 0L, 0L, var1);
   }
}
