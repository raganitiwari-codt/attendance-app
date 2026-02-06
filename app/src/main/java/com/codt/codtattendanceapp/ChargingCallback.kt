package com.codt.codtattendanceapp

interface ChargingCallback {
    fun onChargingStateChanged(isCharging: Boolean, batteryLevel: Int, chargeType: String)
}