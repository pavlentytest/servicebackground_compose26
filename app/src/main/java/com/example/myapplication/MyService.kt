package com.example.myapplication

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TimerService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())

    private val _timerFlow = MutableStateFlow(0)
    val timerFlow = _timerFlow.asStateFlow()

    private val binder = TimerBinder()

    inner class TimerBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }

    override fun onCreate() {
        super.onCreate()
        startTimer()
    }

    private fun startTimer() {
        serviceScope.launch {
            while (isActive) {
                delay(1000)
                _timerFlow.value += 1
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
