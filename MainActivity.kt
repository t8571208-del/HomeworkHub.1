package com.yourname.homeworkhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HomeworkHubApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkHubApp() {
    // ข้อมูลตัวอย่างเริ่มต้น
    var homeworkList by remember {
        mutableStateOf(
            listOf(
                Homework(title = "แบบฝึกหัดบทที่ 3", subject = "คณิตศาสตร์", dueDate = "20/12/2026", priority = Priority.HIGH),
                Homework(title = "รายงานสิ่งแวดล้อม", subject = "วิทยาศาสตร์", dueDate = "22/12/2026", priority = Priority.MEDIUM),
                Homework(title = "ท่องศัพท์ 20 คำ", subject = "ภาษาอังกฤษ", dueDate = "25/12/2026", priority = Priority.LOW, isCompleted = true)
            )
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("ทั้งหมด") } // ทั้งหมด, ค้าง, เสร็จแล้ว

    // กรองและเรียงลำดับงาน (งานยังไม่เสร็จ -> ความสำคัญมากสุดขึ้นก่อน)
    val filteredList = homeworkList
        .filter {
            when (selectedFilter) {
                "งานค้าง" -> !it.isCompleted
                "เสร็จแล้ว" -> it.isCompleted
                else -> true
            }
        }
        .sortedWith(compareBy<Homework> { it.isCompleted }.thenBy { it.priority.ordinal })

    val pendingCount = homeworkList.count { !it.isCompleted }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HomeworkHub", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "เพิ่มการบ้าน")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // กล่องสรุปงานค้าง
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("งานค้างที่ต้องทำ", fontSize = 14.sp, color = Color.DarkGray)
                        Text("$pendingCount ชิ้น", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                    }
                    if (pendingCount == 0) {
                        Text("เย้! เคลียร์งานหมดแล้ว 🎉", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ปุ่มเลือกตัวกรอง
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ทั้งหมด", "งานค้าง", "เสร็จแล้ว").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // รายการการบ้าน
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredList, key = { it.id }) { homework ->
                    HomeworkItemCard(
                        homework = homework,
                        onToggleComplete = {
                            homeworkList = homeworkList.map {
                                if (it.id == homework.id) it.copy(isCompleted = !it.isCompleted) else it
                            }
                        },
                        onDelete = {
                            homeworkList = homeworkList.filter { it.id != homework.id }
                        }
                    )
                }
            }
        }
    }

    // หน้าต่าง Popup สำหรับเพิ่มการบ้าน
    if (showAddDialog) {
        AddHomeworkDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { newHomework ->
                homeworkList = homeworkList + newHomework
                showAddDialog = false
            }
        )
    }
}

@Composable
fun HomeworkItemCard(
    homework: Homework,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleComplete() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (homework.isCompleted) Color(0xFFF5F5F5) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = homework.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = homework.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (homework.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (homework.isCompleted) Color.Gray else Color.Black
                )
                Text(
                    text = "วิชา: ${homework.subject} | ส่ง: ${homework.dueDate}",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(Color(homework.priority.colorHex), shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(homework.priority.label, color = Color.White, fontSize = 11.sp)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "ลบ", tint = Color.Gray)
            }
        }
    }
}

@Composable
fun AddHomeworkDialog(
    onDismiss: () -> Unit,
    onAdd: (Homework) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("เพิ่มการบ้านใหม่") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("ชื่องาน") }, singleLine = true)
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("วิชา") }, singleLine = true)
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("วันส่ง (เช่น 25/12/2026)") }, singleLine = true)
                Text("ระดับความสำคัญ:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Priority.entries.forEach { priority ->
                        FilterChip(
                            selected = selectedPriority == priority,
                            onClick = { selectedPriority = priority },
                            label = { Text(priority.label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(
                            Homework(
                                title = title,
                                subject = subject.ifBlank { "ทั่วไป" },
                                dueDate = dueDate.ifBlank { "ไม่ระบุ" },
                                priority = selectedPriority
                            )
                        )
                    }
                }
            ) {
                Text("บันทึก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}
