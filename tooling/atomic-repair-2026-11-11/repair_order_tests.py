from pathlib import Path
import re
root=Path(__file__).resolve().parents[2]
src=(Path(__file__).parent/'AtomicTestsGenerated.kt').read_text()
names=['atomicCompareExchange','atomicCompareExchangeIllegalAcqRel','atomicCompareExchangeIllegalRelease','atomicCompareExchangeWeakIllegalAcqRel','atomicCompareExchangeWeakIllegalRelease','atomicSwap','atomicAdd','atomicSub','atomicAndOr','atomicNand','atomicXor','atomicMax','atomicUmax','atomicMin','atomicUmin']
parts=['''// port-lint: tests tmp/rust_core/atomic_tests.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.*
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

// Repairs of the generated Rust coretests. Rust function-local statics are
// represented by private per-test declarations, not copied managed values.
''']
for name in names:
 m=re.search(r'@kotlin.test.Test\npublic fun '+name+r'\(\) \{.*?\n\}',src,re.S)
 f=m.group(0).replace('@kotlin.test.Test','@Test')
 decl=re.search(r'    var ATOMIC: (Atomic\w+) = (.*)\n',f)
 typ=decl.group(1);expr=decl.group(2);var=name+'Cell'
 f=f[:decl.start()]+f[decl.end():];f=f.replace('ATOMIC',var)
 conv={'AtomicI8':'toByte','AtomicU8':'toUByte','AtomicIsize':'toLong'}.get(typ)
 if conv:
  convert=lambda m:'('+m.group(0)+').'+conv+'()'
  f=re.sub(r'(?<![\w])(?:0x[0-9a-f]+|[0-9]+)(?![\w])',convert,f)
  expr=re.sub(r'(?<![\w])(?:0x[0-9a-f]+|[0-9]+)(?![\w])',convert,expr)
 parts.append(f'private val {var}: {typ} = {expr}\n\n')
 if 'Illegal' in name:
  msg='there is no such thing as '+('an acquire-release' if name.endswith('AcqRel') else 'a release')+' failure ordering'
  body=f[f.index('{')+1:f.rfind('}')].strip('\n')
  f=f[:f.index('{')+1]+'\n    val failure = assertFailsWith<IllegalStateException> {\n'+'\n'.join('    '+x for x in body.splitlines())+'\n    }\n    assertTrue(failure.message.orEmpty().contains("'+msg+'"))\n}'
 parts.append(f+'\n\n')
p=root/'src/common/commonTest/kotlin/io/github/kotlinmania/threadlocal/atomics/CoreAtomicOrderingTests.kt';p.write_text(''.join(parts))
