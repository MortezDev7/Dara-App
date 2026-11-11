package com.x7.dara.ui.components.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.x7.dara.model.database.transaction.TransactionEntity
import com.x7.dara.ui.theme.SurfacePrimary
import com.x7.dara.ui.theme.TextPrimary
import com.x7.dara.ui.theme.TextSecondary
import com.x7.dara.ui.theme.TextTertiary
import com.x7.dara.utils.money.MoneyUtils.formatAmount

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    categoryName: String,
    iconRes: Int?,
    iconColor: Color,
    totalAmount: Long,
    onClick: () -> Unit,
) {
    val percentage = calculateTransactionPercentage(
        transactionAmount = transaction.amount,
        totalAmount = totalAmount
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfacePrimary)
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(25.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(TextTertiary)
            )
        }

        Spacer(Modifier.width(7.dp))

        Text(
            text = categoryName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        val percentText = String.format(java.util.Locale("fa", "IR"), "%.0f", percentage) + "%"

        Text(
            text = percentText,
            modifier = Modifier.width(64.dp),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Left,
            maxLines = 1
        )

        Text(
            text = "${transaction.amount.formatAmount()} ریال",
            modifier = Modifier.width(120.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}

private fun calculateTransactionPercentage(
    transactionAmount: Long,
    totalAmount: Long
): Double {
    if (totalAmount <= 0L) return 0.0
    return transactionAmount.toDouble() / totalAmount.toDouble() * 100
}