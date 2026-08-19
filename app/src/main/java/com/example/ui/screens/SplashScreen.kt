package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
        // Auto-navigate to 3-Portal Login after smooth showcase duration
        delay(2800)
        onSplashFinished()
    }

    // Scale & Alpha Transition
    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LogoScale"
    )

    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "LogoAlpha"
    )

    val contentAlphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, delayMillis = 400, easing = LinearOutSlowInEasing),
        label = "ContentAlpha"
    )

    // Continuous Infinite Pulsing / Orbital Glow Animation
    val infiniteTransition = rememberInfiniteTransition(label = "InfinitePulse")
    
    val pulseRing1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse1"
    )

    val pulseRing2 by infiniteTransition.animateFloat(
        initialValue = 1.1f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse2"
    )

    val rotationAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OrbitRotation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF030712), // Deep Cosmic Charcoal
                        Color(0xFF0B192C), // Midnight Navy
                        Color(0xFF1E3A8A), // Royal Prestige Navy
                        Color(0xFF0F172A)  // Slate Navy
                    )
                )
            )
            .clickable { onSplashFinished() }, // Allow quick skip on tap
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Animated Circular Emblem Hub
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                // Outer Outer Pulsing Glow Aura
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .scale(pulseRing2)
                        .alpha(0.18f * alphaAnim)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color.Transparent)
                            ),
                            CircleShape
                        )
                )

                // Middle Pulsing Gold/Cyan Ring
                Box(
                    modifier = Modifier
                        .size(175.dp)
                        .scale(pulseRing1)
                        .alpha(0.35f * alphaAnim)
                        .border(
                            width = 2.dp,
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFFF59E0B),
                                    Color(0xFF38BDF8),
                                    Color(0xFF818CF8),
                                    Color(0xFFF59E0B)
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Rotating Dashed Orbit Ring
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .rotate(rotationAnim)
                        .alpha(0.45f * alphaAnim)
                        .border(
                            width = 1.5.dp,
                            color = Color(0xFF93C5FD).copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                )

                // Main Circular School Crest Logo Container
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 16.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 4.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFFCD34D), Color(0xFF1E3A8A), Color(0xFFF59E0B))
                        )
                    ),
                    modifier = Modifier
                        .size(145.dp)
                        .scale(scaleAnim)
                        .alpha(alphaAnim)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.iksi_school_crest_1787083481245),
                        contentDescription = "I.K.S.I School Crest Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // School Name & Branding with Animated Reveal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(contentAlphaAnim)
                    .fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCD34D).copy(alpha = 0.4f)),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "✨ I.K.S.I PORTAL SYSTEM",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFDE68A),
                            letterSpacing = 1.sp
                        )
                    }
                }

                Text(
                    text = "IB NE KHALDOON",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.2.sp
                )

                Text(
                    text = "S/I Chander K Rajputan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF93C5FD),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Knowledge • Character • Science • Excellence",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // 3-Portal Interactive Pills Preview
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .alpha(contentAlphaAnim)
                    .fillMaxWidth(0.92f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PortalBadge(label = "Principal", color = Color(0xFF38BDF8))
                    Text("•", color = Color.White.copy(alpha = 0.4f))
                    PortalBadge(label = "Teacher", color = Color(0xFF2DD4BF))
                    Text("•", color = Color.White.copy(alpha = 0.4f))
                    PortalBadge(label = "Student", color = Color(0xFFA78BFA))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Continue Button / Progress Bar
            Button(
                onClick = onSplashFinished,
                modifier = Modifier
                    .alpha(contentAlphaAnim)
                    .fillMaxWidth(0.75f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF59E0B),
                    contentColor = Color(0xFF0F172A)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Text(
                    text = "Enter Portal System",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Institute Credit
            Text(
                text = "Reg # 18472-A • Session 2026-2027",
                fontSize = 10.5.sp,
                color = Color.White.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PortalBadge(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
