package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.remixstudio.R
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.CmsViewModel
import com.example.remixstudio.data.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun XStudioCmsManagerView(
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    currentUser: com.example.remixstudio.data.model.UserProfile? = null,
    cmsViewModel: CmsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateToAuth: (() -> Unit)? = null,
    onCreateProject: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AdminGuard(
        currentUser = currentUser,
        isPersian = isPersian,
        onUnauthorizedRedirect = { onNavigateToAuth?.invoke() ?: onCreateProject?.invoke() },
        modifier = modifier
    ) {
        val haptic = LocalHapticFeedback.current

        // Live Data Binding State Flows from CmsViewModel
        val heroTitleFa by cmsViewModel.heroTitleFa.collectAsState()
        val heroTitleEn by cmsViewModel.heroTitleEn.collectAsState()
        val heroSubFa by cmsViewModel.heroSubFa.collectAsState()
        val heroSubEn by cmsViewModel.heroSubEn.collectAsState()
        val heroCtaFa by cmsViewModel.heroCtaFa.collectAsState()
        val heroCtaEn by cmsViewModel.heroCtaEn.collectAsState()
        val lastSaveTime by cmsViewModel.lastSaveTime.collectAsState()
        val isAutosaving by cmsViewModel.isAutosaving.collectAsState()

        val modulesList by cmsViewModel.modulesList.collectAsState()
        val selectedModuleIds by cmsViewModel.selectedModuleIds.collectAsState()
        val clientLogos by cmsViewModel.clientLogos.collectAsState()
        val teamMembersList by cmsViewModel.teamMembersList.collectAsState()
        val faqItems by cmsViewModel.faqItems.collectAsState()
        val auditLogs by cmsViewModel.auditLogs.collectAsState()
        val fcmAlerts by cmsViewModel.fcmAlerts.collectAsState()
        val moduleSnapshots by cmsViewModel.moduleSnapshots.collectAsState()

        val seoTitleFa by cmsViewModel.seoTitleFa.collectAsState()
        val seoTitleEn by cmsViewModel.seoTitleEn.collectAsState()
        val seoDescFa by cmsViewModel.seoDescFa.collectAsState()
        val seoDescEn by cmsViewModel.seoDescEn.collectAsState()
        val seoKeywords by cmsViewModel.seoKeywords.collectAsState()
        val ogImageUrl by cmsViewModel.ogImageUrl.collectAsState()

        val isMaintenanceMode by cmsViewModel.isMaintenanceMode.collectAsState()
        val maintenanceMsgFa by cmsViewModel.maintenanceMsgFa.collectAsState()
        val maintenanceMsgEn by cmsViewModel.maintenanceMsgEn.collectAsState()
        val whitelistedIps by cmsViewModel.whitelistedIps.collectAsState()

        // Global CMS Header Search Query
        var searchQuery by remember { mutableStateOf("") }

        // Quick-Action Speed Dial FAB State
        var isFabExpanded by remember { mutableStateOf(false) }
        var showSendNotificationDialog by remember { mutableStateOf(false) }
        var notifTitle by remember { mutableStateOf("") }
        var notifBody by remember { mutableStateOf("") }
        var notifSeverity by remember { mutableStateOf("WARNING") }

        // Active Tab in CMS Manager (0: Hero/Covers, 1: Modules, 2: Clients/Bulk, 3: FAQ/Bulk, 4: Audit Logs, 5: KPI FCM Alerts)
        var activeCmsTab by remember { mutableIntStateOf(0) }
        var showLivePreviewDialog by remember { mutableStateOf(false) }

        fun addAuditEntry(actionType: String, collection: String, details: String) {
            cmsViewModel.addAuditEntry(actionType, collection, details)
        }

        // KPI Alerts & FCM System State
        var healthScoreThreshold by remember { mutableIntStateOf(80) }
        var budgetOverrunThreshold by remember { mutableIntStateOf(85) }

        // Cover Art & Hero Banner State
        var selectedCoverDrawable by remember { mutableIntStateOf(R.drawable.img_xstudio_hero_banner_1785580554352) }
        var coverPrompt by remember { mutableStateOf("3D dark obsidian X Studio structure, copper glowing contours, turquoise neon highlight, 8k render") }
        var showAiCoverDialog by remember { mutableStateOf(false) }

        // Module Interactive Editor Dialog State
        var showModuleEditorDialog by remember { mutableStateOf(false) }
        var activeEditingModule by remember { mutableStateOf<CmsHomepageModule?>(null) }

        // Version History Dialog State
        var showVersionHistoryDialog by remember { mutableStateOf(false) }
        var selectedModuleForHistory by remember { mutableStateOf<CmsHomepageModule?>(null) }

        // Real-Time Firestore Team Member Presence Indicators
        val modulePresenceMap = remember {
            mapOf(
                "mod_xos" to "🟢 Peyman (Editing)",
                "mod_erp" to "🟢 Sara (Viewing)",
                "mod_hero" to "🟢 Peyman (Editing)",
                "mod_clients" to "🟢 Amir (Uploading)",
                "mod_faq" to "🟢 Sara (Viewing)"
            )
        }

        var showAddTeamDialog by remember { mutableStateOf(false) }
        var editingTeamMember by remember { mutableStateOf<CmsTeamMember?>(null) }

        // State for Packages & Services
        var packagesList by remember {
            mutableStateOf(
                listOf(
                    CmsPackage("pkg_1", "پکیج استارتاپی X Launch", "X Launch Startup", "۲۵ میلیون تومان / ماه", "$500 / mo", "تولید محتوای متنی، هویت بصری پایه، ۳ پست شبکه اجتماعی هفته، پشتیبانی فارسی", false),
                    CmsPackage("pkg_2", "پکیج حرفه‌ای X Growth OS", "X Growth OS Pro", "۶۵ میلیون تومان / ماه", "$1,400 / mo", "معماری کامل برند، انیمیشن ۳ بعدی، کمپین هوشمند Gemini، پشتیبانی ۲۴/۷، سیستم ERP", true),
                    CmsPackage("pkg_3", "سازمانی X Enterprise Guild", "X Enterprise Guild", "سفارشی / اختصاصی", "Custom Enterprise", "تیم اختصاصی ۸ هاب، وب‌سایت و اپلیکیشن نیتیو، خط تولید ویدیو و AI Agent اختلاطی", false)
                )
            )
        }
        var showAddPackageDialog by remember { mutableStateOf(false) }

        // State for Case Studies
        var caseStudiesList by remember {
            mutableStateOf(
                listOf(
                    CmsCaseStudy("cs_1", "کمپین سینمایی دیجی‌کالا ایکس", "Digikala X Cinematic", "Digikala Group", "+340% نرخ تعامل و برندینگ", true),
                    CmsCaseStudy("cs_2", "بازطراحی هویت بصری A24 Studio", "A24 Studio Rebranding", "A24 Studio", "افزایش ۴۰٪ ایجنت‌های تبلیغاتی", true),
                    CmsCaseStudy("cs_3", "سیستم عامل محتوای اسنپ", "Snapp Content OS", "Snapp Ecosystem", "تولید ۱۰۰,۰۰۰ پیام هوشمند", true)
                )
            )
        }

        var selectedClientIds by remember { mutableStateOf(setOf<String>()) }

        // Client Dialog Edit/Add State
        var showAddClientDialog by remember { mutableStateOf(false) }
        var showEditClientDialog by remember { mutableStateOf(false) }
        var editingClientLogo by remember { mutableStateOf<CmsClientLogo?>(null) }
        var newClientNameFa by remember { mutableStateOf("") }
        var newClientNameEn by remember { mutableStateOf("") }
        var newClientIndustry by remember { mutableStateOf("") }
        var newClientWebsite by remember { mutableStateOf("") }

        var selectedFaqIds by remember { mutableStateOf(setOf<String>()) }

        // New FAQ Dialog State
        var showAddFaqDialog by remember { mutableStateOf(false) }
        var newFaqQFa by remember { mutableStateOf("") }
        var newFaqQEn by remember { mutableStateOf("") }
        var newFaqAFa by remember { mutableStateOf("") }
        var newFaqAEn by remember { mutableStateOf("") }

        // Sandbox Modal Target State
        var sandboxModuleTarget by remember { mutableStateOf<CmsHomepageModule?>(null) }

        // Realtime Collaborative Presence, Interactive Tutorial, & Bulk Export States
        val collaborators by cmsViewModel.activeCollaborators.collectAsState()
        val isTutorialActive by cmsViewModel.isTutorialActive.collectAsState()
        val currentTutorialStepIndex by cmsViewModel.currentTutorialStepIndex.collectAsState()
        val tutorialSteps = cmsViewModel.tutorialSteps
        var showBulkExportModal by remember { mutableStateOf(false) }
        var generatedBulkExportJson by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // GROUPED TOP NAVIGATION APP BAR
        XStudioGroupedTopAppBar(
            currentUser = currentUser,
            isPersian = isPersian,
            isCmsActive = true,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onOpenCmsPortal = { activeCmsTab = 1 },
            onOpenHomeDashboard = { onCreateProject?.invoke() },
            onOpenProfile = { onNavigateToAuth?.invoke() },
            onSignOut = { onNavigateToAuth?.invoke() }
        )

        // REALTIME COLLABORATION WORKSPACE INDICATOR BAR
        CmsRealtimeCollaboratorsHeader(
            collaborators = collaborators,
            isPersian = isPersian,
            onSimulatePresenceJoin = { modId, modFa ->
                cmsViewModel.updateUserPresence(
                    userId = currentUser?.uid ?: "current_user",
                    userName = currentUser?.displayName ?: if (isPersian) "کاربر جاری ایکس استودیو" else "Current X Studio Editor",
                    moduleId = modId,
                    moduleNameEn = "Smart AI Automation",
                    moduleNameFa = modFa
                )
                snackbarState.showSnackbar(
                    messageEn = "Firestore Realtime: Broadcasted your active editing presence!",
                    messageFa = "فایرستور: حضور فعال شما در ویرایش ماژول به تمامی اعضای تیم اعلام شد!",
                    isSuccess = true
                )
            }
        )

        // KEYBOARD SHORTCUTS & INTERACTIVE GUIDE QUICK BAR
        CmsKeyboardShortcutsBar(
            isPersian = isPersian,
            onSaveShortcut = { cmsViewModel.performShortcutSave(snackbarState) },
            onUndoShortcut = { cmsViewModel.performShortcutUndo(snackbarState) },
            onSearchShortcut = {
                activeCmsTab = 0
                snackbarState.showSnackbar(
                    messageEn = "⚡ Global Search triggered (Ctrl+F)!",
                    messageFa = "⚡ میانبر جستجوی سراسری (Ctrl+F) فعال گردید!",
                    isSuccess = true
                )
            },
            onStartTutorial = { cmsViewModel.startTutorial() }
        )

        // INTERACTIVE OVERLAY TUTORIAL (IF ACTIVE)
        if (isTutorialActive && currentTutorialStepIndex < tutorialSteps.size) {
            val currentStep = tutorialSteps[currentTutorialStepIndex]
            CmsInteractiveTutorialOverlay(
                step = currentStep,
                currentStepIndex = currentTutorialStepIndex,
                totalSteps = tutorialSteps.size,
                isPersian = isPersian,
                onNext = { cmsViewModel.nextTutorialStep() },
                onPrevious = { cmsViewModel.previousTutorialStep() },
                onDismiss = { cmsViewModel.dismissTutorial() },
                onJumpToSchemaTab = {
                    activeCmsTab = currentStep.targetTab
                    cmsViewModel.nextTutorialStep()
                }
            )
        }

        // Header Banner & Live Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Surface(
                            color = TurquoiseContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "مدیریت محتوا و CMS وب‌سایت X Studio" else "X Studio Web Content Management (CMS)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color(0xFF00E676),
                                    shape = CircleShape,
                                    modifier = Modifier.size(8.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "سیستم انتشار زنده • پنل ادمین" else "Live Publishing Engine • Admin Mode",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.width(10.dp))

                                // Real-time Autosave Debounce Indicator Pill
                                Surface(
                                    color = if (isAutosaving) CopperContainer else TurquoiseContainer,
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        if (isAutosaving) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(10.dp),
                                                color = CopperSecondary,
                                                strokeWidth = 1.5.dp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isPersian) "ذخیره در Firestore..." else "Autosaving...",
                                                color = CopperSecondary,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.CloudDone,
                                                contentDescription = null,
                                                tint = TurquoisePrimary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (lastSaveTime.isBlank()) (if (isPersian) "همگام با Firestore" else "Firestore Synced")
                                                       else (if (isPersian) "ذخیره خودکار ($lastSaveTime)" else "Autosaved ($lastSaveTime)"),
                                                color = TurquoisePrimary,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Live Preview Staging View Button
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showLivePreviewDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                            border = BorderStroke(1.dp, TurquoisePrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.Visibility,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "پیش‌نمایش زنده" else "Live Preview",
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }

                        // Publish All Changes Button
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                addAuditEntry("PUBLISH", "AllCollections", "Published full CMS snapshot to Firestore & Production CDN")
                                snackbarState.showSnackbar(
                                    messageEn = "All CMS content changes published & logged to Firestore Audit!",
                                    messageFa = "تمامی تغییرات محتوایی منتشر و در لاگ Firestore ثبت گردید!",
                                    isSuccess = true
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.Publish,
                                contentDescription = null,
                                tint = MidnightBlack,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "انتشار" else "Publish All",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // CENTRAL DASHBOARD LAUNCHER SHORTCUTS HUB
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "🚀 مرکز فرماندهی و میانبر ابزارهای CMS" else "🚀 Central Admin Launcher & Shortcut Hub",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = if (isPersian) "پرش سریع به بخش‌ها" else "Quick Shortcuts",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val launcherButtons = listOf(
                    Triple(0, if (isPersian) "🖼️ کاور و هیرو" else "Hero Covers", Icons.Default.ViewCarousel),
                    Triple(1, if (isPersian) "⚡ چیدمان ماژول‌ها" else "Modules Order", Icons.Default.Widgets),
                    Triple(11, if (isPersian) "📐 اسکیما و اتوماسیون" else "Data Models & Workflows", Icons.Default.AccountTree),
                    Triple(12, if (isPersian) "🧩 گالری قالب‌ها" else "Template Gallery", Icons.Default.Extension),
                    Triple(13, if (isPersian) "🔐 مدیریت دسترسی‌ها" else "Team Role Manager", Icons.Default.AdminPanelSettings),
                    Triple(14, if (isPersian) "📋 لاگ فعالیت محتوا" else "Activity Log", Icons.Default.ReceiptLong),
                    Triple(2, if (isPersian) "👥 تیم X Network" else "Team Editor", Icons.Default.Group),
                    Triple(3, if (isPersian) "🏢 لوگوی مشتریان" else "Client Logos", Icons.Default.Verified),
                    Triple(4, if (isPersian) "❓ FAQ بانک سوالات" else "FAQ Engine", Icons.Default.Quiz),
                    Triple(5, if (isPersian) "🏷️ تعرفه‌ها و پکیج" else "Packages", Icons.Default.Sell),
                    Triple(8, if (isPersian) "🌐 تنظیمات سئو" else "SEO & Meta", Icons.Default.Language),
                    Triple(9, if (isPersian) "⛔ حالت نگهداری" else "Maintenance Gate", Icons.Default.Lock),
                    Triple(10, if (isPersian) "💾 پشتیبان و تم" else "Backup & Theme", Icons.Default.Palette),
                    Triple(6, if (isPersian) "🛡️ لاگ‌های Firestore" else "Audit Logs", Icons.Default.History),
                    Triple(-1, if (isPersian) "👁️ پیش‌نمایش سایت" else "Live Preview", Icons.Default.Visibility)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(1.dp)
                ) {
                    items(launcherButtons.size) { i ->
                        val item = launcherButtons[i]
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (item.first == -1) {
                                    showLivePreviewDialog = true
                                } else {
                                    activeCmsTab = item.first
                                }
                            },
                            color = MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (item.first == -1) CopperSecondary else BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = item.third,
                                    contentDescription = null,
                                    tint = if (item.first == -1) CopperSecondary else TurquoisePrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.second,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Global Admin Dashboard Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = if (isPersian) "🔍 جستجوی سریع در مشتریان، سوالات متداول، ماژول‌ها و لاگ‌ها..." else "🔍 Search clients, FAQs, modules, and audit logs...",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search CMS", tint = TurquoisePrimary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TurquoisePrimary,
                unfocusedBorderColor = BorderDark,
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        // CMS Navigation Tabs (Scrollable for mobile)
        ScrollableTabRow(
            selectedTabIndex = activeCmsTab,
            containerColor = MidnightBlack,
            contentColor = TurquoisePrimary,
            edgePadding = 4.dp,
            divider = {},
            indicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(BorderStroke(1.dp, BorderDark), RoundedCornerShape(14.dp))
        ) {
            val cmsTabs = listOf(
                Triple(0, if (isPersian) "🖼️ هیرو و کاورها" else "🖼️ Hero & Covers", Icons.Default.ViewCarousel),
                Triple(1, if (isPersian) "⚡ ماژول‌ها و ابزار" else "⚡ Modules & Engine", Icons.Default.Widgets),
                Triple(11, if (isPersian) "📐 اسکیما و اتوماسیون" else "📐 Data Models & Automations", Icons.Default.AccountTree),
                Triple(12, if (isPersian) "🧩 گالری قالب‌ها" else "🧩 Template Gallery", Icons.Default.Extension),
                Triple(13, if (isPersian) "🔐 مدیریت دسترسی‌ها" else "🔐 Team Role Manager", Icons.Default.AdminPanelSettings),
                Triple(14, if (isPersian) "📋 لاگ فعالیت محتوا" else "📋 Activity Log", Icons.Default.ReceiptLong),
                Triple(2, if (isPersian) "👥 تیم X Network" else "👥 Team Network", Icons.Default.Group),
                Triple(3, if (isPersian) "🏢 مشتریان و برندها" else "🏢 Client Logos", Icons.Default.Verified),
                Triple(4, if (isPersian) "❓ سوالات متداول" else "❓ FAQ Engine", Icons.Default.Quiz),
                Triple(5, if (isPersian) "🏷️ پکیج‌ها و تعرفه‌ها" else "🏷️ Packages", Icons.Default.Sell),
                Triple(8, if (isPersian) "🌐 سئو و متاتگ‌ها" else "🌐 SEO & OpenGraph", Icons.Default.Language),
                Triple(9, if (isPersian) "⛔ حالت نگهداری" else "⛔ Maintenance Gate", Icons.Default.Lock),
                Triple(10, if (isPersian) "💾 پشتیبان و تم" else "💾 Theme & Backup", Icons.Default.Palette),
                Triple(6, if (isPersian) "🛡️ لاگ تغییرات" else "🛡️ Audit Logs", Icons.Default.History),
                Triple(7, if (isPersian) "🚨 هشدار KPI و FCM" else "🚨 KPI Alerts", Icons.Default.NotificationsActive)
            )

            cmsTabs.forEach { (index, title, icon) ->
                val selected = activeCmsTab == index
                Tab(
                    selected = selected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeCmsTab = index
                    },
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) SurfaceDark else Color.Transparent)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) TurquoisePrimary else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = title,
                            color = if (selected) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // CMS Tab Contents
        when (activeCmsTab) {
            0 -> {
                // TAB 0: HERO BANNERS & COVER EDITOR
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isPersian) "📝 ویرایش متون و کاور هیرو اصلی" else "📝 Main Hero Cover & Headlines",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Surface(
                                color = TurquoiseContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isPersian) "پیش‌نمایش فعال" else "Live Preview",
                                    color = TurquoisePrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Live Cover Banner Image Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = selectedCoverDrawable),
                                    contentDescription = "Active Hero Cover Banner",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.55f))
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                ) {
                                    Surface(
                                        color = TurquoisePrimary,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "X STUDIO HERO ART",
                                            color = MidnightBlack,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isPersian) heroTitleFa else heroTitleEn,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isPersian) heroSubFa else heroSubEn,
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Headline FA Input
                        OutlinedTextField(
                            value = heroTitleFa,
                            onValueChange = {
                                cmsViewModel.updateHero(heroTitleFa = it)
                                addAuditEntry("UPDATE", "HeroCovers", "Updated Hero Title (FA): '$it'")
                            },
                            label = { Text(if (isPersian) "عنوان اصلی هیرو (فارسی)" else "Hero Title (Persian)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedLabelColor = TurquoisePrimary,
                                unfocusedLabelColor = TextMuted,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Headline EN Input
                        OutlinedTextField(
                            value = heroTitleEn,
                            onValueChange = {
                                cmsViewModel.updateHero(heroTitleEn = it)
                                addAuditEntry("UPDATE", "HeroCovers", "Updated Hero Title (EN): '$it'")
                            },
                            label = { Text(if (isPersian) "عنوان اصلی هیرو (انگلیسی)" else "Hero Title (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedLabelColor = TurquoisePrimary,
                                unfocusedLabelColor = TextMuted,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Subtitle FA Input
                        OutlinedTextField(
                            value = heroSubFa,
                            onValueChange = { cmsViewModel.updateHero(heroSubFa = it) },
                            label = { Text(if (isPersian) "زیرتیتر توضیحات هیرو (فارسی)" else "Hero Subtitle (Persian)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedLabelColor = TurquoisePrimary,
                                unfocusedLabelColor = TextMuted,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Button Text Input
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = heroCtaFa,
                                onValueChange = { cmsViewModel.updateHero(heroCtaFa = it) },
                                label = { Text(if (isPersian) "متن دکمه (فارسی)" else "CTA Button (FA)") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CopperSecondary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedLabelColor = CopperSecondary,
                                    unfocusedLabelColor = TextMuted,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = TextPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = heroCtaEn,
                                onValueChange = { cmsViewModel.updateHero(heroCtaEn = it) },
                                label = { Text(if (isPersian) "متن دکمه (انگلیسی)" else "CTA Button (EN)") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CopperSecondary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedLabelColor = CopperSecondary,
                                    unfocusedLabelColor = TextMuted,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = TextPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // AI Image Banner Generator Suggestion & Launcher
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = CopperSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isPersian) "تولید و ویرایش کاور با AI" else "AI Cover Art Generator",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = if (isPersian) "انتخاب استایل، پرامپت Gemini و جایگزینی کاور هیرو" else "Select style, Gemini prompts & apply live banner art",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        showAiCoverDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Brush, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) "تولید و ویرایش" else "Generate",
                                        color = MidnightBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // TAB 1: MODULES TOGGLE & INTERACTIVE TOOL EDITORS (MOBILE OPTIMIZED)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "⚙️ ماژول‌ها و ابزارهای مدیریت درونی CMS" else "⚙️ CMS Modules & Interactive Tool Editors",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPersian) "انتخاب چندتایی، کنترل حضور آنلاین تیم، تاریخچه نسخه‌ها و تغییرات سریع" else "Multi-select, real-time presence, version history & responsive module control",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // BULK OPERATIONS TOOLBAR
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MidnightBlack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selectedModuleIds.isNotEmpty()) TurquoisePrimary else BorderDark)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = selectedModuleIds.isNotEmpty() && selectedModuleIds.size == modulesList.size,
                                            onCheckedChange = { isChecked ->
                                                cmsViewModel.selectAllModules(isChecked)
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary, checkmarkColor = MidnightBlack, uncheckedColor = TextMuted)
                                        )
                                        Text(
                                            text = if (isPersian) "انتخاب همه (${selectedModuleIds.size}/${modulesList.size})" else "Select All (${selectedModuleIds.size}/${modulesList.size})",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (selectedModuleIds.isNotEmpty()) {
                                        Surface(color = TurquoiseContainer, shape = RoundedCornerShape(20.dp)) {
                                            Text(
                                                text = if (isPersian) "${selectedModuleIds.size} ماژول انتخاب شده" else "${selectedModuleIds.size} Selected",
                                                color = TurquoisePrimary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                if (selectedModuleIds.isNotEmpty()) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        contentPadding = PaddingValues(1.dp)
                                    ) {
                                        item {
                                            Button(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    val count = selectedModuleIds.size
                                                    cmsViewModel.bulkEnableModules()
                                                    snackbarState.showSnackbar(
                                                        messageEn = "$count modules enabled!",
                                                        messageFa = "$count ماژول با موفقیت فعال شدند!",
                                                        isSuccess = true
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = TurquoiseContainer),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isPersian) "فعالسازی دسته‌جمعی" else "Bulk Enable", color = TurquoisePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        item {
                                            Button(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    val count = selectedModuleIds.size
                                                    cmsViewModel.bulkDisableModules()
                                                    snackbarState.showSnackbar(
                                                        messageEn = "$count modules disabled!",
                                                        messageFa = "$count ماژول غیرفعال شدند!",
                                                        isSuccess = false
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                                                border = BorderStroke(1.dp, TextMuted),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.Cancel, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isPersian) "غیرفعالسازی دسته‌جمعی" else "Bulk Disable", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        item {
                                            Button(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    addAuditEntry("BULK_PUBLISH", "Modules", "Published ${selectedModuleIds.size} selected modules snapshot to Firestore")
                                                    snackbarState.showSnackbar(
                                                        messageEn = "${selectedModuleIds.size} modules published to Firestore!",
                                                        messageFa = "${selectedModuleIds.size} ماژول انتخاب شده به Firestore منتشر شدند!",
                                                        isSuccess = true
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.Publish, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isPersian) "انتشار دسته‌جمعی" else "Bulk Publish", color = MidnightBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        item {
                                            Button(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    val count = selectedModuleIds.size
                                                    cmsViewModel.bulkDeleteModules()
                                                    snackbarState.showSnackbar(
                                                        messageEn = "$count modules deleted!",
                                                        messageFa = "$count ماژول با موفقیت حذف شدند!",
                                                        isSuccess = true
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isPersian) "حذف دسته‌جمعی" else "Bulk Delete", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // RESPONSIVE LAZY VERTICAL GRID FOR CMS MODULES
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 280.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 1200.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(modulesList) { index, module ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MidnightBlack,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selectedModuleIds.contains(module.id)) TurquoisePrimary
                                        else if (module.isEnabled) TurquoisePrimary.copy(alpha = 0.3f)
                                        else BorderDark
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // ROW 1: Multi-select Checkbox + Sequence Badge + Icon + Title + Presence Badge + Switch
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Checkbox(
                                                    checked = selectedModuleIds.contains(module.id),
                                                    onCheckedChange = { cmsViewModel.toggleSelectModuleId(module.id) },
                                                    colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary, checkmarkColor = MidnightBlack, uncheckedColor = TextMuted),
                                                    modifier = Modifier.size(28.dp)
                                                )

                                                Spacer(modifier = Modifier.width(4.dp))

                                                Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                                    Text("#${index + 1}", color = TurquoisePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                                                }

                                                Spacer(modifier = Modifier.width(6.dp))

                                                Icon(module.icon, contentDescription = null, tint = if (module.isEnabled) TurquoisePrimary else TextMuted, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (isPersian) module.titleFa else module.titleEn,
                                                        color = if (module.isEnabled) Color.White else TextMuted,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )

                                                    // Firestore Real-Time Team Presence Indicator
                                                    modulePresenceMap[module.id]?.let { presence ->
                                                        Text(text = presence, color = TurquoisePrimary, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                                                    } ?: Text(text = "ID: ${module.id}", color = TextMuted, fontSize = 9.sp)
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(4.dp))

                                            Switch(
                                                checked = module.isEnabled,
                                                onCheckedChange = { isChecked ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    cmsViewModel.toggleModule(module.id, isChecked)
                                                    val statusMsgFa = if (isChecked) "فعال شد" else "غیرفعال شد"
                                                    snackbarState.showSnackbar(
                                                        messageEn = "Module '${module.titleEn}' status updated!",
                                                        messageFa = "ماژول '${module.titleFa}' با موفقیت $statusMsgFa!",
                                                        isSuccess = isChecked
                                                    )
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = MidnightBlack,
                                                    checkedTrackColor = TurquoisePrimary,
                                                    uncheckedThumbColor = TextMuted,
                                                    uncheckedTrackColor = SurfaceDark
                                                ),
                                                modifier = Modifier.scale(0.85f)
                                            )
                                        }

                                        HorizontalDivider(color = BorderDark.copy(alpha = 0.5f), thickness = 0.8.dp)

                                        // ROW 2: Mobile Action Bar (Reorder, Version History, Edit Tool)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Reorder Up / Down Arrows
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    enabled = index > 0,
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        cmsViewModel.reorderModule(index, true)
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = if (index > 0) TurquoisePrimary else TextMuted.copy(alpha = 0.3f), modifier = Modifier.size(15.dp))
                                                }

                                                IconButton(
                                                    enabled = index < modulesList.size - 1,
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        cmsViewModel.reorderModule(index, false)
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = if (index < modulesList.size - 1) CopperSecondary else TextMuted.copy(alpha = 0.3f), modifier = Modifier.size(15.dp))
                                                }
                                            }

                                            // Tool & Version Buttons
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                // Version History Button
                                                Button(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        selectedModuleForHistory = module
                                                        showVersionHistoryDialog = true
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                                                    border = BorderStroke(1.dp, CopperSecondary),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Icon(Icons.Default.History, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (isPersian) "تاریخچه" else "History", color = CopperSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }

                                                // Edit Tool Button
                                                Button(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        activeEditingModule = module
                                                        showModuleEditorDialog = true
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoiseContainer),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Icon(Icons.Default.Build, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (isPersian) "ویرایش ابزار" else "Edit Tool", color = TurquoisePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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

            2 -> {
                // TAB 2: X NETWORK TEAM PROFILES
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "👥 مدیریت پروفایل اعضای تیم (X Network)" else "👥 X Network Team Profiles Management",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPersian) "مدیریت اعضای ارشد، هاب تخصصی، سمت و رزومه جهت نمایش در شبکه متخصصان" else "Manage core network specialists, hub assignments, roles and bios.",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = { showAddTeamDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "عضو جدید" else "Add Member",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        teamMembersList.forEachIndexed { index, member ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MidnightBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = TurquoiseContainer,
                                            shape = CircleShape,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = TurquoisePrimary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = if (isPersian) member.nameFa else member.nameEn,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = CopperContainer,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = member.hub,
                                                        color = CopperSecondary,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (isPersian) member.roleFa else member.roleEn,
                                                color = TurquoisePrimary,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = member.bioFa,
                                                color = TextMuted,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            cmsViewModel.deleteTeamMember(member.id)
                                            snackbarState.showSnackbar(
                                                messageEn = "Team member removed from network!",
                                                messageFa = "عضو تیم از شبکه متخصصین حذف گردید!",
                                                isSuccess = true
                                            )
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color(0xFFEF5350),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // TAB 3: CLIENT LOGOS & BULK MANAGEMENT
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = if (isPersian) "🏢 مدیریت مشتریان و برندها (امکان مدیریت گروهی)" else "🏢 Client Logos & Bulk Management",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPersian) "انتخاب چندتایی برای حذف گروهی یا تغییر وضعیت" else "Multi-select items for bulk delete or batch updates",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = { showAddClientDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "افزودن برند" else "Add Client",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        // BULK ACTION BAR FOR CLIENTS
                        if (selectedClientIds.isNotEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = CopperContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CopperSecondary)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isPersian) "${selectedClientIds.size} برند انتخاب شده" else "${selectedClientIds.size} clients selected",
                                        color = CopperSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = {
                                                val count = selectedClientIds.size
                                                cmsViewModel.bulkDeleteClients(selectedClientIds)
                                                selectedClientIds = emptySet()
                                                snackbarState.showSnackbar(
                                                    messageEn = "$count selected clients batch deleted!",
                                                    messageFa = "$count برند انتخاب شده با موفقیت به صورت گروهی حذف شدند!",
                                                    isSuccess = true
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF5350), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isPersian) "حذف گروهی" else "Batch Delete",
                                                color = Color(0xFFEF5350),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }

                                        TextButton(onClick = { selectedClientIds = emptySet() }) {
                                            Text(if (isPersian) "لغو انتخاب" else "Deselect", color = TextMuted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        clientLogos.forEachIndexed { index, client ->
                            val isSelected = client.id in selectedClientIds
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedClientIds = if (isSelected) {
                                            selectedClientIds - client.id
                                        } else {
                                            selectedClientIds + client.id
                                        }
                                    },
                                color = if (isSelected) SurfaceDark.copy(alpha = 0.9f) else MidnightBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isSelected) CopperSecondary else BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedClientIds = if (checked == true) {
                                                    selectedClientIds + client.id
                                                } else {
                                                    selectedClientIds - client.id
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = CopperSecondary,
                                                checkmarkColor = MidnightBlack
                                            )
                                        )

                                        Surface(
                                            color = CopperContainer,
                                            shape = CircleShape,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Business,
                                                    contentDescription = null,
                                                    tint = CopperSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (isPersian) client.nameFa else client.nameEn,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = client.industry,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            cmsViewModel.deleteClientLogo(client.id)
                                            snackbarState.showSnackbar(
                                                messageEn = "Client '${client.nameEn}' removed!",
                                                messageFa = "برند '${client.nameFa}' حذف شد!",
                                                isSuccess = true
                                            )
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color(0xFFEF5350),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                // TAB 4: FAQ ENGINE & BULK MANAGEMENT
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = if (isPersian) "❓ مدیریت پرسش‌های متداول (امکان ویرایش گروهی)" else "❓ FAQ Accordion & Bulk Actions",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPersian) "انتخاب گروهی سوالات برای انتشار/حذف دسته‌جمعی" else "Batch multi-select for bulk delete or batch publish",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = { showAddFaqDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "افزودن سوال" else "Add FAQ",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        // BULK ACTION BAR FOR FAQ
                        if (selectedFaqIds.isNotEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = TurquoiseContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, TurquoisePrimary)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isPersian) "${selectedFaqIds.size} سوال انتخاب شده" else "${selectedFaqIds.size} FAQs selected",
                                        color = TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = {
                                                val count = selectedFaqIds.size
                                                cmsViewModel.bulkDeleteFaqs(selectedFaqIds)
                                                selectedFaqIds = emptySet()
                                                snackbarState.showSnackbar(
                                                    messageEn = "$count selected FAQ items batch deleted!",
                                                    messageFa = "$count سوال انتخاب شده با موفقیت به صورت گروهی حذف شدند!",
                                                    isSuccess = true
                                                )
                                            }
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF5350), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isPersian) "حذف گروهی" else "Batch Delete",
                                                color = Color(0xFFEF5350),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }

                                        TextButton(onClick = { selectedFaqIds = emptySet() }) {
                                            Text(if (isPersian) "لغو" else "Deselect", color = TextMuted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        faqItems.forEachIndexed { index, faq ->
                            val isSelected = faq.id in selectedFaqIds
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedFaqIds = if (isSelected) selectedFaqIds - faq.id else selectedFaqIds + faq.id
                                    },
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) SurfaceDark else MidnightBlack),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isSelected) TurquoisePrimary else TurquoisePrimary.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    selectedFaqIds = if (checked == true) selectedFaqIds + faq.id else selectedFaqIds - faq.id
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = TurquoisePrimary,
                                                    checkmarkColor = MidnightBlack
                                                )
                                            )

                                            Icon(
                                                Icons.Default.HelpOutline,
                                                contentDescription = null,
                                                tint = TurquoisePrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isPersian) faq.questionFa else faq.questionEn,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                cmsViewModel.deleteFaqItem(faq.id)
                                                snackbarState.showSnackbar(
                                                    messageEn = "FAQ item deleted!",
                                                    messageFa = "سوال متداول با موفقیت حذف گردید!",
                                                    isSuccess = true
                                                )
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = null,
                                                tint = Color(0xFFEF5350),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = if (isPersian) faq.answerFa else faq.answerEn,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            5 -> {
                // TAB 5: PACKAGES & PRICING CMS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "🏷️ مدیریت پکیج‌ها و تعرفه‌های X Nexus" else "🏷️ X Nexus Service Packages & Pricing",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPersian) "تعریف پکیج‌های توسعه، قیمت‌گذاری و ویژگی‌ها جهت سفارش آنلاین" else "Manage pricing tiers, featured badges & service options for client ordering.",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = { showAddPackageDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "پکیج جدید" else "Add Package",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        packagesList.forEachIndexed { index, pkg ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MidnightBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (pkg.isPopular) CopperSecondary else BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (isPersian) pkg.nameFa else pkg.nameEn,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            if (pkg.isPopular) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = CopperSecondary,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = if (isPersian) "محبوب‌ترین" else "Popular",
                                                        color = MidnightBlack,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isPersian) "قیمت پایه: ${pkg.priceFa}" else "Base Price: ${pkg.priceEn}",
                                            color = CopperSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = pkg.featuresFa,
                                            color = TextMuted,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            packagesList = packagesList.toMutableList().also { it.removeAt(index) }
                                            addAuditEntry("DELETE", "Packages", "Deleted pricing package '${pkg.nameEn}'")
                                            snackbarState.showSnackbar(
                                                messageEn = "Service package deleted!",
                                                messageFa = "پکیج خدمات با موفقیت حذف شد!",
                                                isSuccess = true
                                            )
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = Color(0xFFEF5350),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            6 -> {
                // TAB 6: FIRESTORE AUDIT LOGS VIEW
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isPersian) "🛡️ لاگ سیستماتیک تغییرات ادمین (Firestore Audit Logs)" else "🛡️ Admin Actions Firestore Audit Logs",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPersian) "ثبت شفاف و غیرقابل تغییر تمامی فعالیت‌های مدیریتی" else "Transparent audit trail recorded in Firestore",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            IconButton(
                                onClick = {
                                    addAuditEntry("READ", "AuditLogs", "Refreshed live Firestore audit log stream")
                                    snackbarState.showSnackbar(
                                        messageEn = "Audit logs synchronized with Firestore cloud!",
                                        messageFa = "لاگ‌های سیستم با دیتابیس همگام‌سازی شدند!",
                                        isSuccess = true
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = TurquoisePrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        auditLogs.forEach { log ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MidnightBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val actionColor = when (log.actionType) {
                                        "CREATE" -> Color(0xFF00E676)
                                        "UPDATE" -> TurquoisePrimary
                                        "DELETE", "BULK_DELETE" -> Color(0xFFEF5350)
                                        "PUBLISH" -> CopperSecondary
                                        "ALERT_TRIGGER" -> Color(0xFFFFB74D)
                                        else -> TextMuted
                                    }

                                    Surface(
                                        color = actionColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = log.actionType,
                                            color = actionColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = log.adminName,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = log.timestamp,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "[${log.targetCollection}] ${log.details}",
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            7 -> {
                // TAB 7: KPI THRESHOLD ALERTS & FIREBASE CLOUD MESSAGING (FCM)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isPersian) "🚨 سیستم ارسال خودکار هشدارهای KPI و FCM" else "🚨 Automated KPI Threshold Alerts & FCM Engine",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isPersian) "تنظیم حد آستانه برای شاخص‌های عملکردی و ارسال آنی نوتیفیکیشن به مدیران ارشد" else "Configure safety bounds to send automated push alerts when project KPIs degrade.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )

                        // Threshold Sliders / Adjusters
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isPersian) "حد آستانه هشدار شاخص سلامت (Health Score)" else "Health Score Alert Limit",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "< $healthScoreThreshold / 100",
                                        color = Color(0xFFEF5350),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                Slider(
                                    value = healthScoreThreshold.toFloat(),
                                    onValueChange = {
                                        healthScoreThreshold = it.toInt()
                                        addAuditEntry("UPDATE", "KPITolerances", "Adjusted Health Score Alert Limit to < $healthScoreThreshold")
                                    },
                                    valueRange = 60f..95f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFFEF5350),
                                        activeTrackColor = Color(0xFFEF5350)
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isPersian) "حد آستانه هشدار تجاوز از بودجه (Budget Overrun)" else "Budget Overrun Alert Limit",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "> $budgetOverrunThreshold %",
                                        color = Color(0xFFFFB74D),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                Slider(
                                    value = budgetOverrunThreshold.toFloat(),
                                    onValueChange = {
                                        budgetOverrunThreshold = it.toInt()
                                        addAuditEntry("UPDATE", "KPITolerances", "Adjusted Budget Overrun Limit to > $budgetOverrunThreshold%")
                                    },
                                    valueRange = 70f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFFFFB74D),
                                        activeTrackColor = Color(0xFFFFB74D)
                                    )
                                )
                            }
                        }

                        Text(
                            text = if (isPersian) "🔔 آخرین هشدارهای صادرشده (Firebase Cloud Messaging)" else "🔔 Recent Dispatched Alerts (FCM Channel)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        fcmAlerts.forEach { alert ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MidnightBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (alert.severity == "CRITICAL") Color(0xFFEF5350) else Color(0xFFFFB74D),
                                        modifier = Modifier.size(22.dp)
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = alert.metricName,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = alert.timestamp,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "Current: ${alert.currentValue} | Threshold: ${alert.thresholdValue} [FCM Sent]",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            8 -> {
                // TAB 8: SEO & OPEN GRAPH META MANAGER
                var editSeoTitleFa by remember(seoTitleFa) { mutableStateOf(seoTitleFa) }
                var editSeoTitleEn by remember(seoTitleEn) { mutableStateOf(seoTitleEn) }
                var editSeoDescFa by remember(seoDescFa) { mutableStateOf(seoDescFa) }
                var editSeoDescEn by remember(seoDescEn) { mutableStateOf(seoDescEn) }
                var editSeoKeywords by remember(seoKeywords) { mutableStateOf(seoKeywords) }
                var editOgImage by remember(ogImageUrl) { mutableStateOf(ogImageUrl) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "🌐 مدیریت سئو (SEO) و متاتگ‌های شبکه اجتماعی" else "🌐 Search Engine & Social OpenGraph Meta Engine",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPersian) "تنظیم عنوان و توضیحات مرورگر، کلمات کلیدی و تصویر پیش‌نمایش اشتراک‌گذاری" else "Configure search engine snippets, social media share cards and canonical URLs.",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = {
                                    cmsViewModel.updateSeoSettings(
                                        titleFa = editSeoTitleFa,
                                        titleEn = editSeoTitleEn,
                                        descFa = editSeoDescFa,
                                        descEn = editSeoDescEn,
                                        keywords = editSeoKeywords,
                                        ogImage = editOgImage
                                    )
                                    snackbarState.showSnackbar(
                                        messageEn = "SEO & OpenGraph settings updated successfully!",
                                        messageFa = "تنظیمات سئو و متاتگ‌ها با موفقیت ذخیره شد!",
                                        isSuccess = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "ذخیره سئو" else "Save SEO",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Google Search Result Card Preview
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isPersian) "🔍 پیش‌نمایش کارت نتایج گوگل (Google Preview)" else "🔍 Google Search Snippet Preview",
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = "https://xstudio.ai", color = Color(0xFF20C997), fontSize = 11.sp)
                                Text(
                                    text = if (isPersian) editSeoTitleFa else editSeoTitleEn,
                                    color = Color(0xFF8AB4F8),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPersian) editSeoDescFa else editSeoDescEn,
                                    color = Color(0xFFBDC1C6),
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Form Inputs
                        OutlinedTextField(
                            value = editSeoTitleFa,
                            onValueChange = { editSeoTitleFa = it },
                            label = { Text(if (isPersian) "عنوان صفحه (فارسی)" else "Page Title (Persian)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editSeoTitleEn,
                            onValueChange = { editSeoTitleEn = it },
                            label = { Text(if (isPersian) "عنوان صفحه (انگلیسی)" else "Page Title (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editSeoDescFa,
                            onValueChange = { editSeoDescFa = it },
                            label = { Text(if (isPersian) "توضیحات متاتگ (فارسی)" else "Meta Description (Persian)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editSeoDescEn,
                            onValueChange = { editSeoDescEn = it },
                            label = { Text(if (isPersian) "توضیحات متاتگ (انگلیسی)" else "Meta Description (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editSeoKeywords,
                            onValueChange = { editSeoKeywords = it },
                            label = { Text(if (isPersian) "کلمات کلیدی (با ویرگول جدا کنید)" else "SEO Keywords (Comma Separated)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editOgImage,
                            onValueChange = { editOgImage = it },
                            label = { Text(if (isPersian) "آدرس تصویر OpenGraph (Banner URL)" else "OpenGraph Image URL") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            9 -> {
                // TAB 9: MAINTENANCE & EMERGENCY SECURITY GATE
                var editMsgFa by remember(maintenanceMsgFa) { mutableStateOf(maintenanceMsgFa) }
                var editMsgEn by remember(maintenanceMsgEn) { mutableStateOf(maintenanceMsgEn) }
                var editIps by remember(whitelistedIps) { mutableStateOf(whitelistedIps) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "⛔ دروازه امنیت و حالت نگهداری (Maintenance Gate)" else "⛔ Security & Maintenance Gate Control",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPersian) "فعال‌سازی بنر نگهداری اضطراری و محدودسازی دسترسی کاربران عادی" else "Toggle emergency maintenance banner & IP whitelist restrictions.",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            // Live Status Badge
                            Surface(
                                color = if (isMaintenanceMode) Color(0xFFEF5350).copy(alpha = 0.2f) else TurquoiseContainer,
                                border = BorderStroke(1.dp, if (isMaintenanceMode) Color(0xFFEF5350) else TurquoisePrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (isMaintenanceMode) Color(0xFFEF5350) else TurquoisePrimary,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isMaintenanceMode) (if (isPersian) "حالت نگهداری فعال" else "MAINTENANCE ACTIVE")
                                               else (if (isPersian) "سیستم عملیاتی آنلاین" else "SYSTEM OPERATIONAL"),
                                        color = if (isMaintenanceMode) Color(0xFFEF5350) else TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        // Toggle Master Switch Row
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isPersian) "کلید اصلی حالت نگهداری" else "Master Maintenance Switch",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (isPersian) "در صورت فعال‌سازی، بازدیدکنندگان پیام نگهداری را مشاهده خواهند کرد." else "When enabled, public visitors will see the maintenance screen.",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                Switch(
                                    checked = isMaintenanceMode,
                                    onCheckedChange = { cmsViewModel.toggleMaintenanceMode(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MidnightBlack,
                                        checkedTrackColor = Color(0xFFEF5350)
                                    )
                                )
                            }
                        }

                        // Messages Input
                        OutlinedTextField(
                            value = editMsgFa,
                            onValueChange = { editMsgFa = it },
                            label = { Text(if (isPersian) "پیام اطلاعیه اضطراری (فارسی)" else "Emergency Banner Message (Persian)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editMsgEn,
                            onValueChange = { editMsgEn = it },
                            label = { Text(if (isPersian) "پیام اطلاعیه اضطراری (انگلیسی)" else "Emergency Banner Message (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = editIps,
                            onValueChange = { editIps = it },
                            label = { Text(if (isPersian) "لیست آی‌پهای مجاز مدیران (IP Whitelist)" else "Admin Whitelisted IPs (Comma Separated)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Button(
                            onClick = {
                                cmsViewModel.updateMaintenanceSettings(
                                    msgFa = editMsgFa,
                                    msgEn = editMsgEn,
                                    ips = editIps
                                )
                                snackbarState.showSnackbar(
                                    messageEn = "Security gate settings saved successfully!",
                                    messageFa = "تنظیمات دروازه امنیتی با موفقیت ذخیره گردید!",
                                    isSuccess = true
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "بروزرسانی قوانین امنیت" else "Apply Security Rules",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            10 -> {
                // TAB 10: CMS DATA BACKUP, EXPORT & THEME PRESET HUB
                var showExportJsonDialog by remember { mutableStateOf(false) }
                var jsonExportText by remember { mutableStateOf("") }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isPersian) "💾 پشتیبان‌گیری، خروجی JSON و مدیریت تم" else "💾 CMS Backup Engine & Theme Preset Hub",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isPersian) "تهیه نسخه پشتیبان کامل از دیتابیس CMS و سوئیچ حالت بصری محیط کار" else "Export entire CMS database snapshot as formatted JSON or import backup state.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )

                        // JSON Backup Exporter Tool Box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DataObject, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPersian) "خروجی دیتابیس به فرمت JSON" else "JSON Full Snapshot Exporter",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            jsonExportText = """
                                                {
                                                  "app": "X Studio CMS",
                                                  "timestamp": "${System.currentTimeMillis()}",
                                                  "modules_count": ${modulesList.size},
                                                  "clients_count": ${clientLogos.size},
                                                  "faq_count": ${faqItems.size},
                                                  "team_count": ${teamMembersList.size},
                                                  "seo": {
                                                    "title_fa": "$seoTitleFa",
                                                    "title_en": "$seoTitleEn"
                                                  }
                                                }
                                            """.trimIndent()
                                            showExportJsonDialog = true
                                            addAuditEntry("EXPORT", "BackupEngine", "Generated JSON full snapshot export of CMS collections")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isPersian) "تولید فایل JSON" else "Generate JSON",
                                            color = MidnightBlack,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Text(
                                    text = if (isPersian) "شامل ماژول‌های فعال، سوالات متداول، برندهای مشتری، پروژه‌ها و تنظیمات سئو" else "Includes active modules, FAQs, client logos, team profiles & SEO configs.",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Modal Dialog for JSON Export View
                if (showExportJsonDialog) {
                    AlertDialog(
                        onDismissRequest = { showExportJsonDialog = false },
                        containerColor = SurfaceDark,
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Code, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPersian) "فایل پشتیبان JSON دیتابیس" else "JSON CMS Database Snapshot",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = jsonExportText,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MidnightBlack,
                                        unfocusedContainerColor = MidnightBlack,
                                        focusedTextColor = TurquoisePrimary
                                    )
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showExportJsonDialog = false
                                    snackbarState.showSnackbar(
                                        messageEn = "JSON Backup copied to clipboard!",
                                        messageFa = "نسخه پشتیبان JSON آماده گردید!",
                                        isSuccess = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                            ) {
                                Text(if (isPersian) "تایید و بستن" else "Close", color = MidnightBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }

            11 -> {
                CmsDataModelManagerView(snackbarState = snackbarState, isPersian = isPersian)
            }

            12 -> {
                CmsTemplateGalleryView(viewModel = cmsViewModel, isPersian = isPersian, snackbarState = snackbarState)
            }

            13 -> {
                CmsTeamRoleManagerView(viewModel = cmsViewModel, isPersian = isPersian, snackbarState = snackbarState)
            }

            14 -> {
                CmsActivityLogView(viewModel = cmsViewModel, isPersian = isPersian)
            }
        }

        // Bulk Export Unified JSON Modal Dialog
        if (showBulkExportModal) {
            CmsBulkExportModal(
                jsonExportData = generatedBulkExportJson,
                selectedCount = if (selectedModuleIds.isNotEmpty()) selectedModuleIds.size else modulesList.size,
                isPersian = isPersian,
                onDismiss = { showBulkExportModal = false },
                onCopiedToClipboard = {
                    snackbarState.showSnackbar(
                        messageEn = "Unified CMS JSON Package copied to clipboard!",
                        messageFa = "بسته خروجی JSON با موفقیت در حافظه کپی شد!",
                        isSuccess = true
                    )
                }
            )
        }

        // Floating Contextual Toolbar for Batch Module Operations
        CmsFloatingContextualToolbar(
            selectedIds = selectedModuleIds,
            totalCount = modulesList.size,
            isPersian = isPersian,
            onBatchEnable = { cmsViewModel.bulkEnableModules() },
            onBatchDisable = { cmsViewModel.bulkDisableModules() },
            onBatchArchive = { cmsViewModel.batchArchiveSelectedModules(snackbarState) },
            onBatchDuplicate = { cmsViewModel.batchDuplicateSelectedModules(snackbarState) },
            onClearSelection = { cmsViewModel.selectAllModules(false) },
            onBatchExport = {
                generatedBulkExportJson = cmsViewModel.generateBulkExportPackageJson(selectedModuleIds)
                showBulkExportModal = true
            }
        )

        // Sandbox Modal View for selected module
        sandboxModuleTarget?.let { target ->
            CmsModuleSandboxModal(
                module = target,
                isPersian = isPersian,
                onDismiss = { sandboxModuleTarget = null },
                onCommitChanges = { newTitleFa, newTitleEn, newIsEnabled ->
                    cmsViewModel.updateModule(target.id, newTitleFa, newTitleEn)
                    cmsViewModel.toggleModule(target.id, newIsEnabled)
                    cmsViewModel.logActivity(
                        action = "SANDBOX_COMMIT",
                        targetModule = target.id,
                        detailsEn = "Committed sandbox adjustments for ${target.id}.",
                        detailsFa = "تنظیمات سندباکس ماژول ${target.id} تایید و اعمال گردید."
                    )
                    snackbarState.showSnackbar(
                        messageEn = "Sandbox updates committed to production!",
                        messageFa = "تغییرات سندباکس ماژول با موفقیت به تولید اعمال گردید!",
                        isSuccess = true
                    )
                }
            )
        }
    }

    // Modal Dialog: Add New Client Logo / Upload to Storage
    if (showAddClientDialog || showEditClientDialog) {
        val isEditing = showEditClientDialog && editingClientLogo != null
        AlertDialog(
            onDismissRequest = {
                showAddClientDialog = false
                showEditClientDialog = false
                editingClientLogo = null
            },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditing) (if (isPersian) "✏️ ویرایش لوگوی برند" else "✏️ Edit Client Logo")
                               else (if (isPersian) "🏢 افزودن و آپلود لوگوی برند جدید" else "🏢 Upload Client Logo to Firebase Storage"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = if (isEditing) editingClientLogo!!.nameFa else newClientNameFa,
                        onValueChange = { if (isEditing) editingClientLogo = editingClientLogo!!.copy(nameFa = it) else newClientNameFa = it },
                        label = { Text(if (isPersian) "نام برند (فارسی)" else "Brand Name (Persian)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = if (isEditing) editingClientLogo!!.nameEn else newClientNameEn,
                        onValueChange = { if (isEditing) editingClientLogo = editingClientLogo!!.copy(nameEn = it) else newClientNameEn = it },
                        label = { Text(if (isPersian) "نام برند (انگلیسی)" else "Brand Name (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = if (isEditing) editingClientLogo!!.industry else newClientIndustry,
                        onValueChange = { if (isEditing) editingClientLogo = editingClientLogo!!.copy(industry = it) else newClientIndustry = it },
                        label = { Text(if (isPersian) "حوزه فعالیت / صنعت" else "Industry / Sector") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = if (isEditing) editingClientLogo!!.websiteUrl else newClientWebsite,
                        onValueChange = { if (isEditing) editingClientLogo = editingClientLogo!!.copy(websiteUrl = it) else newClientWebsite = it },
                        label = { Text(if (isPersian) "آدرس وب‌سایت (URL)" else "Website URL") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Image Picker / Firebase Storage Simulator Launcher Button
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                snackbarState.showSnackbar(
                                    messageEn = "Image Picker: High-Res SVG Logo selected & uploaded to Firebase Storage bucket!",
                                    messageFa = "انتخابگر تصویر: لوگوی وکتور انتخاب و در مخزن Firebase Storage آپلود شد!",
                                    isSuccess = true
                                )
                            },
                        color = MidnightBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = TurquoisePrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "انتخاب تصویر لوگو (Image Picker & Storage)" else "Select Image File (Firebase Storage Upload)",
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isEditing) {
                            val target = editingClientLogo!!
                            cmsViewModel.addClientLogo(target)
                            showEditClientDialog = false
                            editingClientLogo = null
                        } else if (newClientNameFa.isNotBlank() || newClientNameEn.isNotBlank()) {
                            val newLogo = CmsClientLogo(
                                id = "c_${System.currentTimeMillis()}",
                                nameEn = newClientNameEn.ifBlank { "New Client" },
                                nameFa = newClientNameFa.ifBlank { "برند جدید" },
                                industry = newClientIndustry.ifBlank { "Technology" },
                                websiteUrl = newClientWebsite.ifBlank { "https://xstudio.ai" },
                                isActive = true
                            )
                            cmsViewModel.addClientLogo(newLogo)
                            showAddClientDialog = false
                            newClientNameFa = ""
                            newClientNameEn = ""
                            newClientIndustry = ""
                            newClientWebsite = ""
                        }
                        snackbarState.showSnackbar(
                            messageEn = "Client Logo saved & synchronized with Firestore!",
                            messageFa = "لوگوی برند با موفقیت ذخیره و در فایربیس همگام شد!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary)
                ) {
                    Text(if (isPersian) "ذخیره تغییرات" else "Save Logo", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddClientDialog = false
                    showEditClientDialog = false
                    editingClientLogo = null
                }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    // Modal Dialog: Team Member Dedicated Editor UI with Real-Time Preview
    if (showAddTeamDialog) {
        var tmNameFa by remember { mutableStateOf("") }
        var tmNameEn by remember { mutableStateOf("") }
        var tmRoleFa by remember { mutableStateOf("") }
        var tmRoleEn by remember { mutableStateOf("") }
        var tmHub by remember { mutableStateOf("X Architectury") }
        var tmBioFa by remember { mutableStateOf("") }
        var tmSocialLinkedin by remember { mutableStateOf("linkedin.com/in/xstudio") }
        var tmSocialGithub by remember { mutableStateOf("github.com/xstudio") }

        AlertDialog(
            onDismissRequest = { showAddTeamDialog = false },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "👤 ویرایشگر اختصاصی پروفایل عضو X Network" else "👤 Team Member Profile Editor (Real-Time Preview)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // REAL-TIME PREVIEW CARD
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPersian) "👁️ پیش‌نمایش زنده پروفایل" else "👁️ Live Profile Preview",
                                    color = TurquoisePrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(color = CopperContainer, shape = RoundedCornerShape(4.dp)) {
                                    Text(tmHub, color = CopperSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = (if (isPersian) tmNameFa else tmNameEn).ifBlank { "نام متخصص" },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = (if (isPersian) tmRoleFa else tmRoleEn).ifBlank { "عنوان شغلی / هاب" },
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = tmBioFa.ifBlank { "بیوگرافی و رزومه..." },
                                color = TextMuted,
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("🔗 $tmSocialLinkedin", color = TurquoisePrimary, fontSize = 9.sp)
                                Text("💻 $tmSocialGithub", color = CopperSecondary, fontSize = 9.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = tmNameFa,
                        onValueChange = { tmNameFa = it },
                        label = { Text(if (isPersian) "نام و نام خانوادگی (فارسی)" else "Full Name (Persian)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = tmNameEn,
                        onValueChange = { tmNameEn = it },
                        label = { Text(if (isPersian) "نام و نام خانوادگی (انگلیسی)" else "Full Name (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tmRoleFa,
                            onValueChange = { tmRoleFa = it },
                            label = { Text(if (isPersian) "سمت (فارسی)" else "Role (FA)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = tmRoleEn,
                            onValueChange = { tmRoleEn = it },
                            label = { Text(if (isPersian) "سمت (انگلیسی)" else "Role (EN)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = tmBioFa,
                        onValueChange = { tmBioFa = it },
                        label = { Text(if (isPersian) "بیوگرافی و تخصص اصلی" else "Bio & Strategic Focus") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = tmSocialLinkedin,
                        onValueChange = { tmSocialLinkedin = it },
                        label = { Text("LinkedIn / Social Profile Link") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val member = CmsTeamMember(
                            id = "tm_${System.currentTimeMillis()}",
                            nameFa = tmNameFa.ifBlank { "عضو جدید" },
                            nameEn = tmNameEn.ifBlank { "New Member" },
                            roleFa = tmRoleFa.ifBlank { "استراتژیست محتوا" },
                            roleEn = tmRoleEn.ifBlank { "Content Strategist" },
                            hub = tmHub,
                            bioFa = tmBioFa.ifBlank { "تخصص در توسعه اکوسیستم برند" },
                            isActive = true
                        )
                        cmsViewModel.addTeamMember(member)
                        showAddTeamDialog = false
                        snackbarState.showSnackbar(
                            messageEn = "Team Profile created & published to X Network!",
                            messageFa = "پروفایل عضو جدید در شبکه‌ی X Network منتشر شد!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Text(if (isPersian) "انتشار پروفایل" else "Publish Profile", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTeamDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    // Modal Dialog: AI Cover Art & Project Cover Configurator
    if (showAiCoverDialog) {
        AlertDialog(
            onDismissRequest = { showAiCoverDialog = false },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CopperSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "🎨 تنظیم کاور، پس‌زمینه و مولد AI Gemini" else "🎨 Project Cover & AI Banner Creator",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPersian) "انتخاب استایل بصری کاور:" else "Select Cover Background Style:",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedCoverDrawable == R.drawable.img_xstudio_hero_banner_1785580554352,
                            onClick = { selectedCoverDrawable = R.drawable.img_xstudio_hero_banner_1785580554352 },
                            label = { Text("Obsidian Turquoise", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TurquoisePrimary, selectedLabelColor = MidnightBlack)
                        )
                        FilterChip(
                            selected = selectedCoverDrawable == R.drawable.img_xstudio_abstract_overlay_1785580570721,
                            onClick = { selectedCoverDrawable = R.drawable.img_xstudio_abstract_overlay_1785580570721 },
                            label = { Text("Liquid Copper Nebula", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CopperSecondary, selectedLabelColor = MidnightBlack)
                        )
                    }

                    OutlinedTextField(
                        value = coverPrompt,
                        onValueChange = { coverPrompt = it },
                        label = { Text(if (isPersian) "پرامپت هوش مصنوعی Gemini AI" else "Gemini AI Visual Prompt") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = RoundedCornerShape(10.dp)
                    )

                    // LIVE PREVIEW OF COVER
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = selectedCoverDrawable),
                                contentDescription = "AI Cover Live Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f))) {
                                Text(
                                    text = if (isPersian) "پیش‌نمایش کاور هیرو" else "Live Cover Art Preview",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        addAuditEntry("CREATE", "HeroCovers", "Generated AI Cover Art using prompt: '${coverPrompt.take(30)}...'")
                        showAiCoverDialog = false
                        snackbarState.showSnackbar(
                            messageEn = "Gemini AI Generated & set new Project Cover Banner!",
                            messageFa = "کاور جدید پروژه توسط Gemini AI تولید و اعمال شد!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary)
                ) {
                    Text(if (isPersian) "اعمال کاور AI" else "Apply Cover Art", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiCoverDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    // Modal Dialog: Interactive CMS Module Settings & Reordering Tool
    if (showModuleEditorDialog && activeEditingModule != null) {
        val module = activeEditingModule!!
        AlertDialog(
            onDismissRequest = {
                showModuleEditorDialog = false
                activeEditingModule = null
            },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "⚙️ پیکربندی و چیدمان ماژول ${module.titleFa}" else "⚙️ Module Settings: ${module.titleEn}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Module ID: ${module.id} | Firestore Collection: /site_modules/${module.id}",
                        color = TextMuted,
                        fontSize = 10.sp
                    )

                    OutlinedTextField(
                        value = module.titleFa,
                        onValueChange = { newTitle ->
                            cmsViewModel.updateModule(module.id, newTitle, module.titleEn)
                            activeEditingModule = activeEditingModule?.copy(titleFa = newTitle)
                        },
                        label = { Text(if (isPersian) "عنوان ماژول (فارسی)" else "Module Title (Persian)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = module.titleEn,
                        onValueChange = { newTitle ->
                            cmsViewModel.updateModule(module.id, module.titleFa, newTitle)
                            activeEditingModule = activeEditingModule?.copy(titleEn = newTitle)
                        },
                        label = { Text(if (isPersian) "عنوان ماژول (انگلیسی)" else "Module Title (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) "وضعیت انتشار ماژول:" else "Publication Status:",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = module.isEnabled,
                            onCheckedChange = { isChecked ->
                                cmsViewModel.toggleModule(module.id, isChecked)
                                activeEditingModule = activeEditingModule?.copy(isEnabled = isChecked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightBlack,
                                checkedTrackColor = TurquoisePrimary
                            )
                        )
                    }

                    // Move Up / Move Down Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val currIndex = modulesList.indexOfFirst { it.id == module.id }
                                if (currIndex > 0) {
                                    cmsViewModel.reorderModule(currIndex, moveUp = true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightBlack),
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "انتقال به بالا" else "Move Up", color = TurquoisePrimary, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                val currIndex = modulesList.indexOfFirst { it.id == module.id }
                                if (currIndex in 0 until modulesList.size - 1) {
                                    cmsViewModel.reorderModule(currIndex, moveUp = false)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightBlack),
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, CopperSecondary)
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "انتقال به پایین" else "Move Down", color = CopperSecondary, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        addAuditEntry("UPDATE", "Modules", "Saved configuration & priority order for module '${module.id}' in Firestore")
                        showModuleEditorDialog = false
                        activeEditingModule = null
                        snackbarState.showSnackbar(
                            messageEn = "Module configuration updated & synchronized with Firestore!",
                            messageFa = "پیکربندی و چیدمان ماژول با دیتابیس Firestore همگام‌سازی شد!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Text(if (isPersian) "ذخیره تغییرات" else "Save Settings", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showModuleEditorDialog = false
                    activeEditingModule = null
                }) {
                    Text(if (isPersian) "بستن" else "Close", color = TextMuted)
                }
            }
        )
    }

    // Modal Dialog: Add Package / Pricing Tier
    if (showAddPackageDialog) {
        var pkgNameFa by remember { mutableStateOf("") }
        var pkgNameEn by remember { mutableStateOf("") }
        var pkgPriceFa by remember { mutableStateOf("") }
        var pkgPriceEn by remember { mutableStateOf("") }
        var pkgFeaturesFa by remember { mutableStateOf("") }
        var pkgIsPopular by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddPackageDialog = false },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sell, contentDescription = null, tint = CopperSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "🏷️ افزودن پکیج خدمات جدید" else "🏷️ Create Service Pricing Tier",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pkgNameFa,
                        onValueChange = { pkgNameFa = it },
                        label = { Text(if (isPersian) "نام پکیج (فارسی)" else "Package Name (Persian)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = pkgNameEn,
                        onValueChange = { pkgNameEn = it },
                        label = { Text(if (isPersian) "نام پکیج (انگلیسی)" else "Package Name (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pkgPriceFa,
                            onValueChange = { pkgPriceFa = it },
                            label = { Text(if (isPersian) "قیمت (فارسی)" else "Price (FA)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = pkgPriceEn,
                            onValueChange = { pkgPriceEn = it },
                            label = { Text(if (isPersian) "قیمت (انگلیسی)" else "Price (EN)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = pkgFeaturesFa,
                        onValueChange = { pkgFeaturesFa = it },
                        label = { Text(if (isPersian) "لیست امکانات و ویژگی‌ها" else "Included Service Features") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) "علامت‌گذاری به عنوان محبوب‌ترین:" else "Set as Popular Choice:",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Switch(
                            checked = pkgIsPopular,
                            onCheckedChange = { pkgIsPopular = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightBlack,
                                checkedTrackColor = CopperSecondary
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pkg = CmsPackage(
                            id = "pkg_${System.currentTimeMillis()}",
                            nameFa = pkgNameFa.ifBlank { "پکیج جدید" },
                            nameEn = pkgNameEn.ifBlank { "New Package" },
                            priceFa = pkgPriceFa.ifBlank { "تماس بگیرید" },
                            priceEn = pkgPriceEn.ifBlank { "Custom" },
                            featuresFa = pkgFeaturesFa.ifBlank { "ارائه کامل خدمات X Studio" },
                            isPopular = pkgIsPopular
                        )
                        packagesList = packagesList + pkg
                        addAuditEntry("CREATE", "Packages", "Created pricing tier '${pkg.nameEn}'")
                        showAddPackageDialog = false
                        snackbarState.showSnackbar(
                            messageEn = "New package added & active on X Nexus!",
                            messageFa = "پکیج خدمات جدید با موفقیت ایجاد و فعال گردید!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary)
                ) {
                    Text(if (isPersian) "ایجاد پکیج" else "Create Package", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPackageDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    // Modal Dialog: Add New FAQ Item
    if (showAddFaqDialog) {

        AlertDialog(
            onDismissRequest = { showAddFaqDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = if (isPersian) "❓ افزودن پرسش و پاسخ جدید (FAQ)" else "❓ Add New FAQ Item",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newFaqQFa,
                        onValueChange = { newFaqQFa = it },
                        label = { Text(if (isPersian) "صورت سوال (فارسی)" else "Question (Persian)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = newFaqAFa,
                        onValueChange = { newFaqAFa = it },
                        label = { Text(if (isPersian) "پاسخ کامل (فارسی)" else "Answer (Persian)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = newFaqQEn,
                        onValueChange = { newFaqQEn = it },
                        label = { Text(if (isPersian) "صورت سوال (انگلیسی)" else "Question (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = newFaqAEn,
                        onValueChange = { newFaqAEn = it },
                        label = { Text(if (isPersian) "پاسخ کامل (انگلیسی)" else "Answer (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFaqQFa.isNotBlank() || newFaqQEn.isNotBlank()) {
                            val newFaq = CmsFaqItem(
                                id = "f_${System.currentTimeMillis()}",
                                questionFa = newFaqQFa.ifBlank { "سوال جدید" },
                                questionEn = newFaqQEn.ifBlank { "New Question" },
                                answerFa = newFaqAFa.ifBlank { "توضیحات پاسخ..." },
                                answerEn = newFaqAEn.ifBlank { "Answer details..." },
                                isPublished = true
                            )
                            cmsViewModel.addFaqItem(newFaq)
                            showAddFaqDialog = false
                            newFaqQFa = ""
                            newFaqQEn = ""
                            newFaqAFa = ""
                            newFaqAEn = ""
                            snackbarState.showSnackbar(
                                messageEn = "New FAQ added to accordion!",
                                messageFa = "سوال جدید به لیست FAQ اضافه شد!",
                                isSuccess = true
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Text(if (isPersian) "ثبت سوال" else "Save FAQ", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFaqDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    // Speed Dial Floating Quick-Action Menu for CMS
    Box(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(
                visible = isFabExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    // Shortcut 1: Send FCM Notification
                    ExtendedFloatingActionButton(
                        onClick = {
                            isFabExpanded = false
                            showSendNotificationDialog = true
                        },
                        containerColor = Color(0xFFEF5350),
                        contentColor = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
                        text = { Text(if (isPersian) "ارسال نوتیفیکیشن FCM" else "Send Notification", fontWeight = FontWeight.Bold) }
                    )

                    // Shortcut 2: New Project
                    ExtendedFloatingActionButton(
                        onClick = {
                            isFabExpanded = false
                            if (onCreateProject != null) onCreateProject()
                        },
                        containerColor = CopperSecondary,
                        contentColor = MidnightBlack,
                        shape = RoundedCornerShape(12.dp),
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text(if (isPersian) "پروژه جدید" else "New Project", fontWeight = FontWeight.Bold) }
                    )

                    // Shortcut 3: Add New Content
                    ExtendedFloatingActionButton(
                        onClick = {
                            isFabExpanded = false
                            showAddFaqDialog = true
                        },
                        containerColor = TurquoisePrimary,
                        contentColor = MidnightBlack,
                        shape = RoundedCornerShape(12.dp),
                        icon = { Icon(Icons.Default.PostAdd, contentDescription = null) },
                        text = { Text(if (isPersian) "محتوای جدید CMS" else "Add New Content", fontWeight = FontWeight.Bold) }
                    )
                }
            }

            FloatingActionButton(
                onClick = { isFabExpanded = !isFabExpanded },
                containerColor = TurquoisePrimary,
                contentColor = MidnightBlack,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = if (isFabExpanded) Icons.Default.Close else Icons.Default.FlashOn,
                    contentDescription = "CMS Quick Actions"
                )
            }
        }
    }

    // Modal Dialog: Send FCM Broadcast Notification
    if (showSendNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showSendNotificationDialog = false },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFFEF5350))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "🚨 ارسال نوتیفیکیشن فوری (FCM Push)" else "🚨 Dispatch FCM Push Alert",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = notifTitle,
                        onValueChange = { notifTitle = it },
                        label = { Text(if (isPersian) "عنوان هشدار / شاخص KPI" else "Alert Title / Metric") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = notifBody,
                        onValueChange = { notifBody = it },
                        label = { Text(if (isPersian) "متن پیام نوتیفیکیشن" else "Push Notification Body") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isPersian) "سطح اهمیت:" else "Severity:", color = TextSecondary, fontSize = 12.sp)
                        FilterChip(
                            selected = notifSeverity == "CRITICAL",
                            onClick = { notifSeverity = "CRITICAL" },
                            label = { Text("CRITICAL", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFEF5350),
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = notifSeverity == "WARNING",
                            onClick = { notifSeverity = "WARNING" },
                            label = { Text("WARNING", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CopperSecondary,
                                selectedLabelColor = MidnightBlack
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (notifTitle.isNotBlank()) {
                            cmsViewModel.sendKpiAlert(
                                metricName = notifTitle,
                                threshold = "Manual Trigger",
                                currentVal = notifBody.ifBlank { "Notification dispatched by Director" },
                                severity = notifSeverity
                            )
                            showSendNotificationDialog = false
                            notifTitle = ""
                            notifBody = ""
                            snackbarState.showSnackbar(
                                messageEn = "FCM push alert broadcasted to mobile devices!",
                                messageFa = "نوتیفیکیشن با موفقیت به دستگاه‌های تیم ارسال شد!",
                                isSuccess = true
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) {
                    Text(if (isPersian) "ارسال نوتیفیکیشن" else "Dispatch FCM Alert", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSendNotificationDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    // Modal Dialog: Full Read-Only Live Site Preview Staging View
    if (showLivePreviewDialog) {
        Dialog(
            onDismissRequest = { showLivePreviewDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                color = MidnightBlack,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, TurquoisePrimary)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Staging Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Color(0xFFEF5350), shape = CircleShape, modifier = Modifier.size(10.dp)) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "👁️ پیش‌نمایش زنده سایت (Staging Read-Only Preview)" else "👁️ Live Read-Only Site Staging Preview",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        IconButton(onClick = { showLivePreviewDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Hero Cover Banner Staging Card
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, TurquoisePrimary)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = selectedCoverDrawable),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, MidnightBlack.copy(alpha = 0.85f))
                                                )
                                            )
                                            .padding(14.dp)
                                    ) {
                                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                            Text(
                                                text = if (isPersian) heroTitleFa else heroTitleEn,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (isPersian) heroSubFa else heroSubEn,
                                                color = TextSecondary,
                                                fontSize = 11.sp,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Ordered Site Modules Sequence
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isPersian) "⚡ ترتیب و چیدمان ماژول‌های فعال صفحه اصلی" else "⚡ Active Site Modules Sequence",
                                        color = TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    val enabledMods = modulesList.filter { it.isEnabled }
                                    if (enabledMods.isEmpty()) {
                                        Text(if (isPersian) "هیچ ماژولی فعال نیست" else "No active modules", color = TextMuted, fontSize = 11.sp)
                                    } else {
                                        enabledMods.forEachIndexed { idx, mod ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(color = TurquoiseContainer, shape = RoundedCornerShape(4.dp)) {
                                                    Text("#${idx + 1}", color = TurquoisePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(mod.icon, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (isPersian) mod.titleFa else mod.titleEn, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Customer Logos Preview
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isPersian) "🏢 مشتریان و برندهای همکار (Client Marquee)" else "🏢 Client Logos Grid Preview",
                                        color = CopperSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(clientLogos.size) { cIdx ->
                                            val client = clientLogos[cIdx]
                                            Surface(
                                                color = MidnightBlack,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.3f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Default.Verified, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(if (isPersian) client.nameFa else client.nameEn, color = Color.White, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Team Network Cards Preview
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isPersian) "👥 تیم متخصصان X Network" else "👥 X Network Team Profiles Preview",
                                        color = TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    teamMembersList.forEach { tm ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            color = MidnightBlack,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(if (isPersian) tm.nameFa else tm.nameEn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text(if (isPersian) tm.roleFa else tm.roleEn, color = TurquoisePrimary, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Pricing Packages Preview
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isPersian) "🏷️ پکیج‌ها و تعرفه‌های خدمات" else "🏷️ Pricing & Service Packages Preview",
                                        color = CopperSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    packagesList.forEach { pkg ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            color = MidnightBlack,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, if (pkg.isPopular) CopperSecondary else BorderDark)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(if (isPersian) pkg.nameFa else pkg.nameEn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text(pkg.featuresFa, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                                                }
                                                Text(if (isPersian) pkg.priceFa else pkg.priceEn, color = CopperSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { showLivePreviewDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isPersian) "بستن پیش‌نمایش" else "Close Live Preview", color = MidnightBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // VERSION HISTORY DIALOG FOR FIRESTORE SNAPSHOT RESTORE
    if (showVersionHistoryDialog && selectedModuleForHistory != null) {
        val mod = selectedModuleForHistory!!
        val historyList = moduleSnapshots[mod.id] ?: listOf(
            CmsModuleSnapshot("v1.0", "07:30 - 2026/08/09", "System Initializer", "Initial Document Creation", mod.titleFa, mod.titleEn, mod.isEnabled)
        )

        AlertDialog(
            onDismissRequest = {
                showVersionHistoryDialog = false
                selectedModuleForHistory = null
            },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = null, tint = CopperSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "📜 تاریخچه نسخه‌های Firestore (${mod.titleFa})" else "📜 Firestore Version Snapshots (${mod.titleEn})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPersian) "امکان بازگردانی اطلاعات ماژول به نسخه‌های قبلی دیتابیس:" else "Revert module state to a previous Firestore snapshot:",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    historyList.forEach { snapshot ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = CopperContainer, shape = RoundedCornerShape(4.dp)) {
                                            Text(snapshot.versionId, color = CopperSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(snapshot.timestamp, color = TextMuted, fontSize = 10.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(snapshot.summary, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    Text("By: ${snapshot.modifiedBy}", color = TurquoisePrimary, fontSize = 9.sp)
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Button(
                                    onClick = {
                                        cmsViewModel.revertModuleSnapshot(mod.id, snapshot)
                                        showVersionHistoryDialog = false
                                        selectedModuleForHistory = null
                                        snackbarState.showSnackbar(
                                            messageEn = "Module '${mod.titleEn}' reverted to ${snapshot.versionId}!",
                                            messageFa = "اطلاعات ماژول با موفقیت به نسخه ${snapshot.versionId} بازگردانده شد!",
                                            isSuccess = true
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(if (isPersian) "بازیابی" else "Revert", color = MidnightBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showVersionHistoryDialog = false
                    selectedModuleForHistory = null
                }) {
                    Text(if (isPersian) "بستن" else "Close", color = TextMuted)
                }
            }
        )
    }
}
}

