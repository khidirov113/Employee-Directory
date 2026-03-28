package com.example.employeedirectory.presentation.screens.employee.employeelist

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.presentation.ui.theme.Blue
import com.example.employeedirectory.presentation.ui.theme.Pink80
import com.example.employeedirectory.presentation.ui.theme.Purple40
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeesScreen(
    viewModel: EmployeeViewModel = hiltViewModel(),
    onLogout: () -> Unit,
    onClickCard: (String) -> Unit
) {
    val state = viewModel.screenState.collectAsState()
    val employee = viewModel.employees.collectAsState()
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val searchQuery = viewModel.searchQuery.collectAsState()
    val departments = viewModel.departments.collectAsState()
    val selectedDepartment = viewModel.selectedDepartment.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        LoadingDialog(
            onDismiss = {
                showLogoutDialog = false
            },
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
                onLogout()
            }
        )
    }

    EmployeeScreenContent(
        state = state.value,
        employees = employee.value,
        isRefreshing = isRefreshing,
        searchQuery = searchQuery.value,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                delay(2000)
                viewModel.refresh()
                isRefreshing = false
            }
        },
        onSearch = { newText ->
            viewModel.search(newText)
        },
        department = departments.value,
        selectedDepartment = selectedDepartment.value,
        onDepartmentChange = {
            viewModel.selectDepartment(it)
        },
        onLogout = {
            showLogoutDialog = true
        },
        onClickCard = { id ->
            onClickCard(id)
        }

    )
}

@Composable
private fun LoadingDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text("Вы действительно хотите выйти?", fontSize = 16.sp)
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.White,
                    containerColor = Purple40,
                )
            ) {
                Text(
                    "Да",
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink80
                )
            ) {
                Text(
                    "Нет",
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeScreenContent(
    state: ScreenState,
    employees: List<Employee>,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit,
    searchQuery: String,
    onSearch: (String) -> Unit,
    department: List<String>,
    selectedDepartment: String?,
    onDepartmentChange: (String?) -> Unit,
    onClickCard: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Список сотрудников",
                        color = Color.White,
                        fontSize = 20.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Blue),
                actions = {
                    TextButton(
                        onClick = {
                            onLogout()
                        }
                    ) {
                        Text("Выйти", color = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { newText ->
                    onSearch(newText)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск по имени") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = "Фильтрация по отделу",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val allChips = listOf("Все") + department
                items(allChips) { chips ->
                    FilterChip(
                        selected = (selectedDepartment == chips) || (selectedDepartment == null && chips == "Все"),
                        onClick = {
                            if (chips == "Все") {
                                onDepartmentChange(null)
                            } else {
                                onDepartmentChange(chips)
                            }
                        },
                        label = { Text(chips) },
                        shape = RoundedCornerShape(50)
                    )
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when (state) {
                    is ScreenState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is ScreenState.Empty -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Сотрудники не найдены")
                        }
                    }

                    is ScreenState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        }
                    }

                    is ScreenState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(employees) { empl ->
                                CardEmployee(
                                    employee = empl,
                                    onClickCard = {
                                        onClickCard(empl.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardEmployee(
    employee: Employee,
    onClickCard: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClickCard()
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = employee.image,
                    contentDescription = "Employee Image",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "${employee.firstName} ${employee.lastName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = employee.position,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = employee.department,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun EmployeeScreenPreview() {
    EmployeeScreenContent(
        state = ScreenState.Success(emptyList()),
        employees = listOf(
            Employee(
                id = "1",
                firstName = "John",
                lastName = "Doe",
                email = "john.doe@example.com",
                phone = "123456789",
                department = "IT",
                position = "Developer",
                image = null
            )
        ),
        isRefreshing = true,
        onRefresh = {},
        searchQuery = "",
        onSearch = {},
        department = emptyList(),
        selectedDepartment = null,
        onDepartmentChange = {},
        onClickCard = {},
        onLogout = {}
    )
}
