package com.centenier.roland.yamonnaie.presenters

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.interfaces.LoggerListener
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Utils
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Created by Obrina.KIMI on 11/23/2017.
 */
class PermissionUtil(context: Context):LoggerListener {
    private val context: Context
    private val sharedPreferences: SharedPreferences
    private val editor: SharedPreferences.Editor
    var hasRequest = false
    private val TAG = javaClass.simpleName
    val permissionAvailable:ArrayList<String> = arrayListOf<String>(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.VIBRATE,
            Manifest.permission.CAMERA,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.SEND_SMS)
    private fun requestGroupPermission(
        permissions: CopyOnWriteArrayList<String>,
        activity: Activity
    ) {
        try {
            if (permissions.size > 0) {
                val permissionList = arrayOfNulls<String>(permissions.size)
                permissions.toArray<String>(permissionList)
                ActivityCompat.requestPermissions(
                    activity,
                    permissionList,
                    Constants.REQUEST_GROUP_PERMISSION
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val allPermissionsDenied: CopyOnWriteArrayList<String>
        get() {
            val permissionNeeded: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
            if (!hasRequest) {
                try {
                    for (permission in permissionAvailable) {
                        if (ContextCompat.checkSelfPermission(
                                context,
                                permission
                            ) != PackageManager.PERMISSION_GRANTED
                        ) permissionNeeded.add(permission)
                    }
                    return permissionNeeded
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            return permissionNeeded
        }

    fun requestAllPermissions() {
        if (!hasRequest) {
            try {
                val permissionNeeded: CopyOnWriteArrayList<String> =
                    CopyOnWriteArrayList<String>()
                for (permission in permissionAvailable) {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            permission
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionNeeded.add(permission)
                        toLog("Permission NOT GRANTED: $permission")
                    }
                }
                if (permissionNeeded.size > 0) {
                    requestGroupPermission(permissionNeeded, context as Activity)
                    hasRequest = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onAllPermissionError(nameArray: CopyOnWriteArrayList<String>) {
        try {
            if (nameArray.size > 0) {
                var content: String =
                    context.getString(R.string.error_permission_all_left).toString() + " "
                if (context != null) {
                    for (name in nameArray) {
                        if (name == Manifest.permission.READ_EXTERNAL_STORAGE) {
                            if (!content.contains(context.getString(R.string.perm_storage))) content =
                                content + context.getString(R.string.perm_storage) + " "
                        }
                        if (name == Manifest.permission.WRITE_EXTERNAL_STORAGE) {
                            if (!content.contains(context.getString(R.string.perm_storage))) content =
                                content + context.getString(R.string.perm_storage) + " "
                        }
                        if (name == Manifest.permission.CAMERA) {
                            if (!content.contains(context.getString(R.string.perm_camera))) content =
                                content + context.getString(R.string.perm_camera) + " "
                        }
                        if (name == Manifest.permission.ACCESS_FINE_LOCATION) {
                            if (!content.contains(context.getString(R.string.perm_position))) content =
                                content + context.getString(R.string.perm_position) + " "
                        }
                        if (name == Manifest.permission.ACCESS_COARSE_LOCATION) {
                            if (!content.contains(context.getString(R.string.perm_position))) content =
                                content + context.getString(R.string.perm_position) + " "
                        }
                        if (name == Manifest.permission.READ_PHONE_STATE) {
                            if (!content.contains(context.getString(R.string.perm_phone))) content =
                                content + context.getString(R.string.perm_phone) + " "
                        }
                        if (name == Manifest.permission.VIBRATE) {
                            if (!content.contains(context.getString(R.string.perm_phone))) content =
                                content + context.getString(R.string.perm_phone) + " "
                        }
                        if (name == Manifest.permission.CALL_PHONE) {
                            if (!content.contains(context.getString(R.string.perm_phone))) content =
                                content + context.getString(R.string.perm_phone) + " "
                        }
                    }
                }
                content = content + " " + context.getString(R.string.error_permission_all_right)
                val builder = AlertDialog.Builder(context)
                builder.setTitle(context.getString(R.string.error_permission_all_title))
                builder.setMessage(content)
                builder.setPositiveButton(
                    context.getString(R.string.allow),
                    object : DialogInterface.OnClickListener {
                        override fun onClick(dialogInterface: DialogInterface, i: Int) {
                            val intent = Intent()
                            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            val uri: Uri = Uri.fromParts("package", context.getPackageName(), null)
                            intent.setData(uri)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        }
                    })
                builder.setNegativeButton(
                    context.getString(R.string.cancel_dialog),
                    object : DialogInterface.OnClickListener {
                        override fun onClick(dialogInterface: DialogInterface, i: Int) {
                            dialogInterface.dismiss()
                            (context as Activity).finish()
                        }
                    })
                val alertDialog = builder.create()
                alertDialog.show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val isPermissionsGranted: Boolean
        get() {
            for (permission in permissionAvailable) {
                if (ContextCompat.checkSelfPermission(
                        context,
                        permission
                    ) != PackageManager.PERMISSION_GRANTED
                ) return false
            }
            return true
        }
    val permissionsDenied: CopyOnWriteArrayList<String>?
        get() = try {
            val permissionDenied: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
            for (permission in permissionAvailable) {
                if (ContextCompat.checkSelfPermission(
                        context,
                        permission
                    ) != PackageManager.PERMISSION_GRANTED
                ) permissionDenied.add(permission)
            }
            permissionDenied
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

    fun isAllPermissionsGranded(): Boolean {
        try {
            val permissionNeeded: CopyOnWriteArrayList<String> = CopyOnWriteArrayList<String>()
            for (permission in permissionAvailable) {
                if (ContextCompat.checkSelfPermission(
                        context,
                        permission
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    toLog(" PERMISSION NOT GRANTED ${Utils.clone(permission)}")
                    permissionNeeded.add(permission)
                }
            }
            if (permissionNeeded.size > 0) {
                return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return true
    }

    init {
        this.context = context
        sharedPreferences = context.getSharedPreferences(
            context.getString(R.string.permission_preference),
            Context.MODE_PRIVATE
        )
        editor = sharedPreferences.edit()
    }

    override fun toLog(s: String) {
        Utils.toLog("$TAG $s")
    }

    fun autoGrantPermissions(dpm: DevicePolicyManager, receiverCompoName: ComponentName,pkgName:String) {
        for (permission in permissionAvailable) {
            dpm.setPermissionGrantState(receiverCompoName,pkgName,permission,DevicePolicyManager.PERMISSION_GRANT_STATE_GRANTED)
        }
    }
}