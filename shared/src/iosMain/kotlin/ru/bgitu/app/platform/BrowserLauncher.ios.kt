package ru.bgitu.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import platform.Foundation.NSURL
import platform.SafariServices.SFSafariViewController

@Composable
actual fun rememberOpenBrowser(): (String) -> Unit {
    val controller = LocalUIViewController.current
    return remember(controller) {
        { url ->
            val safari = SFSafariViewController(requireNotNull(NSURL.URLWithString(url)))
            var presenter = controller
            while (presenter.presentedViewController != null) {
                presenter = requireNotNull(presenter.presentedViewController)
            }
            presenter.presentViewController(safari, animated = true, completion = null)
        }
    }
}
