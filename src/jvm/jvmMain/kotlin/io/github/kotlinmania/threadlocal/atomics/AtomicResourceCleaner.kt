package io.github.kotlinmania.threadlocal.atomics

internal object AtomicResourceCleaner {
    private val queue = java.lang.ref.ReferenceQueue<Any>()
    private val lock = Any()
    private val pending = mutableSetOf<Cleanup>()

    init {
        val worker =
            object : Thread("threadlocal-atomic-cleaner") {
                override fun run() {
                    while (true) runCatching { (queue.remove() as? Cleanup)?.clean() }
                }
            }
        worker.isDaemon = true
        worker.start()
    }

    fun register(owner: Any, resource: Runnable): Cleanup =
        Cleanup(owner, resource).also { synchronized(lock) { pending.add(it) } }

    internal class Cleanup(
        owner: Any,
        resource: Runnable,
    ) : java.lang.ref.PhantomReference<Any>(owner, queue) {
        private var resource: Runnable? = resource
        fun clean() {
            val action =
                synchronized(lock) {
                    pending.remove(this)
                    resource.also { resource = null }
                }
            clear()
            action?.run()
        }
    }
}
