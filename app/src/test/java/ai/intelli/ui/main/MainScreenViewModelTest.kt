package ai.intelli.ui.main

import ai.intelli.data.DataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {
  @Test
  fun uiState_initiallyLoading() = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
      val viewModel = MainScreenViewModel(FakeMyModelRepository())
      assertEquals(MainScreenUiState.Loading, viewModel.uiState.first())
    } finally {
      Dispatchers.resetMain()
    }
  }

  @Test
  fun uiState_onItemSaved_isDisplayed() = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
      val viewModel = MainScreenViewModel(FakeMyModelRepository())
      assertEquals(MainScreenUiState.Loading, viewModel.uiState.value)
      val collectJob = backgroundScope.launch { viewModel.uiState.collect {} }
      try {
        runCurrent()
        assertEquals(MainScreenUiState.Success(listOf("Sample")), viewModel.uiState.value)
      } finally {
        collectJob.cancel()
      }
    } finally {
      Dispatchers.resetMain()
    }
  }
}

private class FakeMyModelRepository : DataRepository {
  override val data: Flow<List<String>> = flow { emit(listOf("Sample")) }
}
