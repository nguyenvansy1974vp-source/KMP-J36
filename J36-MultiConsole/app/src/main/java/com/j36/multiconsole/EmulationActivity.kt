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

/**
 * NES preview player. Requires libfceumm_libretro.so in jniLibs for the
 * device ABI. The user supplies the game file; no ROMs are bundled.
 */
class EmulationActivity : AppCompatActivity() {
    private var retroView: GLRetroView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val source: Uri = intent.data ?: run {
            finish()
            return
        }

        val gameFile = File(filesDir, "current_nes_game.nes")
        try {
            contentResolver.openInputStream(source)?.use { input ->
                gameFile.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IllegalStateException("Không đọc được tệp game")
        } catch (error: Exception) {
            setContentView(TextView(this).apply {
                text = "Không mở được tệp game: ${error.message ?: "lỗi đọc tệp"}"
                textSize = 18f
            })
            return
        }

        val data = GLRetroViewData(this).apply {
            coreFilePath = "libfceumm_libretro.so"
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
            setContentView(TextView(this).apply {
                text = "Chưa khởi động được lõi NES: ${error.message ?: "lỗi không xác định"}"
                textSize = 18f
            })
        }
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
        val view = retroView
        if (view != null) {
            view.sendMotionEvent(
                GLRetroView.MOTION_SOURCE_DPAD,
                event.getAxisValue(MotionEvent.AXIS_HAT_X),
                event.getAxisValue(MotionEvent.AXIS_HAT_Y),
                0
            )
            view.sendMotionEvent(
                GLRetroView.MOTION_SOURCE_ANALOG_LEFT,
                event.getAxisValue(MotionEvent.AXIS_X),
                event.getAxisValue(MotionEvent.AXIS_Y),
                0
            )
        }
        return super.onGenericMotionEvent(event)
    }
}
