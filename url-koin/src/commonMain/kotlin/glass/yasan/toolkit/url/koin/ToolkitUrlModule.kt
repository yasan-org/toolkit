package glass.yasan.toolkit.url.koin

import glass.yasan.toolkit.core.koin.toolkitModule
import org.koin.core.module.Module
import org.koin.dsl.module

public val toolkitUrlModule: Module = module {
    includes(toolkitModule, platformModule)
}
