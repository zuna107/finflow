package com.finflow.ui.navigation

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.finflow.utils.BitmapUtils
import java.io.File

internal class ReceiptMediaLaunchers(
    val launchPhotoLibrary: () -> Unit,
    val launchTakePhoto: () -> Unit,
    val launchChooseFile: () -> Unit
)

@Composable
internal fun rememberReceiptMediaLaunchers(
    context: Context,
    onBitmapPicked: (Bitmap) -> Unit,
    onCancelled: () -> Unit
): ReceiptMediaLaunchers {
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val handlePickedUri: (Uri?) -> Unit = { uri ->
        if (uri == null) {
            onCancelled()
        } else {
            val bmp = BitmapUtils.uriToBitmap(context, uri)
            if (bmp != null) onBitmapPicked(bmp) else onCancelled()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> handlePickedUri(uri) }

    val chooseFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> handlePickedUri(uri) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        try {
            if (!success || file == null || !file.exists()) {
                onCancelled()
            } else {
                val uri = Uri.fromFile(file)
                val bmp = BitmapUtils.uriToBitmap(context, uri)
                if (bmp != null) onBitmapPicked(bmp) else onCancelled()
            }
        } finally {
            runCatching { file?.delete() }
        }
    }

    return remember(context) {
        ReceiptMediaLaunchers(
            launchPhotoLibrary = {
                runCatching {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }.onFailure { onCancelled() }
            },
            launchTakePhoto = {
                val created = runCatching {
                    val dir = File(context.cacheDir, "camera_tmp").apply { mkdirs() }
                    File.createTempFile("receipt_", ".jpg", dir)
                }.getOrNull()
                if (created == null) {
                    onCancelled()
                    return@ReceiptMediaLaunchers
                }
                pendingCameraFile = created
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    created
                )
                runCatching {
                    takePictureLauncher.launch(contentUri)
                }.onFailure {
                    pendingCameraFile = null
                    runCatching { created.delete() }
                    onCancelled()
                }
            },
            launchChooseFile = {
                runCatching {
                    chooseFileLauncher.launch(arrayOf("image/*"))
                }.onFailure { onCancelled() }
            }
        )
    }
}
