package com.electra.core.presentation

import com.electra.core.async.ElectraDispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Base class for shared KMP ViewModels.
 * Centralizes CoroutineScope management and lifecycle cancellation (`clear()`).
 */
public abstract class ElectraViewModel internal constructor(
    dispatchers: ElectraDispatcherProvider,
) {
    protected val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatchers.main)

    public fun clear() {
        scope.cancel()
    }
}
