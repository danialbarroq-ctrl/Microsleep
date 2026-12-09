package com.example.microsleep

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import com.example.microsleep.ui.MicrosleepScreen
import com.example.microsleep.ui.MicrosleepSettingsScreen
import com.example.microsleep.ui.MicrosleepHistoryScreen

// Zenrixa Color Palette
val HeroBg = Color(0xFFE4E5E7)
val MainBg = Color(0xFFFFFFFF)
val PrimaryBlack = Color(0xFF0A0A0A)
val LightGray = Color(0xFFF1F2F4)
val CopperOrange = Color(0xFFC97A42)
val DeepCopper = Color(0xFFA85524)
val SecondaryText = Color(0xFF92949A)
val AmberGlow = Color(0xFFFF8C00)

data class PortfolioItem(
    val title: String,
    val description: String,
    val chips: List<String>,
    val symbolText: String
)

@Composable
fun ZenrixaApp() {
    var menuOpen by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf("home") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MainBg
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                "microsleep" -> MicrosleepScreen(
                    onBack = { currentScreen = "home" },
                    onOpenSettings = { currentScreen = "settings" },
                    onOpenHistory = { currentScreen = "history" }
                )
                "settings" -> MicrosleepSettingsScreen(
                    onBack = { currentScreen = "microsleep" }
                )
                "history" -> MicrosleepHistoryScreen(
                    onBack = { currentScreen = "microsleep" }
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MainBg)
                    ) {
                        item { TopBar(onMenuClick = { menuOpen = true }) }
                        item { HeroSection() }
                        item { MicrosleepBannerCard(onClicked = { currentScreen = "microsleep" }) }
                        item { AboutSection() }
                        item { CreateFutureSection() }
                        item { PortfolioSection() }
                        item {
                            Spacer(modifier = Modifier.height(64.dp))
                        }
                    }
                }
            }

            // Navigation Menu Modal / Overlay
            if (menuOpen) {
                NavigationMenu(
                    onDismiss = { menuOpen = false },
                    onSelectMicrosleep = {
                        currentScreen = "microsleep"
                        menuOpen = false
                    }
                )
            }
        }
    }
}

@Composable
fun TopBar(onMenuClick: () -> Unit) {
    var currentTime by remember { mutableStateOf("6:30pm • 23 June, 2024") }

    LaunchedEffect(Unit) {
        while (true) {
            val sdf = SimpleDateFormat("h:mm a • d MMMM, yyyy", Locale.getDefault())
            currentTime = sdf.format(Date())
            delay(1000)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(HeroBg)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(PrimaryBlack, shape = RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val path = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path, color = MainBg)
                }
            }
            Text(
                text = "Zenrixa",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlack,
                letterSpacing = (-0.5).sp
            )
        }

        // Timezone & Menu
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = currentTime,
                fontSize = 11.sp,
                color = SecondaryText,
                fontWeight = FontWeight.Medium
            )

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onMenuClick() },
                color = PrimaryBlack,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "☰",
                        fontSize = 14.sp,
                        color = MainBg,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "MENU",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainBg,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HeroSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(HeroBg)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Label
            Text(
                text = "• Creative Agency",
                fontSize = 13.sp,
                color = SecondaryText,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Heading
            Text(
                text = "We start from zero, delivering only what matters",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryBlack,
                lineHeight = 40.sp,
                letterSpacing = (-1.5).sp,
                modifier = Modifier.fillMaxWidth(0.95f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Rating & Customers
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(5) {
                    Text(text = "★", color = AmberGlow, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "3000+ Customers",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlack
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { /* Chat Action */ },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlack),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(text = "Chat With Us", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MainBg)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(MainBg, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "→", color = PrimaryBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { /* Works Action */ },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlack),
                    border = BorderStroke(1.dp, Color.LightGray),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(text = "Our Works", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryBlack)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Hero Graphic & Silhouette Illustration Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFDCDDDF), Color(0xFFC7C8CA))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Background Watermark ZENRIXA
                Text(
                    text = "ZENRIXA",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White.copy(alpha = 0.35f),
                    letterSpacing = 4.sp
                )

                // Silhouette Illustration Placeholder with Glowing Visor
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(PrimaryBlack, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Glowing Amber Visor
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(28.dp)
                            .shadow(8.dp, shape = RoundedCornerShape(50))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(CopperOrange, AmberGlow, CopperOrange)
                                ),
                                shape = RoundedCornerShape(50)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(6.dp)
                                .background(Color.White.copy(alpha = 0.8f), shape = RoundedCornerShape(50))
                        )
                    }
                }

                // Floating Card Top Right: "Design to explore."
                Card(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .width(150.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MainBg.copy(alpha = 0.9f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(PrimaryBlack, shape = RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "N", color = MainBg, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "01", fontSize = 10.sp, color = SecondaryText, fontWeight = FontWeight.Bold)
                        Text(text = "Design to explore.", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlack)
                    }
                }

                // Location & Partners Bottom Bar inside Hero
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• Based in Warsaw",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlack
                    )
                    Text(
                        text = "Partners: zantic • BookStore",
                        fontSize = 10.sp,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}

@Composable
fun AboutSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MainBg)
            .padding(horizontal = 24.dp, vertical = 48.dp)
    ) {
        Text(
            text = "• About Us",
            fontSize = 13.sp,
            color = SecondaryText,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // High contrast text split
        Text(
            text = "We help business elevate their value through custom software development, product design, QA and consulting services",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlack,
            lineHeight = 30.sp,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Social Icons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("X", "In", "Be").forEach { label ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(LightGray, shape = CircleShape)
                            .border(1.dp, CopperOrange.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepCopper
                        )
                    }
                }
            }

            // About Us Pill Button
            OutlinedButton(
                onClick = { /* About action */ },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, PrimaryBlack),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlack),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(text = "About Us", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "→", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CreateFutureSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MainBg)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Capsule 1: We
        CapsuleItem(
            text = "We",
            backgroundColor = LightGray,
            textColor = PrimaryBlack,
            modifier = Modifier.weight(1f)
        )

        // Capsule 2: Create (Copper gradient)
        CapsuleItem(
            text = "Create",
            brush = Brush.horizontalGradient(listOf(CopperOrange, DeepCopper)),
            textColor = MainBg,
            modifier = Modifier.weight(1.3f)
        )

        // Capsule 3: Arrow Icon
        CapsuleIconItem(
            backgroundColor = PrimaryBlack,
            iconText = "→"
        )

        // Capsule 4: Future
        CapsuleItem(
            text = "Future",
            backgroundColor = Color(0xFFEBEAED),
            textColor = SecondaryText,
            modifier = Modifier.weight(1.1f)
        )
    }
}

@Composable
fun CapsuleItem(
    text: String,
    backgroundColor: Color = Color.Transparent,
    brush: Brush? = null,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (brush != null) Modifier.background(brush)
                else Modifier.background(backgroundColor)
            )
            .clickable { pressed = !pressed },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
fun CapsuleIconItem(
    backgroundColor: Color,
    iconText: String
) {
    Box(
        modifier = Modifier
            .height(56.dp)
            .width(64.dp)
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iconText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MainBg
        )
    }
}

@Composable
fun PortfolioSection() {
    var currentIndex by remember { mutableStateOf(0) }

    val portfolios = listOf(
        PortfolioItem(
            title = "Swat Agency",
            description = "Define your brand's core values, mission, and vision, and develop a strategic roadmap.",
            chips = listOf("Branding", "Marketing Strategy", "Design"),
            symbolText = "N®"
        ),
        PortfolioItem(
            title = "Aether Dynamics",
            description = "Next-generation product design and custom software architecture for fintech leaders.",
            chips = listOf("Product Design", "Fintech", "Cloud QA"),
            symbolText = "Æ"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MainBg)
            .padding(horizontal = 20.dp, vertical = 36.dp)
    ) {
        Text(
            text = "• Portfolio",
            fontSize = 13.sp,
            color = SecondaryText,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Explore Our Works",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryBlack,
            letterSpacing = (-1).sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Portfolio Card
        PortfolioCard(
            item = portfolios[currentIndex],
            onNext = {
                currentIndex = (currentIndex + 1) % portfolios.size
            }
        )
    }
}

@Composable
fun PortfolioCard(item: PortfolioItem, onNext: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(460.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlack),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Center Symbol
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.symbolText,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    color = MainBg,
                    letterSpacing = 2.sp
                )
            }

            // Right Center Navigation Arrow
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.15f), shape = CircleShape)
                    .clickable { onNext() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "→", color = MainBg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            // Bottom Content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                Text(
                    text = item.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainBg,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.description,
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth(0.85f)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item.chips.forEach { chipText ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = chipText,
                                fontSize = 11.sp,
                                color = MainBg,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MicrosleepBannerCard(onClicked: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clickable { onClicked() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlack),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "• Active Safety (Internal)", fontSize = 11.sp, color = AmberGlow, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Microsleep Detection", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MainBg)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "SmartHelmet Eye Monitoring & Alert System", fontSize = 12.sp, color = SecondaryText)
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(AmberGlow, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "→", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlack)
            }
        }
    }
}

@Composable
fun NavigationMenu(onDismiss: () -> Unit, onSelectMicrosleep: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlack.copy(alpha = 0.95f))
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(text = "Home", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MainBg, modifier = Modifier.clickable { onDismiss() })
            Text(text = "About", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MainBg, modifier = Modifier.clickable { onDismiss() })
            Text(text = "Portfolio", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MainBg, modifier = Modifier.clickable { onDismiss() })
            Text(
                text = "Microsleep Detection",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AmberGlow,
                modifier = Modifier.clickable { onSelectMicrosleep() }
            )
            Text(text = "Contact", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MainBg, modifier = Modifier.clickable { onDismiss() })

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✕", color = MainBg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ZenrixaAppPreview() {
    ZenrixaApp()
}
