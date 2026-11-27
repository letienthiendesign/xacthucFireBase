package com.example.xacthucfirebase

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

// ---------- Điều hướng ứng dụng ----------
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val auth = FirebaseAuth.getInstance()
    // Nếu đã đăng nhập từ trước, tự động vào thẳng màn hình "home"
    val startDestination = if (auth.currentUser != null) "home" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("home") { HomeScreen(navController) }
    }
}

// ---------- Màn hình Đăng nhập ----------
@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Đăng nhập hệ thống", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mật khẩu") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Button(
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val e = email.trim()
                if (e.isEmpty() || password.isEmpty()) {
                    Toast.makeText(context, "Không được để trống thông tin", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                loading = true
                auth.signInWithEmailAndPassword(e, password)
                    .addOnCompleteListener { task ->
                        loading = false
                        if (task.isSuccessful) {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true } // Xóa lịch sử màn login
                            }
                        } else {
                            Toast.makeText(
                                context,
                                task.exception?.localizedMessage ?: "Đăng nhập thất bại",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            }
        ) {
            Text(if (loading) "Đang xử lý..." else "Đăng nhập")
        }

        TextButton(onClick = {
            val e = email.trim()
            if (e.isEmpty()) {
                Toast.makeText(context, "Vui lòng nhập email trước khi quên mật khẩu", Toast.LENGTH_SHORT).show()
            } else {
                auth.sendPasswordResetEmail(e).addOnCompleteListener { task ->
                    val msg = if (task.isSuccessful) "Đã gửi email đặt lại mật khẩu!"
                    else task.exception?.localizedMessage ?: "Lỗi gửi yêu cầu"
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            }
        }) {
            Text("Quên mật khẩu?")
        }

        TextButton(onClick = { navController.navigate("register") }) {
            Text("Chưa có tài khoản? Đăng ký ngay")
        }
    }
}

// ---------- Màn hình Đăng ký ----------
@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tạo tài khoản mới", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mật khẩu (tối thiểu 6 ký tự)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Nhập lại mật khẩu") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Button(
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val e = email.trim()
                val errorMsg = when {
                    e.isEmpty() || password.isEmpty() -> "Không được bỏ trống các ô"
                    !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> "Định dạng email không hợp lệ"
                    password.length < 6 -> "Mật khẩu phải có ít nhất 6 ký tự"
                    password != confirmPassword -> "Mật khẩu nhập lại không khớp"
                    else -> null
                }

                if (errorMsg != null) {
                    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                    return@Button
                }

                loading = true
                auth.createUserWithEmailAndPassword(e, password)
                    .addOnCompleteListener { task ->
                        loading = false
                        if (task.isSuccessful) {
                            Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        } else {
                            Toast.makeText(
                                context,
                                task.exception?.localizedMessage ?: "Đăng ký thất bại",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            }
        ) {
            Text(if (loading) "Đang xử lý..." else "Đăng ký")
        }

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Đã có tài khoản? Quay lại Đăng nhập")
        }
    }
}

// ---------- Màn hình Trang chủ (Sau khi đăng nhập) ----------
@Composable
fun HomeScreen(navController: NavController) {
    val currentUser = FirebaseAuth.getInstance().currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Đăng nhập thành công!", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Xin chào: ${currentUser?.email ?: "Người dùng"}", style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(32.dp))

        Button(
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            onClick = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate("login") {
                    popUpTo("home") { inclusive = true }
                }
            }
        ) {
            Text("Đăng xuất")
        }
    }
}