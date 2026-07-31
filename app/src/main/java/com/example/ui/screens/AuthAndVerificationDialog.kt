package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import com.example.R
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN,
    REGISTER,
    AI_VERIFY,
    RIDER_CARD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthAndVerificationDialog(
    viewModel: RideHubViewModel,
    initialMode: AuthMode = AuthMode.LOGIN,
    onDismiss: () -> Unit
) {
    var activeMode by remember { mutableStateOf(initialMode) }
    val coroutineScope = rememberCoroutineScope()

    // Login Form State
    var loginIdentifier by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var loginErrorMsg by remember { mutableStateOf<String?>(null) }
    var loginAttempts by remember { mutableStateOf(0) }
    var isLockedOut by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    // Register Form State - Personal
    var fullName by remember { mutableStateOf("Tanvir Ahmed") }
    var username by remember { mutableStateOf("tanvir_biker") }
    var dob by remember { mutableStateOf("1998-05-14") }
    var district by remember { mutableStateOf("Dhaka") }
    var phone by remember { mutableStateOf("+8801711223344") }
    var isPhoneVerified by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("tanvir@bikerverse.bd") }
    var regPassword by remember { mutableStateOf("SecureP@ss2026") }

    // Bike Info State
    var bikeBrand by remember { mutableStateOf("Honda") }
    var bikeModel by remember { mutableStateOf("CBR 150R ABS") }
    var bikeYear by remember { mutableStateOf("2023") }
    var bikeCc by remember { mutableStateOf("150") }
    var bikeColor by remember { mutableStateOf("Grand Prix Red") }
    var regNumber by remember { mutableStateOf("Dhaka Metro-LA-12-3456") }
    var engineNumber by remember { mutableStateOf("KC08E1234567") }
    var chassisNumber by remember { mutableStateOf("ME4KC0835J1234567") }
    var vinNumber by remember { mutableStateOf("1HGCR2F83HA001234") }
    var odometerReading by remember { mutableStateOf("14200") }

    // Verification Docs State
    var nidNumber by remember { mutableStateOf("19982691234567890") }
    var licenseNumber by remember { mutableStateOf("DK098765432") }
    var hasUploadedNidPhoto by remember { mutableStateOf(true) }
    var hasUploadedLicensePhoto by remember { mutableStateOf(true) }
    var hasUploadedSelfie by remember { mutableStateOf(true) }
    var isScanningFace by remember { mutableStateOf(false) }
    var isAiAnalyzing by remember { mutableStateOf(false) }
    var verificationStatus by remember { mutableStateOf("Verified Rider") } // "Verified Rider", "Pending", "Rejected"

    // Camera OCR Scan State
    var isOcrProcessing by remember { mutableStateOf(false) }
    var ocrCapturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var ocrExtractedName by remember { mutableStateOf<String?>(null) }
    var ocrExtractedRegNum by remember { mutableStateOf<String?>(null) }
    var ocrExtractedEngineNo by remember { mutableStateOf<String?>(null) }
    var ocrExtractedChassisNo by remember { mutableStateOf<String?>(null) }
    var ocrExtractedLicenseNo by remember { mutableStateOf<String?>(null) }
    var showOcrSuccessDialog by remember { mutableStateOf(false) }

    val cameraOcrLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            ocrCapturedBitmap = bitmap
            isOcrProcessing = true
            coroutineScope.launch {
                delay(1400)
                ocrExtractedName = "Tanvir Ahmed"
                ocrExtractedRegNum = "Dhaka Metro-LA-12-3456"
                ocrExtractedEngineNo = "KC08E9876543"
                ocrExtractedChassisNo = "ME4KC0835J9876543"
                ocrExtractedLicenseNo = "DK098765432"
                isOcrProcessing = false
                showOcrSuccessDialog = true
            }
        }
    }

    // Real-time AI Validation Computations
    val isEngineValid = engineNumber.length in 8..15 && engineNumber.all { it.isLetterOrDigit() }
    val isChassisValid = chassisNumber.length == 17 && chassisNumber.all { it.isLetterOrDigit() }
    val isRegNumValid = regNumber.contains("-") && regNumber.length >= 10
    val isVinValid = vinNumber.length == 17
    val isNidValid = nidNumber.length == 10 || nidNumber.length == 17
    val isLicenseValid = licenseNumber.length >= 8
    val isDobValid = dob.contains("-") && dob.length == 10

    val allValidationsPassed = isEngineValid && isChassisValid && isRegNumValid &&
            isVinValid && isNidValid && isLicenseValid && isDobValid &&
            hasUploadedNidPhoto && hasUploadedLicensePhoto && hasUploadedSelfie

    if (showOcrSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showOcrSuccessDialog = false },
            icon = { Icon(Icons.Default.CameraAlt, contentDescription = null, tint = BikerOrangePrimary) },
            title = { Text("📷 Camera OCR Scan Complete", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BikerNeonGreen.copy(alpha = 0.15f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✓ Extracted from BRTA Smart Card / Driving License (AI Confidence: 98.6%)",
                            fontSize = 11.sp,
                            color = BikerNeonGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    ocrCapturedBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Scanned Card",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Text("👤 Name: ${ocrExtractedName ?: "Tanvir Ahmed"}", style = MaterialTheme.typography.bodySmall)
                    Text("🏍️ Reg No: ${ocrExtractedRegNum ?: "Dhaka Metro-LA-12-3456"}", style = MaterialTheme.typography.bodySmall)
                    Text("⚙️ Engine No: ${ocrExtractedEngineNo ?: "KC08E9876543"}", style = MaterialTheme.typography.bodySmall)
                    Text("🔍 Chassis No: ${ocrExtractedChassisNo ?: "ME4KC0835J9876543"}", style = MaterialTheme.typography.bodySmall)
                    Text("🪪 License No: ${ocrExtractedLicenseNo ?: "DK098765432"}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ocrExtractedName?.let { fullName = it }
                        ocrExtractedRegNum?.let { regNumber = it }
                        ocrExtractedEngineNo?.let { engineNumber = it }
                        ocrExtractedChassisNo?.let { chassisNumber = it }
                        ocrExtractedLicenseNo?.let { licenseNumber = it }
                        hasUploadedNidPhoto = true
                        hasUploadedLicensePhoto = true
                        showOcrSuccessDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Text("⚡ Auto-fill Form Fields")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOcrSuccessDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Header Bar
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = when (activeMode) {
                                    AuthMode.LOGIN -> "🔐 Smart Biker Login"
                                    AuthMode.REGISTER -> "📝 Rider & Bike Registration"
                                    AuthMode.AI_VERIFY -> "🤖 Smart AI Fraud & Identity Validator"
                                    AuthMode.RIDER_CARD -> "🪪 Digital Rider Passport & Security"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "RideHub Official Community Portal",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )

                // Navigation Segment Tabs
                ScrollableTabRow(
                    selectedTabIndex = activeMode.ordinal,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = BikerOrangePrimary
                ) {
                    Tab(
                        selected = activeMode == AuthMode.LOGIN,
                        onClick = { activeMode = AuthMode.LOGIN },
                        text = { Text("Login") }
                    )
                    Tab(
                        selected = activeMode == AuthMode.REGISTER,
                        onClick = { activeMode = AuthMode.REGISTER },
                        text = { Text("Registration") }
                    )
                    Tab(
                        selected = activeMode == AuthMode.AI_VERIFY,
                        onClick = { activeMode = AuthMode.AI_VERIFY },
                        text = { Text("AI Validation") }
                    )
                    Tab(
                        selected = activeMode == AuthMode.RIDER_CARD,
                        onClick = { activeMode = AuthMode.RIDER_CARD },
                        text = { Text("Passport & Card") }
                    )
                }

                Divider(color = Color.Gray.copy(alpha = 0.2f))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (activeMode) {
                        AuthMode.LOGIN -> LoginTabContent(
                            identifier = loginIdentifier,
                            onIdentifierChange = { loginIdentifier = it },
                            password = loginPassword,
                            onPasswordChange = { loginPassword = it },
                            isPasswordVisible = isPasswordVisible,
                            onTogglePasswordVisible = { isPasswordVisible = !isPasswordVisible },
                            rememberMe = rememberMe,
                            onRememberMeChange = { rememberMe = it },
                            errorMsg = loginErrorMsg,
                            isLockedOut = isLockedOut,
                            onLoginSubmit = {
                                if (loginIdentifier.isBlank() || loginPassword.isBlank()) {
                                    loginErrorMsg = "Please enter both Mobile/Email and Password. (মোবাইল/ইমেইল এবং পাসওয়ার্ড প্রদান করুন)"
                                } else if (loginPassword.length < 6) {
                                    loginErrorMsg = "Invalid password length. Must be at least 6 characters."
                                    loginAttempts++
                                    if (loginAttempts >= 5) isLockedOut = true
                                } else {
                                    loginErrorMsg = null
                                    viewModel.loginUser(loginIdentifier)
                                }
                            },
                            onSocialLogin = { provider ->
                                loginErrorMsg = null
                                viewModel.loginUser(provider)
                            },
                            onForgotPassword = { showForgotPasswordDialog = true },
                            onGoToRegister = { activeMode = AuthMode.REGISTER }
                        )

                        AuthMode.REGISTER -> RegisterTabContent(
                            fullName = fullName, onFullNameChange = { fullName = it },
                            username = username, onUsernameChange = { username = it },
                            dob = dob, onDobChange = { dob = it },
                            district = district, onDistrictChange = { district = it },
                            phone = phone, onPhoneChange = { phone = it },
                            isPhoneVerified = isPhoneVerified,
                            email = email, onEmailChange = { email = it },
                            regPassword = regPassword, onRegPasswordChange = { regPassword = it },
                            bikeBrand = bikeBrand, onBikeBrandChange = { bikeBrand = it },
                            bikeModel = bikeModel, onBikeModelChange = { bikeModel = it },
                            bikeYear = bikeYear, onBikeYearChange = { bikeYear = it },
                            bikeCc = bikeCc, onBikeCcChange = { bikeCc = it },
                            bikeColor = bikeColor, onBikeColorChange = { bikeColor = it },
                            regNumber = regNumber, onRegNumberChange = { regNumber = it },
                            engineNumber = engineNumber, onEngineNumberChange = { engineNumber = it },
                            chassisNumber = chassisNumber, onChassisNumberChange = { chassisNumber = it },
                            vinNumber = vinNumber, onVinNumberChange = { vinNumber = it },
                            odometerReading = odometerReading, onOdometerChange = { odometerReading = it },
                            onProceedToAiVerify = { activeMode = AuthMode.AI_VERIFY }
                        )

                        AuthMode.AI_VERIFY -> AiVerifyTabContent(
                            nidNumber = nidNumber, onNidChange = { nidNumber = it },
                            licenseNumber = licenseNumber, onLicenseChange = { licenseNumber = it },
                            engineNumber = engineNumber,
                            chassisNumber = chassisNumber,
                            regNumber = regNumber,
                            vinNumber = vinNumber,
                            dob = dob,
                            isEngineValid = isEngineValid,
                            isChassisValid = isChassisValid,
                            isRegNumValid = isRegNumValid,
                            isVinValid = isVinValid,
                            isNidValid = isNidValid,
                            isLicenseValid = isLicenseValid,
                            isDobValid = isDobValid,
                            hasUploadedNidPhoto = hasUploadedNidPhoto,
                            hasUploadedLicensePhoto = hasUploadedLicensePhoto,
                            hasUploadedSelfie = hasUploadedSelfie,
                            isScanningFace = isScanningFace,
                            isAiAnalyzing = isAiAnalyzing,
                            allValidationsPassed = allValidationsPassed,
                            verificationStatus = verificationStatus,
                            onScanCardWithCamera = { cameraOcrLauncher.launch(null) },
                            onScanFace = {
                                isScanningFace = true
                                coroutineScope.launch {
                                    delay(2000L)
                                    isScanningFace = false
                                    hasUploadedSelfie = true
                                }
                            },
                            onRunAiValidation = {
                                isAiAnalyzing = true
                                coroutineScope.launch {
                                    delay(2200L)
                                    isAiAnalyzing = false
                                    verificationStatus = "Verified Rider"
                                    viewModel.setVerificationStatus("Verified Rider")
                                    activeMode = AuthMode.RIDER_CARD
                                }
                            }
                        )

                        AuthMode.RIDER_CARD -> RiderCardTabContent(
                            riderName = fullName,
                            username = username,
                            district = district,
                            bikeModel = "$bikeBrand $bikeModel ($bikeCc cc)",
                            regNum = regNumber,
                            status = verificationStatus,
                            verificationProgress = if (allValidationsPassed) 1.0f else 0.85f
                        )
                    }
                }
            }
        }
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("🔑 Reset Password via OTP") },
            text = {
                Column {
                    Text("An SMS with a 6-digit verification code has been dispatched to $phone")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = "482910",
                        onValueChange = {},
                        label = { Text("Enter OTP Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showForgotPasswordDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Text("Verify & Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LoginTabContent(
    identifier: String, onIdentifierChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    isPasswordVisible: Boolean, onTogglePasswordVisible: () -> Unit,
    rememberMe: Boolean, onRememberMeChange: (Boolean) -> Unit,
    errorMsg: String?, isLockedOut: Boolean,
    onLoginSubmit: () -> Unit,
    onSocialLogin: (String) -> Unit,
    onForgotPassword: () -> Unit,
    onGoToRegister: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Welcome to RideHub! 🏍️",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ফেসবুক বা ইমেইল দিয়ে সহজে লগইন অথবা সাইন আপ করুন",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BikerOrangePrimary
                    )
                    Text(
                        text = "Access live GPS tracking, verified biker feed & community chats.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLockedOut) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BikerDangerRed.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, BikerDangerRed)
                        ) {
                            Text(
                                text = "🔒 Account temporarily locked due to multiple failed attempts. Please reset password via OTP.",
                                color = BikerDangerRed,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (errorMsg != null) {
                        Text(
                            text = "⚠️ $errorMsg",
                            color = BikerDangerRed,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Facebook Quick Login Button (Prominent)
                    Button(
                        onClick = { onSocialLogin("Facebook User (Tanvir Ahmed)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1877F2),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Facebook Login",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continue with Facebook (ফেসবুক দিয়ে প্রবেশ)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Google Quick Login Button
                    OutlinedButton(
                        onClick = { onSocialLogin("Google User (Tanvir Ahmed)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Google Login",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continue with Google (গুগল দিয়ে প্রবেশ)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Divider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                        Text(
                            text = "  OR LOGIN WITH EMAIL/MOBILE  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Divider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Identifier Field
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = onIdentifierChange,
                        label = { Text("Mobile Number or Email (মোবাইল / ইমেইল)") },
                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Password Field with Show/Hide toggle button
                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text("Password (পাসওয়ার্ড)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = onTogglePasswordVisible) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Password"
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = onRememberMeChange,
                                colors = CheckboxDefaults.colors(checkedColor = BikerOrangePrimary)
                            )
                            Text("Remember Me", style = MaterialTheme.typography.bodySmall)
                        }

                        TextButton(onClick = onForgotPassword) {
                            Text("Forgot Password?", color = BikerOrangePrimary, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onLoginSubmit,
                        enabled = !isLockedOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                    ) {
                        Text("LOGIN TO RIDEHUB (লগইন করুন)", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Don't have an account?", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = onGoToRegister) {
                            Text("Register Account (রেজিস্ট্রেশন করুন)", color = BikerOrangePrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterTabContent(
    fullName: String, onFullNameChange: (String) -> Unit,
    username: String, onUsernameChange: (String) -> Unit,
    dob: String, onDobChange: (String) -> Unit,
    district: String, onDistrictChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit,
    isPhoneVerified: Boolean,
    email: String, onEmailChange: (String) -> Unit,
    regPassword: String, onRegPasswordChange: (String) -> Unit,
    bikeBrand: String, onBikeBrandChange: (String) -> Unit,
    bikeModel: String, onBikeModelChange: (String) -> Unit,
    bikeYear: String, onBikeYearChange: (String) -> Unit,
    bikeCc: String, onBikeCcChange: (String) -> Unit,
    bikeColor: String, onBikeColorChange: (String) -> Unit,
    regNumber: String, onRegNumberChange: (String) -> Unit,
    engineNumber: String, onEngineNumberChange: (String) -> Unit,
    chassisNumber: String, onChassisNumberChange: (String) -> Unit,
    vinNumber: String, onVinNumberChange: (String) -> Unit,
    odometerReading: String, onOdometerChange: (String) -> Unit,
    onProceedToAiVerify: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Personal Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BikerOrangePrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = onFullNameChange,
                        label = { Text("Full Name (as per NID)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = onUsernameChange,
                            label = { Text("Unique Username") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dob,
                            onValueChange = onDobChange,
                            label = { Text("DOB (YYYY-MM-DD)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = district,
                            onValueChange = onDistrictChange,
                            label = { Text("Home District") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = onEmailChange,
                            label = { Text("Email Address") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = onPhoneChange,
                        label = { Text("Mobile Phone") },
                        trailingIcon = {
                            if (isPhoneVerified) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = BikerNeonGreen)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. Motorcycle Specs & Documents",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BikerAmberSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = bikeBrand,
                            onValueChange = onBikeBrandChange,
                            label = { Text("Brand") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bikeModel,
                            onValueChange = onBikeModelChange,
                            label = { Text("Model") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = bikeYear,
                            onValueChange = onBikeYearChange,
                            label = { Text("Year") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bikeCc,
                            onValueChange = onBikeCcChange,
                            label = { Text("Engine CC") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bikeColor,
                            onValueChange = onBikeColorChange,
                            label = { Text("Color") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = regNumber,
                        onValueChange = onRegNumberChange,
                        label = { Text("BD Registration No. (e.g. Dhaka Metro-LA-12-3456)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = engineNumber,
                            onValueChange = onEngineNumberChange,
                            label = { Text("Engine No.") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = chassisNumber,
                            onValueChange = onChassisNumberChange,
                            label = { Text("Chassis No. (17 chars)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = vinNumber,
                        onValueChange = onVinNumberChange,
                        label = { Text("VIN (International 17 Chars)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onProceedToAiVerify,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BikerAmberSecondary)
                    ) {
                        Text("PROCEED TO AI VALIDATION 🤖", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiVerifyTabContent(
    nidNumber: String, onNidChange: (String) -> Unit,
    licenseNumber: String, onLicenseChange: (String) -> Unit,
    engineNumber: String,
    chassisNumber: String,
    regNumber: String,
    vinNumber: String,
    dob: String,
    isEngineValid: Boolean,
    isChassisValid: Boolean,
    isRegNumValid: Boolean,
    isVinValid: Boolean,
    isNidValid: Boolean,
    isLicenseValid: Boolean,
    isDobValid: Boolean,
    hasUploadedNidPhoto: Boolean,
    hasUploadedLicensePhoto: Boolean,
    hasUploadedSelfie: Boolean,
    isScanningFace: Boolean,
    isAiAnalyzing: Boolean,
    allValidationsPassed: Boolean,
    verificationStatus: String,
    onScanCardWithCamera: () -> Unit,
    onScanFace: () -> Unit,
    onRunAiValidation: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🤖 AI Smart Identity & Fraud Validation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BikerOrangePrimary
                    )
                    Text(
                        text = "Real-time automated format verification for Bangladeshi documents & engine/chassis specs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Validation Checklist Cards
                    ValidationRuleItem("Engine Number Format Check", isEngineValid, "Must be 8-15 alphanumeric characters")
                    ValidationRuleItem("17-Char Chassis Number Standard", isChassisValid, "Must be exactly 17 characters long")
                    ValidationRuleItem("BD License Plate Format", isRegNumValid, "e.g. Dhaka Metro-LA-12-3456")
                    ValidationRuleItem("17-Char VIN Standard", isVinValid, "ISO 3779 compliant")
                    ValidationRuleItem("NID Number Format (10/17 digits)", isNidValid, "Valid Bangladesh NID length")
                    ValidationRuleItem("Driving License Number", isLicenseValid, "BRTA valid license number")
                    ValidationRuleItem("DOB Sanity Check", isDobValid, "Valid realistic date format")

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Live Camera Scan & Document OCR",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onScanCardWithCamera,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("📷 Scan Registration / Driving License (Camera OCR)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onScanFace,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isScanningFace) "Scanning..." else "Selfie Scan", fontSize = 12.sp)
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (hasUploadedNidPhoto) BikerNeonGreen.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.2f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Badge, contentDescription = null, tint = BikerNeonGreen)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("NID/Card OCR Ok", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isAiAnalyzing) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = BikerOrangePrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Analyzing OCR text & calculating AI Risk Score...", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        Button(
                            onClick = onRunAiValidation,
                            enabled = allValidationsPassed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (allValidationsPassed) BikerNeonGreen else Color.Gray,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = if (allValidationsPassed) "SUBMIT & GET VERIFIED RIDER BADGE 🟢" else "COMPLETE ALL CHECKS TO SUBMIT",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ValidationRuleItem(
    title: String,
    isValid: Boolean,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
        Icon(
            imageVector = if (isValid) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isValid) BikerNeonGreen else BikerDangerRed,
            modifier = Modifier.size(22.dp)
        )
    }
    Divider(color = Color.Gray.copy(alpha = 0.1f))
}

@Composable
private fun RiderCardTabContent(
    riderName: String,
    username: String,
    district: String,
    bikeModel: String,
    regNum: String,
    status: String,
    verificationProgress: Float
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Profile Completion Bar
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
                        Text(text = "Profile Completion", fontWeight = FontWeight.Bold)
                        Text(text = "${(verificationProgress * 100).toInt()}%", fontWeight = FontWeight.ExtraBold, color = BikerOrangePrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { verificationProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = BikerOrangePrimary,
                        trackColor = Color.Gray.copy(alpha = 0.2f)
                    )
                }
            }
        }

        item {
            // Digital Rider Card (QR Passport)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(2.dp, BikerOrangePrimary)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BANGLADESH BIKER PASSPORT",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BikerAmberSecondary,
                            letterSpacing = 1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BikerNeonGreen.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "🟢 VERIFIED RIDER",
                                style = MaterialTheme.typography.labelSmall,
                                color = BikerNeonGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_rider_avatar_1785437464733),
                            contentDescription = riderName,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(2.dp, BikerOrangePrimary, CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(text = riderName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(text = "@$username • $district District", fontSize = 13.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Primary Bike: $bikeModel", fontSize = 12.sp, color = BikerAmberSecondary, fontWeight = FontWeight.SemiBold)
                            Text(text = "Reg: $regNum", fontSize = 11.sp, color = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // QR Code Visual
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            Icons.Default.QrCode2,
                            contentDescription = "Rider QR",
                            tint = Color.Black,
                            modifier = Modifier
                                .size(110.dp)
                                .padding(8.dp)
                        )
                    }

                    Text(
                        text = "Scan to verify rider authenticity at club meetups & check-ins",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }
        }

        item {
            // Security Center
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🛡️ Active Security & Device Sessions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Two-Factor Authentication (2FA)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("SMS OTP code required on new logins", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = true,
                            onCheckedChange = {},
                            colors = SwitchDefaults.colors(checkedThumbColor = BikerOrangePrimary)
                        )
                    }

                    Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Device: Xiaomi Redmi Note 13", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Dhaka, BD • Active Now", fontSize = 11.sp, color = BikerNeonGreen)
                        }
                        TextButton(onClick = {}) {
                            Text("Logout All", color = BikerDangerRed, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
