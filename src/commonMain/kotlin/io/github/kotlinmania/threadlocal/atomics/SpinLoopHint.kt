// staged from library/core/src/sync/atomic.rs (upstream Rust, unmodified)
// slice: original paste lines 4619-4630
//
// /// Signals the processor that it is inside a busy-wait spin-loop ("spin lock").
// ///
// /// This function is deprecated in favor of [`hint::spin_loop`].
// ///
// /// [`hint::spin_loop`]: crate::hint::spin_loop
// #[inline]
// #[stable(feature = "spin_loop_hint", since = "1.24.0")]
// #[deprecated(since = "1.51.0", note = "use hint::spin_loop instead")]
// pub fn spin_loop_hint() {
//     spin_loop()
// }
//
