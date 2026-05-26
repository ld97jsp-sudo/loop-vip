package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.viewmodel.IptvViewModel

@Composable
fun LoopLiveApp(
    viewModel: IptvViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val authorizedAccount by viewModel.authorizedAccount.collectAsState()
    val isDeviceTypeConfigured by viewModel.isDeviceTypeConfigured.collectAsState()

    Crossfade(
        targetState = Pair(authorizedAccount, isDeviceTypeConfigured),
        label = "AppNavigationTransition",
        modifier = modifier.fillMaxSize()
    ) { (account, configured) ->
        if (!configured) {
            DeviceSelectionScreen(viewModel = viewModel)
        } else if (account == null) {
            LoginScreen(viewModel = viewModel)
        } else {
            DashboardScreen(viewModel = viewModel)
        }
    }
}
