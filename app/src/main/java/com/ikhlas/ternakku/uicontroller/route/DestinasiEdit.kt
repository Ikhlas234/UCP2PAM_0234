package com.ikhlas.ternakku.uicontroller.route

import com.ikhlas.ternakku.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "item_edit"
    override val titleRes = R.string.edit_hewan
    const val ID_HEWAN = "id_hewan"
    const val itemIdArg = ID_HEWAN
    val routeWithArgs = "$route/{$ID_HEWAN}"
}
