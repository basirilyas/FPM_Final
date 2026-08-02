package com.nhmp.fpm.ui

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

/** Creates a ViewModel with dependencies from [com.nhmp.fpm.ServiceLocator] — no DI framework. */
@Composable
inline fun <reified VM : ViewModel> fpmViewModel(noinline creator: () -> VM): VM =
    viewModel(factory = viewModelFactory { initializer { creator() } })

fun Context.shareText(title: String, body: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
