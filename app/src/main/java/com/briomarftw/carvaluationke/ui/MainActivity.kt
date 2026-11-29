package com.briomarftw.carvaluationke.ui

import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.briomarftw.carvaluationke.data.CloudValuationRepository
import com.briomarftw.carvaluationke.engine.CarValuationEngine
import com.briomarftw.carvaluationke.receiver.NetworkChangeReceiver
import com.briomarftw.carvaluationke.receiver.ValuationActionReceiver

class MainActivity : AppCompatActivity() {

    private val networkReceiver = NetworkChangeReceiver()
    private val valuationActionReceiver = ValuationActionReceiver()
    private val selectedTabState = mutableIntStateOf(0)
    private var viewPagerRef: ViewPager2? = null

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = CloudValuationRepository(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var menuExpanded by remember { mutableStateOf(false) }
                val selectedTab by selectedTabState
                val isOnline by CarValuationEngine.isOnlineFlow.collectAsState()
                val latestResult by CarValuationEngine.latestResultFlow.collectAsState()

                val tabTitles = listOf("Valuation", "5-Yr Chart", "Saved / Cloud", "KE Yards & Tax")

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text("CarValuation KE", fontWeight = FontWeight.Bold)
                                }
                            },
                            actions = {

                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More Options")
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                        text = { Text("Share Report (WhatsApp / SMS)") },
                                        onClick = {
                                            menuExpanded = false
                                            val current = latestResult
                                            if (current == null) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Run a valuation first to share its trajectory.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                ValuationActionReceiver.broadcastShareReport(
                                                    this@MainActivity,
                                                    current.toShareableReport()
                                                )
                                            }
                                        }
                                    )

                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Default.Gavel, contentDescription = null) },
                                        text = { Text("KRA 8-Year & Duty Rules") },
                                        onClick = {
                                            menuExpanded = false
                                            showKraRulesDialog()
                                        }
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
                                        text = { Text("Clear Saved SQLite History") },
                                        onClick = {
                                            menuExpanded = false
                                            confirmClearHistory(repository)
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                        text = { Text("About Project") },
                                        onClick = {
                                            menuExpanded = false
                                            showAboutDialog()
                                        }
                                    )
                                }
                            }
                        )
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        AnimatedVisibility(visible = !isOnline) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFB71C1C))
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Offline Mode — Using local engine & SQLite storage",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        ScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            edgePadding = 8.dp
                        ) {
                            tabTitles.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { navigateToTab(index) },
                                    text = { Text(title) }
                                )
                            }
                        }


                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                ViewPager2(ctx).apply {
                                    id = View.generateViewId()
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    adapter = ViewPagerAdapter(this@MainActivity)
                                    offscreenPageLimit = 2
                                    registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                                        override fun onPageSelected(position: Int) {
                                            selectedTabState.intValue = position
                                        }
                                    })
                                    viewPagerRef = this
                                }
                            },
                            update = { pager ->
                                if (pager.currentItem != selectedTab) {
                                    pager.setCurrentItem(selectedTab, true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(networkReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        val customFilter = IntentFilter().apply {
            addAction(ValuationActionReceiver.ACTION_SHARE_TRAJECTORY)
            addAction(ValuationActionReceiver.ACTION_VALUATION_SAVED)
        }
        ContextCompat.registerReceiver(
            this,
            valuationActionReceiver,
            customFilter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(networkReceiver)
        unregisterReceiver(valuationActionReceiver)
    }

    fun navigateToTab(index: Int) {
        selectedTabState.intValue = index
        viewPagerRef?.setCurrentItem(index, true)
    }

    fun navigateToTrajectoryTab() = navigateToTab(1)

    private fun showKraRulesDialog() {
        AlertDialog.Builder(this)
            .setTitle("Kenya KRA Vehicle Import Rules")
            .setMessage(
                "• KEBS 8-Year Rule: Direct imports into Kenya must be under 8 years from first registration.\n" +
                        "• Older vehicles (e.g. 2005–2018) are traded strictly in the local Kenyan secondary market.\n" +
                        "• Taxes Applied on CIF: Import Duty (25%), Excise Duty (20–35%), VAT (16%), IDF (3.5%), and RDL (2.0%)."
            )
            .setPositiveButton("Got It", null)
            .show()
    }

    private fun confirmClearHistory(repository: CloudValuationRepository) {
        AlertDialog.Builder(this)
            .setTitle("Clear Local History?")
            .setMessage("This will delete all saved valuations from the local SQLite database.")
            .setPositiveButton("Clear") { _, _ ->
                repository.clearLocalValuations()
                CarValuationEngine.notifyHistoryChanged()
                Toast.makeText(this, "Local SQLite history cleared.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("About CarValuation KE")
            .setMessage(
                "Used Car Valuation & Depreciation Engine.\n\n" +
                        "Features: Calibrated regression model, Wikipedia Vehicle Image API, Firebase + Offline SQLite sync, ViewPager2 Fragments and Broadcast report sharing."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}