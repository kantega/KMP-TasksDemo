package no.kantega.tasksdemo.di

import no.kantega.tasksdemo.domain.project.ProjectRepository
import no.kantega.tasksdemo.domain.project.ProjectRepositoryImpl
import no.kantega.tasksdemo.domain.task.TaskRepository
import no.kantega.tasksdemo.domain.task.TaskRepositoryImpl
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

fun appModule() = module {
    singleOf(::ProjectRepositoryImpl) { bind<ProjectRepository>() }
    singleOf(::TaskRepositoryImpl) { bind<TaskRepository>() }
}
