#!/usr/bin/env python3
"""Emit one Rust source as unlinked JVM objects using the existing toolchain."""
import argparse
import datetime
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import time


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("--name", required=True)
    parser.add_argument("--run", required=True)
    args = parser.parse_args()
    if not args.name.isidentifier() or not args.run.isidentifier():
        parser.error("name and run must be identifiers")

    project = Path(__file__).resolve().parents[2]
    evidence = Path(__file__).resolve().parent / args.run
    output = project / "build/translation-probes/single-file-unlinked-01" / args.run
    if evidence.exists() or output.exists():
        parser.error("refusing to overwrite an existing run")
    setup = project.parent / "automation-artifacts/rust-jvm-j2k-experiment-20261024-task5"
    backend = setup / "backend"
    toolchain = setup / "rustup-home/toolchains/nightly-2026-10-23-aarch64-apple-darwin"
    rustc = toolchain / "bin/rustc"
    dylib = backend / "target/release/librustc_codegen_jvm.dylib"
    target = backend / "jvm-unknown-jvm.json"
    cache = setup / "threadlocal-jvm-01/target-jvm/jvm-unknown-jvm/debug/build"
    libraries = sorted([*cache.glob("*/*/out/*.rlib"), *cache.glob("*/*/out/*.rmeta")])
    standard = [p for p in libraries if p.name.startswith("libstd-") and p.suffix == ".rmeta"]
    if len(standard) != 1:
        parser.error("expected one existing cached JVM std rmeta")
    for path in [rustc, dylib, target, args.source]:
        if not path.is_file():
            parser.error(f"required existing file unavailable: {path}")

    evidence.mkdir()
    output.mkdir(parents=True)
    (output / "temporary").mkdir()
    (evidence / "metrics").mkdir()
    source = evidence / args.source.name
    shutil.copy2(args.source, source)
    command = [
        str(rustc), str(source), "--crate-name", args.name,
        "--crate-type=rlib", "--edition=2021", "--emit=obj,metadata,dep-info",
        "--target", str(target), "--sysroot", str(toolchain),
        "-Z", "unstable-options", "-Z", "inline-mir=no",
        "-Z", "share-generics=yes", "-C", "opt-level=0",
        "-C", "panic=unwind", "-C", "overflow-checks=yes",
        "-C", "save-temps=yes", "-C", "embed-bitcode=no",
        "-C", "linker=/usr/bin/false", "--out-dir", str(output),
        "--extern", f"std={standard[0]}",
    ]
    for directory in sorted({p.parent for p in libraries}):
        command += ["-L", f"dependency={directory}"]
    env = os.environ.copy()
    env.update({"TMPDIR": str(output / "temporary"),
                "RCGJ_METRICS_DIR": str(evidence / "metrics")})
    record = {
        "utc": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "source": str(args.source.resolve()), "source_sha256": sha(source),
        "route": "existing rustc_codegen_jvm, unlinked emission",
        "runner_sha256": sha(Path(__file__).resolve()),
        "backend_sha256": sha(dylib), "target_sha256": sha(target),
        "command": command, "cwd": str(evidence),
        "cached_libraries": {str(p): sha(p) for p in libraries},
        "environment_overrides": {k: env[k] for k in ("TMPDIR", "RCGJ_METRICS_DIR")},
        "link_guard": "/usr/bin/false; a successful link request would fail",
        "pid": os.getpid(), "status": "starting", "timeout_seconds": 60,
    }
    receipt = evidence / "receipt.json"
    receipt.write_text(json.dumps(record, indent=2) + "\n")
    start = time.monotonic()
    try:
        result = subprocess.run(command, cwd=evidence, env=env,
                                capture_output=True, timeout=60)
        (evidence / "stdout.log").write_bytes(result.stdout)
        (evidence / "stderr.log").write_bytes(result.stderr)
        record.update(status="finished", exit_code=result.returncode)
    except subprocess.TimeoutExpired as error:
        (evidence / "stdout.log").write_bytes(error.stdout or b"")
        (evidence / "stderr.log").write_bytes(error.stderr or b"")
        record.update(status="timed_out", exit_code=None)
    record["elapsed_seconds"] = round(time.monotonic() - start, 3)
    record["output_files"] = {
        str(p.relative_to(output)): {"sha256": sha(p), "bytes": p.stat().st_size}
        for p in sorted(output.rglob("*")) if p.is_file()
    }
    record["source_unchanged"] = sha(args.source) == record["source_sha256"]
    record["compiled_generated_java_or_kotlin"] = False
    record["executed_generated_program"] = False
    receipt.write_text(json.dumps(record, indent=2) + "\n")
    print(json.dumps({k: record[k] for k in
                     ("status", "exit_code", "elapsed_seconds", "output_files")}, indent=2))
    raise SystemExit(record["exit_code"] if record["exit_code"] is not None else 124)


if __name__ == "__main__":
    main()
