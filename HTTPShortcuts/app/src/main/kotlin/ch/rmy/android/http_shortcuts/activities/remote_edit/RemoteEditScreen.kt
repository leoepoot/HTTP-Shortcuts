package ch.rmy.android.http_shortcuts.activities.remote_edit

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.components.SimpleScaffold
import ch.rmy.android.http_shortcuts.components.bindViewModel

@Composable
fun RemoteEditScreen() {
    val (viewModel, state) = bindViewModel<RemoteEditViewState, RemoteEditViewModel>()

    BackHandler(state != null) {
        viewModel.onBackPressed()
    }

    SimpleScaffold(
        viewState = state,
        title = stringResource(R.string.settings_remote_edit),
    ) { viewState ->
        RemoteEditContent(
            viewState,
            onPasswordChanged = viewModel::onPasswordChanged,
            onDeviceIdChanged = viewModel::onDeviceIdChanged,
            onServerUrlChanged = viewModel::onServerUrlChanged,
            onSelectServerClicked = viewModel::onSelectServerClicked,
            onUploadButtonClicked = viewModel::onUploadButtonClicked,
            onDownloadButtonClicked = viewModel::onDownloadButtonClicked,
        )
    }

    RemoteEditDialog(
        dialogState = state?.dialogState,
        instances = state?.discoveredInstances ?: emptyList(),
        onDismissRequest = viewModel::onDialogDismissalRequested,
        onServerUrlChange = viewModel::onServerUrlChange,
        onServerSelected = viewModel::onServerSelected,
    )
}
