package `in`.yoursoft.square.presentation.repos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import `in`.yoursoft.square.R
import `in`.yoursoft.square.domain.model.Repo
import `in`.yoursoft.square.ui.theme.SquareTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RepoListItem(
    repo: Repo,
    modifier: Modifier = Modifier,
) {
    // Compute once per unique count so scrolling doesn't re-format on every recomposition.
    val starsText = remember(repo.stars) { formatCount(repo.stars) }
    val forksText = remember(repo.forks) { formatCount(repo.forks) }
    val starsCd = stringResource(R.string.label_stars, starsText)
    val forksCd = stringResource(R.string.label_forks, forksText)
    val languageCd = stringResource(R.string.label_language)
    val noDescription = stringResource(R.string.label_no_description)
    val avatarCd = stringResource(R.string.cd_owner_avatar)

    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val avatarPlaceholder = remember(surfaceVariant) { ColorPainter(surfaceVariant) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = repo.ownerAvatarUrl,
                contentDescription = avatarCd,
                placeholder = avatarPlaceholder,
                error = avatarPlaceholder,
                fallback = avatarPlaceholder,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = repo.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = repo.description ?: noDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                MetaRow(
                    starsText = starsText,
                    forksText = forksText,
                    starsCd = starsCd,
                    forksCd = forksCd,
                    languageCd = languageCd,
                    language = repo.language,
                )
            }
        }
    }
}

@Composable
private fun MetaRow(
    starsText: String,
    forksText: String,
    starsCd: String,
    forksCd: String,
    languageCd: String,
    language: String?,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetaChip(icon = Icons.Default.Star, label = starsText, contentDescription = starsCd)
        MetaChip(
            icon = Icons.AutoMirrored.Filled.CallSplit,
            label = forksText,
            contentDescription = forksCd,
        )
        if (!language.isNullOrBlank()) {
            MetaChip(icon = Icons.Default.Code, label = language, contentDescription = languageCd)
        }
    }
}

@Composable
private fun MetaChip(
    icon: ImageVector,
    label: String,
    contentDescription: String?,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

// Composed on Main thread only; a single cached NumberFormat is fine.
private val countFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
    maximumFractionDigits = 1
    minimumFractionDigits = 0
}

private fun formatCount(count: Int): String = when {
    count < 1_000 -> count.toString()
    count < 1_000_000 -> "${countFormat.format(count / 1_000.0)}k"
    else -> "${countFormat.format(count / 1_000_000.0)}M"
}

@Preview(showBackground = true)
@Composable
private fun RepoListItemPreview() {
    SquareTheme {
        RepoListItem(
            repo = Repo(
                id = 1,
                name = "retrofit",
                fullName = "square/retrofit",
                description = "A type-safe HTTP client for Android and the JVM",
                stars = 43250,
                forks = 7500,
                openIssues = 200,
                language = "Kotlin",
                ownerAvatarUrl = "",
                htmlUrl = "",
                isFork = false,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
