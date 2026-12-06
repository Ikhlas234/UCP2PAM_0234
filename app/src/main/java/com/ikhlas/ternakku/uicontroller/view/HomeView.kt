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

@Composable
fun HomeBody(
    statusUiHewan: StatusUiHewan,
    username: String,
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    cariHewan: (List<DataHewan>) -> List<DataHewan>,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (username.isNotBlank()) {
            Text(
                text = stringResource(R.string.sapaan, username),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(
                    start = dimensionResource(id = R.dimen.padding_medium),
                    top = dimensionResource(id = R.dimen.padding_small)
                )
            )
        }
        KolomPencarian(
            kataKunci = kataKunci,
            onKataKunciChange = onKataKunciChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.padding_medium))
        )
        when (statusUiHewan) {
            is StatusUiHewan.Loading, is StatusUiHewan.SesiHabis ->
                LoadingScreen(modifier = Modifier.fillMaxSize())

            is StatusUiHewan.Success -> {
                val hasil = cariHewan(statusUiHewan.hewan)
                when {
                    statusUiHewan.hewan.isEmpty() -> TeksKosong(
                        teks = stringResource(R.string.deskripsi_no_item),
                        modifier = Modifier.fillMaxSize()
                    )
                    hasil.isEmpty() -> TeksKosong(
                        teks = stringResource(R.string.hasil_cari_kosong, kataKunci),
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> DaftarHewan(
                        itemHewan = hasil,
                        onHewanClick = { onHewanClick(it.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            is StatusUiHewan.Error -> ErrorScreen(
                pesan = statusUiHewan.pesan,
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun KolomPencarian(
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = kataKunci,
        onValueChange = onKataKunciChange,
        placeholder = { Text(stringResource(R.string.cari_hewan)) },
        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (kataKunci.isNotEmpty()) {
                IconButton(onClick = { onKataKunciChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(R.string.hapus_pencarian)
                    )
                }
            }
        },
        singleLine = true,
        modifier = modifier
    )
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
fun ErrorScreen(pesan: String, retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.gagal),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun TeksKosong(teks: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = teks,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large))
        )
    }
}

@Composable
fun DaftarHewan(
    itemHewan: List<DataHewan>,
    onHewanClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = itemHewan, key = { it.id }) { hewan ->
            HewanCard(
                hewan = hewan,
                modifier = Modifier
                    .padding(
                        horizontal = dimensionResource(id = R.dimen.padding_medium),
                        vertical = dimensionResource(id = R.dimen.padding_small)
                    )
                    .clickable { onHewanClick(hewan) }
            )
        }
    }
}

@Composable
fun HewanCard(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                LabelStatus(status = hewan.status)
            }
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun LabelStatus(status: String, modifier: Modifier = Modifier) {
    val tersedia = status == STATUS_TERSEDIA
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (tersedia) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (tersedia) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
        modifier = modifier
    ) {
        Text(
            text = stringResource(if (tersedia) R.string.tersedia else R.string.terjual),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// ---------- Fungsi bantu format tampilan ----------

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")

// 25000000 -> "Rp 25.000.000"
fun formatRupiah(angka: Int): String {
    val format = NumberFormat.getNumberInstance(localeIndonesia)
    return "Rp " + format.format(angka)
}

// "2024-05-10" -> "10 Mei 2024"
fun formatTanggal(tanggal: String?): String? {
    if (tanggal.isNullOrBlank()) return null
    return try {
        LocalDate.parse(tanggal.take(10))
            .format(DateTimeFormatter.ofPattern("d MMMM yyyy", localeIndonesia))
    } catch (e: Exception) {
        tanggal
    }
}
