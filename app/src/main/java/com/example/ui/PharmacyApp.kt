package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CustomerEntity
import com.example.data.local.StorePromotionEntity
import com.example.domain.StoreAnalyticsSnapshot
import com.example.ui.components.GmailSearchBar
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPercent
import com.example.ui.screens.CustomerDetailScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DrugDetailScreen
import com.example.ui.screens.DrugsScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.sheets.CustomerFormSheet
import com.example.ui.sheets.DrugFormSheet
import com.example.ui.sheets.PromotionFormSheet
import com.example.ui.sheets.PurchaseFormSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PharmacyApp(viewModel: PharmacyViewModel) {
    val snapshot by viewModel.analytics.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val customerFilter by viewModel.customerFilter.collectAsStateWithLifecycle()
    val drugSortMode by viewModel.drugSortMode.collectAsStateWithLifecycle()
    val drugTypeFilter by viewModel.drugTypeFilter.collectAsStateWithLifecycle()
    val orderFilter by viewModel.orderFilter.collectAsStateWithLifecycle()
    val detailDestination by viewModel.detailDestination.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showCustomerSheet by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showDrugSheet by remember { mutableStateOf(false) }
    var showPurchaseSheet by remember { mutableStateOf(false) }
    var preselectedCustomerId by remember { mutableStateOf<Long?>(null) }
    var preselectedDrugId by remember { mutableStateOf<Long?>(null) }
    var showPromotionSheet by remember { mutableStateOf(false) }
    var editingPromotion by remember { mutableStateOf<StorePromotionEntity?>(null) }
    var showStoreSheet by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Detail screens (CustomerDetail / DrugDetail)
    when (val dest = detailDestination) {
        is DetailDestination.CustomerDetail -> {
            val cm = snapshot.customerMetrics.firstOrNull { it.customer.id == dest.customerId }
            if (cm != null) {
                val custOrders = snapshot.enrichedPurchases.filter { it.record.customerId == dest.customerId }
                CustomerDetailScreen(
                    metrics = cm,
                    orders = custOrders,
                    onBack = { viewModel.closeDetail() },
                    onEditCustomer = {
                        editingCustomer = it
                        showCustomerSheet = true
                    },
                    onToggleStar = { viewModel.toggleCustomerStar(cm.customer.id, cm.customer.isStarred) },
                    onDeleteCustomer = { viewModel.deleteCustomer(cm.customer) },
                    onAddPurchaseForCustomer = {
                        preselectedCustomerId = cm.customer.id
                        preselectedDrugId = null
                        showPurchaseSheet = true
                    },
                    onOpenDrugDetail = { viewModel.openDrugDetail(it) }
                )
            } else {
                LaunchedEffect(dest) { viewModel.closeDetail() }
            }
        }

        is DetailDestination.DrugDetail -> {
            val dm = snapshot.drugMetricsByVolume.firstOrNull { it.drug.id == dest.drugId }
            if (dm != null) {
                DrugDetailScreen(
                    metrics = dm,
                    onBack = { viewModel.closeDetail() },
                    onDeleteDrug = { viewModel.deleteDrug(dm.drug) },
                    onUpdateStock = { newStock -> viewModel.updateDrugStock(dm.drug.id, newStock) },
                    onAddPurchaseForDrug = {
                        preselectedCustomerId = null
                        preselectedDrugId = dm.drug.id
                        showPurchaseSheet = true
                    },
                    onOpenCustomerDetail = { viewModel.openCustomerDetail(it) }
                )
            } else {
                LaunchedEffect(dest) { viewModel.closeDetail() }
            }
        }

        null -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    GmailNavigationDrawerContent(
                        snapshot = snapshot,
                        activeTab = activeTab,
                        customerFilter = customerFilter,
                        drugSortMode = drugSortMode,
                        onSelectCustomers = { filter ->
                            viewModel.selectCustomerFilter(filter)
                            viewModel.selectTab(AppTab.CUSTOMERS)
                            scope.launch { drawerState.close() }
                        },
                        onSelectDashboard = {
                            viewModel.selectTab(AppTab.DASHBOARD)
                            scope.launch { drawerState.close() }
                        },
                        onSelectDrugs = { mode ->
                            viewModel.selectDrugTypeFilter(DrugTypeFilter.ALL)
                            viewModel.selectDrugSortMode(mode)
                            viewModel.selectTab(AppTab.DRUGS)
                            scope.launch { drawerState.close() }
                        },
                        onSelectSlowMoving = {
                            viewModel.selectDrugSortMode(DrugSortMode.STOCK)
                            viewModel.selectDrugTypeFilter(DrugTypeFilter.SLOW_MOVING)
                            viewModel.selectTab(AppTab.DRUGS)
                            scope.launch { drawerState.close() }
                        },
                        onSelectNearExpiry = {
                            viewModel.selectDrugSortMode(DrugSortMode.STOCK)
                            viewModel.selectDrugTypeFilter(DrugTypeFilter.NEAR_EXPIRY)
                            viewModel.selectTab(AppTab.DRUGS)
                            scope.launch { drawerState.close() }
                        },
                        onSelectOrders = { filter ->
                            viewModel.selectOrderFilter(filter)
                            viewModel.selectTab(AppTab.ORDERS)
                            scope.launch { drawerState.close() }
                        },
                        onAddPromotion = {
                            editingPromotion = null
                            showPromotionSheet = true
                            scope.launch { drawerState.close() }
                        },
                        onLoadDemo = {
                            viewModel.loadDemoDataset()
                            scope.launch { drawerState.close() }
                        },
                        onRequestClear = {
                            showClearConfirm = true
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 680.dp

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            Column(modifier = Modifier.statusBarsPadding()) {
                                val placeholder = when (activeTab) {
                                    AppTab.CUSTOMERS -> "搜索客户姓名、慢病、医保、常购药..."
                                    AppTab.DASHBOARD -> "药客通 · 经营看板与复购分析"
                                    AppTab.DRUGS -> "搜索药品通用名、规格、疾病种类..."
                                    AppTab.ORDERS -> "搜索处方号、医院、医师、客户..."
                                }
                                GmailSearchBar(
                                    query = searchQuery,
                                    placeholder = placeholder,
                                    onQueryChange = { viewModel.updateSearchQuery(it) },
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onProfileClick = { showStoreSheet = true }
                                )
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = tabIcon(tab, selected),
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            val (fabText, fabIcon, fabAction) = when (activeTab) {
                                AppTab.CUSTOMERS -> Triple(
                                    "采购开单",
                                    Icons.Rounded.AddShoppingCart
                                ) {
                                    preselectedCustomerId = null
                                    preselectedDrugId = null
                                    showPurchaseSheet = true
                                }
                                AppTab.DASHBOARD -> Triple(
                                    "采购开单",
                                    Icons.Rounded.AddShoppingCart
                                ) {
                                    preselectedCustomerId = null
                                    preselectedDrugId = null
                                    showPurchaseSheet = true
                                }
                                AppTab.DRUGS -> Triple(
                                    "新增药品",
                                    Icons.Rounded.Medication
                                ) { showDrugSheet = true }
                                AppTab.ORDERS -> Triple(
                                    "登记采购",
                                    Icons.Rounded.AddShoppingCart
                                ) {
                                    preselectedCustomerId = null
                                    preselectedDrugId = null
                                    showPurchaseSheet = true
                                }
                            }
                            ExtendedFloatingActionButton(
                                onClick = fabAction,
                                icon = { Icon(imageVector = fabIcon, contentDescription = null) },
                                text = { Text(fabText, fontWeight = FontWeight.SemiBold) },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("gmail_primary_fab")
                            )
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    AppTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = tabIcon(tab, selected),
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) }
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                when (activeTab) {
                                    AppTab.CUSTOMERS -> CustomersScreen(
                                        snapshot = snapshot,
                                        searchQuery = searchQuery,
                                        activeFilter = customerFilter,
                                        onFilterSelected = { viewModel.selectCustomerFilter(it) },
                                        onCustomerClick = { viewModel.openCustomerDetail(it) },
                                        onToggleStar = { id, starred -> viewModel.toggleCustomerStar(id, starred) },
                                        onOpenDashboard = { viewModel.selectTab(AppTab.DASHBOARD) },
                                        onOpenDrugDetail = { viewModel.openDrugDetail(it) },
                                        onQuickMarkTodayPromo = { viewModel.quickMarkTodayPromotion() },
                                        onEditPromotion = { promo ->
                                            editingPromotion = promo
                                            showPromotionSheet = true
                                        },
                                        onLoadDemo = { viewModel.loadDemoDataset() },
                                        onAddCustomerClick = {
                                            editingCustomer = null
                                            showCustomerSheet = true
                                        }
                                    )

                                    AppTab.DASHBOARD -> DashboardScreen(
                                        snapshot = snapshot,
                                        onOpenCustomerDetail = { viewModel.openCustomerDetail(it) },
                                        onOpenDrugDetail = { viewModel.openDrugDetail(it) },
                                        onOpenAllRankings = { mode ->
                                            viewModel.selectDrugTypeFilter(DrugTypeFilter.ALL)
                                            viewModel.selectDrugSortMode(mode)
                                            viewModel.selectTab(AppTab.DRUGS)
                                        },
                                        onOpenSlowMoving = {
                                            viewModel.selectDrugSortMode(DrugSortMode.STOCK)
                                            viewModel.selectDrugTypeFilter(DrugTypeFilter.SLOW_MOVING)
                                            viewModel.selectTab(AppTab.DRUGS)
                                        },
                                        onOpenNearExpiry = {
                                            viewModel.selectDrugSortMode(DrugSortMode.STOCK)
                                            viewModel.selectDrugTypeFilter(DrugTypeFilter.NEAR_EXPIRY)
                                            viewModel.selectTab(AppTab.DRUGS)
                                        },
                                        onOpenChronicChurn = {
                                            viewModel.selectCustomerFilter(CustomerFilter.CHRONIC_CHURN)
                                            viewModel.selectTab(AppTab.CUSTOMERS)
                                        },
                                        onQuickMarkTodayPromo = { viewModel.quickMarkTodayPromotion() },
                                        onAddPromotion = {
                                            editingPromotion = null
                                            showPromotionSheet = true
                                        },
                                        onEditPromotion = { promo ->
                                            editingPromotion = promo
                                            showPromotionSheet = true
                                        },
                                        onDeletePromotion = { viewModel.deletePromotion(it) },
                                        onLoadDemo = { viewModel.loadDemoDataset() },
                                        onAddPurchase = {
                                            preselectedCustomerId = null
                                            preselectedDrugId = null
                                            showPurchaseSheet = true
                                        }
                                    )

                                    AppTab.DRUGS -> DrugsScreen(
                                        snapshot = snapshot,
                                        searchQuery = searchQuery,
                                        sortMode = drugSortMode,
                                        typeFilter = drugTypeFilter,
                                        onSortModeChange = { viewModel.selectDrugSortMode(it) },
                                        onTypeFilterChange = { viewModel.selectDrugTypeFilter(it) },
                                        onDrugClick = { viewModel.openDrugDetail(it) },
                                        onLoadDemo = { viewModel.loadDemoDataset() },
                                        onAddDrugClick = { showDrugSheet = true }
                                    )

                                    AppTab.ORDERS -> OrdersScreen(
                                        snapshot = snapshot,
                                        searchQuery = searchQuery,
                                        activeFilter = orderFilter,
                                        onFilterChange = { viewModel.selectOrderFilter(it) },
                                        onOpenCustomer = { viewModel.openCustomerDetail(it) },
                                        onToggleVerified = { id, verified -> viewModel.togglePharmacistVerified(id, verified) },
                                        onDeleteOrder = { viewModel.deletePurchaseRecord(it) },
                                        onLoadDemo = { viewModel.loadDemoDataset() },
                                        onAddPurchase = {
                                            preselectedCustomerId = null
                                            preselectedDrugId = null
                                            showPurchaseSheet = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Store Quick Actions Modal (from top-right Gmail-style account avatar)
    if (showStoreSheet) {
        ModalBottomSheet(onDismissRequest = { showStoreSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocalPharmacy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "药客通 · 本地药店工作台",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "当前：${snapshot.totalCustomers}位客户 · 门店营收 ${formatCurrency(snapshot.totalRevenue)} · 复购率 ${formatPercent(snapshot.storeRepurchaseRate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                QuickActionItem("新增客户与社保档案", Icons.Rounded.PersonAdd) {
                    showStoreSheet = false
                    editingCustomer = null
                    showCustomerSheet = true
                }
                QuickActionItem("新增药品目录", Icons.Rounded.Medication) {
                    showStoreSheet = false
                    showDrugSheet = true
                }
                QuickActionItem("新增采购与处方开单", Icons.Rounded.AddShoppingCart) {
                    showStoreSheet = false
                    preselectedCustomerId = null
                    preselectedDrugId = null
                    showPurchaseSheet = true
                }
                QuickActionItem("记录门店促销活动 / 标记今日活动", Icons.Rounded.Campaign) {
                    showStoreSheet = false
                    editingPromotion = null
                    showPromotionSheet = true
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                QuickActionItem("一键加载药店演示数据", Icons.Rounded.AutoAwesome) {
                    showStoreSheet = false
                    viewModel.loadDemoDataset()
                }
                QuickActionItem("清空本地全部数据", Icons.Rounded.DeleteSweep) {
                    showStoreSheet = false
                    showClearConfirm = true
                }
            }
        }
    }

    if (showCustomerSheet) {
        CustomerFormSheet(
            existing = editingCustomer,
            onDismiss = { showCustomerSheet = false },
            onSave = {
                viewModel.saveCustomer(it)
                showCustomerSheet = false
            }
        )
    }

    if (showDrugSheet) {
        DrugFormSheet(
            onDismiss = { showDrugSheet = false },
            onSave = {
                viewModel.saveDrug(it)
                showDrugSheet = false
            }
        )
    }

    if (showPurchaseSheet) {
        PurchaseFormSheet(
            customers = snapshot.customerMetrics.map { it.customer },
            drugs = snapshot.drugMetricsByVolume.map { it.drug },
            preselectedCustomerId = preselectedCustomerId,
            preselectedDrugId = preselectedDrugId,
            onDismiss = { showPurchaseSheet = false },
            onSave = {
                viewModel.addPurchaseRecord(it)
                showPurchaseSheet = false
            }
        )
    }

    if (showPromotionSheet) {
        PromotionFormSheet(
            existing = editingPromotion,
            onDismiss = { showPromotionSheet = false },
            onSave = {
                viewModel.savePromotion(it)
                showPromotionSheet = false
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("确认清空本地数据？") },
            text = { Text("该操作将移除当前设备上的所有客户档案、药品目录与采购处方记录，清空后可随时重新录入或导入演示数据。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllData()
                        showClearConfirm = false
                    }
                ) {
                    Text("确认清空", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun QuickActionItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(title) },
        selected = false,
        onClick = onClick,
        icon = { Icon(imageVector = icon, contentDescription = null) },
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
private fun GmailNavigationDrawerContent(
    snapshot: StoreAnalyticsSnapshot,
    activeTab: AppTab,
    customerFilter: CustomerFilter,
    drugSortMode: DrugSortMode,
    onSelectCustomers: (CustomerFilter) -> Unit,
    onSelectDashboard: () -> Unit,
    onSelectDrugs: (DrugSortMode) -> Unit,
    onSelectSlowMoving: () -> Unit,
    onSelectNearExpiry: () -> Unit,
    onSelectOrders: (OrderFilter) -> Unit,
    onAddPromotion: () -> Unit,
    onLoadDemo: () -> Unit,
    onRequestClear: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(304.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalPharmacy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "药客通",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "药店客户与复购经营台",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

            DrawerSectionLabel("客户收件箱")
            NavigationDrawerItem(
                label = { Text("全部客户") },
                badge = { Text("${snapshot.totalCustomers}") },
                icon = { Icon(Icons.Rounded.People, contentDescription = null) },
                selected = activeTab == AppTab.CUSTOMERS && customerFilter == CustomerFilter.ALL,
                onClick = { onSelectCustomers(CustomerFilter.ALL) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("高复购客户 VIP") },
                badge = { Text("${snapshot.customerMetrics.count { it.skuRepurchaseRate >= 50.0 }}") },
                icon = { Icon(Icons.Rounded.Star, contentDescription = null) },
                selected = activeTab == AppTab.CUSTOMERS && customerFilter == CustomerFilter.HIGH_REPURCHASE,
                onClick = { onSelectCustomers(CustomerFilter.HIGH_REPURCHASE) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("社保 / 医保客户") },
                badge = { Text("${snapshot.customerMetrics.count { it.customer.insuranceType != "自费" }}") },
                icon = { Icon(Icons.Rounded.HealthAndSafety, contentDescription = null) },
                selected = activeTab == AppTab.CUSTOMERS && customerFilter == CustomerFilter.INSURED,
                onClick = { onSelectCustomers(CustomerFilter.INSURED) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            DrawerSectionLabel("经营分析与排行榜")

            NavigationDrawerItem(
                label = { Text("门店趋势与经营看板") },
                icon = { Icon(Icons.Rounded.Analytics, contentDescription = null) },
                selected = activeTab == AppTab.DASHBOARD,
                onClick = onSelectDashboard,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("记录门店促销活动") },
                badge = {
                    val count = snapshot.promotionOverview.totalPromotions
                    if (snapshot.promotionOverview.todayActivePromotions.isNotEmpty()) {
                        Text("今日进行中")
                    } else if (count > 0) {
                        Text("${count}场")
                    }
                },
                icon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                selected = false,
                onClick = onAddPromotion,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("单品销量排行榜") },
                icon = { Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null) },
                selected = activeTab == AppTab.DRUGS && drugSortMode == DrugSortMode.VOLUME,
                onClick = { onSelectDrugs(DrugSortMode.VOLUME) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("单品销售额排行榜") },
                icon = { Icon(Icons.Rounded.MonetizationOn, contentDescription = null) },
                selected = activeTab == AppTab.DRUGS && drugSortMode == DrugSortMode.REVENUE,
                onClick = { onSelectDrugs(DrugSortMode.REVENUE) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("药品复购率排行") },
                icon = { Icon(Icons.Rounded.Repeat, contentDescription = null) },
                selected = activeTab == AppTab.DRUGS && drugSortMode == DrugSortMode.REPURCHASE,
                onClick = { onSelectDrugs(DrugSortMode.REPURCHASE) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("药品库存排名") },
                badge = { Text("${snapshot.totalStockUnits}盒") },
                icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
                selected = activeTab == AppTab.DRUGS && drugSortMode == DrugSortMode.STOCK,
                onClick = { onSelectDrugs(DrugSortMode.STOCK) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("慢病流失预警") },
                badge = { Text("${snapshot.chronicChurnAlerts.size}") },
                icon = { Icon(Icons.Rounded.PersonOff, contentDescription = null) },
                selected = activeTab == AppTab.CUSTOMERS && customerFilter == CustomerFilter.CHRONIC_CHURN,
                onClick = { onSelectCustomers(CustomerFilter.CHRONIC_CHURN) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("近效期预警") },
                badge = { Text("${snapshot.nearExpiryDrugs.size}") },
                icon = { Icon(Icons.Rounded.EventBusy, contentDescription = null) },
                selected = false,
                onClick = onSelectNearExpiry,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("滞销药品预警") },
                badge = { Text("${snapshot.slowMovingDrugs.size}") },
                icon = { Icon(Icons.Rounded.WarningAmber, contentDescription = null) },
                selected = false,
                onClick = onSelectSlowMoving,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("处方药登记与审方") },
                badge = {
                    if (snapshot.pendingVerifyRxCount > 0) {
                        Text("待审 ${snapshot.pendingVerifyRxCount}")
                    } else {
                        Text("${snapshot.rxOrderCount}")
                    }
                },
                icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null) },
                selected = activeTab == AppTab.ORDERS,
                onClick = { onSelectOrders(OrderFilter.RX_ONLY) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            DrawerSectionLabel("本地数据工具")

            NavigationDrawerItem(
                label = { Text("一键加载演示数据") },
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                selected = false,
                onClick = onLoadDemo,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
            NavigationDrawerItem(
                label = { Text("清空本地数据") },
                icon = { Icon(Icons.Rounded.DeleteSweep, contentDescription = null) },
                selected = false,
                onClick = onRequestClear,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
    )
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector {
    return when (tab) {
        AppTab.CUSTOMERS -> if (selected) Icons.Rounded.People else Icons.Outlined.People
        AppTab.DASHBOARD -> if (selected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
        AppTab.DRUGS -> if (selected) Icons.Rounded.Medication else Icons.Outlined.Medication
        AppTab.ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    }
}
