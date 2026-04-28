package ni.edu.uam.mindfulapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import ni.edu.uam.mindfulapp.navigation.AppNavigation
import ni.edu.uam.mindfulapp.ui.theme.MindfulTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()
        setContent {
            MindfulTheme {
                AppNavigation()
            }
        }
    }
}
