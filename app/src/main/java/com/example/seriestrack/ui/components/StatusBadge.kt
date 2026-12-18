package com.example.seriestrack.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.seriestrack.R
import com.example.seriestrack.ui.theme.StatusCanceled
import com.example.seriestrack.ui.theme.StatusEnded
import com.example.seriestrack.ui.theme.StatusPending
import com.example.seriestrack.ui.theme.StatusRunning

/** Statuts connus de l'API, traduits et associés à une couleur. */
enum class ShowStatus(@StringRes val labelRes: Int?, val color: Color) {
    RUNNING(R.string.status_running, StatusRunning),
    ENDED(R.string.status_ended, StatusEnded),
    CANCELED(R.string.status_canceled, StatusCanceled),
    TO_BE_DETERMINED(R.string.status_tbd, StatusPending),
    IN_DEVELOPMENT(R.string.status_in_development, StatusPending),
    NEW_SERIES(R.string.status_new, StatusPending),
    OTHER(null, StatusEnded);

    companion object {
        fun from(raw: String?): ShowStatus = when (raw?.trim()?.lowercase()) {
            "running" -> RUNNING
            "ended" -> ENDED
            "canceled/ended", "canceled", "cancelled" -> CANCELED
            "to be determined", "tbd/on the bubble" -> TO_BE_DETERMINED
            "in development" -> IN_DEVELOPMENT
            "new series" -> NEW_SERIES
            else -> OTHER
        }
    }
}

/**
 * Pastille de statut (point coloré + libellé).
 * [onImage] = true : fond sombre translucide, lisible par-dessus une affiche.
 */
@Composable
fun StatusBadge(
    status: String?,
    modifier: Modifier = Modifier,
    onImage: Boolean = false,
) {
    if (status.isNullOrBlank()) return
    val known = ShowStatus.from(status)
    val label = known.labelRes?.let { stringResource(it) } ?: status
    val container = if (onImage) Color.Black.copy(alpha = 0.62f) else MaterialTheme.colorScheme.surfaceContainerHigh
    val content = if (onImage) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(known.color, CircleShape),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
