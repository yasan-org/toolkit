package glass.yasan.toolkit.core.koin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

public val toolkitModule: Module = module {
    single<DispatcherProvider> { createDefaultDispatcherProvider() }
    single<ApplicationScope> {
        CoroutineScope(SupervisorJob() + get<DispatcherProvider>().default)
    }
}
