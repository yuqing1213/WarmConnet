package com.example.warmconnet

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.warmconnet.ui.navigation.NavGraph
import com.example.warmconnet.ui.navigation.Screen
import com.example.warmconnet.ui.theme.WarmConnectTheme
import com.example.warmconnet.ui.viewmodel.DirectionGuideViewModel
import com.example.warmconnet.ui.viewmodel.FamilyHelpViewModel
import com.example.warmconnet.ui.viewmodel.HospitalViewModel
import com.example.warmconnet.ui.viewmodel.LearningViewModel
import com.example.warmconnet.ui.viewmodel.MainViewModel
import com.example.warmconnet.ui.viewmodel.ScamViewModel
import com.example.warmconnet.ui.viewmodel.TaxiViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val scamViewModel: ScamViewModel by viewModels()
    private val hospitalViewModel: HospitalViewModel by viewModels()
    private val taxiViewModel: TaxiViewModel by viewModels()
    private val learningViewModel: LearningViewModel by viewModels()
    private val familyHelpViewModel: FamilyHelpViewModel by viewModels()
    private val directionGuideViewModel: DirectionGuideViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val userProfile by mainViewModel.userProfile.collectAsState()
            val navController = rememberNavController()

            LaunchedEffect(intent) {
                handleSharedIntent(intent) { sharedText ->
                    scamViewModel.handleSharedText(sharedText)
                    navController.navigate(Screen.ScamCheck.route)
                }
            }

            WarmConnectTheme(
                darkTheme = userProfile.isDarkTheme,
                fontSizeScale = userProfile.fontSizeScale
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavGraph(
                        mainViewModel = mainViewModel,
                        scamViewModel = scamViewModel,
                        hospitalViewModel = hospitalViewModel,
                        taxiViewModel = taxiViewModel,
                        learningViewModel = learningViewModel,
                        familyHelpViewModel = familyHelpViewModel,
                        directionGuideViewModel = directionGuideViewModel,
                        navController = navController
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedIntent(intent) { sharedText ->
            scamViewModel.handleSharedText(sharedText)
        }
    }

    private fun handleSharedIntent(intent: Intent?, onSharedTextReceived: (String) -> Unit) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                onSharedTextReceived(sharedText)
            }
        }
    }
}