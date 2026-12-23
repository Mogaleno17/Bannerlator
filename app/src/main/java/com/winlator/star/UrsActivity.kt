package com.winlator.star

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import com.winlator.star.container.ContainerManager

class UrsActivity : Activity() {
    override fun onResume() {
        super.onResume()
        val game = ContainerManager(this).loadShortcuts().firstOrNull { it.name == "URS" }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
        }
        root.addView(TextView(this).apply {
            text = applicationInfo.loadLabel(packageManager)
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        })
        fun button(label: String, action: () -> Unit) =
            root.addView(Button(this).apply { text = label; setOnClickListener { action() } }, 500, -2)

        if (game != null) {
            val sizes = listOf("960x544", "1280x720", "1600x900", "1920x1080")
            val current = game.getExtra("screenSize", game.container.screenSize)
            val choices = if (current in sizes) sizes else listOf(current) + sizes
            val resolution = Spinner(this).apply {
                adapter = ArrayAdapter(this@UrsActivity, android.R.layout.simple_spinner_dropdown_item, choices)
                setSelection(choices.indexOf(current))
                setBackgroundColor(Color.DKGRAY)
            }
            root.addView(resolution, 500, -2)
            button("MAIN") {
                game.putExtra("screenSize", resolution.selectedItem.toString())
                game.saveData()
                startActivity(Intent(this, XServerDisplayActivity::class.java)
                    .putExtra("container_id", game.container.id)
                    .putExtra("shortcut_path", game.file.absolutePath)
                    .putExtra("shortcut_name", game.name))
            }
        }
        button(if (game == null) "SIAPKAN GAME" else "PENGATURAN LANJUTAN") {
            startActivity(Intent(this, MainActivity::class.java))
        }
        setContentView(root)
    }
}
