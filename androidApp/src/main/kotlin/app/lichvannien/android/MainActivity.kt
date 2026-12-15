package app.lichvannien.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.lichvannien.LichVanNienApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val launchConvert = intent?.action == ACTION_CONVERT
        setContent { LichVanNienApp(initialLaunchConvert = launchConvert) }
    }

    companion object {
        const val ACTION_CONVERT = "app.lichvannien.action.CONVERT"
    }
}
