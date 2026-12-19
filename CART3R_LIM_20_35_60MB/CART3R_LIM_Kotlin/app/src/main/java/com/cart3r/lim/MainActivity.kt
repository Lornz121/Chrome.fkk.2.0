package com.cart3r.lim

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var levels: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFF080808.toInt())
        }

        val title = TextView(this).apply {
            text = "CART3R.LIM"
            setTextColor(0xFFFF4444.toInt())
            textSize = 28f
            gravity = Gravity.CENTER
        }
        layout.addView(title, LinearLayout.LayoutParams(-1, -2))

        val info = TextView(this).apply {
            text = "Android 9+ • test prestazionale controllato"
            setTextColor(0xFFCCCCCC.toInt())
            textSize = 14f
            gravity = Gravity.CENTER
        }
        layout.addView(info, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 20 })

        val choose = TextView(this).apply {
            text = "SELEZIONA INTENSITÀ"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            gravity = Gravity.CENTER
        }
        layout.addView(choose, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 28 })

        levels = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            val low = RadioButton(this@MainActivity).apply { id = 1; text = "Basso • carico leggero"; setTextColor(0xFFFFFFFF.toInt()) }
            val medium = RadioButton(this@MainActivity).apply { id = 2; text = "Medio • carico moderato"; setTextColor(0xFFFFFFFF.toInt()) }
            val high = RadioButton(this@MainActivity).apply { id = 3; text = "Alto • carico intenso"; setTextColor(0xFFFFFFFF.toInt()) }
            addView(low)
            addView(medium)
            addView(high)
            check(1)
        }
        layout.addView(levels, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })

        status = TextView(this).apply {
            text = "Stato: pronto"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 18f
            gravity = Gravity.CENTER
        }
        layout.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24 })

        val start = Button(this).apply {
            text = "AVVIA CARICO"
            setOnClickListener {
                val level = when (levels.checkedRadioButtonId) {
                    2 -> "medium"
                    3 -> "high"
                    else -> "low"
                }
                val label = when (level) {
                    "medium" -> "medio"
                    "high" -> "alto"
                    else -> "basso"
                }
                val serviceIntent = Intent(this@MainActivity, StressService::class.java).apply {
                    action = StressService.ACTION_RUN_TEST
                    putExtra(StressService.EXTRA_LEVEL, level)
                }
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
                    else startService(serviceIntent)
                    status.text = "Stato: carico $label attivo • arrestabile manualmente"
                } catch (e: Exception) {
                    status.text = "Avvio non riuscito: ${e.javaClass.simpleName}"
                }
            }
        }
        layout.addView(start, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 20 })

        val stop = Button(this).apply {
            text = "STOP • ARRESTA CARICO"
            setOnClickListener {
                val serviceIntent = Intent(this@MainActivity, StressService::class.java).apply {
                    action = StressService.ACTION_STOP
                }
                try {
                    startService(serviceIntent)
                    status.text = "Stato: arresto richiesto"
                } catch (e: Exception) {
                    status.text = "Arresto non riuscito: ${e.javaClass.simpleName}"
                }
            }
        }
        layout.addView(stop, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })

        val note = TextView(this).apply {
            text = "Il carico usa un solo worker CPU e fino a 60 MiB di memoria (basso 20 MiB, medio 35 MiB, alto 60 MiB). I livelli regolano il tempo di lavoro e di pausa; il carico continua finché premi STOP. Se il dispositivo si surriscalda o diventa instabile, interrompi il test."
            setTextColor(0xFF999999.toInt())
            textSize = 12f
        }
        layout.addView(note, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24 })
        setContentView(layout)
    }
}
