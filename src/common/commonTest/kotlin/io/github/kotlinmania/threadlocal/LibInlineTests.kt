// port-lint: tests src/lib.rs
package io.github.kotlinmania.threadlocal


public fun makeCreate(): () -> Int {
    val count = AtomicUsize.new(0)
    return { count.fetchAdd(1, Relaxed) }
}

@kotlin.test.Test
public fun sameThread() {
    val create = makeCreate()
    val tls = ThreadLocal.new()
    check(null == tls.get())
    check("ThreadLocal { local_data: None }" == "$tls")
    check(0 == tls.getOr({ create() }))
    check(0 == tls.get())
    check(0 == tls.getOr({ create() }))
    check(0 == tls.get())
    check(0 == tls.getOr({ create() }))
    check(0 == tls.get())
    check("ThreadLocal { local_data: Some(0) }" == "$tls")
    tls.clear()
    check(null == tls.get())
}

@kotlin.test.Test
public fun differentThread() {
    val create = makeCreate()
    val tls = ThreadLocal.new()
    check(null == tls.get())
    check(0 == tls.getOr({ create() }))
    check(0 == tls.get())
    val tls2 = tls.clone()
    val create2 = create.clone()
    thread.spawn({
        check(null == tls2.get())
        check(1 == tls2.getOr({ create2() }))
        check(1 == tls2.get())
    }).join().unwrap()
    check(0 == tls.get())
    check(0 == tls.getOr({ create() }))
}

@kotlin.test.Test
public fun iter() {
    val tls = ThreadLocal.new()
    tls.getOr({ 1 })
    val tls2 = tls.clone()
    thread.spawn({
        tls2.getOr({ 2 })
        val tls3 = tls2.clone()
        thread.spawn({
            tls3.getOr({ 3 })
        }).join().unwrap()
        drop(tls2)
    }).join().unwrap()
    val tls1 = Arc.tryUnwrap(tls).unwrap()
    val v = tls1.iter().map({ x -> x }).collect<List<Int>>()
    v.sortUnstable()
    check(mutableListOf(1, 2, 3) == v)
    val v1 = tls1.iterMut().map({ x -> x }).collect<List<Int>>()
    v1.sortUnstable()
    check(mutableListOf(1, 2, 3) == v1)
    val v2 = tls1.intoIter().map({ x -> x }).collect<List<Int>>()
    v2.sortUnstable()
    check(mutableListOf(1, 2, 3) == v2)
}

@kotlin.test.Test
public fun miriIterSoundnessCheck() {
    val tls = ThreadLocal.new()
    val tls2 = tls.clone()
    val join1 =
        thread.spawn({
            val tls = tls2.getOr({ 2 })
            val iter = tls2.iter()
            for (item in iter) {
                println("$item")
            }
        })
    val iter = tls.iter()
    for (item in iter) {
        println("$item")
    }
    join1.join().ok()
}

@kotlin.test.Test
public fun testDrop() {
    open class Dropped(
        public var value: AtomicUsize,
    ) {
        public var field0: AtomicUsize
            get() = value
            set(v) {
                value = v
            }

        public open fun drop() {
            this.value.fetchAdd(1, Relaxed)
        }
    }
    val local = ThreadLocal.new()
    val dropped = AtomicUsize.new(0)
    local.getOr({ Dropped(dropped.clone()) })
    check(dropped.load(Relaxed) == 0)
    drop(local)
    check(dropped.load(Relaxed) == 1)
}

@kotlin.test.Test
public fun testEarlyreturnBuckets() {
    open class Dropped(
        public var value: AtomicUsize,
    ) {
        public var field0: AtomicUsize
            get() = value
            set(v) {
                value = v
            }

        public open fun drop() {
            this.value.fetchAdd(1, Relaxed)
        }
    }
    val dropped = AtomicUsize.new(0)
    // We use a high `id` here to guarantee that a lazily allocated bucket somewhere in the middle is used.
    // Neither iteration nor `Drop` must early-return on `null` buckets that are used for lower `buckets`.
    val thread = Thread.new(1234)
    check(thread.bucket > 1)
    val local = ThreadLocal.new()
    local.insert(thread, Dropped(dropped.clone()))
    val item = local.iter().next()!!
    check(item.first.load(Relaxed) == 0)
    val item1 = local.iterMut().next()!!
    check(item1.first.load(Relaxed) == 0)
    drop(local)
    check(dropped.load(Relaxed) == 1)
}

@kotlin.test.Test
public fun isSync() {
    fun <T> foo() {}
    foo<ThreadLocal<String>>()
    foo<ThreadLocal<RefCell<String>>>()
}
