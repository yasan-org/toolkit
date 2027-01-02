package glass.yasan.toolkit.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals

class RethrowCancellationRequiredRuleTest {
    companion object {
        private const val NO_FINDINGS = 0
        private const val ONE_FINDING = 1
    }

    @Test
    fun givenSuspendFunctionCatchWithoutRethrow_whenLinting_thenReportsViolation() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: Exception) {
                    logger.error(e)
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenSuspendFunctionCatchWithRethrowFirst_whenLinting_thenReportsNoFindings() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: Exception) {
                    e.rethrowCancellation()
                    logger.error(e)
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenRethrowAfterLogging_whenLinting_thenReportsViolation() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: Exception) {
                    logger.error(e)
                    e.rethrowCancellation()
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenCatchInsideLaunchLambda_whenLinting_thenReportsViolation() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            fun start() {
                scope.launch {
                    try {
                        fetch()
                    } catch (e: Throwable) {
                        logger.error(e)
                    }
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenCatchRethrowingCaughtExceptionLast_whenLinting_thenReportsNoFindings() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: Exception) {
                    pending.completeExceptionally(e)
                    throw e
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenCatchThrowingWrappedException_whenLinting_thenReportsViolation() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: Exception) {
                    throw LoadException(e)
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(ONE_FINDING, findings.size)
    }

    @Test
    fun givenCatchBehindCancellationCatch_whenLinting_thenReportsNoFindings() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IllegalArgumentException) {
                    logger.warn(e)
                } catch (e: Exception) {
                    logger.error(e)
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenEnsureActiveFirst_whenLinting_thenReportsNoFindings() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            fun start() {
                scope.async {
                    try {
                        fetch()
                    } catch (e: Exception) {
                        coroutineContext.ensureActive()
                        logger.error(e)
                        null
                    }
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenBlockingFunctionCatch_whenLinting_thenReportsNoFindings() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            fun load() {
                try {
                    fetch()
                } catch (e: Exception) {
                    logger.error(e)
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }

    @Test
    fun givenNarrowExceptionInSuspendFunction_whenLinting_thenReportsNoFindings() {
        // given
        val subject = RethrowCancellationRequiredRule(config = Config.empty)
        val code = """
            suspend fun load() {
                try {
                    fetch()
                } catch (e: IllegalStateException) {
                    logger.error(e)
                }
            }
        """.trimIndent()

        // when
        val findings = subject.lint(code)

        // then
        assertEquals(NO_FINDINGS, findings.size)
    }
}
