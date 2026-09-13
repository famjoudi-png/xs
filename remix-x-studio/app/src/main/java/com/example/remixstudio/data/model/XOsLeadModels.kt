package com.example.remixstudio.data.model

import java.util.UUID

enum class LeadSource(val labelEn: String, val labelFa: String, val iconName: String) {
    FORM("Website Form", "فرم وب‌سایت", "description"),
    INSTAGRAM("Instagram DM", "دایرکت اینستاگرام", "chat"),
    REFERRAL("Client Referral", "معرفی مشتری", "recommend"),
    CALL("Inbound Call", "تماس تلفنی", "call")
}

enum class LeadStatus(val labelEn: String, val labelFa: String) {
    NEW("New Lead", "جدید"),
    QUALIFIED("Qualified", "تأیید اولیه"),
    CONVERTED("Converted to Project", "تبدیل به پروژه"),
    REJECTED("Rejected", "رد شده")
}

data class Lead(
    val id: String = "LD-2026-${(100..999).random()}",
    val source: LeadSource = LeadSource.FORM,
    val contactName: String = "",
    val contactEmail: String = "",
    val contactPhone: String = "",
    val companyName: String = "",
    val serviceType: String = "X Studio Brand Architecture",
    val status: LeadStatus = LeadStatus.NEW,
    val tempProjectCode: String? = null,
    val budgetEstimateUsd: Double = 5000.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class GateApprovalRecord(
    val gateId: String = "", // e.g., "G0_LeadQualification", "G1_Discovery", "G2_Strategy"
    val phaseNumber: Int = 0,
    val approvedBy: String = "Lead Producer",
    val approvedAt: Long = System.currentTimeMillis(),
    val criteria: Map<String, Boolean> = emptyMap(),
    val notes: String = ""
)

sealed class GateTransitionResult {
    data class Allowed(val approvalRecord: GateApprovalRecord) : GateTransitionResult()
    data class Blocked(val reasonEn: String, val reasonFa: String, val missingCriteria: List<String>) : GateTransitionResult()
}
