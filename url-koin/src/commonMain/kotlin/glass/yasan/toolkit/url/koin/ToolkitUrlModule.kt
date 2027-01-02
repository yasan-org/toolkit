package glass.yasan.toolkit.url.koin

import org.koin.core.module.Module
import org.koin.dsl.module

public val toolkitUrlModule: Module = module {
    includes(platformModule)
}
