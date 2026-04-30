package com.littlebridge.tossacoin.utils

import android.app.Activity
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

class AppUpdateManagerHelper(
    private val activity: Activity
) {
    private val appUpdateManager = AppUpdateManagerFactory.create(activity)

    fun checkForUpdate(
        onNoUpdateAvailable: () -> Unit = {}
    ) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (
                info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                appUpdateManager.startUpdateFlowForResult(
                    info,
                    AppUpdateType.IMMEDIATE,
                    activity,
                    UPDATE_REQUEST_CODE
                )
            } else {
                onNoUpdateAvailable()
            }
        }
    }

    companion object {
        const val UPDATE_REQUEST_CODE = 9001
    }
}
