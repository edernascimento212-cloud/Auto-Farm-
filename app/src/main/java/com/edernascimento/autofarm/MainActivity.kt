package com.edernascimento.autofarm

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 40, 32, 24) }
        root.addView(TextView(this).apply { text = "AUTO FARM • L2 HORYU\n\nProtótipo Android nativo. Configure os botões dentro do jogo antes de iniciar."; textSize = 20f })
        root.addView(Button(this).apply { text = "1. Permitir sobreposição"; setOnClickListener { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) } })
        root.addView(Button(this).apply { text = "2. Ativar serviço de acessibilidade"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        root.addView(Button(this).apply { text = "3. Abrir controles flutuantes"; setOnClickListener { if (Settings.canDrawOverlays(this@MainActivity)) startService(Intent(this@MainActivity, FarmAccessibilityService::class.java).setAction(FarmAccessibilityService.ACTION_SHOW)) } })
        root.addView(TextView(this).apply { text = "A automação de ataque, Vampiric, poções e troca por HP zero depende de calibração e teste no aparelho. Não inicie sem configurar e testar."; textSize = 14f; setPadding(0,24,0,0) })
        setContentView(root)
    }
}
