package com.qiscus.multichannel.ui.chat

import com.qiscus.sdk.chat.core.data.remote.QiscusReplyNotAllowedException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONException
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

internal class ChatRoomPresenterMustFailedTest {

    private fun http(code: Int) = HttpException(
        Response.error<Any>(code, "{}".toResponseBody("application/json".toMediaType()))
    )

    @Test
    fun aReplyToASystemEventFailsAtOnce() {
        assertTrue(
            ChatRoomPresenter.mustFailed(
                QiscusReplyNotAllowedException("can't reply on system_event type"), false
            )
        )
    }

    @Test
    fun clientErrorsBadJsonAndAttachmentsFail() {
        assertTrue(ChatRoomPresenter.mustFailed(http(403), false))
        // any HTTP error, 5xx included, fails at once (unchanged)
        assertTrue(ChatRoomPresenter.mustFailed(http(500), false))
        assertTrue(ChatRoomPresenter.mustFailed(JSONException("bad json"), false))
        assertTrue(ChatRoomPresenter.mustFailed(SocketTimeoutException("timeout"), true))
    }

    @Test
    fun networkErrorsStayPendingForTheResend() {
        assertFalse(ChatRoomPresenter.mustFailed(SocketTimeoutException("timeout"), false))
        assertFalse(ChatRoomPresenter.mustFailed(IOException("Request failed after 3 retries"), false))
        // any other IllegalArgumentException is not the reply refusal
        assertFalse(ChatRoomPresenter.mustFailed(IllegalArgumentException("other"), false))
    }
}
