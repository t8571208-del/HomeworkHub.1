package com.yourname.homeworkhub

import java.util.UUID

// ระดับความสำคัญของงาน
enum class Priority(val label: String, val colorHex: Long) {
    HIGH("ด่วนมาก", 0xFFE53935),   // สีแดง
    MEDIUM("ปานกลาง", 0xFFFB8C00), // สีส้ม
    LOW("ชิลๆ", 0xFF43A047)        // สีเขียว
}

// โครงสร้างข้อมูลการบ้าน
data class Homework(
    val id: String = UUID.randomUUID().toString(),
    val title: String,          // ชื่องาน
    val subject: String,        // วิชา
    val dueDate: String,        // วันส่ง (เช่น 25/12/2026)
    val priority: Priority,     // ระดับความสำคัญ
    val isCompleted: Boolean = false // สถานะทำเสร็จหรือยัง
)
