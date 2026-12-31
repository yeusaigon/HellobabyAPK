package vn.personal.thaikyba.ui.screens

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import vn.personal.thaikyba.data.AlbumPhoto
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.ScreenWidthTier

/**
 * Khu vực Kỷ niệm (Ảnh kiểu Samsung Gallery & Video mở YouTube ngoài).
 * Phần Tài chính đã chuyển sang `FinanceVisitsScreen` (Sổ khám & Chi tiêu)
 * và phần Đồng bộ đã chuyển sang `SettingsScreen` (Cài đặt & Đồng bộ).
 */
@Composable
fun FamilyHubScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onAddPhotoUri: (Uri, String, String) -> Unit,
    onUpdatePhotoNote: (String, String) -> Unit,
    onUpdatePhotosCategory: (List<String>, String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onDeletePhotosBatch: (List<String>) -> Unit,
    onResolveHighResPhoto: suspend (AlbumPhoto) -> ImageBitmap? = { null },
    onAddVideo: (String, String) -> Unit,
    onDeleteVideo: (String) -> Unit
) {
    SamsungGalleryPane(
        state = state,
        widthTier = widthTier,
        onAddPhotoUri = onAddPhotoUri,
        onUpdatePhotoNote = onUpdatePhotoNote,
        onUpdatePhotosCategory = onUpdatePhotosCategory,
        onDeletePhoto = onDeletePhoto,
        onDeletePhotosBatch = onDeletePhotosBatch,
        onResolveHighResPhoto = onResolveHighResPhoto,
        onAddVideo = onAddVideo,
        onDeleteVideo = onDeleteVideo
    )
}
