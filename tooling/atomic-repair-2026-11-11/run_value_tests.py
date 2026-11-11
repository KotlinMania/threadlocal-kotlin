"""Compile actual source-ready bool/integer APIs and original Rust test ports.
This is a focused check, not a threadlocal project/all-target build. It does not
alter Gradle source sets or replace source with copies or test implementations.
"""
from pathlib import Path
import subprocess
import sys

root = Path(__file__).resolve().parents[2]
cache = Path.home()/'.gradle/caches/modules-2/files-2.1'
out = root / 'build/atomic-value-check-20261111'
out.mkdir(parents=True, exist_ok=True)

def jar(group, artifact, version):
    choices = list((cache/group/artifact/version).glob('*/'+artifact+'-'+version+'.jar'))
    if len(choices) != 1:
        raise RuntimeError(f'Expected one existing cached {group}:{artifact}:{version}, found {choices}')
    return str(choices[0])

stdlib = jar('org.jetbrains.kotlin', 'kotlin-stdlib', '2.4.21')
tests = [jar('org.jetbrains.kotlin', 'kotlin-test', '2.4.21'),
         jar('org.jetbrains.kotlin', 'kotlin-test-junit', '2.4.21'),
         jar('junit', 'junit', '4.13.2'), jar('org.hamcrest', 'hamcrest-core', '1.3')]
compiler = [jar('org.jetbrains.kotlin', 'kotlin-compiler-embeddable', '2.4.21'),
            jar('org.jetbrains.kotlin', 'kotlin-build-tools-api', '2.4.21'), stdlib,
            jar('org.jetbrains.kotlin', 'kotlin-script-runtime', '2.4.21'),
            jar('org.jetbrains.kotlin', 'kotlin-reflect', '1.6.10'),
            jar('org.jetbrains.kotlin', 'kotlin-daemon-embeddable', '2.4.21'),
            jar('org.jetbrains.kotlinx', 'kotlinx-coroutines-core-jvm', '1.8.0')]
annotations = sorted((cache/'org.jetbrains/annotations').glob('*/*/annotations-*.jar'))
compiler += [str(p) for p in annotations if not p.name.endswith(('-sources.jar', '-javadoc.jar'))]
java_home = subprocess.check_output(['/usr/libexec/java_home', '-v', '25'], text=True).strip()
java = str(Path(java_home)/'bin/java')
package = 'io/github/kotlinmania/threadlocal/atomics'
common = root/'src/common/commonMain/kotlin'/package
sources = [common/(name+'.kt') for name in ['AtomicBool','AtomicInt','AtomicResult','Ordering','AtomicPointerWidth']]
actual = root/'src/jvm/jvmMain/kotlin'/package/'AtomicPointerWidthJvm.kt'
test_sources = sorted((root/'src/common/commonTest/kotlin'/package).glob('CoreAtomic*Tests.kt'))
cp = ':'.join([stdlib]+tests)
cmd = [java, '-cp', ':'.join(compiler), 'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler',
       '-no-stdlib', '-no-reflect', '-jvm-target', '25', '-Werror',
       '-opt-in=kotlin.concurrent.atomics.ExperimentalAtomicApi',
       '-Xmulti-platform', '-Xexpect-actual-classes',
       '-Xcommon-sources='+','.join(str(p) for p in sources),
       '-classpath', cp, '-d', str(out/'classes')]+[str(p) for p in sources+[actual]+test_sources]
with (out/'compiler.log').open('w') as log:
    check = subprocess.run(cmd, cwd=root, stdout=log, stderr=subprocess.STDOUT)
print((out/'compiler.log').read_text())
if check.returncode:
    sys.exit(check.returncode)
classes = ['CoreAtomicBoolTests','CoreAtomicWordTests','CoreAtomicOrderingTests']
cmd = [java,'-cp',str(out/'classes')+':'+cp,'org.junit.runner.JUnitCore']+[
    'io.github.kotlinmania.threadlocal.atomics.'+c for c in classes]
with (out/'tests.log').open('w') as log:
    check = subprocess.run(cmd,cwd=root,stdout=log,stderr=subprocess.STDOUT)
print((out/'tests.log').read_text())
sys.exit(check.returncode)
