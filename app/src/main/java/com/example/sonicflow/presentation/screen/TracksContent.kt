package com.example.sonicflow.presentation.screen

import android.content.ContentUris
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonicflow.domain.model.Track
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import android.net.Uri
import androidx.compose.runtime.remember
import androidx.core.net.toUri
import android.media.MediaMetadataRetriever
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest

@Composable
fun TrackItem(
    track: Track,
    onClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(55.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceDark),
            contentAlignment = Alignment.Center
        ) {
            TrackImage(track = track, modifier = Modifier.fillMaxSize())
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = track.artist,
                color = Color.Gray,
                fontSize = 14.sp,
                maxLines = 1
            )
        }

        IconButton(onClick = {  onMenuClick()  }) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun TrackImage(track: Track, modifier: Modifier = Modifier,
               contentScale: ContentScale = ContentScale.Crop) {
    val context = LocalContext.current

    val albumArtUri = remember(track.albumId) {
        ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            track.albumId
        )
    }

    // ON CRÉE UN LOADER CAPABLE D'EXTRAIRE L'ALBUM ART
    val audioImageLoader = remember {
        coil.ImageLoader.Builder(context)
            .memoryCachePolicy(coil.request.CachePolicy.ENABLED) // Force le cache RAM
            .diskCachePolicy(coil.request.CachePolicy.ENABLED)   // Force le cache disque
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(coil.decode.ImageDecoderDecoder.Factory())
                }
            }
            .build()
    }

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(albumArtUri)
            .size(150, 150)
            .crossfade(true)
            .build(),
        imageLoader = audioImageLoader,
        contentDescription = "Pochette",
        modifier = modifier,
        contentScale = ContentScale.Crop
    ) {
        val state = painter.state
        if (state is AsyncImagePainter.State.Success) {
            SubcomposeAsyncImageContent(
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(SurfaceDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = PurpleMain.copy(alpha = 0.6f),
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}