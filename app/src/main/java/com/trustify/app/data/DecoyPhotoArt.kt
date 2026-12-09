package com.trustify.app.data

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File

@Composable
fun DecoyPhotoRenderer(
    photo: DecoyPhoto,
    modifier: Modifier = Modifier
) {
    if (!photo.localFilePath.isNullOrBlank()) {
        AsyncImage(
            model = File(photo.localFilePath),
            contentDescription = photo.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }

    Box(modifier = modifier.background(Color(0xFF1E293B))) {
        when (photo.artKey) {
            "sunset_hills" -> SunsetHillsArt()
            "morning_coffee" -> MorningCoffeeArt()
            "mountain_lake" -> MountainLakeArt()
            "potted_plant" -> PottedPlantArt()
            "ocean_horizon" -> OceanHorizonArt()
            "city_evening" -> CityEveningArt()
            "park_walk" -> ParkWalkArt()
            "weather_screenshot" -> WeatherCardArt()
            else -> SunsetHillsArt()
        }
    }
}

@Composable
private fun SunsetHillsArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1E3A5F), Color(0xFFD97757), Color(0xFFF6C28B))
            )
        )
        drawCircle(
            color = Color(0xFFFFF1C1),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.68f, size.height * 0.36f)
        )
        val backHill = Path().apply {
            moveTo(0f, size.height * 0.68f)
            quadraticTo(size.width * 0.3f, size.height * 0.50f, size.width * 0.65f, size.height * 0.65f)
            quadraticTo(size.width * 0.85f, size.height * 0.72f, size.width, size.height * 0.60f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(backHill, color = Color(0xFF3E3B5B))

        val frontHill = Path().apply {
            moveTo(0f, size.height * 0.78f)
            quadraticTo(size.width * 0.45f, size.height * 0.66f, size.width, size.height * 0.82f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(frontHill, color = Color(0xFF1F2235))
    }
}

@Composable
private fun MorningCoffeeArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFD7C2AD), Color(0xFFA9866A))
            )
        )
        // Table surface
        drawRect(
            color = Color(0xFF8B6548),
            topLeft = Offset(0f, size.height * 0.58f),
            size = Size(size.width, size.height * 0.42f)
        )
        // Saucer
        drawOval(
            color = Color(0xFFF3EFEA),
            topLeft = Offset(size.width * 0.24f, size.height * 0.64f),
            size = Size(size.width * 0.52f, size.height * 0.14f)
        )
        // Cup
        drawRoundRect(
            color = Color(0xFFFAF8F5),
            topLeft = Offset(size.width * 0.33f, size.height * 0.43f),
            size = Size(size.width * 0.34f, size.height * 0.26f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        // Coffee top
        drawOval(
            color = Color(0xFF4B2E1E),
            topLeft = Offset(size.width * 0.35f, size.height * 0.41f),
            size = Size(size.width * 0.30f, size.height * 0.08f)
        )
        // Latte art dot
        drawCircle(
            color = Color(0xFFEBD8C3),
            radius = size.minDimension * 0.03f,
            center = Offset(size.width * 0.50f, size.height * 0.45f)
        )
    }
}

@Composable
private fun MountainLakeArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF7DD3FC), Color(0xFFBAE6FD), Color(0xFFE0F2FE))
            )
        )
        val peak1 = Path().apply {
            moveTo(0f, size.height * 0.62f)
            lineTo(size.width * 0.34f, size.height * 0.26f)
            lineTo(size.width * 0.68f, size.height * 0.62f)
            close()
        }
        drawPath(peak1, color = Color(0xFF475569))

        val peak2 = Path().apply {
            moveTo(size.width * 0.38f, size.height * 0.62f)
            lineTo(size.width * 0.74f, size.height * 0.30f)
            lineTo(size.width, size.height * 0.62f)
            close()
        }
        drawPath(peak2, color = Color(0xFF334155))

        // Snow cap
        val snow = Path().apply {
            moveTo(size.width * 0.26f, size.height * 0.35f)
            lineTo(size.width * 0.34f, size.height * 0.26f)
            lineTo(size.width * 0.42f, size.height * 0.35f)
            close()
        }
        drawPath(snow, color = Color(0xFFF8FAFC))

        // Lake
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0284C7), Color(0xFF0369A1))
            ),
            topLeft = Offset(0f, size.height * 0.62f),
            size = Size(size.width, size.height * 0.38f)
        )
    }
}

@Composable
private fun PottedPlantArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0))
            )
        )
        // Window light beam
        drawRect(
            color = Color(0x44FFFFFF),
            topLeft = Offset(size.width * 0.1f, 0f),
            size = Size(size.width * 0.45f, size.height)
        )
        // Shelf
        drawRect(
            color = Color(0xFFC8A98A),
            topLeft = Offset(0f, size.height * 0.75f),
            size = Size(size.width, size.height * 0.25f)
        )
        // Leaves
        drawOval(
            color = Color(0xFF2E7D32),
            topLeft = Offset(size.width * 0.32f, size.height * 0.28f),
            size = Size(size.width * 0.18f, size.height * 0.30f)
        )
        drawOval(
            color = Color(0xFF43A047),
            topLeft = Offset(size.width * 0.44f, size.height * 0.20f),
            size = Size(size.width * 0.18f, size.height * 0.36f)
        )
        drawOval(
            color = Color(0xFF1B5E20),
            topLeft = Offset(size.width * 0.54f, size.height * 0.30f),
            size = Size(size.width * 0.16f, size.height * 0.28f)
        )
        // Terracotta pot
        drawRoundRect(
            color = Color(0xFFC26A4A),
            topLeft = Offset(size.width * 0.36f, size.height * 0.54f),
            size = Size(size.width * 0.28f, size.height * 0.23f),
            cornerRadius = CornerRadius(14f, 14f)
        )
    }
}

@Composable
private fun OceanHorizonArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF60A5FA), Color(0xFF93C5FD), Color(0xFFDBEAFE))
            ),
            size = Size(size.width, size.height * 0.55f)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0EA5E9), Color(0xFF0369A1))
            ),
            topLeft = Offset(0f, size.height * 0.55f),
            size = Size(size.width, size.height * 0.27f)
        )
        drawRect(
            color = Color(0xFFE7D3B0),
            topLeft = Offset(0f, size.height * 0.82f),
            size = Size(size.width, size.height * 0.18f)
        )
        drawCircle(
            color = Color(0x66FFFFFF),
            radius = size.minDimension * 0.12f,
            center = Offset(size.width * 0.26f, size.height * 0.22f)
        )
        drawCircle(
            color = Color(0x66FFFFFF),
            radius = size.minDimension * 0.09f,
            center = Offset(size.width * 0.36f, size.height * 0.24f)
        )
    }
}

@Composable
private fun CityEveningArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155))
            )
        )
        val buildings = listOf(
            Triple(0.05f, 0.42f, 0.16f),
            Triple(0.22f, 0.30f, 0.18f),
            Triple(0.42f, 0.48f, 0.15f),
            Triple(0.58f, 0.26f, 0.19f),
            Triple(0.79f, 0.40f, 0.17f)
        )
        buildings.forEach { (x, top, w) ->
            drawRect(
                color = Color(0xFF0B1120),
                topLeft = Offset(size.width * x, size.height * top),
                size = Size(size.width * w, size.height * (1f - top))
            )
            // Warm window lights
            for (row in 1..4) {
                drawRect(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(size.width * (x + 0.03f), size.height * (top + row * 0.08f)),
                    size = Size(size.width * 0.03f, size.height * 0.03f)
                )
                drawRect(
                    color = Color(0xFFFCD34D),
                    topLeft = Offset(size.width * (x + w - 0.06f), size.height * (top + row * 0.08f)),
                    size = Size(size.width * 0.03f, size.height * 0.03f)
                )
            }
        }
    }
}

@Composable
private fun ParkWalkArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF93C5FD), Color(0xFFDCFCE7))
            )
        )
        drawRect(
            color = Color(0xFF4ADE80),
            topLeft = Offset(0f, size.height * 0.56f),
            size = Size(size.width, size.height * 0.44f)
        )
        val path = Path().apply {
            moveTo(size.width * 0.42f, size.height * 0.56f)
            lineTo(size.width * 0.58f, size.height * 0.56f)
            lineTo(size.width * 0.80f, size.height)
            lineTo(size.width * 0.20f, size.height)
            close()
        }
        drawPath(path, color = Color(0xFFD6D3D1))
        // Trees
        drawCircle(
            color = Color(0xFF15803D),
            radius = size.minDimension * 0.15f,
            center = Offset(size.width * 0.22f, size.height * 0.42f)
        )
        drawCircle(
            color = Color(0xFF166534),
            radius = size.minDimension * 0.17f,
            center = Offset(size.width * 0.78f, size.height * 0.38f)
        )
    }
}

@Composable
private fun WeatherCardArt() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF2563EB), Color(0xFF38BDF8))
            )
        )
        drawCircle(
            color = Color(0xFFFACC15),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.5f, size.height * 0.34f)
        )
        drawRoundRect(
            color = Color(0x33FFFFFF),
            topLeft = Offset(size.width * 0.14f, size.height * 0.56f),
            size = Size(size.width * 0.72f, size.height * 0.26f),
            cornerRadius = CornerRadius(24f, 24f)
        )
    }
}
