package com.repairo.user

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.repairo.user.data.local.UserPreferences
import com.repairo.user.ui.navigation.NavGraph
import com.repairo.user.ui.navigation.StartDestination
import com.repairo.user.ui.theme.RepairTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
            val token = userPreferences.jwtToken.first()
            val role = userPreferences.userRole.first()
            val status = userPreferences.userStatus.first()

            val startDestination = when {
                // Token nahi hai → RoleSelection
                token.isNullOrBlank() -> StartDestination.ROLE_SELECTION
                // Token hai + SHOP + PENDING → PendingApproval
                role == "SHOP" && status == "PENDING" -> StartDestination.PENDING
                // Token hai → Home
                else -> StartDestination.HOME
            }

            setContent {
                RepairTheme {
                    NavGraph(startDestination = startDestination)
                }
            }
        }
    }
}