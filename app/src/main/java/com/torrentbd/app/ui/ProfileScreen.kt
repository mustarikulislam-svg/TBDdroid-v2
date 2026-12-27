package com.torrentbd.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.torrentbd.app.MainViewModel
import com.torrentbd.app.TbdImages
import com.torrentbd.app.UiState
import com.torrentbd.app.UserProfile

/** Displays another member's public profile, or delegates own profile directly to VaultScreen. */
@Composable
fun ProfileScreen(state: UiState, vm: MainViewModel) {
    if (state.viewingUserId.isNotBlank()) {
        val member = state.viewedProfile
        when {
            member == null && state.viewedProfileLoading -> LoadingScreen("Loading profile…")

            member == null -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = state.error ?: "Could not load this profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { vm.openUser(state.viewingUserId) }) { Text("Retry") }
            }

            else -> MemberProfileContent(member)
        }
        return
    }

    VaultScreen(state, vm)
}

/** A read-only view of another member's profile (uploader, commenter, search result). */
@Composable
private fun MemberProfileContent(profile: UserProfile) {
    val scheme = MaterialTheme.colorScheme
    LazyColumn(
        state = rememberScrollToTopListState(),
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TbdHeroShape,
                colors = CardDefaults.cardColors(
                    containerColor = scheme.surfaceContainer,
                    contentColor = scheme.onSurface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ProfileAvatar(url = profile.avatarUrl, size = 88)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = profile.username.ifBlank { "Member" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                    )
                    if (profile.rank.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = scheme.primaryContainer,
                            contentColor = scheme.onPrimaryContainer,
                            shape = TbdPillShape,
                        ) {
                            Text(
                                text = profile.rank,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
        val details = (profile.rows + profile.extra).distinctBy { it.first }
        if (details.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TbdInnerShape,
                    colors = CardDefaults.cardColors(
                        containerColor = scheme.surfaceContainerLow,
                        contentColor = scheme.onSurface,
                    ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        details.forEach { (label, value) ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = label,
                                    modifier = Modifier.width(120.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                                Text(
                                    text = value,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        } else if (!profile.avatarUrl.isNullOrBlank() || profile.username.isNotBlank()) {
            item {
                Text(
                    text = "This member has not shared any public profile details.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ProfileAvatar(url: String, size: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val organicShape = remember { OrganicClipShape(OrganicShape.COOKIE_7) }
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(organicShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (url.isNotBlank() && !LocalDataSaver.current) {
            val request = remember(context, url) {
                ImageRequest.Builder(context).data(url).crossfade(true).build()
            }
            AsyncImage(
                model = request,
                imageLoader = TbdImages.loader(context),
                contentDescription = "Profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
