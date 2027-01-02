package glass.yasan.toolkit.sample.di

import glass.yasan.toolkit.core.app.ToolkitApp
import glass.yasan.toolkit.core.koin.toolkitModule
import glass.yasan.toolkit.sample.SampleViewModel
import glass.yasan.toolkit.url.koin.toolkitUrlModule
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val sampleModule = module {
    includes(toolkitModule, toolkitUrlModule)

    single {
        ToolkitApp(
            id = "toolkit-sample",
            utmSource = "glass.yasan.toolkit.sample",
        )
    }
    viewModelOf(::SampleViewModel)
}
