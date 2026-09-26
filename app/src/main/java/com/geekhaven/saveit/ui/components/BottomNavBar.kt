package com.phi.nance.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.phi.nance.ui.navigation.BottomNavItem
import com.phi.nance.ui.navigation.Screen
import com.phi.nance.ui.theme.CarbonAccent
import com.phi.nance.ui.theme.CardBlack
import com.phi.nance.ui.theme.PhiBlueAccent

@Composable
fun FloatingBottomNav(
    items: List<BottomNavItem>,
    currentDestination: NavDestination?,
    visible: Boolean,
    expanded: Boolean,
    onNavigate: (Screen) -> Unit,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(end = 16.dp, bottom = 20.dp),
    ) {
        AnimatedVisibility(
            visible  = visible,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = scaleIn(
                animationSpec   = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness    = Spring.StiffnessMediumLow
                ),
                transformOrigin = TransformOrigin(pivotFractionX = 1f, pivotFractionY = 1f)
            ) + fadeIn(animationSpec = tween(200)),
            exit = scaleOut(
                animationSpec   = tween(200),
                transformOrigin = TransformOrigin(pivotFractionX = 1f, pivotFractionY = 1f)
            ) + fadeOut(animationSpec = tween(150))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // ── Navigation pill (dark card style from HypeLauncher) ──
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandHorizontally(
                        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                        expandFrom    = Alignment.End
                    ) + fadeIn(animationSpec = tween(250, delayMillis = 100, easing = FastOutSlowInEasing)),
                    exit = shrinkHorizontally(
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        shrinkTowards = Alignment.End
                    ) + fadeOut(animationSpec = tween(150))
                ) {
                    Row(
                        modifier = Modifier
                            .height(56.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(32.dp)
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.screen::class) == true

                            val containerColor by animateColorAsState(
                                targetValue   = if (selected) CarbonAccent.copy(alpha = 0.15f) else Color.Transparent,
                                animationSpec = tween(200),
                                label         = "container_${item.label}"
                            )
                            val contentColor by animateColorAsState(
                                targetValue   = if (selected) CarbonAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(200),
                                label         = "content_${item.label}"
                            )

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(containerColor)
                                    .clickable { onNavigate(item.screen) }
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector        = item.icon,
                                    contentDescription = item.label,
                                    modifier           = Modifier.size(18.dp),
                                    tint               = contentColor
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = expanded) {
                    Spacer(Modifier.width(16.dp))
                }

                // ── FAB with blue gradient (HypeLauncher OnboardingPrimaryButton style) ──
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(
                            elevation  = 8.dp,
                            shape      = RoundedCornerShape(16.dp),
                            spotColor  = PhiBlueAccent
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PhiBlueAccent, CarbonAccent),
                                start  = Offset(0f, 0f),
                                end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                            )
                        )
                        .clickable { onAddTransaction() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = Icons.Default.Add,
                        contentDescription = "Add Transaction",
                        tint               = Color.White,
                        modifier           = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
