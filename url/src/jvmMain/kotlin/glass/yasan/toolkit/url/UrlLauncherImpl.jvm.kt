package glass.yasan.toolkit.url

import glass.yasan.toolkit.core.annotation.InternalToolkitApi
import glass.yasan.toolkit.core.app.ToolkitApp
import glass.yasan.toolkit.core.coroutines.rethrowCancellation
import glass.yasan.toolkit.core.tracking.withUtmSourceParameter
import glass.yasan.toolkit.url.UrlLaunchResult.Failure.Error
import glass.yasan.toolkit.url.UrlLaunchResult.Failure.InvalidUrl
import glass.yasan.toolkit.url.UrlLaunchResult.Failure.Unsupported
import glass.yasan.toolkit.url.UrlLaunchResult.Success
import io.ktor.http.toURI
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.net.URISyntaxException

public actual class UrlLauncherImpl(
    private val toolkitApp: ToolkitApp,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : UrlLauncher {

    @OptIn(InternalToolkitApi::class)
    actual override suspend fun launch(url: String): UrlLaunchResult = try {
        val trackedUrl = url.withUtmSourceParameter(toolkitApp)

        if (trackedUrl == null) {
            InvalidUrl
        } else {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop()
                    .isSupported(Desktop.Action.BROWSE)
            ) {
                withContext(dispatcher) {
                    Desktop.getDesktop().browse(trackedUrl.toURI())
                }
                Success
            } else {
                Unsupported
            }
        }
    } catch (_: URISyntaxException) {
        InvalidUrl
    } catch (_: IllegalArgumentException) {
        InvalidUrl
    } catch (e: Exception) {
        e.rethrowCancellation()
        Error(e)
    }
}
