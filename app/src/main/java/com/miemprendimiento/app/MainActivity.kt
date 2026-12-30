
package com.miemprendimiento.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.miemprendimiento.app.navigation.AppNavigation
import com.miemprendimiento.app.ui.theme.MiEmprendimientoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MiEmprendimientoTheme {
                AppNavigation()
            }
        }
    }
}
