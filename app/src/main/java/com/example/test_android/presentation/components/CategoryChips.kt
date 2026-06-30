package com.example.test_android.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.test_android.R
import com.example.test_android.domain.model.NoteCategory

@Composable
fun CategoryChips(
    selectedCategory: NoteCategory?,
    onCategorySelected: (NoteCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf(
        null to stringResource(R.string.category_all),
        NoteCategory.WORK to stringResource(R.string.category_work),
        NoteCategory.PERSONAL to stringResource(R.string.category_personal),
        NoteCategory.IDEAS to stringResource(R.string.category_ideas),
        NoteCategory.SHOPPING to stringResource(R.string.category_shopping)
    )

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { (category, label) ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(label) }
            )
        }
    }
}
