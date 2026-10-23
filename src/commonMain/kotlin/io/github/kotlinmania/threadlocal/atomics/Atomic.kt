// staged from library/core/src/sync/atomic.rs (upstream Rust, unmodified)
// slice: original paste lines 246-401
//
// #![stable(feature = "rust1", since = "1.0.0")]
// #![cfg_attr(not(target_has_atomic_load_store = "8"), allow(dead_code))]
// #![cfg_attr(not(target_has_atomic_load_store = "8"), allow(unused_imports))]
// // Clippy complains about the pattern of "safe function calling unsafe function taking pointers".
// // This happens with AtomicPtr intrinsics but is fine, as the pointers clippy is concerned about
// // are just normal values that get loaded/stored, but not dereferenced.
// #![allow(clippy::not_unsafe_ptr_arg_deref)]
//
// use self::Ordering::*;
// use crate::cell::UnsafeCell;
// use crate::hint::spin_loop;
// use crate::intrinsics::AtomicOrdering as AO;
// use crate::mem::transmute;
// use crate::{fmt, intrinsics};
//
// #[unstable(
// feature = "atomic_internals",
// reason = "implementation detail which may disappear or be replaced at any time",
// issue = "none"
// )]
// #[expect(missing_debug_implementations)]
// mod private {
//     #[cfg(target_has_atomic_load_store = "8")]
//     #[repr(C, align(1))]
//     pub struct Align1<T>(T);
//     #[cfg(target_has_atomic_load_store = "16")]
//     #[repr(C, align(2))]
//     pub struct Align2<T>(T);
//     #[cfg(target_has_atomic_load_store = "32")]
//     #[repr(C, align(4))]
//     pub struct Align4<T>(T);
//     #[cfg(target_has_atomic_load_store = "64")]
//     #[repr(C, align(8))]
//     pub struct Align8<T>(T);
//     #[cfg(any(target_has_atomic_load_store = "128", doc))]
//     #[repr(C, align(16))]
//     pub struct Align16<T>(T);
// }
//
// /// A marker trait for primitive types which can be modified atomically.
// ///
// /// This is an implementation detail for <code>[Atomic]\<T></code> which may disappear or be replaced at any time.
// //
// // # Safety
// //
// // Types implementing this trait must be primitives that can be modified atomically.
// //
// // The associated `Self::Storage` type must have the same size, but may have fewer validity
// // invariants or a higher alignment requirement than `Self`.
// #[unstable(
// feature = "atomic_internals",
// reason = "implementation detail which may disappear or be replaced at any time",
// issue = "none"
// )]
// pub impl(self) unsafe trait AtomicPrimitive: Sized + Copy {
//     /// Temporary implementation detail.
//     type Storage: Sized;
// }
//
// macro impl_atomic_primitive {
//     (
//         @impl [$($T:ident)?] $Primitive:ty as $Storage:ident<$Operand:ty>,
//     $cfg:meta
//     ) => {
//         #[unstable(
//         feature = "atomic_internals",
//         reason = "implementation detail which may disappear or be replaced at any time",
//         issue = "none"
//     )]
//         #[cfg($cfg)]
//         unsafe impl $(<$T>)? AtomicPrimitive for $Primitive {
//         type Storage = private::$Storage<$Operand>;
//     }
//     },
//
//     (
//         [$($T:ident)?] $Primitive:ty as $Storage:ident<$Operand:ty>,
//     size($size:literal)
//     ) => {
//         impl_atomic_primitive!(
//         @impl [$($T)?] $Primitive as $Storage<$Operand>,
//         target_has_atomic_load_store = $size
//         );
//     },
//
//     (
//         [$($T:ident)?] $Primitive:ty as $Storage:ident<$Operand:ty>,
//     size($size:literal),
//     doc
//     ) => {
//         impl_atomic_primitive!(
//         @impl [$($T)?] $Primitive as $Storage<$Operand>,
//         any(target_has_atomic_load_store = $size, doc)
//         );
//     },
// }
//
// impl_atomic_primitive!([] bool as Align1<u8>, size("8"));
// impl_atomic_primitive!([] i8 as Align1<i8>, size("8"));
// impl_atomic_primitive!([] u8 as Align1<u8>, size("8"));
// impl_atomic_primitive!([] i16 as Align2<i16>, size("16"));
// impl_atomic_primitive!([] u16 as Align2<u16>, size("16"));
// impl_atomic_primitive!([] i32 as Align4<i32>, size("32"));
// impl_atomic_primitive!([] u32 as Align4<u32>, size("32"));
// impl_atomic_primitive!([] i64 as Align8<i64>, size("64"));
// impl_atomic_primitive!([] u64 as Align8<u64>, size("64"));
// impl_atomic_primitive!([] i128 as Align16<i128>, size("128"), doc);
// impl_atomic_primitive!([] u128 as Align16<u128>, size("128"), doc);
//
// #[cfg(target_pointer_width = "16")]
// impl_atomic_primitive!([] isize as Align2<isize>, size("ptr"));
// #[cfg(target_pointer_width = "32")]
// impl_atomic_primitive!([] isize as Align4<isize>, size("ptr"));
// #[cfg(target_pointer_width = "64")]
// impl_atomic_primitive!([] isize as Align8<isize>, size("ptr"));
//
// #[cfg(target_pointer_width = "16")]
// impl_atomic_primitive!([] usize as Align2<usize>, size("ptr"));
// #[cfg(target_pointer_width = "32")]
// impl_atomic_primitive!([] usize as Align4<usize>, size("ptr"));
// #[cfg(target_pointer_width = "64")]
// impl_atomic_primitive!([] usize as Align8<usize>, size("ptr"));
//
// #[cfg(target_pointer_width = "16")]
// impl_atomic_primitive!([T] *mut T as Align2<*mut T>, size("ptr"));
// #[cfg(target_pointer_width = "32")]
// impl_atomic_primitive!([T] *mut T as Align4<*mut T>, size("ptr"));
// #[cfg(target_pointer_width = "64")]
// impl_atomic_primitive!([T] *mut T as Align8<*mut T>, size("ptr"));
//
// /// A memory location which can be safely modified from multiple threads.
// ///
// /// This has the same size and bit validity as the underlying type `T`. However,
// /// the alignment of this type is always equal to its size, even on targets where
// /// `T` has alignment less than its size.
// ///
// /// For more about the differences between atomic types and non-atomic types as
// /// well as information about the portability of this type, please see the
// /// [module-level documentation].
// ///
// /// **Note:** This type is only available on platforms that support atomic loads
// /// and stores of `T`.
// ///
// /// [module-level documentation]: crate::sync::atomic
// #[unstable(feature = "generic_atomic", issue = "130539")]
// #[repr(C)]
// #[rustc_diagnostic_item = "Atomic"]
// pub struct Atomic<T: AtomicPrimitive> {
//     v: UnsafeCell<T::Storage>,
// }
//
// #[stable(feature = "rust1", since = "1.0.0")]
// unsafe impl<T: AtomicPrimitive> Send for Atomic<T> {}
// #[stable(feature = "rust1", since = "1.0.0")]
// unsafe impl<T: AtomicPrimitive> Sync for Atomic<T> {}
//
