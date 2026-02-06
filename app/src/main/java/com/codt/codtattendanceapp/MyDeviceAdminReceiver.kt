package com.codt.codtattendanceapp

import android.app.admin.DeviceAdminReceiver
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class MyDeviceAdminReceiver : DeviceAdminReceiver()

//class MyDeviceAdminReceiver : BroadcastReceiver() {
//    override fun onReceive(context: Context?, intent: Intent?) {
//        if (Intent.ACTION_BOOT_COMPLETED == intent?.action) {
//            val packageManager = context?.packageManager
//            val launchIntent = packageManager?.getLaunchIntentForPackage(context.packageName)
//            if (launchIntent != null) {
//                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                context.startActivity(launchIntent)
//            } else {
//                Log.e("BootReceiver", "Launch intent is null")
//            }
//        }
//    }
//
//}