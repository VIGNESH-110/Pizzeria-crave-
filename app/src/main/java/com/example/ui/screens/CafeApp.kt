package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.CartItem
import com.example.data.model.MenuCategory
import com.example.data.model.MenuItem
import com.example.data.model.Order
import com.example.ui.viewmodel.CafeViewModel
import com.example.ui.theme.BaseDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.TextWarmWhite
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.PizzaCheddar
import com.example.ui.theme.PizzaTomato
import com.example.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class NavigationTab(val route: String, val title: String, val icon: ImageVector) {
    object Menu : NavigationTab("menu", "Menu", Icons.Filled.MenuBook)
    object Track : NavigationTab("track", "Track", Icons.Filled.DeliveryDining)
    object Owner : NavigationTab("owner", "Owner Board", Icons.Filled.Notifications)
}

@Composable
fun CafeApp(
    modifier: Modifier = Modifier,
    viewModel: CafeViewModel = viewModel()
) {
    var currentTab by remember { mutableStateOf<NavigationTab>(NavigationTab.Menu) }
    val cart by viewModel.cartState.collectAsState()
    val trackedOrderId by viewModel.trackedOrderId.collectAsState()
    val activeNotifications by viewModel.activeOwnerNotifications.collectAsState()

    // Control UI overlays
    var showCartDialog by remember { mutableStateOf(false) }
    var selectedItemForSizeDialog by remember { mutableStateOf<MenuItem?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val tabs = listOf(NavigationTab.Menu, NavigationTab.Track, NavigationTab.Owner)
                    tabs.forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab },
                            icon = {
                                if (tab == NavigationTab.Owner && activeNotifications.isNotEmpty()) {
                                    BadgedBox(badge = {
                                        Badge(containerColor = PizzaTomato) {
                                            Text(
                                                text = activeNotifications.size.toString(),
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsActive,
                                            contentDescription = tab.title
                                        )
                                    }
                                } else {
                                    Icon(imageVector = tab.icon, contentDescription = tab.title)
                                }
                            },
                            label = { Text(text = tab.title, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PizzaTomato,
                                selectedTextColor = PizzaTomato,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = PizzaTomato.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag("nav_item_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    // Top Right Ambient Glow (PizzaTomato)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PizzaTomato.copy(alpha = 0.08f), Color.Transparent),
                            radius = size.width * 0.8f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.9f, size.height * 0.1f)
                        ),
                        radius = size.width * 0.8f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.9f, size.height * 0.1f)
                    )
                    // Bottom Left Ambient Glow (PizzaCheddar)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PizzaCheddar.copy(alpha = 0.05f), Color.Transparent),
                            radius = size.width * 0.8f,
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.1f, size.height * 0.9f)
                        ),
                        radius = size.width * 0.8f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.1f, size.height * 0.9f)
                    )
                }
        ) {
            // Main views based on active Tab
            when (currentTab) {
                is NavigationTab.Menu -> {
                    MenuScreen(
                        viewModel = viewModel,
                        onItemClick = { item ->
                            if (item.isMultiSized) {
                                selectedItemForSizeDialog = item
                            } else {
                                viewModel.addToCart(item, sizeName = null, price = item.singlePrice)
                            }
                        },
                        onOpenCart = { showCartDialog = true }
                    )
                }
                is NavigationTab.Track -> {
                    TrackScreen(
                        viewModel = viewModel,
                        onGoToMenu = { currentTab = NavigationTab.Menu }
                    )
                }
                is NavigationTab.Owner -> {
                    OwnerScreen(
                        viewModel = viewModel
                    )
                }
            }

            // In-app Notification Alert Banner for the Owner
            AnimatedVisibility(
                visible = activeNotifications.isNotEmpty() && currentTab != NavigationTab.Owner,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .widthIn(max = 500.dp)
            ) {
                val latestAlert = activeNotifications.firstOrNull()
                if (latestAlert != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PizzaTomato),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { currentTab = NavigationTab.Owner }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = "New Order Alert",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(
                                    text = "New Order Recieved!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "From: ${latestAlert.customerName} (${latestAlert.id})",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Button(
                                onClick = { viewModel.acknowledgeNotification(latestAlert.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Approve", color = PizzaTomato, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Overlays
    if (showCartDialog) {
        CartDialog(
            viewModel = viewModel,
            onDismiss = { showCartDialog = false },
            onOrderPlaced = {
                showCartDialog = false
                currentTab = NavigationTab.Track
            }
        )
    }

    selectedItemForSizeDialog?.let { item ->
        SizeSelectionDialog(
            item = item,
            onDismiss = { selectedItemForSizeDialog = null },
            onConfirm = { selectedSize, price ->
                viewModel.addToCart(item, selectedSize, price)
                selectedItemForSizeDialog = null
            }
        )
    }
}

// ==================== TABS IMPLEMENTATIONS ====================

@Composable
fun MenuScreen(
    viewModel: CafeViewModel,
    onItemClick: (MenuItem) -> Unit,
    onOpenCart: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<MenuCategory?>(null) }
    val cart by viewModel.cartState.collectAsState()
    val totalCartCount = cart.sumOf { it.quantity }
    val totalCartPrice = cart.sumOf { it.totalPrice }

    val filteredItems = if (selectedCategory == null) {
        viewModel.menuItems
    } else {
        viewModel.menuItems.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Elegant Restaurant Header with visual gradients
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PizzaTomato.copy(alpha = 0.15f),
                                PizzaCheddar.copy(alpha = 0.04f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PIZZERIA CRAVE",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = PizzaCheddar
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = AccentGreen.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, AccentGreen),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "HALAL",
                                    color = AccentGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Fresh dough • Best taste • Real ingredients",
                            fontSize = 12.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    // Simple cart button at top corner
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenCart,
                            modifier = Modifier
                                .background(SurfaceDark, CircleShape)
                                .border(1.dp, PizzaCheddar.copy(alpha = 0.5f), CircleShape)
                                .testTag("top_cart_button")
                        ) {
                            BadgedBox(badge = {
                                if (totalCartCount > 0) {
                                    Badge(containerColor = PizzaTomato) {
                                        Text(text = totalCartCount.toString(), color = Color.White)
                                    }
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = PizzaCheddar
                                )
                            }
                        }
                    }
                }
            }

            // Categories list (Horizontal Pills)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                item {
                    val isAllSelected = selectedCategory == null
                    InputChip(
                        selected = isAllSelected,
                        onClick = { selectedCategory = null },
                        label = { Text("All Menu", fontWeight = FontWeight.Bold) },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = PizzaTomato,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceDark,
                            labelColor = TextMuted
                        ),
                        border = InputChipDefaults.inputChipBorder(
                            borderColor = BorderSlate,
                            selectedBorderColor = PizzaTomato,
                            enabled = true,
                            selected = isAllSelected
                        )
                    )
                }

                items(MenuCategory.values()) { category ->
                    val isSelected = selectedCategory == category
                    InputChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = { Text(category.displayName, fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            Icon(
                                imageVector = mapCategoryIcon(category),
                                contentDescription = category.displayName,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = PizzaTomato,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceDark,
                            labelColor = TextMuted,
                            leadingIconColor = if (isSelected) Color.White else TextMuted
                        ),
                        border = InputChipDefaults.inputChipBorder(
                            borderColor = BorderSlate,
                            selectedBorderColor = PizzaTomato,
                            enabled = true,
                            selected = isSelected
                        ),
                        modifier = Modifier.testTag("category_${category.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main menu display lists
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(filteredItems) { item ->
                    MenuCard(
                        item = item,
                        onAddClick = { onItemClick(item) }
                    )
                }
            }
        }

        // Checkout Cart Bar Overlay
        if (totalCartCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(20.dp)
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
            ) {
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PizzaCheddar.copy(alpha = 0.5f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.clickable { onOpenCart() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = "Cart item indicator",
                                tint = PizzaCheddar,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "$totalCartCount Items Added",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Total: ₹${totalCartPrice}",
                                    fontSize = 13.sp,
                                    color = PizzaCheddar,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = onOpenCart,
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("view_cart_bar")
                        ) {
                            Text(text = "View Cart", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackScreen(
    viewModel: CafeViewModel,
    onGoToMenu: () -> Unit
) {
    val trackedOrderId by viewModel.trackedOrderId.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    
    // Look up active order
    val trackedOrder = allOrders.find { it.id == trackedOrderId }
    
    var lookupQuery by remember { mutableStateOf("") }
    var searchError by remember { mutableStateOf(false) }
    var activeSubTab by remember { mutableStateOf(0) } // 0 = My Orders, 1 = Track By ID

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ORDER TRACKING",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = PizzaCheddar,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                textAlign = TextAlign.Center
            )
        }

        if (trackedOrder == null) {
            // Segmented Tab Selector for "My Orders" vs "Track Live Search"
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceDark)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val tabTitles = listOf("My Orders History", "Track By ID")
                    tabTitles.forEachIndexed { index, title ->
                        val isSelected = activeSubTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PizzaTomato else Color.Transparent)
                                .clickable { activeSubTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (isSelected) Color.White else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            if (activeSubTab == 0) {
                // ==================== MY ORDERS TAB ====================
                
                // Metrics / Spend Cards
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Orders Metric
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            border = BorderStroke(1.dp, BorderSlate),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = "Total Orders Count",
                                    tint = PizzaCheddar,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Total Orders", fontSize = 10.sp, color = TextMuted)
                                Text(text = "${allOrders.size}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                            }
                        }

                        // Total Spent Metric
                        Card(
                            modifier = Modifier.weight(1.3f),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            border = BorderStroke(1.dp, BorderSlate),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingCart,
                                    contentDescription = "Total Money Spent",
                                    tint = AccentGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Total Spent", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    text = "₹${allOrders.sumOf { it.totalAmount }.toInt()}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }

                        // Active Cooking Metric
                        val activeCookingCount = allOrders.count { it.status != "Completed" }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            border = BorderStroke(1.dp, BorderSlate),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeliveryDining,
                                    contentDescription = "Active cooking or logistics",
                                    tint = PizzaTomato,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Active Cook", fontSize = 10.sp, color = TextMuted)
                                Text(text = "$activeCookingCount", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                            }
                        }
                    }
                }

                if (allOrders.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 500.dp)
                                .padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "No history",
                                tint = TextMuted.copy(alpha = 0.5f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No past orders found in local cache.",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onGoToMenu,
                                colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Browse Delicious Pizzas")
                            }
                        }
                    }
                } else {
                    items(allOrders) { order ->
                        var isExpanded by remember { mutableStateOf(false) }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 500.dp)
                                .animateContentSize()
                                .clickable { isExpanded = !isExpanded }
                                .testTag("card_${order.id}"),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            border = BorderStroke(1.dp, BorderSlate),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Card Top: ID & Status & Chevron
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = order.id,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = PizzaCheddar
                                        )
                                        Text(
                                            text = formatTimestamp(order.timestamp),
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = getStatusColor(order.status).copy(alpha = 0.15f),
                                            border = BorderStroke(1.dp, getStatusColor(order.status)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = order.status,
                                                color = getStatusColor(order.status),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        Icon(
                                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = if (isExpanded) "Collapse past order" else "Expand past order",
                                            tint = PizzaCheddar.copy(alpha = 0.8f),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                if (!isExpanded) {
                                    // Collapsed Mode: Clean dynamic line item summary + total price on the right
                                    val parsedItems = viewModel.parseOrderItems(order.itemsJson)
                                    val itemsSummary = parsedItems.joinToString(", ") { "${it.quantity}x ${it.name}" }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = itemsSummary,
                                            fontSize = 12.sp,
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )
                                        Text(
                                            text = "₹${order.totalAmount.toInt()}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                } else {
                                    // Expanded Mode: Full list breakdown with unit sub-totals
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        color = BorderSlate
                                    )

                                    // Card Middle: Detailed Items Ordered list
                                    val parsedItems = viewModel.parseOrderItems(order.itemsJson)
                                    parsedItems.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "•  ${item.quantity}x ",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = item.name,
                                                    fontSize = 12.sp,
                                                    color = TextWarmWhite
                                                )
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (item.selectedSize != null) {
                                                    Text(
                                                        text = item.selectedSize,
                                                        fontSize = 10.sp,
                                                        color = PizzaCheddar,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier
                                                            .background(PizzaCheddar.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "₹${item.totalPrice.toInt()}",
                                                    fontSize = 12.sp,
                                                    color = TextWarmWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Total Paid Amount",
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        )
                                        Text(
                                            text = "₹${order.totalAmount}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        color = BorderSlate
                                    )

                                    // Card Bottom: Interactive Reorder & Live Tracking Actions
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        var isReordered by remember { mutableStateOf(false) }
                                        Button(
                                            onClick = {
                                                viewModel.reorderOrder(order)
                                                isReordered = true
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isReordered) AccentGreen.copy(alpha = 0.15f) else PizzaCheddar.copy(alpha = 0.12f)
                                            ),
                                            border = BorderStroke(1.dp, if (isReordered) AccentGreen else PizzaCheddar),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isReordered) Icons.Filled.Check else Icons.Filled.Add,
                                                contentDescription = "Reorder meal",
                                                tint = if (isReordered) AccentGreen else PizzaCheddar,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isReordered) "Added to Cart!" else "Reorder Meal",
                                                color = if (isReordered) AccentGreen else PizzaCheddar,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Button(
                                            onClick = { viewModel.trackExistingOrder(order.id) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeliveryDining,
                                                contentDescription = "Live progress tracking",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Track Live",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ==================== SEARCH TRACKER TAB ====================
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                colors = listOf(
                                    BorderSlate,
                                    PizzaCheddar.copy(alpha = 0.3f),
                                    BorderSlate
                                )
                            )
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Track Your CRAVE Order",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Enter your tracking ID below to check live pizza baking or logistics progress.",
                                fontSize = 12.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = lookupQuery,
                                    onValueChange = {
                                        lookupQuery = it
                                        searchError = false
                                    },
                                    label = { Text("Order ID (e.g., #CRAVE-1234)") },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PizzaCheddar,
                                        unfocusedBorderColor = BorderSlate,
                                        focusedLabelColor = PizzaCheddar,
                                        unfocusedLabelColor = TextMuted
                                    ),
                                    modifier = Modifier
                                        .weight(1.0f)
                                        .testTag("track_lookup_input")
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = {
                                        val match = allOrders.find { it.id.equals(lookupQuery.trim(), ignoreCase = true) }
                                        if (match != null) {
                                            viewModel.trackExistingOrder(match.id)
                                        } else {
                                            searchError = true
                                        }
                                    },
                                    modifier = Modifier
                                        .background(PizzaCheddar, RoundedCornerShape(8.dp))
                                        .size(54.dp)
                                        .testTag("track_lookup_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Search Order ID",
                                        tint = BaseDark
                                    )
                                }
                            }

                            if (searchError) {
                                Text(
                                    text = "Order ID not found. Try looking up in the History tab.",
                                    color = PizzaTomato,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 4.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

        } else {
            // Live order progress tracking visual suite
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.trackExistingOrder("") }, // Go back to history list
                        modifier = Modifier.background(SurfaceDark, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to History",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Track: ${trackedOrder.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PizzaCheddar
                    )
                }
            }

            // High Fidelity Stepper Visual Progress Tracker
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Bake & Delivery Status",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Progress bars
                        val statuses = listOf("Pending", "Preparing", "Out for Delivery", "Completed")
                        val currentStepIndex = statuses.indexOf(trackedOrder.status)

                        statuses.forEachIndexed { index, step ->
                            val isCompleted = index < currentStepIndex
                            val isActive = index == currentStepIndex
                            val tint = if (isCompleted || isActive) getStatusColor(step) else TextMuted

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Step circles
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isActive) tint.copy(alpha = 0.2f) else tint.copy(alpha = 0.05f),
                                            CircleShape
                                        )
                                        .border(
                                            width = if (isActive) 2.dp else 1.dp,
                                            color = tint,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Done",
                                            tint = tint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = mapStatusIcon(step),
                                            contentDescription = step,
                                            tint = tint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1.0f)) {
                                    Text(
                                        text = when(step) {
                                            "Pending" -> "Order Received & Queueing"
                                            "Preparing" -> "Baker Preparing & Oven Baking"
                                            "Out for Delivery" -> "Dispatched, Out for Delivery"
                                            "Completed" -> "Order Delivered & Enjoyed"
                                            else -> step
                                        },
                                        fontWeight = if (isActive) FontWeight.Black else FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isActive) Color.White else if (isCompleted) TextWarmWhite.copy(alpha = 0.8f) else TextMuted
                                    )
                                    Text(
                                        text = when(step) {
                                            "Pending" -> "Waiting for kitchen to confirm details."
                                            "Preparing" -> "Making pizza, seasoning with fresh toppings."
                                            "Out for Delivery" -> "Hot pizza on bike coming your way."
                                            "Completed" -> "Delicious pizza delivered successfully!"
                                            else -> "Progress step."
                                        },
                                        fontSize = 11.sp,
                                        color = if (isActive) PizzaCheddar else TextMuted
                                    )
                                }
                            }

                            // Stepper connecting pipe
                            if (index < statuses.lastIndex) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Spacer(modifier = Modifier.width(17.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(20.dp)
                                            .background(if (index < currentStepIndex) getStatusColor(statuses[index]) else BorderSlate)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Receipt Details View
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Receipt Summary",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val parsedCartItems = viewModel.parseOrderItems(trackedOrder.itemsJson)
                        parsedCartItems.forEach { cartItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row {
                                        Text(
                                            text = cartItem.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.White
                                        )
                                        if (cartItem.selectedSize != null) {
                                            Text(
                                                text = " (${cartItem.selectedSize})",
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp,
                                                color = PizzaCheddar
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Qty: ${cartItem.quantity} x ₹${cartItem.unitPrice}",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = "₹${cartItem.totalPrice}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = BorderSlate
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Paid Amount",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "₹${trackedOrder.totalAmount}",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = PizzaCheddar
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Customer: ${trackedOrder.customerName} (${trackedOrder.customerPhone})",
                            fontSize = 11.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Branches Information (as request: Iyyapanthangal, Saidapet)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp),
                    colors = CardDefaults.cardColors(containerColor = PizzaTomato.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PizzaTomato.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏪 Nearest Branches",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PizzaTomato
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "• Iyyapanthangal     • Saidapet",
                                fontSize = 12.sp,
                                color = TextWarmWhite.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerScreen(
    viewModel: CafeViewModel
) {
    val allOrders by viewModel.allOrders.collectAsState()
    val context = LocalContext.current

    val pendingOrders = allOrders.filter { it.status == "Pending" }
    val preparingOrders = allOrders.filter { it.status == "Preparing" }
    val outOrders = allOrders.filter { it.status == "Out for Delivery" }
    val completeOrders = allOrders.filter { it.status == "Completed" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "PIZZERIA CRAVE - CHEF'S BOARD",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = PizzaCheddar,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                textAlign = TextAlign.Center
            )
        }

        // Stats blocks
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Total Income card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                BorderSlate,
                                PizzaCheddar.copy(alpha = 0.4f),
                                BorderSlate
                            )
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Sales", fontSize = 11.sp, color = TextMuted)
                        Text(
                            "₹${allOrders.sumOf { it.totalAmount }}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = PizzaCheddar
                        )
                    }
                }

                // Active pipeline counts card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                BorderSlate,
                                PizzaTomato.copy(alpha = 0.4f),
                                BorderSlate
                            )
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Pending Q", fontSize = 11.sp, color = TextMuted)
                        Text(
                            "${pendingOrders.size} Orders",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = PizzaTomato
                        )
                    }
                }
            }
        }

        // Order Pipeline List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Incoming Orders Queue (${allOrders.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )

                if (allOrders.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearAllHistory() },
                        modifier = Modifier.background(SurfaceDark, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Clear database data",
                            tint = PizzaTomato
                        )
                    }
                }
            }
        }

        if (allOrders.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(vertical = 50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.PendingActions,
                        contentDescription = "No Queue",
                        tint = TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Chef Board is currently empty!",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Orders placed by customers will instantly trigger notification audio-visual chime effects here.",
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 12.dp, end = 12.dp)
                    )
                }
            }
        } else {
            items(allOrders) { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                        .testTag("owner_order_card_${order.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (order.status == "Pending" && !order.isOwnerNotified) PizzaTomato.copy(alpha = 0.15f) else SurfaceDark
                    ),
                    border = BorderStroke(
                        width = if (order.status == "Pending") 1.dp else 0.5.dp,
                        color = if (order.status == "Pending") PizzaTomato else BorderSlate
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = order.id,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = PizzaCheddar
                                    )
                                    if (order.status == "Pending" && !order.isOwnerNotified) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = PizzaTomato,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "NEW",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = formatTimestamp(order.timestamp),
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }

                            // Dynamic status pills
                            Surface(
                                color = getStatusColor(order.status).copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, getStatusColor(order.status)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = order.status.uppercase(),
                                    color = getStatusColor(order.status),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Prominent display of Name and Numbers
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BorderSlate.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Customer Name",
                                    tint = PizzaCheddar,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = order.customerName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Icon(
                                    imageVector = Icons.Filled.Phone,
                                    contentDescription = "Contact Info",
                                    tint = TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = order.customerPhone,
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }

                            // Dial helper click action
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${order.customerPhone}")
                                    }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(PizzaCheddar.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Call Client",
                                    tint = PizzaCheddar,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Itemized receipt inside Card
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "ORDERED ITEMS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )

                        val parsedItems = viewModel.parseOrderItems(order.itemsJson)
                        parsedItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.quantity}x ${item.name}${if (item.selectedSize != null) " (${item.selectedSize})" else ""}",
                                    fontSize = 12.sp,
                                    color = TextWarmWhite.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = "₹${item.totalPrice}",
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = BorderSlate
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Grand Total Amount",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Text(
                                text = "₹${order.totalAmount}",
                                fontSize = 15.sp,
                                color = PizzaCheddar,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Operational Pipeline action buttons
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when (order.status) {
                                "Pending" -> {
                                    Button(
                                        onClick = {
                                            viewModel.acknowledgeNotification(order.id)
                                            viewModel.updateOrderStatus(order.id, "Preparing")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PizzaCheddar),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("action_accept_${order.id}")
                                    ) {
                                        Text(
                                            text = "🍳 Start Baking",
                                            fontWeight = FontWeight.Black,
                                            color = BaseDark
                                        )
                                    }
                                }
                                "Preparing" -> {
                                    Button(
                                        onClick = {
                                            viewModel.updateOrderStatus(order.id, "Out for Delivery")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("action_dispatch_${order.id}")
                                    ) {
                                        Text(
                                            text = "🛵 Dispatch Rider",
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }
                                "Out for Delivery" -> {
                                    Button(
                                        onClick = {
                                            viewModel.updateOrderStatus(order.id, "Completed")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("action_complete_${order.id}")
                                    ) {
                                        Text(
                                            text = "🏁 Complete",
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }
                                "Completed" -> {
                                    Surface(
                                        color = AccentGreen.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Delivered",
                                                tint = AccentGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Completed & Cash Recieved",
                                                color = AccentGreen,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SUPPORTING COMPONENTS ====================

@Composable
fun MenuCard(
    item: MenuItem,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                colors = listOf(
                    BorderSlate,
                    PizzaTomato.copy(alpha = 0.3f),
                    BorderSlate
                )
            )
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    
                    // Simple Halal/Veg Dot Indicator
                    val isVeg = item.category in listOf(
                        MenuCategory.VEG_PIZZA, MenuCategory.VEG_STARTER, MenuCategory.VEG_BURGER,
                        MenuCategory.COMBOS, MenuCategory.WAFFLE, MenuCategory.BROWNIE,
                        MenuCategory.SMOOTHIES, MenuCategory.VEG_WRAPS, MenuCategory.MOCKTAILS,
                        MenuCategory.ICE_CREAM
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .border(1.dp, if (isVeg) AccentGreen else PizzaTomato, RoundedCornerShape(2.dp))
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(if (isVeg) AccentGreen else PizzaTomato, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                if (item.description.isNotEmpty()) {
                    Text(
                        text = item.description,
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.displayPrice,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = PizzaCheddar
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                shape = RoundedCornerShape(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("add_button_${item.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Item",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(text = "ADD", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Diameter & Volume Size selection dialog for Multi-sized Pizzas and Ice creams
@Composable
fun SizeSelectionDialog(
    item: MenuItem,
    onDismiss: () -> Unit,
    onConfirm: (selectedSize: String, price: Double) -> Unit
) {
    var selectedOption by remember { mutableStateOf(item.priceOptions.firstOrNull()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Option",
                    fontSize = 14.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                    textAlign = TextAlign.Center
                )

                item.priceOptions.forEach { opt ->
                    val isChecked = selectedOption == opt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isChecked) PizzaTomato.copy(alpha = 0.1f) else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (isChecked) PizzaTomato else BorderSlate,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedOption = opt }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt.sizeName,
                            fontWeight = FontWeight.Bold,
                            color = if (isChecked) PizzaTomato else Color.White
                        )
                        Text(
                            text = "₹${opt.price}",
                            fontWeight = FontWeight.Black,
                            color = PizzaCheddar
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, BorderSlate),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            selectedOption?.let {
                                onConfirm(it.sizeName, it.price)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Add to Cart", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Customer Checkout Cart detail entry panel
@Composable
fun CartDialog(
    viewModel: CafeViewModel,
    onDismiss: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val cart by viewModel.cartState.collectAsState()
    val totalAmount = cart.sumOf { it.totalPrice }

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🛒 Shopping Cart",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = PizzaCheddar
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.background(BorderSlate.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (cart.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Your cart is empty",
                            color = TextMuted,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("See Pizzeria Menu")
                        }
                    }
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        // Cart items list
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(cart) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1.0f)) {
                                        Text(
                                            text = item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                        if (item.selectedSize != null) {
                                            Text(
                                                text = "Size: ${item.selectedSize}",
                                                color = PizzaCheddar,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "₹${item.unitPrice} per unit",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }

                                    // Custom controls to increase/decrease item quantity
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.updateCartQuantity(item.id, item.quantity - 1) },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(BorderSlate, CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Remove,
                                                contentDescription = "Reduce qty",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }

                                        Text(
                                            text = item.quantity.toString(),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 13.sp
                                        )

                                        IconButton(
                                            onClick = { viewModel.updateCartQuantity(item.id, item.quantity + 1) },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(BorderSlate, CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "Add qty",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = BorderSlate
                        )

                        // Customer info checkout forms (Name & Number - "avaga name number also vara mari")
                        Text(
                            text = "Checkout Details (Enaku Name & Number Venum)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PizzaCheddar,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = {
                                customerName = it
                                inputError = ""
                            },
                            label = { Text("Your Name") },
                            leadingIcon = { Icon(imageVector = Icons.Filled.Person, contentDescription = "Name Icon") },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PizzaCheddar,
                                unfocusedBorderColor = BorderSlate,
                                focusedLabelColor = PizzaCheddar,
                                unfocusedLabelColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("name_field")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() }) {
                                    customerPhone = input
                                    inputError = ""
                                }
                            },
                            label = { Text("Your Contact Number") },
                            leadingIcon = { Icon(imageVector = Icons.Filled.Phone, contentDescription = "Phone Icon") },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PizzaCheddar,
                                unfocusedBorderColor = BorderSlate,
                                focusedLabelColor = PizzaCheddar,
                                unfocusedLabelColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("phone_field")
                        )

                        if (inputError.isNotEmpty()) {
                            Text(
                                text = inputError,
                                color = PizzaTomato,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = BorderSlate
                        )

                        // Placed order execution button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Grand Total", fontSize = 12.sp, color = TextMuted)
                                Text(
                                    text = "₹${totalAmount}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PizzaCheddar
                                )
                            }

                            Button(
                                onClick = {
                                    if (customerName.trim().isEmpty()) {
                                        inputError = "Please enter your Name!"
                                    } else if (customerPhone.trim().length < 8) {
                                        inputError = "Please enter a valid Phone number!"
                                    } else {
                                        viewModel.placeOrder(customerName.trim(), customerPhone.trim())
                                        onOrderPlaced()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PizzaTomato),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("submit_order_button")
                            ) {
                                Text(text = "Place Order", fontWeight = FontWeight.Black, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== HELPER MAPPINGS & UTIL METHODS ====================

private fun mapCategoryIcon(category: MenuCategory): ImageVector {
    return when (category) {
        MenuCategory.VEG_PIZZA -> Icons.Filled.LocalPizza
        MenuCategory.NON_VEG_PIZZA -> Icons.Filled.LocalPizza
        MenuCategory.VEG_STARTER -> Icons.Filled.LunchDining
        MenuCategory.NON_VEG_STARTER -> Icons.Filled.Restaurant
        MenuCategory.FRIED_CHICKEN -> Icons.Filled.Restaurant
        MenuCategory.VEG_BURGER -> Icons.Filled.Fastfood
        MenuCategory.NON_VEG_BURGER -> Icons.Filled.Fastfood
        MenuCategory.COMBOS -> Icons.Filled.Cake
        MenuCategory.WAFFLE -> Icons.Filled.Cake
        MenuCategory.BROWNIE -> Icons.Filled.Cookie
        MenuCategory.SMOOTHIES -> Icons.Filled.LocalDrink
        MenuCategory.VEG_WRAPS -> Icons.Filled.Restaurant
        MenuCategory.NON_VEG_WRAPS -> Icons.Filled.Restaurant
        MenuCategory.MOCKTAILS -> Icons.Filled.LocalDrink
        MenuCategory.ICE_CREAM -> Icons.Filled.Icecream
    }
}

private fun mapStatusIcon(status: String): ImageVector {
    return when (status) {
        "Pending" -> Icons.Filled.PendingActions
        "Preparing" -> Icons.Filled.Restaurant
        "Out for Delivery" -> Icons.Filled.DeliveryDining
        "Completed" -> Icons.Filled.CheckCircle
        else -> Icons.Filled.PendingActions
    }
}

private fun getStatusColor(status: String): Color {
    return when (status) {
        "Pending" -> PizzaTomato
        "Preparing" -> PizzaCheddar
        "Out for Delivery" -> Color(0xFF2196F3) // Blue
        "Completed" -> AccentGreen
        else -> TextMuted
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
