package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ServicePackage
import com.example.ui.components.ArchitectureBlueprintModal
import com.example.ui.components.DamarTopBrandBar
import com.example.ui.components.HighRiskVerificationDialog
import com.example.ui.components.KycVerificationSheet
import com.example.ui.components.PermissionsCenterModal
import com.example.ui.screens.AccountProfileScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DesignBriefSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ItemDetailScreen
import com.example.ui.screens.LiveDealsScreen
import com.example.ui.screens.OrdersWorkspaceScreen
import com.example.ui.screens.SellerCenterScreen
import com.example.ui.screens.ServicesHubScreen
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.MyDamarTheme
import com.example.viewmodel.CatalogFilter
import com.example.viewmodel.MainTab
import com.example.viewmodel.MyDamarViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyDamarApp()
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(MainTab.HOME, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(MainTab.LIVE_DEALS, "Live", Icons.Rounded.LiveTv, Icons.Outlined.LiveTv),
    NavDestination(MainTab.SERVICES, "Layanan", Icons.Rounded.Apps, Icons.Outlined.Apps),
    NavDestination(MainTab.ORDERS, "Aktivitas", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavDestination(MainTab.ACCOUNT, "Akun", Icons.Rounded.Person, Icons.Outlined.Person)
)

@Composable
fun MyDamarApp(viewModel: MyDamarViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingBriefPackage by remember { mutableStateOf<ServicePackage?>(null) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(uiState.authSuccessBanner) {
        if (uiState.authSuccessBanner != null) {
            delay(4500L)
            viewModel.clearAuthSuccessBanner()
        }
    }

    MyDamarTheme(darkTheme = uiState.isDarkMode) {
        val detailItem = uiState.selectedItem

        when {
            uiState.showAuthScreen -> {
                AuthScreen(
                    initialIsRegister = uiState.authInitialIsRegister,
                    savedAccounts = uiState.savedAccounts,
                    trustedDeviceCount = uiState.trustedDevices.size,
                    canDismiss = uiState.currentUser != null,
                    onDismiss = { viewModel.openAuthScreen(false) },
                    onValidateStepOne = { method, id, pass ->
                        viewModel.validateAuthStepOne(method, id, pass)
                    },
                    onGenerateMfaCode = { ch, dest ->
                        viewModel.generateMfaDemoCode(ch, dest)
                    },
                    onSubmitAuth = { isReg, method, id, name, pass, mfa ->
                        viewModel.submitAuth(isReg, method, id, name, pass, mfa)
                    },
                    onSwitchSavedAccount = { acc -> viewModel.switchAccount(acc) }
                )
            }

            detailItem != null -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    ItemDetailScreen(
                        item = detailItem,
                        onBack = { viewModel.closeItemDetail() },
                        onAddPhysicalToCart = { item, variant, qty ->
                            viewModel.addPhysicalToCart(item, variant, qty)
                        },
                        onOpenBriefForPackage = { item, pkg ->
                            pendingBriefPackage = pkg
                            viewModel.openDesignBriefSheet(item.id)
                        },
                        onOpenChat = { sellerId, itemId ->
                            viewModel.openChatForSeller(sellerId, itemId)
                        },
                        onSubmitReview = { itemId, rating, comment, uri ->
                            viewModel.addProductReview(itemId, rating, comment, uri)
                        }
                    )
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(top = 48.dp)
                    )
                }
            }

            uiState.showCartScreen -> {
                OverlayScreenScaffold(
                    title = "Keranjang & Checkout Terpadu",
                    snackbarHostState = snackbarHostState,
                    onBack = { viewModel.openCartScreen(false) }
                ) {
                    CartCheckoutScreen(
                        uiState = uiState,
                        onToggleSelect = { viewModel.toggleCartItemSelected(it) },
                        onUpdateQuantity = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                        onSelectCourier = { viewModel.selectCourier(it) },
                        onSelectPayment = { viewModel.selectPaymentMethod(it) },
                        onSelectDeal = { dealId -> viewModel.selectCheckoutDeal(dealId) },
                        onOpenDealsTab = {
                            viewModel.openCartScreen(false)
                            viewModel.selectTab(MainTab.LIVE_DEALS)
                        },
                        onDetectShippingCity = { city -> viewModel.updateShippingDestinationCity(city) },
                        onCheckout = { viewModel.submitUnifiedCheckout() },
                        onBrowseHome = {
                            viewModel.openCartScreen(false)
                            viewModel.selectTab(MainTab.HOME)
                        }
                    )
                }
            }

            uiState.showChatScreen -> {
                OverlayScreenScaffold(
                    title = "Chat Penjual & Desainer",
                    snackbarHostState = snackbarHostState,
                    onBack = { viewModel.openChatScreen(false) }
                ) {
                    ChatScreen(
                        uiState = uiState,
                        onOpenThread = { viewModel.openChatThread(it) },
                        onSendMessage = { tid, txt, att -> viewModel.sendChatMessage(tid, txt, att) },
                        onAcceptCustomOffer = { tid, mid -> viewModel.acceptCustomOfferIntoCart(tid, mid) }
                    )
                }
            }

            uiState.showSellerCenterScreen -> {
                OverlayScreenScaffold(
                    title = "Seller & Designer Center",
                    snackbarHostState = snackbarHostState,
                    onBack = { viewModel.openSellerCenterScreen(false) }
                ) {
                    SellerCenterScreen(
                        uiState = uiState,
                        onAdjustStock = { iid, vid, delta -> viewModel.adjustSellerVariantStock(iid, vid, delta) },
                        onPublishListing = { type, title, price, cat, qty ->
                            viewModel.publishNewListing(type, title, price, cat, qty)
                        },
                        onDeliverDesignPreview = { oid -> viewModel.deliverDesignPreviewFromSeller(oid) },
                        onShipPhysicalOrder = { oid -> viewModel.shipPhysicalOrderFromSeller(oid) },
                        onWithdrawBalance = { amt -> viewModel.withdrawSellerBalance(amt) },
                        onOpenKyc = { purpose -> viewModel.openKycSheet(true, purpose) },
                        onToggleLivePin = { itemId -> viewModel.toggleLivePinnedProduct(itemId) },
                        onToggleLiveVoucher = { vid -> viewModel.toggleLiveVoucherActive(vid) },
                        onBroadcastLiveVoucher = { vid -> viewModel.broadcastLiveVoucher(vid) },
                        onFeedback = { msg -> viewModel.showSnackbar(msg) }
                    )
                }
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            Column {
                                DamarTopBrandBar(
                                    isDarkMode = uiState.isDarkMode,
                                    cartCount = uiState.cartBadgeCount,
                                    pendingOffersCount = uiState.pendingCustomOffersCount,
                                    userName = uiState.currentUser?.fullName,
                                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                                    onOpenCart = { viewModel.openCartScreen(true) },
                                    onOpenChat = { viewModel.openChatScreen(true) },
                                    onOpenAuthOrProfile = {
                                        if (uiState.currentUser == null) {
                                            viewModel.openAuthScreen(true, isRegister = false)
                                        } else {
                                            viewModel.selectTab(MainTab.ACCOUNT)
                                        }
                                    },
                                    onOpenArchitecture = { viewModel.setArchitectureSheetVisible(true) },
                                    onOpenPermissions = { viewModel.setPermissionsSheetVisible(true) }
                                )
                                AnimatedVisibility(visible = uiState.authSuccessBanner != null) {
                                    uiState.authSuccessBanner?.let { banner ->
                                        Surface(
                                            color = DamarSuccess,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                                .testTag("auth_success_banner")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                                                Text(
                                                    text = banner,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(onClick = { viewModel.clearAuthSuccessBanner() }) {
                                                    Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                    navDestinations.forEach { dest ->
                                        val selected = uiState.activeTab == dest.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            modifier = Modifier.testTag("nav_${dest.tab.name}"),
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            },
                                            label = { Text(dest.label, maxLines = 1) }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useNavRail) {
                                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                    navDestinations.forEach { dest ->
                                        val selected = uiState.activeTab == dest.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            },
                                            label = { Text(dest.label) }
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                when (uiState.activeTab) {
                                    MainTab.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onSearchChange = { viewModel.updateSearchQuery(it) },
                                        onSelectFilter = { viewModel.selectFilter(it) },
                                        onItemClick = { viewModel.openItemDetail(it) },
                                        onOpenLiveDeals = { viewModel.selectTab(MainTab.LIVE_DEALS) },
                                        onOpenServices = { viewModel.selectTab(MainTab.SERVICES) },
                                        onOpenSellerCenter = { viewModel.openSellerCenterScreen(true) },
                                        onOpenAuth = {
                                            if (uiState.currentUser == null) {
                                                viewModel.openAuthScreen(true, isRegister = true)
                                            } else {
                                                viewModel.selectTab(MainTab.ACCOUNT)
                                            }
                                        }
                                    )

                                    MainTab.LIVE_DEALS -> LiveDealsScreen(
                                        uiState = uiState,
                                        onClaimDeal = { viewModel.claimDealVoucher(it) },
                                        onPostLiveComment = { rid, c -> viewModel.postLiveComment(rid, c) },
                                        onToggleVideoLike = { viewModel.toggleVideoLike(it) },
                                        onOpenItem = { viewModel.openItemDetail(it) }
                                    )

                                    MainTab.SERVICES -> ServicesHubScreen(
                                        uiState = uiState,
                                        onPayDigitalService = { prod, target, amt ->
                                            viewModel.payDigitalService(prod, target, amt)
                                        },
                                        onBrowseDesignServices = {
                                            viewModel.selectFilter(CatalogFilter.DESIGN)
                                            viewModel.selectTab(MainTab.HOME)
                                        }
                                    )

                                    MainTab.ORDERS -> OrdersWorkspaceScreen(
                                        uiState = uiState,
                                        onOpenOrder = { viewModel.openOrderWorkspace(it) },
                                        onAdvancePhysicalTracking = { viewModel.advancePhysicalTracking(it) },
                                        onRequestRevision = { id, note -> viewModel.requestDesignRevision(id, note) },
                                        onApproveDesignReleaseEscrow = { viewModel.approveDesignAndReleaseEscrow(it) },
                                        onNotifyDownload = { msg -> viewModel.showSnackbar(msg) }
                                    )

                                    MainTab.ACCOUNT -> AccountProfileScreen(
                                        uiState = uiState,
                                        onOpenAuth = { isReg -> viewModel.openAuthScreen(true, isRegister = isReg) },
                                        onLogout = { viewModel.logoutAccount() },
                                        onOpenSellerCenter = { viewModel.openSellerCenterScreen(true) },
                                        onOpenActivityOrders = { viewModel.selectTab(MainTab.ORDERS) },
                                        onOpenFinanceServices = { viewModel.selectTab(MainTab.SERVICES) },
                                        onTopUpWallet = { amt, method -> viewModel.topUpWallet(amt, method) },
                                        onWithdrawWallet = { amt, bank -> viewModel.requestWalletWithdrawal(amt, bank) },
                                        onOpenKyc = { purpose -> viewModel.openKycSheet(true, purpose) },
                                        onUpdateSecurityQuestion = { q, a -> viewModel.updateSecurityQuestion(q, a) },
                                        onRequestAddTrustedDevice = { n, os -> viewModel.requestAddTrustedDevice(n, os) },
                                        onRequestRevokeTrustedDevice = { id -> viewModel.requestRevokeTrustedDevice(id) },
                                        onSendCsMessage = { msg -> viewModel.sendCustomerServiceMessage(msg) },
                                        onUpdatePrefs = { tr -> viewModel.updateAccountPreferences(tr) },
                                        onUpdatePassword = { pass -> viewModel.updateActivePassword(pass) },
                                        onAddAddress = { lbl, rec, ph, addr -> viewModel.addSavedAddress(lbl, rec, ph, addr) },
                                        onSetPrimaryAddress = { id -> viewModel.setPrimaryAddress(id) },
                                        onAddBankCard = { bk, num, hld, tp -> viewModel.addBankCard(bk, num, hld, tp) },
                                        onUnblockUser = { id -> viewModel.unblockUser(id) },
                                        onOpenPermissions = { viewModel.setPermissionsSheetVisible(true) },
                                        onOpenArchitecture = { viewModel.setArchitectureSheetVisible(true) },
                                        onRequestDeleteAccount = { viewModel.requestAccountDeletion() },
                                        onFeedback = { msg -> viewModel.showSnackbar(msg) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val briefItemId = uiState.showDesignBriefSheetForItemId
        val briefItem = uiState.listings.find { it.id == briefItemId }
        val briefPkg = pendingBriefPackage ?: briefItem?.servicePackages?.firstOrNull()
        if (briefItem != null && briefPkg != null) {
            DesignBriefSheet(
                item = briefItem,
                selectedPackage = briefPkg,
                onDismiss = { viewModel.openDesignBriefSheet(null) },
                onSubmitBrief = { brief ->
                    viewModel.addDesignServiceToCart(briefItem, briefPkg, brief)
                }
            )
        }

        if (uiState.showArchitectureSheet) {
            ArchitectureBlueprintModal(
                onDismiss = { viewModel.setArchitectureSheetVisible(false) },
                onCopied = { msg -> viewModel.showSnackbar(msg) }
            )
        }

        if (uiState.showPermissionsSheet) {
            PermissionsCenterModal(
                onDismiss = { viewModel.setPermissionsSheetVisible(false) },
                onFeedback = { msg -> viewModel.showSnackbar(msg) }
            )
        }

        if (uiState.showKycSheet) {
            KycVerificationSheet(
                kycProfile = uiState.kycProfile,
                purposeLabel = uiState.kycPurposeLabel,
                onDismiss = { viewModel.openKycSheet(false) },
                onSubmitKyc = { docType, docNum, fullName, birthDate, photoLabel ->
                    viewModel.submitKycVerification(docType, docNum, fullName, birthDate, photoLabel)
                }
            )
        }

        uiState.pendingHighRiskAction?.let { pending ->
            HighRiskVerificationDialog(
                pendingAction = pending,
                securityQuestion = uiState.securityQuestion,
                trustedDevices = uiState.trustedDevices,
                onDismiss = { viewModel.dismissHighRiskAction() },
                onConfirm = { answer -> viewModel.confirmHighRiskAction(answer) }
            )
        }
    }
}

@Composable
private fun OverlayScreenScaffold(
    title: String,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("overlay_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content()
        }
    }
}
