package com.segue.engine

import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/**
 * Packs event logs into one ZIP. Archive construction and CRC validation finish in a temporary
 * file before bytes are copied to the caller's stream.
 *
 * A SAF document provider can still fail during the final copy; its generic stream API does not
 * offer atomic replacement.
 */
object LogExport {
    fun zip(out: OutputStream, logs: List<File>, texts: Map<String, String>): Int {
        val staged = File.createTempFile("segue-export-", ".zip")
        return try {
            val logFiles = logs.filter { it.isFile }.sortedBy { it.name }
            val expectedEntries = texts.size + logFiles.size
            val count = FileOutputStream(staged).use { writeZip(it, logFiles, texts) }
            require(count + texts.size == expectedEntries) {
                "archive entry count changed while exporting"
            }
            ZipFile(staged).use { archive ->
                val entries = archive.entries()
                var validated = 0
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    require(!entry.isDirectory) { "unexpected directory entry: ${entry.name}" }
                    archive.getInputStream(entry).use { input ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val bytesRead = input.read(buffer)
                            if (bytesRead < 0) break
                        }
                    }
                    validated++
                }
                require(validated == expectedEntries) {
                    "archive validation found $validated entries; expected $expectedEntries"
                }
            }
            staged.inputStream().use { it.copyTo(out) }
            out.flush()
            count
        } finally {
            staged.delete()
        }
    }

    private fun writeZip(out: OutputStream, logs: List<File>, texts: Map<String, String>): Int {
        var count = 0
        ZipOutputStream(out).use { zip ->
            for ((name, body) in texts) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            for (file in logs) {
                zip.putNextEntry(ZipEntry("logs/" + file.name))
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
                count++
            }
        }
        return count
    }
}
