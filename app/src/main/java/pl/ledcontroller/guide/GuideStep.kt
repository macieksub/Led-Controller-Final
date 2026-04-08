package pl.ledcontroller.guide

import androidx.annotation.DrawableRes

data class GuideStep(
    @DrawableRes
    val imageRes: Int,
//    @StringRes
//    val description: Int
    val description : String
)