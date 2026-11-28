package ru.bgitu.app.core.network.service

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import ru.bgitu.app.core.model.Teacher
import ru.bgitu.app.core.network.model.ScheduleConfigDto
import ru.bgitu.app.core.network.model.NetworkGroup
import ru.bgitu.app.core.network.model.NetworkSchedule
import ru.bgitu.app.core.network.model.NetworkTeacher
import ru.bgitu.app.core.network.model.NetworkTeacherSchedule

class CompassApi(
    private val client: HttpClient,
) {
    suspend fun searchGroups(query: String): List<NetworkGroup> {
        return client.get("groups") {
            parameter("searchQuery", query)
        }.body()
    }

    suspend fun getSchedule(groupId: Int): NetworkSchedule {
        return client.get("v3/lessons") {
            parameter("groupId", groupId)
        }.body()
    }

    suspend fun getProfkomConfig(): ScheduleConfigDto {
        return client.get("profkom/config").body()
    }

    suspend fun getRemoteConfig(): HttpResponse {
        return client.get("remoteConfig")
    }

    suspend fun searchTeachers(query: String): List<NetworkTeacher> {
        return client.get("teacherSchedule") {
            parameter("teacherSearch", true)
            parameter("searchQuery", query.ifEmpty { " " })
        }.body()
    }

    suspend fun getTeacherSchedule(teacher: Teacher): NetworkTeacherSchedule {
        return client.get("teacherSchedule") {
            parameter("teacher", teacher.fullName)
        }.body()
    }
}