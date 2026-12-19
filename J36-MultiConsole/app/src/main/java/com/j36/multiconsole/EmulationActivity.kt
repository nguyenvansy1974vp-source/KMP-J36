package com.j36.multiconsole

import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.swordfish.libretrodroid.GLRetroView
import com.swordfish.libretrodroid.GLRetroViewData
import com.swordfish.libretrodroid.ShaderConfig
import java.io.File

/** Libretro player for the bundled NES, SNES, handheld and Sega cores. */
class EmulationActivity : AppCompatActivity() {
    private var retroView: GLRetroView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val source: Uri = intent.data ?: run { finish(); return }
        val system = intent.getStringExtra("system") ?: "NES / Famicom"
        val coreName = when (system) {
            "SNES / Super Famicom" -> "libsnes9x_libretro.so"
            "PlayStation 1" -> "libpcsx_rearmed_libretro.so"
            "Game Boy", "Game Boy Color", "Game Boy Advance" -> "libmgba_libretro.so"
            "Sega Master System", "Genesis / Mega Drive" -> "libgenesis_plus_gx_libretro.so"
            "PC Engine / TurboGrafx-16" -> "libmednafen_pce_fast_libretro.so"
            "CPS1", "CPS2", "CPS3", "Neo Geo MVS / AES", "MAME", "FBNeo" -> "libfbneo_libretro.so"
            else -> "libfceumm_libretro.so"
        }
        val extension = when (system) {
            "SNES / Super Famicom" -> "sfc"
            "PlayStation 1" -> "cue"
            "Game Boy" -> "gb"
            "Game Boy Color" -> "gbc"
            "Game Boy Advance" -> "gba"
            "Sega Master System" -> "sms"
            "Genesis / Mega Drive" -> "md"
            "PC Engine / TurboGrafx-16" -> "pce"
            "CPS1", "CPS2", "CPS3", "Neo Geo MVS / AES", "MAME", "FBNeo" -> "zip"
            else -> "nes"
        }
        val gameFile = File(filesDir, "current_game.$extension")
        try {
            contentResolver.openInputStream(source)?.use { input ->
                gameFile.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IllegalStateException("Không đọc được tệp game")
        } catch (error: Exception) {
            showError("Không mở được tệp game: ${error.message ?: "lỗi đọc tệp"}")
            return
        }

        val data = GLRetroViewData(this).apply {
            coreFilePath = coreName
            gameFilePath = gameFile.absolutePath
            systemDirectory = File(filesDir, "system").apply { mkdirs() }.absolutePath
            savesDirectory = File(filesDir, "saves").apply { mkdirs() }.absolutePath
            shader = ShaderConfig.Default
        }
        try {
            retroView = GLRetroView(this, data)
            lifecycle.addObserver(retroView!!)
            setContentView(FrameLayout(this).apply {
                addView(retroView, FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                ))
            })
        } catch (error: Exception) {
            showError("Không khởi động được lõi $system: ${error.message ?: "lỗi không xác định"}")
        }
    }

    private fun showError(message: String) {
        setContentView(TextView(this).apply { text = message; textSize = 18f })
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        retroView?.sendKeyEvent(event.action, keyCode)
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        retroView?.sendKeyEvent(event.action, keyCode)
        return super.onKeyUp(keyCode, event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        retroView?.let { view ->
            view.sendMotionEvent(GLRetroView.MOTION_SOURCE_DPAD,
                event.getAxisValue(MotionEvent.AXIS_HAT_X),
                event.getAxisValue(MotionEvent.AXIS_HAT_Y), 0)
            view.sendMotionEvent(GLRetroView.MOTION_SOURCE_ANALOG_LEFT,
                event.getAxisValue(MotionEvent.AXIS_X),
                event.getAxisValue(MotionEvent.AXIS_Y), 0)
        }
        return super.onGenericMotionEvent(event)
    }
}
