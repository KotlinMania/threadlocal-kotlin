import Testing
import Threadlocal

@Suite("Threadlocal Swift Export Tests")
struct ThreadlocalExportTests {
    @Test("Cached thread-local constructors and exact iterator sizes")
    func cachedThreadLocalIterators() {
        let locals = [cached.CachedThreadLocal(), cached.CachedThreadLocal.Companion.shared.new(),
                      cached.CachedThreadLocal.Companion.shared.default()]
        for local in locals {
            #expect(local.get() == nil)
            let mutable = local.iterMut()
            #expect(!mutable.hasNext())
            #expect(mutable.len() == 0)
            #expect(mutable.sizeHint().lower == 0)
            #expect(mutable.sizeHint().upper == 0)
            let consuming = local.intoIter()
            #expect(!consuming.hasNext())
            #expect(consuming.len() == 0)
            #expect(consuming.sizeHint().lower == 0)
            #expect(consuming.sizeHint().upper == 0)
            local.clear()
        }
    }
}
