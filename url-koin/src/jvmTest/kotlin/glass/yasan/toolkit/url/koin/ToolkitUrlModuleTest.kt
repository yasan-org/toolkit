package glass.yasan.toolkit.url.koin

import glass.yasan.toolkit.tracking.ToolkitApp
import glass.yasan.toolkit.url.UrlLauncher
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.verify.verify
import kotlin.test.assertNotNull

class ToolkitUrlModuleTest : KoinTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verifyModule() {
        module {
            includes(toolkitUrlModule)
            single {
                ToolkitApp(
                    id = "test-app",
                    utmSource = "test",
                )
            }
        }.verify()
    }

    @Test
    fun givenOnlyTheUrlModuleAndToolkitApp_whenResolvingUrlLauncher_thenReturnsAnInstance() {
        val app = koinApplication {
            modules(
                toolkitUrlModule,
                module {
                    single {
                        ToolkitApp(
                            id = "test-app",
                            utmSource = "test",
                        )
                    }
                },
            )
        }

        assertNotNull(app.koin.get<UrlLauncher>())
    }

}
