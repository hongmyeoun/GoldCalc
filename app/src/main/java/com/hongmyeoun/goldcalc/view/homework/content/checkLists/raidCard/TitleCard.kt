package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.ImageReturn
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.GoldImage

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun TitleCard(
    raidImg: Int? = null,
    tradeableGold: Int,
    boundGold: Int,
    raidContent: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        if (raidImg != null) {
            GlideImage(
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth,
                model = raidImg,
                contentDescription = "던전 아이콘"
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                // 둘 다 0원일 때는 유통골드 0원 1줄만 표시
                if (tradeableGold == 0 && boundGold == 0) {
                    TitleGoldRow(gold = 0, isBound = false)
                } else {
                    if (tradeableGold > 0) {
                        TitleGoldRow(gold = tradeableGold, isBound = false)
                    }
                    if (tradeableGold > 0 && boundGold > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    if (boundGold > 0) {
                        TitleGoldRow(gold = boundGold, isBound = true)
                    }
                }
            }
        }
    }

    raidContent()
}

@Composable
private fun TitleGoldRow(gold: Int, isBound: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        GoldImage(
            gold = gold,
            isBound = isBound,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = gold.formatWithCommas(),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}