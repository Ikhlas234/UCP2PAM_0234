package com.ikhlas.ternakku.uicontroller.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikhlas.ternakku.R
import com.ikhlas.ternakku.modeldata.DataHewan
import com.ikhlas.ternakku.uicontroller.route.DestinasiHome
import com.ikhlas.ternakku.uicontroller.viewmodel.HomeViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.PenyediaViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.STATUS_TERSEDIA
import com.ikhlas.ternakku.uicontroller.viewmodel.StatusUiHewan
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    onDetailClick: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val context = LocalContext.current
    var konfirmasiLogout by remember { mutableStateOf(false) }

    // Ambil data terbaru setiap kali halaman ini dibuka
    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    // Jika token ditolak server, kembali ke halaman login
    LaunchedEffect(viewModel.listHewan) {
        if (viewModel.listHewan is StatusUiHewan.SesiHabis) {
            Toast.makeText(context, R.string.sesi_berakhir, Toast.LENGTH_SHORT).show()
            onLogout()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { konfirmasiLogout = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        },
    ) { innerPadding ->
        HomeBody(
            statusUiHewan = viewModel.listHewan,
            username = viewModel.username,
            kataKunci = viewModel.kataKunci,
            onKataKunciChange = viewModel::updateKataKunci,
            cariHewan = viewModel::cariHewan,
            onHewanClick = onDetailClick,
            retryAction = viewModel::loadHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }

    if (konfirmasiLogout) {
        AlertDialog(
            onDismissRequest = { konfirmasiLogout = false },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text(stringResource(R.string.tanya_logout)) },
            dismissButton = {
                TextButton(onClick = { konfirmasiLogout = false }) {
                    Text(stringResource(R.string.no))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiLogout = false
                    viewModel.logout()
                    onLogout()
                }) {
                    Text(stringResource(R.string.yes))
                }
            }
        )
    }
}

