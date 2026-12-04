package io.github.aedev.flow.player

/** Finished downloads and device files, so a queue that advances onto one plays the file instead of streaming it. */
fun interface LocalCopySource {
    /**
     * Path of a finished, still-present download of [videoId], or of the device file it names, or null.
     * [isAudio] says which MediaStore collection a device file is in: a mixed playlist queues songs too.
     */
    suspend fun localCopyPath(
        videoId: String,
        isAudio: Boolean,
    ): String?
}
