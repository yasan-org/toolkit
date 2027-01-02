package glass.yasan.toolkit.detekt.compose

import dev.detekt.api.Config
import dev.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals

class ExtendToolkitViewModelRuleTest {
    companion object {
        private const val NO_FINDINGS = 0
        private const val ONE_FINDING = 1
    }

    @Test
    fun givenToolkitViewModelSubclass_whenLinting_thenReportsNoFindings() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            class SampleViewModel : ToolkitViewModel<State, Event, Action>() {
                override fun onEvent(event: Event) = Unit
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenAndroidViewModelSubclass_whenLinting_thenReportsViolation() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            class SampleViewModel : ViewModel() {
                val state = MutableStateFlow(0)
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenNonViewModelClass_whenLinting_thenReportsNoFindings() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            class SampleRepository
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenViewModelInterface_whenLinting_thenReportsNoFindings() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            interface SampleViewModel
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenSubclassOfIntermediateViewModel_whenLinting_thenReportsNoFindings() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            abstract class BaseScreenViewModel<S, E, A> : ToolkitViewModel<S, E, A>()

            class SampleViewModel : BaseScreenViewModel<State, Event, Action>() {
                override fun onEvent(event: Event) = Unit
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenIntermediateViewModelOnAndroidViewModel_whenLinting_thenReportsOnlyTheIntermediate() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            abstract class BaseScreenViewModel : ViewModel()

            class SampleViewModel : BaseScreenViewModel()
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenAndroidxAndroidViewModelSubclass_whenLinting_thenReportsViolation() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            class SampleViewModel(application: Application) : AndroidViewModel(application)
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenViewModelInterfaceSupertype_whenLinting_thenReportsViolation() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            interface ScreenViewModel

            class SampleViewModel : ScreenViewModel
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenAliasedToolkitViewModel_whenLinting_thenReportsNoFindings() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            import glass.yasan.toolkit.compose.viewmodel.ToolkitViewModel as VM

            class SampleViewModel : VM<State, Event, Action>() {
                override fun onEvent(event: Event) = Unit
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenAliasedAndroidxViewModel_whenLinting_thenReportsViolation() {
        // given
        val subject = ExtendToolkitViewModelRule(config = Config.empty)
        val code = """
            import androidx.lifecycle.ViewModel as VM

            class SampleViewModel : VM()
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }
}
