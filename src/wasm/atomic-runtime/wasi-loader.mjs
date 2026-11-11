/* Production loader helper. C pointers belong to this module's real memory. */
export function atomicImports(bytes) {
    return new WebAssembly.Instance(new WebAssembly.Module(bytes), {}).exports;
}
export function instantiateWithAtomics(kotlinModule, wasiImports, atomicBytes) {
    return new WebAssembly.Instance(kotlinModule, {
        ...wasiImports,
        kotlinmania_atomic: atomicImports(atomicBytes),
    });
}
