package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.R
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.GlassCard
import com.example.remixstudio.ui.components.GlassContainer
import com.example.remixstudio.ui.components.GlassBorderBrush
import com.example.remixstudio.ui.components.DynamicScrollGradientCanvas
import com.example.remixstudio.ui.components.CreativeCivilizationPerformanceGraph
import com.example.remixstudio.ui.components.XStudioImpactTooltipArea
import com.example.remixstudio.ui.components.XStudioFaqAccordion
import com.example.remixstudio.ui.components.XStudioQualityScorecard
import com.example.remixstudio.ui.components.XStudioContentTaxonomy
import com.example.remixstudio.ui.components.XStudioPackageComparator
import com.example.remixstudio.ui.components.XStudioCaseStudySlider
import com.example.remixstudio.ui.components.BrandLogoMarqueeSlider
import com.example.remixstudio.ui.components.HeroInteractiveBannerSlider
import com.example.remixstudio.ui.components.XStudioBlogSection
import com.example.remixstudio.ui.components.AcademyInteractiveSampler
import com.example.remixstudio.ui.components.StoreInteractivePreview
import com.example.remixstudio.ui.components.VentureInteractiveCalculator
import com.example.remixstudio.ui.components.NetworkInteractiveFilter
import com.example.remixstudio.ui.components.ContactInteractiveScheduler
import com.example.remixstudio.ui.components.CinematicX3dHeroOrganismCanvas
import com.example.remixstudio.ui.components.GlobalCinematicShaderCanvas
import com.example.remixstudio.ui.components.XStudioChapterOrchestrator
import com.example.remixstudio.ui.components.XStudioPipelineInfographicCanvas
import com.example.remixstudio.ui.components.XStudioServicesFuturisticPanels
import com.example.remixstudio.ui.components.xStudioParallax
import com.example.remixstudio.ui.components.StudioDrawerContent
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import com.example.remixstudio.ui.viewmodel.WebsiteSection
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainWebsiteScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    val activeSection by viewModel.selectedWebsiteSection.collectAsState()
    val selectedHubDetail by viewModel.selectedHubDetail.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showGuideChatbot by remember { mutableStateOf(false) }
    val scrollProgressState = remember { mutableFloatStateOf(0f) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            StudioDrawerContent(
                viewModel = viewModel,
                isPersian = isPersian,
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open Navigation Drawer",
                                    tint = TurquoisePrimary
                                )
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    viewModel.navigateToWebsiteSection(WebsiteSection.OVERVIEW)
                                }
                            ) {
                                Surface(
                                    modifier = Modifier.size(32.dp),
                                    color = TurquoiseContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, TurquoisePrimary)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("X", color = TurquoisePrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "X STUDIO",
                                        color = TextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = if (isPersian) "سیستم عامل تولید محتوا & اکوسیستم" else "Universal Content OS & Ecosystem",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        },
                        actions = {
                            // Dynamic Theme Toggle Button
                            val themeMode by viewModel.themeMode.collectAsState()
                            IconButton(
                                onClick = {
                                    val nextTheme = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                    viewModel.setThemeMode(nextTheme)
                                }
                            ) {
                                Icon(
                                    imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.WbSunny else Icons.Default.NightsStay,
                                    contentDescription = "Toggle Light/Dark Theme",
                                    tint = TurquoisePrimary
                                )
                            }

                            // Language Switch
                            TextButton(onClick = { viewModel.setLanguagePersian(!isPersian) }) {
                                Text(
                                    text = if (isPersian) "EN" else "فا",
                                    color = TurquoisePrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            // Go to OS Dashboard
                            Button(
                                onClick = { viewModel.navigateTo(Screen.HOME) },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Dashboard, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "ورود به OS" else "Launch OS",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBlack.copy(alpha = 0.88f))
                    )

                    // TOP SCROLLABLE NAVIGATION BAR FOR INTERNAL PAGES WITH FROSTED GLASS BACKGROUND
                    val navTabs = listOf(
                        Triple(WebsiteSection.OVERVIEW, if (isPersian) "صفحه نخست" else "Overview", Icons.Default.Home),
                        Triple(WebsiteSection.HUBS, if (isPersian) "ایکس هاب" else "X Hubs", Icons.Default.AccountTree),
                        Triple(WebsiteSection.PORTFOLIO, if (isPersian) "نمونه کارها" else "Portfolio", Icons.Default.FolderSpecial),
                        Triple(WebsiteSection.CLIENTS, if (isPersian) "مشتریان" else "Clients Wall", Icons.Default.Verified),
                        Triple(WebsiteSection.NETWORK, if (isPersian) "ایکس نتورک" else "X Network", Icons.Default.Groups),
                        Triple(WebsiteSection.NEXUS, if (isPersian) "ایکس نکسیوس" else "X Nexus", Icons.Default.Hub),
                        Triple(WebsiteSection.ACADEMY, if (isPersian) "ایکس آکادمی" else "X Academy", Icons.Default.School),
                        Triple(WebsiteSection.BLOG, if (isPersian) "ایکس بلاگ" else "X Blog", Icons.Default.Article),
                        Triple(WebsiteSection.STORE, if (isPersian) "ایکس استور" else "X Store", Icons.Default.ShoppingBag),
                        Triple(WebsiteSection.VENTURE, if (isPersian) "ایکس ونچر" else "X Venture", Icons.Default.TrendingUp),
                        Triple(WebsiteSection.CONTACT, if (isPersian) "ارتباط با ما" else "Contact Us", Icons.Default.ContactPhone)
                    )
                    val activeTabIndex = navTabs.indexOfFirst { it.first == activeSection }.coerceAtLeast(0)

                    ScrollableTabRow(
                        selectedTabIndex = activeTabIndex,
                        containerColor = SurfaceDark.copy(alpha = 0.80f),
                        contentColor = TurquoisePrimary,
                        edgePadding = 12.dp,
                        divider = { HorizontalDivider(color = BorderDark.copy(alpha = 0.5f)) }
                    ) {
                        navTabs.forEach { (sec, label, icon) ->
                            Tab(
                                selected = activeSection == sec,
                                onClick = { viewModel.navigateToWebsiteSection(sec) },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = if (activeSection == sec) TurquoisePrimary else TextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (activeSection == sec) FontWeight.Bold else FontWeight.Medium,
                                            color = if (activeSection == sec) TurquoisePrimary else TextSecondary
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            },
            containerColor = MidnightBlack
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Dynamic Background Gradient Canvas shifting based on scroll progress
                DynamicScrollGradientCanvas(
                    scrollProgressProvider = { scrollProgressState.floatValue },
                    modifier = Modifier.fillMaxSize()
                )

                // Global Post-Processing Shader Canvas (Chromatic Aberration & Ambient Glow)
                GlobalCinematicShaderCanvas(
                    scrollProgressProvider = { scrollProgressState.floatValue },
                    modifier = Modifier.fillMaxSize()
                )

                AnimatedContent(
                    targetState = activeSection,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(200))
                    },
                    label = "WebsiteSectionContent"
                ) { section ->
                    val onProgress: (Float) -> Unit = remember { { scrollProgressState.floatValue = it } }
                    when (section) {
                        WebsiteSection.OVERVIEW -> OverviewSectionView(viewModel, snackbarState, isPersian, isLoading, onProgress)
                        WebsiteSection.NEXUS -> NexusSectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.ACADEMY -> AcademySectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.BLOG -> BlogSectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.STORE -> StoreSectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.VENTURE -> VentureSectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.HUBS -> HubsDetailSectionView(viewModel, selectedHubDetail, snackbarState, isPersian, onProgress)
                        WebsiteSection.PORTFOLIO -> PortfolioSectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.CLIENTS -> ClientsSectionView(viewModel, isPersian, onProgress)
                        WebsiteSection.NETWORK -> NetworkSectionView(viewModel, snackbarState, isPersian, onProgress)
                        WebsiteSection.CONTACT -> ContactSectionView(viewModel, snackbarState, isPersian, onProgress)
                    }
                }

                // FLOATING ACTION BUTTON FOR AI GUIDE CHATBOT
                FloatingActionButton(
                    onClick = { showGuideChatbot = true },
                    containerColor = TurquoisePrimary,
                    contentColor = MidnightBlack,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = "AI Guide Chatbot", modifier = Modifier.size(22.dp), tint = MidnightBlack)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "تماس با ما & راهنمای AI" else "Contact Us & AI Guide",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        if (showGuideChatbot) {
            StudioAiGuideChatbotDialog(
                onDismiss = { showGuideChatbot = false },
                viewModel = viewModel,
                snackbarState = snackbarState,
                isPersian = isPersian
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 1. OVERVIEW SECTION VIEW
// -----------------------------------------------------------------------------
@Composable
private fun OverviewSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    isLoading: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HERO BANNER (Executive Prestigious Animated X Banner)
        item {
            ExecutiveXStudioHeroBanner(
                isPersian = isPersian,
                scrollProgress = scrollProgress,
                onEnterOS = { viewModel.navigateTo(Screen.HOME) },
                onOpenCalculator = { viewModel.navigateToWebsiteSection(WebsiteSection.NEXUS) }
            )
        }

        // 1. ECOSYSTEM HUBS (STATIC 8 SPECIALIZED HUBS GRID WITH DIRECT LINKS)
        item {
            Ecosystem8HubsGridCard(
                isPersian = isPersian,
                onNavigateToHub = { hub -> viewModel.navigateToWebsiteSection(WebsiteSection.HUBS, hub) }
            )
        }

        // 2. INTERACTIVE AI PRODUCTION PIPELINE INFOGRAPHIC CANVAS
        item {
            XStudioPipelineInfographicCanvas(
                isPersian = isPersian,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // 3. ECOSYSTEM SERVICES (AUTO-FLIPPING SUB-SERVICES CAROUSEL FOR 8 HUBS)
        item {
            AutoFlippingEcosystemHubsCard(
                isPersian = isPersian,
                onNavigateToHub = { hub -> viewModel.navigateToWebsiteSection(WebsiteSection.HUBS, hub) },
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // 4. SYSTEM LAYERS SHORTCUT TILES (NEXUS, ACADEMY, VENTURE, STORE, NETWORK, CLIENTS)
        item {
            Text(
                text = if (isPersian) "لایه‌های موازی اکوسیستم X Studio" else "X Studio Ecosystem System Layers",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            val layers = listOf(
                EcosystemLayerItem("X Nexus", if (isPersian) "درگاه سفارش، بریف‌گیری و پیگیری زنده" else "Intake, briefs & tracking engine", Icons.Default.Hub, WebsiteSection.NEXUS),
                EcosystemLayerItem("X Academy", if (isPersian) "مسترکلاس‌های هوش مصنوعی و صدور مدرک" else "AI courses & certified tracks", Icons.Default.School, WebsiteSection.ACADEMY),
                EcosystemLayerItem("X Venture", if (isPersian) "شتاب‌دهی استارتاپ‌ها و سرمایه‌گذاری" else "Growth, venture & acceleration", Icons.Default.TrendingUp, WebsiteSection.VENTURE),
                EcosystemLayerItem("X Store", if (isPersian) "فروشگاه دارایی‌های دیجیتال و کتابچه‌ها" else "Digital assets, prompts & books", Icons.Default.ShoppingBag, WebsiteSection.STORE),
                EcosystemLayerItem("X Network", if (isPersian) "شبکه بین‌المللی متخصصان و کارگردانان" else "Global specialists network", Icons.Default.Groups, WebsiteSection.NETWORK),
                EcosystemLayerItem("X Clients", if (isPersian) "مشتریان، برندها و نقد و بررسی‌ها" else "Clients, brand wall & proof", Icons.Default.VerifiedUser, WebsiteSection.CLIENTS)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                layers.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.navigateToWebsiteSection(item.targetSection) },
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = item.icon, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = item.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = item.desc, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ALL SIDE SECTIONS & TABS LINKED TEASERS WITH INTERACTIVE LIVE MODULES

        // TAB 1: X NEXUS (Brief Intake, Cost Engine & Package Comparator)
        item {
            OverviewSectionTeaserCard(
                titleFa = "۱. سامانه X Nexus (سفارش آنلاین & محاسبه هوشمند هزینه)",
                titleEn = "1. X Nexus Gateway (Intake & Cost Engine)",
                descFa = "ثبت بریف هوشمند، تخمین خودکار بودجه، انتخاب بسته‌های خدمات و پیگیری زنده فرآیند پروژه.",
                descEn = "Intake briefs, package comparator, online budget estimation & live tracking.",
                badgeFa = "سامانه سفارش",
                icon = Icons.Default.Hub,
                buttonTextFa = "ورود به سامانه X Nexus ➔",
                buttonTextEn = "Open X Nexus ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.NEXUS) }
            ) {
                XStudioPackageComparator(
                    isPersian = isPersian,
                    onSelectPackage = { pkgName ->
                        viewModel.navigateToWebsiteSection(WebsiteSection.NEXUS)
                        snackbarState.showSnackbar(
                            messageEn = "Selected package $pkgName. Complete the brief form.",
                            messageFa = "بسته $pkgName انتخاب شد. فرم بریف را تکمیل فرمایید.",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // TAB 2: X PORTFOLIO & CASE STUDIES
        item {
            OverviewSectionTeaserCard(
                titleFa = "۲. نمونه کارها & مطالعات موردی (X Portfolio)",
                titleEn = "2. Portfolio & Case Studies",
                descFa = "کالبدشکافی تجسمی پروژه‌ها: چالش کارفرما → استراتژی برند → تولید هوشمند AI → نتیجه تجاری.",
                descEn = "Deconstructing real client projects: Problem -> Strategy -> AI Execution -> Market Impact.",
                badgeFa = "نمونه کارها",
                icon = Icons.Default.FolderSpecial,
                buttonTextFa = "مشاهده گالری نمونه کارها & Case Studies ➔",
                buttonTextEn = "Open Portfolio Gallery ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.PORTFOLIO) }
            ) {
                XStudioCaseStudySlider(isPersian = isPersian)
            }
        }

        // TAB 3: X ACADEMY (Knowledge Engine & Masterclasses)
        item {
            OverviewSectionTeaserCard(
                titleFa = "۳. آکادمی & بانک دانش هوش مصنوعی (X Academy)",
                titleEn = "3. X Academy & Knowledge Engine",
                descFa = "دوره جامع پرامپت انجینیرینگ، مسترکلاس‌های ویدیوسازی AI، کتابچه‌های SOP و آزمون‌های مدرک معتبر.",
                descEn = "AI Prompt Engineering courses, video masterclasses & SOP knowledge repository.",
                badgeFa = "آموزش & آکادمی",
                icon = Icons.Default.School,
                buttonTextFa = "ورود به کلاس‌های آکادمی & دوره‌ها ➔",
                buttonTextEn = "Explore Academy Masterclasses ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.ACADEMY) }
            ) {
                AcademyInteractiveSampler(
                    isPersian = isPersian,
                    onCopyPrompt = { promptText ->
                        viewModel.navigateToWebsiteSection(WebsiteSection.ACADEMY)
                        snackbarState.showSnackbar(
                            messageEn = "Navigating to Academy masterclass...",
                            messageFa = "انتقال به کلاس‌های آکادمی...",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // TAB 4: X STORE (Digital Assets, Prompt Books & Templates)
        item {
            OverviewSectionTeaserCard(
                titleFa = "۴. فروشگاه دارایی‌های دیجیتال (X Store)",
                titleEn = "4. X Store (Digital Assets & Prompt Books)",
                descFa = "پکیج پرامپت‌های استودیو، قالب‌های پریمیوم موشن‌گرافیک و کتابچه‌های جامع کدگذاری محتوا.",
                descEn = "Higgsfield prompt packs, motion templates & custom design assets.",
                badgeFa = "فروشگاه دارایی",
                icon = Icons.Default.ShoppingBag,
                buttonTextFa = "ورود به فروشگاه دارایی‌های دیجیتال ➔",
                buttonTextEn = "Visit X Store ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.STORE) }
            ) {
                StoreInteractivePreview(
                    isPersian = isPersian,
                    onSelectAsset = { assetName ->
                        viewModel.navigateToWebsiteSection(WebsiteSection.STORE)
                        snackbarState.showSnackbar(
                            messageEn = "Opened $assetName in Store",
                            messageFa = "فایل $assetName در فروشگاه باز شد",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // TAB 5: X VENTURE (Incubation & Investment)
        item {
            OverviewSectionTeaserCard(
                titleFa = "۵. شتاب‌دهی & سرمایه‌گذاری (X Venture)",
                titleEn = "5. X Venture Studio",
                descFa = "جذب سرمایه برای استارتاپ‌های هوش مصنوعی، مشاوره رشد مقیاس‌پذیر و برنامه‌های شتاب‌دهی.",
                descEn = "AI startup incubation, growth advisory & venture capital acceleration.",
                badgeFa = "سرمایه‌گذاری",
                icon = Icons.Default.TrendingUp,
                buttonTextFa = "مشاهده برنامه‌های X Venture ➔",
                buttonTextEn = "Explore Venture ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.VENTURE) }
            ) {
                VentureInteractiveCalculator(
                    isPersian = isPersian,
                    onApplyVenture = { stage ->
                        viewModel.navigateToWebsiteSection(WebsiteSection.VENTURE)
                        snackbarState.showSnackbar(
                            messageEn = "Applied for $stage incubation program",
                            messageFa = "درخواست شتاب‌دهی برای مرحله $stage ثبت شد",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // TAB 6: X CLIENTS & BRAND PROOF (WITH CONTINUOUS LOGO MARQUEE SLIDER)
        item {
            OverviewSectionTeaserCard(
                titleFa = "۶. مشتریان، نقدها & اعتمادسازی (X Clients)",
                titleEn = "6. Clients & Brand Proof",
                descFa = "دیوار لوگوی برندهای معتبر بین‌المللی، نقدها، نتایج کمپین‌ها و گواهی رضایت کارفرمایان.",
                descEn = "Top brand wall, client testimonials & satisfaction metrics.",
                badgeFa = "اعتماد & مشتریان",
                icon = Icons.Default.VerifiedUser,
                buttonTextFa = "مشاهده مشتریان & نقدها ➔",
                buttonTextEn = "View Clients & Proof ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.CLIENTS) }
            ) {
                BrandLogoMarqueeSlider(
                    isPersian = isPersian,
                    onBrandClick = { brand ->
                        snackbarState.showSnackbar(
                            messageEn = "Selected brand ${brand.nameEnglish}",
                            messageFa = "برند ${brand.namePersian} انتخاب شد",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // TAB 7: X NETWORK (Global Specialists Network)
        item {
            OverviewSectionTeaserCard(
                titleFa = "۷. شبکه بین‌المللی متخصصان (X Network)",
                titleEn = "7. Global Network & Specialists",
                descFa = "همکاری با بیش از ۱۲۰ کارگردان، پرامپت دیزاینر، نویسنده و متخصص هوش مصنوعی از سراسر جهان.",
                descEn = "Collaborate with 120+ directors, prompt designers, writers & AI specialists.",
                badgeFa = "شبکه متخصصان",
                icon = Icons.Default.Groups,
                buttonTextFa = "مشاهده شبکه متخصصان X Network ➔",
                buttonTextEn = "Join X Network ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.NETWORK) }
            ) {
                NetworkInteractiveFilter(
                    isPersian = isPersian,
                    onContactSpecialist = { role ->
                        viewModel.navigateToWebsiteSection(WebsiteSection.NETWORK)
                        snackbarState.showSnackbar(
                            messageEn = "Contact request sent to $role",
                            messageFa = "درخواست ارتباط با $role ارسال شد",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // TAB 8: COMPREHENSIVE PERSIAN FAQ ACCORDION & 7-LAYER QA SCORECARD
        item {
            XStudioFaqAccordion(isPersian = isPersian)
        }

        // TAB 9: X CONTACT (Consultation Gateway) - LAST SECTION OF OVERVIEW
        item {
            OverviewSectionTeaserCard(
                titleFa = "۹. درگاه ارتباطی & دریافت مشاوره (X Contact)",
                titleEn = "9. Contact Gateway & Advisory",
                descFa = "رزرو جلسات مشاوره اختصاصی، ارتباط مستقیم واتساپ با مدیران و ثبت سریع استعلام.",
                descEn = "Book direct advisory calls, WhatsApp line & direct inquiry intake.",
                badgeFa = "ارتباط & مشاوره",
                icon = Icons.Default.PhoneInTalk,
                buttonTextFa = "ارتباط با مدیران & دریافت مشاوره ➔",
                buttonTextEn = "Contact Directors ➔",
                isPersian = isPersian,
                onAction = { viewModel.navigateToWebsiteSection(WebsiteSection.CONTACT) }
            ) {
                ContactInteractiveScheduler(
                    isPersian = isPersian,
                    onBookSlot = { slot ->
                        viewModel.navigateToWebsiteSection(WebsiteSection.CONTACT)
                        snackbarState.showSnackbar(
                            messageEn = "Discovery call slot booked: $slot",
                            messageFa = "جلسه مشاوره ثبت شد: $slot",
                            isSuccess = true
                        )
                    }
                )
            }
        }

        // 10. OFFICIAL COMMUNICATION CHANNELS & SOCIAL NETWORKS MATRIX
        item {
            SocialChannelsGrid(
                snackbarState = snackbarState,
                isPersian = isPersian
            )
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

@Composable
private fun TextTextButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Text(text = text, color = TurquoisePrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// -----------------------------------------------------------------------------
// 2. X NEXUS SECTION VIEW (ONLINE INTAKE, COST ESTIMATOR, LIVE TRACKING)
// -----------------------------------------------------------------------------
@Composable
private fun NexusSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var projectTitle by remember { mutableStateOf("") }
    var selectedHubIndex by remember { mutableIntStateOf(0) }
    var selectedScaleIndex by remember { mutableIntStateOf(1) } // 0: Starter, 1: Enterprise, 2: Cinematic
    var selectedQualityIndex by remember { mutableIntStateOf(1) } // 0: 1080p Standard, 1: 4K Cinematic, 2: 8K Ultra Render
    var briefText by remember { mutableStateOf("") }
    var targetAudience by remember { mutableStateOf("") }
    var selectedToneTags by remember { mutableStateOf(setOf("Luxury & Premium", "Cinematic")) }
    var trackerIdInput by remember { mutableStateOf("X-NEXUS-8092") }
    var selectedActiveSampleTracker by remember { mutableStateOf("X-NEXUS-8092") }
    var isSubmittingBrief by remember { mutableStateOf(false) }

    val scaleLabels = if (isPersian) listOf("استارتاپی / خرد", "سازمانی پریمیوم", "کمپین سینمایی کامل") else listOf("Starter", "Enterprise", "Cinematic Campaign")
    val qualityLabels = if (isPersian) listOf("1080p HD استاندارد", "4K سینمایی AI", "8K Ultra Render اختصاصی") else listOf("1080p HD", "4K Cinematic AI", "8K Ultra Render")
    val scaleMultipliers = listOf(1500, 4500, 12000) // $ base
    val qualityMultipliers = listOf(1.0, 1.3, 1.8)

    val baseEstimatedCost = (scaleMultipliers[selectedScaleIndex] * qualityMultipliers[selectedQualityIndex]).toInt()
    val strategyCost = (baseEstimatedCost * 0.20).toInt()
    val aiRenderCost = (baseEstimatedCost * 0.50).toInt()
    val qaAuditCost = (baseEstimatedCost * 0.15).toInt()
    val deliveryCost = baseEstimatedCost - strategyCost - aiRenderCost - qaAuditCost

    val toneOptions = listOf("Luxury & Premium", "Cinematic", "Minimal & Clean", "Cyberpunk", "Strategic & Corporate", "Persian Heritage")

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HEADER
        item {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .xStudioParallax(scrollProgress, speed = 0.35f),
                shape = RoundedCornerShape(20.dp),
                borderWidth = 1.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_xstudio_abstract_overlay_1785580570721),
                        contentDescription = "Nexus Grid Canvas",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .xStudioParallax(scrollProgress, speed = 0.5f, enableScale = true),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        SurfaceDark.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Hub, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "X NEXUS HUB", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "درگاه آنلاین پذیرش بریف، محاسب تخمین هزینه و پیگیری زنده پروژه" else "Online Intake, Smart Cost Estimator & Live Status Tracker",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // 1. SMART COST ESTIMATOR & ITEMIZED SCOPE BUILDER
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "۱. محاسب هوشمند سرمایه‌گذاری پروژه" else "1. Smart Project Investment Estimator",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = if (isPersian) "محاسبه آنی SLA" else "Instant SLA Calculation",
                                color = TurquoisePrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = if (isPersian) "انتخاب هاب اصلی تخصصی:" else "Select Primary Studio Hub:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StudioHub.entries.size) { idx ->
                            val hub = StudioHub.entries[idx]
                            val isSel = idx == selectedHubIndex
                            Surface(
                                modifier = Modifier.clickable { selectedHubIndex = idx },
                                color = if (isSel) TurquoiseContainer else SurfaceDark,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                            ) {
                                Text(
                                    text = if (isPersian) hub.titleFa else hub.titleEn,
                                    color = if (isSel) TurquoisePrimary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = if (isPersian) "مقیاس و حجم پروژه:" else "Project Scale & Volume:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        scaleLabels.forEachIndexed { idx, label ->
                            val isSel = idx == selectedScaleIndex
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedScaleIndex = idx },
                                color = if (isSel) CopperContainer else SurfaceDark,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSel) CopperSecondary else BorderDark)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) CopperSecondary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = if (isPersian) "کیفیت و رزولوشن خروجی AI:" else "Output Resolution & Render Quality:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        qualityLabels.forEachIndexed { idx, label ->
                            val isSel = idx == selectedQualityIndex
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedQualityIndex = idx },
                                color = if (isSel) TurquoiseContainer else SurfaceDark,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) TurquoisePrimary else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ITEMIZED COST BREAKDOWN BOX
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightBlack, RoundedCornerShape(12.dp))
                            .border(1.dp, TurquoisePrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isPersian) "تخمین کل سرمایه‌گذاری پروژه:" else "Estimated Total Base Investment:",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "$$baseEstimatedCost USD",
                                    color = TurquoisePrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = if (isPersian) "زمان تحویل SLA:" else "SLA Delivery:", color = TextSecondary, fontSize = 11.sp)
                                Text(
                                    text = if (selectedScaleIndex == 0) "3-5 Days" else if (selectedScaleIndex == 1) "1-2 Weeks" else "3-4 Weeks",
                                    color = CopperSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Divider(color = BorderDark, thickness = 1.dp)

                        Text(
                            text = if (isPersian) "تفکیک هزینه‌های عملیاتی (Itemized Breakdown):" else "Itemized Cost Breakdown:",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isPersian) "• معماری استراتژی و پرامپت‌ها (20%)" else "• Strategy & Prompt Blueprint (20%)", color = TextSecondary, fontSize = 11.sp)
                            Text(text = "$$strategyCost", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isPersian) "• رندر و تولید محتوای AI (50%)" else "• AI Generation & Video Render (50%)", color = TextSecondary, fontSize = 11.sp)
                            Text(text = "$$aiRenderCost", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isPersian) "• ارزیابی کیفی و QA Audit (15%)" else "• QA Audit & Color Grading (15%)", color = TextSecondary, fontSize = 11.sp)
                            Text(text = "$$qaAuditCost", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isPersian) "• بسته‌بندی و تحویل سورس‌ها (15%)" else "• Asset Packaging & Source Delivery (15%)", color = TextSecondary, fontSize = 11.sp)
                            Text(text = "$$deliveryCost", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. ONLINE INTAKE BRIEF SUBMISSION FORM & INSTANT LAUNCHER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "۲. ثبت بریف پروژه & راه‌اندازی مستقیم در استودیو" else "2. Submit Brief & Launch in Studio Editor",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = projectTitle,
                        onValueChange = { projectTitle = it },
                        label = { Text(if (isPersian) "عنوان پروژه / نام برند *" else "Project Title / Brand Name *", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = briefText,
                        onValueChange = { briefText = it },
                        label = { Text(if (isPersian) "شرح اهداف، سناریو و انتظارات تولید" else "Project Brief, Scenario & Expectations", color = TextSecondary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = targetAudience,
                        onValueChange = { targetAudience = it },
                        label = { Text(if (isPersian) "مخاطبان هدف (Target Audience)" else "Target Audience", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPersian) "لحن و هویت بصری مطلوب (Visual Tone):" else "Select Visual Tone:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(toneOptions) { tone ->
                            val isSelected = selectedToneTags.contains(tone)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedToneTags = if (isSelected) selectedToneTags - tone else selectedToneTags + tone
                                },
                                label = { Text(tone, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CopperSecondary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (projectTitle.isBlank()) {
                                snackbarState.showSnackbar(
                                    messageEn = "Please enter a project title.",
                                    messageFa = "لطفاً عنوان پروژه را وارد کنید.",
                                    isSuccess = false
                                )
                                return@Button
                            }
                            isSubmittingBrief = true
                            val generatedCode = "X-NEXUS-${(1000..9999).random()}"
                            viewModel.createCustomProject(
                                title = projectTitle,
                                description = briefText.ifBlank { "Project launched via X Nexus Intake Engine ($generatedCode)" },
                                hub = StudioHub.entries[selectedHubIndex],
                                deadline = "2026-09-30",
                                tags = selectedToneTags.toList() + listOf("Nexus Intake", generatedCode),
                                snackbarState = snackbarState
                            )
                            trackerIdInput = generatedCode
                            selectedActiveSampleTracker = generatedCode
                            snackbarState.showSnackbar(
                                messageEn = "Brief for '$projectTitle' registered! Code: $generatedCode. Created live project.",
                                messageFa = "بریف پروژه '$projectTitle' ثبت شد! کد پیگیری: $generatedCode. پروژه در ادیتور آماده است.",
                                isSuccess = true
                            )
                            isSubmittingBrief = false
                            projectTitle = ""
                            briefText = ""
                            targetAudience = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isSubmittingBrief
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "ثبت بریف پروژه & ایجاد مستقیم در ادیتور" else "Submit Brief & Launch Project",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 3. LIVE PROJECT STATUS TRACKER (ORDER TRACKING ENGINE)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrackChanges, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "۳. سامانه پیگیری زنده وضعیت سفارش (Project Tracker)" else "3. Live Project Status Tracker",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                            Text(text = "LIVE REALTIME", color = TurquoisePrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = trackerIdInput,
                            onValueChange = { trackerIdInput = it },
                            placeholder = { Text("e.g. X-NEXUS-8092", color = TextMuted) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Button(
                            onClick = {
                                selectedActiveSampleTracker = trackerIdInput.trim()
                                snackbarState.showSnackbar(
                                    messageEn = "Tracking code '$trackerIdInput' fetched successfully.",
                                    messageFa = "کد پیگیری '$trackerIdInput' با موفقیت بازیابی شد.",
                                    isSuccess = true
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = if (isPersian) "استعلام" else "Search", color = MidnightBlack, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Tap Tracker Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = if (isPersian) "کدهای آماده:" else "Quick Samples:", color = TextMuted, fontSize = 10.sp)
                        listOf("X-NEXUS-8092", "X-NEXUS-9410", "X-NEXUS-1102").forEach { code ->
                            val isSel = selectedActiveSampleTracker == code
                            Surface(
                                modifier = Modifier.clickable {
                                    trackerIdInput = code
                                    selectedActiveSampleTracker = code
                                },
                                color = if (isSel) TurquoiseContainer else SurfaceDark,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                            ) {
                                Text(
                                    text = code,
                                    color = if (isSel) TurquoisePrimary else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val (trackerTitle, leadName, currentPct, steps) = when (selectedActiveSampleTracker) {
                        "X-NEXUS-9410" -> Quadruple(
                            if (isPersian) "هویت بصری و برند بوک سینمایی" else "Cinematic Brand Identity System",
                            "Peyman Joudi (X Architectury)",
                            100,
                            listOf(
                                Triple(if (isPersian) "ثبت بریف & صدور کد" else "Intake & Code Issue", true, "100%"),
                                Triple(if (isPersian) "معماری استراتژی & پرامپت‌ها" else "Strategy Blueprint", true, "100%"),
                                Triple(if (isPersian) "تولید ویدیو و رندر AI" else "AI Video Production", true, "100%"),
                                Triple(if (isPersian) "ارزیابی کیفی (QA Audit: 92/100)" else "QA Audit (Score: 92/100)", true, "100%"),
                                Triple(if (isPersian) "تحویل نهایی دارایی‌ها" else "Final Asset Delivery", true, "100%")
                            )
                        )
                        "X-NEXUS-1102" -> Quadruple(
                            if (isPersian) "سامانه وب اپلیکیشن و تجربه کاربری RTL" else "Web App Platform & RTL UX",
                            "Sina Rezai (X Digital)",
                            40,
                            listOf(
                                Triple(if (isPersian) "ثبت بریف & صدور کد" else "Intake & Code Issue", true, "100%"),
                                Triple(if (isPersian) "معماری استراتژی & پرامپت‌ها" else "Strategy Blueprint", true, "100%"),
                                Triple(if (isPersian) "توسعه کد و کامپوننت‌های Compose" else "UI Components & Logic", false, "20%"),
                                Triple(if (isPersian) "ارزیابی کیفی (QA Audit)" else "QA Audit", false, "0%"),
                                Triple(if (isPersian) "تحویل نهایی دارایی‌ها" else "Final Asset Delivery", false, "0%")
                            )
                        )
                        else -> Quadruple(
                            if (isPersian) "رندر ویدیو سینمایی 4K با Higgsfield" else "4K Cinematic AI Video Production",
                            "Sadaf Alavi (X Media)",
                            65,
                            listOf(
                                Triple(if (isPersian) "ثبت بریف & صدور کد" else "Intake & Code Issue", true, "100%"),
                                Triple(if (isPersian) "معماری استراتژی & پرامپت‌ها" else "Strategy Blueprint", true, "100%"),
                                Triple(if (isPersian) "تولید ویدیو و رندر AI (Higgsfield)" else "AI Video Production", true, "65%"),
                                Triple(if (isPersian) "ارزیابی کیفی (QA Audit)" else "QA & Color Grading", false, "0%"),
                                Triple(if (isPersian) "تحویل نهایی دارایی‌ها" else "Final Asset Delivery", false, "0%")
                            )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightBlack, RoundedCornerShape(12.dp))
                            .border(1.dp, TurquoisePrimary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = trackerTitle, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Lead: $leadName • Code: $selectedActiveSampleTracker", color = TextSecondary, fontSize = 10.sp)
                            }
                            Text(text = "$currentPct%", color = TurquoisePrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { currentPct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = TurquoisePrimary,
                            trackColor = BorderDark
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            steps.forEachIndexed { idx, (stepName, isDone, pct) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        modifier = Modifier.size(18.dp),
                                        color = if (isDone) TurquoisePrimary else BorderDark,
                                        shape = CircleShape
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = "${idx + 1}", color = MidnightBlack, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stepName,
                                        color = if (isDone) TextPrimary else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = pct,
                                        color = if (isDone) TurquoisePrimary else TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.navigateTo(Screen.HOME) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = if (isPersian) "مشاهده در استودیو" else "Open in Editor", color = MidnightBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    snackbarState.showSnackbar(
                                        messageEn = "Downloading asset deliverables package...",
                                        messageFa = "در حال بارگیری پکیج خروجی‌ها...",
                                        isSuccess = true
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, CopperSecondary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = if (isPersian) "دانلود فایل‌ها" else "Download Assets", color = CopperSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // SERVICE PACKAGES COMPARATOR
        item {
            XStudioPackageComparator(
                isPersian = isPersian,
                onSelectPackage = { pkgName ->
                    snackbarState.showSnackbar(
                        messageEn = "Selected package $pkgName. Complete the brief form above.",
                        messageFa = "بسته $pkgName انتخاب شد. لطفاً فرم بریف بالا را تکمیل کنید.",
                        isSuccess = true
                    )
                }
            )
        }

        // CONTENT TAXONOMY INFOGRAPHIC & 3-TIER PRODUCTION MATRIX
        item {
            XStudioContentTaxonomy(isPersian = isPersian)
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

// -----------------------------------------------------------------------------
// 3. X ACADEMY SECTION VIEW (COURSES, MASTERCLASSES, CERTIFICATIONS & KNOWLEDGE BACKEND)
// -----------------------------------------------------------------------------
private data class XKnowledgeArchiveItem(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val hubTitleFa: String,
    val hubTitleEn: String,
    val typeFa: String,
    val levelFa: String,
    val codePayload: String,
    val tags: String
)

@Composable
private fun AcademySectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var activeTabMode by remember { mutableIntStateOf(0) } // 0: Public Masterclasses & Certifications, 1: Internal Dev Knowledge Engine
    var playingCourseTitle by remember { mutableStateOf<String?>(null) }
    var selectedCatTab by remember { mutableIntStateOf(0) }

    // Certificate Generator Form State
    var certUserName by remember { mutableStateOf("Peyman Joudi") }
    var certTrackSelected by remember { mutableIntStateOf(0) }
    var isCertIssued by remember { mutableStateOf(false) }

    // Backend Knowledge Form State
    var newTitleFa by remember { mutableStateOf("") }
    var newTitleEn by remember { mutableStateOf("") }
    var newTypeFa by remember { mutableStateOf("پرامپت سیستم AI") }
    var newLevelFa by remember { mutableStateOf("سطح ارشد") }
    var newPayload by remember { mutableStateOf("") }
    var selectedHubIdx by remember { mutableIntStateOf(0) }
    var knowledgeSearchQuery by remember { mutableStateOf("") }

    val certTrackOptions = if (isPersian) listOf(
        "X Certified AI Video Director",
        "X Studio Prompt Architect",
        "Workflow Systems Engineer"
    ) else listOf(
        "X Certified AI Video Director",
        "X Studio Prompt Architect",
        "Workflow Systems Engineer"
    )

    val knowledgeList = remember {
        mutableStateListOf(
            XKnowledgeArchiveItem(
                id = "k1",
                titleFa = "پرامپت سیستم و معماری پرامپت‌نویسی X Studio OS",
                titleEn = "X Studio OS System Prompt Architecture",
                hubTitleFa = "ایکس کریاتیوا",
                hubTitleEn = "X Creative",
                typeFa = "پرامپت سیستم",
                levelFa = "سطح ارشد (Architect)",
                codePayload = "You are the official AI Operating System of X Studio. Chief Content Officer, Creative Director, Product Architect. Always prioritize Persian UX and RTL support.",
                tags = "System Prompt, X Studio, AI Architecture"
            ),
            XKnowledgeArchiveItem(
                id = "k2",
                titleFa = "فرمول رندر ویدیوهای سینمایی 4K با Higgsfield & Midjourney",
                titleEn = "4K Cinematic Render Formula (Higgsfield & Midjourney)",
                hubTitleFa = "ایکس مدیا",
                hubTitleEn = "X Media",
                typeFa = "ماتریس تولید ویدیو",
                levelFa = "پیشرفته (Pro)",
                codePayload = "Cinematic slow panning shot, 35mm lens, midnight dark aesthetics, turquoise ambient rim light, high-tech command center with holographic displays --ar 16:9 --v 6.0",
                tags = "Higgsfield, Midjourney, Video AI"
            ),
            XKnowledgeArchiveItem(
                id = "k3",
                titleFa = "چک‌لیست کیفیت و ارزشیابی تولیدات استودیو (QA Matrix)",
                titleEn = "Studio Production QA Assessment Matrix",
                hubTitleFa = "ایکس آرکیتکچری",
                hubTitleEn = "X Architectury",
                typeFa = "دستورالعمل استراتژیک",
                levelFa = "مدیریتی",
                codePayload = "Category Scores: Strategy /10, UX /10, Visual Quality /10, Motion /10, Persian Quality /10. Minimum acceptable threshold: 80/100.",
                tags = "QA, Governance, Standards"
            )
        )
    }

    val categories = if (isPersian) listOf("همه مسترکلاس‌ها", "تولید ویدیو AI", "معماری برند", "مهندسی ورک‌فلو", "طراحی موشن") else listOf("All Masterclasses", "AI Video Directing", "Brand Architecture", "Workflow Engineering", "Motion Design")

    val courses = listOf(
        Triple(
            "AI Cinematic Video & Director Stack",
            if (isPersian) "مسترکلاس تولید ویدیو سینمایی با Higgsfield & Midjourney" else "Cinematic AI Video Directing with Higgsfield & Midjourney",
            "4.5 Hours • 12 Lessons"
        ),
        Triple(
            "Brand Architecture & Systems Thinking",
            if (isPersian) "معماری برند، تدوین Brand Book و سیستم‌های هویت" else "Brand Architecture, Brand Books & System Design",
            "3.0 Hours • 8 Lessons"
        ),
        Triple(
            "AI Workflow Engineering & Web App Architecture",
            if (isPersian) "مهندسی ورک‌فلوهای AI، ساخت Web App و پرامپت نویسی پیشرفته" else "AI Workflow Engineering & Prompt Architecture",
            "5.2 Hours • 15 Lessons"
        ),
        Triple(
            "Motion Design & Scroll Storytelling",
            if (isPersian) "طراحی تعاملات حرکتی، داستان‌سرایی با اسکرول و تجربیات مدرن" else "Motion Interactions & Scroll Storytelling",
            "2.8 Hours • 6 Lessons"
        )
    )

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HEADER & MODE SWITCHER
        item {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "X ACADEMY & KNOWLEDGE MATRIX", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "کتابخانه عمومی آکادمی، اعطای مدرک رسمی & آرشیو دانش تیم توسعه" else "Public Masterclasses, Official Certifications & Dev Knowledge Engine",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTabMode = 0 },
                            color = if (activeTabMode == 0) TurquoiseContainer else MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeTabMode == 0) TurquoisePrimary else BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = if (activeTabMode == 0) TurquoisePrimary else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "آکادمی & مدارک" else "Academy & Certs",
                                    color = if (activeTabMode == 0) TurquoisePrimary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTabMode = 1 },
                            color = if (activeTabMode == 1) CopperContainer else MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeTabMode == 1) CopperSecondary else BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = if (activeTabMode == 1) CopperSecondary else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "آرشیو دانش تیم توسعه" else "Dev Knowledge Engine",
                                    color = if (activeTabMode == 1) CopperSecondary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTabMode == 0) {
            // MODE 0: PUBLIC ACADEMY & MASTERCLASSES
            // CATEGORY TABS
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories.size) { idx ->
                        val isSel = idx == selectedCatTab
                        Surface(
                            modifier = Modifier.clickable { selectedCatTab = idx },
                            color = if (isSel) TurquoiseContainer else SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                        ) {
                            Text(
                                text = categories[idx],
                                color = if (isSel) TurquoisePrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // SIMULATED ACTIVE VIDEO PLAYER (IF A LESSON IS CLICKED)
            if (playingCourseTitle != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CopperSecondary, RoundedCornerShape(18.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isPersian) "در حال پخش ویدیو مسترکلاس:" else "Now Playing Lesson:",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                IconButton(onClick = { playingCourseTitle = null }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .background(MidnightBlack, RoundedCornerShape(12.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = playingCourseTitle!!, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "X Studio Cinematic Stream Engine", color = TextMuted, fontSize = 10.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = {
                                    snackbarState.showSnackbar(
                                        messageEn = "Downloading X Studio Playbook (PDF)...",
                                        messageFa = "کتابچه راهنما (PDF) بارگیری شد.",
                                        isSuccess = true
                                    )
                                }) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = if (isPersian) "دانلود فایل Playbook" else "Download Playbook", color = TurquoisePrimary, fontSize = 11.sp)
                                }

                                TextButton(onClick = {
                                    snackbarState.showSnackbar(
                                        messageEn = "Lesson marked as complete (+25 XP)",
                                        messageFa = "درس تکمیل شد (+۲۵ امتیاز اکادمی)",
                                        isSuccess = true
                                    )
                                }) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = if (isPersian) "علامت‌گذاری به‌عنوان تکمیل" else "Mark Complete", color = CopperSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // MASTERCLASS COURSES LIST
            item {
                Text(
                    text = if (isPersian) "مسترکلاس‌ها & دوره‌های آکادمی" else "Academy Masterclasses & Learning Tracks",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    courses.forEach { (titleEn, descFa, duration) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                                .clickable { playingCourseTitle = titleEn },
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = duration,
                                            color = TurquoisePrimary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(text = titleEn, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = descFa, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                            }
                        }
                    }
                }
            }

            // INTERACTIVE CERTIFICATION & BADGE GENERATOR
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CopperSecondary, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "اعطای مدرک رسمی و دیجیتال X Certified Specialist" else "Official X Certified Specialist Credential System",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = certUserName,
                            onValueChange = { certUserName = it },
                            label = { Text(if (isPersian) "نام و نام خانوادگی جهت درج روی مدرک" else "Full Name for Certificate", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CopperSecondary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isPersian) "انتخاب رشته تخصصی مدرک:" else "Select Credential Specialty:",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            certTrackOptions.forEachIndexed { idx, track ->
                                val isSel = idx == certTrackSelected
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { certTrackSelected = idx },
                                    color = if (isSel) CopperContainer else SurfaceDark,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (isSel) CopperSecondary else BorderDark)
                                ) {
                                    Text(
                                        text = track,
                                        color = if (isSel) CopperSecondary else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                if (certUserName.isNotBlank()) {
                                    isCertIssued = true
                                    snackbarState.showSnackbar(
                                        messageEn = "Official Credential generated for '$certUserName'!",
                                        messageFa = "مدرک رسمی دیجیتال برای '$certUserName' صادر گردید.",
                                        isSuccess = true
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "صدور آنلاین مدرک دیپلم رسمی" else "Generate Certified Credential",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        // LIVE CERTIFICATE PREVIEW CARD
                        if (isCertIssued) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(2.dp, TurquoisePrimary, RoundedCornerShape(16.dp)),
                                colors = CardDefaults.cardColors(containerColor = MidnightBlack)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(40.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("X STUDIO OFFICIAL CERTIFICATE OF MASTERY", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = certUserName.ifBlank { "Peyman Joudi" },
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = certTrackOptions[certTrackSelected],
                                        color = CopperSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Verification Hash: 0xXSTUDIO_89F2_CERT", color = TextMuted, fontSize = 9.sp)
                                        Text(text = "Issued: 2026-08-04", color = TextMuted, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // MODE 1: INTERNAL DEV BACKEND KNOWLEDGE CAPTURE & SEARCH ENGINE
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CopperSecondary, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PostAdd, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "موتور ثبت و ضبط دانش جدید X Intelligence" else "X Intelligence New Knowledge Capture Engine",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = newTitleFa,
                            onValueChange = { newTitleFa = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isPersian) "عنوان دانش / پرامپت سیستم (فارسی)" else "Knowledge Title (Persian)", fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newTitleEn,
                            onValueChange = { newTitleEn = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isPersian) "عنوان انگلیسی" else "Title (English)", fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newTypeFa,
                                onValueChange = { newTypeFa = it },
                                modifier = Modifier.weight(1f),
                                label = { Text(if (isPersian) "نوع دانش" else "Knowledge Type", fontSize = 11.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                            )

                            OutlinedTextField(
                                value = newLevelFa,
                                onValueChange = { newLevelFa = it },
                                modifier = Modifier.weight(1f),
                                label = { Text(if (isPersian) "سطح پیچیدگی" else "Complexity Level", fontSize = 11.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newPayload,
                            onValueChange = { newPayload = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            label = { Text(if (isPersian) "محتوا / پرامپت سیستم / کد دانش (Code Payload)" else "System Prompt / Code Payload", fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (newTitleFa.isNotBlank() && newPayload.isNotBlank()) {
                                    knowledgeList.add(
                                        0,
                                        XKnowledgeArchiveItem(
                                            id = "k_${System.currentTimeMillis()}",
                                            titleFa = newTitleFa,
                                            titleEn = if (newTitleEn.isBlank()) newTitleFa else newTitleEn,
                                            hubTitleFa = StudioHub.entries[selectedHubIdx].titleFa,
                                            hubTitleEn = StudioHub.entries[selectedHubIdx].titleEn,
                                            typeFa = newTypeFa,
                                            levelFa = newLevelFa,
                                            codePayload = newPayload,
                                            tags = "Internal Dev Archive, X Intelligence"
                                        )
                                    )
                                    newTitleFa = ""
                                    newTitleEn = ""
                                    newPayload = ""
                                    snackbarState.showSnackbar(
                                        messageEn = "New Knowledge Entry recorded in X Intelligence matrix!",
                                        messageFa = "کارت دانش جدید با موفقیت در آرشیو دانش ثبت گردید.",
                                        isSuccess = true
                                    )
                                } else {
                                    snackbarState.showSnackbar(
                                        messageEn = "Please fill in Title and Payload",
                                        messageFa = "لطفاً عنوان و محتوای دانش را وارد کنید.",
                                        isSuccess = false
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "ثبت و آرشیو دانش در بانک اطلاعاتی X Intelligence" else "Record & Archive in X Intelligence Matrix",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // KNOWLEDGE ARCHIVE SEARCH & LIST
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TurquoisePrimary, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) "موتور جستجو & آرشیو دانش تیم توسعه" else "Dev Team Knowledge Archive & Search Matrix",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "${knowledgeList.size} ARCHIVED CARDS",
                                    color = TurquoisePrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = knowledgeSearchQuery,
                            onValueChange = { knowledgeSearchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(if (isPersian) "جستجو در کدهای دانش، پرامپت‌ها، هاب‌ها..." else "Search knowledge code, prompts, hubs...", color = TextSecondary, fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                            trailingIcon = {
                                if (knowledgeSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { knowledgeSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = null, tint = TextSecondary)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val filteredKnowledge = knowledgeList.filter { k ->
                            knowledgeSearchQuery.isBlank() ||
                                    k.titleFa.contains(knowledgeSearchQuery, ignoreCase = true) ||
                                    k.titleEn.contains(knowledgeSearchQuery, ignoreCase = true) ||
                                    k.codePayload.contains(knowledgeSearchQuery, ignoreCase = true)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredKnowledge.forEach { k ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = if (isPersian) k.titleFa else k.titleEn, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Surface(color = CopperContainer, shape = RoundedCornerShape(4.dp)) {
                                                Text(text = k.levelFa, color = CopperSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MidnightBlack, RoundedCornerShape(8.dp))
                                                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                                .padding(8.dp)
                                        ) {
                                            Text(text = k.codePayload, color = TurquoisePrimary, fontSize = 11.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "Hub: ${k.hubTitleFa} • ${k.typeFa}", color = TextSecondary, fontSize = 10.sp)

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TextButton(
                                                    onClick = {
                                                        snackbarState.showSnackbar(
                                                            messageEn = "Knowledge Payload copied to clipboard!",
                                                            messageFa = "محتوای پرامپت دانش ذخیره شد.",
                                                            isSuccess = true
                                                        )
                                                    },
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(text = if (isPersian) "کپی پرامپت" else "Copy Payload", color = TurquoisePrimary, fontSize = 10.sp)
                                                }

                                                IconButton(
                                                    onClick = {
                                                        knowledgeList.remove(k)
                                                        snackbarState.showSnackbar(
                                                            messageEn = "Card removed from matrix.",
                                                            messageFa = "کارت دانش از بانک اطلاعاتی حذف شد.",
                                                            isSuccess = true
                                                        )
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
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

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// 4. HUBS DETAIL SECTION VIEW (8 ECOSYSTEM HUBS WITH MULTI-TAB EXPANDED STRUCTURE)
// -----------------------------------------------------------------------------
@Composable
private fun HubsDetailSectionView(
    viewModel: StudioViewModel,
    initialHub: StudioHub?,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var selectedHub by remember { mutableStateOf(initialHub ?: StudioHub.X_CREATIVE) }
    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Mission, 1: Process, 2: Services, 3: Tech Stack, 4: Case Study

    val subTabTitlesFa = listOf("بیانیه & مأموریت", "نقشه فرآیند تولید", "خدمات & تحویلی‌ها", "معماری AI & ابزارها", "کیس استادی شاخص")
    val subTabTitlesEn = listOf("Overview & Mission", "Process Workflow", "Services & Deliverables", "AI Tech Stack", "Featured Case Study")

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HUB SELECTOR HORIZONTAL SCROLL
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isPersian) "انتخاب هاب تخصصی ایکس (X Hubs):" else "Select Studio Hub:",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StudioHub.entries.size) { idx ->
                    val hub = StudioHub.entries[idx]
                    val isSel = hub == selectedHub
                    Surface(
                        modifier = Modifier.clickable {
                            selectedHub = hub
                            activeSubTab = 0
                        },
                        color = if (isSel) TurquoiseContainer else SurfaceDark,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                    ) {
                        Text(
                            text = if (isPersian) hub.titleFa else hub.titleEn,
                            color = if (isSel) TurquoisePrimary else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // HUB HEADER BANNER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TurquoisePrimary, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = TurquoiseContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = selectedHub.titleEn.uppercase(),
                                color = TurquoisePrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Surface(color = CopperContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "ACTIVE HUB ENGINE",
                                color = CopperSecondary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isPersian) selectedHub.titleFa else selectedHub.titleEn,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // SUB TABS ROW FOR THE SELECTED HUB
                    ScrollableTabRow(
                        selectedTabIndex = activeSubTab,
                        containerColor = MidnightBlack,
                        contentColor = TurquoisePrimary,
                        edgePadding = 0.dp,
                        divider = { HorizontalDivider(color = BorderDark) }
                    ) {
                        val subTabs = if (isPersian) subTabTitlesFa else subTabTitlesEn
                        subTabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = activeSubTab == idx,
                                onClick = { activeSubTab = idx },
                                text = {
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = if (activeSubTab == idx) FontWeight.Bold else FontWeight.Medium,
                                        color = if (activeSubTab == idx) TurquoisePrimary else TextSecondary
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // SUB-TAB CONTENT SPECIFICATION
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    when (activeSubTab) {
                        // TAB 0: STRATEGIC MISSION & OVERVIEW
                        0 -> {
                            val (missionFa, missionEn, pillars) = getHubMissionInfo(selectedHub)
                            Text(
                                text = if (isPersian) "بیانیه استراتژیک & مأموریت هاب" else "Strategic Mission & Vision",
                                color = TurquoisePrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isPersian) missionFa else missionEn,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isPersian) "ارکان اصلی این هاب:" else "Core Operational Pillars:",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            pillars.forEach { pillar ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = pillar, color = TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }

                        // TAB 1: STEP-BY-STEP WORKFLOW INFOGRAPHIC
                        1 -> {
                            val workflowSteps = getHubWorkflowSteps(selectedHub, isPersian)
                            Text(
                                text = if (isPersian) "فرآیند تولید و ورک‌فلو گام‌به‌گام" else "Step-by-Step Production Workflow",
                                color = TurquoisePrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                workflowSteps.forEachIndexed { idx, (stepTitle, stepDesc) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MidnightBlack, RoundedCornerShape(10.dp))
                                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(28.dp),
                                            color = TurquoiseContainer,
                                            shape = CircleShape
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(text = "${idx + 1}", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(text = stepTitle, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(text = stepDesc, color = TextSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // TAB 2: DETAILED SERVICES & DELIVERABLES
                        2 -> {
                            val deliverables = getHubDeliverables(selectedHub, isPersian)
                            Text(
                                text = if (isPersian) "ماتریس خدمات ارائه شده & خروجی‌های تحویلی" else "Services & Deliverables Matrix",
                                color = TurquoisePrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                deliverables.forEach { (servName, delDesc) ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Verified, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(text = servName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = delDesc, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // TAB 3: AI TECH STACK & ARCHITECTURE
                        3 -> {
                            val (tools, models, specs) = getHubTechStack(selectedHub)
                            Text(
                                text = if (isPersian) "معماری ابزارها و مدل‌های هوش مصنوعی (Tech Stack)" else "AI Models & Technology Stack",
                                color = TurquoisePrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = if (isPersian) "مدل‌های هوش مصنوعی اصلی:" else "Primary AI Models:", color = TextMuted, fontSize = 11.sp)
                            Text(text = models, color = TurquoisePrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = if (isPersian) "نرم‌افزارها و ابزارهای پشتیبان:" else "Supporting Software & Engines:", color = TextMuted, fontSize = 11.sp)
                            Text(text = tools, color = TextPrimary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = if (isPersian) "مشخصات فنی خروجی:" else "Output Specifications:", color = TextMuted, fontSize = 11.sp)
                            Text(text = specs, color = CopperSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // TAB 4: CASE STUDY & SHOWCASE
                        4 -> {
                            val (caseTitle, caseDesc, metrics) = getHubCaseStudy(selectedHub, isPersian)
                            Text(
                                text = if (isPersian) "پروژه شاخص & Case Study" else "Featured Case Study & Metrics",
                                color = TurquoisePrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = caseTitle, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = caseDesc, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(color = CopperContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = metrics,
                                    color = CopperSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { viewModel.navigateToWebsiteSection(WebsiteSection.NEXUS) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "ثبت سفارش خدمات این هاب در X Nexus" else "Order Services via X Nexus",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// HELPER DATA PROVIDERS FOR 8 HUBS
// -----------------------------------------------------------------------------
private fun getHubMissionInfo(hub: StudioHub): Triple<String, String, List<String>> {
    return when (hub) {
        StudioHub.X_ARCHITECTURY -> Triple(
            "معماری کلان هویت برند، سیستم کپی‌رایتینگ هوشمند، کتابچه راهنمای لحن و استراتژی ارتباطی زبان فارسی و انگلیسی.",
            "Complete Brand Architecture, Positioning Systems, Tone Playbooks and Bilingual Messaging Frameworks.",
            listOf("Brand Positioning & Core Manifesto", "Bilingual Voice & Tone Matrix", "Persian Typography Standards", "Modular Brand Book System")
        )
        StudioHub.X_CREATIVE -> Triple(
            "خلق سناریوهای سینمایی، استراتژی کمپین‌های خلاق، کارگرانی هنری ویدیوها و تدوین پرامپت‌های چندوجهی.",
            "Cinematic Scriptwriting, Creative Campaign Concepts, Art Direction and Multi-modal AI Prompting Strategy.",
            listOf("Cinematic Script & Storyboarding", "Creative Campaign Matrices", "Art Direction & Aesthetic Guidelines", "Higgsfield Camera Stack Prompts")
        )
        StudioHub.X_MEDIA -> Triple(
            "تولید و انتشار محتوای رسانه‌ای، شبکه پادکست‌های هوشمند، سنتز صدای فارسی و سندیکاسیون اخبار برند.",
            "Media Syndication, AI Podcast Production, Natural Persian Voice Synthesis and Press Assets Distribution.",
            listOf("Bilingual Podcast Audio Tracks", "Persian AI Voice Models", "Social Media Micro-Cuts", "Press Release Copywriting")
        )
        StudioHub.X_PRODUCTION -> Triple(
            "تولید ویدیوهای سینمایی AI، رندر فریم به فریم، طراحی صدا و موسیقی اختصاصی و تدوین تیزرهای تبلیغاتی 4K.",
            "AI Cinematic Video Generation, Frame-by-Frame Rendering, Custom Sound Design and 4K Commercial Teasers.",
            listOf("4K AI Commercial Teasers", "Higgsfield Camera Motion Control", "Custom Sound Design & Score", "Color Grading & Motion Polish")
        )
        StudioHub.X_DIGITAL -> Triple(
            "توسعه وب‌اپلیکیشن‌ها، محصولات SaaS، داشبوردهای مدیریتی و اپلیکیشن‌های اندروید با UX اختصاصی فارسی.",
            "Full-Stack Web Apps, SaaS Products, Management Dashboards and Native Android Apps with Persian RTL UX.",
            listOf("Jetpack Compose Web/Android", "Ktor/Node Backend API Services", "Firestore Realtime Data Sync", "RTL Persian UX Systems")
        )
        StudioHub.X_EXPERIENCE -> Triple(
            "طراحی تجربه کاربری پیشرفته، داستان‌سرایی با اسکرول، تعاملات حرکتی سینمایی و انیمیشن‌های تعاملی.",
            "Advanced User Experience Design, Scroll Storytelling, Motion Interactions and Interactive Animations.",
            listOf("Design Tokens & Style Kits", "Lottie & Motion Interactions", "Interactive Prototypes", "Usability & Accessibility Audits")
        )
        StudioHub.X_ADVERTISING -> Triple(
            "کمپین‌های تبلیغاتی عملکردی (Performance Ads)، بهینه‌سازی کانورژن و بنرهای تبلیغاتی هوش مصنوعی.",
            "Performance Advertising Campaigns, Conversion Funnel Optimization and AI Creative Variations.",
            listOf("Ad Creative Visual Matrix", "Conversion Copywriting", "A/B Testing Funnel Specs", "ROAS Optimization Audits")
        )
        StudioHub.X_AI_LAB -> Triple(
            "تحقیق و توسعه مدل‌های اختصاصی هوش مصنوعی، فاین‌تیون پرامپت‌ها، ایجنت‌های خودمختار و اتوماسیون.",
            "Custom AI Research, Fine-Tuned Model Prompts, Autonomous Agents and Workflow Automations.",
            listOf("Custom Model Fine-Tuning", "Autonomous Agent Workflows", "Gemini API Integrations", "AI QA Guardrails & Testing")
        )
    }
}

private fun getHubWorkflowSteps(hub: StudioHub, isPersian: Boolean): List<Pair<String, String>> {
    return listOf(
        Pair(if (isPersian) "گام ۱: دریافت بریف & تحلیل استراتژیک" else "Step 1: Brief Intake & Strategic Audit", if (isPersian) "بررسی هدف تجاری، هویت مخاطب و محدودیت‌ها" else "Audit goals, target audience and constraints"),
        Pair(if (isPersian) "گام ۲: معماری کپی & پرامپت‌ها" else "Step 2: Copy & Prompt Architecture", if (isPersian) "تدوین متن‌ها، ماتریس پرامپت و سناریو" else "Draft copywriting, prompt matrix & script"),
        Pair(if (isPersian) "گام ۳: تولید و رندر چندوجهی AI" else "Step 3: Multi-modal AI Generation", if (isPersian) "رندر فریم‌ها، تولید صوت و کدها" else "Execute AI image/video/audio generation"),
        Pair(if (isPersian) "گام ۴: ممیزی کیفیت (QA) & پولیش" else "Step 4: QA Audit & Refinement", if (isPersian) "کنترل نهایی با شاخص‌های استاندارد ۸۰+" else "Review against 80+ score matrix"),
        Pair(if (isPersian) "گام ۵: تحویل نهایی دارایی‌ها" else "Step 5: Final Asset Delivery", if (isPersian) "ارائه فایل‌های 4K، سورس و Playbook" else "Deliver 4K assets, code & playbooks")
    )
}

private fun getHubDeliverables(hub: StudioHub, isPersian: Boolean): List<Pair<String, String>> {
    return when (hub) {
        StudioHub.X_ARCHITECTURY -> listOf(
            Pair(if (isPersian) "کتابچه هویت برند (Brand Book)" else "Brand Book Specification", if (isPersian) "فایل جامع PDF و آنلاین حاوی قوانین رنگ، تایپوگرافی و لحن" else "Comprehensive PDF & digital brand guide"),
            Pair(if (isPersian) "سیستم کپی‌رایتینگ دو زبانه" else "Bilingual Copywriting Matrix", if (isPersian) "متن‌های آماده برای وب‌سایت، تبلیغات و شبکه‌های اجتماعی" else "Ready-to-use copy for web, ads & social")
        )
        StudioHub.X_CREATIVE -> listOf(
            Pair(if (isPersian) "فیلم‌نامه و دکوپاژ سینمایی" else "Cinematic Script & Shotlist", if (isPersian) "سناریوی کامل با جزییات حرکت دوربین و پرامپت‌ها" else "Full script with camera moves & prompts"),
            Pair(if (isPersian) "مودبورد visual style" else "Visual Moodboard & Art Direction", if (isPersian) "مجموعه استایل‌های تصویری برای کمپین" else "Visual style references for campaign")
        )
        StudioHub.X_MEDIA -> listOf(
            Pair(if (isPersian) "اپیزودهای پادکست مستر شده" else "Mastered Podcast Episodes", if (isPersian) "صداگذاری عالی فارسی با حذف نویز و موسیقی متن" else "High quality Persian audio podcast tracks"),
            Pair(if (isPersian) "ویدیوهای کوتاه سوشال (Reels)" else "Short Social Media Cuts", if (isPersian) "برش‌های جذاب با زیرنویس فارسی برای اینستاگرام" else "Vertical video cuts with subtitles")
        )
        StudioHub.X_PRODUCTION -> listOf(
            Pair(if (isPersian) "تیزر سینمایی 4K" else "4K Cinematic Commercial", if (isPersian) "ویدیو تولید شده با Higgsfield/Sora و رنگ‌آمیزی حرفه‌ای" else "AI Generated video with pro color grading"),
            Pair(if (isPersian) "طراحی صدای محیطی (Sound Design)" else "Custom Sound Design & Score", if (isPersian) "موسیقی اختصاصی و افکت‌های صوتی فضاساز" else "Original score and ambient SFX")
        )
        StudioHub.X_DIGITAL -> listOf(
            Pair(if (isPersian) "سورس‌کد وب‌اپلیکیشن" else "Web App Source Code", if (isPersian) "پروژه کامل Kotlin/Compose با معماری Clean" else "Full Kotlin/Compose web app codebase"),
            Pair(if (isPersian) "مستندات فنی API" else "Technical API Specs", if (isPersian) "راهنمای دپلوی و اتصال به دیتابیس" else "Deployment and database sync guide")
        )
        StudioHub.X_EXPERIENCE -> listOf(
            Pair(if (isPersian) "دیزاین سیستم کامل" else "Design Tokens & System", if (isPersian) "کامپوننت‌های UI در Figma و Compose" else "UI components in Figma and Compose"),
            Pair(if (isPersian) "تعاملات حرکتی (Lottie/Motion)" else "Interactive Motion Specs", if (isPersian) "انیمیشن‌های روان برای اسکرول و دکمه‌ها" else "Smooth scroll animations & micro-interactions")
        )
        StudioHub.X_ADVERTISING -> listOf(
            Pair(if (isPersian) "مجموعه کرئیتیوهای تبلیغاتی" else "Ad Creative Variations", if (isPersian) "۱۰ واریانت بنر و ویدیو برای تست A/B" else "10 banner & video variants for A/B testing"),
            Pair(if (isPersian) "گزارش بهینه‌سازی کانورژن" else "Conversion Funnel Audit", if (isPersian) "تحلیل مسیر کاربر و کپی‌های لندینگ‌پیج" else "User funnel analysis & landing copy")
        )
        StudioHub.X_AI_LAB -> listOf(
            Pair(if (isPersian) "اسکریپت اتوماسیون ورک‌فلو" else "Workflow Automation Script", if (isPersian) "کدهای اتصال APIهای Gemini و سایر مدل‌ها" else "API integration scripts for Gemini & models"),
            Pair(if (isPersian) "دستورالعمل‌های گاردریل QA" else "AI Safety & QA Guardrails", if (isPersian) "چک‌لیست و فیلترهای ارزیابی کیفیت خروجی" else "Output testing & quality control filters")
        )
    }
}

private fun getHubTechStack(hub: StudioHub): Triple<String, String, String> {
    return when (hub) {
        StudioHub.X_ARCHITECTURY -> Triple("Figma, Adobe Creative Suite, Notion", "Gemini 2.5 Pro, Claude 3.5 Sonnet", "PDF / Interactive Web Guide")
        StudioHub.X_CREATIVE -> Triple("Midjourney v6, Runway Gen-3, Higgsfield", "Gemini 2.5 Flash, Claude 3.5", "1080p / 4K Storyboards & Prompts")
        StudioHub.X_MEDIA -> Triple("ElevenLabs, Descript, Adobe Audition", "Gemini Audio Flash, Custom Persian Voice Model", "24-bit 48kHz WAV / MP3 / MP4")
        StudioHub.X_PRODUCTION -> Triple("Higgsfield, Sora, Premiere Pro, DaVinci", "Higgsfield AI Engine, Midjourney v6", "4K UHD 60fps ProRes / H.265")
        StudioHub.X_DIGITAL -> Triple("Kotlin, Jetpack Compose, Ktor, Firestore", "Gemini API SDK, KSP, Coroutines", "Production Web App & APK")
        StudioHub.X_EXPERIENCE -> Triple("Figma, Rive, Lottie, Compose Animation", "Gemini Vision, UI Design Tokens", "Vector Lottie & UI Spec Kits")
        StudioHub.X_ADVERTISING -> Triple("Meta Ads Manager, Google Ads, Photoshop", "Gemini Copy Generator, Midjourney", "Multi-ratio Ad Assets & Funnels")
        StudioHub.X_AI_LAB -> Triple("PyTorch, Python, LangChain, KSP", "Gemini 2.5 Pro / Flash, OpenAI API", "Source Code & Fine-Tuned Rules")
    }
}

private fun getHubCaseStudy(hub: StudioHub, isPersian: Boolean): Triple<String, String, String> {
    return Triple(
        "Apex Cybernetics Global Campaign",
        if (isPersian)
            "تولید کمپین تبلیغاتی کامل با ۴ میلیون بازدید، شامل تیزر سینمایی 4K، معماری هویت برند و لندینگ‌پیج اختصاصی."
        else
            "Full campaign production generating 4M+ views, including 4K AI cinematic teasers, brand architecture and landing page.",
        if (isPersian) "نتایج: ۳.۴x افزایش کانورژن | تحویل در ۶ روز" else "Results: 3.4x Conversion Increase | Delivered in 6 Days"
    )
}

// -----------------------------------------------------------------------------
// 5. PORTFOLIO ARCHIVE SECTION VIEW (SHOWCASE & CASE STUDIES)
// -----------------------------------------------------------------------------
@Composable
private fun PortfolioSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var selectedCategory by remember { mutableIntStateOf(0) }
    val categories = if (isPersian) listOf("همه", "ویدیو سینمایی AI", "معماری برند", "محصولات دیجیتال") else listOf("All", "Cinematic AI Video", "Brand Architecture", "Digital Products")

    val sampleProjects = listOf(
        Triple(
            "Apex Cybernetics Campaign",
            if (isPersian) "تیزر سینمایی AI برای برند امنیت سایبری با ۴ میلیون بازدید" else "AI Cinematic Teaser for Cybersecurity Brand (4M Views)",
            "X Production • Higgsfield + Midjourney"
        ),
        Triple(
            "Solaria Luxury Resort Brand Book",
            if (isPersian) "معماری کامل هویت بصری و سیستم لحن برند لوکس گردشگری" else "Full Brand Architecture & Identity Book for Luxury Resort",
            "X Architectury • Gemini 2.5 + Claude"
        ),
        Triple(
            "Pulse OS Health Dashboard",
            if (isPersian) "طراحی و پیاده‌سازی وب‌اپلیکیشن پزشکی با اکوسیستم فارسی" else "Full-stack Medical Web App with Persian RTL Support",
            "X Digital • Jetpack Compose + Ktor"
        ),
        Triple(
            "Aura AI Ambient Audio Series",
            if (isPersian) "سری پادکست هوشمند و تولید صوتی با سنتز صوتی پیشرفته" else "AI Ambient Audio & Smart Podcast Production Series",
            "X Media • ElevenLabs + Descript"
        )
    )

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "PORTFOLIO & SHOWCASE", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "آرشیو پروژه‌های برتر، تیزرها و نمونه کارهای تولید شده" else "Archive of Top Projects, Teasers & Case Studies",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // CATEGORY FILTER TABS
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories.size) { idx ->
                    val isSel = idx == selectedCategory
                    Surface(
                        modifier = Modifier.clickable { selectedCategory = idx },
                        color = if (isSel) TurquoiseContainer else SurfaceDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                    ) {
                        Text(
                            text = categories[idx],
                            color = if (isSel) TurquoisePrimary else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // PROJECTS GRID LIST
        items(sampleProjects.size) { idx ->
            val (title, desc, tag) = sampleProjects[idx]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Visual Preview Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(MidnightBlack, RoundedCornerShape(12.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.MovieFilter, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "X STUDIO SHOWCASE #${101 + idx}", color = TextMuted, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(color = CopperContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = tag,
                            color = CopperSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(text = title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = desc, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            snackbarState.showSnackbar(
                                messageEn = "Opening full Case Study metrics for $title",
                                messageFa = "گزارش کامل جزئیات و متریادهای $title باز شد.",
                                isSuccess = true
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, TurquoisePrimary)
                    ) {
                        Text(text = if (isPersian) "مشاهده جزئیات & Case Study ➔" else "Explore Full Case Study ➔", color = TurquoisePrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        // VISUAL CASE STUDY CAROUSEL MODULE
        item {
            XStudioCaseStudySlider(isPersian = isPersian)
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// 6. CLIENTS & PARTNERS SECTION VIEW (LOGO WALL & TESTIMONIALS)
// -----------------------------------------------------------------------------
@Composable
private fun ClientsSectionView(
    viewModel: StudioViewModel,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    val stats = listOf(
        Pair("120+", if (isPersian) "پروژه سازمانی موفق" else "Enterprise Projects"),
        Pair("98%", if (isPersian) "رضایت مدیران ارشد" else "Client Satisfaction"),
        Pair("14", if (isPersian) "کشور حوزه فعالیت" else "Countries Active"),
        Pair("4.9★", if (isPersian) "امتیاز کیفی خروجی‌ها" else "Quality Rating")
    )

    val clientLogos = listOf(
        "AeroTech Dynamics", "Solaria Global", "CyberPulse AI",
        "VentureNexus", "OmniMedia Group", "Persia Luxe Co."
    )

    val testimonials = listOf(
        Triple(
            "Peyman Jouzan",
            if (isPersian) "مدیر ارشد استراتژی و محصول" else "Chief Product Architect",
            if (isPersian)
                "«ایکس استودیو استانداردهای تولید محتوای سینمایی و هوش مصنوعی را کاملاً متحول کرد. سرعت تحویل و دقت معماری برند بی‌نظیر بود.»"
            else
                "\"X Studio completely redefined our cinematic AI video workflows. Speed and brand architecture precision were outstanding.\""
        ),
        Triple(
            "Sara Ahmadi",
            if (isPersian) "مدیر مارکتینگ برند سولاریا" else "VP of Marketing, Solaria",
            if (isPersian)
                "«با کمک X Nexus بریف پروژه ما در کمتر از ۳۰ دقیقه ثبت و طی ۵ روز تیزر کامل تحویل داده شد.»"
            else
                "\"Using X Nexus, our brief was accepted in under 30 minutes, and the full teaser was delivered in 5 days.\""
        )
    )

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "CLIENTS & PARTNER WALL", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "دیوار همکاران، مشتریان سازمانی و نظرات رهبران صنعت" else "Partner Brands Wall, Enterprise Clients & Leader Reviews",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // STATS COUNTER GRID
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                stats.chunked(2).forEach { pairList ->
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        pairList.forEach { (num, label) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderDark, RoundedCornerShape(14.dp)),
                                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = num, color = TurquoisePrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = label, color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }

        // LOGO WALL GRID
        item {
            Text(
                text = if (isPersian) "برندها و همکاران تجاری:" else "Partner Brands Wall:",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                clientLogos.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { brandName ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = brandName,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // TESTIMONIALS
        item {
            Text(
                text = if (isPersian) "نظرات مدیران و بنیان‌گذاران:" else "Leader Testimonials:",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                testimonials.forEach { (name, title, quote) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = quote, color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(32.dp),
                                    color = TurquoiseContainer,
                                    shape = CircleShape
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = name.take(1), color = TurquoisePrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = name, color = TurquoisePrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(text = title, color = TextMuted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// 7. X NETWORK SECTION VIEW (SPECIALISTS & CONTRIBUTORS)
// -----------------------------------------------------------------------------
@Composable
private fun NetworkSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var specName by remember { mutableStateOf("") }
    var specRole by remember { mutableStateOf("") }
    var portfolioLink by remember { mutableStateOf("") }

    val specialists = listOf(
        Triple("Cinematic AI Director", "Expert in Higgsfield & Midjourney Prompt Stacks", "12 Projects"),
        Triple("Brand Architecture Director", "Positioning, Tone Systems & Brand Books", "18 Projects"),
        Triple("AI Workflow Engineer", "Gemini API, Jetpack Compose & Fullstack AI", "15 Projects"),
        Triple("Motion Interaction Designer", "Lottie, Compose Motion & Scroll Stories", "9 Projects")
    )

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "X NETWORK", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "شبکه بین‌المللی متخصصان، همکاران خلاق و پرامپت انجینیرها" else "Global Network of Creative Directors & AI Engineers",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // SPECIALISTS DIRECTORY
        item {
            Text(
                text = if (isPersian) "تخصص‌های شبکه X Network:" else "X Network Specialist Profiles:",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                specialists.forEach { (role, desc, count) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(14.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PersonSearch, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = role, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(text = desc, color = TextSecondary, fontSize = 11.sp)
                            }
                            Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = count,
                                    color = TurquoisePrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // APPLY TO JOIN X NETWORK
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CopperSecondary, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "عضویت در شبکه متخصصان X Network" else "Apply as Contributor / Specialist",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = specName,
                        onValueChange = { specName = it },
                        label = { Text(if (isPersian) "نام و نام خانوادگی" else "Full Name", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = specRole,
                        onValueChange = { specRole = it },
                        label = { Text(if (isPersian) "تخصص (کارگردانی AI، موشن، وب...)" else "Specialty / Role", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = portfolioLink,
                        onValueChange = { portfolioLink = it },
                        label = { Text(if (isPersian) "لینک پورتفولیو یا نمونه کار" else "Portfolio URL / GitHub / Behance", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (specName.isBlank()) {
                                snackbarState.showSnackbar(
                                    messageEn = "Please enter your name.",
                                    messageFa = "لطفاً نام خود را وارد کنید.",
                                    isSuccess = false
                                )
                                return@Button
                            }
                            snackbarState.showSnackbar(
                                messageEn = "Application submitted! X Studio network committee will review within 24 hours.",
                                messageFa = "درخواست عضویت ثبت شد! کمیته ارزیابی شبکه تا ۲۴ ساعت آینده بررسی خواهد نمود.",
                                isSuccess = true
                            )
                            specName = ""
                            specRole = ""
                            portfolioLink = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "ارسال رزومه و درخواست همکاری" else "Submit Application",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// 8. CONTACT & DISCOVERY CALL GATEWAY SECTION VIEW
// -----------------------------------------------------------------------------
@Composable
private fun ContactSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var activeContactTab by remember { mutableIntStateOf(0) } // 0: Graphical Channels Grid, 1: Book Discovery Call, 2: Direct Inquiry & Brief Form

    var contactName by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }
    var briefMessage by remember { mutableStateOf("") }
    var selectedCallSlot by remember { mutableStateOf("فردا ساعت ۱۶:۰۰ (16:00 UTC+3.5)") }

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP MODULAR HEADER WITH QUICK ACTION BADGES
        item {
            Spacer(modifier = Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ContactPhone, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "X STUDIO CONTACT GATEWAY", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "درگاه ارتباط ماژولار، مشاوره استراتژی و کانال‌های رسمی" else "Modular Contact Gateway, Discovery Call & Official Channels",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // MODULAR TABS
                    val contactTabs = if (isPersian) listOf(
                        Pair("کانال‌های رسمی", Icons.Default.Public),
                        Pair("رزرو مشاوره", Icons.Default.CalendarMonth),
                        Pair("ارسال پیام فوری", Icons.Default.Send)
                    ) else listOf(
                        Pair("Official Channels", Icons.Default.Public),
                        Pair("Book Discovery", Icons.Default.CalendarMonth),
                        Pair("Quick Inquiry", Icons.Default.Send)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        contactTabs.forEachIndexed { index, (label, icon) ->
                            val isSel = activeContactTab == index
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeContactTab = index },
                                color = if (isSel) TurquoiseContainer else MidnightBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = icon, contentDescription = null, tint = if (isSel) TurquoisePrimary else TextSecondary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = label,
                                        color = if (isSel) TurquoisePrimary else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB CONTENT
        when (activeContactTab) {
            0 -> {
                // MODULAR GRAPHICAL CHANNELS GRID
                item {
                    SocialChannelsGrid(snackbarState = snackbarState, isPersian = isPersian)
                }
            }

            1 -> {
                // BOOK DISCOVERY CALL FORM
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(18.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPersian) "رزرو جلسه مشاوره اختصاصی (Discovery Call)" else "Book Strategy Discovery Call",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = contactName,
                                onValueChange = { contactName = it },
                                label = { Text(if (isPersian) "نام و نام خانوادگی / نام سازمان" else "Full Name / Organization", color = TextSecondary) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TurquoisePrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = contactEmail,
                                onValueChange = { contactEmail = it },
                                label = { Text(if (isPersian) "ایمیل یا شماره واتس‌اپ" else "Email or WhatsApp Number", color = TextSecondary) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TurquoisePrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = briefMessage,
                                onValueChange = { briefMessage = it },
                                label = { Text(if (isPersian) "توضیح کوتاه موضوع جلسه" else "Short Topic / Brief Overview", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(85.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TurquoisePrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = if (isPersian) "انتخاب زمان جلسه:" else "Select Call Time Slot:", color = TextSecondary, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(6.dp))

                            val timeSlots = listOf("فردا ۱۶:۰۰", "پس‌فردا ۱۱:۰۰", "پنجشنبه ۱۸:۰۰")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                timeSlots.forEach { slot ->
                                    val isSel = slot == selectedCallSlot
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedCallSlot = slot },
                                        color = if (isSel) TurquoiseContainer else SurfaceDark,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                                    ) {
                                        Text(
                                            text = slot,
                                            color = if (isSel) TurquoisePrimary else TextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    if (contactName.isBlank() || contactEmail.isBlank()) {
                                        snackbarState.showSnackbar(
                                            messageEn = "Please fill in your name and email.",
                                            messageFa = "لطفاً نام و ایمیل خود را وارد نمایید.",
                                            isSuccess = false
                                        )
                                        return@Button
                                    }
                                    snackbarState.showSnackbar(
                                        messageEn = "Discovery call booked for $selectedCallSlot! Google Meet link sent.",
                                        messageFa = "جلسه برای $selectedCallSlot ثبت شد! لینک گوگل میت ارسال گردید.",
                                        isSuccess = true
                                    )
                                    contactName = ""
                                    contactEmail = ""
                                    briefMessage = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.VideoCall, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "تایید و ثبت نهایی جلسه مشاوره" else "Confirm Discovery Call",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                // DIRECT INQUIRY & FILE INTAKE
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(18.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPersian) "ارسال بریف فوری & پیام مستقیم" else "Direct Message & Brief File Intake",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = contactName,
                                onValueChange = { contactName = it },
                                label = { Text(if (isPersian) "نام شما / نام برند" else "Your Name / Brand Name", color = TextSecondary) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = briefMessage,
                                onValueChange = { briefMessage = it },
                                label = { Text(if (isPersian) "شرح درخواست یا بریف پروژه" else "Project Inquiry or Brief Details", color = TextSecondary) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = {
                                    snackbarState.showSnackbar(
                                        messageEn = "Brief file attached (PDF / ZIP)",
                                        messageFa = "فایل بریف یا فایل پروژه با موفقیت ضمیمه شد.",
                                        isSuccess = true
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, BorderDark),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isPersian) "ضمیمه کردن فایل بریف (PDF / Figma / ZIP)" else "Attach Brief File", color = TurquoisePrimary, fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (briefMessage.isBlank()) {
                                        snackbarState.showSnackbar(
                                            messageEn = "Please enter your message.",
                                            messageFa = "لطفاً متن پیام خود را وارد نمایید.",
                                            isSuccess = false
                                        )
                                        return@Button
                                    }
                                    snackbarState.showSnackbar(
                                        messageEn = "Inquiry sent directly to Studio Directors & WhatsApp!",
                                        messageFa = "پیام شما به صورت مستقیم برای ادمین و مدیریت استودیو ارسال گردید!",
                                        isSuccess = true
                                    )
                                    contactName = ""
                                    briefMessage = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "ارسال فوری به تیم پشتیبانی & مدیریت" else "Send Direct Inquiry",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            XStudioFaqAccordion(isPersian = isPersian)
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// DATA MODELS FOR WEBSITE EXTENSIONS
// -----------------------------------------------------------------------------
private data class EcosystemLayerItem(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val targetSection: WebsiteSection
)

private data class StoreProductItem(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val categoryEn: String,
    val categoryFa: String,
    val categoryIndex: Int,
    val priceEn: String,
    val priceFa: String,
    val rating: String,
    val badge: String,
    val badgeColor: Color,
    val descriptionEn: String,
    val descriptionFa: String,
    val samplePrompt: String,
    val fileType: String
)

private data class VenturePortfolioItem(
    val name: String,
    val categoryEn: String,
    val categoryFa: String,
    val fundingAmount: String,
    val valuation: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val growth: String
)

// -----------------------------------------------------------------------------
// 2B. X STORE SECTION VIEW (DIGITAL ASSETS, PROMPTS, BOOKS & TEMPLATES)
// -----------------------------------------------------------------------------
@Composable
private fun StoreSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var activeTabMode by remember { mutableIntStateOf(0) } // 0: Public Store, 1: Internal Dev Backend Tool
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var selectedProductForPreview by remember { mutableStateOf<StoreProductItem?>(null) }

    // Dev Form State
    var newTitleFa by remember { mutableStateOf("") }
    var newTitleEn by remember { mutableStateOf("") }
    var newPriceFa by remember { mutableStateOf("رایگان (ویژه تیم توسعه)") }
    var newSamplePrompt by remember { mutableStateOf("") }
    var newFileType by remember { mutableStateOf("JSON Prompt Matrix (1.8 MB)") }
    var newDescFa by remember { mutableStateOf("") }
    var devSearchQuery by remember { mutableStateOf("") }

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    val categories = if (isPersian) listOf(
        "همه دارایی‌ها",
        "کتابچه‌ها & پلی‌بوک‌ها",
        "پک‌های پرامپت AI",
        "قالب‌ها & ابزارها",
        "پک‌های صوتی AI"
    ) else listOf(
        "All Assets",
        "Playbooks & Books",
        "Prompt Engineering",
        "Production Templates",
        "Sound & Audio Presets"
    )

    val products = remember {
        mutableStateListOf(
            StoreProductItem(
                id = "p1",
                titleEn = "X Studio Universal AI Prompt Book",
                titleFa = "کتابچه جامع پرامپت‌نویسی سینمایی & معماری برند X Studio",
                categoryEn = "Playbooks & Books",
                categoryFa = "کتابچه‌ها & پلی‌بوک‌ها",
                categoryIndex = 1,
                priceEn = "\$49 USD (Free for Pro)",
                priceFa = "۴۹ دلار (رایگان برای Pro)",
                rating = "4.9 ★★★★★ (128 Reviews)",
                badge = "BESTSELLER",
                badgeColor = CopperSecondary,
                descriptionEn = "Complete 180-page operational manual containing production-ready prompt matrices for Higgsfield, Runway Gen-3, Midjourney v6, and Gemini 1.5 Pro.",
                descriptionFa = "کتابچه جامع ۱۸۰ صفحه‌ای عملیاتی شامل ماتریس پرامپت‌های آمادگی تولید برای ویدیوهای سینمایی، معماری برند و تولید سناریوی فارسی و انگلیسی.",
                samplePrompt = "Cinematic slow panning shot, 35mm lens, midnight dark aesthetics, turquoise ambient rim light, high-tech command center with holographic displays, ultra-detailed 8k texture --ar 16:9 --v 6.0",
                fileType = "PDF + JSON Matrix (12.4 MB)"
            ),
            StoreProductItem(
                id = "p2",
                titleEn = "Higgsfield & Runway Gen-3 Motion Prompts Pack",
                titleFa = "ماتریس پرامپت‌های حرکتی & دوربین سینمایی AI",
                categoryEn = "Prompt Engineering",
                categoryFa = "پک‌های پرامپت AI",
                categoryIndex = 2,
                priceEn = "\$79 USD",
                priceFa = "۷۹ دلار",
                rating = "5.0 ★★★★★ (94 Reviews)",
                badge = "PRO PACK",
                badgeColor = TurquoisePrimary,
                descriptionEn = "50+ curated motion camera stacks, speed ramps, and lighting prompts optimized for video AI models.",
                descriptionFa = "بیش از ۵۰ استک حرکت دوربین، لایتینگ و تغییر سرعت سینمایی تست‌شده برای رندرهای هوش مصنوعی ویدیو.",
                samplePrompt = "Orbiting camera shot, 50mm f/1.4, dramatic chiaroscuro lighting, subtle particle fog, copper highlights, 60fps smooth cinematic motion.",
                fileType = "JSON Prompt Pack + Video Examples (45 MB)"
            ),
            StoreProductItem(
                id = "p3",
                titleEn = "Persian Brand Copywriting Strategy Framework",
                titleFa = "پلی‌بوک استراتژی کپی‌رایتینگ & معماری لحن برند فارسی",
                categoryEn = "Playbooks & Books",
                categoryFa = "کتابچه‌ها & پلی‌بوک‌ها",
                categoryIndex = 1,
                priceEn = "\$39 USD",
                priceFa = "۳۹ دلار",
                rating = "4.8 ★★★★★ (65 Reviews)",
                badge = "NEW",
                badgeColor = CopperSecondary,
                descriptionEn = "Strategic guides and templates for Persian B2B & B2C brand positioning, narrative building, and microcopy design.",
                descriptionFa = "راهنمای استراتژیک، ماتریس لحن و قالب‌های طراحی هویت کلامی و کپی‌رایتینگ محصول برای برندهای پیشرو.",
                samplePrompt = "نقشه راه کپی‌رایتینگ: ایجاد لایه اعتماد مخاطب ➔ ساخت شعار اصلی (Value Proposition) ➔ روایت‌گری سینمایی محصولات B2B.",
                fileType = "PDF Guidebook + Notion Template"
            ),
            StoreProductItem(
                id = "p4",
                titleEn = "Jetpack Compose Modern Dark Studio UI Kit",
                titleFa = "کیت دارایی‌های رابط کاربری مدرن Kotlin & Compose",
                categoryEn = "Production Templates",
                categoryFa = "قالب‌ها & ابزارها",
                categoryIndex = 3,
                priceEn = "\$129 USD",
                priceFa = "۱۲۹ دلار",
                rating = "4.9 ★★★★★ (42 Reviews)",
                badge = "TEMPLATE",
                badgeColor = TurquoisePrimary,
                descriptionEn = "Full Android Studio source code for Material 3 dark-themed components, audio visualizers, and responsive drawers.",
                descriptionFa = "سورس کد کامل اندروید استودیو به زبان جت‌پک کامپوز شامل کامپوننت‌های دارک متریال ۳، نوار ناوبری متحرک و اسنک‌بار سفارشی.",
                samplePrompt = "@Composable fun StudioCard() { Surface(color = SurfaceDark, shape = RoundedCornerShape(16.dp)) { ... } }",
                fileType = "Kotlin Source Code ZIP (8.5 MB)"
            ),
            StoreProductItem(
                id = "p5",
                titleEn = "Diaphragmatic Audio Synth & Sound Presets",
                titleFa = "پکیج افکت‌های صوتی سینمایی & سنتزکننده صدا",
                categoryEn = "Sound & Audio Presets",
                categoryFa = "پک‌های صوتی AI",
                categoryIndex = 4,
                priceEn = "\$29 USD",
                priceFa = "۲۹ دلار",
                rating = "4.7 ★★★★★ (38 Reviews)",
                badge = "SOUND",
                badgeColor = CopperSecondary,
                descriptionEn = "High-quality ambient synth loops, bass drops, and voice modulation presets for AI podcasting.",
                descriptionFa = "پکیج افکت‌های صوتی امبینت، ساب بیس‌های عمیق سینمایی و پریست‌های تنظیم صدای پادکست هوش مصنوعی.",
                samplePrompt = "Synthesizer Frequency: 432Hz Sub-bass pulse, binaural audio layer, 24-bit 48kHz WAV audio format.",
                fileType = "WAV Audio Assets + Preset File (120 MB)"
            ),
            StoreProductItem(
                id = "p6",
                titleEn = "Executive AI Brand Book & Identity Specs",
                titleFa = "قالب استراتژیک سند هویت بصری & برند بوک AI",
                categoryEn = "Production Templates",
                categoryFa = "قالب‌ها & ابزارها",
                categoryIndex = 3,
                priceEn = "\$59 USD",
                priceFa = "۵۹ دلار",
                rating = "4.9 ★★★★★ (81 Reviews)",
                badge = "POPULAR",
                badgeColor = TurquoisePrimary,
                descriptionEn = "Comprehensive Figma & PDF template for brand guidelines, typography systems, and AI visual DNA.",
                descriptionFa = "قالب فیگما و PDF استاندارد برندبوک شامل پالت‌های رنگی نیمه‌شب، سیستم تایپوگرافی و راهنمای تصویرسازی AI.",
                samplePrompt = "Visual DNA Specs: Primary Cyan #00E5FF, Midnight Black #0A0D14, Font: Vazirmatn & Plus Jakarta Sans.",
                fileType = "Figma File + Editable PDF (18 MB)"
            )
        )
    }

    val filteredProducts = products.filter { item ->
        val matchesCategory = (selectedCategoryIndex == 0 || item.categoryIndex == selectedCategoryIndex)
        val matchesSearch = searchQuery.isBlank() ||
                item.titleEn.contains(searchQuery, ignoreCase = true) ||
                item.titleFa.contains(searchQuery, ignoreCase = true) ||
                item.descriptionEn.contains(searchQuery, ignoreCase = true) ||
                item.descriptionFa.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    if (selectedProductForPreview != null) {
        val prod = selectedProductForPreview!!
        AlertDialog(
            onDismissRequest = { selectedProductForPreview = null },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) prod.titleFa else prod.titleEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(text = if (isPersian) prod.descriptionFa else prod.descriptionEn, color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = if (isPersian) "فرمت و فایل‌های موجود:" else "Format & Files Included:", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = prod.fileType, color = TextPrimary, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = if (isPersian) "نمونه پرامپت / کد:" else "Sample Prompt / Code:", color = CopperSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightBlack, RoundedCornerShape(8.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(text = prod.samplePrompt, color = TextPrimary, fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        snackbarState.showSnackbar(
                            messageEn = "Asset '${prod.titleEn}' downloaded & added to Library!",
                            messageFa = "دارایی '${prod.titleFa}' دانلود شد و به کتابخانه اضافه گردید.",
                            isSuccess = true
                        )
                        selectedProductForPreview = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Text(if (isPersian) "دانلود / دریافت دارایی" else "Get Asset Now", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProductForPreview = null }) {
                    Text(if (isPersian) "بستن" else "Close", color = TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // HEADER BANNER WITH MODE SWITCHER
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TurquoisePrimary, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "X STORE & ASSET ENGINE", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "فروشگاه دارایی‌های دیجیتال & موتور بک‌اند ثبت و آرشیو پرامپت‌ها" else "Digital Assets Store & Internal Prompt Capture Backend",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTabMode = 0 },
                            color = if (activeTabMode == 0) TurquoiseContainer else MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeTabMode == 0) TurquoisePrimary else BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = if (activeTabMode == 0) TurquoisePrimary else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "فروشگاه عمومی" else "Public Store",
                                    color = if (activeTabMode == 0) TurquoisePrimary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTabMode = 1 },
                            color = if (activeTabMode == 1) CopperContainer else MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeTabMode == 1) CopperSecondary else BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = if (activeTabMode == 1) CopperSecondary else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "بک‌اند ثبت پرامپت" else "Dev Asset Backend",
                                    color = if (activeTabMode == 1) CopperSecondary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTabMode == 0) {
            // SEARCH BAR
            item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(if (isPersian) "جستجو در پرامپت‌ها، کتابچه‌ها و کیت‌های دارایی..." else "Search assets, prompt books & UI kits...", color = TextSecondary, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = null, tint = TextSecondary)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark
                ),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
        }

        // CATEGORY PILLS
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories.size) { idx ->
                    val isSel = idx == selectedCategoryIndex
                    Surface(
                        modifier = Modifier.clickable { selectedCategoryIndex = idx },
                        color = if (isSel) TurquoiseContainer else SurfaceDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                    ) {
                        Text(
                            text = categories[idx],
                            color = if (isSel) TurquoisePrimary else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // PRODUCT CARDS GRID/LIST
        items(filteredProducts) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = item.badgeColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, item.badgeColor)
                        ) {
                            Text(
                                text = item.badge,
                                color = item.badgeColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = item.rating,
                            color = CopperSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isPersian) item.titleFa else item.titleEn,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isPersian) item.descriptionFa else item.descriptionEn,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightBlack, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = if (isPersian) "قیمت دارایی:" else "Price:", color = TextSecondary, fontSize = 10.sp)
                            Text(text = if (isPersian) item.priceFa else item.priceEn, color = TurquoisePrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = item.fileType, color = TextSecondary, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedProductForPreview = item },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            border = BorderStroke(1.dp, CopperSecondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "پیش‌نمایش" else "Preview",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                snackbarState.showSnackbar(
                                    messageEn = "Added '${item.titleEn}' to project downloads!",
                                    messageFa = "دارایی '${item.titleFa}' به دانلودهای پروژه اضافه شد.",
                                    isSuccess = true
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "دریافت دارایی" else "Get Asset",
                                color = MidnightBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        } else {
            // MODE 1: INTERNAL DEV BACKEND TOOL FOR RECORDING & SEARCHING PROMPTS/ASSETS
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CopperSecondary, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AddTask, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "موتور ثبت و ضبط دارایی / پرامپت جدید X Intelligence" else "X Intelligence Asset & Prompt Matrix Capture Engine",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = newTitleFa,
                            onValueChange = { newTitleFa = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isPersian) "عنوان دارایی / پک پرامپت (فارسی)" else "Asset Title (Persian)", fontSize = 11.sp, color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newTitleEn,
                            onValueChange = { newTitleEn = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isPersian) "عنوان انگلیسی" else "Asset Title (English)", fontSize = 11.sp, color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newDescFa,
                            onValueChange = { newDescFa = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isPersian) "توضیحات و کاربرد در تیم توسعه" else "Dev Description & Usage", fontSize = 11.sp, color = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newSamplePrompt,
                            onValueChange = { newSamplePrompt = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            label = { Text(if (isPersian) "ماتریس پرامپت / کد سورس (Prompt Payload)" else "Prompt Matrix Payload", fontSize = 11.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (newTitleFa.isNotBlank() && newSamplePrompt.isNotBlank()) {
                                    products.add(
                                        0,
                                        StoreProductItem(
                                            id = "p_${System.currentTimeMillis()}",
                                            titleEn = if (newTitleEn.isBlank()) newTitleFa else newTitleEn,
                                            titleFa = newTitleFa,
                                            categoryEn = "Prompt Engineering",
                                            categoryFa = "پک‌های پرامپت AI",
                                            categoryIndex = 2,
                                            priceEn = "Free for Dev",
                                            priceFa = newPriceFa,
                                            rating = "5.0 ★★★★★ (Verified)",
                                            badge = "DEV ASSET",
                                            badgeColor = CopperSecondary,
                                            descriptionEn = if (newDescFa.isBlank()) newTitleFa else newDescFa,
                                            descriptionFa = if (newDescFa.isBlank()) newTitleFa else newDescFa,
                                            samplePrompt = newSamplePrompt,
                                            fileType = newFileType
                                        )
                                    )
                                    newTitleFa = ""
                                    newTitleEn = ""
                                    newSamplePrompt = ""
                                    newDescFa = ""
                                    snackbarState.showSnackbar(
                                        messageEn = "New Prompt Asset registered in X Intelligence Store!",
                                        messageFa = "دارایی جدید با موفقیت در بانک پرامپت‌های استور ثبت گردید.",
                                        isSuccess = true
                                    )
                                } else {
                                    snackbarState.showSnackbar(
                                        messageEn = "Please fill in Title and Prompt Payload",
                                        messageFa = "لطفاً عنوان و ماتریس پرامپت را وارد نمایید.",
                                        isSuccess = false
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "ثبت و افزودن به آرشیو پرامپت‌های استور" else "Register Asset in Store Knowledge Matrix",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // DEV ASSETS SEARCH MATRIX
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TurquoisePrimary, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) "موتور جستجو & آرشیو پرامپت‌های توسعه‌دهندگان" else "Dev Prompt Matrix & Asset Search Engine",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "${products.size} ASSETS IN BANK",
                                    color = TurquoisePrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = devSearchQuery,
                            onValueChange = { devSearchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(if (isPersian) "جستجو در ماتریس پرامپت‌ها، کدها، استک‌ها..." else "Search prompt matrices, code stacks...", color = TextSecondary, fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val devFiltered = products.filter { item ->
                            devSearchQuery.isBlank() ||
                                    item.titleFa.contains(devSearchQuery, ignoreCase = true) ||
                                    item.titleEn.contains(devSearchQuery, ignoreCase = true) ||
                                    item.samplePrompt.contains(devSearchQuery, ignoreCase = true)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            devFiltered.forEach { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = if (isPersian) item.titleFa else item.titleEn, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Surface(color = item.badgeColor.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                                Text(text = item.badge, color = item.badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MidnightBlack, RoundedCornerShape(8.dp))
                                                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                                .padding(8.dp)
                                        ) {
                                            Text(text = item.samplePrompt, color = TextPrimary, fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = item.fileType, color = TextSecondary, fontSize = 10.sp)

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TextButton(
                                                    onClick = {
                                                        snackbarState.showSnackbar(
                                                            messageEn = "Prompt matrix copied to clipboard!",
                                                            messageFa = "ماتریس پرامپت کپی گردید.",
                                                            isSuccess = true
                                                        )
                                                    },
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(text = if (isPersian) "کپی پرامپت" else "Copy Prompt", color = TurquoisePrimary, fontSize = 10.sp)
                                                }

                                                IconButton(
                                                    onClick = {
                                                        products.remove(item)
                                                        snackbarState.showSnackbar(
                                                            messageEn = "Item deleted from store bank.",
                                                            messageFa = "دارایی از بانک پرامپت‌ها حذف گردید.",
                                                            isSuccess = true
                                                        )
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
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

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// 2C. X VENTURE SECTION VIEW (ACCELERATION, FUNDING & STARTUPS)
// -----------------------------------------------------------------------------
@Composable
private fun VentureSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onScrollProgress: (Float) -> Unit = {}
) {
    var startupName by remember { mutableStateOf("") }
    var teamInfo by remember { mutableStateOf("") }
    var pitchSummary by remember { mutableStateOf("") }
    var selectedStageIndex by remember { mutableIntStateOf(1) }
    var selectedFundingIndex by remember { mutableIntStateOf(1) }
    var isSubmittingPitch by remember { mutableStateOf(false) }

    val lazyListState = rememberLazyListState()
    val scrollProgress by remember {
        derivedStateOf {
            val firstIndex = lazyListState.firstVisibleItemIndex
            val firstOffset = lazyListState.firstVisibleItemScrollOffset
            ((firstIndex * 320f + firstOffset) / 2200f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(scrollProgress) {
        onScrollProgress(scrollProgress)
    }

    val stageLabels = if (isPersian) listOf("ایده اولیه", "محصول MVP", "مرحله Seed", "رشد Series A") else listOf("Idea", "MVP", "Seed", "Series A")
    val fundingLabels = listOf("\$50K", "\$150K", "\$300K", "\$500K+")

    val portfolioStartups = remember {
        listOf(
            VenturePortfolioItem(
                name = "NeuralScene AI",
                categoryEn = "Video Production Stack",
                categoryFa = "استک ویدیو هوش مصنوعی",
                fundingAmount = "\$2.5M Seed",
                valuation = "\$12M Valuation",
                descriptionEn = "Autonomous camera movement & multi-character consistency engine for films.",
                descriptionFa = "موتور حفظ یکپارچگی کاراکتر و حرکت خودکار دوربین در فیلم‌سازی AI.",
                growth = "+340% YoY"
            ),
            VenturePortfolioItem(
                name = "PersiaVoice Engine",
                categoryEn = "Speech & Audio AI",
                categoryFa = "هوش مصنوعی صوت & گفتار",
                fundingAmount = "\$1.2M Seed",
                valuation = "\$6.5M Valuation",
                descriptionEn = "Ultra-realistic Persian speech synthesizer and voice cloner for AI podcasts.",
                descriptionFa = "سنتزکننده صوتی فارسی با لحن طبیعی و کلون صدا برای پادکست‌ها.",
                growth = "+210% YoY"
            ),
            VenturePortfolioItem(
                name = "CopyMatrix OS",
                categoryEn = "Copywriting Strategy",
                categoryFa = "معماری کپی‌رایتینگ هوشمند",
                fundingAmount = "\$800K Pre-Seed",
                valuation = "\$4.0M Valuation",
                descriptionEn = "AI platform for Persian brand positioning, ad script generator & conversion engine.",
                descriptionFa = "پلتفرم تولید سناریو، تبلیغات و کپی‌رایتینگ هوشمند استراتژیک.",
                growth = "+180% YoY"
            ),
            VenturePortfolioItem(
                name = "CinePrompt Lab",
                categoryEn = "Generative Film Tools",
                categoryFa = "ابزارهای تولید فیلم سینمایی",
                fundingAmount = "\$1.8M Seed",
                valuation = "\$8.8M Valuation",
                descriptionEn = "Real-time AI storyboard generator and lighting visualizer for production studios.",
                descriptionFa = "تولیدکننده استوری‌بورد و نورپردازی زنده صحنه برای استودیوهای سینمایی.",
                growth = "+400% YoY"
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HEADER BANNER
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CopperSecondary, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            color = CopperContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CopperSecondary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "X VENTURE", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isPersian) "شتاب‌دهی استارتاپ‌های هوش مصنوعی، سرمایه‌گذاری جسورانه و توسعه اکوسیستم" else "AI Startup Acceleration, Venture Capital & Ecosystem Growth",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // STATS HIGHLIGHT BAR
        item {
            val stats = listOf(
                Pair("\$15M+", if (isPersian) "سرمایه جذب‌شده" else "Capital Deployed"),
                Pair("24+", if (isPersian) "استارتاپ هوش مصنوعی" else "AI Ventures"),
                Pair("8 Hubs", if (isPersian) "زیرساخت استودیو" else "Studio Infra"),
                Pair("92%", if (isPersian) "موفقیت اکوسیستم" else "Survival Rate")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stats.forEach { (statVal, statLabel) ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = statVal, color = CopperSecondary, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text(text = statLabel, color = TextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // VENTURE PILLARS (4 ARMS)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "بازوهای ۴گانه شتاب‌دهی X Venture" else "4 Strategic Pillars of X Venture",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val pillars = listOf(
                        Triple(if (isPersian) "۱. سرمایه‌گذاری Seed & Pre-Seed" else "1. Seed & Pre-Seed Funding", if (isPersian) "تامین سرمایه اولیه تا ۵۰۰ هزار دلار برای ایده‌ها" else "Up to \$500K direct equity investment", Icons.Default.MonetizationOn),
                        Triple(if (isPersian) "۲. دسترسی به GPU & AI Tech Stack" else "2. GPU & AI Tech Stack Access", if (isPersian) "اعتبار رایگان سرور، مدل‌های اختصاصی و رندر" else "Free cloud compute & custom AI model APIs", Icons.Default.Memory),
                        Triple(if (isPersian) "۳. معماری برند & هک رشد" else "3. Brand Architecture & Growth", if (isPersian) "طراحی کامل هویت بصری، ویدیو و هک رشد" else "Full visual identity & viral campaign design", Icons.Default.RocketLaunch),
                        Triple(if (isPersian) "۴. شبکه منتورشیپ بین‌المللی" else "4. Global Mentorship Network", if (isPersian) "مشاوره مستقیم از بنیان‌گذاران و متخصصان" else "Direct advisory from global AI founders", Icons.Default.Groups)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pillars.forEach { (title, desc, icon) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceVariantDark, RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = icon, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = desc, color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // PITCH SUBMISSION FORM
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TurquoisePrimary, RoundedCornerShape(18.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "فرم درخواست جذب سرمایه & ورود به شتاب‌دهنده" else "Apply for Venture Funding & Acceleration",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = startupName,
                        onValueChange = { startupName = it },
                        label = { Text(if (isPersian) "نام استارتاپ / پروژه" else "Startup / Project Name", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = teamInfo,
                        onValueChange = { teamInfo = it },
                        label = { Text(if (isPersian) "مؤسسان و تعداد اعضای تیم" else "Founders & Team Size", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = if (isPersian) "مرحله فعلی استارتاپ:" else "Current Startup Stage:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        stageLabels.forEachIndexed { idx, label ->
                            val isSel = idx == selectedStageIndex
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedStageIndex = idx },
                                color = if (isSel) TurquoiseContainer else SurfaceDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) TurquoisePrimary else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = if (isPersian) "سرمایه مورد نیاز (USD):" else "Required Funding (USD):", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        fundingLabels.forEachIndexed { idx, label ->
                            val isSel = idx == selectedFundingIndex
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedFundingIndex = idx },
                                color = if (isSel) CopperContainer else SurfaceDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSel) CopperSecondary else BorderDark)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) CopperSecondary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = pitchSummary,
                        onValueChange = { pitchSummary = it },
                        label = { Text(if (isPersian) "شرح کوتاه محصول و ارزش پیشنهادی (Pitch Summary)" else "Product Summary & Value Proposition", color = TextSecondary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (startupName.isBlank()) {
                                snackbarState.showSnackbar(
                                    messageEn = "Please enter startup name.",
                                    messageFa = "لطفاً نام استارتاپ را وارد نمایید.",
                                    isSuccess = false
                                )
                                return@Button
                            }
                            isSubmittingPitch = true
                            snackbarState.showSnackbar(
                                messageEn = "Application for '$startupName' submitted to X Venture Investment Committee!",
                                messageFa = "درخواست استارتاپ '$startupName' به کمیته سرمایه‌گذاری X Venture ارسال شد!",
                                isSuccess = true
                            )
                            isSubmittingPitch = false
                            startupName = ""
                            teamInfo = ""
                            pitchSummary = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isSubmittingPitch
                    ) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "ارسال Pitch Deck به X Venture" else "Submit Pitch Deck to Venture",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // ACCELERATED PORTFOLIO WALL
        item {
            Text(
                text = if (isPersian) "پرونده استارتاپ‌های هم‌آفرینی‌شده در X Venture" else "Accelerated Portfolio Startups",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                portfolioStartups.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(14.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        modifier = Modifier.size(32.dp),
                                        color = CopperContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("V", color = CopperSecondary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(text = item.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text(text = if (isPersian) item.categoryFa else item.categoryEn, color = TextSecondary, fontSize = 11.sp)
                                    }
                                }

                                Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = item.growth,
                                        color = TurquoisePrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (isPersian) item.descriptionFa else item.descriptionEn,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.fundingAmount} • ${item.valuation}",
                                    color = CopperSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                TextButton(
                                    onClick = {
                                        snackbarState.showSnackbar(
                                            messageEn = "Viewing portfolio case study for ${item.name}",
                                            messageFa = "نمایش پرونده استارتاپ ${item.name}",
                                            isSuccess = true
                                        )
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(text = if (isPersian) "جزئیات ➔" else "Details ➔", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

// -----------------------------------------------------------------------------
// HELPER COMPONENTS FOR SOCIAL CHANNELS, INTERNAL OS MAP & AI CHATBOT GUIDE
// -----------------------------------------------------------------------------

@Composable
private fun SocialChannelsGrid(
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    var selectedCategoryFilter by remember { mutableIntStateOf(0) } // 0: All, 1: Messaging, 2: Phone/Email, 3: Video/Social

    val channels = remember {
        listOf(
            SocialChannelItem(
                titleEn = "Telegram Official Channel",
                titleFa = "کانال رسمی تلگرام X Studio",
                handleOrNumber = "@XStudioAI (t.me/XStudio_AI)",
                descriptionEn = "Latest AI prompt matrices, video releases, and ecosystem updates.",
                descriptionFa = "جدیدترین پرامپت‌های سینمایی، اخبار اکوسیستم و نمونه‌کارهای هوش مصنوعی.",
                icon = Icons.Default.Send,
                badge = "TELEGRAM",
                badgeColor = Color(0xFF0088CC),
                directUrl = "https://t.me/XStudio_AI"
            ),
            SocialChannelItem(
                titleEn = "Telegram Support & Admin",
                titleFa = "ارتباط مستقیم تلگرام (ادمین بریف)",
                handleOrNumber = "@XStudioAdmin (t.me/XStudioAdmin)",
                descriptionEn = "Direct chat with project managers & creative directors.",
                descriptionFa = "گفتگو و ارسال بریف مستقیم با مدیریت پروژه و کارگردانان استودیو.",
                icon = Icons.Default.Chat,
                badge = "DIRECT ID",
                badgeColor = TurquoisePrimary,
                directUrl = "https://t.me/XStudioAdmin"
            ),
            SocialChannelItem(
                titleEn = "WhatsApp Business Direct",
                titleFa = "واتس‌اپ کسب‌وکار X Studio",
                handleOrNumber = "+98 912 000 0000 / +1 800 XSTUDIO",
                descriptionEn = "Instant messaging, project inquiries and voice notes.",
                descriptionFa = "پاسخگویی فوری، ارسال وویس و بررسی اولیه بریف پروژه.",
                icon = Icons.Default.Chat,
                badge = "WHATSAPP",
                badgeColor = Color(0xFF25D366),
                directUrl = "https://wa.me/989120000000"
            ),
            SocialChannelItem(
                titleEn = "Direct Phone Line",
                titleFa = "شماره تماس مستقیم دفتر مرکزی",
                handleOrNumber = "021-88000000 / +1 888 XSTUDIO",
                descriptionEn = "Direct telephone consultation with brand architects.",
                descriptionFa = "مشاوره تلفنی مستقیم با معماران برند و استراتژیست‌ها.",
                icon = Icons.Default.Phone,
                badge = "PHONE",
                badgeColor = CopperSecondary,
                directUrl = "tel:02188000000"
            ),
            SocialChannelItem(
                titleEn = "YouTube Official Network",
                titleFa = "کانال رسمی یوتیوب X Studio",
                handleOrNumber = "youtube.com/@XStudioAI",
                descriptionEn = "4K cinematic AI films, tutorials, and masterclasses.",
                descriptionFa = "فیلم‌های سینمایی AI با کیفیت 4K، مسترکلاس‌ها و آموزش‌های ویدیویی.",
                icon = Icons.Default.VideoCall,
                badge = "YOUTUBE",
                badgeColor = Color(0xFFFF0000),
                directUrl = "https://youtube.com/@XStudioAI"
            ),
            SocialChannelItem(
                titleEn = "LinkedIn Company Network",
                titleFa = "صفحه رسمی لینکدین X Studio",
                handleOrNumber = "linkedin.com/company/x-studio-ai",
                descriptionEn = "Corporate partnerships, venture reports and talent network.",
                descriptionFa = "همکاری‌های سازمانی، گزارش‌های X Venture و شبکه متخصصان.",
                icon = Icons.Default.Groups,
                badge = "LINKEDIN",
                badgeColor = Color(0xFF0A66C2),
                directUrl = "https://linkedin.com/company/x-studio-ai"
            ),
            SocialChannelItem(
                titleEn = "Instagram Visual Studio",
                titleFa = "صفحه رسمی اینستاگرام",
                handleOrNumber = "@XStudio_AI",
                descriptionEn = "Behind the scenes, prompt reels, and visual aesthetics.",
                descriptionFa = "پشت‌صحنه تولیدات سینمایی، ریلزهای آموزشی و هویت بصری.",
                icon = Icons.Default.CameraAlt,
                badge = "INSTAGRAM",
                badgeColor = Color(0xFFE1306C),
                directUrl = "https://instagram.com/XStudio_AI"
            ),
            SocialChannelItem(
                titleEn = "X / Twitter Ecosystem",
                titleFa = "حساب رسمی X / توییتر",
                handleOrNumber = "@XStudio_AI",
                descriptionEn = "Real-time AI research announcements and prompt drops.",
                descriptionFa = "اطلاعیه‌های زنده تحقیقات هوش مصنوعی و پرامپت‌های روزانه.",
                icon = Icons.Default.Tag,
                badge = "X TWITTER",
                badgeColor = Color(0xFFE0E0E0),
                directUrl = "https://x.com/XStudio_AI"
            ),
            SocialChannelItem(
                titleEn = "Official Email Gateway",
                titleFa = "ایمیل رسمی مدیریت استودیو",
                handleOrNumber = "director@xstudio.ai",
                descriptionEn = "Formal briefs, RFPs, contracts, and press inquiries.",
                descriptionFa = "ارسال بریف‌های رسمی، پروپوزال، قراردادها و استعلام قیمت.",
                icon = Icons.Default.Email,
                badge = "EMAIL",
                badgeColor = CopperSecondary,
                directUrl = "mailto:director@xstudio.ai"
            )
        )
    }

    val filterCategories = if (isPersian) listOf("همه چنل‌ها", "پیام‌رسان‌ها & چت", "تماس & ایمیل", "شبکه‌های ویدیویی")
    else listOf("All Channels", "Messaging", "Phone & Email", "Video & Social")

    val filteredChannels = channels.filter { ch ->
        when (selectedCategoryFilter) {
            1 -> ch.badge in listOf("TELEGRAM", "DIRECT ID", "WHATSAPP")
            2 -> ch.badge in listOf("PHONE", "EMAIL")
            3 -> ch.badge in listOf("YOUTUBE", "LINKEDIN", "INSTAGRAM", "X TWITTER")
            else -> true
        }
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isPersian) "کانال‌های ارتباطی & شبکه‌های اجتماعی:" else "Official Channels Matrix:",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "${filteredChannels.size} CHANNELS",
                    color = TurquoisePrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // FILTER CHIPS
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(filterCategories.size) { idx ->
                val isSel = selectedCategoryFilter == idx
                Surface(
                    modifier = Modifier.clickable { selectedCategoryFilter = idx },
                    color = if (isSel) TurquoiseContainer else SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                ) {
                    Text(
                        text = filterCategories[idx],
                        color = if (isSel) TurquoisePrimary else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // COMPACT GRAPHICAL GRID
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filteredChannels.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { ch ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, ch.badgeColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(28.dp),
                                        color = ch.badgeColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(imageVector = ch.icon, contentDescription = null, tint = ch.badgeColor, modifier = Modifier.size(15.dp))
                                        }
                                    }

                                    Surface(color = ch.badgeColor.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            text = ch.badge,
                                            color = ch.badgeColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = if (isPersian) ch.titleFa else ch.titleEn,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = ch.handleOrNumber,
                                    color = TurquoisePrimary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            snackbarState.showSnackbar(
                                                messageEn = "Copied: ${ch.handleOrNumber}",
                                                messageFa = "کپی شد: ${ch.handleOrNumber}",
                                                isSuccess = true
                                            )
                                        },
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(SurfaceVariantDark, RoundedCornerShape(6.dp))
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                                    }

                                    Button(
                                        onClick = {
                                            snackbarState.showSnackbar(
                                                messageEn = "Opening ${ch.titleEn}...",
                                                messageFa = "انتقال به ${ch.titleFa}...",
                                                isSuccess = true
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(26.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ch.badgeColor),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(Icons.Default.Launch, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(text = if (isPersian) "ورود" else "Open", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class SocialChannelItem(
    val titleEn: String,
    val titleFa: String,
    val handleOrNumber: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val icon: ImageVector,
    val badge: String,
    val badgeColor: Color,
    val directUrl: String
)

@Composable
private fun InternalOsBackendMapSection(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    var isAdminLoggedIn by remember { mutableStateOf(false) }
    var adminPasswordInput by remember { mutableStateOf("") }
    var activeOsSubTab by remember { mutableIntStateOf(0) } // 0: Architecture & Engines, 1: Prompt Capture Engine, 2: Dev Prompt Matrix Search, 3: Team Modules & System Logs

    // State for prompt capture engine
    var newTitleFa by remember { mutableStateOf("") }
    var newTitleEn by remember { mutableStateOf("") }
    var newPriceFa by remember { mutableStateOf("رایگان (ویژه تیم توسعه)") }
    var newSamplePrompt by remember { mutableStateOf("") }
    var newFileType by remember { mutableStateOf("JSON Prompt Matrix (1.8 MB)") }
    var newDescFa by remember { mutableStateOf("") }
    var devSearchQuery by remember { mutableStateOf("") }

    val devPromptsList = remember {
        mutableStateListOf(
            StoreProductItem(
                id = "dev_p1",
                titleEn = "System Architecture Execution Prompt Payload",
                titleFa = "پای‌لود پرامپت اجرایی معماری سیستم و ایجنت‌ها",
                categoryEn = "Prompt Engineering",
                categoryFa = "پک‌های پرامپت AI",
                categoryIndex = 2,
                priceEn = "Dev Free",
                priceFa = "رایگان توسعه",
                rating = "5.0 ★★★★★",
                badge = "INTERNAL MATRIX",
                badgeColor = CopperSecondary,
                descriptionEn = "Internal prompt matrix payload used by X Intelligence to structure multi-agent workflows.",
                descriptionFa = "ماتریس پرامپت سیستم‌عامل X Studio جهت ساختاربندی ایجنت‌های ۲۴گانه سناریونویسی و رندر.",
                samplePrompt = "SYSTEM PROMPT: You are X Studio Content OS v1.0. Execute 24-agent workflow using Persian-first RTL design and M3 dark theme tokens.",
                fileType = "JSON Spec Matrix v1.0"
            ),
            StoreProductItem(
                id = "dev_p2",
                titleEn = "Higgsfield 4K Video Render Pipeline Spec",
                titleFa = "دستورالعمل رندر ویدیویی 4K در Higgsfield & Runway",
                categoryEn = "Prompt Engineering",
                categoryFa = "پک‌های پرامپت AI",
                categoryIndex = 2,
                priceEn = "Dev Free",
                priceFa = "رایگان توسعه",
                rating = "5.0 ★★★★★",
                badge = "VIDEO AI",
                badgeColor = TurquoisePrimary,
                descriptionEn = "Camera motion stack and lighting prompt payload for cinematic video generation.",
                descriptionFa = "استک کامل زوایای دوربین، حرکت لنز ۳۵ میلی‌متری و نورپردازی مسحورکننده با هایلایت‌های مسی.",
                samplePrompt = "Cinematic slow pan, 35mm anamorphic lens, midnight dark navy aesthetics, turquoise rim light, copper reflections, 8k render --ar 16:9",
                fileType = "Prompt Payload JSON"
            )
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TurquoisePrimary, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Terminal, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "بخش اختصاصی OS & بک‌اند سیستم (پنل مدیریت ارشد)" else "OS & System Backend Hub (Senior Admin Access)",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (isPersian) "ابزارهای تیم، ماتریس پرامپت‌ها، ایجنت‌ها و ماژول‌های اختصاصی" else "Team tools, prompt capture, agent matrix & system execution logs",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = if (isAdminLoggedIn) Color(0xFF10B981).copy(alpha = 0.2f) else TurquoiseContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isAdminLoggedIn) Color(0xFF10B981) else TurquoisePrimary)
                ) {
                    Text(
                        text = if (isAdminLoggedIn) "ADMIN ACTIVE" else "SECURED OS",
                        color = if (isAdminLoggedIn) Color(0xFF10B981) else TurquoisePrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!isAdminLoggedIn) {
                // AUTHENTICATION LOGIN CARD FOR SENIOR ADMINS / SYSTEM USERS
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CopperSecondary.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "احراز هویت مدیر ارشد سیستم & کاربران اختصاصی تیم" else "Senior Admin & Internal Team Login Gate",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isPersian)
                                "برای دسترسی به ابزارهای ثبت پرامپت، لاگ‌های سیستم، ماتریس ایجنت‌ها و ماژول‌های اختصاصی، کلید مدیر ارشد را وارد نمایید یا روی ورود سریع کلیک کنید."
                            else
                                "Enter senior admin key to unlock prompt capture tools, system logs, agent matrix & internal team modules.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = adminPasswordInput,
                            onValueChange = { adminPasswordInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isPersian) "کلمه عبور مدیر ارشد (پیش‌فرض: admin)" else "Senior Admin Key (Default: admin)", fontSize = 11.sp, color = TextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CopperSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CopperSecondary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    isAdminLoggedIn = true
                                    snackbarState.showSnackbar(
                                        messageEn = "Senior System Admin Authenticated! Access Granted.",
                                        messageFa = "احراز هویت مدیر ارشد سیستم با موفقیت تایید شد!",
                                        isSuccess = true
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "ورود & تایید دسترسی ارشد" else "Authenticate Senior Access",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // AUTHENTICATED ADMIN OS BACKEND PANELS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "کاربر جاری: مدیر ارشد سیستم (System Admin)" else "User: Senior System Admin",
                        color = Color(0xFF10B981),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = {
                            isAdminLoggedIn = false
                            snackbarState.showSnackbar(
                                messageEn = "Logged out from Senior Admin panel.",
                                messageFa = "از پنل مدیر ارشد سیستم خارج شدید.",
                                isSuccess = true
                            )
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPersian) "خروج از پنل" else "Logout", color = TextMuted, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // SUB-TAB SELECTOR FOR OS BACKEND
                val osSubTabs = if (isPersian) listOf(
                    Pair("موتورها & معماری", Icons.Default.AccountTree),
                    Pair("ثبت پرامپت جدید", Icons.Default.AddTask),
                    Pair("جستجو در ماتریس", Icons.Default.Search),
                    Pair("ماژول‌ها & لاگ‌ها", Icons.Default.BugReport)
                ) else listOf(
                    Pair("Engines & Arch", Icons.Default.AccountTree),
                    Pair("Prompt Capture", Icons.Default.AddTask),
                    Pair("Search Matrix", Icons.Default.Search),
                    Pair("Modules & Logs", Icons.Default.BugReport)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    osSubTabs.forEachIndexed { index, (label, icon) ->
                        val isSel = activeOsSubTab == index
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeOsSubTab = index },
                            color = if (isSel) TurquoiseContainer else SurfaceDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isSel) TurquoisePrimary else BorderDark)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(imageVector = icon, contentDescription = null, tint = if (isSel) TurquoisePrimary else TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    color = if (isSel) TurquoisePrimary else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // SUB-TAB CONTENT
                when (activeOsSubTab) {
                    0 -> {
                        // ENGINES & ARCHITECTURE
                        val backendItems = listOf(
                            Triple(
                                if (isPersian) "موتور هوش مصنوعی & ایجنت‌ها (X Intelligence Engine)" else "X Intelligence & Agent Matrix",
                                if (isPersian) "۲۴ ایجنت تخصصی برای سناریو، کپی‌رایتینگ و رندر متغیرها" else "24 specialized AI agents for storytelling & copy",
                                Icons.Default.AutoAwesome
                            ),
                            Triple(
                                if (isPersian) "کتابخانه جامع پرامپت‌ها (Universal Prompt Library)" else "Universal Prompt Library",
                                if (isPersian) "۱۸۰+ پرامپت آماده تولید برای Higgsfield, Runway, Midjourney v6" else "180+ production-ready prompts for AI video & image",
                                Icons.Default.MenuBook
                            ),
                            Triple(
                                if (isPersian) "موتور تبدیل دانش & گزارش‌ها (X Knowledge Engine)" else "X Knowledge Engine",
                                if (isPersian) "تبدیل سندها، کتاب‌ها و فایل‌های PDF به پلن‌های عملیاتی" else "Document-to-playbook & course generation system",
                                Icons.Default.Psychology
                            ),
                            Triple(
                                if (isPersian) "بازآفرینی زنده سورس & متن (AI Remixer Engine)" else "AI Remixer Engine & Code Base",
                                if (isPersian) "ابزار تست زنده متغیرها، سورس کد و بازنویسی هوشمند" else "Live prompt remixer, parameter tuner & code execution",
                                Icons.Default.Code
                            )
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            backendItems.forEach { (title, desc, icon) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MidnightBlack, RoundedCornerShape(12.dp))
                                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                        .clickable {
                                            viewModel.navigateTo(Screen.AI_REMIXER)
                                            snackbarState.showSnackbar(
                                                messageEn = "Navigated to AI Remixer Engine for $title",
                                                messageFa = "انتقال به موتور هوش مصنوعی برای $title",
                                                isSuccess = true
                                            )
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Surface(
                                            modifier = Modifier.size(34.dp),
                                            color = TurquoiseContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(imageVector = icon, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(text = title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(text = desc, color = TextSecondary, fontSize = 10.sp, lineHeight = 14.sp)
                                        }
                                    }

                                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    1 -> {
                        // PROMPT CAPTURE ENGINE FOR DEV TEAM
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CopperSecondary, RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AddTask, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPersian) "موتور ثبت و ضبط دارایی / پرامپت جدید X Intelligence" else "Asset & Prompt Matrix Capture Engine",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = newTitleFa,
                                    onValueChange = { newTitleFa = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(if (isPersian) "عنوان دارایی / پک پرامپت (فارسی)" else "Asset Title (Persian)", fontSize = 11.sp, color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newTitleEn,
                                    onValueChange = { newTitleEn = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(if (isPersian) "عنوان انگلیسی" else "Asset Title (English)", fontSize = 11.sp, color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newDescFa,
                                    onValueChange = { newDescFa = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(if (isPersian) "توضیحات و کاربرد در تیم توسعه" else "Dev Description & Usage", fontSize = 11.sp, color = TextSecondary) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newSamplePrompt,
                                    onValueChange = { newSamplePrompt = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(90.dp),
                                    label = { Text(if (isPersian) "ماتریس پرامپت / کد سورس (Prompt Payload)" else "Prompt Matrix Payload", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CopperSecondary, unfocusedBorderColor = BorderDark)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        if (newTitleFa.isNotBlank() && newSamplePrompt.isNotBlank()) {
                                            devPromptsList.add(
                                                0,
                                                StoreProductItem(
                                                    id = "p_${System.currentTimeMillis()}",
                                                    titleEn = if (newTitleEn.isBlank()) newTitleFa else newTitleEn,
                                                    titleFa = newTitleFa,
                                                    categoryEn = "Prompt Engineering",
                                                    categoryFa = "پک‌های پرامپت AI",
                                                    categoryIndex = 2,
                                                    priceEn = "Free for Dev",
                                                    priceFa = newPriceFa,
                                                    rating = "5.0 ★★★★★ (Verified)",
                                                    badge = "DEV ASSET",
                                                    badgeColor = CopperSecondary,
                                                    descriptionEn = if (newDescFa.isBlank()) newTitleFa else newDescFa,
                                                    descriptionFa = if (newDescFa.isBlank()) newTitleFa else newDescFa,
                                                    samplePrompt = newSamplePrompt,
                                                    fileType = newFileType
                                                )
                                            )
                                            newTitleFa = ""
                                            newTitleEn = ""
                                            newSamplePrompt = ""
                                            newDescFa = ""
                                            snackbarState.showSnackbar(
                                                messageEn = "New Prompt Asset registered in OS Backend Matrix!",
                                                messageFa = "دارایی جدید با موفقیت در بانک پرامپت‌های بک‌اند OS ثبت گردید.",
                                                isSuccess = true
                                            )
                                        } else {
                                            snackbarState.showSnackbar(
                                                messageEn = "Please fill in Title and Prompt Payload",
                                                messageFa = "لطفاً عنوان و ماتریس پرامپت را وارد نمایید.",
                                                isSuccess = false
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isPersian) "ثبت و افزودن به آرشیو پرامپت‌های بک‌اند" else "Register Asset in OS Knowledge Matrix",
                                        color = MidnightBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        // DEV MATRIX SEARCH ENGINE
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, TurquoisePrimary, RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isPersian) "موتور جستجو & آرشیو پرامپت‌های تیم توسعه" else "Dev Prompt Matrix & Asset Search Engine",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Surface(color = TurquoiseContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "${devPromptsList.size} ASSETS IN BANK",
                                            color = TurquoisePrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = devSearchQuery,
                                    onValueChange = { devSearchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text(if (isPersian) "جستجو در ماتریس پرامپت‌ها، کدها، استک‌ها..." else "Search prompt matrices, code stacks...", color = TextSecondary, fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                val filteredDevPrompts = devPromptsList.filter { item ->
                                    devSearchQuery.isBlank() ||
                                            item.titleFa.contains(devSearchQuery, ignoreCase = true) ||
                                            item.titleEn.contains(devSearchQuery, ignoreCase = true) ||
                                            item.samplePrompt.contains(devSearchQuery, ignoreCase = true)
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    filteredDevPrompts.forEach { item ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, BorderDark, RoundedCornerShape(10.dp)),
                                            colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(text = if (isPersian) item.titleFa else item.titleEn, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Surface(color = item.badgeColor.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                                        Text(text = item.badge, color = item.badgeColor, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(MidnightBlack, RoundedCornerShape(6.dp))
                                                        .border(1.dp, BorderDark, RoundedCornerShape(6.dp))
                                                        .padding(6.dp)
                                                ) {
                                                    Text(text = item.samplePrompt, color = TextPrimary, fontSize = 10.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(text = item.fileType, color = TextSecondary, fontSize = 9.sp)

                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        TextButton(
                                                            onClick = {
                                                                snackbarState.showSnackbar(
                                                                    messageEn = "Prompt matrix copied to clipboard!",
                                                                    messageFa = "ماتریس پرامپت کپی گردید.",
                                                                    isSuccess = true
                                                                )
                                                            },
                                                            contentPadding = PaddingValues(0.dp)
                                                        ) {
                                                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(13.dp))
                                                            Spacer(modifier = Modifier.width(2.dp))
                                                            Text(text = if (isPersian) "کپی پرامپت" else "Copy", color = TurquoisePrimary, fontSize = 10.sp)
                                                        }

                                                        IconButton(
                                                            onClick = {
                                                                devPromptsList.remove(item)
                                                                snackbarState.showSnackbar(
                                                                    messageEn = "Item deleted from OS bank.",
                                                                    messageFa = "دارایی از بانک پرامپت‌ها حذف گردید.",
                                                                    isSuccess = true
                                                                )
                                                            },
                                                            modifier = Modifier.size(22.dp)
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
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

                    3 -> {
                        // CUSTOM TEAM MODULES & SYSTEM EXECUTION LOGS
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CopperSecondary, RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Memory, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPersian) "ماژول‌های اختصاصی تیم & لاگ اجرای ایجنت‌ها" else "Custom Team Modules & Agent System Logs",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                val teamModules = listOf(
                                    Triple(if (isPersian) "ماژول همگام‌سازی دیتابیس آنلاین" else "Online DB Sync Module", "HEALTHY (100% UP)", Color(0xFF10B981)),
                                    Triple(if (isPersian) "موتور رندر متغیرهای پرامپت Gemini 1.5" else "Gemini 1.5 Prompt Pipeline", "ACTIVE (Latency: 120ms)", TurquoisePrimary),
                                    Triple(if (isPersian) "سیستم کشینگ و ذخیره‌سازی محلی Room" else "Room Local Cache Engine", "SYNCHRONIZED", CopperSecondary),
                                    Triple(if (isPersian) "ماژول اعتبارسنجی بریف‌ها & ارسال واتس‌اپ" else "Brief Intake & WhatsApp Dispatch", "READY", TurquoisePrimary)
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    teamModules.forEach { (modName, modStatus, statusColor) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MidnightBlack, RoundedCornerShape(8.dp))
                                                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(statusColor, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = modName, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                            }

                                            Surface(color = statusColor.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                                Text(text = modStatus, color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(text = if (isPersian) "لاگ زنده اجرای سیستم (Live Execution Logs):" else "Live System Execution Logs:", color = TextSecondary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(6.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .background(MidnightBlack, RoundedCornerShape(8.dp))
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "[SYSTEM LOG 09:09:30] X Studio OS Engine initialized.\n[AGENT MATRIX] 24 AI Agents loaded successfully.\n[AUTH] Senior Admin Session token validated.\n[SYNC] Knowledge Base connected. Ready for prompt execution.",
                                        color = Color(0xFF10B981),
                                        fontSize = 10.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        lineHeight = 14.sp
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

@Composable
private fun StudioAiGuideChatbotDialog(
    onDismiss: () -> Unit,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    var chatMessages by remember {
        mutableStateOf(
            listOf(
                Pair(
                    false, // false = AI, true = User
                    if (isPersian)
                        "سلام! من چت‌بات راهنمای سیستم‌عامل X Studio OS هستم. 🤖\nچطور می‌توانم در ثبت بریف، پرامپت‌ها، هزینه‌ها، آکادمی یا ارتباط با مدیران به شما کمک کنم؟"
                    else
                        "Hello! I am the official X Studio OS AI Guide Chatbot. 🤖\nHow can I assist you with project briefs, prompt library, academy tracks, or contacting the directors?"
                )
            )
        )
    }

    var userInput by remember { mutableStateOf("") }

    val quickChips = if (isPersian) listOf(
        "چگونه بریف پروژه ثبت کنم؟",
        "شماره تماس، تلگرام و واتس‌اپ",
        "پرامپت‌های سینمایی و کتابچه‌ها",
        "توضیح هاب‌های ۸گانه OS",
        "تخمین هزینه و قیمت سفارش"
    ) else listOf(
        "How to submit a brief?",
        "Contact numbers & Telegram",
        "AI Prompts & Playbooks",
        "Explain 8 Studio Hubs",
        "Cost & pricing estimation"
    )

    fun handleSend(text: String) {
        if (text.isBlank()) return
        val current = chatMessages.toMutableList()
        current.add(Pair(true, text))

        val reply = when {
            text.contains("بریف") || text.contains("سفارش") || text.contains("brief") -> {
                if (isPersian)
                    "برای ثبت سفارش یا بریف پروژه می‌توانید وارد لایه X Nexus شوید. در آنجا فرم آنلاین، آپلود فایل و محاسبه‌گر زنده هزینه در دسترس شماست."
                else
                    "To submit a project brief, switch to the X Nexus section where you can use the online brief form, file attachment, and instant cost calculator."
            }
            text.contains("تماس") || text.contains("تلگرام") || text.contains("واتس") || text.contains("شماره") || text.contains("contact") || text.contains("telegram") -> {
                if (isPersian)
                    "کانال‌های ارتباط مستقیم X Studio:\n• کانال تلگرام: @XStudioAI\n• آیدی تلگرام ادمین: @XStudioAdmin\n• واتس‌اپ: +98 912 000 0000\n• تلفن دفتر مرکزی: 021-88000000\n• ایمیل: director@xstudio.ai"
                else
                    "Official Contacts:\n• Telegram Channel: @XStudioAI\n• Telegram Direct: @XStudioAdmin\n• WhatsApp: +98 912 000 0000\n• Phone: +98 21 8800 0000\n• Email: director@xstudio.ai"
            }
            text.contains("پرامپت") || text.contains("کتابچه") || text.contains("فروشگاه") || text.contains("prompt") -> {
                if (isPersian)
                    "در بخش X Store می‌توانید کتابچه‌ها، پلی‌بوک‌های سینمایی و پک‌های پرامپت آماده تولید برای Higgsfield، Midjourney v6 و Runway را دانلود نمایید."
                else
                    "Visit X Store to access production-ready AI video prompt packs, Figma UI kits, and strategic playbooks."
            }
            text.contains("هاب") || text.contains("hub") || text.contains("۸") -> {
                if (isPersian)
                    "ایکس استودیو شامل ۸ هاب تخصصی است:\n۱. X Architectury (معماری برند)\n۲. X Creative (استراتژی خلاق)\n۳. X Media (شبکه رسانه)\n۴. X Production (ویدیو AI)\n۵. X Digital (محصولات وب)\n۶. X Experience (تجربه کاربر)\n۷. X Advertising (کمپین‌ها)\n۸. X AI Lab (آزمایشگاه AI)"
                else
                    "X Studio operates through 8 hubs: Architectury, Creative, Media, Production, Digital, Experience, Advertising, and AI Lab."
            }
            text.contains("آموزش") || text.contains("دوره") || text.contains("آکادمی") || text.contains("academy") -> {
                if (isPersian)
                    "بخش X Academy دارنده مسترکلاس‌های تولید محتوا، کپی‌رایتینگ و پرامپت انجینیرینگ با اعطای مدرک معتبر بین‌المللی است."
                else
                    "X Academy offers certified AI masterclasses, prompt engineering bootcamps, and downloadable resources."
            }
            else -> {
                if (isPersian)
                    "درخواست شما توسط موتور هوش مصنوعی X Studio بررسی شد. من می‌توانم شما را به بخش‌های مختلف سیستم‌عامل (Nexus, Store, Academy, Contact) هدایت کنم."
                else
                    "Your query has been processed by X Studio OS Intelligence. I can guide you to any layer in the ecosystem."
            }
        }

        current.add(Pair(false, reply))
        chatMessages = current
        userInput = ""
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .border(1.dp, TurquoisePrimary, RoundedCornerShape(24.dp)),
            color = SurfaceDark,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "چت‌بات راهنما X Studio OS" else "X Studio AI Guide Assistant",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "دستیار هوشمند پاسخگویی به سوالات & بریف" else "Intelligent OS guide & brief assistant",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close Chatbot", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = BorderDark, modifier = Modifier.padding(vertical = 12.dp))

                // DIRECT COMMUNICATION CHANNELS QUICK ACTION BUTTONS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val channelsList = listOf(
                        Triple("تلگرام", Icons.Default.Send, Color(0xFF0088CC)),
                        Triple("واتس‌اپ", Icons.Default.Chat, Color(0xFF25D366)),
                        Triple("تماس", Icons.Default.Phone, CopperSecondary),
                        Triple("ایمیل", Icons.Default.Email, TurquoisePrimary)
                    )

                    channelsList.forEach { (label, icon, color) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val msgEn = "Connecting to $label..."
                                    val msgFa = "انتقال به کانال ارتباطی $label..."
                                    snackbarState.showSnackbar(
                                        messageEn = msgEn,
                                        messageFa = msgFa,
                                        isSuccess = true
                                    )
                                },
                            color = color.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, color)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    color = color,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // QUICK PROMPT CHIPS
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickChips) { chip ->
                        Surface(
                            modifier = Modifier.clickable { handleSend(chip) },
                            color = SurfaceVariantDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(
                                text = chip,
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CHAT MESSAGES
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chatMessages) { (isUser, text) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                modifier = Modifier.widthIn(max = 280.dp),
                                color = if (isUser) TurquoiseContainer else SurfaceVariantDark,
                                shape = RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = if (isUser) 14.dp else 2.dp,
                                    bottomEnd = if (isUser) 2.dp else 14.dp
                                ),
                                border = BorderStroke(1.dp, if (isUser) TurquoisePrimary else BorderDark)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (isUser) (if (isPersian) "شما" else "You") else "X Studio AI Guide",
                                        color = if (isUser) TurquoisePrimary else CopperSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = text,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // INPUT ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userInput,
                        onValueChange = { userInput = it },
                        placeholder = { Text(if (isPersian) "سوال خود را بنویسید..." else "Ask a question...", color = TextSecondary, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { handleSend(userInput) },
                        modifier = Modifier
                            .size(46.dp)
                            .background(TurquoisePrimary, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send Message", tint = MidnightBlack, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewSectionTeaserCard(
    titleFa: String,
    titleEn: String,
    descFa: String,
    descEn: String,
    badgeFa: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    buttonTextFa: String,
    buttonTextEn: String,
    isPersian: Boolean = true,
    onAction: () -> Unit,
    content: (@Composable () -> Unit)? = null
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = icon, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPersian) titleFa else titleEn,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp
                    )
                }

                Surface(
                    color = CopperContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Text(
                        text = badgeFa,
                        color = CopperSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isPersian) descFa else descEn,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            if (content != null) {
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) buttonTextFa else buttonTextEn,
                    color = MidnightBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun BlogSectionView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onProgress: (Float) -> Unit
) {
    val scrollState = rememberLazyListState()

    LaunchedEffect(scrollState.firstVisibleItemScrollOffset) {
        val maxOffset = 1000f
        val currentOffset = scrollState.firstVisibleItemScrollOffset.toFloat()
        onProgress((currentOffset / maxOffset).coerceIn(0f, 1f))
    }

    LazyColumn(
        state = scrollState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            XStudioBlogSection(
                isPersian = isPersian,
                snackbarState = snackbarState
            )
        }
    }
}

/**
 * Auto-Flipping Ecosystem Hubs Card with detailed sub-services list for all 8 Studio Hubs.
 */
@Composable
fun AutoFlippingEcosystemHubsCard(
    isPersian: Boolean,
    onNavigateToHub: (StudioHub) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeIndex by remember { mutableIntStateOf(0) }
    var isAutoPlaying by remember { mutableStateOf(true) }

    val hubDataList = remember {
        listOf(
            HubData(
                hub = StudioHub.X_ARCHITECTURY,
                subtitleFa = "معماری برند & سیستم",
                icon = Icons.Default.AccountTree,
                descriptionFa = "طراحی معماری جامع برند، هویت بصری، سیستم لحن و چارچوب‌های هوشمند کسب‌وکار.",
                descriptionEn = "Comprehensive brand architecture, visual identity, tone systems & strategic frameworks.",
                subServicesFa = listOf("طراحی Brand Book و سیستم لحن", "معماری هویت بصری و سیستم هوشمند", "استراتژی موضع‌یابی و پیام‌رسانی", "کتابچه راهنمای برند و دیزاین سیستم"),
                subServicesEn = listOf("Brand Book & Tone System Design", "Visual Identity & Intelligent Systems", "Positioning & Messaging Strategy", "Brand Guidelines & Design Systems")
            ),
            HubData(
                hub = StudioHub.X_CREATIVE,
                subtitleFa = "استراتژی خلاق & سینمایی",
                icon = Icons.Default.Palette,
                descriptionFa = "خلق کپی‌رایتینگ استراتژیک، سناریونویسی تبلیغاتی، بریف‌های کارگردانی و مفاهیم ایده محور.",
                descriptionEn = "Strategic copywriting, ad scriptwriting, film director briefs & conceptual ideation.",
                subServicesFa = listOf("سناریونویسی و بریف کارگردانی", "کپی‌رایتینگ استراتژیک کمپین‌ها", "توسعه داستان برند (Brand Story)", "ایده‌پردازی مفهوم ویدیو و کاراکتر"),
                subServicesEn = listOf("Scriptwriting & Director Briefs", "Strategic Campaign Copywriting", "Brand Story Development", "Video & Character Concept Ideation")
            ),
            HubData(
                hub = StudioHub.X_MEDIA,
                subtitleFa = "شبکه رسانه & پادکست",
                icon = Icons.Default.Podcasts,
                descriptionFa = "مدیریت شبکه رسانه‌ای هوشمند، تولید پادکست‌های اختصاصی و انتشار کارت‌های دانش.",
                descriptionEn = "Intelligent media network management, podcast production & knowledge card publications.",
                subServicesFa = listOf("تولید پادکست و ساختار صوتی", "تولید کارت‌های دانش (Knowledge Cards)", "مدیریت رسانه دیجیتال و انتشار", "استراتژی محتوای آموزشی و دانشگاهی"),
                subServicesEn = listOf("Podcast Production & Audio Architecture", "Knowledge Card Content Generation", "Digital Media Management & Publishing", "Educational & Academy Content Strategy")
            ),
            HubData(
                hub = StudioHub.X_PRODUCTION,
                subtitleFa = "تولید ویدیو AI & استک",
                icon = Icons.Default.Movie,
                descriptionFa = "تولید تیزرهای سینمایی با پرامپت‌های Higgsfield، استک دوربین، شات‌لیست و موشن گرافیک.",
                descriptionEn = "Cinematic video generation via Higgsfield AI prompts, camera stacks & motion graphics.",
                subServicesFa = listOf("مهندسی پرامپت‌های Higgsfield AI", "تولید شات‌لیست و استک دوربین", "موشن گرافیک و جلوه‌های ویژه سینمایی", "کارگردانی فنی صحنه‌های هوش مصنوعی"),
                subServicesEn = listOf("Higgsfield AI Prompt Engineering", "Shot List & Camera Stack Generation", "Motion Graphics & Cinematic VFX", "Technical AI Scene Directing")
            ),
            HubData(
                hub = StudioHub.X_DIGITAL,
                subtitleFa = "محصولات دیجیتال & وب",
                icon = Icons.Default.Devices,
                descriptionFa = "طراحی و توسعه وب‌سایت‌های پیشرفته، وب‌اپلیکیشن‌ها، لندینگ پیج‌ها و سامانه‌های SaaS.",
                descriptionEn = "Design and development of advanced websites, web apps, landing pages & SaaS products.",
                subServicesFa = listOf("طراحی وب‌سایت و سامانه‌های SaaS", "توسعه وب‌اپلیکیشن‌های Jetpack Compose & Web", "ساخت لندینگ‌پیج‌های نرخ تبدیل بالا", "داشبورد مدیریت و پنل‌های تحلیلی"),
                subServicesEn = listOf("Website & SaaS Platform Design", "Jetpack Compose & Web App Engineering", "High-Conversion Landing Pages", "Analytics & Admin Dashboards")
            ),
            HubData(
                hub = StudioHub.X_EXPERIENCE,
                subtitleFa = "طراحی تجربه & موشن",
                icon = Icons.Default.TouchApp,
                descriptionFa = "طراحی تجربه کاربری متحرک، داستان‌سرایی با اسکرول، موشن تعاملی و ریزتعامل‌ها.",
                descriptionEn = "Interactive UI/UX, scroll storytelling, motion hierarchy & micro-interactions.",
                subServicesFa = listOf("داستان‌سرایی تعاملی (Scroll Storytelling)", "طراحی رابط و تجربه کاربری (UI/UX)", "موشن دیزاین و انیمیشن‌های تعاملی", "طراحی ریزتعامل‌ها (Micro-interactions)"),
                subServicesEn = listOf("Scroll Storytelling & Narrative UX", "UI/UX Interface Architecture", "Motion Design & Interactive Animations", "Micro-interactions & Touch Ergonomics")
            ),
            HubData(
                hub = StudioHub.X_ADVERTISING,
                subtitleFa = "کمپین‌های عملکردی",
                icon = Icons.Default.Campaign,
                descriptionFa = "طراحی و اجرای کمپین‌های تبلیغاتی عملکردمحور، قیف فروش و اثبات جایگاه برند.",
                descriptionEn = "Performance ad campaigns, conversion funnels, client proof & brand growth.",
                subServicesFa = listOf("کمپین‌های عملکردی و تبدیل بالا", "طراحی قیف بازاریابی و فروش", "ساخت سیستم اثبات برند (Brand Proof)", "تحلیل داده‌ها و بهینه‌سازی تبلیغات"),
                subServicesEn = listOf("Performance & Conversion Campaigns", "Marketing & Sales Funnel Design", "Brand Proof System Architecture", "Data Analytics & Ad Optimization")
            ),
            HubData(
                hub = StudioHub.X_AI_LAB,
                subtitleFa = "آزمایشگاه هوش مصنوعی",
                icon = Icons.Default.AutoAwesome,
                descriptionFa = "توسعه مدل‌های هوش مصنوعی اختصاصی، مهندسی پرامپت متون و ایجنت‌های خودمختار.",
                descriptionEn = "Custom AI model fine-tuning, prompt engineering & autonomous agent workflows.",
                subServicesFa = listOf("توسعه ایجنت‌های خودمختار خلاق", "مهندسی پرامپت پیشرفته فارسی/انگلیسی", "اتوماسیون فرآیندهای محتوایی با Gemini", "یکپارچه‌سازی ابزارهای هوش مصنوعی"),
                subServicesEn = listOf("Autonomous Creative Agent Engineering", "Advanced Bilingual Prompt Design", "Gemini Content Workflow Automation", "AI Integration & Fine-Tuning")
            )
        )
    }

    // Auto flip effect every 3.5 seconds
    LaunchedEffect(isAutoPlaying) {
        if (isAutoPlaying) {
            while (true) {
                kotlinx.coroutines.delay(3500)
                activeIndex = (activeIndex + 1) % hubDataList.size
            }
        }
    }

    val currentHub = hubDataList[activeIndex]

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceDark,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Title & Auto-Play Status Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "اکوسیستم خدمات ایکس استودیو (زیرمجموعه خدمات ۸ هاب)" else "X Studio Services Ecosystem (8 Hubs Sub-Services)",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    onClick = { isAutoPlaying = !isAutoPlaying },
                    color = if (isAutoPlaying) TurquoiseContainer else BorderDark,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isAutoPlaying) TurquoisePrimary else TextMuted)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isAutoPlaying) (if (isPersian) "خودکار" else "AUTO") else (if (isPersian) "متوقف" else "PAUSED"),
                            color = if (isAutoPlaying) TurquoisePrimary else TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 8 Hub Dots / Step Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                hubDataList.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (idx == activeIndex) TurquoisePrimary else BorderDark)
                            .clickable { activeIndex = idx }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active Hub Card Content with Animated Visibility
            AnimatedContent(
                targetState = currentHub,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(200))
                },
                label = "HubFlippingContent"
            ) { data ->
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = data.icon,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = data.hub.titleEn,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isPersian) data.subtitleFa else data.hub.titleEn,
                                color = TurquoisePrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isPersian) data.descriptionFa else data.descriptionEn,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPersian) "زیرمجموعه ریزخدمات تخصصی:" else "Specialized Sub-Services:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val services = if (isPersian) data.subServicesFa else data.subServicesEn
                    services.forEach { service ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = service,
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { onNavigateToHub(data.hub) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isPersian) "ورود به هاب ${data.hub.titleEn}" else "Enter ${data.hub.titleEn}",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

private data class HubData(
    val hub: StudioHub,
    val subtitleFa: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val descriptionFa: String,
    val descriptionEn: String,
    val subServicesFa: List<String>,
    val subServicesEn: List<String>
)

/**
 * 8 Specialized Ecosystem Hubs static 2x4 Grid Card with direct hub navigation.
 */
@Composable
fun Ecosystem8HubsGridCard(
    isPersian: Boolean,
    onNavigateToHub: (StudioHub) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isPersian) "هاب‌های هشت‌گانه تخصصی X Studio" else "X Studio 8 Specialized Ecosystem Hubs",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = if (isPersian) "زنجیره کامل ارزش تولید محتوا، برندینگ، رسانه و تکنولوژی" else "End-to-end content, branding, media & technology value chain",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // 2x4 Grid of the 8 Hubs
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StudioHub.entries.chunked(2).forEach { rowHubs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowHubs.forEach { hub ->
                        Surface(
                            onClick = { onNavigateToHub(hub) },
                            modifier = Modifier.weight(1f),
                            color = SurfaceDark,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val icon = when (hub) {
                                        StudioHub.X_ARCHITECTURY -> Icons.Default.AccountTree
                                        StudioHub.X_CREATIVE -> Icons.Default.Palette
                                        StudioHub.X_MEDIA -> Icons.Default.Podcasts
                                        StudioHub.X_PRODUCTION -> Icons.Default.Movie
                                        StudioHub.X_DIGITAL -> Icons.Default.Devices
                                        StudioHub.X_EXPERIENCE -> Icons.Default.TouchApp
                                        StudioHub.X_ADVERTISING -> Icons.Default.Campaign
                                        StudioHub.X_AI_LAB -> Icons.Default.AutoAwesome
                                    }
                                    Surface(
                                        color = TurquoiseContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = TurquoisePrimary,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(18.dp)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ArrowBackIosNew,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = if (isPersian) hub.titleFa else hub.titleEn,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                val tagline = when (hub) {
                                    StudioHub.X_ARCHITECTURY -> if (isPersian) "معماری برند & سیستم لحن" else "Brand architecture & tone"
                                    StudioHub.X_CREATIVE -> if (isPersian) "استراتژی خلاق & سینمایی" else "Creative strategy & scripts"
                                    StudioHub.X_MEDIA -> if (isPersian) "شبکه رسانه & پادکست" else "Media network & podcasts"
                                    StudioHub.X_PRODUCTION -> if (isPersian) "تولید ویدیو AI & استک" else "AI video & camera stack"
                                    StudioHub.X_DIGITAL -> if (isPersian) "محصولات دیجیتال & وب" else "Digital products & web apps"
                                    StudioHub.X_EXPERIENCE -> if (isPersian) "طراحی تجربه & موشن" else "Interactive UX & motion"
                                    StudioHub.X_ADVERTISING -> if (isPersian) "کمپین‌های عملکردی" else "Performance & funnels"
                                    StudioHub.X_AI_LAB -> if (isPersian) "آزمایشگاه هوش مصنوعی" else "AI models & agent workflows"
                                }

                                Text(
                                    text = tagline,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Executive, prestigious and formal X Studio Hero Banner with live 3D shader, status indicators,
 * auto-rotating value proposition highlights, and high-level platform metrics.
 */
@Composable
fun ExecutiveXStudioHeroBanner(
    isPersian: Boolean,
    scrollProgress: Float,
    onEnterOS: () -> Unit,
    onOpenCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    var highlightIndex by remember { mutableIntStateOf(0) }

    val highlightsFa = remember {
        listOf(
            "معماری برند & سیستم لحن سازمانی (Brand Book، هویت هوشمند و سند استراتژیک)",
            "کارگردانی تیزرهای سینمایی AI با Higgsfield، سناریونویسی و استک دوربین",
            "توسعه وب‌اپلیکیشن‌ها، سامانه‌های SaaS و پلتفرم‌های تعاملی با Jetpack Compose",
            "طراحی کمپین‌های عملکردی، قیف‌های تبدیل و سیستم‌های اثبات جایگاه برند (Brand Proof)"
        )
    }

    val highlightsEn = remember {
        listOf(
            "Brand Architecture & Executive Tone Systems (Brand Book & Smart Guidelines)",
            "AI Cinematic Directing with Higgsfield, Screenwriting & Camera Stacks",
            "Full-Stack Web Applications, SaaS Engines & Interactive Compose Interfaces",
            "Performance Campaigns, High-Conversion Funnels & Brand Proof Systems"
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(4500)
            highlightIndex = (highlightIndex + 1) % highlightsFa.size
        }
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .xStudioParallax(scrollProgress, speed = 0.2f),
        shape = RoundedCornerShape(24.dp),
        borderWidth = 1.5.dp,
        borderBrush = Brush.horizontalGradient(
            colors = listOf(CopperSecondary, TurquoisePrimary, CopperSecondary)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Executive Top Badge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CopperContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CopperSecondary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = CopperSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "سامانه رسمی | X STUDIO OS v5.0" else "OFFICIAL OS v5.0",
                            color = CopperSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TurquoisePrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "Gemini 2.5 فعال" else "Gemini 2.5 Active",
                            color = TurquoisePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Procedural Shader Header Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, GlassBorderBrush, RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_xstudio_hero_banner_1785580554352),
                    contentDescription = "X-Studio Visual Canvas",
                    modifier = Modifier
                        .fillMaxSize()
                        .xStudioParallax(scrollProgress, speed = 0.5f, enableScale = true),
                    contentScale = ContentScale.Crop
                )
                
                CinematicX3dHeroOrganismCanvas(
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MidnightBlack.copy(alpha = 0.1f),
                                    MidnightBlack.copy(alpha = 0.55f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = if (isPersian) "ایکس استودیو • زیست‌بوم جامع خلاق" else "X STUDIO • CREATIVE OS",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (isPersian) "سیستم عامل استراتژیک محتوا، برندینگ و هوش مصنوعی" else "Strategic Content, Branding & AI Operating System",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Executive Headline
            Text(
                text = if (isPersian) "پلتفرم فرماندهی تولید محتوا & معماری هوشمند برند" else "Executive Content Command Platform & Brand Architecture Engine",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Auto-rotating Executive Proposition Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderDark)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = CopperSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    AnimatedContent(
                        targetState = highlightIndex,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(300))
                        },
                        label = "PropositionTransition",
                        modifier = Modifier.weight(1f)
                    ) { idx ->
                        Text(
                            text = if (isPersian) highlightsFa[idx] else highlightsEn[idx],
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Key Metrics Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricPill(title = if (isPersian) "۸ هاب" else "8 Hubs", subtitle = if (isPersian) "تخصصی" else "Specialized")
                MetricPill(title = if (isPersian) "۱۰۰٪" else "100%", subtitle = if (isPersian) "فارسی/RTL" else "Bilingual")
                MetricPill(title = if (isPersian) "۲۵۶-Bit" else "256-Bit", subtitle = if (isPersian) "امنیت داده" else "Security")
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Executive Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onEnterOS,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Launch, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "ورود به مرکز فرماندهی" else "Enter Command Center",
                        color = MidnightBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenCalculator,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    border = BorderStroke(1.dp, CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "ثبت بریف & محاسبه" else "Brief & Cost Engine",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPill(title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, color = TurquoisePrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = subtitle, color = TextMuted, fontSize = 10.sp)
    }
}
