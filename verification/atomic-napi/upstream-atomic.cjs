'use strict';
// Direct binding-level translations of named tests in
// ../rust_lang/library/coretests/tests/atomic.rs. This is selected coverage,
// not a substitute for the upstream Kotlin test suite or target build gate.
const assert = require('node:assert/strict');
const path = require('node:path');
const a = require(path.resolve(process.argv[2]));
const seq = 5;
// bool_
let p = a.boolAlloc(0n);
try {
  assert.deepEqual(a.boolCompareExchange(p, 0n, 1n, seq, seq, false), [0n, true]);
  assert.deepEqual(a.boolCompareExchange(p, 0n, 1n, seq, seq, false), [1n, false]);
  a.boolStore(p, 0n, seq);
  assert.deepEqual(a.boolCompareExchange(p, 0n, 1n, seq, seq, false), [0n, true]);
} finally { a.boolFree(p); }
// store_illegal_rt_store_acquire_ordering and _acq_rel_ordering,
// store_illegal_rt_load_release_ordering and _acq_rel_ordering.
p = a.boolAlloc(0n);
try {
  for (const order of [2, 4]) assert.throws(() => a.boolStore(p, 1n, order), RangeError);
  for (const order of [3, 4]) assert.throws(() => a.boolLoad(p, order), RangeError);
} finally { a.boolFree(p); }
// bool_and
p = a.boolAlloc(1n);
try {
  assert.equal(a.boolFetchAnd(p, 0n, seq), 1n);
  assert.equal(a.boolLoad(p, seq), 0n);
} finally { a.boolFree(p); }
// bool_nand
p = a.boolAlloc(0n);
try {
  assert.equal(a.boolFetchNand(p, 0n, seq), 0n); assert.equal(a.boolLoad(p, seq), 1n);
  assert.equal(a.boolFetchNand(p, 0n, seq), 1n); assert.equal(a.boolLoad(p, seq), 1n);
  assert.equal(a.boolFetchNand(p, 1n, seq), 1n); assert.equal(a.boolLoad(p, seq), 0n);
  assert.equal(a.boolFetchNand(p, 1n, seq), 0n); assert.equal(a.boolLoad(p, seq), 1n);
} finally { a.boolFree(p); }
// uint_and, uint_nand, uint_or, uint_xor
for (const [name, result] of [
  ['And', 0xf731n & 0x137fn], ['Nand', BigInt.asUintN(64, ~(0xf731n & 0x137fn))],
  ['Or', 0xf731n | 0x137fn], ['Xor', 0xf731n ^ 0x137fn]
]) {
  p = a.usizeAlloc(0xf731n);
  try {
    assert.equal(a['usizeFetch' + name](p, 0x137fn, seq), 0xf731n);
    assert.equal(a.usizeLoad(p, seq), result);
  } finally { a.usizeFree(p); }
}
console.log('Selected upstream atomic assertions executed through the real N-API/C backend.');
