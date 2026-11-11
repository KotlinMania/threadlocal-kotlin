// Source: rust_lang/library/coretests/tests/atomic.rs, atomic_access_bool.
import Testing
import Threadlocal

@Suite("Rust core atomic tests")
struct ThreadlocalExportTests {
    @Test("atomic_access_bool")
    func atomicAccessBool() {
        let atom = atomics.AtomicBool(value: false)
        #expect(atom.getMut().value == false)
        atom.store(value: true, order: atomics.Ordering.SeqCst)
        #expect(atom.getMut().value == true)
        _ = atom.fetchOr(value: false, order: atomics.Ordering.SeqCst)
        #expect(atom.getMut().value == true)
        _ = atom.fetchAnd(value: false, order: atomics.Ordering.SeqCst)
        #expect(atom.getMut().value == false)
        _ = atom.fetchNand(value: true, order: atomics.Ordering.SeqCst)
        #expect(atom.getMut().value == true)
        _ = atom.fetchXor(value: true, order: atomics.Ordering.SeqCst)
        #expect(atom.getMut().value == false)
    }
}
