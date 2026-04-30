package com.littlebridge.tossacoin.ui.components

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.littlebridge.tossacoin.R
import com.littlebridge.tossacoin.utils.AppUpdateManagerHelper
import com.littlebridge.tossacoin.utils.getAppVersion
import com.littlebridge.tossacoin.utils.openCustomTab
import com.littlebridge.tossacoin.viewmodel.MainViewModel
import kotlinx.coroutines.launch


@Composable
fun AppDrawerContent(
    items: List<DrawerItem>,
    isLandscape: Boolean = false,
    selectedItemId: MainViewModel.DrawerItems?,
    onItemClick: (DrawerItem) -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current?:context as Activity
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val updateHelper = remember {
        AppUpdateManagerHelper(activity)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        DrawerHeader()

        Spacer(Modifier.height(8.dp))

        if(isLandscape) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items) { item ->
                    DrawerItemRow(
                        item = item,
                        selected = item.id == selectedItemId,
                        onClick = { clicked ->
                            if (clicked.isLive) {
                                onItemClick(clicked)
                            }
                        }
                    )
                }
            }
        }else{
            Column (modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())){
                items.forEach { item ->
                    DrawerItemRow(
                        item = item,
                        selected = item.id == selectedItemId,
                        onClick = { clicked ->
                            if (clicked.isLive) {
                                onItemClick(clicked)
                            }
                        }
                    )
                }
            }
        }
        DrawerFooter(
            isLandscape =isLandscape,
            onCheckForUpdate = {
                updateHelper.checkForUpdate {
                    scope.launch {
                        snackbarHostState.showSnackbar("You're already on the latest version")
                    }
                }
            }
        )
    }
}
@Composable
fun DrawerItemRow(
    item: DrawerItem,
    selected: Boolean,
    onClick: (DrawerItem) -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            else -> Color.Transparent
        },
        label = "drawer_item_bg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable(
                enabled = item.isLive,
                onClick = { onClick(item) }
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = if (item.isLive)
                MaterialTheme.colorScheme.onSurface
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier
            .weight(1f)
            .padding(vertical = if (!item.isLive) 0.dp else 10.dp),
            verticalArrangement = Arrangement.Center,
            ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )

            Spacer(Modifier.height(4.dp))

            if (!item.isLive)
            Box(
                modifier = Modifier.height(20.dp) // 👈 fixed reserved height
            ) {
                    ComingSoonChip()
            }
        }


        if (selected) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
fun ComingSoonChip() {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "Coming soon",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DrawerHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = "",
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Toss a Coin",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Make quick decisions effortlessly",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        Divider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun DrawerFooter(
    modifier: Modifier = Modifier,
    isLandscape :Boolean,
    onCheckForUpdate: () -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        getAppVersion(context)
    }

    if(isLandscape){
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(Modifier.height(12.dp))
            Row() {
                Column {
                    Text(
                        text = "Toss a Coin",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "Version $version",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))

                FooterActionRow(
                    icon = Icons.Default.Info,
                    text = "Privacy Policy",
                    onClick = {
                        openCustomTab(
                            context,
                            "https://priyanshup20.github.io/privacy-policies/policies/toss-a-coin.html"
                        )
                    }
                )
            }
        }
    }else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Toss a Coin",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Version $version",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            FooterActionRow(
                icon = Icons.Default.Info,
                text = "Privacy Policy",
                onClick = {
                    openCustomTab(
                        context,
                        "https://priyanshup20.github.io/privacy-policies/policies/toss-a-coin.html"
                    )
                }
            )
        }
    }
}

@Composable
fun FooterActionRow(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = Color.Green.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Green.copy(alpha = 0.5f)
        )
    }
}

data class DrawerItem(
    val id: MainViewModel.DrawerItems,
    val title: String,
    val icon: ImageVector,
    val isLive: Boolean = true
)


