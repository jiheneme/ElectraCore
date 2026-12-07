package com.electra.core.result

/**
 * Typed domain-level error hierarchy shared across iOS and Android.
 * Exposed as a Swift enum automatically via SKIE.
 */
public sealed interface ElectraError {
    public data class Network(val message: String) : ElectraError
    public data class Server(val statusCode: Int, val message: String) : ElectraError
    public data class Serialization(val message: String) : ElectraError
    public data class Unknown(val message: String) : ElectraError
}
