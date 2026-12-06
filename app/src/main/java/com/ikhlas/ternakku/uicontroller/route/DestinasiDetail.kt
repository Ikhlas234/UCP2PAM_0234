package com.ikhlas.ternakku.uicontroller.route

import com.ikhlas.ternakku.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = R.string.detail_hewan
    const val ID_HEWAN = "id_hewan"
    const val itemIdArg = ID_HEWAN
    val routeWithArgs = "$route/{$ID_HEWAN}"
}
