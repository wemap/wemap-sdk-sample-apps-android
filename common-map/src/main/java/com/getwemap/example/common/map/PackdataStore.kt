package com.getwemap.example.common.map

import android.content.Context
import android.os.Environment.DIRECTORY_DOCUMENTS
import androidx.core.content.edit
import com.getwemap.example.common.AppPreferences
import com.getwemap.sdk.core.OperationProgress
import com.getwemap.sdk.core.configs.Environment
import com.getwemap.sdk.core.configs.SessionConfig
import com.getwemap.sdk.map.MapSession
import com.getwemap.sdk.map.offline.Packdata
import com.getwemap.sdk.map.offline.PackdataService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException

/**
 * The offline maps (packdata) on this device: tiles, style, fonts, sprites, buildings, POIs and routing graph of a
 * venue bundled into one zip, so the map renders with no network at all.
 *
 * Each is keyed by map id and backend, so several venues stay side by side and downloading one never touches
 * another.
 */
object PackdataStore {

    /** Starts the name of every preference and file here. */
    private const val PREFIX = "packdata-"
    private const val TEMPORARY_FILE_SUFFIX = ".tmp"

    /** Held by a save until its files are in place: a copy cannot be interrupted, so it outlives its screen. */
    private val saveMutex = Mutex()

    /** The packdata stored for [mapId], or `null` when this device has not downloaded one. */
    fun stored(context: Context, mapId: Int, environment: Environment = Environment.Prod): StoredPackdata? =
        decode(AppPreferences.get(context).getString(key(mapId, environment), null))

    /**
     * Waits for a save that an earlier screen left running, if there is one: until it ends, [stored] still gives what
     * was there before.
     */
    suspend fun awaitSave() {
        saveMutex.withLock { }
    }

    /**
     * Downloads the current packdata of [mapId] and stores it, replacing any earlier one of that map. On a
     * failure the earlier one stays as it was.
     *
     * @param onProgress Called with each progress of the download, never once this has returned.
     * @throws Exception when the download or the copy onto the device fails.
     */
    suspend fun download(
        context: Context,
        mapId: Int,
        environment: Environment = Environment.Prod,
        onProgress: (OperationProgress) -> Unit = {}
    ) {
        val download = service(context, mapId, environment).startPackdataDownload()
        val downloaded = try {
            download.progress.collect { onProgress(it) }
            download.await()
        } finally {
            // The download outlives the coroutine that started it: without this it runs on after the screen
            download.cancel()
        }
        saveMutex.withLock { save(context, downloaded, key(mapId, environment)) }
    }

    /**
     * Whether a packdata newer than the stored one is available for [mapId]. `false` when nothing is
     * stored yet — there is no version to compare against, so there is no update to report.
     */
    suspend fun isUpdateAvailable(
        context: Context,
        mapId: Int,
        environment: Environment = Environment.Prod
    ): Boolean {
        val eTag = stored(context, mapId, environment)?.eTag
            ?: return false

        return service(context, mapId, environment).isNewPackdataAvailable(eTag)
    }

    /**
     * Creates a session from the packdata stored for [mapId] on the backend of [config] — the offline counterpart of
     * `MapSession.create(context, mapId, token, config)`, and the reason a screen can show a venue with no
     * network.
     *
     * @throws IllegalStateException when no packdata is stored for [mapId].
     */
    suspend fun createSession(context: Context, mapId: Int, config: SessionConfig): MapSession {
        val stored = stored(context, mapId, config.environment)
            ?: throw IllegalStateException("Offline map of map $mapId is not downloaded")

        val zip = withContext(Dispatchers.IO) { File(documentsDir(context), stored.fileName) }
        return MapSession.create(context, zip, config)
    }

    private suspend fun save(context: Context, downloaded: Packdata, key: String) = withContext(Dispatchers.IO) {
        val directory = documentsDir(context)
        deleteUnusedFiles(context, directory)

        // Not the downloaded file's own name, which is the same for one map id on both backends
        val destination = File(directory, "$key.zip")
        val downloadedFile = File(downloaded.filePath)
        // Copied aside, then renamed over the stored file: a copy that fails leaves that one as it was
        val temporaryFile = File(directory, "$key.zip$TEMPORARY_FILE_SUFFIX")
        try {
            downloadedFile.copyTo(temporaryFile, overwrite = true)
            if (!temporaryFile.renameTo(destination))
                throw IOException("Failed to move the packdata to ${destination.path}")
        } finally {
            temporaryFile.delete()
        }
        downloadedFile.delete()
        AppPreferences.get(context).edit(commit = true) {
            putString(key, StoredPackdata(downloaded.eTag, downloaded.version, destination.name).encode())
        }
    }

    /**
     * Deletes the packdata files no preference names: those of a save the process died during, and those an earlier
     * version of the app kept track of in another way. Only within a save, whose own files would look unused too.
     */
    private fun deleteUnusedFiles(context: Context, directory: File?) {
        val used = AppPreferences.get(context).all
            .filterKeys { it.startsWith(PREFIX) }
            .values
            .mapNotNull { decode(it as? String)?.fileName }
        directory?.listFiles { file -> file.name.startsWith(PREFIX) && file.name !in used }
            ?.forEach { it.delete() }
    }

    private fun decode(encoded: String?): StoredPackdata? {
        if (encoded == null)
            return null

        return try {
            StoredPackdata.decode(encoded)
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun service(context: Context, mapId: Int, environment: Environment): PackdataService =
        MapSession.createPackdataService(context, mapId, environment)

    private fun documentsDir(context: Context): File? =
        context.getExternalFilesDir(DIRECTORY_DOCUMENTS)

    /** Names the preference and the file alike. A map id can exist on both backends, as two different maps. */
    private fun key(mapId: Int, environment: Environment) =
        if (environment == Environment.Prod) "$PREFIX$mapId" else "$PREFIX$environment-$mapId"
}

/** What the app keeps of a downloaded packdata between launches: the file itself lives in Documents. */
class StoredPackdata(val eTag: String, val version: String, val fileName: String) {

    fun encode(): String =
        JSONObject().put("eTag", eTag).put("version", version).put("fileName", fileName).toString()

    companion object {

        fun decode(encoded: String): StoredPackdata {
            val json = JSONObject(encoded)
            return StoredPackdata(json.getString("eTag"), json.getString("version"), json.getString("fileName"))
        }
    }
}
