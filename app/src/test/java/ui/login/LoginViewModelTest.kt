package com.cgatical.alkewallet.ui.login

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.cgatical.alkewallet.data.model.User
import com.cgatical.alkewallet.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    // Esto me permite testear LiveData sin drama con el hilo principal
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var userRepository: UserRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        // Mockeo el repo para aislar la lógica del ViewModel
        userRepository = Mockito.mock(UserRepository::class.java)
        viewModel = LoginViewModel(userRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login con campos vacios dispara Error`() = runTest {
        viewModel.login("", "")

        val state = viewModel.loginState.value
        assertTrue(state is LoginState.Error)
    }

    @Test
    fun `login exitoso devuelve Success`() = runTest {
        val fakeUser = User(
            id = 1,
            name = "Usuario Test",
            email = "test@test.com",
            password = "123456"
        )

        Mockito.`when`(userRepository.loginLocal("test@test.com", "123456"))
            .thenReturn(fakeUser)

        viewModel.login("test@test.com", "123456")

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.loginState.value
        assertTrue(state is LoginState.Success)
    }
}
