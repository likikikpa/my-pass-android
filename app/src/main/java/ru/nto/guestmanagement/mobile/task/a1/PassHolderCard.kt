package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT)

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val from = pass.validFrom
    val to = pass.validTo
    val period = if (from.toLocalDate() == to.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            from.format(dateFormatter),
            from.format(timeFormatter),
            to.format(timeFormatter),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            from.format(dateTimeFormatter),
            to.format(dateTimeFormatter),
        )
    }
    val entriesLimit = if (pass.maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        val template = stringResource(entriesLimitResource(pass.maxEntries))
        String.format(Locale.ROOT, template, pass.maxEntries)
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )
            val organization = pass.visitor.organization
            if (!organization.isNullOrBlank()) {
                Text(organization, modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION))
            }
            Text(period, modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD))
            Text(entriesLimit, modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT))
        }
    }
}

private fun entriesLimitResource(entries: Int): Int = when {
    entries % 100 in 11..14 -> R.string.pass_entries_limit_many
    entries % 10 == 1 -> R.string.pass_entries_limit_one
    entries % 10 in 2..4 -> R.string.pass_entries_limit_few
    else -> R.string.pass_entries_limit_many
}
