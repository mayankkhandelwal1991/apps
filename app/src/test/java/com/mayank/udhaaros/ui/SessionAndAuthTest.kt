package com.mayank.udhaaros.ui

import android.app.Activity
import com.mayank.udhaaros.R
import com.mayank.udhaaros.data.repo.AuthError
import com.mayank.udhaaros.data.repo.OtpEvent
import com.mayank.udhaaros.fakes.FakeAuthRepository
import com.mayank.udhaaros.fakes.FakeLedgerRepository
import com.mayank.udhaaros.fakes.FakeProfileRepository
import com.mayank.udhaaros.ui.screens.auth.LoginUiState
import com.mayank.udhaaros.ui.screens.auth.LoginViewModel
import com.mayank.udhaaros.ui.screens.onboarding.ProfileViewModel
import com.mayank.udhaaros.ui.screens.settings.SettingsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionAndAuthTest {
    @get:Rule val main = MainDispatcherRule()
    private val activity = Activity()

    @Test fun loginRejectsInvalidPhoneWithoutCallingFirebase() = runTest {
        val vm = LoginViewModel(FakeAuthRepository())
        vm.onPhoneChange("12345"); vm.sendOtp(activity)
        assertEquals(R.string.val_phone, vm.state.value.phoneErrorRes)
        assertEquals(LoginUiState.Step.PHONE, vm.state.value.step)
    }

    @Test fun loginHappyPathAndWrongCode() = runTest {
        val auth = FakeAuthRepository()
        val vm = LoginViewModel(auth)
        vm.onPhoneChange("98765-43210"); vm.sendOtp(activity)
        assertEquals(LoginUiState.Step.CODE, vm.state.value.step)
        vm.onCodeChange("000000"); vm.verify()
        assertEquals(R.string.auth_err_invalid_code, vm.state.value.errorRes)
        assertFalse(vm.state.value.signedIn)
        vm.onCodeChange("123456"); vm.verify()
        assertTrue(vm.state.value.signedIn)
        assertEquals("u1", auth.currentUid)
    }

    @Test fun otpFailureIsMappedToMessage() = runTest {
        val auth = FakeAuthRepository().apply { nextOtpEvent = OtpEvent.Failed(AuthError.QUOTA) }
        val vm = LoginViewModel(auth)
        vm.onPhoneChange("9876543210"); vm.sendOtp(activity)
        assertEquals(R.string.auth_err_quota, vm.state.value.errorRes)
        assertFalse(vm.state.value.sending)
    }

    @Test fun onboardingProfileValidation() = runTest {
        val repo = FakeProfileRepository()
        val vm = ProfileViewModel(repo, "u1", "+919876543210")
        vm.save()
        assertEquals(R.string.val_required, vm.state.value.ownerErrorRes)
        assertEquals(R.string.val_required, vm.state.value.shopErrorRes)
        vm.onOwner("Ramesh"); vm.onShop("Ramesh Kirana"); vm.save("hi")
        assertEquals("Ramesh Kirana", repo.profiles.value.getValue("u1").shopName)
        assertEquals("hi", repo.profiles.value.getValue("u1").language)
    }

    @Test fun sessionRoutesThroughOnboardingToReady() = runTest {
        val auth = FakeAuthRepository(null)
        val profiles = FakeProfileRepository()
        val intro = kotlinx.coroutines.flow.MutableStateFlow(false)
        val vm = SessionViewModel(auth, profiles, intro, { intro.value = true })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertEquals(SessionState.SignedOut(introSeen = false), vm.state.value)
        vm.markIntroSeen()
        assertEquals(SessionState.SignedOut(introSeen = true), vm.state.value)
        auth.uidFlow.value = "u1"
        assertTrue(vm.state.value is SessionState.NeedsProfile)
        profiles.saveProfile(com.mayank.udhaaros.domain.ShopProfile("u1", "Ramesh", "Ramesh Kirana", "+919876543210"))
        assertEquals("Ramesh Kirana", (vm.state.value as SessionState.Ready).profile.shopName)
        vm.signOut()
        assertEquals(SessionState.SignedOut(introSeen = true), vm.state.value)
    }

    @Test fun accountDeletionRequiresTypedConfirmation() = runTest {
        val auth = FakeAuthRepository("u1")
        val ledger = FakeLedgerRepository()
        ledger.addCustomer("Sita", "", "")
        val vm = SettingsViewModel(auth, FakeProfileRepository(), ledger)
        vm.deleteEverything()
        assertFalse(vm.delete.value.done)
        assertEquals(1, ledger.customers.value.size)
        vm.onConfirmText("delete"); vm.deleteEverything()
        assertFalse(vm.delete.value.done)
        vm.onConfirmText("DELETE"); vm.deleteEverything()
        assertTrue(vm.delete.value.done)
        assertTrue(ledger.customers.value.isEmpty())
        assertTrue(auth.deleted)
        assertNull(auth.currentUid)
    }
}
