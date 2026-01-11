package com.littlebridge.tossacoin

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.tossacoin.ui.components.AppDrawerContent
import com.littlebridge.tossacoin.ui.components.DrawerItem
import com.littlebridge.tossacoin.ui.theme.TossACoinTheme
import com.littlebridge.tossacoin.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    val viewmodel: MainViewModel by viewModels();
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val drawerItems = listOf(
            DrawerItem(
                id = "home",
                title = "Home",
                icon = Icons.Default.Home,
                isLive = true
            ),
            DrawerItem(
                id = "history",
                title = "History",
                icon = Icons.Default.DateRange,
                isLive = false // coming soon
            )
        )


        enableEdgeToEdge()
        setContent {
            TossACoinTheme {
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val isLandscape =
                    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    scrimColor = Color.Black.copy(alpha = 0.5f),
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerState = drawerState,
                            modifier = Modifier.fillMaxWidth(0.65f),
                            drawerShape = RoundedCornerShape(
                                topEnd = 20.dp,
                                bottomEnd = 20.dp
                            ),
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {

                            AppDrawerContent(
                                items = drawerItems,
                                isLandscape = isLandscape,
                                selectedItemId = "home",
                                onItemClick = { item ->
                                    scope.launch { drawerState.close() }
                                    // handle navigation here
                                }
                            )
                        }

                    }
                ) {
                    // Main screen content
                    Scaffold(modifier =
                        Modifier.fillMaxSize()
                    ) { innerPadding ->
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
                                        color = Color.Black.copy(alpha = 0.5f),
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
                                        scope = scope
                                        )
                                }else{
                                    VerticalView(
                                        viewmodel = viewmodel,
                                        drawerState = drawerState,
                                        scope = scope
                                    )
                                }
                            }
                        }

                    }
                }



            }
        }
    }
}


@Composable
fun VerticalView(
    modifier: Modifier = Modifier,
    viewmodel: MainViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope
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
                tint = Color.White,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Coin(viewModel = viewmodel)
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
                        containerColor = Color.White.copy(alpha = 0.5f),
                        contentColor = Color.Black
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
            onClick = { viewmodel.startToss() },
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
    scope: CoroutineScope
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
                }.align(Alignment.Top),
            tint = Color.White,
        )
        // LEFT: Coin
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Coin(viewModel = viewmodel)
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
                            containerColor = Color.White.copy(alpha = 0.5f),
                            contentColor = Color.Black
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
                onClick = { viewmodel.startToss() },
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
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}



