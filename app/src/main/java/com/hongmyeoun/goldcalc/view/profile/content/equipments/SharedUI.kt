package com.hongmyeoun.goldcalc.view.profile.content.equipments

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.viewModel.profile.EquipmentVM

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun EquipmentIcon(
    type: String,
    viewModel: EquipmentVM
) {
    GlideImage(
        modifier = Modifier
            .size(56.dp),
        model = viewModel.nullEquipmentIcon(type),
        contentDescription = "장비 아이콘",
    )
    Spacer(modifier = Modifier.height(4.dp))
}
