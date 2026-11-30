package com.executive.vms.model

data class Estate(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: EstateCategory,
    val isOpenForVisitors: Boolean = true,
    val gateInfo: String,
    val gateStatus: String,
    val tag1: String,
    val tag2: String,
    val iconType: IconType
)

enum class IconType {
    HOUSE,
    BUILDING,
    TREE_COMMUNITY
}
