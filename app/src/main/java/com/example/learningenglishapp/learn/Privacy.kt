package com.example.learningenglishapp.learn

import com.example.learningenglishapp.teacher.OnlineTeacher

/** The one rule deciding whether the microphone may be opened. */
object Privacy {
    /**
     * @param consent the parent's answer; null if nobody has been asked yet
     * @param permission Android's microphone permission
     * @param onDevice speech can be recognised without leaving the tablet
     */
    fun mayListen(consent: Boolean?, permission: Boolean, onDevice: Boolean) =
        consent == true && permission && onDevice

    /** Her words may go to the online teacher only after a parent set it up and agreed. */
    fun mayUseOnlineTeacher(agreed: Boolean, url: String, token: String) =
        agreed && url.isNotBlank() && token.isNotBlank() && OnlineTeacher.isAllowedUrl(url)
}
