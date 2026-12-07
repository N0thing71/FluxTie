package com.huanchengfly.tieba.post.ui.page.main.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.Button
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.page.destinations.LoginPageDestination
import com.huanchengfly.tieba.post.ui.page.destinations.SearchPageDestination
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernPage
import com.huanchengfly.tieba.post.ui.widgets.compose.ActionItem
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyIllustration
import com.huanchengfly.tieba.post.ui.widgets.compose.EmptyState
import com.huanchengfly.tieba.post.ui.widgets.compose.Toolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.accountNavIconIfCompact
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.compose.calcStatusBarColor
import kotlin.math.max
import kotlin.math.min

@Composable
fun ExplorePage() {
    val account = LocalAccount.current
    val navigator = LocalNavigator.current
    val density = LocalDensity.current

    val loggedIn = account != null

    // 动态页现在只有「关注」一栏，保留底栏重复点击时的刷新语义
    onGlobalEvent<GlobalEvent.Refresh>(
        filter = { it.key == "explore" }
    ) {
        emitGlobalEventSuspend(GlobalEvent.Refresh("concern"))
    }

    var heightOffset by rememberSaveable { mutableFloatStateOf(0f) }
    var titleBarHeight by rememberSaveable {
        mutableFloatStateOf(with(density) { 56.dp.toPx() })
    }

    val headerNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (available.y < 0) {
                    val prevHeightOffset = heightOffset
                    heightOffset = max(heightOffset + available.y, -titleBarHeight)
                    if (prevHeightOffset != heightOffset) {
                        return available.copy(x = 0f)
                    }
                }

                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (available.y > 0f) {
                    val prevHeightOffset = heightOffset
                    heightOffset = min(heightOffset + available.y, 0f)
                    if (prevHeightOffset != heightOffset) {
                        return available.copy(x = 0f)
                    }
                }

                return Offset.Zero
            }
        }
    }

    Scaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            Column {
                Spacer(
                    modifier = Modifier
                        .windowInsetsTopHeight(WindowInsets.statusBars)
                        .fillMaxWidth()
                        .background(color = ExtendedTheme.colors.topBar.calcStatusBarColor())
                )
                Box(
                    modifier = Modifier
                        .height(with(density) { (titleBarHeight + heightOffset).toDp() })
                        .clipToBounds()
                ) {
                    Box(
                        modifier = Modifier
                            .wrapContentHeight(
                                align = Alignment.Bottom,
                                unbounded = true
                            )
                            .onSizeChanged { titleBarHeight = it.height.toFloat() }
                    ) {
                        Toolbar(
                            title = stringResource(id = R.string.title_explore),
                            insets = false,
                            navigationIcon = accountNavIconIfCompact(),
                            actions = {
                                ActionItem(
                                    icon = Icons.Rounded.Search,
                                    contentDescription = stringResource(id = R.string.title_search)
                                ) {
                                    navigator.navigate(SearchPageDestination)
                                }
                            },
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .nestedScroll(headerNestedScrollConnection)
        ) {
            if (loggedIn) {
                ConcernPage()
            } else {
                EmptyState(
                    title = stringResource(id = R.string.title_empty_login),
                    subtitle = stringResource(id = R.string.explore_empty_login),
                    illustration = EmptyIllustration.Astronaut,
                    modifier = Modifier.fillMaxSize(),
                    actions = {
                        Button(
                            onClick = { navigator.navigate(LoginPageDestination) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = stringResource(id = R.string.button_login))
                        }
                    }
                )
            }
        }
    }
}
