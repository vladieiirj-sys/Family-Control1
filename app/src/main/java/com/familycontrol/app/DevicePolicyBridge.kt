package com.familycontrol.app

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Build

class DevicePolicyBridge(private val context: Context) {
    private val manager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val admin = ComponentName(context, FamilyAdminReceiver::class.java)
    fun adminActive(): Boolean = manager.isAdminActive(admin)
    fun activationIntent(): Intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
        .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Family Control: разрешение на блокировку экрана по правилам родителя. Можно отключить в настройках Android.")
    fun lockScreen(): Boolean = adminActive() && runCatching { manager.lockNow(); true }.getOrDefault(false)
    fun ready(): Boolean = Build.VERSION.SDK_INT >= 24 && manager.isDeviceOwnerApp(context.packageName)
    fun eligible(pkg: String): Boolean {
        if (pkg == context.packageName) return false
        return runCatching {
            val info = context.packageManager.getApplicationInfo(pkg, 0)
            val system = info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val dialers = context.packageManager.queryIntentActivities(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:112")),0)
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as android.telecom.TelecomManager
            return@runCatching !system && pkg != telecom.defaultDialerPackage && dialers.none { it.activityInfo.packageName == pkg } &&
                context.packageManager.getLaunchIntentForPackage(pkg) != null
        }.getOrDefault(false)
    }
    fun apply(pkg: String, blocked: Boolean): Boolean {
        if (!ready() || (blocked && !eligible(pkg))) return false
        return runCatching { manager.setPackagesSuspended(admin,arrayOf(pkg),blocked).isEmpty() }.getOrDefault(false)
    }
}
