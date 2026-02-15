package com.labs.feed.presentation.feed.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.labs.feed.R
import com.labs.feed.utils.Dimens

@Composable
fun ImagePostContent(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    var isLoaded by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (isLoaded) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "image_alpha"
    )

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(300)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .build(),
        contentDescription = stringResource(R.string.post_image),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = Dimens.imageMaxHeight)
            .graphicsLayer { this.alpha = alpha },
        contentScale = ContentScale.Crop,
        onSuccess = { isLoaded = true },
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.imageMaxHeight),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    )
}
