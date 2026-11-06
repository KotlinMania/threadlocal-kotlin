package thread_local.mono;

import org.rustlang.core._rj_c_68696e74;
import org.rustlang.core.marker.PhantomData_RefStr;
import org.rustlang.core.panic.location.Location;
import org.rustlang.core.ptr.non_null.NonNull_Str;
import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.core.result.Result_Refi32_Unit.Ok;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.Utf8View;

public class Mono_379 {
   // $VF: synthetic method
   private static Location _constant_factory_9e2228ccff13212d_0() {
      return new Location(
         new NonNull_Str(
            Utf8View.fromJavaString(
               "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/unreachable.rs"
            )
         ),
         47,
         23,
         new PhantomData_RefStr()
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_factory_8f10f8f73f68693a_1() {
      return Pointer.constantCell(
         "threadlocal_jvm_probe::constant::21602f5ac594b290",
         _constant_factory_9e2228ccff13212d_0(),
         24L,
         "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71",
         8L
      );
   }

   // $VF: synthetic method
   private static Pointer _constant_shared_8f10f8f73f68693a_2() {
      return (Pointer)Pointer.sharedConstant("thread_local/mono/Mono_379#8f10f8f73f68693a", "_constant_factory_8f10f8f73f68693a_1");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static Pointer unchecked_unwrap_ok$379fc9f66b6381b7(Result_Refi32_Unit var0) {
      long var1 = Result_Refi32_Unit._unionDiscriminant(var0);
      if (var1 != 0L) {
         if (var1 == 1L) {
            Result_Refi32_Unit var5 = var0;
            Result_Refi32_Unit var4 = var5;

            label260: {
               try {
                  var51 = _constant_shared_8f10f8f73f68693a_2();
               } catch (Throwable var38) {
                  break label260;
               }

               Result_Refi32_Unit var3 = var0;
               var4 = var3;

               try {
                  _rj_c_68696e74.unreachable_unchecked(var51);
               } finally {
                  break label260;
               }

               var3 = var0;
               var4 = var3;

               try {
                  var43 = "Diverging Rust call returned unexpectedly";
               } finally {
                  break label260;
               }

               var5 = var0;
               var4 = var5;

               try {
                  var53 = new AssertionError(var43);
               } finally {
                  break label260;
               }

               var0 = var0;
               var4 = var0;

               label232:
               try {
                  throw var53;
               } finally {
                  break label232;
               }
            }

            var4 = var4;
            var1 = Result_Refi32_Unit._unionDiscriminant(var4);
            Throwable var54;
            if (var1 != 0L) {
               var54 = var38;
            } else {
               var54 = var38;
            }

            Throwable var55 = var54;
            throw var55;
         }
      } else {
         Result_Refi32_Unit var44 = var0;
         Result_Refi32_Unit var45 = (Ok)var44;
         Pointer var49 = Pointer.materializeRelative(var45.value, var45.value$rcj$elementOffset, var45.value$rcj$byteOffset);
         var45 = var45;
         var1 = Result_Refi32_Unit._unionDiscriminant(var45);
         Pointer var47 = var49;
         if (var1 == 0L) {
            Pointer var59 = var47;
            return var59;
         }

         if (var1 == 1L) {
            var49 = var49;
            Pointer var58 = var49;
            return var58;
         }
      }

      String var56 = "Unreachable code reached";
      RuntimeException var57 = new RuntimeException(var56);
      throw var57;
   }
}
