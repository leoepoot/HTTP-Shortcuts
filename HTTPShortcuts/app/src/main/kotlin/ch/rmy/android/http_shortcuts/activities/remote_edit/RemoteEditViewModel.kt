package ch.rmy.android.http_shortcuts.activities.remote_edit

import android.app.Application
import androidx.core.net.toUri
import androidx.lifecycle.viewModelScope
import ch.rmy.android.framework.extensions.context
import ch.rmy.android.framework.extensions.logException
import ch.rmy.android.framework.utils.localization.Localizable
import ch.rmy.android.framework.utils.localization.StringResLocalizable
import ch.rmy.android.framework.viewmodel.BaseViewModel
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.data.settings.DeviceLocalPreferences
import ch.rmy.android.http_shortcuts.data.settings.UserPreferences
import ch.rmy.android.http_shortcuts.http.HttpClientFactory
import ch.rmy.android.http_shortcuts.import_export.Exporter
import ch.rmy.android.http_shortcuts.import_export.ImportException
import ch.rmy.android.http_shortcuts.import_export.Importer
import ch.rmy.android.http_shortcuts.navigation.NavigationDestination.RemoteEdit.RESULT_CHANGES_IMPORTED
import ch.rmy.android.http_shortcuts.utils.ShortcutUpdateWorker
import ch.rmy.android.http_shortcuts.utils.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class RemoteEditViewModel
@Inject
constructor(
    application: Application,
    private val userPreferences: UserPreferences,
    private val deviceLocalPreferences: DeviceLocalPreferences,
    private val exporter: Exporter,
    private val importer: Importer,
    private val httpClientFactory: HttpClientFactory,
    private val shortcutUpdateWorkerStarter: ShortcutUpdateWorker.Starter,
) : BaseViewModel<Unit, RemoteEditViewState>(application) {

    private var currentJob: Job? = null

    private var serverUrl: String
        get() = userPreferences.remoteEditServerUrl ?: REMOTE_BASE_URL
        set(value) {
            userPreferences.remoteEditServerUrl = value
            viewModelScope.launch {
                updateViewState {
                    copy(serverUrl = value)
                }
            }
        }

    private var deviceId: String
        get() = deviceLocalPreferences.deviceId
        set(value) {
            if (value.isNotEmpty()) {
                deviceLocalPreferences.deviceId = value
            }
            viewModelScope.launch {
                updateViewState {
                    copy(deviceId = value)
                }
            }
        }

    private var password: String
        get() = userPreferences.remoteEditPassword ?: ""
        set(value) {
            userPreferences.remoteEditPassword = value
            viewModelScope.launch {
                updateViewState {
                    copy(password = value)
                }
            }
        }

    private var changesImported = false

    private fun getRemoteBaseUrl() =
        serverUrl.toUri()

    override suspend fun initialize(data: Unit): RemoteEditViewState {
        startDiscovery(pickThreshold = 2)
        return RemoteEditViewState(
            deviceId = deviceId,
            password = password,
            serverUrl = serverUrl,
            discoveryState = DiscoveryState.Discovering,
        )
    }

    private fun startDiscovery(pickThreshold: Int) {
        viewModelScope.launch {
            updateViewState {
                copy(discoveryState = DiscoveryState.Discovering)
            }
            try {
                val editors = RemoteEditDiscovery.discover()
                if (editors.isNotEmpty()) {
                    val selected = editors.first()
                    userPreferences.remoteEditServerUrl = selected.baseUrl
                    updateViewState {
                        copy(
                            serverUrl = selected.baseUrl,
                            discoveredInstances = editors,
                            discoveryState = DiscoveryState.Success(selected.name),
                            dialogState = if (editors.size >= pickThreshold) {
                                RemoteEditDialogState.SelectServer
                            } else {
                                dialogState
                            },
                        )
                    }
                } else {
                    updateViewState {
                        copy(discoveryState = DiscoveryState.Failed)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logException(e)
                updateViewState {
                    copy(discoveryState = DiscoveryState.Failed)
                }
            }
        }
    }

    fun onSelectServerClicked() = runAction {
        startDiscovery(pickThreshold = 1)
    }

    fun onServerSelected(instance: DiscoveredEditor) = runAction {
        userPreferences.remoteEditServerUrl = instance.baseUrl
        updateViewState {
            copy(
                serverUrl = instance.baseUrl,
                discoveryState = DiscoveryState.Success(instance.name),
                dialogState = null,
            )
        }
    }

    fun onChangeRemoteHostButtonClicked() = runAction {
        updateViewState {
            copy(
                dialogState = RemoteEditDialogState.EditServerUrl(
                    currentServerAddress = serverUrl,
                ),
            )
        }
    }

    fun onServerUrlChange(value: String) = runAction {
        if (value.isNotEmpty() && !Validation.isValidHttpUrl(value.toUri())) {
            showErrorDialog(StringResLocalizable(R.string.error_invalid_remote_edit_host_url))
            skipAction()
        }
        serverUrl = value
        hideDialog()
    }

    fun onPasswordChanged(password: String) = runAction {
        this@RemoteEditViewModel.password = password.take(100)
    }

    fun onDeviceIdChanged(deviceId: String) = runAction {
        this@RemoteEditViewModel.deviceId = deviceId.take(100)
    }

    fun onServerUrlChanged(value: String) = runAction {
        userPreferences.remoteEditServerUrl = value
        updateViewState {
            copy(serverUrl = value, discoveryState = DiscoveryState.Idle)
        }
    }

    fun onUploadButtonClicked() = runAction {
        if (viewState.canUpload) {
            startUpload()
        }
    }

    private fun startUpload() {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            val dialogJob = showProgressDialogAsync(R.string.remote_edit_upload_in_progress)
            try {
                getRemoteEditManager().upload(deviceId, password)
                showSnackbar(R.string.message_remote_edit_upload_successful)
            } catch (e: CancellationException) {
                throw e
            } catch (e: RemoteEditException) {
                showErrorDialog(e.error)
            } catch (e: Exception) {
                logException(e)
                showErrorDialog(StringResLocalizable(R.string.error_remote_edit_upload))
            } finally {
                dialogJob.cancel()
                hideProgressDialog()
            }
        }
    }

    fun onDownloadButtonClicked() = runAction {
        if (viewState.canDownload) {
            startDownload()
        }
    }

    private fun startDownload() {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            val dialogJob = showProgressDialogAsync(R.string.remote_edit_download_in_progress)
            try {
                getRemoteEditManager().download(deviceId, password)
                changesImported = true
                showSnackbar(R.string.message_remote_edit_download_successful)
                shortcutUpdateWorkerStarter.invoke()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ImportException) {
                showErrorDialog(Localizable.create { it.getString(R.string.error_remote_edit_download) + " " + e.message })
            } catch (e: RemoteEditException) {
                showErrorDialog(e.error)
            } catch (e: Exception) {
                logException(e)
                showErrorDialog(StringResLocalizable(R.string.error_remote_edit_download))
            } finally {
                dialogJob.cancel()
                hideProgressDialog()
            }
        }
    }

    private fun getRemoteEditManager() =
        RemoteEditManager(
            context = context,
            client = httpClientFactory.getClient(context),
            baseUrl = getRemoteBaseUrl()
                .buildUpon()
                .appendEncodedPath(REMOTE_API_PATH)
                .build(),
            exporter = exporter,
            importer = importer,
        )

    private fun CoroutineScope.showProgressDialogAsync(message: Int): Deferred<Unit> =
        async {
            delay(INVISIBLE_PROGRESS_THRESHOLD)
            updateViewState {
                copy(dialogState = RemoteEditDialogState.Progress(StringResLocalizable(message)))
            }
        }

    private suspend fun hideProgressDialog() {
        updateViewState {
            if (dialogState is RemoteEditDialogState.Progress) {
                copy(dialogState = null)
            } else {
                this
            }
        }
    }

    fun onDialogDismissalRequested() = runAction {
        currentJob?.cancel()
        hideDialog()
    }

    private suspend fun hideDialog() {
        updateViewState {
            copy(dialogState = null)
        }
    }

    private suspend fun showErrorDialog(message: Localizable) {
        updateViewState {
            copy(
                dialogState = RemoteEditDialogState.Error(message),
            )
        }
    }

    fun onBackPressed() = runAction {
        closeScreen(result = if (changesImported) RESULT_CHANGES_IMPORTED else null)
    }

    companion object {

        private val INVISIBLE_PROGRESS_THRESHOLD = 400.milliseconds

        private const val REMOTE_BASE_URL = "https://http-shortcuts.rmy.ch/editor"
        private const val REMOTE_API_PATH = "api/files/"
    }
}
