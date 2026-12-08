package com.swipeclean.app

import android.content.ContentUris
import android.content.ContentResolver
import android.net.Uri
import android.provider.MediaStore

data class MediaAsset(
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
    val dateAddedMillis: Long,
    val isVideo: Boolean,
)

object MediaRepository {
    fun loadRecentMedia(
        contentResolver: ContentResolver,
        canReadImages: Boolean,
        canReadVideos: Boolean,
    ): List<MediaAsset> {
        val assets = buildList {
            if (canReadImages) {
                addAll(readCollection(contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false))
            }
            if (canReadVideos) {
                addAll(readCollection(contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true))
            }
        }
        return assets.sortedByDescending(MediaAsset::dateAddedMillis).take(MAX_ITEMS)
    }

    private fun readCollection(
        contentResolver: ContentResolver,
        collection: Uri,
        isVideo: Boolean,
    ): List<MediaAsset> {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED,
        )
        val assets = mutableListOf<MediaAsset>()
        val cursor = requireNotNull(
            contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.MediaColumns.DATE_ADDED} DESC",
            ),
        ) { "Android could not read this media collection." }

        cursor.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val sizeColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val dateColumn = it.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)

            while (it.moveToNext() && assets.size < MAX_ITEMS) {
                val id = it.getLong(idColumn)
                assets += MediaAsset(
                    uri = ContentUris.withAppendedId(collection, id),
                    name = it.getString(nameColumn) ?: "Untitled",
                    sizeBytes = it.getLong(sizeColumn),
                    dateAddedMillis = it.getLong(dateColumn) * 1_000L,
                    isVideo = isVideo,
                )
            }
        }
        return assets
    }

    private const val MAX_ITEMS = 500
}
