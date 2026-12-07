package com.forbidad4tieba.hook.config

import com.forbidad4tieba.hook.config.AccountPreferences.KEY_RESTRICTED_FEATURES_UNLOCKED
import android.content.Context
import android.content.SharedPreferences

object RemoteEnvironmentState {
    private const val KEY_REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE =
        "remote_environment_warning_dialog_active"

    private const val KEY_REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE = "remote_restricted_features_lock_active"

    private const val KEY_PENDING_POST_SCAN_ENVIRONMENT_WARNING =
        "pending_post_scan_environment_warning"

    const val KEY_ENVIRONMENT_WARNING_ACKNOWLEDGED = "environment_warning_acknowledged"

    @Volatile internal var restrictedFeatureUnlockBlockedByRemote: Boolean = false

    @Volatile private var environmentWarningDialogActive: Boolean = false

    internal fun initialize(context: Context, localPrefs: SharedPreferences) {
        environmentWarningDialogActive = REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE.read(ConfigManager.getModuleStatePrefs(context))
        // [FA4TB-PATCH] 解锁：忽略远端锁，且不回写用户 pref
        restrictedFeatureUnlockBlockedByRemote = false
    }

    // [FA4TB-PATCH] 解锁：恒为已解锁，不再读用户 pref
    fun isRestrictedFeaturesUnlocked(context: Context): Boolean {
        return true
    }

    fun setRestrictedFeaturesUnlocked(context: Context, unlocked: Boolean) {
        val p = ConfigManager.getPrefs(context)
        val finalUnlocked = unlocked && !isRestrictedFeatureUnlockBlocked(context)
        p.edit()
            .putBoolean(KEY_RESTRICTED_FEATURES_UNLOCKED, finalUnlocked)
            .apply()
    }

    // [FA4TB-PATCH] 解锁：恒不锁定
    fun isRestrictedFeatureUnlockBlocked(context: Context): Boolean {
        return false
    }

    fun isEnvironmentWarningAcknowledged(context: Context): Boolean {
        return ENVIRONMENT_WARNING_ACKNOWLEDGED.read(ConfigManager.getPrefs(context))
    }

    fun markEnvironmentWarningAcknowledged(context: Context) {
        val appCtx = context.applicationContext ?: context
        ConfigManager.getPrefs(appCtx).edit()
            .putBoolean(KEY_ENVIRONMENT_WARNING_ACKNOWLEDGED, true)
            .commit()
    }

    private fun shouldSkipEnvironmentWarning(context: Context): Boolean =
        isEnvironmentWarningAcknowledged(context) || isRestrictedFeaturesUnlocked(context)

    fun shouldShowEnvironmentWarningDialog(context: Context): Boolean {
        if (shouldSkipEnvironmentWarning(context)) return false
        if (environmentWarningDialogActive) return true
        return REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE.read(ConfigManager.getModuleStatePrefs(context))
    }

    fun markPostScanEnvironmentWarningPending(context: Context) {
        if (shouldSkipEnvironmentWarning(context)) return
        ConfigManager.getModuleStatePrefs(context).edit()
            .putBoolean(KEY_PENDING_POST_SCAN_ENVIRONMENT_WARNING, true)
            .apply()
    }

    fun hasPendingPostScanEnvironmentWarning(context: Context): Boolean {
        return PENDING_POST_SCAN_ENVIRONMENT_WARNING.read(ConfigManager.getModuleStatePrefs(context))
    }

    fun consumePendingPostScanEnvironmentWarning(context: Context): Boolean {
        val statePrefs = ConfigManager.getModuleStatePrefs(context)
        if (!RemoteEnvironmentState.PENDING_POST_SCAN_ENVIRONMENT_WARNING.read(statePrefs)) return false
        statePrefs.edit()
            .putBoolean(KEY_PENDING_POST_SCAN_ENVIRONMENT_WARNING, false)
            .apply()
        return shouldShowEnvironmentWarningDialog(context)
    }

    @Suppress("UNUSED_PARAMETER")
    fun applyRemoteEnvironmentControls(
        context: Context,
        showWarningDialog: Boolean,
        lockHiddenFeatures: Boolean,
    ) {
        val appCtx = context.applicationContext ?: context
        ConfigManager.getModuleStatePrefs(appCtx).edit()
            .putBoolean(KEY_REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE, showWarningDialog)
            // [FA4TB-PATCH] 解锁：远端锁一律不落盘
            .putBoolean(KEY_REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE, false)
            .apply()

        environmentWarningDialogActive = showWarningDialog
        // [FA4TB-PATCH] 解锁：远端锁一律不生效
        restrictedFeatureUnlockBlockedByRemote = false
        ConfigManager.refreshRuntimeSettings(appCtx)
    }

    internal val REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE = BooleanPreference(
        KEY_REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE, false, PreferenceUse.MODULE_STATE, null,
    )
    internal val REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE = BooleanPreference(
        KEY_REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE, false, PreferenceUse.MODULE_STATE, null,
    )
    internal val PENDING_POST_SCAN_ENVIRONMENT_WARNING = BooleanPreference(
        KEY_PENDING_POST_SCAN_ENVIRONMENT_WARNING, false, PreferenceUse.MODULE_STATE, null,
    )
    internal val ENVIRONMENT_WARNING_ACKNOWLEDGED = BooleanPreference(
        KEY_ENVIRONMENT_WARNING_ACKNOWLEDGED, false, PreferenceUse.AUTOMATIC, null,
    )

    internal val preferences: List<Preference<*>> = listOf(
        REMOTE_ENVIRONMENT_WARNING_DIALOG_ACTIVE,
        REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE,
        PENDING_POST_SCAN_ENVIRONMENT_WARNING,
        ENVIRONMENT_WARNING_ACKNOWLEDGED,
    )

}
