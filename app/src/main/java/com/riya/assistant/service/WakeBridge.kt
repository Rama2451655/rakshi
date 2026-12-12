package com.riya.assistant.service

/**
 * Small process-wide bridge between the wake-word service and the ViewModel.
 * The service only listens for the wake name; everything after that is handled by the app.
 */
object WakeBridge {
    /** Set by the ViewModel while it is alive. Receives the full heard text (e.g. "Rakshi open YouTube"). */
    @Volatile
    var handler: ((String) -> Unit)? = null

    /** Set by the ViewModel: true while the assistant is listening, thinking or speaking. */
    @Volatile
    var busyProvider: (() -> Boolean)? = null

    /** Set by the wake service: lets the app free the microphone before it starts its own listening. */
    @Volatile
    var pauseCallback: (() -> Unit)? = null

    /** v15.5: set by the ViewModel; the pop-up orb calls it (tap while she speaks = stop and listen, tap while listening = cancel). */
    @Volatile
    var interruptHandler: (() -> Unit)? = null

    /** v15.5: set by the wake service; true while its microphone stream is open. */
    @Volatile
    var capturingProvider: (() -> Boolean)? = null

    /** Master switch for saying "Rakshi" to interrupt her while she is speaking. */
    const val BARGE_IN_ENABLED = true

    fun interrupt() {
        interruptHandler?.invoke()
    }

    fun pauseWakeListening() {
        pauseCallback?.invoke()
    }
}
