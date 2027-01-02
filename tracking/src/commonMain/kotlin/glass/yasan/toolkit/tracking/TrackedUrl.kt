package glass.yasan.toolkit.tracking

import glass.yasan.toolkit.core.annotation.InternalToolkitApi

/**
 * [url] with this app's `utm_source` if it is a web link, for links shown rather than opened, such as a QR code.
 */
@OptIn(InternalToolkitApi::class)
public fun ToolkitApp.trackedUrl(url: String): String =
    url.withUtmSourceParameter(this)?.toString() ?: url
