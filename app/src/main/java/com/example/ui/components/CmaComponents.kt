package com.example.ui.components

import android.text.Spanned
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import com.example.R
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGoldDeep
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandMidTeal
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CmaBrandLogoImage(
    modifier: Modifier = Modifier,
    contentDescription: String = "CMA ZONE logo"
) {
    Image(
        painter = painterResource(id = R.drawable.cma_zone_logo),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun CmaBrandIconEmblem(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "CMA ZONE emblem"
) {
    Image(
        painter = painterResource(id = R.drawable.cma_zone_app_icon),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun CmaTaglineRow(
    onDarkSurface: Boolean = true,
    modifier: Modifier = Modifier
) {
    val words = listOf("Learn", "Practice", "Evaluate", "Improve")
    val textColor = if (onDarkSurface) BrandWarmOffWhite else BrandEmeraldTeal
    val dotColor = if (onDarkSurface) BrandMetallicGold else BrandGoldDeep
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        words.forEachIndexed { index, word ->
            Text(
                text = word,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                fontWeight = FontWeight.SemiBold
            )
            if (index < words.lastIndex) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 7.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CmaTopBar(
    subtitle: String,
    userEmail: String? = null,
    onBack: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = BrandEmeraldTeal,
                titleContentColor = BrandPureWhite,
                navigationIconContentColor = BrandPureWhite,
                actionIconContentColor = BrandBrightGold
            ),
            navigationIcon = {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("top_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BrandBrightGold
                        )
                    }
                }
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onBack == null) {
                        CmaBrandLogoImage(
                            modifier = Modifier
                                .height(36.dp)
                                .width(56.dp),
                            contentDescription = "CMA ZONE"
                        )
                    } else {
                        CmaBrandIconEmblem(
                            size = 30.dp,
                            contentDescription = "CMA ZONE"
                        )
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = if (onBack == null) "CMA ZONE" else subtitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (onBack == null) subtitle else "CMA ZONE · Official Portal",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandBrightGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            actions = {
                trailingAction?.invoke()
                if (!userEmail.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandDarkTeal,
                        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.45f)),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            text = userEmail.substringBefore("@"),
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandWarmOffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                if (onSignOut != null) {
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = BrandBrightGold
                        )
                    }
                }
            }
        )
        HorizontalDivider(
            thickness = 1.5.dp,
            color = BrandMetallicGold.copy(alpha = 0.45f)
        )
    }
}

@Composable
fun CmaScreenBanner(
    eyebrow: String,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    modifier: Modifier = Modifier,
    extraContent: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = BrandEmeraldTeal,
        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.42f)),
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(BrandEmeraldTeal, BrandMidTeal, BrandDarkTeal)
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BrandMetallicGold)
                        )
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandBrightGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!badgeText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandMetallicGold
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandDarkTeal,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrandPureWhite
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandWarmOffWhite.copy(alpha = 0.88f)
                    )
                }
                if (extraContent != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    extraContent()
                }
            }
        }
    }
}

@Composable
fun CmaGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = BrandMetallicGold,
            contentColor = BrandDarkTeal,
            disabledContainerColor = BrandMetallicGold.copy(alpha = 0.4f),
            disabledContentColor = BrandDarkTeal.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier.defaultMinSize(minHeight = 50.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingIcon()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CmaDropdownField(
    label: String,
    selectedValue: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val displayLabel = options.firstOrNull { it.first == selectedValue }?.second ?: selectedValue

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandEmeraldTeal,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = BrandEmeraldTeal
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (key, text) ->
                DropdownMenuItem(
                    text = { Text(text, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelected(key)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun CountdownTimerBadge(
    label: String,
    isUrgent: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isUrgent) MaterialTheme.colorScheme.errorContainer else BrandDarkTeal,
        contentColor = if (isUrgent) MaterialTheme.colorScheme.error else BrandBrightGold,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUrgent) MaterialTheme.colorScheme.error else BrandMetallicGold.copy(alpha = 0.65f)
        ),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = "Timer",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionNavigatorGrid(
    labels: List<String>,
    activeIndex: Int,
    answeredIndices: Set<Int>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { idx, label ->
            val isActive = idx == activeIndex
            val isAnswered = idx in answeredIndices
            val bg = when {
                isActive -> BrandMetallicGold
                isAnswered -> BrandEmeraldTeal
                else -> BrandWarmOffWhite
            }
            val fg = when {
                isActive -> BrandDarkTeal
                isAnswered -> BrandPureWhite
                else -> MaterialTheme.colorScheme.onSurface
            }
            val borderColor = when {
                isActive -> BrandBrightGold
                isAnswered -> BrandEmeraldTeal
                else -> MaterialTheme.colorScheme.outline
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .border(if (isActive) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("nav_q_$idx")
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = fg,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FormattedQuestionText(
    plainText: String,
    htmlText: String? = null,
    modifier: Modifier = Modifier
) {
    val displayText = remember(plainText, htmlText) {
        if (!htmlText.isNullOrBlank()) {
            val spanned: Spanned = HtmlCompat.fromHtml(htmlText, HtmlCompat.FROM_HTML_MODE_COMPACT)
            spanned.toString().trim().ifEmpty { plainText }
        } else {
            plainText
        }
    }
    Text(
        text = displayText,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
fun EyebrowLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = BrandGoldDeep,
        modifier = modifier
    )
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}
