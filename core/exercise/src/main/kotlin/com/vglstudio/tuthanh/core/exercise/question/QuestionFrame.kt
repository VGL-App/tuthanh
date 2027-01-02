package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage

@Composable
fun QuestionFrame(
    stage: LessonStage.Asking,
    progress: LessonProgress,
    words: Map<String, Word>,
    types: ExerciseTypeRegistry,
    onAction: (QuestionAction) -> Unit,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    audio: QuestionAudio = QuestionAudio.None,
    files: LessonFilesState = LessonFilesState(),
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) = Unit
