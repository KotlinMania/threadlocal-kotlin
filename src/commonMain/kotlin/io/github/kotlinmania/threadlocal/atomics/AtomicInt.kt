// staged from library/core/src/sync/atomic.rs (upstream Rust, unmodified)
// slice: original paste lines 2577-2583
//
// #[allow(unused_macros)] // This macro ends up being unused on some architectures.
// macro_rules! if_8_bit {
//     (u8, $( yes = [$($yes:tt)*], )? $( no = [$($no:tt)*], )? ) => { concat!("", $($($yes)*)?) };
//     (i8, $( yes = [$($yes:tt)*], )? $( no = [$($no:tt)*], )? ) => { concat!("", $($($yes)*)?) };
//     ($_:ident, $( yes = [$($yes:tt)*], )? $( no = [$($no:tt)*], )? ) => { concat!("", $($($no)*)?) };
// }
//
// slice: original paste lines 2585-3966
// #[cfg(target_has_atomic_load_store)]
// macro_rules! atomic_int {
//     ($cfg_base:meta,
//     $cfg_cas:meta,
//     $cfg_align:meta,
//     $stable:meta,
//     $stable_cxchg:meta,
//     $stable_debug:meta,
//     $stable_access:meta,
//     $stable_from:meta,
//     $stable_nand:meta,
//     $const_stable_new:meta,
//     $const_stable_into_inner:meta,
//     $s_int_type:literal,
//     $extra_feature:expr,
//     $min_fn:ident, $max_fn:ident,
//     $align:expr,
//     $int_type:ident $atomic_type:ident) => {
//         /// An integer type which can be safely shared between threads.
//         ///
//         /// This type has the same
//         #[doc = if_8_bit!(
//         $int_type,
//         yes = ["size, alignment, and bit validity"],
//         no = ["size and bit validity"],
//         )]
//         /// as the underlying integer type, [`
//         #[doc = $s_int_type]
//         /// `].
//         #[doc = if_8_bit! {
//         $int_type,
//         no = [
//             "However, the alignment of this type is always equal to its ",
//             "size, even on targets where [`", $s_int_type, "`] has a ",
//         "lesser alignment."
//         ],
//     }]
//         ///
//         /// For more about the differences between atomic types and
//         /// non-atomic types as well as information about the portability of
//         /// this type, please see the [module-level documentation].
//         ///
//         /// **Note:** This type is only available on platforms that support
//         /// atomic loads and stores of [`
//         #[doc = $s_int_type]
//         /// `].
//         ///
//         /// [module-level documentation]: crate::sync::atomic
//         #[$stable]
//         pub type $atomic_type = Atomic<$int_type>;
//
//         #[$stable]
//         impl Default for $atomic_type {
//             #[inline]
//             fn default() -> Self {
//                 Self::new(Default::default())
//             }
//         }
//
//         #[$stable_from]
//         #[rustc_const_unstable(feature = "const_convert", issue = "143773")]
//         const impl From<$int_type> for $atomic_type {
//         #[doc = concat!("Converts an `", stringify!($int_type), "` into an `", stringify!($atomic_type), "`.")]
//         #[inline]
//         fn from(v: $int_type) -> Self { Self::new(v) }
//     }
//
//         #[$stable_debug]
//         impl fmt::Debug for $atomic_type {
//         fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
//         fmt::Debug::fmt(&self.load(Ordering::Relaxed), f)
//     }
//     }
//
//     impl $atomic_type {
//         /// Creates a new atomic integer.
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```")]
//         #[cfg_attr(not($cfg_base), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::", stringify!($atomic_type), ";")]
//         ///
//         #[doc = concat!("let atomic_forty_two = ", stringify!($atomic_type), "::new(42);")]
//         /// ```
//         #[inline]
//         #[$stable]
//         #[$const_stable_new]
//         #[must_use]
//         pub const fn new(v: $int_type) -> Self {
//         // SAFETY:
//         // `Atomic<T>` is essentially a transparent wrapper around `T`.
//         unsafe { transmute(v) }
//     }
//
//         /// Creates a new reference to an atomic integer from a pointer.
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```rust")]
//         #[cfg_attr(not($cfg_base), doc = "```rust,compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{self, ", stringify!($atomic_type), "};")]
//         ///
//         /// // Get a pointer to an allocated value
//         #[doc = concat!("let ptr: *mut ", stringify!($int_type), " = Box::into_raw(Box::new(0));")]
//         ///
//         #[doc = concat!("assert!(ptr.cast::<", stringify!($atomic_type), ">().is_aligned());")]
//         ///
//         /// {
//         ///     // Create an atomic view of the allocated value
//         // SAFETY: this is a doc comment, tidy, it can't hurt you (also guaranteed by the construction of `ptr` and the assert above)
//         #[doc = concat!("    let atomic = unsafe {", stringify!($atomic_type), "::from_ptr(ptr) };")]
//         ///
//         ///     // Use `atomic` for atomic operations, possibly share it with other threads
//         ///     atomic.store(1, atomic::Ordering::Relaxed);
//         /// }
//         ///
//         /// // It's ok to non-atomically access the value behind `ptr`,
//         /// // since the reference to the atomic ended its lifetime in the block above
//         /// assert_eq!(unsafe { *ptr }, 1);
//         ///
//         /// // Deallocate the value
//         /// unsafe { drop(Box::from_raw(ptr)) }
//         /// ```
//         ///
//         /// # Safety
//         ///
//         /// * `ptr` must be aligned to
//         #[doc = concat!("  `align_of::<", stringify!($atomic_type), ">()`")]
//         #[doc = if_8_bit!{
//         $int_type,
//         yes = [
//             "  (note that this is always true, since `align_of::<",
//             stringify!($atomic_type), ">() == 1`)."
//         ],
//         no = [
//             "  (note that on some platforms this can be bigger than `align_of::<",
//             stringify!($int_type), ">()`)."
//         ],
//     }]
//         /// * `ptr` must be [valid] for both reads and writes for the whole lifetime `'a`.
//         /// * You must adhere to the [Memory model for atomic accesses]. In particular, it is not
//         ///   allowed to mix conflicting atomic and non-atomic accesses, or atomic accesses of different
//         ///   sizes, without synchronization.
//         ///
//         /// [valid]: crate::ptr#safety
//         /// [Memory model for atomic accesses]: self#memory-model-for-atomic-accesses
//         #[inline]
//         #[stable(feature = "atomic_from_ptr", since = "1.75.0")]
//         #[rustc_const_stable(feature = "const_atomic_from_ptr", since = "1.84.0")]
//         pub const unsafe fn from_ptr<'a>(ptr: *mut $int_type) -> &'a $atomic_type {
//             // SAFETY: guaranteed by the caller
//             unsafe { &*ptr.cast() }
//         }
//
//         /// Returns a mutable reference to the underlying integer.
//         ///
//         /// This is safe because the mutable reference guarantees that no other threads are
//         /// concurrently accessing the atomic data.
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```")]
//         #[cfg_attr(not($cfg_base), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let mut some_var = ", stringify!($atomic_type), "::new(10);")]
//         /// assert_eq!(*some_var.get_mut(), 10);
//         /// *some_var.get_mut() = 5;
//         /// assert_eq!(some_var.load(Ordering::SeqCst), 5);
//         /// ```
//         #[inline]
//         #[$stable_access]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         pub const fn get_mut(&mut self) -> &mut $int_type {
//         // SAFETY:
//         // `Atomic<T>` is essentially a transparent wrapper around `T`.
//         unsafe { &mut *self.as_ptr() }
//     }
//
//         #[doc = concat!("Get atomic access to a `&mut ", stringify!($int_type), "`.")]
//         ///
//         #[doc = if_8_bit! {
//         $int_type,
//         no = [
//             "**Note:** This function is only available on targets where `",
//             stringify!($atomic_type), "` has the same alignment as `", stringify!($int_type), "`."
//         ],
//     }]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_align, doc = "```rust")]
//         #[cfg_attr(not($cfg_align), doc = "```rust,compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         /// let mut some_int = 123;
//         #[doc = concat!("let a = ", stringify!($atomic_type), "::from_mut(&mut some_int);")]
//         /// a.store(100, Ordering::Relaxed);
//         /// assert_eq!(some_int, 100);
//         /// ```
//         ///
//         #[inline]
//         #[cfg(any($cfg_align, doc))]
//         #[stable(feature = "atomic_from_mut", since = "1.98.0")]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         pub const fn from_mut(v: &mut $int_type) -> &mut Self {
//         let [] = [(); align_of::<Self>() - align_of::<$int_type>()];
//         // SAFETY:
//         //  - the mutable reference guarantees unique ownership.
//         //  - the alignment of `$int_type` and `Self` is the
//         //    same, as promised by $cfg_align and verified above.
//         unsafe { &mut *(v as *mut $int_type as *mut Self) }
//     }
//
//         #[doc = concat!("Get non-atomic access to a `&mut [", stringify!($atomic_type), "]` slice")]
//         ///
//         /// This is safe because the mutable reference guarantees that no other threads are
//         /// concurrently accessing the atomic data.
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```ignore-wasm")]
//         #[cfg_attr(not($cfg_base), doc = "```ignore-wasm,compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let mut some_ints = [const { ", stringify!($atomic_type), "::new(0) }; 10];")]
//         ///
//         #[doc = concat!("let view: &mut [", stringify!($int_type), "] = ", stringify!($atomic_type), "::get_mut_slice(&mut some_ints);")]
//         /// assert_eq!(view, [0; 10]);
//         /// view
//         ///     .iter_mut()
//         ///     .enumerate()
//         ///     .for_each(|(idx, int)| *int = idx as _);
//         ///
//         /// std::thread::scope(|s| {
//         ///     some_ints
//         ///         .iter()
//         ///         .enumerate()
//         ///         .for_each(|(idx, int)| {
//         ///             s.spawn(move || assert_eq!(int.load(Ordering::Relaxed), idx as _));
//         ///         })
//         /// });
//         /// ```
//         #[inline]
//         #[stable(feature = "atomic_from_mut", since = "1.98.0")]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         pub const fn get_mut_slice(this: &mut [Self]) -> &mut [$int_type] {
//         // SAFETY: the mutable reference guarantees unique ownership.
//         unsafe { &mut *(this as *mut [Self] as *mut [$int_type]) }
//     }
//
//         #[doc = concat!("Get atomic access to a `&mut [", stringify!($int_type), "]` slice.")]
//         ///
//         #[doc = if_8_bit! {
//         $int_type,
//         no = [
//             "**Note:** This function is only available on targets where `",
//             stringify!($atomic_type), "` has the same alignment as `", stringify!($int_type), "`."
//         ],
//     }]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_align, doc = "```ignore-wasm")]
//         #[cfg_attr(not($cfg_align), doc = "```ignore-wasm,compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         /// let mut some_ints = [0; 10];
//         #[doc = concat!("let a = &*", stringify!($atomic_type), "::from_mut_slice(&mut some_ints);")]
//         /// std::thread::scope(|s| {
//         ///     for i in 0..a.len() {
//         ///         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
//         ///     }
//         /// });
//         /// for (i, n) in some_ints.into_iter().enumerate() {
//         ///     assert_eq!(i, n as usize);
//         /// }
//         /// ```
//         #[inline]
//         #[cfg(any($cfg_align, doc))]
//         #[stable(feature = "atomic_from_mut", since = "1.98.0")]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         pub const fn from_mut_slice(v: &mut [$int_type]) -> &mut [Self] {
//         let [] = [(); align_of::<Self>() - align_of::<$int_type>()];
//         // SAFETY:
//         //  - the mutable reference guarantees unique ownership.
//         //  - the alignment of `$int_type` and `Self` is the
//         //    same, as promised by $cfg_align and verified above.
//         unsafe { &mut *(v as *mut [$int_type] as *mut [Self]) }
//     }
//
//         /// Consumes the atomic and returns the contained value.
//         ///
//         /// This is safe because passing `self` by value guarantees that no other threads are
//         /// concurrently accessing the atomic data.
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```")]
//         #[cfg_attr(not($cfg_base), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::", stringify!($atomic_type), ";")]
//         ///
//         #[doc = concat!("let some_var = ", stringify!($atomic_type), "::new(5);")]
//         /// assert_eq!(some_var.into_inner(), 5);
//         /// ```
//         #[inline]
//         #[$stable_access]
//         #[$const_stable_into_inner]
//         pub const fn into_inner(self) -> $int_type {
//         // SAFETY:
//         // `Atomic<T>` is essentially a transparent wrapper around `T`.
//         unsafe { transmute(self) }
//     }
//
//         /// Loads a value from the atomic integer.
//         ///
//         /// `load` takes an [`Ordering`] argument which describes the memory ordering of this operation.
//         /// Possible values are [`SeqCst`], [`Acquire`] and [`Relaxed`].
//         ///
//         /// # Panics
//         ///
//         /// Panics if `order` is [`Release`] or [`AcqRel`].
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```")]
//         #[cfg_attr(not($cfg_base), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let some_var = ", stringify!($atomic_type), "::new(5);")]
//         ///
//         /// assert_eq!(some_var.load(Ordering::Relaxed), 5);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         pub const fn load(&self, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_load(self.as_ptr(), order) }
//     }
//
//         /// Stores a value into the atomic integer.
//         ///
//         /// `store` takes an [`Ordering`] argument which describes the memory ordering of this operation.
//         ///  Possible values are [`SeqCst`], [`Release`] and [`Relaxed`].
//         ///
//         /// # Panics
//         ///
//         /// Panics if `order` is [`Acquire`] or [`AcqRel`].
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_base, doc = "```")]
//         #[cfg_attr(not($cfg_base), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let some_var = ", stringify!($atomic_type), "::new(5);")]
//         ///
//         /// some_var.store(10, Ordering::Relaxed);
//         /// assert_eq!(some_var.load(Ordering::Relaxed), 10);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn store(&self, val: $int_type, order: Ordering) {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_store(self.as_ptr(), val, order); }
//     }
//
//         /// Stores a value into the atomic integer, returning the previous value.
//         ///
//         /// `swap` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let some_var = ", stringify!($atomic_type), "::new(5);")]
//         ///
//         /// assert_eq!(some_var.swap(10, Ordering::Relaxed), 5);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn swap(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_swap(self.as_ptr(), val, order) }
//     }
//
//         /// Stores a value into the atomic integer if the current value is the same as
//         /// the `current` value.
//         ///
//         /// The return value is always the previous value. If it is equal to `current`, then the
//         /// value was updated.
//         ///
//         /// `compare_and_swap` also takes an [`Ordering`] argument which describes the memory
//         /// ordering of this operation. Notice that even when using [`AcqRel`], the operation
//         /// might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
//         /// Using [`Acquire`] makes the store part of this operation [`Relaxed`] if it
//         /// happens, and using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Migrating to `compare_exchange` and `compare_exchange_weak`
//         ///
//         /// `compare_and_swap` is equivalent to `compare_exchange` with the following mapping for
//         /// memory orderings:
//         ///
//         /// Original | Success | Failure
//         /// -------- | ------- | -------
//         /// Relaxed  | Relaxed | Relaxed
//         /// Acquire  | Acquire | Acquire
//         /// Release  | Release | Relaxed
//         /// AcqRel   | AcqRel  | Acquire
//         /// SeqCst   | SeqCst  | SeqCst
//         ///
//         /// `compare_and_swap` and `compare_exchange` also differ in their return type. You can use
//         /// `compare_exchange(...).unwrap_or_else(|x| x)` to recover the behavior of `compare_and_swap`,
//         /// but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
//         /// rather than to infer success vs failure based on the value that was read.
//         ///
//         /// During migration, consider whether it makes sense to use `compare_exchange_weak` instead.
//         /// `compare_exchange_weak` is allowed to fail spuriously even when the comparison succeeds,
//         /// which allows the compiler to generate better assembly code when the compare and swap
//         /// is used in a loop.
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let some_var = ", stringify!($atomic_type), "::new(5);")]
//         ///
//         /// assert_eq!(some_var.compare_and_swap(5, 10, Ordering::Relaxed), 5);
//         /// assert_eq!(some_var.load(Ordering::Relaxed), 10);
//         ///
//         /// assert_eq!(some_var.compare_and_swap(6, 12, Ordering::Relaxed), 10);
//         /// assert_eq!(some_var.load(Ordering::Relaxed), 10);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[deprecated(
//         since = "1.50.0",
//         note = "Use `compare_exchange` or `compare_exchange_weak` instead")
//     ]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn compare_and_swap(&self,
//         current: $int_type,
//         new: $int_type,
//         order: Ordering) -> $int_type {
//         match self.compare_exchange(current,
//         new,
//         order,
//         strongest_failure_ordering(order)) {
//         Ok(x) => x,
//         Err(x) => x,
//     }
//     }
//
//         /// Stores a value into the atomic integer if the current value is the same as
//         /// the `current` value.
//         ///
//         /// The return value is a result indicating whether the new value was written and
//         /// containing the previous value. On success this value is guaranteed to be equal to
//         /// `current`.
//         ///
//         /// `compare_exchange` takes two [`Ordering`] arguments to describe the memory
//         /// ordering of this operation. `success` describes the required ordering for the
//         /// read-modify-write operation that takes place if the comparison with `current` succeeds.
//         /// `failure` describes the required ordering for the load operation that takes place when
//         /// the comparison fails. Using [`Acquire`] as success ordering makes the store part
//         /// of this operation [`Relaxed`], and using [`Release`] makes the successful load
//         /// [`Relaxed`]. The failure ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let some_var = ", stringify!($atomic_type), "::new(5);")]
//         ///
//         /// assert_eq!(some_var.compare_exchange(5, 10,
//         ///                                      Ordering::Acquire,
//         ///                                      Ordering::Relaxed),
//         ///            Ok(5));
//         /// assert_eq!(some_var.load(Ordering::Relaxed), 10);
//         ///
//         /// assert_eq!(some_var.compare_exchange(6, 12,
//         ///                                      Ordering::SeqCst,
//         ///                                      Ordering::Acquire),
//         ///            Err(10));
//         /// assert_eq!(some_var.load(Ordering::Relaxed), 10);
//         /// ```
//         ///
//         /// # Considerations
//         ///
//         /// `compare_exchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
//         /// of CAS operations. In particular, a load of the value followed by a successful
//         /// `compare_exchange` with the previous load *does not ensure* that other threads have not
//         /// changed the value in the interim! This is usually important when the *equality* check in
//         /// the `compare_exchange` is being used to check the *identity* of a value, but equality
//         /// does not necessarily imply identity. This is a particularly common case for pointers, as
//         /// a pointer holding the same address does not imply that the same object exists at that
//         /// address! In this case, `compare_exchange` can lead to the [ABA problem].
//         ///
//         /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//         /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//         #[inline]
//         #[$stable_cxchg]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn compare_exchange(&self,
//         current: $int_type,
//         new: $int_type,
//         success: Ordering,
//         failure: Ordering) -> Result<$int_type, $int_type> {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_compare_exchange(self.as_ptr(), current, new, success, failure) }
//     }
//
//         /// Stores a value into the atomic integer if the current value is the same as
//         /// the `current` value.
//         ///
//         #[doc = concat!("Unlike [`", stringify!($atomic_type), "::compare_exchange`],")]
//         /// this function is allowed to spuriously fail even
//         /// when the comparison succeeds, which can result in more efficient code on some
//         /// platforms. The return value is a result indicating whether the new value was
//         /// written and containing the previous value.
//         ///
//         /// `compare_exchange_weak` takes two [`Ordering`] arguments to describe the memory
//         /// ordering of this operation. `success` describes the required ordering for the
//         /// read-modify-write operation that takes place if the comparison with `current` succeeds.
//         /// `failure` describes the required ordering for the load operation that takes place when
//         /// the comparison fails. Using [`Acquire`] as success ordering makes the store part
//         /// of this operation [`Relaxed`], and using [`Release`] makes the successful load
//         /// [`Relaxed`]. The failure ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let val = ", stringify!($atomic_type), "::new(4);")]
//         ///
//         /// let mut old = val.load(Ordering::Relaxed);
//         /// loop {
//         ///     let new = old * 2;
//         ///     match val.compare_exchange_weak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
//         ///         Ok(_) => break,
//         ///         Err(x) => old = x,
//         ///     }
//         /// }
//         /// ```
//         ///
//         /// # Considerations
//         ///
//         /// `compare_exchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
//         /// of CAS operations. In particular, a load of the value followed by a successful
//         /// `compare_exchange` with the previous load *does not ensure* that other threads have not
//         /// changed the value in the interim. This is usually important when the *equality* check in
//         /// the `compare_exchange` is being used to check the *identity* of a value, but equality
//         /// does not necessarily imply identity. This is a particularly common case for pointers, as
//         /// a pointer holding the same address does not imply that the same object exists at that
//         /// address! In this case, `compare_exchange` can lead to the [ABA problem].
//         ///
//         /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//         /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//         #[inline]
//         #[$stable_cxchg]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn compare_exchange_weak(&self,
//         current: $int_type,
//         new: $int_type,
//         success: Ordering,
//         failure: Ordering) -> Result<$int_type, $int_type> {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe {
//             atomic_compare_exchange_weak(self.as_ptr(), current, new, success, failure)
//         }
//     }
//
//         /// Adds to the current value, returning the previous value.
//         ///
//         /// This operation wraps around on overflow.
//         ///
//         /// `fetch_add` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(0);")]
//         /// assert_eq!(foo.fetch_add(10, Ordering::SeqCst), 0);
//         /// assert_eq!(foo.load(Ordering::SeqCst), 10);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_add(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_add(self.as_ptr(), val, order) }
//     }
//
//         /// Subtracts from the current value, returning the previous value.
//         ///
//         /// This operation wraps around on overflow.
//         ///
//         /// `fetch_sub` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(20);")]
//         /// assert_eq!(foo.fetch_sub(10, Ordering::SeqCst), 20);
//         /// assert_eq!(foo.load(Ordering::SeqCst), 10);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_sub(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_sub(self.as_ptr(), val, order) }
//     }
//
//         /// Bitwise "and" with the current value.
//         ///
//         /// Performs a bitwise "and" operation on the current value and the argument `val`, and
//         /// sets the new value to the result.
//         ///
//         /// Returns the previous value.
//         ///
//         /// `fetch_and` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(0b101101);")]
//         /// assert_eq!(foo.fetch_and(0b110011, Ordering::SeqCst), 0b101101);
//         /// assert_eq!(foo.load(Ordering::SeqCst), 0b100001);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_and(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_and(self.as_ptr(), val, order) }
//     }
//
//         /// Bitwise "nand" with the current value.
//         ///
//         /// Performs a bitwise "nand" operation on the current value and the argument `val`, and
//         /// sets the new value to the result.
//         ///
//         /// Returns the previous value.
//         ///
//         /// `fetch_nand` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(0x13);")]
//         /// assert_eq!(foo.fetch_nand(0x31, Ordering::SeqCst), 0x13);
//         /// assert_eq!(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
//         /// ```
//         #[inline]
//         #[$stable_nand]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_nand(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_nand(self.as_ptr(), val, order) }
//     }
//
//         /// Bitwise "or" with the current value.
//         ///
//         /// Performs a bitwise "or" operation on the current value and the argument `val`, and
//         /// sets the new value to the result.
//         ///
//         /// Returns the previous value.
//         ///
//         /// `fetch_or` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(0b101101);")]
//         /// assert_eq!(foo.fetch_or(0b110011, Ordering::SeqCst), 0b101101);
//         /// assert_eq!(foo.load(Ordering::SeqCst), 0b111111);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_or(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_or(self.as_ptr(), val, order) }
//     }
//
//         /// Bitwise "xor" with the current value.
//         ///
//         /// Performs a bitwise "xor" operation on the current value and the argument `val`, and
//         /// sets the new value to the result.
//         ///
//         /// Returns the previous value.
//         ///
//         /// `fetch_xor` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(0b101101);")]
//         /// assert_eq!(foo.fetch_xor(0b110011, Ordering::SeqCst), 0b101101);
//         /// assert_eq!(foo.load(Ordering::SeqCst), 0b011110);
//         /// ```
//         #[inline]
//         #[$stable]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_xor(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_xor(self.as_ptr(), val, order) }
//     }
//
//         /// An alias for
//         #[doc = concat!("[`", stringify!($atomic_type), "::try_update`]")]
//         /// .
//         #[inline]
//         #[stable(feature = "no_more_cas", since = "1.45.0")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         #[deprecated(
//         since = "1.99.0",
//         note = "renamed to `try_update` for consistency",
//         suggestion = "try_update"
//     )]
//         pub fn fetch_update<F>(&self,
//         set_order: Ordering,
//         fetch_order: Ordering,
//         f: F) -> Result<$int_type, $int_type>
//         where F: FnMut($int_type) -> Option<$int_type> {
//         self.try_update(set_order, fetch_order, f)
//     }
//
//         /// Fetches the value, and applies a function to it that returns an optional
//         /// new value. Returns a `Result` of `Ok(previous_value)` if the function returned `Some(_)`, else
//         /// `Err(previous_value)`.
//         ///
//         #[doc = concat!("See also: [`update`](`", stringify!($atomic_type), "::update`).")]
//         ///
//         /// Note: This may call the function multiple times if the value has been changed from other threads in
//         /// the meantime, as long as the function returns `Some(_)`, but the function will have been applied
//         /// only once to the stored value.
//         ///
//         /// `try_update` takes two [`Ordering`] arguments to describe the memory ordering of this operation.
//         /// The first describes the required ordering for when the operation finally succeeds while the second
//         /// describes the required ordering for loads. These correspond to the success and failure orderings of
//         #[doc = concat!("[`", stringify!($atomic_type), "::compare_exchange`]")]
//         /// respectively.
//         ///
//         /// Using [`Acquire`] as success ordering makes the store part
//         /// of this operation [`Relaxed`], and using [`Release`] makes the final successful load
//         /// [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Considerations
//         ///
//         /// This method is not magic; it is not provided by the hardware, and does not act like a
//         /// critical section or mutex.
//         ///
//         /// It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
//         /// the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
//         /// if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
//         /// of the atomic is not in and of itself sufficient to ensure any required preconditions.
//         ///
//         /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//         /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```rust")]
//         #[cfg_attr(not($cfg_cas), doc = "```rust,compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let x = ", stringify!($atomic_type), "::new(7);")]
//         /// assert_eq!(x.try_update(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
//         /// assert_eq!(x.try_update(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
//         /// assert_eq!(x.try_update(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
//         /// assert_eq!(x.load(Ordering::SeqCst), 9);
//         /// ```
//         #[inline]
//         #[stable(feature = "atomic_try_update", since = "1.95.0")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub fn try_update(
//             &self,
//         set_order: Ordering,
//         fetch_order: Ordering,
//         mut f: impl FnMut($int_type) -> Option<$int_type>,
//         ) -> Result<$int_type, $int_type> {
//         let mut prev = self.load(fetch_order);
//         while let Some(next) = f(prev) {
//             match self.compare_exchange_weak(prev, next, set_order, fetch_order) {
//             x @ Ok(_) => return x,
//             Err(next_prev) => prev = next_prev
//         }
//         }
//         Err(prev)
//     }
//
//         /// Fetches the value, applies a function to it that it return a new value.
//         /// The new value is stored and the old value is returned.
//         ///
//         #[doc = concat!("See also: [`try_update`](`", stringify!($atomic_type), "::try_update`).")]
//         ///
//         /// Note: This may call the function multiple times if the value has been changed from other threads in
//         /// the meantime, but the function will have been applied only once to the stored value.
//         ///
//         /// `update` takes two [`Ordering`] arguments to describe the memory ordering of this operation.
//         /// The first describes the required ordering for when the operation finally succeeds while the second
//         /// describes the required ordering for loads. These correspond to the success and failure orderings of
//         #[doc = concat!("[`", stringify!($atomic_type), "::compare_exchange`]")]
//         /// respectively.
//         ///
//         /// Using [`Acquire`] as success ordering makes the store part
//         /// of this operation [`Relaxed`], and using [`Release`] makes the final successful load
//         /// [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Considerations
//         ///
//         /// [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//         /// This method is not magic; it is not provided by the hardware, and does not act like a
//         /// critical section or mutex.
//         ///
//         /// It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
//         /// the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
//         /// if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
//         /// of the atomic is not in and of itself sufficient to ensure any required preconditions.
//         ///
//         /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//         /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```rust")]
//         #[cfg_attr(not($cfg_cas), doc = "```rust,compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let x = ", stringify!($atomic_type), "::new(7);")]
//         /// assert_eq!(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
//         /// assert_eq!(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
//         /// assert_eq!(x.load(Ordering::SeqCst), 9);
//         /// ```
//         #[inline]
//         #[stable(feature = "atomic_try_update", since = "1.95.0")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub fn update(
//             &self,
//         set_order: Ordering,
//         fetch_order: Ordering,
//         mut f: impl FnMut($int_type) -> $int_type,
//         ) -> $int_type {
//         let mut prev = self.load(fetch_order);
//         loop {
//             match self.compare_exchange_weak(prev, f(prev), set_order, fetch_order) {
//             Ok(x) => break x,
//             Err(next_prev) => prev = next_prev,
//         }
//         }
//     }
//
//         /// Maximum with the current value.
//         ///
//         /// Finds the maximum of the current value and the argument `val`, and
//         /// sets the new value to the result.
//         ///
//         /// Returns the previous value.
//         ///
//         /// `fetch_max` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(23);")]
//         /// assert_eq!(foo.fetch_max(42, Ordering::SeqCst), 23);
//         /// assert_eq!(foo.load(Ordering::SeqCst), 42);
//         /// ```
//         ///
//         /// If you want to obtain the maximum value in one step, you can use the following:
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(23);")]
//         /// let bar = 42;
//         /// let max_foo = foo.fetch_max(bar, Ordering::SeqCst).max(bar);
//         /// assert!(max_foo == 42);
//         /// ```
//         #[inline]
//         #[stable(feature = "atomic_min_max", since = "1.45.0")]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_max(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { $max_fn(self.as_ptr(), val, order) }
//     }
//
//         /// Minimum with the current value.
//         ///
//         /// Finds the minimum of the current value and the argument `val`, and
//         /// sets the new value to the result.
//         ///
//         /// Returns the previous value.
//         ///
//         /// `fetch_min` takes an [`Ordering`] argument which describes the memory ordering
//         /// of this operation. All ordering modes are possible. Note that using
//         /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//         /// using [`Release`] makes the load part [`Relaxed`].
//         ///
//         /// **Note**: This method is only available on platforms that support atomic operations on
//         #[doc = concat!("[`", $s_int_type, "`].")]
//         ///
//         /// # Examples
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(23);")]
//         /// assert_eq!(foo.fetch_min(42, Ordering::Relaxed), 23);
//         /// assert_eq!(foo.load(Ordering::Relaxed), 23);
//         /// assert_eq!(foo.fetch_min(22, Ordering::Relaxed), 23);
//         /// assert_eq!(foo.load(Ordering::Relaxed), 22);
//         /// ```
//         ///
//         /// If you want to obtain the minimum value in one step, you can use the following:
//         ///
//         #[cfg_attr($cfg_cas, doc = "```")]
//         #[cfg_attr(not($cfg_cas), doc = "```compile_fail")]
//         #[doc = concat!($extra_feature, "use std::sync::atomic::{", stringify!($atomic_type), ", Ordering};")]
//         ///
//         #[doc = concat!("let foo = ", stringify!($atomic_type), "::new(23);")]
//         /// let bar = 12;
//         /// let min_foo = foo.fetch_min(bar, Ordering::SeqCst).min(bar);
//         /// assert_eq!(min_foo, 12);
//         /// ```
//         #[inline]
//         #[stable(feature = "atomic_min_max", since = "1.45.0")]
//         #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//         #[cfg(any($cfg_cas, doc))]
//         #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//         #[rustc_should_not_be_called_on_const_items]
//         pub const fn fetch_min(&self, val: $int_type, order: Ordering) -> $int_type {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { $min_fn(self.as_ptr(), val, order) }
//     }
//
//         /// Returns a mutable pointer to the underlying integer.
//         ///
//         /// Doing non-atomic reads and writes on the resulting integer can be a data race.
//         /// This method is mostly useful for FFI, where the function signature may use
//         #[doc = concat!("`*mut ", stringify!($int_type), "` instead of `&", stringify!($atomic_type), "`.")]
//         ///
//         /// Returning an `*mut` pointer from a shared reference to this atomic is safe because the
//         /// atomic types work with interior mutability. All modifications of an atomic change the value
//         /// through a shared reference, and can do so safely as long as they use atomic operations. Any
//         /// use of the returned raw pointer requires an `unsafe` block and still has to uphold the
//         /// requirements of the [memory model].
//         ///
//         /// # Examples
//         ///
//         /// ```ignore (extern-declaration)
//         /// # fn main() {
//         #[doc = concat!($extra_feature, "use std::sync::atomic::", stringify!($atomic_type), ";")]
//         ///
//         /// extern "C" {
//         #[doc = concat!("    fn my_atomic_op(arg: *mut ", stringify!($int_type), ");")]
//         /// }
//         ///
//         #[doc = concat!("let atomic = ", stringify!($atomic_type), "::new(1);")]
//         ///
//         /// // SAFETY: Safe as long as `my_atomic_op` is atomic.
//         /// unsafe {
//         ///     my_atomic_op(atomic.as_ptr());
//         /// }
//         /// # }
//         /// ```
//         ///
//         /// [memory model]: self#memory-model-for-atomic-accesses
//         #[inline]
//         #[stable(feature = "atomic_as_ptr", since = "1.70.0")]
//         #[rustc_const_stable(feature = "atomic_as_ptr", since = "1.70.0")]
//         #[rustc_never_returns_null_ptr]
//         pub const fn as_ptr(&self) -> *mut $int_type {
//         self.v.get().cast()
//     }
//     }
// }
// }
//
// #[cfg(target_has_atomic_load_store = "8")]
// atomic_int! {
//     target_has_atomic_load_store = "8",
//     target_has_atomic = "8",
//     target_has_atomic_primitive_alignment = "8",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "i8",
//     "",
//     atomic_min, atomic_max,
//     1,
//     i8 AtomicI8
// }
// #[cfg(target_has_atomic_load_store = "8")]
// atomic_int! {
//     target_has_atomic_load_store = "8",
//     target_has_atomic = "8",
//     target_has_atomic_primitive_alignment = "8",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "u8",
//     "",
//     atomic_umin, atomic_umax,
//     1,
//     u8 AtomicU8
// }
// #[cfg(target_has_atomic_load_store = "16")]
// atomic_int! {
//     target_has_atomic_load_store = "16",
//     target_has_atomic = "16",
//     target_has_atomic_primitive_alignment = "16",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "i16",
//     "",
//     atomic_min, atomic_max,
//     2,
//     i16 AtomicI16
// }
// #[cfg(target_has_atomic_load_store = "16")]
// atomic_int! {
//     target_has_atomic_load_store = "16",
//     target_has_atomic = "16",
//     target_has_atomic_primitive_alignment = "16",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "u16",
//     "",
//     atomic_umin, atomic_umax,
//     2,
//     u16 AtomicU16
// }
// #[cfg(target_has_atomic_load_store = "32")]
// atomic_int! {
//     target_has_atomic_load_store = "32",
//     target_has_atomic = "32",
//     target_has_atomic_primitive_alignment = "32",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "i32",
//     "",
//     atomic_min, atomic_max,
//     4,
//     i32 AtomicI32
// }
// #[cfg(target_has_atomic_load_store = "32")]
// atomic_int! {
//     target_has_atomic_load_store = "32",
//     target_has_atomic = "32",
//     target_has_atomic_primitive_alignment = "32",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "u32",
//     "",
//     atomic_umin, atomic_umax,
//     4,
//     u32 AtomicU32
// }
// #[cfg(target_has_atomic_load_store = "64")]
// atomic_int! {
//     target_has_atomic_load_store = "64",
//     target_has_atomic = "64",
//     target_has_atomic_primitive_alignment = "64",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "i64",
//     "",
//     atomic_min, atomic_max,
//     8,
//     i64 AtomicI64
// }
// #[cfg(target_has_atomic_load_store = "64")]
// atomic_int! {
//     target_has_atomic_load_store = "64",
//     target_has_atomic = "64",
//     target_has_atomic_primitive_alignment = "64",
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     stable(feature = "integer_atomics_stable", since = "1.34.0"),
//     rustc_const_stable(feature = "const_integer_atomics", since = "1.34.0"),
//     rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//     "u64",
//     "",
//     atomic_umin, atomic_umax,
//     8,
//     u64 AtomicU64
// }
// #[cfg(any(target_has_atomic_load_store = "128", doc))]
// atomic_int! {
//     target_has_atomic_load_store = "128",
//     target_has_atomic = "128",
//     target_has_atomic_primitive_alignment = "128",
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     rustc_const_unstable(feature = "integer_atomics", issue = "99069"),
//     rustc_const_unstable(feature = "integer_atomics", issue = "99069"),
//     "i128",
//     "#![feature(integer_atomics)]\n\n",
//     atomic_min, atomic_max,
//     16,
//     i128 AtomicI128
// }
// #[cfg(any(target_has_atomic_load_store = "128", doc))]
// atomic_int! {
//     target_has_atomic_load_store = "128",
//     target_has_atomic = "128",
//     target_has_atomic_primitive_alignment = "128",
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     unstable(feature = "integer_atomics", issue = "99069"),
//     rustc_const_unstable(feature = "integer_atomics", issue = "99069"),
//     rustc_const_unstable(feature = "integer_atomics", issue = "99069"),
//     "u128",
//     "#![feature(integer_atomics)]\n\n",
//     atomic_umin, atomic_umax,
//     16,
//     u128 AtomicU128
// }
//
// #[cfg(target_has_atomic_load_store = "ptr")]
// macro_rules! atomic_int_ptr_sized {
//     ( $($target_pointer_width:literal $align:literal)* ) => { $(
//         #[cfg(target_pointer_width = $target_pointer_width)]
//         atomic_int! {
//             target_has_atomic_load_store = "ptr",
//             target_has_atomic = "ptr",
//             target_has_atomic_primitive_alignment = "ptr",
//             stable(feature = "rust1", since = "1.0.0"),
//             stable(feature = "extended_compare_and_swap", since = "1.10.0"),
//             stable(feature = "atomic_debug", since = "1.3.0"),
//             stable(feature = "atomic_access", since = "1.15.0"),
//             stable(feature = "atomic_from", since = "1.23.0"),
//             stable(feature = "atomic_nand", since = "1.27.0"),
//             rustc_const_stable(feature = "const_ptr_sized_atomics", since = "1.24.0"),
//             rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//             "isize",
//             "",
//             atomic_min, atomic_max,
//             $align,
//             isize AtomicIsize
//         }
//         #[cfg(target_pointer_width = $target_pointer_width)]
//         atomic_int! {
//             target_has_atomic_load_store = "ptr",
//             target_has_atomic = "ptr",
//             target_has_atomic_primitive_alignment = "ptr",
//             stable(feature = "rust1", since = "1.0.0"),
//             stable(feature = "extended_compare_and_swap", since = "1.10.0"),
//             stable(feature = "atomic_debug", since = "1.3.0"),
//             stable(feature = "atomic_access", since = "1.15.0"),
//             stable(feature = "atomic_from", since = "1.23.0"),
//             stable(feature = "atomic_nand", since = "1.27.0"),
//             rustc_const_stable(feature = "const_ptr_sized_atomics", since = "1.24.0"),
//             rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0"),
//             "usize",
//             "",
//             atomic_umin, atomic_umax,
//             $align,
//             usize AtomicUsize
//         }
//
//         /// An [`AtomicIsize`] initialized to `0`.
//         #[cfg(target_pointer_width = $target_pointer_width)]
//         #[stable(feature = "rust1", since = "1.0.0")]
//         #[deprecated(
//             since = "1.34.0",
//             note = "the `new` function is now preferred",
//             suggestion = "AtomicIsize::new(0)",
//         )]
//         pub const ATOMIC_ISIZE_INIT: AtomicIsize = AtomicIsize::new(0);
//
//         /// An [`AtomicUsize`] initialized to `0`.
//         #[cfg(target_pointer_width = $target_pointer_width)]
//         #[stable(feature = "rust1", since = "1.0.0")]
//         #[deprecated(
//             since = "1.34.0",
//             note = "the `new` function is now preferred",
//             suggestion = "AtomicUsize::new(0)",
//         )]
//         pub const ATOMIC_USIZE_INIT: AtomicUsize = AtomicUsize::new(0);
//         )* };
// }
//
// #[cfg(target_has_atomic_load_store = "ptr")]
// atomic_int_ptr_sized! {
//     "16" 2
//     "32" 4
//     "64" 8
// }
//
