package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.UserRole
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.components.TopMarketHeader
import com.example.ui.screens.AdminPortalView
import com.example.ui.screens.CustomerPortalView
import com.example.ui.screens.DeliveryPortalView
import com.example.ui.screens.MerchantPortalView
import com.example.ui.theme.PlumbingProTheme
import com.example.ui.theme.SlateBackground

class MainActivity : ComponentActivity() {

    private val viewModel: PlumbingMarketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PlumbingProTheme {
                // Ensure RTL layout across the entire app for high-quality Arabic UX
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PlumbingMarketApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun PlumbingMarketApp(viewModel: PlumbingMarketViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val platformMetrics by viewModel.platformMetrics.collectAsState()

    // Handle back button gracefully
    BackHandler(enabled = uiState.customerTab != 0 || uiState.merchantTab != 0 || uiState.adminTab != 0 || uiState.selectedProductForDetail != null) {
        if (uiState.selectedProductForDetail != null) {
            viewModel.openProductDetail(null)
        } else if (uiState.currentRole == UserRole.CUSTOMER && uiState.customerTab != 0) {
            viewModel.setCustomerTab(0)
        } else if (uiState.currentRole == UserRole.MERCHANT && uiState.merchantTab != 0) {
            viewModel.setMerchantTab(0)
        } else if (uiState.currentRole == UserRole.ADMIN && uiState.adminTab != 0) {
            viewModel.setAdminTab(0)
        }
    }

    Scaffold(
        topBar = {
            TopMarketHeader(
                currentRole = uiState.currentRole,
                onRoleSelected = { viewModel.switchRole(it) },
                currencySymbol = platformMetrics.selectedCurrencySymbol
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SlateBackground)
        ) {
            when (uiState.currentRole) {
                UserRole.CUSTOMER -> CustomerPortalView(viewModel = viewModel)
                UserRole.MERCHANT -> MerchantPortalView(viewModel = viewModel)
                UserRole.DELIVERY -> DeliveryPortalView(viewModel = viewModel)
                UserRole.ADMIN -> AdminPortalView(viewModel = viewModel)
            }
        }
    }
}
