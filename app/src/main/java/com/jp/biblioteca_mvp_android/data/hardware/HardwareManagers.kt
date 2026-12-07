package com.jp.biblioteca_mvp_android.data.hardware

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.jp.biblioteca_mvp_android.domain.model.GeoPoint
import com.jp.biblioteca_mvp_android.domain.provider.BiometricAuthenticator
import com.jp.biblioteca_mvp_android.domain.provider.BiometricResult
import com.jp.biblioteca_mvp_android.domain.provider.LocationProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.lang.ref.WeakReference
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

object ActivityHolder {
    private var reference: WeakReference<Activity>? = null

    fun attach(activity: Activity) {
        reference = WeakReference(activity)
    }

    fun detach(activity: Activity) {
        if (reference?.get() === activity) {
            reference = null
        }
    }

    fun current(): Activity? = reference?.get()
}

class ScannerManager @Inject constructor() {
    fun isSupported(): Boolean {
        return true
    }
}

class LocationManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : LocationProvider {
    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    @SuppressLint("MissingPermission")
    override suspend fun currentLocation(): GeoPoint? {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (!finePermission && !coarsePermission) {
            return null
        }

        return suspendCancellableCoroutine { continuation ->
            fusedClient
                .getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    null,
                )
                .addOnSuccessListener { location ->
                    if (continuation.isActive) {
                        continuation.resume(location?.toGeoPoint())
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
        }
    }

    private fun Location.toGeoPoint(): GeoPoint = GeoPoint(
        latitude = latitude,
        longitude = longitude,
    )
}

class BiometricAuthManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BiometricAuthenticator {

    override fun canAuthenticate(): Boolean {
        return BiometricManager
            .from(context)
            .canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    override suspend fun authenticate(): BiometricResult {
        val activity = ActivityHolder.current() as? FragmentActivity
            ?: return BiometricResult(false, "Actividad no disponible")

        return suspendCancellableCoroutine { continuation ->
            val prompt = BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult,
                    ) {
                        if (continuation.isActive) {
                            continuation.resume(BiometricResult(true))
                        }
                    }

                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence,
                    ) {
                        if (continuation.isActive) {
                            continuation.resume(
                                BiometricResult(false, errString.toString()),
                            )
                        }
                    }
                },
            )

            val promptInfo = BiometricPrompt.PromptInfo
                .Builder()
                .setTitle("Confirmar identidad")
                .setSubtitle("Usa biometría o credencial del dispositivo")
                .setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                )
                .build()

            prompt.authenticate(promptInfo)
        }
    }
}
