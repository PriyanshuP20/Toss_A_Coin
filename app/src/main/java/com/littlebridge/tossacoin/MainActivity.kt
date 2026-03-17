package com.littlebridge.tossacoin

import com.littlebridge.tossacoin.viewmodel.MainViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.tossacoin.ui.theme.TossACoinTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.tossacoin.data.ThemeMode
import com.littlebridge.tossacoin.data.ThemePreferences
import com.littlebridge.tossacoin.ui.SettingsScreen

enum class Screen { HOME, SETTINGS }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themePreferences = remember { ThemePreferences(context) }
            val themeMode by themePreferences.themeModeFlow.collectAsState()
            
            var currentScreen by remember { mutableStateOf(Screen.HOME) }

            TossACoinTheme(themeMode = themeMode) {
                if (currentScreen == Screen.HOME) {
                    HomeScreen(
                        onNavigateToSettings = { currentScreen = Screen.SETTINGS }
                    )
                } else {
                    SettingsScreen(
                        themePreferences = themePreferences,
                        onNavigateBack = { currentScreen = Screen.HOME }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Box(){
            Image(
                painter = painterResource(R.drawable.bg_home),
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer(
                        blendMode = BlendMode.SrcOver,
                    ),
                contentDescription = "background",
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(color = Color.Black.copy(alpha = 0.5f),
                )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Toss a Coin",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.weight(1f))

                Coin(viewModel = viewModel)
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.startToss() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "TOSS COIN",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun Coin(viewModel: MainViewModel) {

    val rotation = remember { Animatable(0f) }

    LaunchedEffect(viewModel.isTossing) {
        if (viewModel.isTossing) {

            // Phase 1: spin
            rotation.animateTo(
                targetValue = 1440f,
                animationSpec = tween(1000)
            )

            // Phase 2: settle
            rotation.animateTo(
                targetValue = 0f,
                animationSpec = tween(200)
            )

            // Reveal final result only now
            viewModel.finishToss()
        }
    }

    // 🔥 Single source of truth for icon + text
    LaunchedEffect(rotation.value, viewModel.isTossing) {
        if (viewModel.isTossing) {
            viewModel.updateFaceForRotation(rotation.value)
        }
    }

    val icon = if (viewModel.currentFace == "Heads") "👑" else "🦅"

    Box(
        modifier = Modifier
            .size(170.dp)
            .graphicsLayer {
                rotationY = rotation.value
                cameraDistance = 12 * density
            }
            .shadow(16.dp, CircleShape)
            .background(
                brush = Brush.radialGradient(
                    listOf(
                        Color(0xFFFFF3C0),
                        Color(0xFFFFD54F),
                        Color(0xFFF9A825),
                        Color(0xFF6B3E00)
                    )
                ),
                shape = CircleShape
            )
            .border(3.dp, Color(0xFF8D6E00), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text(
                text = icon,
                fontSize = 48.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = viewModel.currentFace.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723),
                letterSpacing = 1.sp
            )
        }
    }
}




