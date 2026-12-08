package com.swipeclean.app

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.key

private val Ink = Color(0xFF101513)
private val Panel = Color(0xFF1A211E)
private val Mint = Color(0xFFB8F36B)
private val Muted = Color(0xFF9AA59E)
private val Rose = Color(0xFFFF8B88)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Ink,
                    surface = Panel,
                    primary = Mint,
                    onPrimary = Ink,
                    onBackground = Color(0xFFF4F7F2),
                    onSurface = Color(0xFFF4F7F2),
                ),
            ) {
                SwipeCleanApp()
            }
        }
    }
}

@Composable
private fun SwipeCleanApp() {
    val context = LocalContext.current
    val media = remember { mutableStateListOf<MediaAsset>() }
    val discardQueue = remember { mutableStateListOf<MediaAsset>() }
    var permissionsGranted by remember { mutableStateOf(hasMediaPermission(context)) }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var currentIndex by remember { mutableStateOf(0) }
    var showingReview by remember { mutableStateOf(false) }
    var showingSupport by remember { mutableStateOf(false) }
    var weeklyRemindersEnabled by remember {
        mutableStateOf(ReminderScheduler.areRemindersEnabled(context))
    }
    var supportNotice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun refreshMedia() {
        isLoading = true
        loadError = null
        scope.launch {
            try {
                val loaded = withContext(Dispatchers.IO) {
                    MediaRepository.loadRecentMedia(
                        contentResolver = context.contentResolver,
                        canReadImages = canReadImages(context),
                        canReadVideos = canReadVideos(context),
                    )
                }
                media.clear()
                media.addAll(loaded)
                currentIndex = 0
                permissionsGranted = true
            } catch (error: SecurityException) {
                permissionsGranted = hasMediaPermission(context)
                loadError = "Android didn’t grant access to your media. Check the permission and try again."
            } catch (error: IllegalStateException) {
                loadError = error.message ?: "Couldn’t read your media library."
            } finally {
                isLoading = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        permissionsGranted = hasMediaPermission(context)
        if (permissionsGranted) refreshMedia()
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            ReminderScheduler.enableWeeklyReminder(context)
            weeklyRemindersEnabled = true
            supportNotice = "Weekly reminders are on. You can turn them off here anytime."
        } else {
            weeklyRemindersEnabled = false
            supportNotice = "Notifications are off. Allow them in Android settings to enable reminders."
        }
    }
    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val currentUri = media.getOrNull(currentIndex)?.uri
            val deletedUris = discardQueue.map(MediaAsset::uri).toSet()
            media.removeAll { it.uri in deletedUris }
            discardQueue.clear()
            val updatedIndex = currentUri?.let { uri ->
                media.indexOfFirst { it.uri == uri }.takeIf { it >= 0 }
            }
            currentIndex = when {
                currentUri == null -> media.size
                updatedIndex != null -> updatedIndex
                else -> currentIndex.coerceAtMost(media.size)
            }
            notice = "Android completed the deletion request."
            showingReview = false
        } else {
            notice = "Nothing was deleted. Your selections are still here."
        }
    }

    LaunchedEffect(Unit) {
        permissionsGranted = hasMediaPermission(context)
        if (permissionsGranted) refreshMedia()
    }

    fun setWeeklyRemindersEnabled(enabled: Boolean) {
        if (!enabled) {
            ReminderScheduler.disableReminder(context)
            weeklyRemindersEnabled = false
            supportNotice = "Weekly reminders are off."
        } else if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            ReminderScheduler.enableWeeklyReminder(context)
            weeklyRemindersEnabled = true
            supportNotice = "Weekly reminders are on. You can turn them off here anytime."
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        when {
            showingReview -> ReviewScreen(
                items = discardQueue,
                notice = notice,
                onBack = { showingReview = false },
                onRemove = { item -> discardQueue.remove(item) },
                onDelete = {
                    if (discardQueue.isNotEmpty()) {
                        try {
                            val request = IntentSenderRequest.Builder(
                                MediaStore.createDeleteRequest(
                                    context.contentResolver,
                                    discardQueue.map(MediaAsset::uri),
                                ).intentSender,
                            ).build()
                            deleteLauncher.launch(request)
                        } catch (error: SecurityException) {
                            notice = "Android no longer grants access to one or more files. Rescan and review again."
                        } catch (error: IllegalArgumentException) {
                            notice = "One or more selected items are no longer available. Rescan your media."
                        }
                    }
                },
            )
            showingSupport -> SupportScreen(
                remindersEnabled = weeklyRemindersEnabled,
                notice = supportNotice,
                onBack = { showingSupport = false },
                onToggleReminders = ::setWeeklyRemindersEnabled,
                onDismissNotice = { supportNotice = null },
                onLinkError = { message -> supportNotice = message },
            )
            !permissionsGranted -> PermissionScreen(
                onRequest = {
                    permissionLauncher.launch(mediaPermissions())
                },
            )
            isLoading -> LoadingScreen()
            loadError != null -> ErrorScreen(
                message = loadError.orEmpty(),
                onRetry = ::refreshMedia,
            )
            else -> HomeScreen(
                media = media,
                index = currentIndex,
                queued = discardQueue,
                notice = notice,
                onDismissNotice = { notice = null },
                onKeep = {
                    currentIndex = (currentIndex + 1).coerceAtMost(media.size)
                    notice = "Kept. Your original stays on your phone."
                },
                onQueueDelete = { item ->
                    if (discardQueue.none { it.uri == item.uri }) discardQueue.add(item)
                    currentIndex = (currentIndex + 1).coerceAtMost(media.size)
                    notice = "Added to review. Nothing has been deleted."
                },
                onOpenReview = { showingReview = true },
                onOpenSupport = { showingSupport = true },
                onRescan = ::refreshMedia,
            )
        }
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        BrandMark()
        Spacer(Modifier.height(36.dp))
        Text("A little more\nroom to breathe.", fontSize = 38.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text(
            "Review photos and videos one at a time. You decide what stays—and nothing is deleted without a final Android confirmation.",
            color = Muted,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        )
        Spacer(Modifier.height(26.dp))
        PrivacyNote()
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onRequest,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink),
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Choose media access", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeScreen(
    media: List<MediaAsset>,
    index: Int,
    queued: List<MediaAsset>,
    notice: String?,
    onDismissNotice: () -> Unit,
    onKeep: () -> Unit,
    onQueueDelete: (MediaAsset) -> Unit,
    onOpenReview: () -> Unit,
    onOpenSupport: () -> Unit,
    onRescan: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark()
            Spacer(Modifier.weight(1f))
            if (queued.isNotEmpty()) {
                TextButton(onClick = onOpenReview) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Rose)
                    Text("${queued.size}", color = Color.White)
                }
            }
            IconButton(onClick = onOpenSupport) {
                Icon(Icons.Default.FavoriteBorder, contentDescription = "Support Swipe Clean", tint = Mint)
            }
            IconButton(onClick = onRescan) {
                Icon(Icons.Default.Image, contentDescription = "Rescan media", tint = Muted)
            }
        }

        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Your camera roll", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (media.isEmpty()) "Nothing to review yet" else "${(index + 1).coerceAtMost(media.size)} of ${media.size} recent items",
                    color = Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 5.dp),
                )
            }
            Icon(Icons.Default.Swipe, contentDescription = null, tint = Mint, modifier = Modifier.size(26.dp))
        }

        Spacer(Modifier.height(18.dp))
        if (notice != null) {
            NoticeBar(notice = notice, onDismiss = onDismissNotice)
            Spacer(Modifier.height(12.dp))
        }

        if (media.isEmpty() || index >= media.size) {
            EmptyReviewState(
                hasItems = media.isNotEmpty(),
                queuedCount = queued.size,
                onOpenReview = onOpenReview,
                onRescan = onRescan,
                modifier = Modifier.weight(1f),
            )
        } else {
            val asset = media[index]
            key(asset.uri.toString()) {
                SwipeMediaCard(
                    asset = asset,
                    onKeep = { onKeep() },
                    onDelete = { onQueueDelete(asset) },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActionButton(
                    label = "Review delete",
                    icon = Icons.Default.Close,
                    tint = Rose,
                    modifier = Modifier.weight(1f),
                    onClick = { onQueueDelete(asset) },
                )
                ActionButton(
                    label = "Keep",
                    icon = Icons.Default.Check,
                    tint = Mint,
                    modifier = Modifier.weight(1f),
                    onClick = onKeep,
                )
            }
        }
    }
}

@Composable
private fun SupportScreen(
    remindersEnabled: Boolean,
    notice: String?,
    onBack: () -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onDismissNotice: () -> Unit,
    onLinkError: (String) -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Support Swipe Clean", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }

        BrandMark()
        Spacer(Modifier.height(20.dp))
        Text("Free. Ad-free. Made for your phone.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            "If Swipe Clean is useful, you can follow the project or connect with its developer. No payment or account is required.",
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
        )

        OutlinedButton(
            onClick = {
                openExternalLink(
                    context,
                    "https://github.com/ShlokDesai2210/swipe-clean-android",
                    onLinkError,
                )
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Mint)
            Spacer(Modifier.width(10.dp))
            Text("View the project on GitHub", color = Color.White)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = {
                openExternalLink(
                    context,
                    "https://www.linkedin.com/in/shlokdesai2210/",
                    onLinkError,
                )
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Mint)
            Spacer(Modifier.width(10.dp))
            Text("Connect on LinkedIn", color = Color.White)
        }

        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Panel)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.NotificationsActive,
                contentDescription = null,
                tint = Mint,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text("Weekly cleanup reminder", fontWeight = FontWeight.SemiBold)
                Text(
                    "Optional, on this device, and easy to turn off. Never based on how often you open the app.",
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Switch(
                checked = remindersEnabled,
                onCheckedChange = onToggleReminders,
            )
        }

        if (notice != null) {
            Spacer(Modifier.height(12.dp))
            NoticeBar(notice = notice, onDismiss = onDismissNotice)
        }

        Text(
            "Reminders are scheduled locally. Swipe Clean does not send your usage data to a server.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
        )
    }
}

private fun openExternalLink(context: Context, url: String, onFailure: (String) -> Unit) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (error: ActivityNotFoundException) {
        onFailure("No browser app is available to open this link.")
    }
}

@Composable
private fun SwipeMediaCard(
    asset: MediaAsset,
    onKeep: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragX by remember(asset.uri) { mutableFloatStateOf(0f) }
    val animatedX by animateFloatAsState(dragX, label = "card drag")
    val threshold = with(LocalDensity.current) { 105.dp.toPx() }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = animatedX
                rotationZ = animatedX / 42f
            }
            .pointerInput(asset.uri) {
                detectDragGestures(
                    onDragEnd = {
                        when {
                            dragX > threshold -> onKeep()
                            dragX < -threshold -> onDelete()
                        }
                        dragX = 0f
                    },
                    onDragCancel = { dragX = 0f },
                ) { change, amount ->
                    change.consume()
                    dragX += amount.x
                }
            },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
    ) {
        Box(Modifier.fillMaxSize()) {
            if (asset.isVideo) {
                VideoThumbnail(asset.uri, Modifier.fillMaxSize(), 72.dp)
            } else {
                AsyncImage(
                    model = asset.uri,
                    contentDescription = asset.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            val stamp = when {
                dragX > 18f -> "KEEP"
                dragX < -18f -> "REVIEW DELETE"
                else -> null
            }
            if (stamp != null) {
                Text(
                    stamp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(18.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (dragX > 0) Mint else Rose)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Ink,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(18.dp),
            ) {
                Text(
                    asset.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "${if (asset.isVideo) "VIDEO" else "PHOTO"}  ·  ${formatBytes(asset.sizeBytes)}  ·  ${formatDate(asset.dateAddedMillis)}",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun ReviewScreen(
    items: List<MediaAsset>,
    notice: String?,
    onBack: () -> Unit,
    onRemove: (MediaAsset) -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("Your review", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Nothing is deleted until you confirm.", color = Muted, fontSize = 13.sp)
            }
        }
        if (notice != null) {
            NoticeBar(notice = notice, onDismiss = {})
            Spacer(Modifier.height(10.dp))
        }
        if (items.isEmpty()) {
            EmptyReviewState(
                hasItems = false,
                queuedCount = 0,
                onOpenReview = onBack,
                onRescan = onBack,
                modifier = Modifier.weight(1f),
            )
        } else {
            Text(
                "${items.size} item${if (items.size == 1) "" else "s"} · ${formatBytes(items.sumOf(MediaAsset::sizeBytes))} potentially freed",
                color = Mint,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items, key = { it.uri.toString() }) { asset ->
                    ReviewRow(asset = asset, onRemove = { onRemove(asset) })
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = items.isNotEmpty(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Rose, contentColor = Ink),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Continue to Android confirmation", fontWeight = FontWeight.Bold)
            }
            Text(
                "Android will show one more confirmation before removing these files.",
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp, bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun ReviewRow(asset: MediaAsset, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Panel)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (asset.isVideo) {
            VideoThumbnail(asset.uri, Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)), 24.dp)
        } else {
            AsyncImage(
                model = asset.uri,
                contentDescription = null,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(asset.name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            Text(formatBytes(asset.sizeBytes), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, contentDescription = "Remove from deletion review", tint = Muted)
        }
    }
}

@Composable
private fun VideoThumbnail(uri: android.net.Uri, modifier: Modifier, iconSize: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    var previewUnavailable by remember(uri) { mutableStateOf(false) }
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = uri) {
        try {
            value = withContext(Dispatchers.IO) {
                context.contentResolver.loadThumbnail(uri, Size(720, 720), null)
            }
        } catch (error: IOException) {
            previewUnavailable = true
        } catch (error: SecurityException) {
            previewUnavailable = true
        }
    }

    Box(modifier.background(Color(0xFF26312C)), contentAlignment = Alignment.Center) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Video thumbnail",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        Icon(
            Icons.Default.PlayArrow,
            contentDescription = "Video",
            tint = Color.White,
            modifier = Modifier.size(iconSize),
        )
        if (previewUnavailable) {
            Text(
                "Preview unavailable",
                color = Color.White,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
            )
        }
    }
}

@Composable
private fun EmptyReviewState(
    hasItems: Boolean,
    queuedCount: Int,
    onOpenReview: () -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(76.dp).clip(CircleShape).background(Panel),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (hasItems) Icons.Default.Check else Icons.Default.Image,
                contentDescription = null,
                tint = Mint,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            if (hasItems) "That’s everything for now." else "No photos or videos found.",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            if (hasItems) "Your keepers stay right where they are." else "Try scanning again, or check media access in Android settings.",
            color = Muted,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.height(20.dp))
        if (queuedCount > 0) {
            Button(onClick = onOpenReview) {
                Text("Review $queuedCount selected")
            }
        } else {
            OutlinedButton(onClick = onRescan) {
                Text("Scan again")
            }
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(18.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(Panel),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.ic_brand_mark),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.width(9.dp))
        Text("swipe clean", fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
    }
}

@Composable
private fun PrivacyNote() {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(15.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Default.Security, contentDescription = null, tint = Mint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(11.dp))
        Column {
            Text("Private by design", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                "Your media stays on this device. Swipe Clean has no account or upload service.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun NoticeBar(notice: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(start = 14.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(notice, modifier = Modifier.weight(1f), color = Color.White, fontSize = 12.sp)
        IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Muted)
        }
    }
}

@Composable
private fun LoadingScreen() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = Mint)
        Text("Finding your recent media…", color = Muted, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("We couldn’t load your media", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(message, color = Muted, modifier = Modifier.padding(vertical = 12.dp))
        Button(onClick = onRetry) { Text("Try again") }
    }
}

private fun hasMediaPermission(context: Context): Boolean =
    canReadImages(context) || canReadVideos(context)

private fun canReadImages(context: Context): Boolean = when {
    Build.VERSION.SDK_INT >= 34 && isGranted(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) -> true
    Build.VERSION.SDK_INT >= 33 -> isGranted(context, Manifest.permission.READ_MEDIA_IMAGES)
    else -> isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun canReadVideos(context: Context): Boolean = when {
    Build.VERSION.SDK_INT >= 34 && isGranted(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) -> true
    Build.VERSION.SDK_INT >= 33 -> isGranted(context, Manifest.permission.READ_MEDIA_VIDEO)
    else -> isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun isGranted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun mediaPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
    )
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> String.format(Locale.getDefault(), "%.1f GB", bytes / 1_000_000_000.0)
    bytes >= 1_000_000 -> String.format(Locale.getDefault(), "%.0f MB", bytes / 1_000_000.0)
    bytes >= 1_000 -> String.format(Locale.getDefault(), "%.0f KB", bytes / 1_000.0)
    else -> "$bytes B"
}

private fun formatDate(timeMillis: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timeMillis))
