package com.hongmyeoun.goldcalc.view.home.content.contentItem.imgContentItem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.lostArkApi.CharacterResourceMapper
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.navigation.Screen
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.common.profileTemplate.ItemLevelOrCombatPower
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.home.HomeContentVM

@Composable
fun ImgContent(
    character: Character,
    cardViewModel: HomeContentVM,
    navController: NavHostController
) {
    Column(
        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp, start = 8.dp, end = 8.dp)
    ) {
        ImgContentTop(character, cardViewModel, navController)
        CharacterImg(character)
        ImgContentBottom(character)
    }
}

@Composable
private fun ImgContentTop(
    character: Character,
    cardViewModel: HomeContentVM,
    navController: NavHostController
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
            text = character.serverName,
            style = titleTextStyle(fontSize = 15.sp)
        )

        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                modifier = Modifier.size(35.dp),
                onClick = { cardViewModel.onAvatarClick(character) }
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    tint = Color.White,
                    contentDescription = "이미지 변경"
                )
            }

            IconButton(
                modifier = Modifier.size(35.dp),
                onClick = { navController.navigate(Screen.Homework.moveWithName(character.name)) }
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    tint = Color.White,
                    contentDescription = "설정",
                )
            }
        }
    }
}
@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun CharacterImg(character: Character) {
    val effectiveMode = if (character.avatarImage == 0 && character.characterImage.isNullOrEmpty()) {
        1
    } else {
        character.avatarImage
    }

    Box {
        if (effectiveMode == 0) {
            GlideImage(
                model = character.characterImage,
                contentScale = ContentScale.FillWidth,
                contentDescription = "캐릭터 이미지"
            )
        } else {
            val illustUrl = if (effectiveMode == 1) {
                CharacterResourceMapper.getCharacterIllust1URL(character.className)
            } else {
                CharacterResourceMapper.getCharacterIllust2URL(character.className)
            }
            val transform = CharacterResourceMapper.getIllustTransform(character.className, effectiveMode)

            Box(
                modifier = Modifier
                    .background(
                        color = LightGrayBG.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clip(RoundedCornerShape(8.dp)) // 액자 밖으로 넘치는 부분 자동 잘라내기
            ) {
                GlideImage(
                    modifier = Modifier
                        .offset(x = transform.offsetX.dp, y = transform.offsetY.dp)
                        .scale(transform.scale),
                    model = illustUrl,
                    contentScale = ContentScale.Inside,
                    contentDescription = "캐릭터 이미지"
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun ImgContentBottom(character: Character) {
    Box(
        modifier = Modifier
            .padding(top = 8.dp, start = 8.dp, end = 8.dp)
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            if (character.title != null) {
                Text(
                    text = character.title,
                    style = normalTextStyle(fontSize = 11.sp)
                )
            }
            Text(
                text = character.name,
                style = titleTextStyle()
            )
            Text(
                text = character.className,
                style = normalTextStyle(fontSize = 13.sp)
            )
        }

        Box(
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Column {
                Text(
                    text = "아이템 레벨",
                    style = normalTextStyle(fontSize = 11.sp)
                )
                ItemLevelOrCombatPower(
                    level = character.itemLevel,
                    noSpace = true
                )

                Column(
                    modifier = Modifier.align(Alignment.End),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldImage(
                            gold = character.weeklyGold,
                            isBound = false,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = character.weeklyGold.formatWithCommas(),
                            style = titleTextStyle(fontSize = 14.sp),
                        )
                    }

                    if (character.boundWeeklyGold > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldImage(
                                gold = character.boundWeeklyGold,
                                isBound = true,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = character.boundWeeklyGold.formatWithCommas(),
                                style = titleTextStyle(fontSize = 14.sp),
                                color = com.hongmyeoun.goldcalc.ui.theme.PurpleQual
                            )
                        }
                    }
                }
            }
        }
    }
}