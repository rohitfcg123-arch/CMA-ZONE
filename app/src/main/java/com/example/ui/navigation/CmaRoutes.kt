package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface CmaRoute {
    @Serializable
    data object Home : CmaRoute

    @Serializable
    data object Practice : CmaRoute

    @Serializable
    data object Study : CmaRoute

    @Serializable
    data object Reports : CmaRoute

    @Serializable
    data object More : CmaRoute

    @Serializable
    data object McqGroup : CmaRoute

    @Serializable
    data class McqSetup(val groupKey: String, val subject: String) : CmaRoute

    @Serializable
    data object McqRun : CmaRoute

    @Serializable
    data object SubjectiveSetup : CmaRoute

    @Serializable
    data object SubjectiveRun : CmaRoute

    @Serializable
    data object ExamSetup : CmaRoute

    @Serializable
    data object ExamRun : CmaRoute

    @Serializable
    data class AnswerKeys(val initialAttempt: String? = null) : CmaRoute

    @Serializable
    data object ExamPlanner : CmaRoute

    @Serializable
    data object ExamAttemptSelection : CmaRoute

    @Serializable
    data object ExamHistory : CmaRoute

    @Serializable
    data object NotificationPreferences : CmaRoute

    @Serializable
    data object WrongAnswers : CmaRoute

    @Serializable
    data object HelpSupport : CmaRoute

    @Serializable
    data object Settings : CmaRoute
}
