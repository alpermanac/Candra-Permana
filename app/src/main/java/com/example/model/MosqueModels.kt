package com.example.model

enum class AnnouncementCategory(val label: String) {
    SEMUA("Semua"),
    KAJIAN("Kajian"),
    JUMAT("Jumat"),
    PENGUMUMAN("Pengumuman"),
    SOSIAL("Sosial & Infaq")
}

data class MosqueAnnouncement(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val category: AnnouncementCategory,
    val dateLabel: String,
    val timeLabel: String,
    val location: String,
    val speaker: String? = null,
    val isPinned: Boolean = false
)

data class InfaqProgram(
    val id: String,
    val title: String,
    val bankName: String,
    val accountNumber: String,
    val accountHolder: String,
    val description: String,
    val badge: String
)

data class DzikirPreset(
    val id: String,
    val arabic: String,
    val latin: String,
    val meaning: String,
    val defaultTarget: Int
)

enum class ThemePreference(val label: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Mode Terang"),
    DARK("Mode Gelap")
}
