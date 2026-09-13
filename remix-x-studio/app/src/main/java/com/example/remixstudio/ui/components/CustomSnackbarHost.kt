package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.ErrorType
import com.example.remixstudio.data.model.StudioError
import com.example.remixstudio.ui.theme.*

data class SnackbarVisualsCustom(
    val messageEn: String,
    val messageFa: String,
    val errorType: ErrorType? = null,
    val actionLabelEn: String? = null,
    val actionLabelFa: String? = null,
    val onAction: (() -> Unit)? = null,
    val isSuccess: Boolean = false,
    val errorCode: String? = null
)

class StudioSnackbarState {
    var currentSnackbar by mutableStateOf<SnackbarVisualsCustom?>(null)
        private set

    fun showSnackbar(
        messageEn: String,
        messageFa: String,
        errorType: ErrorType? = null,
        actionLabelEn: String? = null,
        actionLabelFa: String? = null,
        isSuccess: Boolean = false,
        errorCode: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        currentSnackbar = SnackbarVisualsCustom(
            messageEn = messageEn,
            messageFa = messageFa,
            errorType = errorType,
            actionLabelEn = actionLabelEn,
            actionLabelFa = actionLabelFa,
            onAction = onAction,
            isSuccess = isSuccess,
            errorCode = errorCode
        )
    }

    fun showStudioError(error: StudioError, onRetry: (() -> Unit)? = null) {
        showSnackbar(
            messageEn = error.messageEn,
            messageFa = error.messageFa,
            errorType = error.type,
            actionLabelEn = if (error.isRetryable) "Retry" else "Dismiss",
            actionLabelFa = if (error.isRetryable) "تلاش مجدد" else "بستن",
            errorCode = error.code,
            onAction = if (error.isRetryable) onRetry else null
        )
    }

    fun dismiss() {
        currentSnackbar = null
    }
}

@Composable
fun rememberStudioSnackbarState(): StudioSnackbarState {
    return remember { StudioSnackbarState() }
}

@Composable
fun CustomStudioSnackbarHost(
    snackbarState: StudioSnackbarState,
    isPersianMode: Boolean = true,
    modifier: Modifier = Modifier
) {
    val visuals = snackbarState.currentSnackbar

    AnimatedVisibility(
        visible = visuals != null,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(durationMillis = 350)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(durationMillis = 300)
        ) + fadeOut(),
        modifier = modifier
    ) {
        visuals?.let { snackbar ->
            val isSuccess = snackbar.isSuccess
            val errorType = snackbar.errorType

            val (borderColor, containerColor, icon, titleEn, titleFa) = when {
                isSuccess -> Tuple5(
                    SuccessGreen,
                    SuccessContainerGreen,
                    Icons.Default.CheckCircle,
                    "Operation Successful",
                    "عملیات با موفقیت انجام شد"
                )
                errorType == ErrorType.AI_SERVICE_FAILURE -> Tuple5(
                    CopperSecondary,
                    ErrorContainerRed,
                    Icons.Default.AutoAwesome,
                    "AI Generation Error",
                    "خطا در سرویس هوش مصنوعی"
                )
                errorType == ErrorType.NETWORK_TIMEOUT -> Tuple5(
                    WarningAmber,
                    WarningContainerAmber,
                    Icons.Default.WifiOff,
                    "Network Timeout",
                    "قطع ارتباط یا مهلت زمانی شبکه"
                )
                errorType == ErrorType.AUTH_FAILURE -> Tuple5(
                    ErrorRed,
                    ErrorContainerRed,
                    Icons.Default.Lock,
                    "Authentication Required",
                    "خطا در احراز هویت"
                )
                else -> Tuple5(
                    ErrorRed,
                    ErrorContainerRed,
                    Icons.Default.ErrorOutline,
                    "Studio System Alert",
                    "هشدار سیستم ایکس استودیو"
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp)),
                color = containerColor,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = "Alert Icon",
                                tint = borderColor,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isPersianMode) titleFa else titleEn,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                snackbar.errorCode?.let { code ->
                                    Text(
                                        text = "Code: $code",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { snackbarState.dismiss() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isPersianMode) snackbar.messageFa else snackbar.messageEn,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = if (isPersianMode) TextAlign.Right else TextAlign.Left,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Secondary bilingual text preview
                    Text(
                        text = if (isPersianMode) snackbar.messageEn else snackbar.messageFa,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        textAlign = if (isPersianMode) TextAlign.Left else TextAlign.Right,
                        modifier = Modifier.padding(top = 4.dp).fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        snackbar.onAction?.let { action ->
                            Button(
                                onClick = {
                                    action()
                                    snackbarState.dismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = borderColor,
                                    contentColor = MidnightBlack
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersianMode) (snackbar.actionLabelFa ?: "تلاش مجدد") else (snackbar.actionLabelEn ?: "Retry"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { snackbarState.dismiss() },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isPersianMode) "متوجه شدم" else "Acknowledge",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
