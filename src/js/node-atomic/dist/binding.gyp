{
  "targets": [
    {
      "target_name": "atomic_native",
      "sources": [
        "atomic_napi.c",
        "../../../native/interop/cinterop/atomic_wrapper.c"
      ],
      "defines": [
        "NAPI_VERSION=8"
      ],
      "cflags_c": [
        "-std=c11"
      ],
      "conditions": [
        [
          "OS=='win'",
          {
            "msbuild_toolset": "ClangCL",
            "cflags_c!": [
              "-std=c11"
            ],
            "cflags_c": [
              "/clang:-std=c11"
            ]
          }
        ]
      ]
    }
  ]
}
