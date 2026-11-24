package com.creditcardmanager.app.ui.components



import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.background

import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.*

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Check

import androidx.compose.material.icons.filled.Close

import androidx.compose.material3.Icon

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.Surface

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter

import com.creditcardmanager.app.domain.model.DetectedAccount



/**

 * Standardized detected account row for in-category discovery review.

 * Allows users to confirm (add to portfolio) or dismiss findings directly on the actual category page.

 */

@Composable

fun DetectedFinancialAccountRow(

    detected: DetectedAccount,

    categoryIcon: ImageVector,

    accentColor: Color,

    currencySymbol: String = "₹",

    currencyCode: String = "INR",

    onConfirm: () -> Unit,

    onDismiss: () -> Unit

) {

    val balanceText = detected.currentBalanceMinor?.let {

        CurrencyFormatter.format(it, currencySymbol, currencyCode)

    } ?: detected.creditLimitMinor?.let {

        CurrencyFormatter.format(it, currencySymbol, currencyCode)

    }



    Row(

        modifier = Modifier

            .fillMaxWidth()

            .padding(horizontal = 14.dp, vertical = 12.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.SpaceBetween

    ) {

        Row(

            verticalAlignment = Alignment.CenterVertically,

            modifier = Modifier.weight(1f)

        ) {

            Surface(

                shape = RoundedCornerShape(10.dp),

                color = accentColor.copy(alpha = 0.12f),

                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),

                modifier = Modifier.size(40.dp)

            ) {

                Box(

                    contentAlignment = Alignment.Center,

                    modifier = Modifier.fillMaxSize()

                ) {

                    if (detected.bankName.isNotBlank()) {

                        OfficialBankLogo(

                            bankName = detected.bankName,

                            cardName = detected.suggestedNickname,

                            modifier = Modifier

                                .fillMaxSize()

                                .padding(4.dp),

                            useContainer = false

                        )

                    } else {

                        Icon(

                            imageVector = categoryIcon,

                            contentDescription = null,

                            tint = accentColor,

                            modifier = Modifier.size(20.dp)

                        )

                    }

                }

            }



            Spacer(modifier = Modifier.width(12.dp))



            Column(modifier = Modifier.weight(1f)) {

                val rawTitle = detected.suggestedNickname.ifBlank { detected.bankName.ifBlank { "Detected Account" } }

                    .replace("\r", " ")

                    .replace("\n", " ")

                    .replace(Regex("\\s+"), " ")

                    .trim()

                val displayTitle = rawTitle
                    .replace(Regex("""[•·∙*xX.]{2,}\s*\d{3,6}$"""), "")
                    .replace(Regex("""\b(?:A/C|Card|Acc|Account)?\s*[•·∙*xX.]{2,}\s*\d{3,6}\b""", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("""\s*(?:A/C|Card)?\s*[•·∙*xX.]{2,}\s*[A-Za-z0-9]{3,6}""", RegexOption.IGNORE_CASE), "")
                    .trim()
                    .ifBlank { rawTitle }



                Row(

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(6.dp)

                ) {

                    Text(

                        text = displayTitle,

                        fontSize = 14.sp,

                        fontWeight = FontWeight.SemiBold,

                        color = MaterialTheme.colorScheme.onSurface,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis,

                        modifier = Modifier.weight(1f, fill = false)

                    )

                    if (detected.accountOrCardSuffix.isNotBlank() && detected.accountOrCardSuffix.all { it.isDigit() }) {

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = accentColor.copy(alpha = 0.12f),
                            modifier = Modifier.widthIn(min = 40.dp)
                        ) {

                            Text(

                                text = "•••• ${detected.accountOrCardSuffix}",

                                fontSize = 10.sp,

                                fontWeight = FontWeight.Medium,

                                color = accentColor,

                                maxLines = 1,

                                softWrap = false,

                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)

                            )

                        }

                    }

                }



                Spacer(modifier = Modifier.height(2.dp))



                Row(

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(6.dp)

                ) {

                    balanceText?.let {

                        Text(

                            text = it,

                            fontSize = 11.5.sp,

                            color = Color(0xFF10B981),

                            fontWeight = FontWeight.SemiBold

                        )

                    }

                    if (detected.bankName.isNotBlank() && detected.suggestedNickname != detected.bankName) {

                        if (balanceText != null) {

                            Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        }

                        Text(

                            text = detected.bankName,

                            fontSize = 11.sp,

                            color = MaterialTheme.colorScheme.onSurfaceVariant,

                            maxLines = 1,

                            overflow = TextOverflow.Ellipsis

                        )

                    }

                }

            }

        }



        Spacer(modifier = Modifier.width(8.dp))



        Row(

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(6.dp)

        ) {

            // Dismiss Button

            Surface(

                shape = CircleShape,

                color = MaterialTheme.colorScheme.surfaceVariant,

                modifier = Modifier

                    .size(32.dp)

                    .clickable(onClick = onDismiss)

            ) {

                Box(contentAlignment = Alignment.Center) {

                    Icon(

                        imageVector = Icons.Default.Close,

                        contentDescription = "Dismiss",

                        tint = MaterialTheme.colorScheme.onSurfaceVariant,

                        modifier = Modifier.size(16.dp)

                    )

                }

            }



            // Confirm Button

            Surface(

                shape = RoundedCornerShape(8.dp),

                color = accentColor,

                modifier = Modifier.clickable(onClick = onConfirm)

            ) {

                Row(

                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(4.dp)

                ) {

                    Icon(

                        imageVector = Icons.Default.Check,

                        contentDescription = null,

                        tint = Color.White,

                        modifier = Modifier.size(14.dp)

                    )

                    Text(

                        text = "Add",

                        fontSize = 12.sp,

                        fontWeight = FontWeight.Bold,

                        color = Color.White

                    )

                }

            }

        }

    }

}



