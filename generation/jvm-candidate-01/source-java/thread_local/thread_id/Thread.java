package thread_local.thread_id;

import org.rustlang.runtime.RustCopy;
import thread_local._rj_c_7468726561645f6964;

public final class Thread implements RustCopy {
   public long id;
   public long bucket;
   public long bucket_size;
   public long index;

   public Thread(long var1, long var3, long var5, long var7) {
      this.id = var1;
      this.bucket = var3;
      this.bucket_size = var5;
      this.index = var7;
   }

   @Override
   public final Object rustCopy() {
      return new Thread(this.id, this.bucket, this.bucket_size, this.index);
   }

   public static Thread _rj_m_6e6577(long var0) {
      return _rj_c_7468726561645f6964.new$8743d761975e57b3(var0);
   }

   public final boolean eq(Thread var1) {
      return this.id == var1.id && this.bucket == var1.bucket && this.bucket_size == var1.bucket_size && this.index == var1.index;
   }
}
