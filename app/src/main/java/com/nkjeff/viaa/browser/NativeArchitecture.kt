package com.nkjeff.viaa.browser

/** Small JNI marker so Android packages this app for arm64-v8a only. */
class NativeBridge {
    external fun nativeAbi(): String
}

internal object NativeArchitecture {
    init {
        System.loadLibrary("viaa_arch")
    }

    fun abi(): String = NativeBridge().nativeAbi()
}
