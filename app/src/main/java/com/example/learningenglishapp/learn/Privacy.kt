package com.example.learningenglishapp.learn

/** The one rule deciding whether the microphone may be opened. */
object Privacy {
    /**
     * @param consent the parent's answer; null if nobody has been asked yet
     * @param permission Android's microphone permission
     * @param onDevice speech can be recognised without leaving the tablet
     */
    fun mayListen(consent: Boolean?, permission: Boolean, onDevice: Boolean) =
        consent == true && permission && onDevice
}
