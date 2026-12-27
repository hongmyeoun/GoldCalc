package com.hongmyeoun.goldcalc.viewModel.profile

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.profile.Common
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassiveNode
import com.hongmyeoun.goldcalc.ui.theme.ArkPassiveEnlightenment
import com.hongmyeoun.goldcalc.ui.theme.ArkPassiveEvolution
import com.hongmyeoun.goldcalc.ui.theme.ArkPassiveLeap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ArkPassiveVM : ViewModel() {
    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog

    private val _isDetail = MutableStateFlow(false)
    val isDetail: StateFlow<Boolean> = _isDetail

    private val _selectedItemName = MutableStateFlow<String?>(null)
    private val _selectedItemIcon = MutableStateFlow<String?>(null)
    private val _selectedItemTooltip = MutableStateFlow<String?>(null)
    val selectedItemName: StateFlow<String?> = _selectedItemName
    val selectedItemIcon: StateFlow<String?> = _selectedItemIcon
    val selectedItemTooltip: StateFlow<String?> = _selectedItemTooltip

    fun showItemDetail(name: String, icon: String, tooltip: String) {
        _selectedItemName.value = name
        _selectedItemIcon.value = icon
        _selectedItemTooltip.value = tooltip
        _showDialog.value = true
    }

    fun onDetailClicked() {
        _isDetail.value = !_isDetail.value
    }

    private val _arkPassiveNodeName = MutableStateFlow("")

    fun onDismissRequest() {
        _arkPassiveNodeName.value = ""
        _showDialog.value = false
        _selectedItemName.value = null
        _selectedItemIcon.value = null
        _selectedItemTooltip.value = null
    }

    fun onClicked(name: String) {
        _arkPassiveNodeName.value = name
        _showDialog.value = true
    }

    fun getArkPassive(arkPassiveNodes: List<ArkPassiveNode>): ArkPassiveNode? {
        return arkPassiveNodes.find { it.name == _arkPassiveNodeName.value }
    }

    fun parseArkPassiveTooltip(tooltipStr: String): Pair<String, String> {
        var title = ""
        var description = ""
        try {
            val json = com.google.gson.JsonParser.parseString(tooltipStr).asJsonObject
            for (i in 0..15) {
                val key = Common.currentElementKey(i)
                if (json.has(key)) {
                    val element = json.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
                    val type = element?.get("type")?.asString
                    val value = element?.get("value")
                    if (type == "NameTagBox" && value != null && value.isJsonPrimitive) {
                        title = value.asString.replace(Regex("<.*?>"), "").trim()
                    }
                    if (type == "MultiTextBox" && value != null && value.isJsonPrimitive) {
                        description = value.asString
                    }
                    if (value != null && value.isJsonObject) {
                        val subVal = value.asJsonObject
                        if (subVal.has("Element_002")) {
                            val text = subVal.get("Element_002")?.asString
                            if (text != null) description = text
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }
        val cleanDesc = description
            .replace(Regex("(?i)\\|\\|\\s*(<br\\s*/?>)*"), "")
            .replace(Regex("(?i)(<br\\s*/?>)+$"), "")
            .trim()
        return Pair(title, cleanDesc)
    }

    fun textColor(type: String): Color {
        return when (type) {
            "진화" -> ArkPassiveEvolution
            "깨달음" -> ArkPassiveEnlightenment
            else -> ArkPassiveLeap
        }
    }

    fun arkPassiveIcon(type: String) : Int {
        return when (type) {
            "진화" -> R.drawable.ico_arkpassive_evolution
            "깨달음" -> R.drawable.ico_arkpassive_enlightenment
            else -> R.drawable.ico_arkpassive_leap
        }
    }
}
