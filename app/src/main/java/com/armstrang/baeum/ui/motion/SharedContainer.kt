package com.armstrang.baeum.ui.motion

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Shape
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.armstrang.baeum.ui.theme.BaeumShapes
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.Motion

/**
 * Container transform ("card blooms into its screen"): a tile on one screen and the
 * root of the destination share bounds keyed by the destination route, so the tile
 * grows into the new screen with soft corners and springs back on return.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

fun containerKey(route: String) = "container:${route.substringBefore('?')}"

@OptIn(ExperimentalSharedTransitionApi::class)
fun Modifier.sharedContainer(key: String, shape: Shape = BaeumShapes.L): Modifier = composed {
    val shared = LocalSharedTransitionScope.current
    val nav = LocalNavAnimatedScope.current
    val reduced = LocalBaeumColors.current.reducedMotion
    if (shared == null || nav == null || reduced) return@composed this
    with(shared) {
        this@composed.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = nav,
            enter = fadeIn(Motion.effectsDefault()),
            exit = fadeOut(Motion.effectsFast()),
            boundsTransform = { _, _ -> Motion.spatialDefault() },
            // Scale (not re-measure) so a full screen never reflows at thumbnail size,
            // and no layout pass runs per frame.
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            clipInOverlayDuringTransition = OverlayClip(shape)
        )
    }
}

/**
 * Drop-in for `composable(...)`: provides the destination's animated scope and makes
 * the whole destination a shared container target keyed by its route.
 */
fun NavGraphBuilder.baeumComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable(route = route, arguments = arguments) { entry ->
        CompositionLocalProvider(LocalNavAnimatedScope provides this) {
            Box(Modifier.fillMaxSize().sharedContainer(containerKey(route), BaeumShapes.XL)) {
                content(entry)
            }
        }
    }
}
