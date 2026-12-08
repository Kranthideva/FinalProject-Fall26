

package com.example.finalproject_fall26.data.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

class FamilyFriendFileManager(context: Context) {

    private val appContext = context.applicationContext

    private val familyFolder = File(
        appContext.filesDir,
        "family_friends"
    )

    private val picturesFolder = File(familyFolder, "pictures")
    private val audioFolder = File(familyFolder, "audio")

    init {
        picturesFolder.mkdirs()
        audioFolder.mkdirs()
    }

    fun savePicture(uri: Uri): String {
        return copyFile(uri, picturesFolder, "picture")
    }

    fun saveAudio(uri: Uri): String {
        return copyFile(uri, audioFolder, "audio")
    }

    private fun copyFile(
        uri: Uri,
        destinationFolder: File,
        prefix: String
    ): String {

        val mimeType = appContext.contentResolver.getType(uri)

        val extension = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "audio/mpeg" -> "mp3"
            "audio/wav", "audio/x-wav" -> "wav"
            "audio/mp4" -> "m4a"
            else -> "bin"
        }

        if (!destinationFolder.exists() &&
            !destinationFolder.mkdirs()
        ) {
            throw IOException("Could not create storage folder")
        }

        val destinationFile = File(
            destinationFolder,
            "${prefix}_${System.currentTimeMillis()}.$extension"
        )

        try {
            val inputStream = appContext.contentResolver
                .openInputStream(uri)
                ?: throw IOException("Cannot open selected file")

            inputStream.use { input ->
                destinationFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            return destinationFile.absolutePath

        } catch (e: Exception) {
            destinationFile.delete()
            throw IOException("Failed to save file", e)
        }
    }

    fun deleteFile(path: String?) {
        if (path.isNullOrBlank()) return

        try {
            val file = File(path)
            val canonicalFile = file.canonicalFile
            val canonicalFolder = familyFolder.canonicalFile

            if (canonicalFile.absolutePath.startsWith(canonicalFolder.absolutePath) &&
                canonicalFile.isFile
            ) {
                canonicalFile.delete()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun deleteFamilyFriendFiles(
        picturePath: String,
        audioGreetingPath: String?
    ) {
        deleteFile(picturePath)
        deleteFile(audioGreetingPath)
    }
}
