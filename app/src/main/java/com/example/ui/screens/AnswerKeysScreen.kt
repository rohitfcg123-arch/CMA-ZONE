package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AnswerKeyDocument
import com.example.ui.components.CmaScreenBanner
import com.example.ui.components.CmaTopBar
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.SectionCard
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun AnswerKeysScreen(
    documents: List<AnswerKeyDocument>,
    initialAttempt: String?,
    onBack: () -> Unit
) {
    var selectedId by remember(documents, initialAttempt) {
        val matched = initialAttempt?.let { att ->
            documents.firstOrNull { it.attempt.equals(att, ignoreCase = true) }?.id
        }
        mutableStateOf(matched ?: documents.firstOrNull()?.id.orEmpty())
    }
    val activeDoc = remember(documents, selectedId) {
        documents.firstOrNull { it.id == selectedId } ?: documents.firstOrNull()
    }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "Verified ICMAI Suggested Answers",
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CmaScreenBanner(
                        eyebrow = "SECTION A ANSWER KEYS · PAPER 16",
                        title = activeDoc?.title?.let {
                            if (it.contains("Paper 16", ignoreCase = true)) it else "Paper 16 – $it"
                        } ?: "Paper 16 – Strategic Cost Management",
                        subtitle = activeDoc?.subtitle ?: "Verified Section A answer keys (Dec 2023 – June 2026). June 2026 key included; matching question paper pending upload.",
                        badgeText = activeDoc?.attempt?.uppercase()
                    )
                }

                item {
                    SectionCard {
                        EyebrowLabel("SELECT ATTEMPT")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            documents.forEach { doc ->
                                FilterChip(
                                    selected = doc.id == activeDoc?.id,
                                    onClick = { selectedId = doc.id },
                                    label = { Text(doc.attempt) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandMetallicGold,
                                        selectedLabelColor = BrandDarkTeal
                                    )
                                )
                            }
                        }
                        if (!activeDoc?.sourceNote.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = activeDoc?.sourceNote.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(activeDoc?.rows.orEmpty()) { row ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandEmeraldTeal
                            ) {
                                Text(
                                    text = row.questionNo,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandBrightGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandGoldSoft
                            ) {
                                Text(
                                    text = row.optionLetter,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandDarkTeal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            if (row.answerText.isNotBlank()) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = row.answerText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
