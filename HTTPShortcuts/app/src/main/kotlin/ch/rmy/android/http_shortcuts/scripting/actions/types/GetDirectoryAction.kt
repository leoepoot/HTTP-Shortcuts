package ch.rmy.android.http_shortcuts.scripting.actions.types

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import ch.rmy.android.framework.extensions.logInfo
import ch.rmy.android.framework.extensions.takeUnlessEmpty
import ch.rmy.android.http_shortcuts.data.domains.working_directories.WorkingDirectoryRepository
import ch.rmy.android.http_shortcuts.exceptions.ActionException
import ch.rmy.android.http_shortcuts.scripting.ExecutionContext
import ch.rmy.android.http_shortcuts.utils.WorkingDirectoryUtil
import ch.rmy.android.scripting.JsObject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.nio.charset.Charset
import java.nio.charset.IllegalCharsetNameException
import java.nio.charset.UnsupportedCharsetException
import javax.inject.Inject
import net.lingala.zip4j.io.inputstream.ZipInputStream
import net.lingala.zip4j.io.outputstream.ZipOutputStream
import net.lingala.zip4j.model.ZipParameters
import net.lingala.zip4j.model.enums.AesKeyStrength
import net.lingala.zip4j.model.enums.CompressionMethod
import net.lingala.zip4j.model.enums.EncryptionMethod

class GetDirectoryAction
@Inject
constructor(
    @ApplicationContext
    private val context: Context,
    private val workingDirectoryRepository: WorkingDirectoryRepository,
    private val workingDirectoryUtil: WorkingDirectoryUtil,
) : Action<GetDirectoryAction.Params> {
    override suspend fun Params.execute(executionContext: ExecutionContext): JsObject {
        val directoryHandle = getDirectoryHandle(directoryNameOrId, executionContext)
        val contentResolver = context.contentResolver
        return executionContext.scriptingEngine.buildJsObject {
            function("readFile") { args ->
                logInfo("directory.readFile() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'readFile'"
                        },
                    )
                val encoding = args.getString(1)
                val fileUri = directoryHandle.getFileUriForReading(filePath)
                val charset = encoding?.let {
                    try {
                        Charset.forName(it)
                    } catch (_: IllegalCharsetNameException) {
                        executionContext.throwException(
                            ActionException {
                                "Invalid charset: $it"
                            },
                        )
                    } catch (_: UnsupportedCharsetException) {
                        executionContext.throwException(
                            ActionException {
                                "Unsupported charset: $it"
                            },
                        )
                    }
                } ?: Charsets.UTF_8
                contentResolver.openInputStream(fileUri)!!
                    .use {
                        it.reader(charset).readText()
                    }
            }
            function("writeFile") { args ->
                logInfo("directory.writeFile() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'writeFile'"
                        },
                    )
                val content = args.getByteArray(1) ?: return@function null
                val fileUri = directoryHandle.getFileUriForWriting(filePath)
                contentResolver.openOutputStream(fileUri, "wt")!!
                    .use { out ->
                        out.write(content)
                    }
            }
            function("appendFile") { args ->
                logInfo("directory.appendFile() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'appendFile'"
                        },
                    )
                val content = args.getByteArray(1) ?: return@function null
                val fileUri = directoryHandle.getFileUriForWriting(filePath)
                contentResolver.openOutputStream(fileUri, "wa")!!
                    .use { out ->
                        out.write(content)
                    }
            }
            function("listFiles") { args ->
                logInfo("directory.listFiles() called")
                val dirPath = args.getString(0) ?: ""
                val dirFile = if (dirPath.isEmpty()) {
                    directoryHandle.getRootDirectory()
                } else {
                    directoryHandle.findFile(dirPath)
                }
                if (dirFile == null || !dirFile.isDirectory) {
                    executionContext.throwException(
                        ActionException {
                            "Directory \"$dirPath\" not found"
                        },
                    )
                }
                dirFile.listFiles().map { file ->
                    executionContext.scriptingEngine.buildJsObject {
                        property("name", file.name)
                        property("type", file.type)
                        property("size", file.length())
                        property("mtime", file.lastModified())
                    }
                }
            }
            function("exists") { args ->
                logInfo("directory.exists() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'exists'"
                        },
                    )
                directoryHandle.findFile(filePath) != null
            }
            function("isDir") { args ->
                logInfo("directory.isDir() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'isDir'"
                        },
                    )
                directoryHandle.findFile(filePath)?.isDirectory
            }
            function("isFile") { args ->
                logInfo("directory.isFile() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'isFile'"
                        },
                    )
                directoryHandle.findFile(filePath)?.isFile
            }
            function("fileSize") { args ->
                logInfo("directory.fileSize() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'fileSize'"
                        },
                    )
                val file = directoryHandle.findFile(filePath)
                when {
                    file == null -> null
                    file.isDirectory -> 0L
                    else -> file.length()
                }
            }
            function("mtime") { args ->
                logInfo("directory.mtime() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'mtime'"
                        },
                    )
                directoryHandle.findFile(filePath)?.lastModified()
            }
            function("delete") { args ->
                logInfo("directory.delete() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'delete'"
                        },
                    )
                val file = directoryHandle.findFile(filePath)
                    ?: executionContext.throwException(
                        ActionException {
                            "File \"$filePath\" not found"
                        },
                    )
                if (file.isDirectory && file.listFiles().isNotEmpty()) {
                    false
                } else {
                    file.delete()
                }
            }
            function("mkdir") { args ->
                logInfo("directory.mkdir() called")
                val dirPath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No directory path parameter provided to 'mkdir'"
                        },
                    )
                directoryHandle.findOrCreateDirectory(dirPath) != null
            }
            function("rename") { args ->
                logInfo("directory.rename() called")
                val filePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No file path parameter provided to 'rename'"
                        },
                    )
                val newName = args.getString(1)
                    ?: executionContext.throwException(
                        ActionException {
                            "No new name parameter provided to 'rename'"
                        },
                    )
                val file = directoryHandle.findFile(filePath)
                    ?: executionContext.throwException(
                        ActionException {
                            "File \"$filePath\" not found"
                        },
                    )
                file.renameTo(newName)
            }
            function("copyToDir") { args ->
                logInfo("directory.copyToDir() called")
                val srcPath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No source path parameter provided to 'copyToDir'"
                        },
                    )
                val destDirPath = args.getString(1)
                    ?: executionContext.throwException(
                        ActionException {
                            "No destination directory parameter provided to 'copyToDir'"
                        },
                    )
                val srcFile = directoryHandle.findFile(srcPath)
                    ?: executionContext.throwException(
                        ActionException {
                            "File \"$srcPath\" not found"
                        },
                    )
                if (srcFile.isDirectory) {
                    executionContext.throwException(
                        ActionException {
                            "Copying directories is not supported"
                        },
                    )
                }
                val destDir = if (destDirPath.isEmpty()) {
                    directoryHandle.getRootDirectory()
                } else {
                    directoryHandle.findFile(destDirPath)
                }
                if (destDir == null || !destDir.isDirectory) {
                    executionContext.throwException(
                        ActionException {
                            "Destination directory \"$destDirPath\" not found"
                        },
                    )
                }
                val srcName = srcFile.name
                    ?: executionContext.throwException(
                        ActionException {
                            "Source file has no name"
                        },
                    )
                val destFilePath = if (destDirPath.isEmpty()) srcName else "$destDirPath/$srcName"
                val destUri = directoryHandle.getFileUriForWriting(destFilePath)
                contentResolver.openInputStream(srcFile.uri)!!
                    .use { input ->
                        contentResolver.openOutputStream(destUri, "wt")!!
                            .use { output ->
                                input.copyTo(output)
                            }
                    }
                Unit
            }
            function("moveToDir") { args ->
                logInfo("directory.moveToDir() called")
                val srcPath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No source path parameter provided to 'moveToDir'"
                        },
                    )
                val destDirPath = args.getString(1)
                    ?: executionContext.throwException(
                        ActionException {
                            "No destination directory parameter provided to 'moveToDir'"
                        },
                    )
                val srcFile = directoryHandle.findFile(srcPath)
                    ?: executionContext.throwException(
                        ActionException {
                            "File \"$srcPath\" not found"
                        },
                    )
                if (srcFile.isDirectory) {
                    executionContext.throwException(
                        ActionException {
                            "Moving directories is not supported"
                        },
                    )
                }
                val destDir = if (destDirPath.isEmpty()) {
                    directoryHandle.getRootDirectory()
                } else {
                    directoryHandle.findFile(destDirPath)
                }
                if (destDir == null || !destDir.isDirectory) {
                    executionContext.throwException(
                        ActionException {
                            "Destination directory \"$destDirPath\" not found"
                        },
                    )
                }
                val srcName = srcFile.name
                    ?: executionContext.throwException(
                        ActionException {
                            "Source file has no name"
                        },
                    )
                val destFilePath = if (destDirPath.isEmpty()) srcName else "$destDirPath/$srcName"
                val destUri = directoryHandle.getFileUriForWriting(destFilePath)
                contentResolver.openInputStream(srcFile.uri)!!
                    .use { input ->
                        contentResolver.openOutputStream(destUri, "wt")!!
                            .use { output ->
                                input.copyTo(output)
                            }
                    }
                srcFile.delete()
                Unit
            }
            function("zip") { args ->
                logInfo("directory.zip() called")
                val sourcePath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No source path parameter provided to 'zip'"
                        },
                    )
                val zipPath = args.getString(1)
                    ?: executionContext.throwException(
                        ActionException {
                            "No zip path parameter provided to 'zip'"
                        },
                    )
                val options = args.getObject(2)
                zip(executionContext, directoryHandle, sourcePath, zipPath, options)
            }
            function("unzip") { args ->
                logInfo("directory.unzip() called")
                val zipPath = args.getString(0)
                    ?: executionContext.throwException(
                        ActionException {
                            "No zip path parameter provided to 'unzip'"
                        },
                    )
                val destDirPath = args.getString(1) ?: ""
                val options = args.getObject(2)
                unzip(executionContext, directoryHandle, zipPath, destDirPath, options)
            }
        }
    }

    private suspend fun getDirectoryHandle(directoryNameOrId: String, executionContext: ExecutionContext): DirectoryHandle {
        if (directoryNameOrId == TEMPORARY_DIRECTORY_ID) {
            return getTemporaryDirectoryHandle(executionContext)
        }

        val workingDirectory = try {
            workingDirectoryRepository.getWorkingDirectoryByNameOrId(directoryNameOrId)
        } catch (_: NoSuchElementException) {
            throw ActionException {
                "Directory \"${directoryNameOrId}\" not found"
            }
        }
        workingDirectoryRepository.touchWorkingDirectory(workingDirectory.id)
        val directory = workingDirectoryUtil.getDocumentFile(workingDirectory)
        if (directory == null || !directory.isDirectory) {
            throw ActionException {
                "Directory \"${workingDirectory.name}\" is not mounted"
            }
        }

        return object : DirectoryHandle {
            override fun getFileUriForReading(filePath: String): Uri =
                directory.findFileFromPath(filePath)
                    ?.uri
                    ?: executionContext.throwException(
                        ActionException {
                            "File \"$filePath\" not found in directory \"${workingDirectory.name}\""
                        },
                    )

            override fun getFileUriForWriting(filePath: String): Uri =
                directory.findOrCreateFileFromPath(filePath)
                    ?.uri
                    ?: executionContext.throwException(
                        ActionException {
                            "File \"$filePath\" not found in directory \"${workingDirectory.name}\""
                        },
                    )

            override fun findFile(filePath: String): DocumentFile? =
                directory.findFileFromPath(filePath)

            override fun findOrCreateDirectory(filePath: String): DocumentFile? =
                directory.findOrCreateDirectoryFromPath(filePath)

            override fun getRootDirectory(): DocumentFile? = directory

            override fun isReadOnly(): Boolean = false
        }
    }

    private fun getTemporaryDirectoryHandle(executionContext: ExecutionContext): DirectoryHandle =
        object : DirectoryHandle {
            override fun getFileUriForReading(filePath: String): Uri =
                executionContext.fileUploadResult?.getFiles()
                    ?.find { it.id == filePath || it.fileName == filePath }
                    ?.data
                    ?: executionContext.throwException(
                        ActionException {
                            "No file with name or id \"$filePath\" found"
                        },
                    )

            override fun getFileUriForWriting(filePath: String): Uri =
                executionContext.throwException(
                    ActionException {
                        "Selected files are readonly"
                    },
                )

            override fun findFile(filePath: String): DocumentFile? =
                executionContext.fileUploadResult?.getFiles()
                    ?.find { it.id == filePath || it.fileName == filePath }
                    ?.let { DocumentFile.fromSingleUri(context, it.data) }

            override fun findOrCreateDirectory(filePath: String): DocumentFile? =
                executionContext.throwException(
                    ActionException {
                        "Selected files are readonly"
                    },
                )

            override fun getRootDirectory(): DocumentFile? = null

            override fun isReadOnly(): Boolean = true
        }

    private fun zip(
        executionContext: ExecutionContext,
        directoryHandle: DirectoryHandle,
        sourcePath: String,
        zipPath: String,
        options: Map<String, Any?>?,
    ): JsObject {
        val password = options?.get("password")?.toString()?.takeIf { it.isNotEmpty() }
        val flatten = options?.get("flatten")?.toString()?.toBoolean() == true
        val conflict = readConflictOption(options, executionContext)

        val sourceFile = directoryHandle.findFile(sourcePath)
            ?: executionContext.throwException(
                ActionException {
                    "File or directory \"$sourcePath\" not found"
                },
            )

        val zipUri = directoryHandle.getFileUriForWriting(zipPath)
        val usedEntryNames = mutableSetOf<String>()
        val conflicts = mutableListOf<String>()
        var fileCount = 0

        val zipParameters = ZipParameters().apply {
            compressionMethod = CompressionMethod.DEFLATE
            if (password != null) {
                isEncryptFiles = true
                encryptionMethod = EncryptionMethod.AES
                aesKeyStrength = AesKeyStrength.KEY_STRENGTH_256
            }
        }

        ZipOutputStream(
            context.contentResolver.openOutputStream(zipUri, "wt")!!,
            password?.toCharArray(),
        ).use { out ->
            fun addFile(file: DocumentFile, entryName: String) {
                val name = file.name ?: return
                val finalName = resolveEntryName(
                    baseName = if (flatten) name else entryName,
                    conflict = conflict,
                    usedNames = usedEntryNames,
                    conflicts = conflicts,
                    executionContext = executionContext,
                )
                zipParameters.fileNameInZip = finalName
                out.putNextEntry(zipParameters)
                context.contentResolver.openInputStream(file.uri)!!
                    .use { input ->
                        input.copyTo(out)
                    }
                out.closeEntry()
                fileCount++
            }

            fun addDirectory(dir: DocumentFile, prefix: String) {
                for (child in dir.listFiles()) {
                    val childName = child.name ?: continue
                    val childPath = if (prefix.isEmpty()) childName else "$prefix/$childName"
                    if (child.isDirectory) {
                        addDirectory(child, childPath)
                    } else {
                        addFile(child, childPath)
                    }
                }
            }

            if (sourceFile.isDirectory) {
                addDirectory(sourceFile, "")
            } else {
                addFile(sourceFile, sourceFile.name ?: "")
            }
        }

        val size = directoryHandle.findFile(zipPath)?.length() ?: 0L
        return executionContext.scriptingEngine.buildJsObject {
            property("files", fileCount)
            property("size", size)
            property("zipPath", zipPath)
            stringListProperty("conflicts", conflicts)
        }
    }

    private fun unzip(
        executionContext: ExecutionContext,
        directoryHandle: DirectoryHandle,
        zipPath: String,
        destDirPath: String,
        options: Map<String, Any?>?,
    ): JsObject {
        val password = options?.get("password")?.toString()?.takeIf { it.isNotEmpty() }
        val flatten = options?.get("flatten")?.toString()?.toBoolean() == true
        val conflict = readConflictOption(options, executionContext)

        val zipFile = directoryHandle.findFile(zipPath)
            ?: executionContext.throwException(
                ActionException {
                    "Zip file \"$zipPath\" not found"
                },
            )

        val destDir = if (destDirPath.isEmpty()) {
            directoryHandle.getRootDirectory()
        } else {
            directoryHandle.findOrCreateDirectory(destDirPath)
        }
        if (destDir == null || !destDir.isDirectory) {
            executionContext.throwException(
                ActionException {
                    "Destination directory \"$destDirPath\" not found"
                },
            )
        }

        val writtenPaths = mutableSetOf<String>()
        val extracted = mutableListOf<String>()
        val conflicts = mutableListOf<JsObject>()

        ZipInputStream(
            context.contentResolver.openInputStream(zipFile.uri)!!,
            password?.toCharArray(),
        ).use { stream ->
            while (true) {
                val entry = stream.getNextEntry(null, true) ?: break
                val entryName = entry.fileName?.takeIf { it.isNotEmpty() } ?: continue
                val relative = sanitizeEntryPath(entryName)
                if (relative == null) {
                    logInfo("Skipping unsafe zip entry: $entryName")
                    continue
                }
                val isDirectoryEntry = entry.isDirectory || relative.endsWith("/")
                val cleanRelative = relative.trimEnd('/')
                if (cleanRelative.isEmpty()) {
                    continue
                }
                if (flatten && isDirectoryEntry) {
                    continue
                }
                val targetRelative = if (flatten) {
                    cleanRelative.substringAfterLast('/')
                } else {
                    cleanRelative
                }
                if (isDirectoryEntry) {
                    val fullDirPath = if (destDirPath.isEmpty()) targetRelative else "$destDirPath/$targetRelative"
                    directoryHandle.findOrCreateDirectory(fullDirPath)
                    continue
                }

                val (finalRelative, action) = resolveUnzipConflict(
                    targetRelative = targetRelative,
                    destDirPath = destDirPath,
                    conflict = conflict,
                    writtenPaths = writtenPaths,
                    directoryHandle = directoryHandle,
                    executionContext = executionContext,
                )
                if (action != null) {
                    conflicts.add(
                        executionContext.scriptingEngine.buildJsObject {
                            property("original", targetRelative)
                            property("written", finalRelative)
                            property("action", action)
                        },
                    )
                }
                val fullDestPath = if (destDirPath.isEmpty()) finalRelative else "$destDirPath/$finalRelative"
                val destUri = directoryHandle.getFileUriForWriting(fullDestPath)
                context.contentResolver.openOutputStream(destUri, "wt")!!
                    .use { output ->
                        stream.copyTo(output)
                    }
                writtenPaths.add(finalRelative)
                extracted.add(fullDestPath)
            }
        }

        return executionContext.scriptingEngine.buildJsObject {
            stringListProperty("extracted", extracted)
            objectListProperty("conflicts", conflicts)
        }
    }

    private fun readConflictOption(options: Map<String, Any?>?, executionContext: ExecutionContext): String {
        val value = options?.get("conflict")?.toString() ?: return CONFLICT_OVERWRITE
        if (value != CONFLICT_OVERWRITE && value != CONFLICT_RENAME && value != CONFLICT_ERROR) {
            executionContext.throwException(
                ActionException {
                    "Invalid conflict option \"$value\" (expected overwrite, rename or error)"
                },
            )
        }
        return value
    }

    private fun resolveEntryName(
        baseName: String,
        conflict: String,
        usedNames: MutableSet<String>,
        conflicts: MutableList<String>,
        executionContext: ExecutionContext,
    ): String {
        if (baseName !in usedNames) {
            usedNames.add(baseName)
            return baseName
        }
        conflicts.add(baseName)
        return when (conflict) {
            CONFLICT_RENAME -> {
                var candidate = baseName
                var n = 1
                while (candidate in usedNames) {
                    candidate = appendSuffix(baseName, n)
                    n++
                }
                usedNames.add(candidate)
                candidate
            }
            CONFLICT_ERROR -> executionContext.throwException(
                ActionException {
                    "Duplicate file name \"$baseName\" while creating zip"
                },
            )
            else -> baseName
        }
    }

    private fun resolveUnzipConflict(
        targetRelative: String,
        destDirPath: String,
        conflict: String,
        writtenPaths: MutableSet<String>,
        directoryHandle: DirectoryHandle,
        executionContext: ExecutionContext,
    ): Pair<String, String?> {
        fun isTaken(relative: String): Boolean {
            if (relative in writtenPaths) {
                return true
            }
            val fullPath = if (destDirPath.isEmpty()) relative else "$destDirPath/$relative"
            return directoryHandle.findFile(fullPath) != null
        }
        if (!isTaken(targetRelative)) {
            return targetRelative to null
        }
        return when (conflict) {
            CONFLICT_RENAME -> {
                var candidate = targetRelative
                var n = 1
                while (isTaken(candidate)) {
                    candidate = appendSuffix(targetRelative, n)
                    n++
                }
                candidate to CONFLICT_RENAME
            }
            CONFLICT_ERROR -> executionContext.throwException(
                ActionException {
                    "File \"$targetRelative\" already exists in destination directory"
                },
            )
            else -> targetRelative to CONFLICT_OVERWRITE
        }
    }

    private fun appendSuffix(name: String, n: Int): String {
        val dotIndex = name.lastIndexOf('.')
        return if (dotIndex > 0) {
            "${name.substring(0, dotIndex)}_$n${name.substring(dotIndex)}"
        } else {
            "${name}_$n"
        }
    }

    private fun sanitizeEntryPath(fileName: String): String? {
        val normalized = fileName.replace('\\', '/')
        if (normalized.startsWith("/") || Regex("^[A-Za-z]:/").containsMatchIn(normalized)) {
            return null
        }
        if (normalized.split('/').any { it == "." || it == ".." }) {
            return null
        }
        return normalized
    }

    private fun DocumentFile.findFileFromPath(filePath: String): DocumentFile? {
        var fileHandle: DocumentFile = this
        filePath.split('/').forEach { fileName ->
            fileHandle = fileHandle.findFile(fileName)
                ?: return null
        }
        return fileHandle
    }

    private fun DocumentFile.findOrCreateFileFromPath(filePath: String): DocumentFile? {
        var fileHandle: DocumentFile = this
        val parts = filePath.split('/')
        parts.forEachIndexed { index, fileName ->
            if (fileName == "." || fileName == "..") {
                return null
            }
            fileHandle = fileHandle.findFile(fileName)
                ?: (
                    if (index != parts.lastIndex) {
                        fileHandle.createDirectory(fileName)
                    } else {
                        fileHandle.createFile(
                            determineMimeType(fileName),
                            fileName,
                        )
                    }
                    )
                ?: return null
        }
        return fileHandle
    }

    private fun DocumentFile.findOrCreateDirectoryFromPath(filePath: String): DocumentFile? {
        var fileHandle: DocumentFile = this
        filePath.split('/').forEach { fileName ->
            if (fileName == "." || fileName == "..") {
                return null
            }
            fileHandle = fileHandle.findFile(fileName)
                ?: fileHandle.createDirectory(fileName)
                ?: return null
        }
        return fileHandle
    }

    private fun determineMimeType(fileName: String): String =
        File(fileName).extension.takeUnlessEmpty()?.let { extension ->
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        }
            ?: "text/plain"

    interface DirectoryHandle {
        fun getFileUriForReading(filePath: String): Uri

        fun getFileUriForWriting(filePath: String): Uri

        fun findFile(filePath: String): DocumentFile?

        fun findOrCreateDirectory(filePath: String): DocumentFile?

        fun getRootDirectory(): DocumentFile?

        fun isReadOnly(): Boolean
    }

    data class Params(
        val directoryNameOrId: String,
    )

    companion object {
        private const val TEMPORARY_DIRECTORY_ID = ""
        private const val CONFLICT_OVERWRITE = "overwrite"
        private const val CONFLICT_RENAME = "rename"
        private const val CONFLICT_ERROR = "error"
    }
}
