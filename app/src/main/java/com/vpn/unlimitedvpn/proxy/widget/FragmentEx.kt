package com.vpn.unlimitedvpn.proxy.widget

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.vpn.unlimitedvpn.proxy.firebase.event.AdmobEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

//start activity
fun Fragment.launchActivity(
    clazz: Class<*>
) {
    startActivity(Intent(context, clazz))
}

fun Fragment.launchActivity(
    option: Bundle? = null,
    clazz: Class<*>
) {
    val intent = Intent(context, clazz)
    intent.putExtra("data_bundle", option)
    startActivity(intent)
}

fun Fragment.finishActivity() {
    activity?.finish()
}

fun Fragment.finishAffinity() {
    activity?.finishAffinity()
}

fun Fragment.registerStartForResult(
    onResult: (isOk: Boolean) -> Unit
): ActivityResultLauncher<Intent> {
    return registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        onResult(res.resultCode == Activity.RESULT_OK)
    }
}

fun Fragment.launchForResult(
    launcher: ActivityResultLauncher<Intent>,
    baseIntent: Intent,
    option: Bundle? = null,
    flags: Int? = null
) {
    option?.let { baseIntent.putExtra("data_bundle", it) }
    flags?.let { baseIntent.addFlags(it) }
    launcher.launch(baseIntent)
}

inline fun <reified T : Parcelable> Bundle?.getParcelableCompat(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this?.getParcelable(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        this?.getParcelable(key)
    }
}

inline fun <reified T : Parcelable> Intent?.getParcelableExtraCompat(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this?.getParcelableExtra(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        this?.getParcelableExtra(key)
    }
}

inline fun <reified T : Parcelable> Intent?.currentParcelable(key: String): T? {
    this?.currentBundle()?.getParcelableCompat<T>(key)?.let { return it }
    return this.getParcelableExtraCompat<T>(key)
}

fun Intent?.currentBundle(): Bundle? = this?.getBundleExtra("data_bundle")

fun Fragment.currentBundle(): Bundle? {
    return activity?.intent?.getBundleExtra("data_bundle")
}

fun Fragment.toast(msg: String) {
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}

fun Fragment.findParentNavController(): NavController? {
    var parent = parentFragment
    while (parent != null && parent !is NavHostFragment) {
        parent = parent.parentFragment
    }
    return parent?.parentFragment?.findNavController()
}

fun Fragment.launchAndRepeatWhenViewStarted(
    launchBlock: suspend () -> Unit,
    vararg launchBlocks: suspend () -> Unit,
): Job =
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
            launch { launchBlock() }
            launchBlocks.forEach { launch { it() } }
        }
    }

fun <T> Fragment.collectLatestLifecycleFlow(
    flow: Flow<T>,
    action: suspend (T) -> Unit,
) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collectLatest(action)
        }
    }
}

fun Fragment.callMultiplePermissions(
    callbackPermission: (Boolean) -> Unit
): ActivityResultLauncher<Array<String>> {
    return registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { callback ->
        callbackPermission.invoke(!callback.containsValue(false))
    }
}

fun Fragment.logEvent(nameEvent: String, bundle: Bundle = Bundle()) {
    AdmobEvent.logEvent(requireContext(), nameEvent, bundle)
}
