package com.winlator.star

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.*
import com.winlator.star.container.ContainerManager
import com.winlator.star.core.WinePath
import com.winlator.star.inputcontrols.InputControlsManager
import android.preference.PreferenceManager
import java.io.File

class UrsActivity : Activity() {
    override fun onResume() {
        super.onResume()
        val game = ContainerManager(this).loadShortcuts().firstOrNull { it.name == "URS" }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
        }
        val title = TextView(this).apply {
            text = applicationInfo.loadLabel(packageManager)
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }
        root.addView(title)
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
                keepTouchControls(game)
                game.saveData()
                startActivity(Intent(this, XServerDisplayActivity::class.java)
                    .putExtra("container_id", game.container.id)
                    .putExtra("shortcut_path", game.file.absolutePath)
                    .putExtra("shortcut_name", game.name))
            }
        }
        val container = game?.container ?: ContainerManager(this).containers.firstOrNull()
        if (container != null) {
            val exeName = getString(R.string.urs_exe_name).ifEmpty { ".exe" }
            val pick = { browse(Environment.getExternalStorageDirectory()) { saveGame(container, it) } }
            // Satu APK satu game: tombol hanya muncul sebelum game dipilih.
            if (game == null) button("PILIH GAME ($exeName)") { pick() }
            // Jika folder game dipindah: tekan lama judul untuk memilih ulang.
            else title.setOnLongClickListener { pick(); true }
        }
        button(if (container == null) "SIAPKAN CONTAINER" else "PENGATURAN LANJUTAN") {
            startActivity(Intent(this, MainActivity::class.java))
        }
        setContentView(root)
    }

    private fun keepTouchControls(game: com.winlator.star.container.Shortcut) {
        game.putExtra("autoHideControlsOnPad", "0")
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val edit = prefs.edit()
            .putBoolean("touchscreen_timeout_enabled", false)
            .putBoolean("show_touchscreen_controls_enabled", true)
        // Belum ada layout yang dipilih: pakai "Virtual Gamepad" bawaan.
        if (prefs.getInt("selected_profile_index", -1) < 0 &&
            !prefs.getBoolean("smart_default_touch_optout", false)) {
            val index = InputControlsManager(this).getProfiles()
                .indexOfFirst { it.name.equals("Virtual Gamepad", true) }
            if (index >= 0) edit.putInt("selected_profile_index", index)
        }
        edit.apply()
    }

    private fun browse(dir: File, picked: (File) -> Unit) {
        val files = dir.listFiles()
        if (files == null) {
            Toast.makeText(this, "Folder tidak bisa dibaca. Beri izin penyimpanan dulu.", Toast.LENGTH_LONG).show()
            return
        }
        val items = files.filter { it.isDirectory || it.extension.equals("exe", true) }
            .sortedWith(compareBy<File>({ !it.isDirectory }, { it.name.lowercase() }))
        val top = dir == Environment.getExternalStorageDirectory()
        val labels = (if (top) emptyList() else listOf("..")) +
            items.map { if (it.isDirectory) it.name + "/" else it.name }
        AlertDialog.Builder(this)
            .setTitle(dir.name)
            .setItems(labels.toTypedArray()) { _, i ->
                val index = if (top) i else i - 1
                if (index < 0) browse(dir.parentFile!!, picked)
                else if (items[index].isDirectory) browse(items[index], picked)
                else picked(items[index])
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveGame(container: com.winlator.star.container.Container, exe: File) {
        try {
            val path = WinePath.escapeForExec(WinePath.resolveWindowsPath(container, exe.absolutePath))
            val dir = container.getDesktopDir().apply { mkdirs() }
            val file = File(dir, "URS.desktop")
            // Ganti EXE saja, pengaturan shortcut yang sudah ada tetap dipakai.
            val text = if (file.isFile) {
                file.readLines().joinToString("\n", postfix = "\n") {
                    if (it.startsWith("Exec=")) "Exec=wine $path" else it
                }
            } else {
                "[Desktop Entry]\nName=URS\nExec=wine $path\nIcon=URS\n" +
                    "Type=Application\nStartupWMClass=explorer\n\n[Extra Data]\nstoreSource=custom\n"
            }
            file.writeText(text)
            recreate()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menyimpan game: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
