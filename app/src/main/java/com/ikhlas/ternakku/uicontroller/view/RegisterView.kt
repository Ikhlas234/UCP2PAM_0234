package com.ikhlas.ternakku.uicontroller.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikhlas.ternakku.R
import com.ikhlas.ternakku.uicontroller.viewmodel.PenyediaViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegisterSukses: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiStateRegister
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(id = R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JudulAuth(subjudul = stringResource(R.string.subjudul_register))

        OutlinedTextField(
            value = uiState.username,
            onValueChange = viewModel::updateUsername,
            label = { Text(stringResource(R.string.username)) },
            isError = uiState.errorUsername != null,
            supportingText = uiState.errorUsername?.let { { Text(it) } },
            enabled = !uiState.sedangMemuat,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(id = R.dimen.padding_small)))
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::updateEmail,
            label = { Text(stringResource(R.string.email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = uiState.errorEmail != null,
            supportingText = uiState.errorEmail?.let { { Text(it) } },
            enabled = !uiState.sedangMemuat,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(id = R.dimen.padding_small)))
        FieldPassword(
            value = uiState.password,
            onValueChange = viewModel::updatePassword,
            enabled = !uiState.sedangMemuat,
            isError = uiState.errorPassword != null,
            supportingText = uiState.errorPassword
        )

        PesanErrorAuth(pesan = uiState.pesanError)

        Spacer(Modifier.height(dimensionResource(id = R.dimen.padding_large)))
        TombolAuth(
            teks = stringResource(R.string.register),
            onClick = {
                viewModel.register {
                    Toast.makeText(context, R.string.registrasi_berhasil, Toast.LENGTH_SHORT).show()
                    onRegisterSukses()
                }
            },
            enabled = uiState.isEntryValid,
            sedangMemuat = uiState.sedangMemuat
        )
        TextButton(onClick = navigateBack, enabled = !uiState.sedangMemuat) {
            Text(stringResource(R.string.sudah_punya_akun))
        }
    }
}
