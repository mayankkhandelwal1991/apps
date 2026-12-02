package com.mayank.udhaaros.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.mayank.udhaaros.UdhaarApp
import com.mayank.udhaaros.di.AppContainer

/** Access to the app's dependency container from composables. */
@Composable
fun appContainer(): AppContainer = (LocalContext.current.applicationContext as UdhaarApp).container
