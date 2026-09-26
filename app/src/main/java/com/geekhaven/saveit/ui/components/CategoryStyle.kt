package com.phi.nance.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.phi.nance.R
import com.phi.nance.domain.model.Category
import com.phi.nance.ui.theme.CategoryColors

@get:DrawableRes
val Category.iconRes: Int
    get() = when (this) {
        Category.FOOD          -> R.drawable.ic_cat_food
        Category.TRANSPORT     -> R.drawable.ic_cat_transport
        Category.SHOPPING      -> R.drawable.ic_cat_shopping
        Category.ENTERTAINMENT -> R.drawable.ic_cat_entertainment
        Category.HEALTH        -> R.drawable.ic_cat_health
        Category.BILLS         -> R.drawable.ic_cat_bills
        Category.OTHER         -> R.drawable.ic_cat_other
    }

val Category.tint: Color
    get() = CategoryColors[ordinal % CategoryColors.size]
