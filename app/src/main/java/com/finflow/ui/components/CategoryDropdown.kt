package com.finflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finflow.domain.model.Category
import com.finflow.ui.theme.ColorBorder
import com.finflow.ui.theme.ColorPrimary
import com.finflow.ui.theme.ColorSecondaryBg
import com.finflow.ui.theme.ColorSurface
import com.finflow.ui.theme.ColorTextMain
import com.finflow.ui.theme.ColorTextMuted

@Composable
fun CategoryDropdown(
    selectedCategoryName: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    categories: List<Category>,
    onSelectCategory: (Category) -> Unit,
    onCreateCustomCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "CATEGORY",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = ColorTextMuted,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable { onToggleExpand() }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isPlaceholder = selectedCategoryName.isBlank() || selectedCategoryName == "Select category"
                Text(
                    text = if (isPlaceholder) "Select category" else selectedCategoryName,
                    fontSize = 14.sp,
                    fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.Medium,
                    color = if (isPlaceholder) ColorTextMuted else ColorTextMain
                )
                VectorIcon(
                    icon = FinFlowIcon.CHEVRON_DOWN,
                    tint = ColorTextMuted,
                    size = 16.dp
                )
            }
        }

        if (isExpanded) {
            Spacer(modifier = Modifier.height(8.dp))
            CategorySearchPanel(
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                selectedCategoryName = selectedCategoryName,
                categories = categories,
                onSelectCategory = onSelectCategory,
                onCreateCustomCategory = onCreateCustomCategory
            )
        }
    }
}

@Composable
fun CategorySearchPanel(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryName: String,
    categories: List<Category>,
    onSelectCategory: (Category) -> Unit,
    onCreateCustomCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val trimmedQuery = searchQuery.trim()
    val filtered = if (trimmedQuery.isEmpty()) {
        categories
    } else {
        categories.filter { it.name.contains(trimmedQuery, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorSurface, RoundedCornerShape(16.dp))
            .border(1.dp, ColorBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        // Search Input Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VectorIcon(
                    icon = FinFlowIcon.SEARCH,
                    tint = ColorTextMuted,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search category...",
                            fontSize = 13.sp,
                            color = ColorTextMuted
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = ColorTextMain,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(ColorPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onSearchQueryChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        VectorIcon(
                            icon = FinFlowIcon.CLOSE,
                            tint = ColorTextMuted,
                            size = 14.dp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty() && trimmedQuery.isNotEmpty()) {
            // Screen 4B State: Tidak ditemukan + "+ Category Baru \"<Query>\""
            Text(
                text = "Tidak ditemukan",
                fontSize = 13.sp,
                color = ColorTextMuted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = ColorBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                    .border(1.dp, ColorBorder, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onCreateCustomCategory(trimmedQuery) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "+ Category Baru \"$trimmedQuery\"",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMain
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                filtered.forEach { cat ->
                    val isSelected = cat.name.equals(selectedCategoryName, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ColorSecondaryBg else Color.Transparent)
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cat.name,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) ColorTextMain else Color(0xFF475569)
                        )
                        if (isSelected) {
                            VectorIcon(
                                icon = FinFlowIcon.CHECK,
                                tint = ColorTextMain,
                                size = 16.dp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = ColorBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        if (trimmedQuery.isNotEmpty()) {
                            onCreateCustomCategory(trimmedQuery)
                        } else {
                            onSearchQueryChange("Laundry")
                        }
                    }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+ Category Baru",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMain
                )
            }
        }
    }
}
