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
import thread_local.Closure_b3ae6de6e859fd10;
import thread_local._rj_c_7468726561645f6964;
import thread_local.thread_id.Thread;

public class Mono_c9a {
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
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_c9a#3132236d16e2a41b", "_constant_factory_3132236d16e2a41b_1");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Result_Refi32_Unit get_or_try$c9a58c29864aa788$relative(Pointer var0, long var1, long var3, Closure_b3ae6de6e859fd10 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      boolean var6 = true;

      label2576: {
         try {
            var578 = _rj_c_7468726561645f6964.get();
         } catch (Throwable var572) {
            break label2576;
         }

         var6 = true;

         Thread var7;
         try {
            var7 = var578;
         } finally {
            break label2576;
         }

         var7 = var7;
         var6 = true;

         try {
            var7 = (Thread)Pointer.copyManagedValue(var7);
         } finally {
            break label2576;
         }

         var6 = true;

         try {
            var7 = var7;
         } finally {
            break label2576;
         }

         var6 = true;

         Pointer var8;
         try {
            var8 = var0;
         } finally {
            break label2576;
         }

         var6 = true;

         try {
            var7 = var7;
         } finally {
            break label2576;
         }

         var6 = true;

         try {
            var594 = Mono_dee.get_inner$deee656b5ea6e8b5(var8, var7);
         } finally {
            break label2576;
         }

         label2577: {
            Option_Refi32 var617 = var594;
            long var9 = Option_Refi32._unionDiscriminant(var617);
            boolean var11;
            Result_Refi32_Unit var618;
            if (var9 != 1L) {
               if (var9 != 0L) {
                  break label2577;
               }

               new Closure_b3ae6de6e859fd10();
               var6 = false;

               try {
                  var595 = new Closure_b3ae6de6e859fd10();
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var596 = Mono_be5.Closure_b3ae6de6e859fd10(var595);
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var597 = var596;
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var598 = Mono_7ed.branch$7ed1277c2905b80c(var597);
               } finally {
                  break label2576;
               }

               Continue var12 = var598;
               var9 = ControlFlow_core_result_Result_Void_Unit_i32._unionDiscriminant(var12);
               if (var9 == 0L) {
                  var12 = var598;
                  var12 = (Continue)var12;
                  int var13 = var12.value;
                  var6 = false;

                  try {
                     var580 = var578;
                  } finally {
                     break label2576;
                  }

                  Thread var581 = var580;
                  var6 = false;

                  try {
                     var582 = Pointer.copyManagedValue(var581);
                  } finally {
                     break label2576;
                  }

                  var6 = false;

                  try {
                     var583 = (Thread)var582;
                  } finally {
                     break label2576;
                  }

                  var6 = false;

                  try {
                     var0 = var0;
                  } finally {
                     break label2576;
                  }

                  var6 = false;

                  try {
                     var584 = var583;
                  } finally {
                     break label2576;
                  }

                  var6 = false;

                  try {
                     var585 = Mono_d8d.insert$d8d61639eb4ad4ba(var0, var584, var13);
                  } finally {
                     break label2576;
                  }

                  Pointer var586 = var585;
                  Ok var587 = new Ok(var586);
                  Result_Refi32_Unit var588 = var587;
                  Result_Refi32_Unit var589 = var588;
                  Result_Refi32_Unit var575 = var589;
                  return var575;
               }

               if (var9 != 1L) {
                  break label2577;
               }

               ControlFlow_core_result_Result_Void_Unit_i32 var599 = var598;
               Break var600 = (Break)var599;
               Result_Void_Unit var601 = var600.value;
               var6 = false;

               try {
                  var602 = new Err();
               } finally {
                  break label2576;
               }

               Err var603 = var602;
               var6 = false;

               try {
                  var604 = Pointer.copyManagedValue(var603);
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var605 = (Err)var604;
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var579 = _constant_shared_3132236d16e2a41b_2();
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var606 = var605;
               } finally {
                  break label2576;
               }

               var6 = false;

               try {
                  var607 = Mono_e18.from_residual$e18aeed064bc5725(var606, var579);
               } finally {
                  break label2576;
               }

               Result_Refi32_Unit var608 = var607;
               var618 = var608;
               var11 = false;
            } else {
               Option_Refi32 var611 = var594;
               Some var612 = (Some)var611;
               Pointer var613 = Pointer.materializeRelative(var612.value, var612.value$rcj$elementOffset, var612.value$rcj$byteOffset);
               Ok var614 = new Ok(var613);
               Result_Refi32_Unit var615 = var614;
               Result_Refi32_Unit var616 = var615;
               var618 = var616;
               var11 = true;
            }

            Result_Refi32_Unit var622;
            if (var11) {
               var622 = var618;
            } else {
               var622 = var618;
            }

            return var622;
         }

         String var576 = "Unreachable code reached";
         RuntimeException var577 = new RuntimeException(var576);
         throw var577;
      }

      Throwable var609;
      if (var6) {
         var609 = var572;
      } else {
         var609 = var572;
      }

      var609 = var609;
      throw var609;
   }

   public static Result_Refi32_Unit get_or_try$c9a58c29864aa788(Pointer var0, Closure_b3ae6de6e859fd10 var1) {
      return get_or_try$c9a58c29864aa788$relative(var0, 0L, 0L, var1);
   }
}
