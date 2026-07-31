package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel
import com.example.ui.viewmodel.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: RideHubViewModel,
    onOpenSos: () -> Unit,
    onOpenAuth: (AuthMode) -> Unit = {}
) {
    val profile by viewModel.profile.collectAsState()
    val emergencyContacts by viewModel.emergencyContacts.collectAsState()

    val p = profile ?: return

    val themeMode by viewModel.themeMode.collectAsState()
    val verificationStatus by viewModel.verificationStatus.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showPasswordChangeSuccessDialog by remember { mutableStateOf(false) }

    // Edit Profile Form State
    var editName by remember(p) { mutableStateOf(p.name) }
    var editBio by remember(p) { mutableStateOf(p.bio) }
    var editAddress by remember(p) { mutableStateOf(p.city) }
    var editEmergencyContact by remember(p) { mutableStateOf("+8801711998877") }
    var editBikeModel by remember { mutableStateOf("Bajaj Pulsar N250 Dual ABS") }
    var editEngineNo by remember { mutableStateOf("KC08E1234567") }
    var editChassisNo by remember { mutableStateOf("ME4KC0835J1234567") }

    // Change Password Form State
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isCurrentPasswordVisible by remember { mutableStateOf(false) }
    var isNewPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var passwordErrorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rider Profile & Passport", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.toggleThemeMode() }) {
                        Icon(
                            if (themeMode == ThemeMode.DARK) Icons.Default.WbSunny else Icons.Default.NightsStay,
                            contentDescription = "Toggle Theme",
                            tint = if (themeMode == ThemeMode.DARK) BikerAmberSecondary else BikerOrangePrimary
                        )
                    }
                    IconButton(onClick = { onOpenAuth(AuthMode.RIDER_CARD) }) {
                        Icon(Icons.Default.Badge, contentDescription = "Card", tint = BikerOrangePrimary)
                    }
                    IconButton(onClick = onOpenSos) {
                        Icon(Icons.Default.EmergencyShare, contentDescription = "SOS", tint = BikerDangerRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card Header
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            Image(
                                painter = painterResource(id = R.drawable.img_rider_avatar_1785437464733),
                                contentDescription = p.name,
                                modifier = Modifier
                                    .size(96.dp)
                                    .border(3.dp, BikerOrangePrimary, CircleShape)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                shape = CircleShape,
                                color = BikerOrangePrimary,
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = p.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatBox(title = "Total Km", value = "${p.totalKmRidden} km")
                            StatBox(title = "Tours", value = "${p.totalToursCompleted}")
                            StatBox(title = "Experience", value = "${p.ridingExperienceYears} Yrs")
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showEditProfileDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Profile • এডিট", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onOpenAuth(AuthMode.AI_VERIFY) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BikerAmberSecondary, contentColor = Color.Black)
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI Verification", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // District Ride Passport Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Map, contentDescription = "Passport", tint = BikerAmberSecondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "District Ride Passport",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "${p.districtsVisitedCount} / 64 Districts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikerOrangePrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { p.districtsVisitedCount / 64f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = BikerAmberSecondary,
                            trackColor = DarkSurfaceVariant
                        )
                    }
                }
            }

            // Verification Badges & Level Status
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Rider Credentials & Rewards",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        CredentialRow(title = "Driving License Verification", status = p.licenseVerificationStatus)
                        Spacer(modifier = Modifier.height(8.dp))
                        CredentialRow(title = "National ID (NID) Verification", status = p.nidVerificationStatus)
                        Spacer(modifier = Modifier.height(8.dp))
                        CredentialRow(title = "Rider Level", status = "Level ${p.level} (${p.xpPoints} XP)")
                        Spacer(modifier = Modifier.height(8.dp))
                        CredentialRow(title = "Coins Vault", status = "${p.coins} BikerCoins")
                    }
                }
            }

            // Emergency Contacts Section
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Emergency Contacts (SOS)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = onOpenSos) {
                                Icon(Icons.Default.Phone, contentDescription = "Call SOS", tint = BikerDangerRed)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        emergencyContacts.forEach { contact ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = contact.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "${contact.relation} • ${contact.phone}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                Icon(Icons.Default.Call, contentDescription = "Call", tint = BikerNeonGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // Night Riding & App Theme Settings Section
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BikerOrangePrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (themeMode == ThemeMode.DARK) Icons.Default.NightsStay else Icons.Default.WbSunny,
                                    contentDescription = "Theme",
                                    tint = if (themeMode == ThemeMode.DARK) BikerAmberSecondary else BikerOrangePrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Night Riding Theme • থিম সেটিংস",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Toggle light & dark mode for safer night cruising",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Theme Selector Options
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = (themeMode == ThemeMode.DARK),
                                onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                                label = { Text("🌙 Night Ride", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                leadingIcon = {
                                    if (themeMode == ThemeMode.DARK) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BikerOrangePrimary,
                                    selectedLabelColor = Color.White
                                )
                            )

                            FilterChip(
                                selected = (themeMode == ThemeMode.LIGHT),
                                onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                                label = { Text("☀️ Day Light", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                leadingIcon = {
                                    if (themeMode == ThemeMode.LIGHT) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BikerOrangePrimary,
                                    selectedLabelColor = Color.White
                                )
                            )

                            FilterChip(
                                selected = (themeMode == ThemeMode.SYSTEM),
                                onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                                label = { Text("📱 Auto", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                leadingIcon = {
                                    if (themeMode == ThemeMode.SYSTEM) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BikerOrangePrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Security & Logout Section
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🔐 Account & Security Control",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showChangePasswordDialog = true },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Password, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Change Password", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { onOpenAuth(AuthMode.AI_VERIFY) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI Verification", fontSize = 12.sp)
                                }
                            }

                            Button(
                                onClick = { viewModel.logoutUser() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = BikerDangerRed),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Logout Account • লগআউট", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text("✏️ Edit Rider & Bike Profile", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Personal Details", style = MaterialTheme.typography.labelMedium, color = BikerOrangePrimary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name • পুরো নাম") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Bio • বায়ো") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editAddress,
                        onValueChange = { editAddress = it },
                        label = { Text("Current Address / District • ঠিকানা") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEmergencyContact,
                        onValueChange = { editEmergencyContact = it },
                        label = { Text("Emergency Contact (SOS) • জরুরি যোগাযোগ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Bike Information", style = MaterialTheme.typography.labelMedium, color = BikerOrangePrimary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editBikeModel,
                        onValueChange = { editBikeModel = it },
                        label = { Text("Primary Bike Model • বাইকের মডেল") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEngineNo,
                        onValueChange = { editEngineNo = it },
                        label = { Text("Engine Number • ইঞ্জিন নম্বর") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editChassisNo,
                        onValueChange = { editChassisNo = it },
                        label = { Text("Chassis Number • চেসিস নম্বর") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateRiderProfile(
                            newName = editName,
                            newBio = editBio,
                            newAddress = editAddress,
                            newEmergencyContact = editEmergencyContact,
                            newBikeModel = editBikeModel,
                            newEngineNo = editEngineNo,
                            newChassisNo = editChassisNo
                        )
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Text("Save Changes • সেভ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Change Password Dialog
    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showChangePasswordDialog = false
                passwordErrorMsg = null
            },
            title = {
                Text("🔒 Change Account Password", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (passwordErrorMsg != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BikerDangerRed.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, BikerDangerRed)
                        ) {
                            Text(
                                text = passwordErrorMsg!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = BikerDangerRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = { Text("Current Password • বর্তমান পাসওয়ার্ড") },
                        visualTransformation = if (isCurrentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { isCurrentPasswordVisible = !isCurrentPasswordVisible }) {
                                Icon(
                                    if (isCurrentPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password • নতুন পাসওয়ার্ড") },
                        visualTransformation = if (isNewPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { isNewPasswordVisible = !isNewPasswordVisible }) {
                                Icon(
                                    if (isNewPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm New Password • নিশ্চিতকরণ পাসওয়ার্ড") },
                        visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                Icon(
                                    if (isConfirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Visibility"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
                            passwordErrorMsg = "Please fill all password fields. (সব ঘর পূরণ করুন)"
                        } else if (newPassword.length < 6) {
                            passwordErrorMsg = "New password must be at least 6 characters. (কমপক্ষে ৬ অক্ষর)"
                        } else if (newPassword != confirmPassword) {
                            passwordErrorMsg = "New password and confirm password do not match. (পাসওয়ার্ড মিলছে না)"
                        } else {
                            passwordErrorMsg = null
                            viewModel.changePassword(currentPassword, newPassword)
                            showChangePasswordDialog = false
                            showPasswordChangeSuccessDialog = true
                            currentPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Text("Update Password • পাসওয়ার্ড পরিবর্তন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showChangePasswordDialog = false
                        passwordErrorMsg = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Password Change Success Confirmation Dialog
    if (showPasswordChangeSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordChangeSuccessDialog = false },
            title = { Text("✅ Password Updated Successfully!") },
            text = {
                Text("Your account password has been updated securely. A confirmation notification & SMS has been sent to your registered device. (পাসওয়ার্ড পরিবর্তন সফল হয়েছে)")
            },
            confirmButton = {
                Button(
                    onClick = { showPasswordChangeSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerNeonGreen, contentColor = Color.Black)
                ) {
                    Text("OK • ঠিক আছে", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun StatBox(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = BikerOrangePrimary
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}

@Composable
fun CredentialRow(title: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = BikerNeonGreen.copy(alpha = 0.15f)
        ) {
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = BikerNeonGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
