package com.phi.nance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.phi.nance.domain.model.Category

@Composable
fun CategoryChipRow(
    selected: Category,
    onSelect: (Category) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<Category> = Category.all
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                selected = selected == category,
                onClick  = { onSelect(category) },
                label    = { Text(category.label) },
                leadingIcon = {
                    Icon(
                        painter           = painterResource(category.iconRes),
                        contentDescription = null,
                        modifier          = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}
