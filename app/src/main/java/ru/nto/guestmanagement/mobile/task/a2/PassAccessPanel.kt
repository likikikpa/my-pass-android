package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.statusColor

@Composable
@NonSkippableComposable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val status = calculatePassStatus(data.pass, data.scans, timeProvider.now())
    val (labelResource, colorId) = when (status) {
        PassStatus.ACTIVE -> R.string.pass_status_active to R.color.status_active
        PassStatus.NOT_STARTED -> R.string.pass_status_not_started to R.color.status_not_started
        PassStatus.EXPIRED -> R.string.pass_status_expired to R.color.status_expired
        PassStatus.EXHAUSTED -> R.string.pass_status_exhausted to R.color.status_exhausted
        PassStatus.BLOCKED -> R.string.pass_status_blocked to R.color.status_blocked
    }
    val statusColor = colorResource(colorId)
    val badgeShape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(labelResource),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .testTag(TestIds.PASS_STATUS)
                .statusColor(statusColor)
                .background(statusColor.copy(alpha = 0.14f), badgeShape)
                .border(1.dp, statusColor, badgeShape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
        if (status == PassStatus.ACTIVE) {
            PassQr(content = data.pass.qrCode)
        } else {
            Text(
                text = stringResource(R.string.qr_unavailable),
                modifier = Modifier.testTag(TestIds.PASS_QR_HIDDEN),
            )
        }
    }
}
