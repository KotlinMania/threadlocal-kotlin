// Shared WebAssembly memory requires an isolated browser origin.
config.customHeaders = (config.customHeaders || []).concat([
    { match: '.*', name: 'Cross-Origin-Opener-Policy', value: 'same-origin' },
    { match: '.*', name: 'Cross-Origin-Embedder-Policy', value: 'require-corp' }
]);
