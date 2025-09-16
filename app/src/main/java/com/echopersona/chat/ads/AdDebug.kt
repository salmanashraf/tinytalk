package com.echopersona.chat.ads

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdDebug {
    private val _count = MutableStateFlow(0)
    val count = _count.asStateFlow()

    private val _status = MutableStateFlow("")
    val status = _status.asStateFlow()

    private val _frequency = MutableStateFlow(5)
    val frequency = _frequency.asStateFlow()

    fun updateCount(value: Int) { _count.value = value }
    fun updateStatus(value: String) { _status.value = value }
    fun updateFrequency(value: Int) { _frequency.value = value }
}

