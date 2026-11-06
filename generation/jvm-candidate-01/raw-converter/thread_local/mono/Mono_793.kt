package thread_local.mono

object Mono_793 {
    fun Closure_a7ee33d39c48864b(var0: thread_local.Closure_a7ee33d39c48864b?): Result_i32_Unit {
        var var0: thread_local.Closure_a7ee33d39c48864b? = var0
        val var3: Closure_6d2b31d95fe29559 = Closure_6d2b31d95fe29559()
        var0 = thread_local.Closure_a7ee33d39c48864b(var3)
        Closure_6d2b31d95fe29559()
        val var1: kotlin.Int = threadlocal_jvm_probe.mono.Mono_456.Closure_6d2b31d95fe29559()
        val var5: Result_i32_Unit.Ok = Result_i32_Unit.Ok(var1)
        return var5
    }
}
