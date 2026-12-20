package com.example.core

import android.content.Context

data class FirebaseConfigInfo(
    val isConfigured: Boolean,
    val statusTitle: String,
    val statusDetail: String,
    val expectedPackageId: String
)

/**
 * Genuinely checks whether Google Services resources exist in the compiled APK.
 * Never fabricates Firebase connectivity or credentials.
 */
object FirebaseConfigStatus {
    fun inspect(context: Context): FirebaseConfigInfo {
        val appIdRes = context.resources.getIdentifier("google_app_id", "string", context.packageName)
        val projectIdRes = context.resources.getIdentifier("project_id", "string", context.packageName)
        val hasAppId = appIdRes != 0 && runCatching { context.getString(appIdRes) }.getOrNull().orEmpty().isNotBlank()
        val hasProjectId = projectIdRes != 0 && runCatching { context.getString(projectIdRes) }.getOrNull().orEmpty().isNotBlank()
        val projectId = if (hasProjectId) runCatching { context.getString(projectIdRes) }.getOrNull().orEmpty() else ""

        val configured = hasAppId && hasProjectId && projectId != "remixed-project-id"
        return if (configured) {
            FirebaseConfigInfo(
                isConfigured = true,
                statusTitle = "Firebase Config Detected",
                statusDetail = "Project ID: $projectId (enable Firebase SDK dependencies to sync).",
                expectedPackageId = context.packageName
            )
        } else {
            FirebaseConfigInfo(
                isConfigured = false,
                statusTitle = "Firebase Not Connected (Local Mode)",
                statusDetail = "No genuine google-services.json detected. Accounts, watchlists, and paper trades stay encrypted/isolated on this device until Firebase is configured.",
                expectedPackageId = AppConstants.APPLICATION_ID
            )
        }
    }
}
