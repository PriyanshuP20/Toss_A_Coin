package com.littlebridge.tossacoin.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.littlebridge.tossacoin.R
import com.littlebridge.tossacoin.ui.settings.SettingsState
import com.littlebridge.tossacoin.utils.SoundPlayer
import com.littlebridge.tossacoin.utils.VibrationEffectStyle
import com.littlebridge.tossacoin.utils.triggerVibration
import com.littlebridge.tossacoin.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun TossScreen(
    innerPadding: PaddingValues = PaddingValues(),
    isLandscape: Boolean = false,
    viewmodel: MainViewModel,
    drawerState: DrawerState,
    settingState : SettingsState
){
    val scope = rememberCoroutineScope()

    Box(){
        Image(
            painter = painterResource(R.drawable.bg_home),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    blendMode = BlendMode.SrcOver,
                ),
            contentDescription = "background",
            contentScale = ContentScale.Crop,

            )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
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
            if(isLandscape){
                HorizontalView(
                    viewmodel = viewmodel,
                    drawerState = drawerState,
                    scope = scope,
                    settingState = settingState
                )
            }else{
                VerticalView(
                    viewmodel = viewmodel,
                    drawerState = drawerState,
                    scope = scope,
                    settingState = settingState
                )
            }
        }
    }
}


@Composable
fun VerticalView(
    modifier: Modifier = Modifier,
    viewmodel: MainViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope,
    settingState : SettingsState
){
    Column (
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "menu",
                modifier = Modifier
                    .size(32.dp)
                    .clickable {
                        scope.launch { drawerState.open() }
                    },
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Box(modifier=Modifier.clickable{
            viewmodel.startToss()
        }) {
            Coin(viewModel = viewmodel, settingState)
        }
        Spacer(modifier = Modifier.weight(1f))
        TossStats(viewModel = viewmodel)
        AnimatedVisibility(
            visible = viewmodel.tossCount > 0,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewmodel.clearStats() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .wrapContentSize(),
                    enabled = !viewmodel.isTossing,

                    ) {
                    Text(
                        text = "Reset Count",
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewmodel.startToss()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !viewmodel.isTossing,

            ) {
            Text(
                text = if (viewmodel.tossCount > 0) "TOSS AGAIN" else "TOSS COIN",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HorizontalView(
    modifier: Modifier = Modifier,
    viewmodel: MainViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope,
    settingState : SettingsState
) {
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "menu",
            modifier = Modifier
                .size(32.dp)
                .clickable {
                    scope.launch { drawerState.open() }
                }
                .align(Alignment.Top),
            tint = MaterialTheme.colorScheme.onBackground,
        )
        // LEFT: Coin
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable {
                    viewmodel.startToss()
                },
            contentAlignment = Alignment.Center
        ) {
            Coin(viewModel = viewmodel, settingState)
        }

        // RIGHT: Stats + Buttons
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            TossStats(viewModel = viewmodel)

            AnimatedVisibility(
                visible = viewmodel.tossCount > 0,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewmodel.clearStats() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        enabled = !viewmodel.isTossing
                    ) {
                        Text(
                            text = "Reset Count",
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewmodel.startToss()},
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(56.dp),
                enabled = !viewmodel.isTossing
            ) {
                Text(
                    text = if (viewmodel.tossCount > 0) "TOSS AGAIN" else "TOSS COIN",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun Coin(viewModel: MainViewModel,settings: SettingsState) {

    val rotation = remember { Animatable(0f) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val playTickIfEnabled = {
        if (settings.soundEnabled) {
            SoundPlayer.playTick()
        }
    }

    val playLandIfEnabled = {
        if (settings.soundEnabled) {
            SoundPlayer.playLand()
        }
    }

    val vibrateIfEnabled: (VibrationEffectStyle) -> Unit = { style ->
        if (settings.vibrationEnabled) {
            triggerVibration(context, style)
        }
    }


    // Init sounds once
    DisposableEffect(Unit) {
        SoundPlayer.init(context)
        onDispose {
            SoundPlayer.stopAll()
            SoundPlayer.release()
        }
    }

    // 🔴 Lifecycle aware stop
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    SoundPlayer.stopAll()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    LaunchedEffect(viewModel.isTossing) {
        if (viewModel.isTossing) {
            launch {
                repeat(10) {
                    vibrateIfEnabled(VibrationEffectStyle.TICK)
                    delay(120)
                }
            }
            playTickIfEnabled()
            rotation.animateTo(
                targetValue = 1440f,
                animationSpec = tween(1000)
            )
            rotation.animateTo(
                targetValue = 0f,
                animationSpec = tween(200)
            )
            vibrateIfEnabled(VibrationEffectStyle.HEAVY)
            playLandIfEnabled()
            viewModel.finishToss(context)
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
@Composable
fun TossStats(viewModel: MainViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {

        StatItem(
            label = "HEADS",
            value = viewModel.headsCount,
            emoji = "👑"
        )

        StatItem(
            label = "TAILS",
            value = viewModel.tailsCount,
            emoji = "🦅"
        )

        StatItem(
            label = "TOTAL",
            value = viewModel.tossCount,
            emoji = "🪙"
        )
    }
}

@Composable
private fun StatItem(
    label: String,
    value: Int,
    emoji: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 22.sp)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}