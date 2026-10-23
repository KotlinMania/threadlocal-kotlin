// staged from library/core/src/sync/atomic.rs (upstream Rust, unmodified)
// slice: original paste lines 403-416
// // Some architectures don't have byte-sized atomics, which results in LLVM
// // emulating them using a LL/SC loop. However for AtomicBool we can take
// // advantage of the fact that it only ever contains 0 or 1 and use atomic OR/AND
// // instead, which LLVM can emulate using a larger atomic OR/AND operation.
// //
// // This list should only contain architectures which have word-sized atomic-or/
// // atomic-and instructions but don't natively support byte-sized atomics.
// #[cfg(target_has_atomic = "8")]
// const EMULATE_ATOMIC_BOOL: bool = cfg!(any(
// target_arch = "riscv32",
// target_arch = "riscv64",
// target_arch = "loongarch32",
// target_arch = "loongarch64"
// ));
//
// slice: original paste lines 418-436
// /// A boolean type which can be safely shared between threads.
// ///
// /// This type has the same size, alignment, and bit validity as a [`bool`].
// ///
// /// **Note**: This type is only available on platforms that support atomic
// /// loads and stores of `u8`.
// #[cfg(target_has_atomic_load_store = "8")]
// #[stable(feature = "rust1", since = "1.0.0")]
// pub type AtomicBool = Atomic<bool>;
//
// #[cfg(target_has_atomic_load_store = "8")]
// #[stable(feature = "rust1", since = "1.0.0")]
// impl Default for AtomicBool {
//     /// Creates an `AtomicBool` initialized to `false`.
//     #[inline]
//     fn default() -> Self {
//         Self::new(false)
//     }
// }
//
// slice: original paste lines 538-546
// /// An [`AtomicBool`] initialized to `false`.
// #[cfg(target_has_atomic_load_store = "8")]
// #[stable(feature = "rust1", since = "1.0.0")]
// #[deprecated(
// since = "1.34.0",
// note = "the `new` function is now preferred",
// suggestion = "AtomicBool::new(false)"
// )]
// pub const ATOMIC_BOOL_INIT: AtomicBool = AtomicBool::new(false);
//
// slice: original paste lines 548-1506
// #[cfg(target_has_atomic_load_store = "8")]
// impl AtomicBool {
//     /// Creates a new `AtomicBool`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::AtomicBool;
//     ///
//     /// let atomic_true = AtomicBool::new(true);
//     /// let atomic_false = AtomicBool::new(false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_stable(feature = "const_atomic_new", since = "1.24.0")]
//     #[must_use]
//     pub const fn new(v: bool) -> AtomicBool {
//         // SAFETY:
//         // `Atomic<T>` is essentially a transparent wrapper around `T`.
//         unsafe { transmute(v) }
//     }
//
//     /// Creates a new `AtomicBool` from a pointer.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{self, AtomicBool};
//     ///
//     /// // Get a pointer to an allocated value
//     /// let ptr: *mut bool = Box::into_raw(Box::new(false));
//     ///
//     /// assert!(ptr.cast::<AtomicBool>().is_aligned());
//     ///
//     /// {
//     ///     // Create an atomic view of the allocated value
//     ///     let atomic = unsafe { AtomicBool::from_ptr(ptr) };
//     ///
//     ///     // Use `atomic` for atomic operations, possibly share it with other threads
//     ///     atomic.store(true, atomic::Ordering::Relaxed);
//     /// }
//     ///
//     /// // It's ok to non-atomically access the value behind `ptr`,
//     /// // since the reference to the atomic ended its lifetime in the block above
//     /// assert_eq!(unsafe { *ptr }, true);
//     ///
//     /// // Deallocate the value
//     /// unsafe { drop(Box::from_raw(ptr)) }
//     /// ```
//     ///
//     /// # Safety
//     ///
//     /// * `ptr` must be aligned to `align_of::<AtomicBool>()` (note that this is always true, since
//     ///   `align_of::<AtomicBool>() == 1`).
//     /// * `ptr` must be [valid] for both reads and writes for the whole lifetime `'a`.
//     /// * You must adhere to the [Memory model for atomic accesses]. In particular, it is not
//     ///   allowed to mix conflicting atomic and non-atomic accesses, or atomic accesses of different
//     ///   sizes, without synchronization.
//     ///
//     /// [valid]: crate::ptr#safety
//     /// [Memory model for atomic accesses]: self#memory-model-for-atomic-accesses
//     #[inline]
//     #[stable(feature = "atomic_from_ptr", since = "1.75.0")]
//     #[rustc_const_stable(feature = "const_atomic_from_ptr", since = "1.84.0")]
//     pub const unsafe fn from_ptr<'a>(ptr: *mut bool) -> &'a AtomicBool {
//         // SAFETY: guaranteed by the caller
//         unsafe { &*ptr.cast() }
//     }
//
//     /// Returns a mutable reference to the underlying [`bool`].
//     ///
//     /// This is safe because the mutable reference guarantees that no other threads are
//     /// concurrently accessing the atomic data.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let mut some_bool = AtomicBool::new(true);
//     /// assert_eq!(*some_bool.get_mut(), true);
//     /// *some_bool.get_mut() = false;
//     /// assert_eq!(some_bool.load(Ordering::SeqCst), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "atomic_access", since = "1.15.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     pub const fn get_mut(&mut self) -> &mut bool {
//         // SAFETY: the mutable reference guarantees unique ownership.
//         unsafe { &mut *self.as_ptr() }
//     }
//
//     /// Gets atomic access to a `&mut bool`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let mut some_bool = true;
//     /// let a = AtomicBool::from_mut(&mut some_bool);
//     /// a.store(false, Ordering::Relaxed);
//     /// assert_eq!(some_bool, false);
//     /// ```
//     #[inline]
//     #[cfg(target_has_atomic_primitive_alignment = "8")]
//     #[stable(feature = "atomic_from_mut", since = "1.98.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     pub const fn from_mut(v: &mut bool) -> &mut Self {
//         // SAFETY: the mutable reference guarantees unique ownership, and
//         // alignment of both `bool` and `Self` is 1.
//         unsafe { &mut *(v as *mut bool as *mut Self) }
//     }
//
//     /// Gets non-atomic access to a `&mut [AtomicBool]` slice.
//     ///
//     /// This is safe because the mutable reference guarantees that no other threads are
//     /// concurrently accessing the atomic data.
//     ///
//     /// # Examples
//     ///
//     /// ```ignore-wasm
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let mut some_bools = [const { AtomicBool::new(false) }; 10];
//     ///
//     /// let view: &mut [bool] = AtomicBool::get_mut_slice(&mut some_bools);
//     /// assert_eq!(view, [false; 10]);
//     /// view[..5].copy_from_slice(&[true; 5]);
//     ///
//     /// std::thread::scope(|s| {
//     ///     for t in &some_bools[..5] {
//     ///         s.spawn(move || assert_eq!(t.load(Ordering::Relaxed), true));
//     ///     }
//     ///
//     ///     for f in &some_bools[5..] {
//     ///         s.spawn(move || assert_eq!(f.load(Ordering::Relaxed), false));
//     ///     }
//     /// });
//     /// ```
//     #[inline]
//     #[stable(feature = "atomic_from_mut", since = "1.98.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     pub const fn get_mut_slice(this: &mut [Self]) -> &mut [bool] {
//         // SAFETY: the mutable reference guarantees unique ownership.
//         unsafe { &mut *(this as *mut [Self] as *mut [bool]) }
//     }
//
//     /// Gets atomic access to a `&mut [bool]` slice.
//     ///
//     /// # Examples
//     ///
//     /// ```rust,ignore-wasm
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let mut some_bools = [false; 10];
//     /// let a = &*AtomicBool::from_mut_slice(&mut some_bools);
//     /// std::thread::scope(|s| {
//     ///     for i in 0..a.len() {
//     ///         s.spawn(move || a[i].store(true, Ordering::Relaxed));
//     ///     }
//     /// });
//     /// assert_eq!(some_bools, [true; 10]);
//     /// ```
//     #[inline]
//     #[cfg(target_has_atomic_primitive_alignment = "8")]
//     #[stable(feature = "atomic_from_mut", since = "1.98.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     pub const fn from_mut_slice(v: &mut [bool]) -> &mut [Self] {
//         // SAFETY: the mutable reference guarantees unique ownership, and
//         // alignment of both `bool` and `Self` is 1.
//         unsafe { &mut *(v as *mut [bool] as *mut [Self]) }
//     }
//
//     /// Consumes the atomic and returns the contained value.
//     ///
//     /// This is safe because passing `self` by value guarantees that no other threads are
//     /// concurrently accessing the atomic data.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::AtomicBool;
//     ///
//     /// let some_bool = AtomicBool::new(true);
//     /// assert_eq!(some_bool.into_inner(), true);
//     /// ```
//     #[inline]
//     #[stable(feature = "atomic_access", since = "1.15.0")]
//     #[rustc_const_stable(feature = "const_atomic_into_inner", since = "1.79.0")]
//     pub const fn into_inner(self) -> bool {
//         // SAFETY:
//         // * `Atomic<T>` is essentially a transparent wrapper around `T`.
//         // * all operations on `Atomic<bool>` ensure that `T::Storage` remains
//         //   a valid `bool`.
//         unsafe { transmute(self) }
//     }
//
//     /// Loads a value from the bool.
//     ///
//     /// `load` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. Possible values are [`SeqCst`], [`Acquire`] and [`Relaxed`].
//     ///
//     /// # Panics
//     ///
//     /// Panics if `order` is [`Release`] or [`AcqRel`].
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let some_bool = AtomicBool::new(true);
//     ///
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), true);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     pub const fn load(&self, order: Ordering) -> bool {
//         // SAFETY: any data races are prevented by atomic intrinsics and the raw
//         // pointer passed in is valid because we got it from a reference.
//         unsafe { atomic_load(self.v.get().cast::<u8>(), order) != 0 }
//     }
//
//     /// Stores a value into the bool.
//     ///
//     /// `store` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. Possible values are [`SeqCst`], [`Release`] and [`Relaxed`].
//     ///
//     /// # Panics
//     ///
//     /// Panics if `order` is [`Acquire`] or [`AcqRel`].
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let some_bool = AtomicBool::new(true);
//     ///
//     /// some_bool.store(false, Ordering::Relaxed);
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn store(&self, val: bool, order: Ordering) {
//         // SAFETY: any data races are prevented by atomic intrinsics and the raw
//         // pointer passed in is valid because we got it from a reference.
//         unsafe {
//             atomic_store(self.v.get().cast::<u8>(), val as u8, order);
//         }
//     }
//
//     /// Stores a value into the bool, returning the previous value.
//     ///
//     /// `swap` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. All ordering modes are possible. Note that using
//     /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//     /// using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let some_bool = AtomicBool::new(true);
//     ///
//     /// assert_eq!(some_bool.swap(false, Ordering::Relaxed), true);
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn swap(&self, val: bool, order: Ordering) -> bool {
//         if EMULATE_ATOMIC_BOOL {
//             if val { self.fetch_or(true, order) } else { self.fetch_and(false, order) }
//         } else {
//             // SAFETY: data races are prevented by atomic intrinsics.
//             unsafe { atomic_swap(self.v.get().cast::<u8>(), val as u8, order) != 0 }
//         }
//     }
//
//     /// Stores a value into the [`bool`] if the current value is the same as the `current` value.
//     ///
//     /// The return value is always the previous value. If it is equal to `current`, then the value
//     /// was updated.
//     ///
//     /// `compare_and_swap` also takes an [`Ordering`] argument which describes the memory
//     /// ordering of this operation. Notice that even when using [`AcqRel`], the operation
//     /// might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
//     /// Using [`Acquire`] makes the store part of this operation [`Relaxed`] if it
//     /// happens, and using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Migrating to `compare_exchange` and `compare_exchange_weak`
//     ///
//     /// `compare_and_swap` is equivalent to `compare_exchange` with the following mapping for
//     /// memory orderings:
//     ///
//     /// Original | Success | Failure
//     /// -------- | ------- | -------
//     /// Relaxed  | Relaxed | Relaxed
//     /// Acquire  | Acquire | Acquire
//     /// Release  | Release | Relaxed
//     /// AcqRel   | AcqRel  | Acquire
//     /// SeqCst   | SeqCst  | SeqCst
//     ///
//     /// `compare_and_swap` and `compare_exchange` also differ in their return type. You can use
//     /// `compare_exchange(...).unwrap_or_else(|x| x)` to recover the behavior of `compare_and_swap`,
//     /// but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
//     /// rather than to infer success vs failure based on the value that was read.
//     ///
//     /// During migration, consider whether it makes sense to use `compare_exchange_weak` instead.
//     /// `compare_exchange_weak` is allowed to fail spuriously even when the comparison succeeds,
//     /// which allows the compiler to generate better assembly code when the compare and swap
//     /// is used in a loop.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let some_bool = AtomicBool::new(true);
//     ///
//     /// assert_eq!(some_bool.compare_and_swap(true, false, Ordering::Relaxed), true);
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), false);
//     ///
//     /// assert_eq!(some_bool.compare_and_swap(true, true, Ordering::Relaxed), false);
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[deprecated(
//         since = "1.50.0",
//         note = "Use `compare_exchange` or `compare_exchange_weak` instead"
//     )]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn compare_and_swap(&self, current: bool, new: bool, order: Ordering) -> bool {
//         match self.compare_exchange(current, new, order, strongest_failure_ordering(order)) {
//         Ok(x) => x,
//         Err(x) => x,
//     }
//     }
//
//     /// Stores a value into the [`bool`] if the current value is the same as the `current` value.
//     ///
//     /// The return value is a result indicating whether the new value was written and containing
//     /// the previous value. On success this value is guaranteed to be equal to `current`.
//     ///
//     /// `compare_exchange` takes two [`Ordering`] arguments to describe the memory
//     /// ordering of this operation. `success` describes the required ordering for the
//     /// read-modify-write operation that takes place if the comparison with `current` succeeds.
//     /// `failure` describes the required ordering for the load operation that takes place when
//     /// the comparison fails. Using [`Acquire`] as success ordering makes the store part
//     /// of this operation [`Relaxed`], and using [`Release`] makes the successful load
//     /// [`Relaxed`]. The failure ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let some_bool = AtomicBool::new(true);
//     ///
//     /// assert_eq!(some_bool.compare_exchange(true,
//     ///                                       false,
//     ///                                       Ordering::Acquire,
//     ///                                       Ordering::Relaxed),
//     ///            Ok(true));
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), false);
//     ///
//     /// assert_eq!(some_bool.compare_exchange(true, true,
//     ///                                       Ordering::SeqCst,
//     ///                                       Ordering::Acquire),
//     ///            Err(false));
//     /// assert_eq!(some_bool.load(Ordering::Relaxed), false);
//     /// ```
//     ///
//     /// # Considerations
//     ///
//     /// `compare_exchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
//     /// of CAS operations. In particular, a load of the value followed by a successful
//     /// `compare_exchange` with the previous load *does not ensure* that other threads have not
//     /// changed the value in the interim. This is usually important when the *equality* check in
//     /// the `compare_exchange` is being used to check the *identity* of a value, but equality
//     /// does not necessarily imply identity. In this case, `compare_exchange` can lead to the
//     /// [ABA problem].
//     ///
//     /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//     /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//     #[inline]
//     #[stable(feature = "extended_compare_and_swap", since = "1.10.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[doc(alias = "compare_and_swap")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn compare_exchange(
//     &self,
//     current: bool,
//     new: bool,
//     success: Ordering,
//     failure: Ordering,
//     ) -> Result<bool, bool> {
//         if EMULATE_ATOMIC_BOOL {
//             // Pick the strongest ordering from success and failure.
//             let order = match (success, failure) {
//             (SeqCst, _) => SeqCst,
//             (_, SeqCst) => SeqCst,
//             (AcqRel, _) => AcqRel,
//             (_, AcqRel) => {
//             panic!("there is no such thing as an acquire-release failure ordering")
//         }
//             (Release, Acquire) => AcqRel,
//             (Acquire, _) => Acquire,
//             (_, Acquire) => Acquire,
//             (Release, Relaxed) => Release,
//             (_, Release) => panic!("there is no such thing as a release failure ordering"),
//             (Relaxed, Relaxed) => Relaxed,
//         };
//             let old = if current == new {
//             // This is a no-op, but we still need to perform the operation
//             // for memory ordering reasons.
//             self.fetch_or(false, order)
//         } else {
//             // This sets the value to the new one and returns the old one.
//             self.swap(new, order)
//         };
//             if old == current { Ok(old) } else { Err(old) }
//         } else {
//             // SAFETY: data races are prevented by atomic intrinsics.
//             match unsafe {
//                 atomic_compare_exchange(
//                     self.v.get().cast::<u8>(),
//                     current as u8,
//                     new as u8,
//                     success,
//                     failure,
//                 )
//             } {
//                 Ok(x) => Ok(x != 0),
//                 Err(x) => Err(x != 0),
//             }
//         }
//     }
//
//     /// Stores a value into the [`bool`] if the current value is the same as the `current` value.
//     ///
//     /// Unlike [`AtomicBool::compare_exchange`], this function is allowed to spuriously fail even when the
//     /// comparison succeeds, which can result in more efficient code on some platforms. The
//     /// return value is a result indicating whether the new value was written and containing the
//     /// previous value.
//     ///
//     /// `compare_exchange_weak` takes two [`Ordering`] arguments to describe the memory
//     /// ordering of this operation. `success` describes the required ordering for the
//     /// read-modify-write operation that takes place if the comparison with `current` succeeds.
//     /// `failure` describes the required ordering for the load operation that takes place when
//     /// the comparison fails. Using [`Acquire`] as success ordering makes the store part
//     /// of this operation [`Relaxed`], and using [`Release`] makes the successful load
//     /// [`Relaxed`]. The failure ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let val = AtomicBool::new(false);
//     ///
//     /// let new = true;
//     /// let mut old = val.load(Ordering::Relaxed);
//     /// loop {
//     ///     match val.compare_exchange_weak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
//     ///         Ok(_) => break,
//     ///         Err(x) => old = x,
//     ///     }
//     /// }
//     /// ```
//     ///
//     /// # Considerations
//     ///
//     /// `compare_exchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
//     /// of CAS operations. In particular, a load of the value followed by a successful
//     /// `compare_exchange` with the previous load *does not ensure* that other threads have not
//     /// changed the value in the interim. This is usually important when the *equality* check in
//     /// the `compare_exchange` is being used to check the *identity* of a value, but equality
//     /// does not necessarily imply identity. In this case, `compare_exchange` can lead to the
//     /// [ABA problem].
//     ///
//     /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//     /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//     #[inline]
//     #[stable(feature = "extended_compare_and_swap", since = "1.10.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[doc(alias = "compare_and_swap")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn compare_exchange_weak(
//     &self,
//     current: bool,
//     new: bool,
//     success: Ordering,
//     failure: Ordering,
//     ) -> Result<bool, bool> {
//         if EMULATE_ATOMIC_BOOL {
//             return self.compare_exchange(current, new, success, failure);
//         }
//
//         // SAFETY: data races are prevented by atomic intrinsics.
//         match unsafe {
//             atomic_compare_exchange_weak(
//                 self.v.get().cast::<u8>(),
//                 current as u8,
//                 new as u8,
//                 success,
//                 failure,
//             )
//         } {
//             Ok(x) => Ok(x != 0),
//             Err(x) => Err(x != 0),
//         }
//     }
//
//     /// Logical "and" with a boolean value.
//     ///
//     /// Performs a logical "and" operation on the current value and the argument `val`, and sets
//     /// the new value to the result.
//     ///
//     /// Returns the previous value.
//     ///
//     /// `fetch_and` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. All ordering modes are possible. Note that using
//     /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//     /// using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_and(false, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_and(true, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     ///
//     /// let foo = AtomicBool::new(false);
//     /// assert_eq!(foo.fetch_and(false, Ordering::SeqCst), false);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn fetch_and(&self, val: bool, order: Ordering) -> bool {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_and(self.v.get().cast::<u8>(), val as u8, order) != 0 }
//     }
//
//     /// Logical "nand" with a boolean value.
//     ///
//     /// Performs a logical "nand" operation on the current value and the argument `val`, and sets
//     /// the new value to the result.
//     ///
//     /// Returns the previous value.
//     ///
//     /// `fetch_nand` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. All ordering modes are possible. Note that using
//     /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//     /// using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_nand(false, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_nand(true, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst) as usize, 0);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     ///
//     /// let foo = AtomicBool::new(false);
//     /// assert_eq!(foo.fetch_nand(false, Ordering::SeqCst), false);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn fetch_nand(&self, val: bool, order: Ordering) -> bool {
//         // We can't use atomic_nand here because it can result in a bool with
//         // an invalid value. This happens because the atomic operation is done
//         // with an 8-bit integer internally, which would set the upper 7 bits.
//         // So we just use fetch_xor or swap instead.
//         if val {
//             // !(x & true) == !x
//             // We must invert the bool.
//             self.fetch_xor(true, order)
//         } else {
//             // !(x & false) == true
//             // We must set the bool to true.
//             self.swap(true, order)
//         }
//     }
//
//     /// Logical "or" with a boolean value.
//     ///
//     /// Performs a logical "or" operation on the current value and the argument `val`, and sets the
//     /// new value to the result.
//     ///
//     /// Returns the previous value.
//     ///
//     /// `fetch_or` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. All ordering modes are possible. Note that using
//     /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//     /// using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_or(false, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     ///
//     /// let foo = AtomicBool::new(false);
//     /// assert_eq!(foo.fetch_or(true, Ordering::SeqCst), false);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     ///
//     /// let foo = AtomicBool::new(false);
//     /// assert_eq!(foo.fetch_or(false, Ordering::SeqCst), false);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn fetch_or(&self, val: bool, order: Ordering) -> bool {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_or(self.v.get().cast::<u8>(), val as u8, order) != 0 }
//     }
//
//     /// Logical "xor" with a boolean value.
//     ///
//     /// Performs a logical "xor" operation on the current value and the argument `val`, and sets
//     /// the new value to the result.
//     ///
//     /// Returns the previous value.
//     ///
//     /// `fetch_xor` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. All ordering modes are possible. Note that using
//     /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//     /// using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_xor(false, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_xor(true, Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     ///
//     /// let foo = AtomicBool::new(false);
//     /// assert_eq!(foo.fetch_xor(false, Ordering::SeqCst), false);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "rust1", since = "1.0.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn fetch_xor(&self, val: bool, order: Ordering) -> bool {
//         // SAFETY: data races are prevented by atomic intrinsics.
//         unsafe { atomic_xor(self.v.get().cast::<u8>(), val as u8, order) != 0 }
//     }
//
//     /// Logical "not" with a boolean value.
//     ///
//     /// Performs a logical "not" operation on the current value, and sets
//     /// the new value to the result.
//     ///
//     /// Returns the previous value.
//     ///
//     /// `fetch_not` takes an [`Ordering`] argument which describes the memory ordering
//     /// of this operation. All ordering modes are possible. Note that using
//     /// [`Acquire`] makes the store part of this operation [`Relaxed`], and
//     /// using [`Release`] makes the load part [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let foo = AtomicBool::new(true);
//     /// assert_eq!(foo.fetch_not(Ordering::SeqCst), true);
//     /// assert_eq!(foo.load(Ordering::SeqCst), false);
//     ///
//     /// let foo = AtomicBool::new(false);
//     /// assert_eq!(foo.fetch_not(Ordering::SeqCst), false);
//     /// assert_eq!(foo.load(Ordering::SeqCst), true);
//     /// ```
//     #[inline]
//     #[stable(feature = "atomic_bool_fetch_not", since = "1.81.0")]
//     #[rustc_const_unstable(feature = "const_atomic", issue = "160078")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn fetch_not(&self, order: Ordering) -> bool {
//         self.fetch_xor(true, order)
//     }
//
//     /// Returns a mutable pointer to the underlying [`bool`].
//     ///
//     /// Doing non-atomic reads and writes on the resulting boolean can be a data race.
//     /// This method is mostly useful for FFI, where the function signature may use
//     /// `*mut bool` instead of `&AtomicBool`.
//     ///
//     /// Returning an `*mut` pointer from a shared reference to this atomic is safe because the
//     /// atomic types work with interior mutability. All modifications of an atomic change the value
//     /// through a shared reference, and can do so safely as long as they use atomic operations. Any
//     /// use of the returned raw pointer requires an `unsafe` block and still has to uphold the
//     /// requirements of the [memory model].
//     ///
//     /// # Examples
//     ///
//     /// ```ignore (extern-declaration)
//     /// # fn main() {
//     /// use std::sync::atomic::AtomicBool;
//     ///
//     /// extern "C" {
//     ///     fn my_atomic_op(arg: *mut bool);
//     /// }
//     ///
//     /// let mut atomic = AtomicBool::new(true);
//     /// unsafe {
//     ///     my_atomic_op(atomic.as_ptr());
//     /// }
//     /// # }
//     /// ```
//     ///
//     /// [memory model]: self#memory-model-for-atomic-accesses
//     #[inline]
//     #[stable(feature = "atomic_as_ptr", since = "1.70.0")]
//     #[rustc_const_stable(feature = "atomic_as_ptr", since = "1.70.0")]
//     #[rustc_never_returns_null_ptr]
//     #[rustc_should_not_be_called_on_const_items]
//     pub const fn as_ptr(&self) -> *mut bool {
//         self.v.get().cast()
//     }
//
//     /// An alias for [`AtomicBool::try_update`].
//     #[inline]
//     #[stable(feature = "atomic_fetch_update", since = "1.53.0")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     #[deprecated(
//         since = "1.99.0",
//         note = "renamed to `try_update` for consistency",
//         suggestion = "try_update"
//     )]
//     pub fn fetch_update<F>(
//         &self,
//     set_order: Ordering,
//     fetch_order: Ordering,
//     f: F,
//     ) -> Result<bool, bool>
//     where
//     F: FnMut(bool) -> Option<bool>,
//     {
//         self.try_update(set_order, fetch_order, f)
//     }
//
//     /// Fetches the value, and applies a function to it that returns an optional
//     /// new value. Returns a `Result` of `Ok(previous_value)` if the function
//     /// returned `Some(_)`, else `Err(previous_value)`.
//     ///
//     /// See also: [`update`](`AtomicBool::update`).
//     ///
//     /// Note: This may call the function multiple times if the value has been
//     /// changed from other threads in the meantime, as long as the function
//     /// returns `Some(_)`, but the function will have been applied only once to
//     /// the stored value.
//     ///
//     /// `try_update` takes two [`Ordering`] arguments to describe the memory
//     /// ordering of this operation. The first describes the required ordering for
//     /// when the operation finally succeeds while the second describes the
//     /// required ordering for loads. These correspond to the success and failure
//     /// orderings of [`AtomicBool::compare_exchange`] respectively.
//     ///
//     /// Using [`Acquire`] as success ordering makes the store part of this
//     /// operation [`Relaxed`], and using [`Release`] makes the final successful
//     /// load [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`],
//     /// [`Acquire`] or [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic
//     /// operations on `u8`.
//     ///
//     /// # Considerations
//     ///
//     /// This method is not magic; it is not provided by the hardware, and does not act like a
//     /// critical section or mutex.
//     ///
//     /// It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
//     /// the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem].
//     ///
//     /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//     /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//     ///
//     /// # Examples
//     ///
//     /// ```rust
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let x = AtomicBool::new(false);
//     /// assert_eq!(x.try_update(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(false));
//     /// assert_eq!(x.try_update(Ordering::SeqCst, Ordering::SeqCst, |x| Some(!x)), Ok(false));
//     /// assert_eq!(x.try_update(Ordering::SeqCst, Ordering::SeqCst, |x| Some(!x)), Ok(true));
//     /// assert_eq!(x.load(Ordering::SeqCst), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "atomic_try_update", since = "1.95.0")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub fn try_update(
//         &self,
//     set_order: Ordering,
//     fetch_order: Ordering,
//     mut f: impl FnMut(bool) -> Option<bool>,
//     ) -> Result<bool, bool> {
//         let mut prev = self.load(fetch_order);
//         while let Some(next) = f(prev) {
//             match self.compare_exchange_weak(prev, next, set_order, fetch_order) {
//             x @ Ok(_) => return x,
//             Err(next_prev) => prev = next_prev,
//         }
//         }
//         Err(prev)
//     }
//
//     /// Fetches the value, applies a function to it that it return a new value.
//     /// The new value is stored and the old value is returned.
//     ///
//     /// See also: [`try_update`](`AtomicBool::try_update`).
//     ///
//     /// Note: This may call the function multiple times if the value has been changed from other threads in
//     /// the meantime, but the function will have been applied only once to the stored value.
//     ///
//     /// `update` takes two [`Ordering`] arguments to describe the memory
//     /// ordering of this operation. The first describes the required ordering for
//     /// when the operation finally succeeds while the second describes the
//     /// required ordering for loads. These correspond to the success and failure
//     /// orderings of [`AtomicBool::compare_exchange`] respectively.
//     ///
//     /// Using [`Acquire`] as success ordering makes the store part
//     /// of this operation [`Relaxed`], and using [`Release`] makes the final successful load
//     /// [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
//     ///
//     /// **Note:** This method is only available on platforms that support atomic operations on `u8`.
//     ///
//     /// # Considerations
//     ///
//     /// This method is not magic; it is not provided by the hardware, and does not act like a
//     /// critical section or mutex.
//     ///
//     /// It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
//     /// the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem].
//     ///
//     /// [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
//     /// [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
//     ///
//     /// # Examples
//     ///
//     /// ```rust
//     ///
//     /// use std::sync::atomic::{AtomicBool, Ordering};
//     ///
//     /// let x = AtomicBool::new(false);
//     /// assert_eq!(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| !x), false);
//     /// assert_eq!(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| !x), true);
//     /// assert_eq!(x.load(Ordering::SeqCst), false);
//     /// ```
//     #[inline]
//     #[stable(feature = "atomic_try_update", since = "1.95.0")]
//     #[cfg(target_has_atomic = "8")]
//     #[cfg_attr(miri, track_caller)] // even without panics, this helps for Miri backtraces
//     #[rustc_should_not_be_called_on_const_items]
//     pub fn update(
//         &self,
//     set_order: Ordering,
//     fetch_order: Ordering,
//     mut f: impl FnMut(bool) -> bool,
//     ) -> bool {
//         let mut prev = self.load(fetch_order);
//         loop {
//             match self.compare_exchange_weak(prev, f(prev), set_order, fetch_order) {
//             Ok(x) => break x,
//             Err(next_prev) => prev = next_prev,
//         }
//         }
//     }
// }
//
// slice: original paste lines 2548-2565
// #[cfg(target_has_atomic_load_store = "8")]
// #[stable(feature = "atomic_bool_from", since = "1.24.0")]
// #[rustc_const_unstable(feature = "const_convert", issue = "143773")]
// const impl From<bool> for AtomicBool {
//     /// Converts a `bool` into an `AtomicBool`.
//     ///
//     /// # Examples
//     ///
//     /// ```
//     /// use std::sync::atomic::AtomicBool;
//     /// let atomic_bool = AtomicBool::from(true);
//     /// assert_eq!(format!("{atomic_bool:?}"), "true")
//     /// ```
//     #[inline]
//     fn from(b: bool) -> Self {
//         Self::new(b)
//     }
// }
//
// slice: original paste lines 4596-4602
// #[cfg(target_has_atomic_load_store = "8")]
// #[stable(feature = "atomic_debug", since = "1.3.0")]
// impl fmt::Debug for AtomicBool {
//     fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
//     fmt::Debug::fmt(&self.load(Ordering::Relaxed), f)
// }
// }
//
