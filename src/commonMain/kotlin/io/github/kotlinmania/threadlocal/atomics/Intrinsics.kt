// staged from library/core/src/sync/atomic.rs (upstream Rust, unmodified)
// slice: original paste lines 3981-4339
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_store<T: Copy>(dst: *mut T, val: T, order: Ordering) {
//     // SAFETY: the caller must uphold the safety contract for `atomic_store`.
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_store::<T, { AO::Relaxed }>(dst, val),
//             Release => intrinsics::atomic_store::<T, { AO::Release }>(dst, val),
//             SeqCst => intrinsics::atomic_store::<T, { AO::SeqCst }>(dst, val),
//             Acquire => panic!("there is no such thing as an acquire store"),
//             AcqRel => panic!("there is no such thing as an acquire-release store"),
//         }
//     }
// }
//
// #[inline]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_load<T: Copy>(dst: *const T, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_load`.
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_load::<T, { AO::Relaxed }>(dst),
//             Acquire => intrinsics::atomic_load::<T, { AO::Acquire }>(dst),
//             SeqCst => intrinsics::atomic_load::<T, { AO::SeqCst }>(dst),
//             Release => panic!("there is no such thing as a release load"),
//             AcqRel => panic!("there is no such thing as an acquire-release load"),
//         }
//     }
// }
//
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_swap<T: Copy>(dst: *mut T, val: T, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_swap`.
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_xchg::<T, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_xchg::<T, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_xchg::<T, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_xchg::<T, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_xchg::<T, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// /// Returns the previous value (like __sync_fetch_and_add).
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_add<T: Copy, U: Copy>(dst: *mut T, val: U, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_add`.
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_xadd::<T, U, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_xadd::<T, U, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_xadd::<T, U, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_xadd::<T, U, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_xadd::<T, U, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// /// Returns the previous value (like __sync_fetch_and_sub).
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_sub<T: Copy, U: Copy>(dst: *mut T, val: U, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_sub`.
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_xsub::<T, U, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_xsub::<T, U, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_xsub::<T, U, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_xsub::<T, U, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_xsub::<T, U, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// /// Publicly exposed for stdarch; nobody else should use this.
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[unstable(feature = "core_intrinsics", issue = "none")]
// #[doc(hidden)]
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// pub const unsafe fn atomic_compare_exchange<T: Copy>(
// dst: *mut T,
// old: T,
// new: T,
// success: Ordering,
// failure: Ordering,
// ) -> Result<T, T> {
//     // SAFETY: the caller must uphold the safety contract for `atomic_compare_exchange`.
//     let (val, ok) = unsafe {
//         match (success, failure) {
//             (Relaxed, Relaxed) => {
//             intrinsics::atomic_cxchg::<T, { AO::Relaxed }, { AO::Relaxed }>(dst, old, new)
//         }
//             (Relaxed, Acquire) => {
//             intrinsics::atomic_cxchg::<T, { AO::Relaxed }, { AO::Acquire }>(dst, old, new)
//         }
//             (Relaxed, SeqCst) => {
//             intrinsics::atomic_cxchg::<T, { AO::Relaxed }, { AO::SeqCst }>(dst, old, new)
//         }
//             (Acquire, Relaxed) => {
//             intrinsics::atomic_cxchg::<T, { AO::Acquire }, { AO::Relaxed }>(dst, old, new)
//         }
//             (Acquire, Acquire) => {
//             intrinsics::atomic_cxchg::<T, { AO::Acquire }, { AO::Acquire }>(dst, old, new)
//         }
//             (Acquire, SeqCst) => {
//             intrinsics::atomic_cxchg::<T, { AO::Acquire }, { AO::SeqCst }>(dst, old, new)
//         }
//             (Release, Relaxed) => {
//             intrinsics::atomic_cxchg::<T, { AO::Release }, { AO::Relaxed }>(dst, old, new)
//         }
//             (Release, Acquire) => {
//             intrinsics::atomic_cxchg::<T, { AO::Release }, { AO::Acquire }>(dst, old, new)
//         }
//             (Release, SeqCst) => {
//             intrinsics::atomic_cxchg::<T, { AO::Release }, { AO::SeqCst }>(dst, old, new)
//         }
//             (AcqRel, Relaxed) => {
//             intrinsics::atomic_cxchg::<T, { AO::AcqRel }, { AO::Relaxed }>(dst, old, new)
//         }
//             (AcqRel, Acquire) => {
//             intrinsics::atomic_cxchg::<T, { AO::AcqRel }, { AO::Acquire }>(dst, old, new)
//         }
//             (AcqRel, SeqCst) => {
//             intrinsics::atomic_cxchg::<T, { AO::AcqRel }, { AO::SeqCst }>(dst, old, new)
//         }
//             (SeqCst, Relaxed) => {
//             intrinsics::atomic_cxchg::<T, { AO::SeqCst }, { AO::Relaxed }>(dst, old, new)
//         }
//             (SeqCst, Acquire) => {
//             intrinsics::atomic_cxchg::<T, { AO::SeqCst }, { AO::Acquire }>(dst, old, new)
//         }
//             (SeqCst, SeqCst) => {
//             intrinsics::atomic_cxchg::<T, { AO::SeqCst }, { AO::SeqCst }>(dst, old, new)
//         }
//             (_, AcqRel) => panic!("there is no such thing as an acquire-release failure ordering"),
//             (_, Release) => panic!("there is no such thing as a release failure ordering"),
//         }
//     };
//     if ok { Ok(val) } else { Err(val) }
// }
//
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_compare_exchange_weak<T: Copy>(
// dst: *mut T,
// old: T,
// new: T,
// success: Ordering,
// failure: Ordering,
// ) -> Result<T, T> {
//     // SAFETY: the caller must uphold the safety contract for `atomic_compare_exchange_weak`.
//     let (val, ok) = unsafe {
//         match (success, failure) {
//             (Relaxed, Relaxed) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Relaxed }, { AO::Relaxed }>(dst, old, new)
//         }
//             (Relaxed, Acquire) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Relaxed }, { AO::Acquire }>(dst, old, new)
//         }
//             (Relaxed, SeqCst) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Relaxed }, { AO::SeqCst }>(dst, old, new)
//         }
//             (Acquire, Relaxed) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Acquire }, { AO::Relaxed }>(dst, old, new)
//         }
//             (Acquire, Acquire) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Acquire }, { AO::Acquire }>(dst, old, new)
//         }
//             (Acquire, SeqCst) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Acquire }, { AO::SeqCst }>(dst, old, new)
//         }
//             (Release, Relaxed) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Release }, { AO::Relaxed }>(dst, old, new)
//         }
//             (Release, Acquire) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Release }, { AO::Acquire }>(dst, old, new)
//         }
//             (Release, SeqCst) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::Release }, { AO::SeqCst }>(dst, old, new)
//         }
//             (AcqRel, Relaxed) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::AcqRel }, { AO::Relaxed }>(dst, old, new)
//         }
//             (AcqRel, Acquire) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::AcqRel }, { AO::Acquire }>(dst, old, new)
//         }
//             (AcqRel, SeqCst) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::AcqRel }, { AO::SeqCst }>(dst, old, new)
//         }
//             (SeqCst, Relaxed) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::SeqCst }, { AO::Relaxed }>(dst, old, new)
//         }
//             (SeqCst, Acquire) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::SeqCst }, { AO::Acquire }>(dst, old, new)
//         }
//             (SeqCst, SeqCst) => {
//             intrinsics::atomic_cxchgweak::<T, { AO::SeqCst }, { AO::SeqCst }>(dst, old, new)
//         }
//             (_, AcqRel) => panic!("there is no such thing as an acquire-release failure ordering"),
//             (_, Release) => panic!("there is no such thing as a release failure ordering"),
//         }
//     };
//     if ok { Ok(val) } else { Err(val) }
// }
//
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_and<T: Copy, U: Copy>(dst: *mut T, val: U, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_and`
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_and::<T, U, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_and::<T, U, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_and::<T, U, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_and::<T, U, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_and::<T, U, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_nand<T: Copy, U: Copy>(dst: *mut T, val: U, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_nand`
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_nand::<T, U, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_nand::<T, U, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_nand::<T, U, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_nand::<T, U, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_nand::<T, U, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_or<T: Copy, U: Copy>(dst: *mut T, val: U, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_or`
//     unsafe {
//         match order {
//             SeqCst => intrinsics::atomic_or::<T, U, { AO::SeqCst }>(dst, val),
//             Acquire => intrinsics::atomic_or::<T, U, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_or::<T, U, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_or::<T, U, { AO::AcqRel }>(dst, val),
//             Relaxed => intrinsics::atomic_or::<T, U, { AO::Relaxed }>(dst, val),
//         }
//     }
// }
//
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_xor<T: Copy, U: Copy>(dst: *mut T, val: U, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_xor`
//     unsafe {
//         match order {
//             SeqCst => intrinsics::atomic_xor::<T, U, { AO::SeqCst }>(dst, val),
//             Acquire => intrinsics::atomic_xor::<T, U, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_xor::<T, U, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_xor::<T, U, { AO::AcqRel }>(dst, val),
//             Relaxed => intrinsics::atomic_xor::<T, U, { AO::Relaxed }>(dst, val),
//         }
//     }
// }
//
// /// Updates `*dst` to the max value of `val` and the old value (signed comparison)
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_max<T: Copy>(dst: *mut T, val: T, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_max`
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_max::<T, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_max::<T, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_max::<T, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_max::<T, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_max::<T, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// /// Updates `*dst` to the min value of `val` and the old value (signed comparison)
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_min<T: Copy>(dst: *mut T, val: T, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_min`
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_min::<T, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_min::<T, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_min::<T, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_min::<T, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_min::<T, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// /// Updates `*dst` to the max value of `val` and the old value (unsigned comparison)
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_umax<T: Copy>(dst: *mut T, val: T, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_umax`
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_umax::<T, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_umax::<T, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_umax::<T, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_umax::<T, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_umax::<T, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
// /// Updates `*dst` to the min value of `val` and the old value (unsigned comparison)
// #[inline]
// #[cfg(target_has_atomic)]
// #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
// #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
// const unsafe fn atomic_umin<T: Copy>(dst: *mut T, val: T, order: Ordering) -> T {
//     // SAFETY: the caller must uphold the safety contract for `atomic_umin`
//     unsafe {
//         match order {
//             Relaxed => intrinsics::atomic_umin::<T, { AO::Relaxed }>(dst, val),
//             Acquire => intrinsics::atomic_umin::<T, { AO::Acquire }>(dst, val),
//             Release => intrinsics::atomic_umin::<T, { AO::Release }>(dst, val),
//             AcqRel => intrinsics::atomic_umin::<T, { AO::AcqRel }>(dst, val),
//             SeqCst => intrinsics::atomic_umin::<T, { AO::SeqCst }>(dst, val),
//         }
//     }
// }
//
//
