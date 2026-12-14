package io.reader.rebuild.features.settings

import com.reader.core.protocol.CoreInfoData
import com.reader.core.protocol.EmptyParams
import com.reader.core.protocol.ImportLocalBookFinalizeData
import com.reader.core.protocol.ImportLocalBookFinalizeParams
import com.reader.core.protocol.ImportLocalBookParseDataKind
import com.reader.core.protocol.ImportLocalBookParseParamsKind
import com.reader.core.protocol.ImportLocalBookRollbackToken
import com.reader.core.protocol.M4ImportLocalBookRollbackToken
import com.reader.core.protocol.M4LibraryPackageInspectData
import com.reader.core.protocol.M4LibraryPackageInspectParams
import com.reader.core.protocol.M4LibraryPackageRestoreApplyData
import com.reader.core.protocol.M4LibraryPackageRestoreApplyParams
import com.reader.core.protocol.M4LibraryPackageRestoreStatusData
import com.reader.core.protocol.M4LibraryPackageRestoreStatusParams
import com.reader.core.protocol.M4LibraryResourceRestoreBinding
import com.reader.core.protocol.M4LibraryResourceRestoreData
import com.reader.core.protocol.M4LibraryResourceRestoreStatusParams
import com.reader.core.protocol.M4LocalBookImportData
import com.reader.core.protocol.M4LocalBookOriginalExpectationData
import com.reader.core.protocol.M4RuntimeStorageBackupCreateData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreParams
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusData
import com.reader.core.protocol.M4RuntimeStorageBackupRestoreStatusParams
import com.reader.core.protocol.ReaderCommandMethod
import com.reader.core.protocol.ReaderM1
import com.reader.core.protocol.ReaderM4
import com.reader.core.protocol.ReaderProtocolJson
import com.reader.core.protocol.ReaderRPC
import com.reader.core.protocol.RuntimeStorageExportParams
import io.reader.rebuild.core.CoreRuntimeActor
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Required
import kotlinx.serialization.Serializable

/**
 * The small typed surface used by M4 orchestration. Production uses [CoreReaderM4Transport];
 * tests can provide an in-memory implementation without parsing protocol JSON.
 */
internal interface ReaderM4Transport {
    suspend fun inspect(params: M4LibraryPackageInspectParams): M4LibraryPackageInspectData
    suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams): M4LibraryPackageRestoreApplyData
    suspend fun restoreStatus(params: M4LibraryPackageRestoreStatusParams): M4LibraryPackageRestoreStatusData
    suspend fun resourceStatus(params: M4LibraryResourceRestoreStatusParams): M4LibraryResourceRestoreData
    suspend fun resourcePersist(params: ReaderM4ResourcePersistParams): M4LibraryResourceRestoreData
    suspend fun importParse(params: ReaderM4ResourceParseParams): ReaderM4ResourceParseData
    suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData
    suspend fun coreInfo(): CoreInfoData
    suspend fun storageExport(): ReaderM4StorageExportData =
        error("runtime.storage.export is unavailable")
    suspend fun storageApply(params: ReaderM4StorageApplyParams): ReaderM4StorageApplyData =
        error("runtime.storage.apply is unavailable")
    suspend fun backupCreate(): M4RuntimeStorageBackupCreateData
    suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams): M4RuntimeStorageBackupRestoreData
    suspend fun backupRestoreStatus(
        params: M4RuntimeStorageBackupRestoreStatusParams,
    ): M4RuntimeStorageBackupRestoreStatusData
}

internal class CoreReaderM4Transport(private val core: CoreRuntimeActor) : ReaderM4Transport {
    override suspend fun inspect(params: M4LibraryPackageInspectParams) =
        core.call(ReaderM4.libraryPackageInspect, params)

    override suspend fun restoreApply(params: M4LibraryPackageRestoreApplyParams) =
        core.call(ReaderM4.libraryPackageRestoreApply, params)

    override suspend fun restoreStatus(params: M4LibraryPackageRestoreStatusParams) =
        core.call(ReaderM4.libraryPackageRestoreStatus, params)

    override suspend fun resourceStatus(params: M4LibraryResourceRestoreStatusParams) =
        core.call(ReaderM4.libraryResourceRestoreStatus, params)

    override suspend fun resourcePersist(params: ReaderM4ResourcePersistParams) =
        core.call(ReaderM4ResourceRpc.persist, params)

    override suspend fun importParse(params: ReaderM4ResourceParseParams) =
        core.call(ReaderM4ResourceRpc.parse, params)

    override suspend fun importFinalize(token: M4ImportLocalBookRollbackToken): ImportLocalBookFinalizeData {
        val compatible = ReaderProtocolJson.decodeFromString<ImportLocalBookRollbackToken>(
            ReaderProtocolJson.encodeToString(token),
        )
        return core.call(ReaderM1.importFinalize, ImportLocalBookFinalizeParams(compatible))
    }

    override suspend fun coreInfo() = core.call(ReaderM1.coreInfo, EmptyParams())

    override suspend fun storageExport(): ReaderM4StorageExportData =
        core.call(ReaderM4StorageSnapshotRpc.export, RuntimeStorageExportParams)

    override suspend fun storageApply(params: ReaderM4StorageApplyParams): ReaderM4StorageApplyData =
        core.call(ReaderM4StorageSnapshotRpc.apply, params)

    override suspend fun backupCreate() =
        core.call(ReaderM4.runtimeStorageBackupCreate, com.reader.core.protocol.M4RuntimeStorageBackupCreateParams())

    override suspend fun backupRestore(params: M4RuntimeStorageBackupRestoreParams) =
        core.call(ReaderM4.runtimeStorageBackupRestore, params)

    override suspend fun backupRestoreStatus(params: M4RuntimeStorageBackupRestoreStatusParams) =
        core.call(ReaderM4.runtimeStorageBackupRestoreStatus, params)
}

@Serializable
internal data class ReaderM4StorageSnapshotManifest(
    val schemaVersion: Int,
    val bytes: Long,
    val checksum: String,
    val exportedAt: Long,
)

@Serializable
internal data class ReaderM4StorageExportData(
    val manifest: ReaderM4StorageSnapshotManifest,
    val payload: String,
)

@Serializable
internal data class ReaderM4StorageApplyParams(
    val manifest: ReaderM4StorageSnapshotManifest,
    val payload: String,
)

@Serializable
internal data class ReaderM4StorageApplyData(
    val applied: Boolean,
    val manifest: ReaderM4StorageSnapshotManifest,
    val revision: String? = null,
)

/*
 * The frozen generated LocalBookParseParams model does not expose the two
 * resource-restore-only fields even though Core's pinned wire schema does.
 * These local typed models carry the exact fields without hand-editing the
 * generated protocol file.
 */
@Serializable
internal data class ReaderM4ResourceParseParams(
    @Required
    val kind: ImportLocalBookParseParamsKind = ImportLocalBookParseParamsKind.LOCAL_BOOK,
    val input: ReaderM4ResourceParseInput,
)

@Serializable
internal data class ReaderM4ResourceParseInput(
    val bookId: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val originalExpectation: M4LocalBookOriginalExpectationData? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val resourceRestoreBinding: M4LibraryResourceRestoreBinding? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val title: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val author: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val fileName: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val filePath: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val text: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val bytesBase64: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val format: String? = null,
)

@Serializable
internal data class ReaderM4ResourceParseData(
    @Required
    val kind: ImportLocalBookParseDataKind = ImportLocalBookParseDataKind.LOCAL_BOOK,
    val preview: ReaderM4ResourcePreview,
)

@Serializable
internal data class ReaderM4ResourcePreview(
    val input: ReaderM4ResourceParseInput,
    val summary: M4LocalBookImportData,
    val contentSha256: String,
)

@Serializable
internal data class ReaderM4ResourcePersistParams(
    val binding: M4LibraryResourceRestoreBinding,
    val parsed: ReaderM4ResourceParseData,
)

private object ReaderM4ResourceRpc {
    val parse: ReaderRPC<ReaderM4ResourceParseParams, ReaderM4ResourceParseData> = ReaderRPC(
        ReaderCommandMethod.IMPORT_PARSE,
        ReaderM4ResourceParseParams.serializer(),
        ReaderM4ResourceParseData.serializer(),
    )

    val persist: ReaderRPC<ReaderM4ResourcePersistParams, M4LibraryResourceRestoreData> = ReaderRPC(
        ReaderCommandMethod.LIBRARY_RESOURCE_RESTORE_PERSIST,
        ReaderM4ResourcePersistParams.serializer(),
        M4LibraryResourceRestoreData.serializer(),
    )
}

private object ReaderM4StorageSnapshotRpc {
    val export: ReaderRPC<RuntimeStorageExportParams, ReaderM4StorageExportData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_STORAGE_EXPORT,
        RuntimeStorageExportParams.serializer(),
        ReaderM4StorageExportData.serializer(),
    )

    val apply: ReaderRPC<ReaderM4StorageApplyParams, ReaderM4StorageApplyData> = ReaderRPC(
        ReaderCommandMethod.RUNTIME_STORAGE_APPLY,
        ReaderM4StorageApplyParams.serializer(),
        ReaderM4StorageApplyData.serializer(),
    )
}
