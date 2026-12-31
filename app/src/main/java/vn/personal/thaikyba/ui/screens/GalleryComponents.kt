package vn.personal.thaikyba.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import vn.personal.thaikyba.data.AlbumPhoto
import vn.personal.thaikyba.data.AlbumVideo
import vn.personal.thaikyba.data.GalleryImageCache
import vn.personal.thaikyba.data.ImageWebpOptimizer
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import java.net.HttpURLConnection
import java.net.URL

private object VideoThumbnailCache {
    val cache = LruCache<String, ImageBitmap>(64)
}

@Composable
private fun rememberAsyncGalleryThumb(photoId: String, dataUrl: String): ImageBitmap? {
    val context = LocalContext.current
    val immediate = remember(photoId, dataUrl) {
        GalleryImageCache.getThumbFromMemory(photoId, dataUrl)
    }
    var asyncBmp by remember(photoId, dataUrl) { mutableStateOf(immediate) }
    LaunchedEffect(photoId, dataUrl) {
        if (asyncBmp == null && dataUrl.isNotBlank()) {
            asyncBmp = GalleryImageCache.loadThumb(context, photoId, dataUrl)
        }
    }
    return immediate ?: asyncBmp
}

private val PHOTO_CATEGORY_LABELS = listOf(
    "all" to "Tất cả",
    "sieu-am" to "Siêu âm",
    "don-thuoc" to "Đơn thuốc",
    "khac" to "Kỷ niệm"
)

private fun categoryTitle(cat: String): String = when (cat) {
    "sieu-am" -> "Siêu âm"
    "don-thuoc" -> "Đơn thuốc"
    else -> "Kỷ niệm"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SamsungGalleryPane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onAddPhotoUri: (Uri, String, String) -> Unit,
    onUpdatePhotoNote: (String, String) -> Unit,
    onUpdatePhotosCategory: (List<String>, String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onDeletePhotosBatch: (List<String>) -> Unit,
    onAddVideo: (String, String) -> Unit,
    onDeleteVideo: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val semantic = LocalSemanticColors.current

    // Sub-tabs: Ảnh | Album | Video
    var galleryMode by remember { mutableIntStateOf(0) } // 0 = Ảnh, 1 = Album, 2 = Video
    var catFilter by remember { mutableStateOf("all") }
    var denseGrid by remember { mutableStateOf(false) }
    val baseColumns = when (widthTier) {
        ScreenWidthTier.LARGE_TABLET -> 5
        ScreenWidthTier.TABLET -> 4
        else -> 3
    }
    val gridColumns = if (denseGrid) baseColumns + 1 else baseColumns
    val albumColumns = if (widthTier >= ScreenWidthTier.TABLET) 4 else 2
    val videoColumns = if (widthTier >= ScreenWidthTier.TABLET) 2 else 1

    // Selection mode (long-press any photo in Samsung Gallery)
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val inSelectionMode = selectedIds.isNotEmpty()
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    var showBatchMoveDialog by remember { mutableStateOf(false) }

    // Viewer & Dialogs
    var viewerInitialId by remember { mutableStateOf<String?>(null) }
    var pendingVideoDelete by remember { mutableStateOf<AlbumVideo?>(null) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var uploadCat by remember { mutableStateOf("sieu-am") }
    var uploadNote by remember { mutableStateOf("") }
    var showAddVideoDialog by remember { mutableStateOf(false) }

    val openExternalVideo: (AlbumVideo) -> Unit = { vid ->
        val target = vid.url.ifBlank {
            if (vid.youtubeId.isNotBlank()) "https://www.youtube.com/watch?v=${vid.youtubeId}" else ""
        }
        if (target.isNotBlank()) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target))) }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pendingPhotoUri = uri
            uploadCat = if (catFilter != "all") catFilter else "sieu-am"
            uploadNote = ""
        }
    }

    val filteredPhotos = remember(state.photos, catFilter) {
        if (catFilter == "all") state.photos else state.photos.filter { it.category == catFilter }
    }

    LaunchedEffect(filteredPhotos) {
        GalleryImageCache.prefetchThumbs(this, context, filteredPhotos)
    }

    val groupedByDate = remember(filteredPhotos) {
        filteredPhotos.groupBy { it.dateLabel.ifBlank { "Gần đây" } }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Switcher: Ảnh | Album | Video + Thêm
            item {
                if (inSelectionMode) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, semantic.heroBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = { selectedIds = emptySet() }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Hủy chọn")
                                }
                                Text(
                                    text = "Đã chọn ${selectedIds.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = {
                                    selectedIds = if (selectedIds.size == filteredPhotos.size) emptySet()
                                    else filteredPhotos.map { it.id }.toSet()
                                }) {
                                    Icon(Icons.Outlined.SelectAll, contentDescription = "Chọn tất cả")
                                }
                                IconButton(onClick = { showBatchMoveDialog = true }) {
                                    Icon(Icons.AutoMirrored.Outlined.DriveFileMove, contentDescription = "Chuyển album")
                                }
                                IconButton(onClick = { showBatchDeleteConfirm = true }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa nhiều", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Symmetrical 3-segment pill bar (equal widths, no cramped checkmark)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, semantic.hairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val tabs = listOf(
                                    Triple(0, "Ảnh", state.photos.size),
                                    Triple(1, "Album", null),
                                    Triple(2, "Video", state.videos.size)
                                )
                                tabs.forEach { (idx, label, count) ->
                                    val selected = galleryMode == idx
                                    val pillBg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        animationSpec = tween(180),
                                        label = "GalleryTabBg"
                                    )
                                    val pillFg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = tween(180),
                                        label = "GalleryTabFg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(pillBg)
                                            .clickable { galleryMode = idx },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = pillFg,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (count != null) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (selected) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainerHighest
                                                ) {
                                                    Text(
                                                        text = count.toString(),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Perfectly aligned 46.dp circular primary '+' button
                        FilledIconButton(
                            onClick = {
                                if (galleryMode == 2) showAddVideoDialog = true
                                else picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Thêm", modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            when (galleryMode) {
                0 -> {
                    // Balanced pastel category pills + aligned 36.dp grid density toggle
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(PHOTO_CATEGORY_LABELS) { (k, lbl) ->
                                    val selected = catFilter == k
                                    val chipBg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                        animationSpec = tween(160),
                                        label = "CatChipBg"
                                    )
                                    val chipFg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        animationSpec = tween(160),
                                        label = "CatChipFg"
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .height(36.dp)
                                            .clip(CircleShape)
                                            .clickable { catFilter = k },
                                        shape = CircleShape,
                                        color = chipBg,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else semantic.hairlineBorder
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lbl,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = chipFg,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { denseGrid = !denseGrid },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, semantic.hairlineBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (!denseGrid) Icons.Outlined.GridView else Icons.Outlined.GridOn,
                                        contentDescription = "Đổi số cột lưới ảnh",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (filteredPhotos.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, semantic.hairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Collections,
                                        contentDescription = null,
                                        modifier = Modifier.size(44.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text("Chưa có ảnh", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Nhấn + để lưu ảnh mới.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        groupedByDate.forEach { (dateHeader, dayPhotos) ->
                            item(key = "hdr_$dateHeader") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateHeader,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${dayPhotos.size} ảnh",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            items(
                                items = dayPhotos.chunked(gridColumns),
                                key = { chunk -> "row_${dateHeader}_${chunk.first().id}" }
                            ) { rowPhotos ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    rowPhotos.forEach { photo ->
                                        val isSelected = selectedIds.contains(photo.id)
                                        val bmp = rememberAsyncGalleryThumb(photo.id, photo.imageDataUrl)
                                        val tileShape = RoundedCornerShape(10.dp)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(tileShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                                .then(
                                                    if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, tileShape)
                                                    else Modifier
                                                )
                                                .combinedClickable(
                                                    onClick = {
                                                        if (inSelectionMode) {
                                                            selectedIds = if (isSelected) selectedIds - photo.id else selectedIds + photo.id
                                                        } else {
                                                            viewerInitialId = photo.id
                                                        }
                                                    },
                                                    onLongClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        selectedIds = if (isSelected) selectedIds - photo.id else selectedIds + photo.id
                                                    }
                                                )
                                        ) {
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp,
                                                    contentDescription = photo.note.ifBlank { categoryTitle(photo.category) },
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            // Subtle indicator ONLY when photo has a caption — never blocks the image!
                                            if (photo.note.isNotBlank() && !inSelectionMode) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Black.copy(alpha = 0.48f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Outlined.Notes,
                                                        contentDescription = "Có chú thích",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                            }
                                            if (inSelectionMode) {
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(5.dp)
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Black.copy(alpha = 0.35f))
                                                )
                                            }
                                        }
                                    }
                                    repeat(gridColumns - rowPhotos.size) { Spacer(modifier = Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Responsive Gallery Folders View (2-col phone / 4-col tablet)
                    val albums = PHOTO_CATEGORY_LABELS.map { (catId, title) ->
                        val matching = if (catId == "all") state.photos else state.photos.filter { it.category == catId }
                        Triple(catId, title, matching)
                    }
                    items(albums.chunked(albumColumns)) { rowAlbums ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowAlbums.forEach { (catId, title, matching) ->
                                val cover = matching.firstOrNull()
                                val coverBmp = cover?.let { rememberAsyncGalleryThumb(it.id, it.imageDataUrl) }
                                val albumInteract = remember { MutableInteractionSource() }
                                val pressed by albumInteract.collectIsPressedAsState()
                                val pressScale by animateFloatAsState(
                                    targetValue = if (pressed) 0.96f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                    label = "albumBounce"
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            scaleX = pressScale
                                            scaleY = pressScale
                                        }
                                        .clip(RoundedCornerShape(22.dp))
                                        .clickable(
                                            interactionSource = albumInteract,
                                            indication = null
                                        ) {
                                            catFilter = catId
                                            galleryMode = 0
                                        },
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.05f)
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                            .border(1.dp, semantic.hairlineBorder, RoundedCornerShape(22.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (coverBmp != null) {
                                            Image(
                                                bitmap = coverBmp,
                                                contentDescription = title,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                Icons.Outlined.Collections,
                                                contentDescription = null,
                                                modifier = Modifier.size(36.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${matching.size} ảnh", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            repeat(albumColumns - rowAlbums.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }

                else -> {
                    // VIDEO TAB WITH REAL YOUTUBE THUMBNAILS + IN-APP PLAYER
                    if (state.videos.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, semantic.hairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.VideoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(44.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text("Chưa có video", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Nhấn + để thêm video.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else if (videoColumns == 1) {
                        items(state.videos, key = { it.id }) { vid ->
                            VideoPosterCard(
                                video = vid,
                                hairline = semantic.hairlineBorder,
                                onPlay = { openExternalVideo(vid) },
                                onOpenExternal = { openExternalVideo(vid) },
                                onDelete = { pendingVideoDelete = vid }
                            )
                        }
                    } else {
                        items(
                            items = state.videos.chunked(2),
                            key = { row -> "vrow_${row.first().id}" }
                        ) { rowVideos ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowVideos.forEach { vid ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        VideoPosterCard(
                                            video = vid,
                                            hairline = semantic.hairlineBorder,
                                            onPlay = { openExternalVideo(vid) },
                                            onOpenExternal = { openExternalVideo(vid) },
                                            onDelete = { pendingVideoDelete = vid }
                                        )
                                    }
                                }
                                if (rowVideos.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // SAMSUNG GALLERY FULLSCREEN VIEWER
    val initId = viewerInitialId
    if (initId != null && filteredPhotos.isNotEmpty()) {
        val startIndex = filteredPhotos.indexOfFirst { it.id == initId }.coerceAtLeast(0)
        SamsungPhotoViewerDialog(
            photos = filteredPhotos,
            initialIndex = startIndex,
            onDismiss = { viewerInitialId = null },
            onUpdateNote = onUpdatePhotoNote,
            onUpdateCategory = { photoId, cat -> onUpdatePhotosCategory(listOf(photoId), cat) },
            onDelete = { photoId ->
                onDeletePhoto(photoId)
                if (filteredPhotos.size <= 1) viewerInitialId = null
            },
            onShare = { photo ->
                val shareText = buildString {
                    append(photo.dateLabel)
                    if (photo.note.isNotBlank()) append(" — ${photo.note}")
                    append(" (Hello Baby)")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                runCatching { context.startActivity(Intent.createChooser(intent, "Chia sẻ kỷ niệm")) }
            }
        )
    }

    // Add Photo Dialog
    if (pendingPhotoUri != null) {
        AlertDialog(
            onDismissRequest = { pendingPhotoUri = null },
            title = { Text("Thêm vào Album") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PHOTO_CATEGORY_LABELS.drop(1)) { (k, lbl) ->
                            FilterChip(selected = uploadCat == k, onClick = { uploadCat = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = uploadNote,
                        onValueChange = { uploadNote = it },
                        label = { Text("Chú thích (tùy chọn)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    pendingPhotoUri?.let { onAddPhotoUri(it, uploadCat, uploadNote) }
                    pendingPhotoUri = null
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { pendingPhotoUri = null }) { Text("Hủy") } }
        )
    }

    // Add Video Dialog
    if (showAddVideoDialog) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        val previewYtId = remember(url) { PregnancyCalculator.extractYouTubeId(url) }
        AlertDialog(
            onDismissRequest = { showAddVideoDialog = false },
            title = { Text("Thêm video YouTube") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Link YouTube") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tiêu đề (tùy chọn)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (previewYtId != null) {
                        Text(
                            "Video ID: $previewYtId",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.success
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = previewYtId != null,
                    onClick = {
                        onAddVideo(title, url)
                        showAddVideoDialog = false
                    }
                ) { Text("Thêm") }
            },
            dismissButton = { TextButton(onClick = { showAddVideoDialog = false }) { Text("Hủy") } }
        )
    }

    // Confirm Batch Delete
    if (showBatchDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showBatchDeleteConfirm = false },
            title = { Text("Xóa ${selectedIds.size} ảnh?") },
            text = { Text("Ảnh đã chọn sẽ bị xóa khỏi Album.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePhotosBatch(selectedIds.toList())
                        selectedIds = emptySet()
                        showBatchDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { showBatchDeleteConfirm = false }) { Text("Hủy") } }
        )
    }

    // Batch Move Album Dialog
    if (showBatchMoveDialog) {
        var targetCat by remember { mutableStateOf("sieu-am") }
        AlertDialog(
            onDismissRequest = { showBatchMoveDialog = false },
            title = { Text("Chuyển ${selectedIds.size} ảnh sang Album") },
            text = {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PHOTO_CATEGORY_LABELS.drop(1)) { (k, lbl) ->
                        FilterChip(selected = targetCat == k, onClick = { targetCat = k }, label = { Text(lbl) })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePhotosCategory(selectedIds.toList(), targetCat)
                    selectedIds = emptySet()
                    showBatchMoveDialog = false
                }) { Text("Chuyển") }
            },
            dismissButton = { TextButton(onClick = { showBatchMoveDialog = false }) { Text("Hủy") } }
        )
    }

    // Confirm Video Delete
    pendingVideoDelete?.let { vid ->
        AlertDialog(
            onDismissRequest = { pendingVideoDelete = null },
            title = { Text("Xác nhận xóa video?") },
            text = { Text("Xóa \"${vid.title}\" khỏi danh sách kỷ niệm?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVideo(vid.id)
                        pendingVideoDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { pendingVideoDelete = null }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun VideoPosterCard(
    video: AlbumVideo,
    hairline: Color,
    onPlay: () -> Unit,
    onOpenExternal: () -> Unit,
    onDelete: () -> Unit
) {
    val ytId = remember(video.youtubeId, video.url) {
        video.youtubeId.ifBlank { PregnancyCalculator.extractYouTubeId(video.url) ?: "" }
    }
    val thumbUrl = remember(ytId) { PregnancyCalculator.youtubeThumbnailUrl(ytId, highQuality = true) }
    val thumbFallbackUrl = remember(ytId) { PregnancyCalculator.youtubeThumbnailUrl(ytId, highQuality = false) }
    var thumbBitmap by remember(thumbUrl) { mutableStateOf(thumbUrl?.let { VideoThumbnailCache.cache.get(it) }) }
    LaunchedEffect(thumbUrl, thumbFallbackUrl) {
        if (thumbUrl == null || thumbBitmap != null) return@LaunchedEffect
        val cached = VideoThumbnailCache.cache.get(thumbUrl)
        if (cached != null) {
            thumbBitmap = cached
            return@LaunchedEffect
        }
        val fetched = withContext(Dispatchers.IO) {
            loadRemoteBitmap(thumbUrl) ?: thumbFallbackUrl?.let { loadRemoteBitmap(it) }
        }
        if (fetched != null) {
            VideoThumbnailCache.cache.put(thumbUrl, fetched)
            thumbBitmap = fetched
        }
    }

    val videoInteract = remember { MutableInteractionSource() }
    val videoPressed by videoInteract.collectIsPressedAsState()
    val videoScale by animateFloatAsState(
        targetValue = if (videoPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "videoBounce"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = videoScale
                scaleY = videoScale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = videoInteract,
                indication = null,
                onClick = onPlay
            ),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, hairline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color(0xFF191618)),
                contentAlignment = Alignment.Center
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap!!,
                        contentDescription = video.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = Color(0xFFE11D48).copy(alpha = 0.92f),
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = "Phát video",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = if (ytId.isNotBlank()) "YouTube" else "Video",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ngày lưu: ${video.dateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onOpenExternal) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Mở YouTube", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa video", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun loadRemoteBitmap(urlString: String): ImageBitmap? {
    return runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
            instanceFollowRedirects = true
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            return null
        }
        val bytes = conn.inputStream.use { it.readBytes() }
        conn.disconnect()
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

internal fun shouldConsumeViewerTransform(scale: Float, activePointerCount: Int): Boolean {
    return activePointerCount >= 2 || scale > 1.02f
}

@Composable
private fun SamsungPhotoViewerDialog(
    photos: List<AlbumPhoto>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onUpdateCategory: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onShare: (AlbumPhoto) -> Unit
) {
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, (photos.size - 1).coerceAtLeast(0))) {
        photos.size
    }
    val filmstripState = rememberLazyListState()
    var showChrome by remember { mutableStateOf(true) }
    var currentZoom by remember { mutableFloatStateOf(1f) }
    var showEditNoteDialog by remember { mutableStateOf(false) }
    var showDetailsSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var jumpToPage by remember { mutableIntStateOf(-1) }

    val activePhoto = photos.getOrNull(pagerState.currentPage) ?: return

    LaunchedEffect(pagerState.currentPage, photos) {
        currentZoom = 1f
        runCatching { filmstripState.animateScrollToItem(pagerState.currentPage) }
        GalleryImageCache.prefetchAdjacentFull(this, photos, pagerState.currentPage)
    }
    LaunchedEffect(jumpToPage) {
        if (jumpToPage in photos.indices) {
            pagerState.animateScrollToPage(jumpToPage)
            jumpToPage = -1
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = currentZoom <= 1.05f,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val photo = photos[page]
                val thumbBmp = rememberAsyncGalleryThumb(photo.id, photo.imageDataUrl)
                val immediateFull = remember(photo.id, photo.imageDataUrl) {
                    GalleryImageCache.getFullFromMemory(photo.id, photo.imageDataUrl)
                }
                var asyncFull by remember(photo.id, photo.imageDataUrl) {
                    mutableStateOf(immediateFull)
                }
                LaunchedEffect(photo.id, photo.imageDataUrl) {
                    if (asyncFull == null && photo.imageDataUrl.isNotBlank()) {
                        asyncFull = GalleryImageCache.loadFull(photo.id, photo.imageDataUrl)
                    }
                }
                val bmp = immediateFull ?: asyncFull ?: thumbBmp
                var scale by remember(photo.id) { mutableFloatStateOf(1f) }
                var offset by remember(photo.id) { mutableStateOf(Offset.Zero) }

                LaunchedEffect(pagerState.currentPage, scale) {
                    if (pagerState.currentPage == page) {
                        currentZoom = scale
                    } else if (scale != 1f || offset != Offset.Zero) {
                        scale = 1f
                        offset = Offset.Zero
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(photo.id) {
                            detectTapGestures(
                                onTap = { showChrome = !showChrome },
                                onDoubleTap = {
                                    if (scale > 1.05f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.4f
                                    }
                                    currentZoom = scale
                                }
                            )
                        }
                        .pointerInput(photo.id) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                do {
                                    val event = awaitPointerEvent()
                                    val activePointers = event.changes.count { it.pressed }
                                    if (shouldConsumeViewerTransform(scale, activePointers)) {
                                        val zoomChange = event.calculateZoom()
                                        val panChange = event.calculatePan()
                                        val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                        scale = nextScale
                                        currentZoom = nextScale
                                        offset = if (nextScale > 1.02f) offset + panChange else Offset.Zero
                                        event.changes.forEach { change ->
                                            if (change.positionChanged()) change.consume()
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = photo.note,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                },
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            // TOP BAR (Samsung Gallery Top Chrome)
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)))
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                        }
                        Column {
                            Text(
                                text = categoryTitle(activePhoto.category),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "${pagerState.currentPage + 1} / ${photos.size} · ${activePhoto.dateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = { showEditNoteDialog = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Sửa chú thích", tint = Color.White)
                        }
                        IconButton(onClick = { showDetailsSheet = true }) {
                            Icon(Icons.Outlined.Info, contentDescription = "Chi tiết", tint = Color.White)
                        }
                    }
                }
            }

            // BOTTOM CAPTION + SAMSUNG FILMSTRIP + TOOLBAR (Properly inset above navigation bar!)
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))))
                        .navigationBarsPadding()
                        .padding(top = 14.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // UNMISTAKABLE CAPTION BANNER
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showEditNoteDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Notes,
                                contentDescription = null,
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activePhoto.note.ifBlank { "Chưa có chú thích — chạm để ghi kỷ niệm" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (activePhoto.note.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (activePhoto.note.isNotBlank()) Color.White else Color.White.copy(alpha = 0.7f),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Sửa",
                                tint = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // SAMSUNG GALLERY FILMSTRIP SCRUBBER
                    LazyRow(
                        state = filmstripState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(photos, key = { _, p -> "strip_${p.id}" }) { idx, p ->
                            val isCurr = idx == pagerState.currentPage
                            val stripBmp = rememberAsyncGalleryThumb(p.id, p.imageDataUrl)
                            Box(
                                modifier = Modifier
                                    .size(if (isCurr) 52.dp else 44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isCurr) 2.5.dp else 0.5.dp,
                                        color = if (isCurr) Color.White else Color.White.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { jumpToPage = idx }
                            ) {
                                if (stripBmp != null) {
                                    Image(
                                        bitmap = stripBmp,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }

                    // SAMSUNG ACTION TOOL BAR
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ViewerToolAction(Icons.Outlined.Edit, "Chú thích") { showEditNoteDialog = true }
                        ViewerToolAction(Icons.Outlined.Info, "Chi tiết") { showDetailsSheet = true }
                        ViewerToolAction(Icons.Outlined.Share, "Chia sẻ") { onShare(activePhoto) }
                        ViewerToolAction(Icons.Outlined.DeleteOutline, "Xóa", Color(0xFFFCA5A5)) { showDeleteConfirm = true }
                    }
                }
            }
        }
    }

    if (showEditNoteDialog) {
        var noteText by remember(activePhoto.id) { mutableStateOf(activePhoto.note) }
        var editCat by remember(activePhoto.id) { mutableStateOf(activePhoto.category) }
        AlertDialog(
            onDismissRequest = { showEditNoteDialog = false },
            title = { Text("Chỉnh sửa thông tin ảnh") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PHOTO_CATEGORY_LABELS.drop(1)) { (k, lbl) ->
                            FilterChip(selected = editCat == k, onClick = { editCat = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Chú thích ảnh") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (noteText != activePhoto.note) onUpdateNote(activePhoto.id, noteText)
                    if (editCat != activePhoto.category) onUpdateCategory(activePhoto.id, editCat)
                    showEditNoteDialog = false
                }) { Text("Lưu thay đổi") }
            },
            dismissButton = { TextButton(onClick = { showEditNoteDialog = false }) { Text("Hủy") } }
        )
    }

    if (showDetailsSheet) {
        AlertDialog(
            onDismissRequest = { showDetailsSheet = false },
            title = { Text("Chi tiết kỷ niệm") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Album: ${categoryTitle(activePhoto.category)}", style = MaterialTheme.typography.bodyMedium)
                    Text("Ngày lưu: ${activePhoto.dateLabel}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Định dạng: ${ImageWebpOptimizer.extractImageFormatLabel(activePhoto.imageDataUrl)} · ${
                            ImageWebpOptimizer.formatReadableSize(
                                ImageWebpOptimizer.estimateBinaryBytes(activePhoto.imageDataUrl).toLong()
                            )
                        }",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Chú thích: ${activePhoto.note.ifBlank { "Không có ghi chú" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = { Button(onClick = { showDetailsSheet = false }) { Text("Đóng") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Xác nhận xóa ảnh?") },
            text = { Text("Bức ảnh này sẽ bị xóa vĩnh viễn khỏi Album gia đình.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(activePhoto.id)
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Xóa vĩnh viễn") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun ViewerToolAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 11.sp, color = tint)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppVideoPlayerDialog(
    video: AlbumVideo,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val ytId = remember(video.youtubeId, video.url) {
        video.youtubeId.ifBlank { PregnancyCalculator.extractYouTubeId(video.url) ?: "" }
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(ytId) {
        if (ytId.isNotBlank()) {
            delay(4000L)
            isLoading = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A090A))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                    Column {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "YouTube · ${video.dateLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenExternal,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("YouTube")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (ytId.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            isLoading = false
                                        }
                                    }
                                }
                                val html = """
                                    <!DOCTYPE html>
                                    <html>
                                    <head>
                                      <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                      <style>
                                        html, body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
                                        iframe { width:100%; height:100%; border:0; }
                                      </style>
                                    </head>
                                    <body>
                                      <iframe src="https://www.youtube.com/embed/$ytId?autoplay=1&playsinline=1&rel=0"
                                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                                        allowfullscreen></iframe>
                                    </body>
                                    </html>
                                """.trimIndent()
                                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                                webViewRef = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Link video này không hỗ trợ nhúng trực tiếp", color = Color.White)
                        Button(onClick = onOpenExternal) { Text("Mở bằng trình duyệt") }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.08f)
            ) {
                Text(
                    text = "Mẹo: Nếu video trên YouTube tắt quyền phát nhúng trên app ngoài, nhấn nút \"YouTube\" ở góc trên phải để xem ngay trong ứng dụng YouTube.",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}
