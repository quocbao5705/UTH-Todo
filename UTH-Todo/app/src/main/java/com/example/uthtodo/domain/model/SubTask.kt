package com.example.uthtodo.domain.model

/** Việc nhỏ nằm bên trong một [Task]. Kế thừa [BaseItem]. */
data class SubTask(
    override val id: Int,
    override val title: String,
    override val isDone: Boolean = false,
) : BaseItem() {

    init {
        require(title.isNotBlank()) { "Tên việc nhỏ không được để trống" }
    }

    override fun describe(): String = "Việc nhỏ \"$title\" (${statusLabel()})"

    fun toggled(): SubTask = copy(isDone = !isDone)
}
