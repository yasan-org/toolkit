package glass.yasan.toolkit.url

import glass.yasan.toolkit.core.annotation.InternalToolkitApi

@InternalToolkitApi
public expect class UrlLauncherImpl : UrlLauncher {
    override suspend fun launch(url: String): UrlLaunchResult
}
