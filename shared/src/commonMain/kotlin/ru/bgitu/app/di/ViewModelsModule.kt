package ru.bgitu.app.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.bgitu.app.MainActivityViewModel
import ru.bgitu.app.feature.groups.GroupsSearchViewModel
import ru.bgitu.app.feature.groups.GroupsViewModel
import ru.bgitu.app.feature.schedule.ScheduleViewModel
import ru.bgitu.app.feature.settings.SettingsViewModel
import ru.bgitu.app.feature.teachers.schedule.TeacherScheduleViewModel
import ru.bgitu.app.feature.teachers.search.TeacherSearchViewModel
import ru.bgitu.app.feature.teachers.teachers.TeacherModeScheduleViewModel
import ru.bgitu.app.feature.teachers.teachers.TeachersViewModel
import ru.bgitu.app.feature.update.UpdateViewModel

val viewModelsModule = module {
    viewModelOf(::MainActivityViewModel)
    viewModelOf(::ScheduleViewModel)
    viewModelOf(::GroupsViewModel)
    viewModelOf(::GroupsSearchViewModel)
    viewModelOf(::TeachersViewModel)
    viewModelOf(::TeacherSearchViewModel)
    viewModelOf(::TeacherScheduleViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::TeacherModeScheduleViewModel)
    viewModelOf(::UpdateViewModel)
}
