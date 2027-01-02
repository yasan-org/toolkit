package glass.yasan.toolkit.url.koin

import glass.yasan.toolkit.core.app.ToolkitApp
import glass.yasan.toolkit.core.koin.toolkitModule
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.KoinTest
import org.koin.test.verify.verify
import org.koin.dsl.module

class ToolkitUrlModuleTest : KoinTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verifyModule() {
        module {
            includes(toolkitModule, toolkitUrlModule)
            single {
                ToolkitApp(
                    id = "test-app",
                    utmSource = "test",
                )
            }
        }.verify()
    }

}
