package com.spendwise.app.data.session

class SessionManager {
    fun currentUserId(): String = LOCAL_USER_ID

    private companion object {
        const val LOCAL_USER_ID = "local_user"
    }
}
