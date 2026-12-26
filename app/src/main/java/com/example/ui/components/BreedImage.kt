package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DogBreed

/**
 * Resolves bundled static dog photography drawables by name.
 * Returns null if no exact photo asset is bundled yet (handled gracefully with editorial art).
 */
fun resolveBreedDrawableRes(imageResName: String?): Int? {
    return when (imageResName) {
        "img_breed_sporting" -> R.drawable.img_breed_sporting
        "img_breed_companion" -> R.drawable.img_breed_companion
        "img_breed_herding" -> R.drawable.img_breed_herding
        "img_onboarding_hero" -> R.drawable.img_onboarding_hero
        else -> null
    }
}

private fun parseHexOrDefault(hex: String, fallback: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}

@Composable
fun BreedVisual(
    breed: DogBreed,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val drawableRes = remember(breed.imageResName) {
        resolveBreedDrawableRes(breed.imageResName)
    }

    if (drawableRes != null) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(drawableRes)
        } else {
            null
        }
        AsyncImage(
            model = drawableRes,
            contentDescription = "${breed.name} photograph",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        BreedArtFallback(
            breed = breed,
            compact = compact,
            modifier = modifier
        )
    }
}

@Composable
fun BreedArtFallback(
    breed: DogBreed,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryCoat = remember(breed.coatHexPrimary) {
        parseHexOrDefault(breed.coatHexPrimary, Color(0xFFB97D45))
    }
    val secondaryCoat = remember(breed.coatHexSecondary) {
        parseHexOrDefault(breed.coatHexSecondary, Color(0xFFEDE2D2))
    }

    val luminance = (0.299 * primaryCoat.red + 0.587 * primaryCoat.green + 0.114 * primaryCoat.blue)
    val onArtwork = if (luminance < 0.5) Color(0xFFFBF7F0) else Color(0xFF1F2420)

    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primaryCoat.copy(alpha = 0.88f),
                        secondaryCoat.copy(alpha = 0.94f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle organic botanical arcs for editorial depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.88f, size.height * 0.12f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.06f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.12f, size.height * 0.95f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 42.dp else 62.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pets,
                    contentDescription = "${breed.name} emblem",
                    tint = onArtwork,
                    modifier = Modifier.size(if (compact) 22.dp else 32.dp)
                )
            }
            if (!compact) {
                Text(
                    text = breed.size.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = onArtwork.copy(alpha = 0.86f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
