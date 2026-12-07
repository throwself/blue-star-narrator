package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PlaceEntity
import com.example.ui.AddPlaceDialog
import com.example.ui.BlackBookDialog
import com.example.ui.BlueBookDialog
import com.example.ui.IndustryCalendarBar
import com.example.ui.MapCanvasView
import com.example.ui.MonthlyCalendarDialog
import com.example.ui.PlaceDetailsDialog
import com.example.ui.PlacesListScreen
import com.example.ui.RedBookDialog
import com.example.ui.WhiteBookDialog
import com.example.ui.YellowBookDialog
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MapViewModel

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MapViewModel = viewModel()
                val places by viewModel.places.collectAsStateWithLifecycle()
                val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
                var selectedTab by remember { mutableIntStateOf(0) } // 0: Map, 1: List
                var showAddDialog by remember { mutableStateOf(false) }
                var showRedBook by remember { mutableStateOf(false) }
                var showBlueBook by remember { mutableStateOf(false) }
                var showBlackBook by remember { mutableStateOf(false) }
                var showYellowBook by remember { mutableStateOf(false) }
                var showWhiteBook by remember { mutableStateOf(false) }
                var selectedPlaceForDetails by remember { mutableStateOf<PlaceEntity?>(null) }
                var showMonthlyCalendar by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = if (selectedTab == 0) "Chicago Industry Map" else "Industry Directory",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Map, contentDescription = "Map View") },
                                label = { Text("Treasure Map") },
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                modifier = Modifier.testTag("nav_map_tab")
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.List, contentDescription = "Places List") },
                                label = { Text("Directory") },
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.testTag("nav_list_tab")
                            )
                        }
                    }
                ) { innerPadding ->
                    val contentModifier = Modifier.padding(innerPadding)
                    if (selectedTab == 0) {
                        Column(modifier = contentModifier.fillMaxSize()) {
                            // 1. Weekly Calendar Bar at top (non-overlapping)
                            IndustryCalendarBar(
                                selectedDay = selectedDay,
                                onSelectDay = { day -> viewModel.setSelectedDay(day) },
                                onMonthViewClick = { showMonthlyCalendar = true }
                            )

                            // 2. Map Canvas taking remaining space in Column (non-overlapping)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                MapCanvasView(
                                    places = places,
                                    selectedDay = selectedDay,
                                    onPlaceClick = { place -> selectedPlaceForDetails = place },
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Book action buttons toolbar aligned at bottom end of map view
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // 1. Red Book
                                        FloatingActionButton(
                                            onClick = { showRedBook = true },
                                            containerColor = Color(0xFF8b1e1e),
                                            contentColor = Color.White,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.MenuBook, contentDescription = "Red Book")
                                        }
                                        // 2. Black Book
                                        FloatingActionButton(
                                            onClick = { showBlackBook = true },
                                            containerColor = Color.Black,
                                            contentColor = Color.White,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.MenuBook, contentDescription = "Black Book")
                                        }
                                        // 3. Blue Book
                                        FloatingActionButton(
                                            onClick = { showBlueBook = true },
                                            containerColor = Color(0xFF1e3a8a),
                                            contentColor = Color.White,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.MenuBook, contentDescription = "Blue Book")
                                        }
                                        // 4. Yellow Book
                                        FloatingActionButton(
                                            onClick = { showYellowBook = true },
                                            containerColor = Color(0xFFb8860b),
                                            contentColor = Color.White,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.MenuBook, contentDescription = "Yellow Book")
                                        }
                                        // 5. White Book
                                        FloatingActionButton(
                                            onClick = { showWhiteBook = true },
                                            containerColor = Color.White,
                                            contentColor = Color.DarkGray,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.MenuBook, contentDescription = "White Book")
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        PlacesListScreen(
                            places = places,
                            onDeletePlace = { id -> viewModel.deletePlace(id) },
                            onResetPlaces = { viewModel.resetPlaces() },
                            onSelectPlace = { place -> selectedPlaceForDetails = place },
                            modifier = contentModifier
                        )
                    }

                    if (showAddDialog) {
                        AddPlaceDialog(
                            onDismiss = { showAddDialog = false },
                            onAddPlace = { name, ns, ew, acronym, industryHours ->
                                viewModel.addPlace(name, ns, ew, acronym, industryHours)
                            }
                        )
                    }

                    if (showRedBook) {
                        RedBookDialog(
                            places = places,
                            onDismiss = { showRedBook = false },
                            onSelectPlace = { place -> selectedPlaceForDetails = place }
                        )
                    }

                    if (showBlueBook) {
                        BlueBookDialog(
                            onDismiss = { showBlueBook = false }
                        )
                    }

                    if (showBlackBook) {
                        BlackBookDialog(
                            onDismiss = { showBlackBook = false }
                        )
                    }

                    if (showYellowBook) {
                        YellowBookDialog(
                            onDismiss = { showYellowBook = false }
                        )
                    }

                    if (showWhiteBook) {
                        WhiteBookDialog(
                            onDismiss = { showWhiteBook = false }
                        )
                    }

                    val placeDetails = selectedPlaceForDetails
                    if (placeDetails != null) {
                        PlaceDetailsDialog(
                            place = placeDetails,
                            onDismiss = { selectedPlaceForDetails = null }
                        )
                    }

                    if (showMonthlyCalendar) {
                        MonthlyCalendarDialog(
                            places = places,
                            onDismiss = { showMonthlyCalendar = false }
                        )
                    }
                }
            }
        }
    }
}
