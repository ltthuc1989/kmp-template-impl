package me.ltthuc.kmp.feature.billing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.common_close
import me.ltthuc.kmp.core.resource.paywall_error_no_subscription_to_restore
import me.ltthuc.kmp.core.resource.paywall_error_purchase_failed
import me.ltthuc.kmp.core.ui.dialog.ParentalGateScreen
import me.ltthuc.kmp.core.ui.screen.AsyncLoadContents
import me.ltthuc.kmp.core.ui.theme.LocalNavBackStack
import me.ltthuc.kmp.feature.billing.components.PaywallFeatureList
import me.ltthuc.kmp.feature.billing.components.PaywallFooter
import me.ltthuc.kmp.feature.billing.components.PaywallHeader
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Suppress("UnusedParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PaywallScreen(
    source: String,
    modifier: Modifier = Modifier,
    gatedAlready: Boolean = false,
    viewModel: PaywallViewModel = koinViewModel(),
) {
    val navBackStack = LocalNavBackStack.current
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val purchaseState by viewModel.purchaseState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    // Purchases must sit behind the parental gate. If we were already gated (Pro icon path),
    // buy directly; otherwise (e.g. tapping a locked unit) gate at the purchase tap.
    var showPurchaseGate by remember { mutableStateOf(false) }

    val purchaseFailedMessage = stringResource(Res.string.paywall_error_purchase_failed)
    val noSubscriptionMessage = stringResource(Res.string.paywall_error_no_subscription_to_restore)

    LaunchedEffect(purchaseState) {
        when (purchaseState) {
            is PurchaseUiState.Success -> {
                navBackStack.removeLastOrNull()
            }

            is PurchaseUiState.PurchaseFailed -> {
                snackbarHostState.showSnackbar(purchaseFailedMessage)
            }

            is PurchaseUiState.NoSubscriptionToRestore -> {
                snackbarHostState.showSnackbar(noSubscriptionMessage)
            }

            is PurchaseUiState.Error -> {
                snackbarHostState.showSnackbar((purchaseState as PurchaseUiState.Error).message)
            }

            else -> {}
        }
    }

    Box(modifier = modifier) {
        AsyncLoadContents(
            modifier = Modifier.fillMaxSize(),
            screenState = screenState,
            retryAction = viewModel::fetch,
        ) { state ->
            PaywallContent(
                modifier = Modifier.fillMaxSize(),
                priceString = state.product.priceString,
                purchaseState = purchaseState,
                snackbarHostState = snackbarHostState,
                onPurchaseClicked = {
                    if (gatedAlready) viewModel.purchase() else showPurchaseGate = true
                },
                onRestoreClicked = viewModel::restore,
                onBackClicked = { navBackStack.removeLastOrNull() },
            )
        }

        if (showPurchaseGate) {
            ParentalGateScreen(
                modifier = Modifier.fillMaxSize(),
                onPass = {
                    showPurchaseGate = false
                    viewModel.purchase()
                },
                onDismiss = { showPurchaseGate = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaywallContent(
    priceString: String,
    purchaseState: PurchaseUiState,
    snackbarHostState: SnackbarHostState,
    onPurchaseClicked: () -> Unit,
    onRestoreClicked: () -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = purchaseState is PurchaseUiState.Loading

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_close),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            PaywallHeader(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            PaywallFeatureList(modifier = Modifier.fillMaxWidth())

            PaywallFooter(
                modifier = Modifier.fillMaxWidth(),
                priceString = priceString,
                isLoading = isLoading,
                onPurchaseClicked = onPurchaseClicked,
                onRestoreClicked = onRestoreClicked,
            )
        }
    }
}
