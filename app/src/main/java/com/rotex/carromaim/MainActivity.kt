package com.rotex.carromaim

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
        }
        layout.addView(TextView(this).apply {
            text = "Carrom Aim Assistant\n\nGame ke upar movable practice overlay. Ye game ko read ya modify nahi karta; aap line ke endpoints khud set karte hain."
            textSize = 18f
        })
        layout.addView(Button(this).apply {
            text = "1. Overlay permission allow karein"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else Toast.makeText(this@MainActivity, "Permission pehle se enabled hai", Toast.LENGTH_SHORT).show()
            }
        })
        layout.addView(Button(this).apply {
            text = "2. Aim overlay start karein"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, AimOverlayService::class.java))
                    Toast.makeText(this@MainActivity, "Overlay started", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(this@MainActivity, "Pehle overlay permission allow karein", Toast.LENGTH_LONG).show()
            }
        })
        layout.addView(Button(this).apply {
            text = "Overlay band karein"
            setOnClickListener { stopService(Intent(this@MainActivity, AimOverlayService::class.java)) }
        })
        setContentView(layout)
    }
}
