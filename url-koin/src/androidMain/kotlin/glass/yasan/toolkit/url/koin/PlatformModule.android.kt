package glass.yasan.toolkit.url.koin

import glass.yasan.toolkit.url.UrlLauncher
import glass.yasan.toolkit.url.UrlLauncherImpl
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformModule: Module = module {
    factory<UrlLauncher> {
        UrlLauncherImpl(
            context = get(),
            toolkitApp = get(),
        )
    }
}
