package com.ikhlas.ternakku.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikhlas.ternakku.R
import com.ikhlas.ternakku.modeldata.DataHewan
import com.ikhlas.ternakku.uicontroller.route.DestinasiDetail
import com.ikhlas.ternakku.uicontroller.viewmodel.DetailViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.PenyediaViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.STATUS_TERSEDIA
import com.ikhlas.ternakku.uicontroller.viewmodel.StatusUIDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val coroutineScope = rememberCoroutineScope()

    // Ambil data terbaru setiap kali halaman ini dibuka (juga setelah kembali dari Edit)
    LaunchedEffect(Unit) {
        viewModel.getSatuHewan()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            val hewan = (viewModel.statusUIDetail as? StatusUIDetail.Success)?.hewan
            if (hewan != null) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(hewan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_hewan)
                    )
                }
            }
        }
    ) { innerPadding ->
        ItemDetailsBody(
            statusUIDetail = viewModel.statusUIDetail,
            pesanHapus = viewModel.pesanHapus,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusSatuHewan()) navigateBack()
                }
            },
            retryAction = viewModel::getSatuHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
        )
    }
}

@Composable
fun ItemDetailsBody(
    statusUIDetail: StatusUIDetail,
    pesanHapus: String?,
    onDelete: () -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        var deleteConfirmationRequired by remember { mutableStateOf(false) }

        when (statusUIDetail) {
            is StatusUIDetail.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            is StatusUIDetail.Success -> {
                ItemDetails(
                    dataHewan = statusUIDetail.hewan,
                    modifier = Modifier.fillMaxWidth()
                )
                if (pesanHapus != null) {
                    Text(
                        text = pesanHapus,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                OutlinedButton(
                    onClick = { deleteConfirmationRequired = true },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.delete))
                }
                if (deleteConfirmationRequired) {
                    DeleteConfirmationDialog(
                        onDeleteConfirm = {
                            deleteConfirmationRequired = false
                            onDelete()
                        },
                        onDeleteCancel = { deleteConfirmationRequired = false }
                    )
                }
            }

            is StatusUIDetail.Error -> ErrorScreen(
                pesan = statusUIDetail.pesan,
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ItemDetails(
    dataHewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
        ) {
            ComponentDetailsRow(
                labelResID = R.string.nama1,
                itemDetail = dataHewan.nama
            )
            ComponentDetailsRow(
                labelResID = R.string.jenis1,
                itemDetail = dataHewan.jenis
            )
            ComponentDetailsRow(
                labelResID = R.string.tanggal_lahir1,
                itemDetail = formatTanggal(dataHewan.tanggalLahir) ?: stringResource(R.string.tidak_diisi)
            )
            ComponentDetailsRow(
                labelResID = R.string.harga1,
                itemDetail = formatRupiah(dataHewan.harga)
            )
            ComponentDetailsRow(
                labelResID = R.string.status1,
                itemDetail = stringResource(
                    if (dataHewan.status == STATUS_TERSEDIA) R.string.tersedia else R.string.terjual
                )
            )
        }
    }
}

@Composable
fun ComponentDetailsRow(
    labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(text = stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(R.string.tanya)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes))
            }
        }
    )
}
