// MyApp.kt
package com.example.mobiltjava24kevinlulifecyclev5

import android.content.Intent
import android.os.Looper
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.multidex.MultiDexApplication
import com.google.firebase.auth.FirebaseAuth
import android.os.Handler
//Track life-cycles
class MyApp : MultiDexApplication(), LifecycleObserver {
    private var handler = Handler(Looper.getMainLooper())
    private var logoutRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()

        // Register for app-level lifecycle events
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onAppBackgrounded() {
        Log.d("AppLifecycle", "App in background - starting logout timer")

        // Start a delayed logout after 5 seconds
        logoutRunnable = Runnable {
            Log.d("AppLifecycle", "App seems closed - signing out")
            clearFormPreferences()
            FirebaseAuth.getInstance().signOut()

            // Send broadcast to notify UI
            val intent = Intent("com.example.ACTION_SIGN_OUT")
            applicationContext.sendBroadcast(intent)
        }
        handler.postDelayed(logoutRunnable!!, 5000)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onAppForegrounded() {
        Log.d("AppLifecycle", "App moved to foreground")
        logoutRunnable?.let {
            handler.removeCallbacks(it)
        }
    }
    private fun clearFormPreferences() {
        val prefs = getSharedPreferences("form_data", MODE_PRIVATE)
        prefs.edit().clear().apply()
    }



}
