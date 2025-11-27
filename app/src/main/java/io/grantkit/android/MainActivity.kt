package io.grantkit.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.status.SessionStatus
import io.grantkit.android.data.SupabaseManager
import io.grantkit.android.navigation.AppNavGraph
import io.grantkit.android.ui.auth.LoginScreen
import io.grantkit.android.ui.theme.GrantKitTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle OAuth deep link callback
        SupabaseManager.client.handleDeeplinks(intent)

        setContent {
            GrantKitTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GrantKitApp()
                }
            }
        }
    }
}

@Composable
fun GrantKitApp() {
    val scope = rememberCoroutineScope()
    val sessionStatus by SupabaseManager.sessionStatus.collectAsState(initial = SessionStatus.LoadingFromStorage)
    val navController = rememberNavController()

    when (sessionStatus) {
        is SessionStatus.LoadingFromStorage -> {
            // Show loading or splash screen
        }
        is SessionStatus.Authenticated -> {
            // Check if email ends with @policyengine.org
            val email = SupabaseManager.userEmail
            if (email != null && email.endsWith("@policyengine.org")) {
                AppNavGraph(
                    navController = navController,
                    onSignOut = {
                        scope.launch {
                            SupabaseManager.signOut()
                        }
                    }
                )
            } else {
                // Non-PolicyEngine users - sign them out
                LaunchedEffect(Unit) {
                    SupabaseManager.signOut()
                }
            }
        }
        else -> {
            LoginScreen()
        }
    }
}
