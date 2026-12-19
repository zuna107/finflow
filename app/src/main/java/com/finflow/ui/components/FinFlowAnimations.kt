package com.finflow.ui.components

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.finflow.ui.navigation.Screen

fun AnimatedContentTransitionScope<String>.finFlowScreenTransition(
    tabRoutes: Set<String>,
    isPopBack: Boolean = false
): ContentTransform {
    val isAuthSwitch = (initialState == Screen.Login.route || initialState == Screen.Register.route) &&
        (targetState == Screen.Login.route || targetState == Screen.Register.route)
    val isTabSwitch = initialState in tabRoutes && targetState in tabRoutes
    if (isTabSwitch || isAuthSwitch) {
        return fadeIn(tween(110, easing = FastOutSlowInEasing)) togetherWith
            fadeOut(tween(80, easing = FastOutSlowInEasing))
    }
    val isGoingBack = isPopBack || targetState in tabRoutes || targetState == Screen.Login.route
    return if (isGoingBack) {
        ContentTransform(
            targetContentEnter = fadeIn(tween(150)) + slideInHorizontally(tween(180, easing = FastOutSlowInEasing)) { -it / 5 },
            initialContentExit = fadeOut(tween(140)) + slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { it / 3 },
            targetContentZIndex = 0f
        )
    } else {
        ContentTransform(
            targetContentEnter = fadeIn(tween(150)) + slideInHorizontally(tween(180, easing = FastOutSlowInEasing)) { it / 4 },
            initialContentExit = fadeOut(tween(120)) + slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { -it / 6 },
            targetContentZIndex = 1f
        )
    }
}

@Composable
fun AnimatedModalOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxSize(),
        enter = fadeIn(animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                initialOffsetY = { fullHeight -> fullHeight / 6 }
            ),
        exit = fadeOut(animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)) +
            slideOutVertically(
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
                targetOffsetY = { fullHeight -> fullHeight / 6 }
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
fun AnimatedFadeOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxSize(),
        enter = fadeIn(animationSpec = tween(durationMillis = 130)),
        exit = fadeOut(animationSpec = tween(durationMillis = 100))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
