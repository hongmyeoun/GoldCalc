package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.view.common.GoldImage

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun TitleCard(
    raidImg: Int? = null,
    title: String = "",
    iconImg: Int? = null,
    tradeableGold: Int,
    boundGold: Int,
    raidContent: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        // 1. 기존 배경 이미지 유지
        if (raidImg != null) {
            GlideImage(
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                model = raidImg,
                contentDescription = "던전 배경 이미지"
            )
        }

        // 2. 좌측: 반투명 다크 라운디드 박스 + 아이콘 + 타이틀
        if (iconImg != null || title.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 12.dp)
                    .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (iconImg != null) {
                    GlideImage(
                        model = iconImg,
                        contentDescription = title,
                        modifier = Modifier.size(24.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                if (title.isNotEmpty()) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // 3. 우측: 반투명 다크 라운디드 박스 + 유통 / 귀속 골드
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (tradeableGold == 0 && boundGold == 0) {
                TitleGoldRow(gold = 0, isBound = false)
            } else {
                if (tradeableGold > 0) {
                    TitleGoldRow(gold = tradeableGold, isBound = false)
                }
                if (boundGold > 0) {
                    TitleGoldRow(gold = boundGold, isBound = true)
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
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = gold.formatWithCommas(),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


//package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard
//
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
//import com.bumptech.glide.integration.compose.GlideImage
//import com.hongmyeoun.goldcalc.model.common.formatWithCommas
//import com.hongmyeoun.goldcalc.view.common.GoldImage
//
//@OptIn(ExperimentalGlideComposeApi::class)
//@Composable
//fun TitleCard(
//    raidImg: Int? = null,
//    title: String = "",
//    iconImg: Int? = null,
//    tradeableGold: Int,
//    boundGold: Int,
//    raidContent: @Composable () -> Unit
//) {
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(56.dp)
//    ) {
//        // 1. 기존 배경 이미지 유지
//        if (raidImg != null) {
//            GlideImage(
//                modifier = Modifier.fillMaxSize(),
//                contentScale = ContentScale.Crop,
//                model = raidImg,
//                contentDescription = "던전 배경 이미지"
//            )
//        }
//
//        // 2. 좌측: 아이콘 + 타이틀 텍스트 오버레이
//        Row(
//            modifier = Modifier
//                .align(Alignment.CenterStart)
//                .padding(start = 16.dp),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            if (iconImg != null) {
//                GlideImage(
//                    model = iconImg,
//                    contentDescription = title,
//                    modifier = Modifier.size(28.dp),
//                    contentScale = ContentScale.Fit
//                )
//            }
//            if (title.isNotEmpty()) {
//                Text(
//                    text = title,
//                    fontSize = 15.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.White
//                )
//            }
//        }
//
//        // 3. 우측: 유통 / 귀속 골드 가로 1줄
//        Row(
//            modifier = Modifier
//                .align(Alignment.CenterEnd)
//                .padding(end = 16.dp),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(10.dp)
//        ) {
//            if (tradeableGold == 0 && boundGold == 0) {
//                TitleGoldRow(gold = 0, isBound = false)
//            } else {
//                if (tradeableGold > 0) {
//                    TitleGoldRow(gold = tradeableGold, isBound = false)
//                }
//                if (boundGold > 0) {
//                    TitleGoldRow(gold = boundGold, isBound = true)
//                }
//            }
//        }
//    }
//
//    raidContent()
//}
//
//@Composable
//private fun TitleGoldRow(gold: Int, isBound: Boolean) {
//    Row(
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        GoldImage(
//            gold = gold,
//            isBound = isBound,
//            modifier = Modifier.size(18.dp)
//        )
//        Spacer(modifier = Modifier.width(5.dp))
//        Text(
//            text = gold.formatWithCommas(),
//            color = Color.White,
//            fontSize = 14.sp,
//            fontWeight = FontWeight.Bold
//        )
//    }
//}
//
//
////package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard
////
////import androidx.compose.foundation.layout.Arrangement
////import androidx.compose.foundation.layout.Box
////import androidx.compose.foundation.layout.Row
////import androidx.compose.foundation.layout.Spacer
////import androidx.compose.foundation.layout.fillMaxSize
////import androidx.compose.foundation.layout.fillMaxWidth
////import androidx.compose.foundation.layout.height
////import androidx.compose.foundation.layout.padding
////import androidx.compose.foundation.layout.size
////import androidx.compose.foundation.layout.width
////import androidx.compose.material3.Text
////import androidx.compose.runtime.Composable
////import androidx.compose.ui.Alignment
////import androidx.compose.ui.Modifier
////import androidx.compose.ui.graphics.Color
////import androidx.compose.ui.layout.ContentScale
////import androidx.compose.ui.text.font.FontWeight
////import androidx.compose.ui.unit.dp
////import androidx.compose.ui.unit.sp
////import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
////import com.bumptech.glide.integration.compose.GlideImage
////import com.hongmyeoun.goldcalc.model.common.formatWithCommas
////import com.hongmyeoun.goldcalc.view.common.GoldImage
////
////@OptIn(ExperimentalGlideComposeApi::class)
////@Composable
////fun TitleCard(
////    raidImg: Int? = null,
////    tradeableGold: Int,
////    boundGold: Int,
////    raidContent: @Composable () -> Unit
////) {
////// TitleCard.kt의 Box 및 GlideImage 부분 교체
////    Box(
////        modifier = Modifier.fillMaxWidth()
////    ) {
////        if (raidImg != null) {
////            GlideImage(
////                modifier = Modifier.fillMaxWidth(),
////                contentScale = ContentScale.FillWidth,
////                model = raidImg,
////                contentDescription = "던전 아이콘"
////            )
////            Row(
////                modifier = Modifier
////                    .align(Alignment.CenterEnd)
////                    .padding(end = 16.dp),
////                verticalAlignment = Alignment.CenterVertically,
////                horizontalArrangement = Arrangement.spacedBy(10.dp)
////            ) {
////                if (tradeableGold == 0 && boundGold == 0) {
////                    TitleGoldRow(gold = 0, isBound = false)
////                } else {
////                    if (tradeableGold > 0) {
////                        TitleGoldRow(gold = tradeableGold, isBound = false)
////                    }
////                    if (boundGold > 0) {
////                        TitleGoldRow(gold = boundGold, isBound = true)
////                    }
////                }
////            }
////        }
////    }
////
////    raidContent()
////}
////
////@Composable
////private fun TitleGoldRow(gold: Int, isBound: Boolean) {
////    Row(
////        verticalAlignment = Alignment.CenterVertically
////    ) {
////        GoldImage(
////            gold = gold,
////            isBound = isBound,
////            modifier = Modifier.size(18.dp)
////        )
////        Spacer(modifier = Modifier.width(5.dp))
////        Text(
////            text = gold.formatWithCommas(),
////            color = Color.White,
////            fontSize = 14.sp,
////            fontWeight = FontWeight.Bold
////        )
////    }
////}
////
////
//////package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard
//////
//////import androidx.compose.foundation.layout.Arrangement
//////import androidx.compose.foundation.layout.Box
//////import androidx.compose.foundation.layout.Column
//////import androidx.compose.foundation.layout.Row
//////import androidx.compose.foundation.layout.Spacer
//////import androidx.compose.foundation.layout.fillMaxWidth
//////import androidx.compose.foundation.layout.height
//////import androidx.compose.foundation.layout.padding
//////import androidx.compose.foundation.layout.size
//////import androidx.compose.foundation.layout.width
//////import androidx.compose.material3.Text
//////import androidx.compose.runtime.Composable
//////import androidx.compose.ui.Alignment
//////import androidx.compose.ui.Modifier
//////import androidx.compose.ui.graphics.Color
//////import androidx.compose.ui.layout.ContentScale
//////import androidx.compose.ui.text.font.FontWeight
//////import androidx.compose.ui.unit.dp
//////import androidx.compose.ui.unit.sp
//////import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
//////import com.bumptech.glide.integration.compose.GlideImage
//////import com.hongmyeoun.goldcalc.model.common.formatWithCommas
//////import com.hongmyeoun.goldcalc.view.common.GoldImage
//////
//////@OptIn(ExperimentalGlideComposeApi::class)
//////@Composable
//////fun TitleCard(
//////    raidImg: Int? = null,
//////    tradeableGold: Int,
//////    boundGold: Int,
//////    raidContent: @Composable () -> Unit
//////) {
//////    Box(
//////        modifier = Modifier
//////            .fillMaxWidth()
//////    ) {
//////        if (raidImg != null) {
//////            GlideImage(
//////                modifier = Modifier.fillMaxWidth(),
//////                contentScale = ContentScale.FillWidth,
//////                model = raidImg,
//////                contentDescription = "던전 아이콘"
//////            )
//////            Column(
//////                modifier = Modifier
//////                    .align(Alignment.CenterEnd)
//////                    .padding(end = 16.dp),
//////                horizontalAlignment = Alignment.End,
//////                verticalArrangement = Arrangement.Center
//////            ) {
//////                // 둘 다 0원일 때는 유통골드 0원 1줄만 표시
//////                if (tradeableGold == 0 && boundGold == 0) {
//////                    TitleGoldRow(gold = 0, isBound = false)
//////                } else {
//////                    if (tradeableGold > 0) {
//////                        TitleGoldRow(gold = tradeableGold, isBound = false)
//////                    }
//////                    if (tradeableGold > 0 && boundGold > 0) {
//////                        Spacer(modifier = Modifier.height(2.dp))
//////                    }
//////                    if (boundGold > 0) {
//////                        TitleGoldRow(gold = boundGold, isBound = true)
//////                    }
//////                }
//////            }
//////        }
//////    }
//////
//////    raidContent()
//////}
//////
//////@Composable
//////private fun TitleGoldRow(gold: Int, isBound: Boolean) {
//////    Row(
//////        verticalAlignment = Alignment.CenterVertically
//////    ) {
//////        GoldImage(
//////            gold = gold,
//////            isBound = isBound,
//////            modifier = Modifier.size(20.dp)
//////        )
//////        Spacer(modifier = Modifier.width(6.dp))
//////        Text(
//////            text = gold.formatWithCommas(),
//////            color = Color.White,
//////            fontSize = 15.sp,
//////            fontWeight = FontWeight.SemiBold
//////        )
//////    }
//////}