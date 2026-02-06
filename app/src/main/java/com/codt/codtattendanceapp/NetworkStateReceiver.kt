package com.codt.codtattendanceapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class NetworkStateReceiver : BroadcastReceiver() {

    private var listeners: MutableSet<NetworkStateReceiverListener> = HashSet()

    private var connected: Boolean? = true

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null || intent.extras == null) return
        val manager = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val ni: NetworkInfo? = manager.activeNetworkInfo
        if (ni != null && ni.state == NetworkInfo.State.CONNECTED) {
            connected = true
            CoroutineScope(Dispatchers.IO).launch {
                connected = checkNetwork()
                withContext(Dispatchers.Main) {
                    notifyStateToAll()
                }
            }

        } else if (intent.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY, false)) {
            connected = false
            notifyStateToAll()
        }
    }

    private fun notifyStateToAll() {
        for (listener in listeners) notifyState(listener)
    }

    private fun notifyState(listener: NetworkStateReceiverListener?) {
        if (connected == null || listener == null) return
        listener.networkAvailabilityReceiver(connected!!)
    }

    fun addListener(l: NetworkStateReceiverListener) {
        listeners.add(l)
        notifyState(l)
    }

    fun removeListener(l: NetworkStateReceiverListener) {
        listeners.remove(l)
    }

    private fun checkNetwork(): Boolean {
        var connected: Boolean
        try {
            val urlc = URL("https://www.google.com").openConnection() as HttpURLConnection
            urlc.setRequestProperty("User-Agent", "Android")
            urlc.setRequestProperty("Connection", "close")
            urlc.connectTimeout = 1500
            urlc.connect()
            connected = urlc.responseCode == 200
        } catch (e: Exception) {
            e.printStackTrace()
            connected = false
        }
        return connected

    }

    interface NetworkStateReceiverListener {
        fun networkAvailabilityReceiver(isNetworkAvailable: Boolean)
    }
}