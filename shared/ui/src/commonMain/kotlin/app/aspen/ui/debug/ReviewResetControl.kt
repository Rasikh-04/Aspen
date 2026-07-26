package app.aspen.ui.debug

/**
 * REVIEW-BUILD ONLY (docs/12 §3). Returns the app to its first-run state so a native-speaker
 * reviewer can walk the onboarding questionnaire from scratch once per language, instead of
 * having to uninstall and reinstall between passes.
 *
 * Supplied only when [app.aspen.ui.AspenDeps.isDebugBuild] is true; null everywhere else, so the
 * action does not exist in a production build. It is deliberately reachable only from the
 * already-English review-tools screen, never from Settings — Settings is a surface under review,
 * and untranslated chrome in the middle of it would pollute the very copy being reviewed.
 */
fun interface ReviewResetControl {
    /**
     * Clears every on-device store and restarts from a clean install state. Implementations are
     * expected to terminate the process; nothing should be assumed to run after this returns.
     */
    fun resetToFirstRun()
}
