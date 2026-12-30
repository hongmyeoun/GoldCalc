package com.hongmyeoun.goldcalc.view.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.common.ImageReturn.goldImage

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun GoldImage(
    gold: Int,
    isBound: Boolean = false,
    modifier: Modifier = Modifier.size(25.dp)
) {
    Box(modifier = modifier) {
        GlideImage(
            modifier = Modifier.fillMaxSize(),
            model = goldImage(gold),
            contentDescription = "골드"
        )
        if (isBound) {
            GlideImage(
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-4).dp, y = 4.dp),
                model = R.drawable.bounded,
                contentDescription = "귀속 배지"
            )
        }
    }
}