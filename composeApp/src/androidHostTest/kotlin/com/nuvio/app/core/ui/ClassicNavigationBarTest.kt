package com.nuvio.app.core.ui

import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.click
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.clickable
import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w400dp-h900dp")
class ClassicNavigationBarTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyTabGetsAnEqualShareAndCanBePressed() {
        val clicks = mutableListOf<Int>()
        compose.setContent {
            NuvioTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NuvioClassicNavigationBar {
                            repeat(4) { index ->
                                NavItem(
                                    selected = index == 0,
                                    onClick = { clicks += index },
                                    icon = Icons.Default.Home,
                                    contentDescription = null,
                                    modifier = Modifier.testTag("tab$index"),
                                    label = "Tab $index",
                                )
                            }
                        }
                    },
                ) {}
            }
        }
        repeat(4) { index ->
            compose.onNodeWithTag("tab$index").assertIsDisplayed().assertWidthIsEqualTo(100.dp).performClick()
        }
        compose.runOnIdle { assertEquals(listOf(0, 1, 2, 3), clicks) }
    }

    @Test
    fun customTabContentKeepsItsOwnLongPress() {
        var clicks = 0
        var longPresses = 0
        compose.setContent {
            NuvioTheme {
                NuvioClassicNavigationBar {
                    NavItem(selected = false, onClick = { clicks++ }, label = "Profile") {
                        Box(
                            Modifier.size(28.dp).testTag("avatar").clickable { clicks++ }.pointerInput(Unit) {
                                detectDragGesturesAfterLongPress(onDragStart = { longPresses++ }, onDrag = { _, _ -> })
                            },
                        )
                    }
                }
            }
        }
        val avatar = compose.onNodeWithTag("avatar", useUnmergedTree = true)
        avatar.performTouchInput { longClick() }
        compose.runOnIdle { assertEquals(1, longPresses); assertEquals(0, clicks) }
        avatar.performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, clicks) }
    }
}
