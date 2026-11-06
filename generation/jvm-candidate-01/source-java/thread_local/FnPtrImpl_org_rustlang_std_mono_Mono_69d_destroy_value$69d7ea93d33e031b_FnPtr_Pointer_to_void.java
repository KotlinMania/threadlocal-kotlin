package thread_local;

import org.rustlang.runtime.FnPtr_Pointer_to_void;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.RustCopy;
import org.rustlang.runtime.StaticFunctionPointer;
import org.rustlang.std.mono.Mono_69d;

public final class FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void
   implements FnPtr_Pointer_to_void,
   StaticFunctionPointer,
   RustCopy {
   @Override
   public final Object rustCopy() {
      return new FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void();
   }

   @Override
   public void call$relative(Pointer var1, long var2, long var4) {
      var1 = Pointer.materializeRelative(var1, var2, var4);
      Mono_69d.destroy_value$69d7ea93d33e031b(var1);
   }

   @Override
   public String functionPointerIdentity() {
      return "org/rustlang/std/mono/Mono_69d::destroy_value$69d7ea93d33e031b:(Lorg/rustlang/runtime/Pointer;)V";
   }

   public static String functionPointerIdentity(FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void var0) {
      return var0.functionPointerIdentity();
   }

   @Override
   public void call(Pointer var1) {
      Mono_69d.destroy_value$69d7ea93d33e031b(var1);
   }

   public static void call(FnPtrImpl_org_rustlang_std_mono_Mono_69d_destroy_value$69d7ea93d33e031b_FnPtr_Pointer_to_void var0, Pointer var1) {
      var0.call(var1);
   }
}
