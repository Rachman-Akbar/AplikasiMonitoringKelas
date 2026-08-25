package com.komputerkit.aplikasimonitoringkelas.guru

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.komputerkit.aplikasimonitoringkelas.common.*
import com.komputerkit.aplikasimonitoringkelas.ui.theme.*
import com.komputerkit.aplikasimonitoringkelas.data.repository.AuthRepository
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuruSubstituteTeacherScreen(
    navController: NavController,
    guruViewModel: GuruViewModel,
    onLogout: () -> Unit
) {
    val currentRoute = "guru_substitute"
    val substitutes by guruViewModel.substitutes.collectAsState()
    val isLoading by guruViewModel.isLoading.collectAsState()
    val errorMessage by guruViewModel.errorMessage.collectAsState()
    
    val context = LocalContext.current
    var userName by remember { mutableStateOf("") }
    var userRole by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let { error ->
            if (error.isNotEmpty()) {
                snackbarHostState.showSnackbar(message = error)
                guruViewModel.clearError()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!isInitialized) {
            try {
                val authRepo = AuthRepository(context)
                userName = authRepo.getUserName()
                userRole = authRepo.getUserRole()
                val guruId = authRepo.getUserId()
                if (guruId != -1) {
                    guruViewModel.loadSubstitutes(guruId = guruId)
                }
                isInitialized = true
            } catch (e: Exception) {
                android.util.Log.e("GuruSubstituteScreen", "Error initializing", e)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                AppHeader(
                    title = "Dashboard Guru",
                    userName = userName.ifEmpty { userRole },
                    userRole = userRole,
                    navController = navController,
                    onLogout = onLogout,
                    showHomeButton = true,
                    onHomeClick = { navController.navigate("guru_home") }
                )
                StandardPageTitle(
                    title = "Guru Pengganti",
                    icon = Icons.Default.SwapHoriz
                )
            }
        },
        floatingActionButton = {
            ModernFAB(
                onClick = { navController.navigate("guru_schedule") },
                icon = Icons.Default.Add,
                text = "Ajukan Pengganti"
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ModernColors.BackgroundWhite)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                StandardSectionHeader(title = "Daftar Pengajuan Guru Pengganti")
                Spacer(modifier = Modifier.height(8.dp))

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ModernColors.PrimaryBlue)
                    }
                } else if (substitutes.isEmpty()) {
                    ModernEmptyState(
                        icon = Icons.Default.SwapHoriz,
                        title = "Belum Ada Pengajuan",
                        message = "Anda belum memiliki riwayat pengajuan guru pengganti.",
                        onResetFilters = null
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(substitutes) { substitute ->
                            SubstituteTeacherCardItem(
                                substitute = substitute
                            )
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
            }
            
            GuruFooter(
                navController = navController,
                currentRoute = currentRoute
            )
        }
    }
}

@Composable
fun SubstituteTeacherCardItem(
    substitute: SubstituteTeacher
) {
    StandardDataCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDate(substitute.tanggal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ModernColors.TextPrimary
                )
                StandardStatusBadge(status = substitute.statusPenggantian)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ModernColors.BorderGray)
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Kelas
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Class, null, modifier = Modifier.size(16.dp), tint = ModernColors.InfoBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = substitute.kelas, style = MaterialTheme.typography.bodyMedium, color = ModernColors.TextSecondary)
                }

                // Mata Pelajaran
                substitute.mataPelajaran?.let { mapel ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Book, null, modifier = Modifier.size(16.dp), tint = ModernColors.InfoBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = mapel, style = MaterialTheme.typography.bodyMedium, color = ModernColors.TextSecondary)
                    }
                }

                // Info Guru Asli
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(16.dp), tint = ModernColors.InfoBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Guru Asli", style = MaterialTheme.typography.labelSmall, color = ModernColors.TextSecondary)
                        Text(substitute.namaGuruAsli, style = MaterialTheme.typography.bodyMedium, color = ModernColors.TextPrimary)
                    }
                }

                // Info Guru Pengganti
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SwapHoriz, null, modifier = Modifier.size(16.dp), tint = ModernColors.InfoBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Guru Pengganti", style = MaterialTheme.typography.labelSmall, color = ModernColors.TextSecondary)
                        Text(substitute.namaGuruPengganti, style = MaterialTheme.typography.bodyMedium, color = ModernColors.TextPrimary)
                    }
                }

                // Keterangan
                if (substitute.keterangan.isNotBlank()) {
                    HorizontalDivider(color = ModernColors.LightBlue.copy(alpha = 0.3f))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Keterangan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ModernColors.TextSecondary)
                        Surface(shape = MaterialTheme.shapes.small, color = ModernColors.LightGray.copy(alpha = 0.3f), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Info, null, modifier = Modifier.size(16.dp), tint = ModernColors.TextSecondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(substitute.keterangan, style = MaterialTheme.typography.bodySmall, color = ModernColors.TextPrimary)
                            }
                        }
                    }
                }

                // Catatan Approval
                if (!substitute.catatanApproval.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(shape = MaterialTheme.shapes.small, color = ModernColors.LightBlue.copy(alpha = 0.3f), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.AutoMirrored.Filled.Comment, null, modifier = Modifier.size(16.dp), tint = ModernColors.InfoBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Catatan Approve", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ModernColors.InfoBlue)
                                Text(substitute.catatanApproval ?: "", style = MaterialTheme.typography.bodySmall, color = ModernColors.TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
