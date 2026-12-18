package com.maksmod.cleardialer

import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import kotlinx.coroutines.flow.MutableStateFlow

object CallManager {
    val currentCall = MutableStateFlow<Call?>(null)
    val callState = MutableStateFlow(Call.STATE_NEW)
    var serviceInstance: ApsInCallService? = null

    fun setMuted(muted: Boolean) {
        serviceInstance?.setMuted(muted)
    }

    fun setSpeaker(speaker: Boolean) {
        val route = if (speaker) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_EARPIECE
        serviceInstance?.setAudioRoute(route)
    }
}

class ApsInCallService : InCallService() {
    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            CallManager.callState.value = state
            if (state == Call.STATE_DISCONNECTED) {
                CallManager.currentCall.value = null
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        CallManager.serviceInstance = this
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallManager.currentCall.value = call
        CallManager.callState.value = call.state
        call.registerCallback(callback)
        val intent = Intent(this, InCallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callback)
        if (CallManager.currentCall.value == call) {
            CallManager.currentCall.value = null
        }
    }
}
