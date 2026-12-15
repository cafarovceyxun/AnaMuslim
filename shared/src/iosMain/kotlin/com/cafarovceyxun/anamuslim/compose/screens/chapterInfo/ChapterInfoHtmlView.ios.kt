package com.cafarovceyxun.anamuslim.compose.screens.chapterInfo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSNumber
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKScriptMessage
import platform.WebKit.WKScriptMessageHandlerProtocol
import platform.WebKit.WKUserContentController
import platform.WebKit.WKUserScript
import platform.WebKit.WKUserScriptInjectionTime
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.javaScriptEnabled
import platform.darwin.NSObject

/**
 * iOS implementation: a `WKWebView` loading the self-contained page.
 *
 * The page speaks the Android bridge's vocabulary (`window.ChapterInfoJSInterface.openReference`),
 * so instead of editing the shared JavaScript a tiny shim is injected that forwards those calls to
 * a `WKScriptMessageHandler`. That keeps one script file for both platforms.
 *
 * The shim is a `WKUserScript`, not text prepended to the page: a user script is not subject to
 * the page's Content-Security-Policy (which only lets the page's own nonce-tagged script run), and
 * a `<script>` before `<!DOCTYPE>` would drop the page into quirks mode.
 *
 * The page body is third-party HTML, so [NavigationGuard] keeps the view on the page — the same
 * rule as Android's `shouldOverrideUrlLoading = true`. Without it a link loads a remote page that
 * still has the native bridge.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun ChapterInfoHtmlView(
    html: String,
    onOpenReference: (chapterNo: Int, fromVerse: Int, toVerse: Int) -> Unit,
    modifier: Modifier,
) {
    // The handler is registered once with the controller, so it must not capture a stale callback.
    val handler = remember { ReferenceMessageHandler() }
    handler.onOpenReference = onOpenReference

    // WKWebView holds its navigation delegate weakly, so composition keeps it alive.
    val navigationGuard = remember { NavigationGuard() }

    // Reloading on every recomposition would throw away the reader's scroll position, so the last
    // loaded page is tracked — the same guard the Android implementation applies.
    val lastLoaded = remember { arrayOfNulls<String>(1) }

    UIKitView(
        factory = {
            val controller = WKUserContentController()
            controller.addScriptMessageHandler(handler, name = MESSAGE_NAME)
            controller.addUserScript(
                WKUserScript(
                    source = BRIDGE_SHIM,
                    injectionTime = WKUserScriptInjectionTime.WKUserScriptInjectionTimeAtDocumentStart,
                    forMainFrameOnly = true,
                )
            )

            val configuration = WKWebViewConfiguration().apply {
                userContentController = controller
                preferences.javaScriptEnabled = true
            }

            WKWebView(frame = CGRectZero.readValue(), configuration = configuration).apply {
                opaque = false
                scrollView.bounces = false
                navigationDelegate = navigationGuard
                lastLoaded[0] = html
                loadHTMLString(html, baseURL = null)
            }
        },
        update = { webView ->
            if (lastLoaded[0] != html) {
                lastLoaded[0] = html
                webView.loadHTMLString(html, baseURL = null)
            }
        },
        modifier = modifier,
    )
}

private const val MESSAGE_NAME = "chapterInfoOpenReference"

/** Maps the Android-shaped bridge call onto WebKit's message handler. */
private val BRIDGE_SHIM = """
    window.ChapterInfoJSInterface = {
      openReference: function (chapterNo, fromVerse, toVerse) {
        window.webkit.messageHandlers.$MESSAGE_NAME.postMessage([chapterNo, fromVerse, toVerse]);
      }
    };
""".trimIndent()

/**
 * Lets through only the page itself: `loadHTMLString(baseURL = null)` loads as `about:blank`
 * (in-page `#anchor` jumps stay on it). Every link, redirect, form or frame to anywhere else is
 * cancelled — references are opened through the bridge, never by navigating.
 */
private class NavigationGuard : NSObject(), WKNavigationDelegateProtocol {
    override fun webView(
        webView: WKWebView,
        decidePolicyForNavigationAction: WKNavigationAction,
        decisionHandler: (WKNavigationActionPolicy) -> Unit,
    ) {
        val scheme = decidePolicyForNavigationAction.request.URL?.scheme?.lowercase()
        decisionHandler(
            if (scheme == "about") WKNavigationActionPolicy.WKNavigationActionPolicyAllow
            else WKNavigationActionPolicy.WKNavigationActionPolicyCancel
        )
    }
}

private class ReferenceMessageHandler : NSObject(), WKScriptMessageHandlerProtocol {
    var onOpenReference: (Int, Int, Int) -> Unit = { _, _, _ -> }

    override fun userContentController(
        userContentController: WKUserContentController,
        didReceiveScriptMessage: WKScriptMessage,
    ) {
        // JS numbers arrive as NSNumber; anything else is a page bug, not a user-visible case.
        val body = didReceiveScriptMessage.body as? List<*> ?: return
        if (body.size < 3) return

        val values = body.map { (it as? NSNumber)?.intValue ?: return }

        onOpenReference(values[0], values[1], values[2])
    }
}
