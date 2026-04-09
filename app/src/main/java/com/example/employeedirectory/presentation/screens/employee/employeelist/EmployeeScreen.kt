package com.example.employeedirectory.presentation.screens.employee.employeelist

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.employeedirectory.R
import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.presentation.ui.theme.EmployeeDirectoryTheme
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

    var darkThema by remember { mutableStateOf(false) }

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
        onClickCard = { id ->
            onClickCard(id)
        },
        onSearchIconClick = {

        },
        onLogout = {
            showLogoutDialog = true
        },
    )

}

@Composable
private fun LoadingDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(245.dp)
                .padding(12.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                Text(text = "Вы действительно хотите выйти?", fontSize = 16.sp)

                Spacer(modifier = Modifier.height(50.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            contentColor = Color.White,
                            containerColor = Pink80,
                        )
                    ) {
                        Text(
                            "Нет",
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(modifier = Modifier.width(36.dp))
                    TextButton(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            contentColor = Color.White,
                            containerColor = Purple40,
                        ),
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            "Да",
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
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
    onLogout: () -> Unit,
    onSearchIconClick: () -> Unit,
) {
    var darkThema by remember { mutableStateOf(false) }

    val iconId = if (darkThema) R.drawable.ic_moon else R.drawable.ic_sunny

    val rotationAngle by animateFloatAsState(targetValue = if (darkThema) 0f else 180f)

    val context = LocalContext.current
    EmployeeDirectoryTheme(
        darkTheme = darkThema,
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(top = 30.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Employee",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
//                            IconButton(
//                                onClick = {
//
//                                },
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.Search,
//                                    contentDescription = "Logout",
//                                    tint = Color.Black,
//                                    modifier = Modifier.size(24.dp)
//                                )
//                            }
                            IconButton(
                                onClick = { darkThema = !darkThema }
                            ) {
                                Icon(
                                    painter = painterResource(id = iconId),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .graphicsLayer(rotationZ = rotationAngle),
                                )
                            }
                            IconButton(
                                onClick = {
                                    onLogout()
                                },
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_logout),
                                    contentDescription = "Logout",
                                    tint = Color.Black,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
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

                LazyRow(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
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
                            shape = RoundedCornerShape(40)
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

                        is ScreenState.Empty -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Сотрудники не найдены"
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
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClickCard()
            },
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
                    contentDescription = null,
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
                firstName = "Name",
                lastName = "name",
                email = "test@test",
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
        onLogout = {},
        onSearchIconClick = {}
    )
}

//@Composable
//fun TopBar(
//    modifier: Modifier = Modifier,
//    onLogout: () -> Unit,
//    onSearch: () -> Unit,
//) {
//    var darkThema by remember { mutableStateOf(false) }
//
//    val iconId = if (darkThema) R.drawable.ic_moon else R.drawable.ic_sunny
//
//    val rotationAngle by animateFloatAsState(targetValue = if (darkThema) 0f else 180f)
//
//    EmployeeDirectoryTheme(
//        darkTheme = darkThema,
//    ) {
//        Row(
//            modifier = modifier
//                .fillMaxWidth()
//                .background(MaterialTheme.colorScheme.background),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.SpaceBetween,
//        ) {
//            Text(
//                text = "Employee",
//                fontSize = 24.sp,
//                fontWeight = FontWeight.SemiBold,
//                modifier = Modifier.padding(start = 16.dp)
//            )
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.End
//            ) {
//                IconButton(
//                    onClick = {
//                        onSearch()
//                    },
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Search,
//                        contentDescription = "Logout",
//                        tint = Color.Black,
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//                IconButton(
//                    onClick = { darkThema = !darkThema }
//                ) {
//                    Icon(
//                        painter = painterResource(id = iconId),
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.onBackground,
//                        modifier = Modifier
//                            .size(24.dp)
//                            .graphicsLayer(rotationZ = rotationAngle),
//                    )
//                }
//                IconButton(
//                    onClick = {
//                        onLogout()
//                    },
//                    modifier = Modifier.padding(end = 4.dp)
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_logout),
//                        contentDescription = "Logout",
//                        tint = Color.Black,
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//            }
//        }
//    }
//}


//@Preview
//@Composable
//fun PrTopBar() {
//    TopBar(
//        modifier = Modifier,
//        onLogout = {},
//        onSearch = {}
//    )
//}
//
//@Preview
//@Composable
//fun Dialog() {
//    LoadingDialog(
//        onConfirm = {},
//        onDismiss = {}
//    )
//}